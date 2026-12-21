#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""合成古诗词 / 蒙学闯关的「前两字」提示音。

读取 assets/classics_hints.json（由 gen_classics_content.py 生成，345 条去重后的前两字），
逐条调用外部流式语音合成 HTTP 接口（POST JSON；响应为逐行 JSON 事件，audio 事件带 base64 音频），
ffmpeg 裁掉首尾静音并转 16kHz 单声道 24kbps mp3，
输出 app/src/main/assets/audio/classics/hints/<id>.mp3。

接口与凭据全部通过环境变量提供，仓库不保存任何密钥：
  TTS_API_URL     流式合成接口完整地址（可含 {voice} 占位符，由 TTS_VOICE 替换）
  TTS_API_KEY     API Key（以请求头 X-Api-Key 发送）
  TTS_MODEL_ID    模型标识（可选）
  TTS_VOICE       音色标识（可选；用于替换 URL 中的 {voice} 占位符）
  TTS_CONFIG_ENV  可选，KEY=VALUE 格式的 .env 文件路径；未设置 TTS_API_KEY 时从中读取

用法：
  python3 assets/gen_classics_hint_audio.py            # 只补缺失（幂等）
  python3 assets/gen_classics_hint_audio.py --force    # 全部重做
  python3 assets/gen_classics_hint_audio.py --workers 6
"""
from __future__ import annotations

import argparse
import base64
import json
import os
import shutil
import subprocess
import sys
import tempfile
import time
import urllib.error
import urllib.request
import uuid
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
HINTS_JSON = ROOT / "assets/classics_hints.json"
OUT_DIR = ROOT / "app/src/main/assets/audio/classics/hints"

API_URL = os.environ.get("TTS_API_URL", "").strip()
MODEL_ID = os.environ.get("TTS_MODEL_ID", "").strip()
VOICE = os.environ.get("TTS_VOICE", "").strip()
CONFIG_ENV = os.environ.get("TTS_CONFIG_ENV", "").strip()

TRIM_AF = (
    "silenceremove=start_periods=1:start_silence=0.02:start_threshold=-45dB,"
    "areverse,"
    "silenceremove=start_periods=1:start_silence=0.02:start_threshold=-45dB,"
    "areverse"
)


def load_key() -> str:
    key = os.environ.get("TTS_API_KEY", "").strip()
    if key:
        return key
    if CONFIG_ENV:
        cfg_path = os.path.expanduser(CONFIG_ENV)
        if os.path.isfile(cfg_path):
            for line in open(cfg_path, encoding="utf-8"):
                line = line.strip()
                if line.startswith("TTS_API_KEY="):
                    return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("未找到 TTS_API_KEY 环境变量（或 TTS_CONFIG_ENV 指定的 .env 文件）")


def synthesize(text: str, tone_rules: list[str], out: Path, api_key: str, retries: int = 3) -> None:
    if not API_URL:
        raise SystemExit("未设置 TTS_API_URL 环境变量")
    body: dict = {
        "text": text,
        "output_format": {"format": "mp3", "sample_rate": 24000, "bit_rate": 64000},
        "enable_subtitle": False,
    }
    if MODEL_ID:
        body["model_id"] = MODEL_ID
    if tone_rules:
        body["pronunciation_dictionary"] = {"tone": list(tone_rules)}
    url = API_URL.replace("{voice}", VOICE)
    last_err: Exception | None = None
    for attempt in range(1, retries + 1):
        try:
            req = urllib.request.Request(
                url,
                data=json.dumps(body, ensure_ascii=False).encode("utf-8"),
                headers={
                    "Content-Type": "application/json",
                    "X-Api-Key": api_key,
                    "X-Request-Id": str(uuid.uuid4()),
                },
                method="POST",
            )
            with urllib.request.urlopen(req, timeout=60) as resp:
                raw = resp.read().decode("utf-8", "replace")
            audio = bytearray()
            for line in raw.splitlines():
                line = line.strip()
                if not line:
                    continue
                try:
                    ev = json.loads(line)
                except json.JSONDecodeError:
                    continue
                et = ev.get("event")
                if et == "error":
                    err = ev.get("error") or {}
                    raise RuntimeError(f"TTS 错误: {err.get('message')} (code={err.get('code')})")
                if et == "audio" and ev.get("audio"):
                    audio.extend(base64.b64decode(ev["audio"]))
            if not audio:
                raise RuntimeError("TTS 未返回音频")
            out.parent.mkdir(parents=True, exist_ok=True)
            ffmpeg = shutil.which("ffmpeg")
            if ffmpeg:
                # 原始音频通过 stdin 管道喂给 ffmpeg，避免在工程目录留下临时文件
                tmp_out = out.with_suffix(".part.mp3")
                subprocess.run(
                    [
                        ffmpeg, "-y", "-loglevel", "error", "-f", "mp3", "-i", "pipe:0",
                        "-af", TRIM_AF, "-ar", "16000", "-ac", "1", "-b:a", "24k", str(tmp_out),
                    ],
                    input=bytes(audio),
                    check=True,
                )
                tmp_out.replace(out)
            else:
                out.write_bytes(bytes(audio))
            return
        except urllib.error.HTTPError as e:
            txt = e.read().decode("utf-8", "replace")
            last_err = RuntimeError(f"HTTP {e.code}: {txt[:200]}")
        except Exception as e:  # noqa: BLE001
            last_err = e
        if attempt < retries:
            time.sleep(1.2 * attempt)
    raise RuntimeError(f"重试 {retries} 次仍失败: {last_err}")


def duration_of(path: Path) -> float:
    try:
        out = subprocess.check_output(
            ["ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "csv=p=0", str(path)],
            stderr=subprocess.DEVNULL,
        ).decode().strip()
        return float(out)
    except Exception:  # noqa: BLE001
        return -1.0


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--force", action="store_true", help="全部重做")
    ap.add_argument("--workers", type=int, default=4)
    ap.add_argument("--limit", type=int, default=0, help="只处理前 N 条（调试用）")
    args = ap.parse_args()

    api_key = load_key()
    hints = json.loads(HINTS_JSON.read_text(encoding="utf-8"))
    if args.limit > 0:
        hints = hints[: args.limit]
    todo = []
    for h in hints:
        out = OUT_DIR / f"{h['id']}.mp3"
        if args.force or not out.exists() or out.stat().st_size == 0:
            todo.append(h)
    print(f"提示音共 {len(hints)} 条，待生成 {len(todo)} 条，并行 {args.workers}", flush=True)
    if not todo:
        return

    ok = 0
    fail = 0
    long_items = []

    def work(h):
        out = OUT_DIR / f"{h['id']}.mp3"
        synthesize(h["text"], h.get("tone") or [], out, api_key)
        return h, out

    with ThreadPoolExecutor(max_workers=max(1, args.workers)) as ex:
        futs = {ex.submit(work, h): h for h in todo}
        for fut in as_completed(futs):
            h = futs[fut]
            try:
                _, out = fut.result()
                d = duration_of(out)
                ok += 1
                if d < 0.25 or d > 1.6:
                    long_items.append((h["id"], h["text"], round(d, 2)))
                print(f"[OK] {h['id']} {h['text']} {d:.2f}s", flush=True)
            except Exception as e:  # noqa: BLE001
                fail += 1
                print(f"[FAIL] {h['id']} {h.get('text')} {e}", flush=True)
    print(f"完成：成功 {ok}，失败 {fail}", flush=True)
    if long_items:
        print("时长异常（<0.25s 或 >1.6s）:", long_items, flush=True)
    if fail:
        sys.exit(1)


if __name__ == "__main__":
    main()

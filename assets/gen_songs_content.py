#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""由童谣素材生成歌曲数据与音轨。

读取：  SONGS_SRC 环境变量指定的素材目录（必填），每首童谣对应一个工程目录
        （如 papercraft_shengxiao/lyric_timeline.json 与 voices/*.mp3）
配置：  assets/songs_select.py（选篇、标题、歌词）
输出：
        1) app/src/main/java/com/workbuddy/mitvlearn/Songs.kt
        2) app/src/main/assets/audio/songs/<id>.mp3
           （ffmpeg 截取到 end 时长，转码 96kbps 立体声，不写入元数据标签）

用法：
  SONGS_SRC=/path/to/songs python3 assets/gen_songs_content.py
  python3 assets/gen_songs_content.py --no-audio      # 只生成 Songs.kt
"""
from __future__ import annotations

import json
import os
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "assets"))
from songs_select import SONGS, SOURCE_DIR  # noqa: E402

KT_OUT = ROOT / "app/src/main/java/com/workbuddy/mitvlearn/Songs.kt"
AUDIO_DIR = ROOT / "app/src/main/assets/audio/songs"
BITRATE = "96k"


def kq(s: str) -> str:
    """Kotlin 字符串字面量。"""
    s = s.replace("\\", "\\\\").replace('"', '\\"').replace("\n", "\\n").replace("\r", "")
    return f'"{s}"'


def load_song(song: dict) -> dict:
    ep = Path(SOURCE_DIR) / song["ep"]
    tl_path = ep / "lyric_timeline.json"
    if not tl_path.exists():
        raise SystemExit(f"找不到时间轴文件：{tl_path}（请检查 SONGS_SRC 或 songs_select.py）")
    tl = json.loads(tl_path.read_text(encoding="utf-8"))
    times = tl.get("times") or {}
    end = float(tl["end"])
    last_end = float(tl["last_end"])
    lines = song["lines"]
    keys = list(times.keys())
    if len(keys) != len(lines):
        raise SystemExit(f"{song['id']}：时间轴 {len(keys)} 段与歌词 {len(lines)} 句数量不一致")
    parsed = []
    for i, text in enumerate(lines):
        key = f"l{i + 1:02d}"
        if key not in times:
            raise SystemExit(f"{song['id']}：时间轴缺少 {key}")
        start_ms = int(round(float(times[key]) * 1000))
        if i > 0 and start_ms <= parsed[-1]["startMs"]:
            raise SystemExit(f"{song['id']}：{key} 起点未递增")
        parsed.append({"text": text, "startMs": start_ms})
    if parsed[-1]["startMs"] >= int(round(last_end * 1000)):
        raise SystemExit(f"{song['id']}：末句起点晚于人声收尾")
    if len(parsed) > 1:
        max_len = max(len(x["text"]) for x in parsed)
        print(f"  {song['id']}: {len(parsed)} 句，最长 {max_len} 字，时长 {end:.2f}s，人声收尾 {last_end:.2f}s")
    return {
        "id": song["id"],
        "title": song["title"],
        "subtitle": song["subtitle"],
        "scene": song["scene"],
        "src_audio": ep / song["audio"],
        "durationMs": int(round(end * 1000)),
        "lastEndMs": int(round(last_end * 1000)),
        "lines": parsed,
    }


def transcode(item: dict) -> None:
    src = item["src_audio"]
    if not src.exists():
        raise SystemExit(f"找不到音轨文件：{src}")
    AUDIO_DIR.mkdir(parents=True, exist_ok=True)
    dst = AUDIO_DIR / f"{item['id']}.mp3"
    dur_s = item["durationMs"] / 1000.0
    cmd = [
        "ffmpeg", "-y", "-loglevel", "error", "-i", str(src),
        "-t", f"{dur_s:.3f}",
        "-map_metadata", "-1", "-map_chapters", "-1",
        "-id3v2_version", "0", "-write_id3v1", "0",
        "-ar", "48000", "-ac", "2",
        "-c:a", "libmp3lame", "-b:a", BITRATE,
        str(dst),
    ]
    subprocess.run(cmd, check=True)
    out_dur = float(subprocess.check_output([
        "ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "csv=p=0", str(dst)
    ]).decode().strip())
    size = dst.stat().st_size
    print(f"  [音频] {dst.relative_to(ROOT)}  {out_dur:.2f}s  {size / 1024:.0f}KB")
    if abs(out_dur - dur_s) > 0.35:
        raise SystemExit(f"{item['id']} 转码后时长异常：{out_dur:.2f}s，期望 {dur_s:.2f}s")


def emit_kotlin(items: list[dict]) -> None:
    out = []
    out.append("package com.workbuddy.mitvlearn")
    out.append("")
    out.append("/**")
    out.append(" * 歌曲（童谣）数据。")
    out.append(" * 本文件由 assets/gen_songs_content.py 根据 assets/songs_select.py 与素材数据自动生成，")
    out.append(" * 请勿手改；增删童谣请改 songs_select.py 后重新运行脚本。")
    out.append(" */")
    out.append("")
    out.append("data class SongLine(val text: String, val startMs: Long)")
    out.append("")
    out.append("data class Song(")
    out.append("    val id: String,")
    out.append("    val title: String,")
    out.append("    val subtitle: String,")
    out.append("    val scene: String,")
    out.append("    val audio: String,")
    out.append("    val durationMs: Long,")
    out.append("    val lastEndMs: Long,")
    out.append("    val lines: List<SongLine>")
    out.append(")")
    out.append("")
    out.append("object Songs {")
    out.append("    val list: List<Song> = listOf(")
    for i, it in enumerate(items):
        out.append("        Song(")
        out.append(f"            id = {kq(it['id'])},")
        out.append(f"            title = {kq(it['title'])},")
        out.append(f"            subtitle = {kq(it['subtitle'])},")
        out.append(f"            scene = {kq(it['scene'])},")
        out.append(f"            audio = {kq('songs/' + it['id'])},")
        out.append(f"            durationMs = {it['durationMs']}L,")
        out.append(f"            lastEndMs = {it['lastEndMs']}L,")
        out.append("            lines = listOf(")
        for ln in it["lines"]:
            out.append(f"                SongLine({kq(ln['text'])}, {ln['startMs']}L),")
        out.append("            )")
        out.append("        )" + ("," if i < len(items) - 1 else ""))
    out.append("    )")
    out.append("")
    out.append("    fun findByIndex(index: Int): Song? = list.getOrNull(index)")
    out.append("}")
    out.append("")
    KT_OUT.write_text("\n".join(out), encoding="utf-8")
    print(f"  [Kotlin] {KT_OUT.relative_to(ROOT)}  {len(items)} 首")


def main() -> None:
    if not SOURCE_DIR:
        raise SystemExit("未设置素材目录：请通过环境变量 SONGS_SRC 指定童谣素材目录")
    if not Path(SOURCE_DIR).is_dir():
        raise SystemExit(f"素材目录不存在：{SOURCE_DIR}")
    only_kt = "--no-audio" in sys.argv
    print(f"素材目录：{SOURCE_DIR}")
    items = [load_song(s) for s in SONGS]
    if not only_kt:
        for it in items:
            transcode(it)
    emit_kotlin(items)
    total = sum(it["durationMs"] for it in items) / 1000.0
    print(f"完成：{len(items)} 首，总时长 {int(total // 60)} 分 {int(total % 60)} 秒")


if __name__ == "__main__":
    main()

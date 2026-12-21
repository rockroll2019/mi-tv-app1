#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""由素材导出数据生成古诗词 / 蒙学关卡数据与音频。

读取：  CLASSICS_SRC 环境变量指定的素材目录（必填）
        volumes/gushi.json、volumes/qimeng.json
配置：  assets/classics_select.py（选篇、拆关、展示标题）
输出：
        1) app/src/main/java/com/workbuddy/mitvlearn/ClassicLessons.kt
        2) app/src/main/assets/audio/classics/<workId>/<原文件名>.mp3
           （行朗读 N_r.mp3、解读 g0_t.mp3 / N_t.mp3，按原文件名去重复制）
        3) assets/classics_hints.json（前两字提示音清单，供 gen_classics_hint_audio.py 合成）

用法：
  python3 assets/gen_classics_content.py
"""
from __future__ import annotations

import hashlib
import json
import os
import re
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "assets"))
from classics_select import SOURCE_DIR, POEM_SELECT, MENGXUE_SELECT  # noqa: E402

KT_OUT = ROOT / "app/src/main/java/com/workbuddy/mitvlearn/ClassicLessons.kt"
AUDIO_ROOT = ROOT / "app/src/main/assets/audio"
CLASSICS_AUDIO = AUDIO_ROOT / "classics"
HINTS_JSON = ROOT / "assets/classics_hints.json"

# 源数据缺标点时的兜底；个别篇目结尾有问号等，手工覆盖
PUNCT_OVERRIDES = {
    "ygs0002": ["，", "。", "？", "。"],  # 清明（借问酒家何处有？）
}

TONE_MAP = {
    "ā": ("a", 1), "á": ("a", 2), "ǎ": ("a", 3), "à": ("a", 4),
    "ē": ("e", 1), "é": ("e", 2), "ě": ("e", 3), "è": ("e", 4),
    "ī": ("i", 1), "í": ("i", 2), "ǐ": ("i", 3), "ì": ("i", 4),
    "ō": ("o", 1), "ó": ("o", 2), "ǒ": ("o", 3), "ò": ("o", 4),
    "ū": ("u", 1), "ú": ("u", 2), "ǔ": ("u", 3), "ù": ("u", 4),
    "ǖ": ("v", 1), "ǘ": ("v", 2), "ǚ": ("v", 3), "ǜ": ("v", 4),
    "ü": ("v", 0), "ń": ("n", 2), "ň": ("n", 3), "ǹ": ("n", 4), "ḿ": ("m", 2),
}


def pinyin_tone_number(py: str) -> str:
    """带声调拼音（cháng / lǜ）转数字调（chang2 / lv4）；轻声返回原样。"""
    py = (py or "").strip().lower()
    out, tone = [], 0
    for ch in py:
        if ch in TONE_MAP:
            base, t = TONE_MAP[ch]
            out.append(base)
            if t:
                tone = t
        else:
            out.append(ch)
    return "".join(out) + (str(tone) if tone else "5")


def md5_file(p: Path) -> str:
    h = hashlib.md5()
    with open(p, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 16), b""):
            h.update(chunk)
    return h.hexdigest()


def kq(s: str) -> str:
    """Kotlin 字符串字面量。"""
    s = s.replace("\\", "\\\\").replace('"', '\\"').replace("\n", "\\n").replace("\r", "")
    return f'"{s}"'


def load_works() -> dict:
    if not SOURCE_DIR:
        raise SystemExit("未设置素材目录：请通过环境变量 CLASSICS_SRC 指定导出内容目录（含 volumes/gushi.json 与 volumes/qimeng.json）")
    works = {}
    for vol in ("gushi", "qimeng"):
        path = Path(SOURCE_DIR) / "volumes" / f"{vol}.json"
        if not path.exists():
            raise SystemExit(f"找不到素材文件：{path}（可用 CLASSICS_SRC 指定导出内容目录）")
        data = json.loads(path.read_text(encoding="utf-8"))
        for w in data["works"]:
            works[w["workId"]] = w
    return works


def build_lessons(works: dict):
    lessons = []
    copies: dict[str, Path] = {}  # target key -> source path
    hints: list[dict] = []
    hint_index: dict[tuple, str] = {}
    problems: list[str] = []

    def get_hint(prefix: str, tone_rules: list[str]) -> str:
        key = (prefix, tuple(tone_rules))
        if key in hint_index:
            return hint_index[key]
        hid = f"h{len(hints) + 1:03d}"
        hint_index[key] = hid
        hints.append({"id": hid, "text": prefix, "tone": tone_rules})
        return hid

    def register_copy(wid: str, rel_src: str) -> str:
        rel_src = (rel_src or "").strip()
        if not rel_src:
            return ""
        src = Path(SOURCE_DIR) / rel_src
        if not src.exists():
            problems.append(f"缺少音频：{rel_src}")
            return ""
        base = os.path.basename(rel_src)
        target = CLASSICS_AUDIO / wid / base
        key = f"{wid}/{base}"
        if key not in copies:
            copies[key] = src
        return f"classics/{wid}/{Path(base).stem}"

    def add_category(select, category: str, cat_enum: str):
        # 同一 workId 多次出现时依次编号
        seen_count: dict[str, int] = {}
        for wid in [s[0] for s in select]:
            seen_count[wid] = seen_count.get(wid, 0) + 1
        used: dict[str, int] = {}
        for idx_no, (wid, title_override, a, b) in enumerate(select, start=1):
            if wid not in works:
                raise SystemExit(f"素材中没有 workId={wid}")
            w = works[wid]
            all_lines = [ln for lv in w["levels"] for ln in lv["lines"]]
            if not (0 <= a < b <= len(all_lines)):
                raise SystemExit(f"{wid} 行范围越界：{a}..{b}（共 {len(all_lines)} 行）")
            used[wid] = used.get(wid, 0) + 1
            lid = wid if seen_count[wid] == 1 else f"{wid}_{used[wid]}"
            src_title = (w.get("title") or "").replace(" · ", "·")
            title = title_override or src_title
            author = (w.get("author") or "").strip()
            dynasty = (w.get("dynasty") or "").strip()
            notes = w.get("notes") or {}
            punct_list = notes.get("punct") if isinstance(notes.get("punct"), list) else None
            poly = notes.get("poly") or []
            poly_read = {}
            for item in poly:
                ch = item.get("c") or ""
                py = item.get("read") or item.get("py") or ""
                if ch and py:
                    poly_read.setdefault(ch, py)

            lines_out = []
            raw_lines = all_lines[a:b]
            for local_i, ln in enumerate(raw_lines):
                src_i = a + local_i
                text = (ln.get("text") or "").replace(" ", "").strip()
                pinyin = list(ln.get("pinyin") or [])
                if len(pinyin) != len(text):
                    problems.append(f"{wid}#{src_i} 拼音数 {len(pinyin)} != 字数 {len(text)}：{text}")
                    pinyin = (pinyin + [""] * len(text))[: len(text)]
                read_rel = register_copy(wid, ln.get("readAudio", ""))
                if not read_rel:
                    problems.append(f"{wid}#{src_i} 没有行朗读音频")
                # 标点规则
                mid_after = 0
                if wid.startswith(("szj", "dzg")):
                    mid_after = 3
                    punct = "。"
                elif wid in PUNCT_OVERRIDES and len(PUNCT_OVERRIDES[wid]) > src_i:
                    punct = PUNCT_OVERRIDES[wid][src_i]
                elif (
                    punct_list
                    and len(punct_list) == len(all_lines)
                    and not all(p == "。" for p in punct_list)
                ):
                    # 源数据的 punct 若整篇都是「。」，说明没有区分句读，改用隔行兜底
                    punct = punct_list[src_i]
                else:
                    # 诗句隔行押韵：奇句逗号、偶句句号
                    punct = "，" if local_i % 2 == 0 else "。"
                # 前两字提示音
                prefix = text[:2]
                tone_rules = []
                for ch in prefix:
                    if ch in poly_read:
                        tone_rules.append(f"{ch}/({pinyin_tone_number(poly_read[ch])})")
                hid = get_hint(prefix, tone_rules)
                lines_out.append({
                    "text": text,
                    "pinyin": pinyin,
                    "mid": mid_after,
                    "punct": punct,
                    "read": read_rel,
                    "hint": f"classics/hints/{hid}",
                })

            # 解读分段：连续相同解读文本 + 相同音频内容合并为一段
            explains = []
            group = None  # (key, text, audio_rel, from_local, to_local)
            for local_i, ln in enumerate(raw_lines):
                ex_text = (ln.get("explain") or "").strip()
                ex_audio_src = (ln.get("explainAudio") or "").strip()
                if not ex_text and not ex_audio_src:
                    audio_id = ""
                elif ex_audio_src:
                    src_path = Path(SOURCE_DIR) / ex_audio_src
                    audio_id = md5_file(src_path) if src_path.exists() else "MISS:" + ex_audio_src
                else:
                    audio_id = "TEXT:" + hashlib.md5(ex_text.encode("utf-8")).hexdigest()
                key = (ex_text, audio_id)
                if not ex_text and not ex_audio_src:
                    if group is not None:
                        explains.append(group)
                        group = None
                    continue
                if group is not None and group[0] == key:
                    group = (group[0], group[1], group[2], group[3], local_i)
                else:
                    if group is not None:
                        explains.append(group)
                    rel = register_copy(wid, ex_audio_src) if ex_audio_src else ""
                    group = (key, ex_text, rel, local_i, local_i)
            if group is not None:
                explains.append(group)
            explains_out = [
                {"text": g[1], "audio": g[2], "from": g[3], "to": g[4]}
                for g in explains
            ]

            lessons.append({
                "n": len(lessons) + 1,
                "id": lid,
                "category": cat_enum,
                "title": title,
                "author": author,
                "dynasty": dynasty,
                "lines": lines_out,
                "explains": explains_out,
                "index_in_cat": idx_no - 1,
                "source": wid,
            })

    add_category(POEM_SELECT, "poem", "POEM")
    add_category(MENGXUE_SELECT, "mengxue", "MENGXUE")
    return lessons, copies, hints, problems


def emit_kotlin(lessons: list[dict]) -> None:
    poems = [l for l in lessons if l["category"] == "POEM"]
    mx = [l for l in lessons if l["category"] == "MENGXUE"]

    def lesson_block(l: dict) -> str:
        lines = []
        for ln in l["lines"]:
            py = ", ".join(kq(p) for p in ln["pinyin"])
            lines.append(
                "            ClassicLine(\n"
                f"                text = {kq(ln['text'])},\n"
                f"                pinyin = listOf({py}),\n"
                f"                midPunctAfter = {ln['mid']},\n"
                f"                punct = {kq(ln['punct'])},\n"
                f"                readAudio = {kq(ln['read'])},\n"
                f"                hintAudio = {kq(ln['hint'])}\n"
                "            )"
            )
        exs = []
        for ex in l["explains"]:
            exs.append(
                "            ClassicExplain(\n"
                f"                text = {kq(ex['text'])},\n"
                f"                audio = {kq(ex['audio'])},\n"
                f"                fromLine = {ex['from']},\n"
                f"                toLine = {ex['to']}\n"
                "            )"
            )
        lines_s = ",\n".join(lines) if lines else ""
        exs_s = ",\n".join(exs) if exs else ""
        out = [
            "        ClassicLesson(",
            f"            n = {l['n']},",
            f"            id = {kq(l['id'])},",
            f"            category = ClassicCategory.{l['category']},",
            f"            title = {kq(l['title'])},",
            f"            author = {kq(l['author'])},",
            f"            dynasty = {kq(l['dynasty'])},",
            "            lines = listOf(",
            lines_s,
            "            ),",
        ]
        if exs_s:
            out += ["            explains = listOf(", exs_s, "            )"]
        else:
            out += ["            explains = emptyList()"]
        out.append("        )")
        return "\n".join(out)

    body = f"""package com.workbuddy.mitvlearn

/**
 * 古诗词与蒙学关卡数据（{len(poems)} + {len(mx)} 关）。
 * 本文件由 assets/gen_classics_content.py 根据 assets/classics_select.py 与素材数据自动生成，
 * 请勿手改；增删篇目请改 classics_select.py 后重新运行脚本。
 */

enum class ClassicCategory {{ POEM, MENGXUE }}

data class ClassicLine(
    /** 纯汉字正文（不含标点），与 pinyin 逐字对齐。 */
    val text: String,
    val pinyin: List<String>,
    /** 行中逗号插入位置：0 表示无（如「人之初，性本善」为 3）。 */
    val midPunctAfter: Int,
    /** 行末标点（，。？！等）。 */
    val punct: String,
    /** 行朗读音频（classics/<workId>/<src>）。 */
    val readAudio: String,
    /** 前两字提示音（classics/hints/hNNN）。 */
    val hintAudio: String
)

data class ClassicExplain(
    /** 解读文字（古诗逐句 / 蒙学按段）。 */
    val text: String,
    /** 解读音频（可为空字符串）。 */
    val audio: String,
    /** 覆盖的行范围（含端点，本关内下标）。 */
    val fromLine: Int,
    val toLine: Int
)

data class ClassicLesson(
    val n: Int,
    val id: String,
    val category: ClassicCategory,
    /** 展示标题（古诗题名 / 蒙学章节）。 */
    val title: String,
    val author: String,
    val dynasty: String,
    val lines: List<ClassicLine>,
    val explains: List<ClassicExplain>
)

internal object ClassicLessons {{
    val poems: List<ClassicLesson> = listOf(
{",\n".join(lesson_block(l) for l in poems)}
    )

    val mengxue: List<ClassicLesson> = listOf(
{",\n".join(lesson_block(l) for l in mx)}
    )

    fun list(category: ClassicCategory): List<ClassicLesson> =
        if (category == ClassicCategory.POEM) poems else mengxue

    fun findByIndex(category: ClassicCategory, index: Int): ClassicLesson {{
        val list = list(category)
        return list[index.coerceIn(0, list.size - 1)]
    }}
}}
"""
    KT_OUT.write_text(body, encoding="utf-8")


def main() -> None:
    works = load_works()
    lessons, copies, hints, problems = build_lessons(works)

    # 复制音频（按目标路径去重）
    CLASSICS_AUDIO.mkdir(parents=True, exist_ok=True)
    copied = 0
    for key, src in sorted(copies.items()):
        dst = CLASSICS_AUDIO / key
        dst.parent.mkdir(parents=True, exist_ok=True)
        if dst.exists() and dst.stat().st_size == src.stat().st_size:
            continue
        shutil.copyfile(src, dst)
        copied += 1

    # 清理不再引用的旧音频（保留 hints 目录里清单中的提示音）
    referenced = set(copies.keys())
    for h in hints:
        hdir = CLASSICS_AUDIO / "hints"
        hpath = hdir / (h["id"] + ".mp3")
        if hpath.exists():
            referenced.add(f"hints/{h['id']}.mp3")
    removed = 0
    for p in sorted(CLASSICS_AUDIO.rglob("*")):
        if p.is_file():
            rel = p.relative_to(CLASSICS_AUDIO).as_posix()
            if rel not in referenced:
                p.unlink()
                removed += 1
    for d in sorted(CLASSICS_AUDIO.rglob("*"), reverse=True):
        if d.is_dir() and not any(d.iterdir()):
            d.rmdir()

    HINTS_JSON.write_text(
        json.dumps(hints, ensure_ascii=False, indent=1) + "\n", encoding="utf-8"
    )
    emit_kotlin(lessons)

    poems = [l for l in lessons if l["category"] == "POEM"]
    mx = [l for l in lessons if l["category"] == "MENGXUE"]
    n_lines = sum(len(l["lines"]) for l in lessons)
    n_ex = sum(len(l["explains"]) for l in lessons)
    size = sum(p.stat().st_size for p in CLASSICS_AUDIO.rglob("*.mp3"))
    print(f"关卡：古诗 {len(poems)} + 蒙学 {len(mx)} = {len(lessons)} 关，共 {n_lines} 行，解读段 {n_ex} 段")
    print(f"音频：引用 {len(copies)} 个文件（新复制 {copied}），清理旧文件 {removed} 个，当前目录 {size / 1e6:.1f} MB")
    print(f"提示音：{len(hints)} 条（已写入 {HINTS_JSON.relative_to(ROOT)}）")
    if problems:
        print(f"问题 {len(problems)} 条：")
        for p in problems[:30]:
            print("  -", p)
        raise SystemExit(1)


if __name__ == "__main__":
    main()

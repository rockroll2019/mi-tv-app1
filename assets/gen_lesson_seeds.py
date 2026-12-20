#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""读取 english_lessons_ext.py，生成英语扩展关卡的 Kotlin 数据文件（EnglishLessonSeed.kt）。"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from english_lessons_ext import EXT_LESSONS

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DST = os.path.join(
    ROOT, "app", "src", "main", "java", "com", "workbuddy", "mitvlearn", "EnglishLessonSeed.kt"
)


def kstr(s):
    return '"' + s.replace("\\", "\\\\").replace('"', '\\"') + '"'


def main():
    out = []
    out.append("package com.workbuddy.mitvlearn")
    out.append("")
    out.append("/**")
    out.append(" * 英语扩展关卡（第 22~100 关）的数据种子。")
    out.append(" * 本文件由 assets/gen_lesson_seeds.py 根据 assets/english_lessons_ext.py 自动生成，")
    out.append(" * 请勿手改；修改关卡文案 / 句型后重新运行脚本，并运行 gen_english_audio.py 补语音。")
    out.append(" */")
    out.append("internal data class LessonSeed(")
    out.append("    val n: Int,")
    out.append("    val id: String,")
    out.append("    val word: String,")
    out.append("    val zh: String,")
    out.append("    val art: WordArt,")
    out.append("    val titleEn: String,")
    out.append("    val titleZh: String,")
    out.append("    val en1: String, val zh1: String,")
    out.append("    val en2: String, val zh2: String,")
    out.append("    val en3: String, val zh3: String")
    out.append(")")
    out.append("")
    out.append("internal val EXT_LESSON_SEEDS: List<LessonSeed> = listOf(")
    for i, x in enumerate(EXT_LESSONS):
        lines = x["lines"]
        out.append("    LessonSeed(")
        out.append("        %d, %s, %s, %s, WordArt.%s," % (x["n"], kstr(x["id"]), kstr(x["word"]), kstr(x["zh"]), x["art"]))
        out.append("        %s, %s," % (kstr(x["title_en"]), kstr(x["title_zh"])))
        out.append("        %s, %s," % (kstr(lines[0][0]), kstr(lines[0][1])))
        out.append("        %s, %s," % (kstr(lines[1][0]), kstr(lines[1][1])))
        out.append("        %s, %s" % (kstr(lines[2][0]), kstr(lines[2][1])))
        out.append("    )" + ("," if i < len(EXT_LESSONS) - 1 else ""))
    out.append(")")
    out.append("")
    with open(DST, "w", encoding="utf-8") as f:
        f.write("\n".join(out))
    print("wrote", DST, len(EXT_LESSONS), "lessons")


if __name__ == "__main__":
    main()

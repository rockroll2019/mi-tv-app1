#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
英语大类音频生成脚本（100 关：水果 6 + 颜色 9 + 彩虹 1 + 动物 7 + 第 22~100 关扩展）。
扩展关卡的文案来自 assets/english_lessons_ext.py（与 gen_lesson_seeds.py 同一数据源）。

语音由外部 TTS 命令行工具生成，工具路径通过环境变量 TTS_SCRIPT 提供，
凭据由该工具自行读取（仓库不保存任何密钥）。工具需支持以下参数：
  <text> -o <out.mp3> --voice-type <id> --primary-language <1|2> --speed <n> --sample-rate <hz>
  [--emotion <name>]
生成后调用 ffmpeg 裁掉首尾静音，便于动画与语音对时。
"""
import os
import subprocess
import sys
import wave
import math
import random
import struct

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "app", "src", "main", "assets", "audio")
TTS = os.environ.get("TTS_SCRIPT", "").strip()

# 音色标识由环境变量提供（不在仓库中固定具体音色）
VOICE_EN_TEACHER = os.environ.get("TTS_VOICE_EN_TEACHER", "").strip()   # 英文女声（老师）
VOICE_EN_LUCY = os.environ.get("TTS_VOICE_EN_LUCY", "").strip() or VOICE_EN_TEACHER  # 露西（缺省同老师）
VOICE_EN_TITLE = os.environ.get("TTS_VOICE_EN_TITLE", "").strip()       # 英文男声（标题）
VOICE_ZH = os.environ.get("TTS_VOICE_ZH", "").strip()                   # 中文旁白

# (文件名, 文本, 音色, 语言 1中文/2英文, 语速, 情感, 说明)
LINES = [
    ("en_word_apple", "Apple.", VOICE_EN_TEACHER, 2, -1, None, "老师范读单词"),
    ("zh_word_apple", "苹果。", VOICE_ZH, 1, -1, "story", "单词中文翻译"),
    ("en_l1_title", "The Apple Tree.", VOICE_EN_TITLE, 2, -1, None, "短剧英文标题"),
    ("en_l1_01", "This is an apple.", VOICE_EN_LUCY, 2, -1, None, "露西：这是一个苹果"),
    ("zh_l1_01", "这是一个苹果。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_l1_02", "Yum! I am eating an apple.", VOICE_EN_LUCY, 2, -1, None, "露西：我在吃苹果"),
    ("zh_l1_02", "嗯，真好吃！我在吃一个苹果。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_l1_03", "I like apples.", VOICE_EN_LUCY, 2, -1, None, "露西：我喜欢苹果"),
    ("zh_l1_03", "我喜欢苹果。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_quiz_prompt", "苹果用英语怎么读呢？", VOICE_ZH, 1, -1, None, "闯关提问（用中文含义问英文）"),
    ("zh_ask_sentence", "用英语怎么说呢？", VOICE_ZH, 1, 0, None, "闯关短剧：每句中文后追问英文"),
    ("en_fb_correct", "答对了，太棒了！", VOICE_ZH, 1, 0, None, "答对反馈"),
    ("en_fb_wrong", "答错了，没关系，我们再来一次。", VOICE_ZH, 1, 0, None, "答错反馈"),
    ("en_fb_retry", "再来一次吧，你可以的。", VOICE_ZH, 1, 0, None, "再来一次反馈"),
    ("en_fb_next", "真棒，我们进入下一关。", VOICE_ZH, 1, 0, None, "下一关反馈"),

    # ---- 第 2 关 banana（l2） ----
    ("en_word_banana", "Banana.", VOICE_EN_TEACHER, 2, -1, None, "老师范读单词"),
    ("zh_word_banana", "香蕉。", VOICE_ZH, 1, -1, "story", "单词中文翻译"),
    ("en_l2_title", "The Banana Tree.", VOICE_EN_TITLE, 2, -1, None, "短剧英文标题"),
    ("en_l2_01", "This is a banana.", VOICE_EN_LUCY, 2, -1, None, "露西：这是一根香蕉"),
    ("zh_l2_01", "这是一根香蕉。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_l2_02", "Yum! I am eating a banana.", VOICE_EN_LUCY, 2, -1, None, "露西：我在吃香蕉"),
    ("zh_l2_02", "嗯，真好吃！我在吃一根香蕉。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_l2_03", "I like bananas.", VOICE_EN_LUCY, 2, -1, None, "露西：我喜欢香蕉"),
    ("zh_l2_03", "我喜欢香蕉。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_quiz_banana", "香蕉用英语怎么读呢？", VOICE_ZH, 1, -1, None, "闯关提问（用中文含义问英文）"),

    # ---- 第 3 关 orange（l3） ----
    ("en_word_orange", "Orange.", VOICE_EN_TEACHER, 2, -1, None, "老师范读单词"),
    ("zh_word_orange", "橙子。", VOICE_ZH, 1, -1, "story", "单词中文翻译"),
    ("en_l3_title", "The Orange Tree.", VOICE_EN_TITLE, 2, -1, None, "短剧英文标题"),
    ("en_l3_01", "This is an orange.", VOICE_EN_LUCY, 2, -1, None, "露西：这是一个橙子"),
    ("zh_l3_01", "这是一个橙子。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_l3_02", "Yum! I am eating an orange.", VOICE_EN_LUCY, 2, -1, None, "露西：我在吃橙子"),
    ("zh_l3_02", "嗯，真好吃！我在吃一个橙子。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_l3_03", "I like oranges.", VOICE_EN_LUCY, 2, -1, None, "露西：我喜欢橙子"),
    ("zh_l3_03", "我喜欢橙子。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_quiz_orange", "橙子用英语怎么读呢？", VOICE_ZH, 1, -1, None, "闯关提问（用中文含义问英文）"),

    # ---- 第 4 关 pear（l4） ----
    # 注："Pear." 单独成句会被 TTS 读成拼读且带长停顿（5s+），改读 "A pear." 自然清晰
    ("en_word_pear", "A pear.", VOICE_EN_TEACHER, 2, -1, None, "老师范读单词"),
    ("zh_word_pear", "梨。", VOICE_ZH, 1, -1, "story", "单词中文翻译"),
    ("en_l4_title", "The Pear Tree.", VOICE_EN_TITLE, 2, -1, None, "短剧英文标题"),
    ("en_l4_01", "This is a pear.", VOICE_EN_LUCY, 2, -1, None, "露西：这是一个梨"),
    ("zh_l4_01", "这是一个梨。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_l4_02", "Yum! I am eating a pear.", VOICE_EN_LUCY, 2, -1, None, "露西：我在吃梨"),
    ("zh_l4_02", "嗯，真好吃！我在吃一个梨。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_l4_03", "I like pears.", VOICE_EN_LUCY, 2, -1, None, "露西：我喜欢梨"),
    ("zh_l4_03", "我喜欢梨。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_quiz_pear", "梨用英语怎么读呢？", VOICE_ZH, 1, -1, None, "闯关提问（用中文含义问英文）"),

    # ---- 第 5 关 grape（l5） ----
    ("en_word_grape", "Grape.", VOICE_EN_TEACHER, 2, -1, None, "老师范读单词"),
    ("zh_word_grape", "葡萄。", VOICE_ZH, 1, -1, "story", "单词中文翻译"),
    ("en_l5_title", "The Grape Vine.", VOICE_EN_TITLE, 2, -1, None, "短剧英文标题"),
    ("en_l5_01", "This is a grape.", VOICE_EN_LUCY, 2, -1, None, "露西：这是一颗葡萄"),
    ("zh_l5_01", "这是一颗葡萄。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_l5_02", "Yum! I am eating grapes.", VOICE_EN_LUCY, 2, -1, None, "露西：我在吃葡萄"),
    ("zh_l5_02", "嗯，真好吃！我在吃葡萄。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_l5_03", "I like grapes.", VOICE_EN_LUCY, 2, -1, None, "露西：我喜欢葡萄"),
    ("zh_l5_03", "我喜欢葡萄。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_quiz_grape", "葡萄用英语怎么读呢？", VOICE_ZH, 1, -1, None, "闯关提问（用中文含义问英文）"),

    # ---- 第 6 关 peach（l6） ----
    ("en_word_peach", "Peach.", VOICE_EN_TEACHER, 2, -1, None, "老师范读单词"),
    ("zh_word_peach", "桃子。", VOICE_ZH, 1, -1, "story", "单词中文翻译"),
    ("en_l6_title", "The Peach Tree.", VOICE_EN_TITLE, 2, -1, None, "短剧英文标题"),
    ("en_l6_01", "This is a peach.", VOICE_EN_LUCY, 2, -1, None, "露西：这是一个桃子"),
    ("zh_l6_01", "这是一个桃子。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_l6_02", "Yum! I am eating a peach.", VOICE_EN_LUCY, 2, -1, None, "露西：我在吃桃子"),
    ("zh_l6_02", "嗯，真好吃！我在吃一个桃子。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_l6_03", "I like peaches.", VOICE_EN_LUCY, 2, -1, None, "露西：我喜欢桃子"),
    ("zh_l6_03", "我喜欢桃子。", VOICE_ZH, 1, -1, "story", "旁白翻译"),
    ("en_quiz_peach", "桃子用英语怎么读呢？", VOICE_ZH, 1, -1, None, "闯关提问（用中文含义问英文）"),
]

# ---- 第 7~21 关（颜色 / 彩虹 / 动物）----
# (关号 n, id, 英文单词朗读, 中文单词朗读, 标题英文, 标题中文, 三句 (en, zh) 列表, 闯关提问中文)
NEW_LESSONS = [
    (7, "red", "Red.", "红色。", "Red Balloons.", "红气球",
     [("This is red.", "这是红色。"), ("The balloon is red.", "气球是红色的。"), ("I like red.", "我喜欢红色。")],
     "红色用英语怎么读呢？"),
    (8, "yellow", "Yellow.", "黄色。", "Yellow Balloons.", "黄气球",
     [("This is yellow.", "这是黄色。"), ("The balloon is yellow.", "气球是黄色的。"), ("I like yellow.", "我喜欢黄色。")],
     "黄色用英语怎么读呢？"),
    (9, "blue", "Blue!", "蓝色。", "Blue Balloons.", "蓝气球",
     [("This is blue.", "这是蓝色。"), ("The balloon is blue.", "气球是蓝色的。"), ("I like blue!", "我喜欢蓝色。")],
     "蓝色用英语怎么读呢？"),
    (10, "green", "Green.", "绿色。", "Green Balloons.", "绿气球",
     [("This is green.", "这是绿色。"), ("The balloon is green.", "气球是绿色的。"), ("I like green.", "我喜欢绿色。")],
     "绿色用英语怎么读呢？"),
    (11, "pink", "Pink.", "粉色。", "Pink Balloons.", "粉气球",
     [("This is pink.", "这是粉色。"), ("The balloon is pink.", "气球是粉色的。"), ("I like pink.", "我喜欢粉色。")],
     "粉色用英语怎么读呢？"),
    (12, "purple", "Purple.", "紫色。", "Purple Balloons.", "紫气球",
     [("This is purple.", "这是紫色。"), ("The balloon is purple.", "气球是紫色的。"), ("I like purple.", "我喜欢紫色。")],
     "紫色用英语怎么读呢？"),
    (13, "white", "White.", "白色。", "White Balloons.", "白气球",
     [("This is white.", "这是白色。"), ("The balloon is white.", "气球是白色的。"), ("I like white.", "我喜欢白色。")],
     "白色用英语怎么读呢？"),
    (14, "rainbow", "Rainbow!", "彩虹。", "The Rainbow.", "彩虹",
     [("Look! A rainbow!", "看！一道彩虹！"), ("It has many colors.", "它有很多种颜色。"), ("I love the rainbow.", "我爱彩虹。")],
     "彩虹用英语怎么读呢？"),
    (15, "cat", "Cat.", "猫。", "The Little Cat.", "小猫",
     [("This is a cat.", "这是一只猫。"), ("The cat says meow.", "小猫喵喵叫。"), ("I like cats.", "我喜欢猫。")],
     "猫用英语怎么读呢？"),
    (16, "dog", "Dog.", "狗。", "The Little Dog.", "小狗",
     [("This is a dog.", "这是一只狗。"), ("The dog says woof.", "小狗汪汪叫。"), ("I like dogs.", "我喜欢狗。")],
     "狗用英语怎么读呢？"),
    (17, "bird", "Bird.", "鸟。", "The Little Bird.", "小鸟",
     [("This is a bird.", "这是一只鸟。"), ("The bird can fly.", "小鸟会飞。"), ("I like birds.", "我喜欢鸟。")],
     "鸟用英语怎么读呢？"),
    (18, "fish", "Fish.", "鱼。", "The Little Fish.", "小鱼",
     [("This is a fish.", "这是一条鱼。"), ("The fish can swim.", "小鱼会游。"), ("I like fish.", "我喜欢鱼。")],
     "鱼用英语怎么读呢？"),
    (19, "duck", "Duck.", "鸭子。", "The Little Duck.", "小鸭",
     [("This is a duck.", "这是一只鸭子。"), ("The duck says quack.", "鸭子嘎嘎叫。"), ("I like ducks.", "我喜欢鸭子。")],
     "鸭子用英语怎么读呢？"),
    (20, "rabbit", "Rabbit.", "兔子。", "The Little Rabbit.", "小兔",
     [("This is a rabbit.", "这是一只兔子。"), ("The rabbit can hop.", "兔子会蹦蹦跳。"), ("I like rabbits.", "我喜欢兔子。")],
     "兔子用英语怎么读呢？"),
    (21, "panda", "Panda.", "熊猫。", "The Little Panda.", "熊猫",
     [("This is a panda.", "这是一只熊猫。"), ("The panda eats bamboo.", "熊猫爱吃竹子。"), ("I like pandas.", "我喜欢熊猫。")],
     "熊猫用英语怎么读呢？"),
]

for n, lid, w_en, w_zh, title_en, title_zh, lines, quiz in NEW_LESSONS:
    LINES += [
        ("en_word_%s" % lid, w_en, VOICE_EN_TEACHER, 2, -1, None, "老师范读单词"),
        ("zh_word_%s" % lid, w_zh, VOICE_ZH, 1, -1, "story", "单词中文翻译"),
        ("en_l%d_title" % n, title_en, VOICE_EN_TITLE, 2, -1, None, "短剧英文标题"),
    ]
    for k, (en, zh) in enumerate(lines, 1):
        LINES.append(("en_l%d_%02d" % (n, k), en, VOICE_EN_LUCY, 2, -1, None, "露西台词 %d" % k))
        LINES.append(("zh_l%d_%02d" % (n, k), zh, VOICE_ZH, 1, -1, "story", "旁白翻译 %d" % k))
    LINES.append(("en_quiz_%s" % lid, quiz, VOICE_ZH, 1, -1, None, "闯关提问（用中文含义问英文）"))

# ---- 第 22~100 关（扩展数据源：assets/english_lessons_ext.py）----
import os as _os
import sys as _sys
_sys.path.insert(0, _os.path.dirname(_os.path.abspath(__file__)))
from english_lessons_ext import EXT_LESSONS

for L in EXT_LESSONS:
    n = L["n"]
    lid = L["id"]
    title_en = L["title_en"]
    if title_en[-1] not in ".!?":
        title_en += "."
    LINES += [
        ("en_word_%s" % lid, L["word_en"], VOICE_EN_TEACHER, 2, -1, None, "老师范读单词"),
        ("zh_word_%s" % lid, L["zh"] + "。", VOICE_ZH, 1, -1, "story", "单词中文翻译"),
        ("en_l%d_title" % n, title_en, VOICE_EN_TITLE, 2, -1, None, "短剧英文标题"),
    ]
    for k, (en, zh) in enumerate(L["lines"], 1):
        LINES.append(("en_l%d_%02d" % (n, k), en, VOICE_EN_LUCY, 2, -1, None, "露西台词 %d" % k))
        LINES.append(("zh_l%d_%02d" % (n, k), zh, VOICE_ZH, 1, -1, "story", "旁白翻译 %d" % k))
    LINES.append(("en_quiz_%s" % lid, L["quiz"], VOICE_ZH, 1, -1, None, "闯关提问（用中文含义问英文）"))

TRIM_FILTER = (
    "silenceremove=start_periods=1:start_duration=0.05:start_threshold=-45dB:detection=peak,"
    "areverse,"
    "silenceremove=start_periods=1:start_duration=0.05:start_threshold=-45dB:detection=peak,"
    "areverse,"
    "adelay=80|80,apad=pad_dur=0.18"
)


def duration(path):
    out = subprocess.check_output([
        "ffprobe", "-v", "error", "-show_entries", "format=duration",
        "-of", "csv=p=0", path
    ]).decode().strip()
    return float(out)


def synth_one(name, text, voice, lang, speed, emotion, desc):
    raw = os.path.join("/tmp", "en_tts_%s_raw.mp3" % name)
    dst = os.path.join(OUT, name + ".mp3")
    cmd = [
        sys.executable, TTS, text, "-o", raw,
        "--voice-type", voice,
        "--primary-language", str(lang),
        "--speed", str(speed),
        "--sample-rate", "24000",
    ]
    if emotion:
        cmd += ["--emotion", emotion]
    res = subprocess.run(cmd, capture_output=True, text=True)
    if res.returncode != 0 or "[错误]" in (res.stdout + res.stderr) or not os.path.exists(raw):
        print("[失败] %s: %s %s" % (name, res.stdout[-300:], res.stderr[-300:]))
        return False
    subprocess.check_call([
        "ffmpeg", "-hide_banner", "-loglevel", "error", "-y", "-i", raw,
        "-af", TRIM_FILTER, "-codec:a", "libmp3lame", "-b:a", "48k",
        "-ar", "24000", "-ac", "1", dst
    ])
    os.remove(raw)
    size = os.path.getsize(dst)
    dur = duration(dst)
    print("[OK] %-16s %5.2fs %6dB  %s" % (name, dur, size, desc))
    return size > 1500


def write_wav(path, samples, rate=44100):
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(rate)
        w.writeframes(b"".join(struct.pack("<h", max(-32767, min(32767, int(s * 32767)))) for s in samples))


def sfx_from_samples(name, samples, rate=44100):
    wav = "/tmp/%s.wav" % name
    dst = os.path.join(OUT, name + ".mp3")
    write_wav(wav, samples, rate)
    subprocess.check_call([
        "ffmpeg", "-hide_banner", "-loglevel", "error", "-y", "-i", wav,
        "-codec:a", "libmp3lame", "-b:a", "64k", "-ar", "44100", "-ac", "1", dst
    ])
    os.remove(wav)
    print("[OK] %-16s %5.2fs %6dB  (音效)" % (name, duration(dst), os.path.getsize(dst)))


def gen_sfx():
    rate = 44100
    random.seed(7)

    # 1) 清脆铃音：单词卡出现 / 倒计时结束
    dur = 0.75
    n = int(rate * dur)
    buf = []
    for i in range(n):
        t = i / rate
        env = math.exp(-t * 5.5)
        s = 0.55 * env * (
            math.sin(2 * math.pi * 1318.5 * t)
            + 0.45 * math.sin(2 * math.pi * 1975.5 * t)
            + 0.18 * math.sin(2 * math.pi * 2637.0 * t)
        )
        buf.append(s * min(1.0, t / 0.012))
    sfx_from_samples("en_sfx_chime", buf, rate)

    # 2) 转场扫风：白噪声带通由低到高再收尾
    dur = 0.75
    n = int(rate * dur)
    buf = []
    lp = 0.0
    for i in range(n):
        t = i / rate
        x = t / dur
        env = math.sin(math.pi * x) ** 1.6
        noise = random.uniform(-1, 1)
        cutoff = 0.02 + 0.16 * math.sin(math.pi * x)
        lp += cutoff * (noise - lp)
        buf.append(lp * env * 0.9)
    sfx_from_samples("en_sfx_whoosh", buf, rate)

    # 3) 咬苹果：几段短促脆响
    dur = 0.42
    n = int(rate * dur)
    buf = [0.0] * n
    for start, length, amp in [(0.00, 0.055, 1.0), (0.085, 0.05, 0.72), (0.165, 0.06, 0.9), (0.24, 0.045, 0.55)]:
        s0 = int(start * rate)
        ln = int(length * rate)
        for j in range(ln):
            if s0 + j >= n:
                break
            x = j / ln
            env = math.exp(-x * 7.0) * min(1.0, x * 30)
            buf[s0 + j] += amp * env * random.uniform(-1, 1) * 0.8
    # 轻微低频“咔嚓”感
    for i in range(n):
        t = i / rate
        buf[i] += 0.22 * math.exp(-t * 16) * math.sin(2 * math.pi * 190 * t)
    sfx_from_samples("en_sfx_crunch", buf, rate)

    # 4) 苹果落地/弹跳：柔和闷响
    dur = 0.26
    n = int(rate * dur)
    buf = []
    for i in range(n):
        t = i / rate
        f = 150 * math.exp(-t * 9) + 55
        env = math.exp(-t * 14)
        buf.append(0.8 * env * math.sin(2 * math.pi * f * t))
    sfx_from_samples("en_sfx_thud", buf, rate)


def main():
    os.makedirs(OUT, exist_ok=True)
    if not TTS or not os.path.exists(TTS):
        print("找不到 TTS 脚本，请设置环境变量 TTS_SCRIPT")
        sys.exit(1)
    if not (VOICE_EN_TEACHER and VOICE_EN_TITLE and VOICE_ZH):
        print("请设置音色环境变量 TTS_VOICE_EN_TEACHER、TTS_VOICE_EN_TITLE、TTS_VOICE_ZH（可选 TTS_VOICE_EN_LUCY）")
        sys.exit(1)
    force = "--force" in sys.argv
    workers = 1
    if "--workers" in sys.argv:
        workers = max(1, int(sys.argv[sys.argv.index("--workers") + 1]))
    todo = []
    for item in LINES:
        name = item[0]
        dst = os.path.join(OUT, name + ".mp3")
        if not force and os.path.exists(dst) and os.path.getsize(dst) > 1500:
            print("[跳过] %-16s 已存在 %.2fs" % (name, duration(dst)), flush=True)
            continue
        todo.append(item)
    print("待生成 %d 条，并行 %d" % (len(todo), workers), flush=True)
    if workers <= 1:
        results = [synth_one(*it) for it in todo]
    else:
        from concurrent.futures import ThreadPoolExecutor
        with ThreadPoolExecutor(max_workers=workers) as ex:
            results = list(ex.map(lambda it: synth_one(*it), todo))
    ok = all(results) if results else True
    if force or not all(os.path.exists(os.path.join(OUT, n + ".mp3")) for n in
                        ["en_sfx_chime", "en_sfx_whoosh", "en_sfx_crunch", "en_sfx_thud"]):
        gen_sfx()
    print("完成" if ok else "有失败项", flush=True)
    sys.exit(0 if ok else 1)


if __name__ == "__main__":
    main()

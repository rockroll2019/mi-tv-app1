#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
英语大类音频生成脚本（第一关 apple）。

音色约定（外部 TTS VoiceType）：
  英语老师 / 露西（Lucy）：403006  YunMia（超自然 2.0 · 美音女助手）
  英文标题 / 男声备选：      403007  YunLeo（超自然 2.0 · 美音男助手）
  英文备选男声：             501008  WeJames（大模型）
  英文备选女声：             501009  WeWinny（大模型）
  中文旁白（本大类统一）：    601009  爱小芊（多情感大模型女声）
  中文童声备选：             101015  智萌（精品男童声）
  中文女声备选：             603007  邻家女孩（超自然）

凭据由外部 TTS 技能脚本自行读取（<TTS 凭据文件>），
本脚本不保存任何密钥。生成后调用 ffmpeg 裁掉首尾静音，便于动画与语音对时。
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
TTS = os.path.expanduser("$TTS_SCRIPT")

VOICE_EN_TEACHER = "403006"   # YunMia
VOICE_EN_LUCY = "403006"      # 与老师同一音色，稍作区分：露西台词用原速
VOICE_EN_TITLE = "403007"     # YunLeo
VOICE_ZH = "601009"           # 爱小芊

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
]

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
    if not os.path.exists(TTS):
        print("找不到外部 TTS 脚本:", TTS)
        sys.exit(1)
    force = "--force" in sys.argv
    ok = True
    for item in LINES:
        name = item[0]
        dst = os.path.join(OUT, name + ".mp3")
        if not force and os.path.exists(dst) and os.path.getsize(dst) > 1500:
            print("[跳过] %-16s 已存在 %.2fs" % (name, duration(dst)))
            continue
        if not synth_one(*item):
            ok = False
    if force or not all(os.path.exists(os.path.join(OUT, n + ".mp3")) for n in
                        ["en_sfx_chime", "en_sfx_whoosh", "en_sfx_crunch", "en_sfx_thud"]):
        gen_sfx()
    print("完成" if ok else "有失败项")
    sys.exit(0 if ok else 1)


if __name__ == "__main__":
    main()

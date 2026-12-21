#!/usr/bin/env python3
"""按 Lessons.kt 批量生成汉字讲解音频（缺哪个补哪个）。

文本格式与现有音频保持一致：`<字>，读<pinyin>，<meaning>`
例如：天，读tiān，天空的天。抬头看一看，蓝蓝的天空。

用法：
    python3 assets/gen_learn_audio.py            # 补齐缺失
    python3 assets/gen_learn_audio.py --force 五  # 强制重生成某字
"""
import os
import re
import subprocess
import sys
from concurrent.futures import ThreadPoolExecutor, as_completed

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..'))
LESSONS_KT = os.path.join(
    ROOT, 'app', 'src', 'main', 'java', 'com', 'workbuddy', 'mitvlearn', 'Lessons.kt'
)
OUT = os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'audio')
# 外部 TTS 命令行工具与参数由环境变量提供（仓库不保存凭据）
TTS = os.environ.get('TTS_SCRIPT', '').strip()
MODEL = os.environ.get('TTS_MODEL', '').strip()
VOICE = os.environ.get('TTS_VOICE', '').strip()
RATE, PITCH, VOLUME = '0.92', '1.0', '58'


def load_lessons():
    text = open(LESSONS_KT, encoding='utf-8').read()
    items = []
    for m in re.finditer(r'\n        Lesson\(\n(.*?)\n        \)(?:,|\n)', text, re.S):
        block = m.group(1)

        def field(name):
            fm = re.search(name + r'\s*=\s*"([^"]*)"', block)
            return fm.group(1) if fm else None

        char, pinyin, meaning, audio = field('char'), field('pinyin'), field('meaning'), field('audio')
        if char and pinyin and meaning and audio:
            items.append({'char': char, 'pinyin': pinyin, 'meaning': meaning, 'audio': audio})
    return items


def synth(item):
    out = os.path.join(OUT, item['audio'] + '.mp3')
    text = '%s，读%s，%s' % (item['char'], item['pinyin'], item['meaning'])
    cmd = [
        sys.executable, TTS, text,
        '--model', MODEL, '--voice', VOICE,
        '--rate', RATE, '--pitch', PITCH, '--volume', VOLUME,
        '--output', out,
    ]
    last = ''
    for _ in range(2):
        r = subprocess.run(cmd, capture_output=True, text=True)
        if r.returncode == 0 and os.path.isfile(out) and os.path.getsize(out) > 3000:
            return item, None
        last = (r.stderr or r.stdout or '').strip().splitlines()[-1:] or ['unknown']
        last = last[0]
    return item, last


def main():
    if not (TTS and os.path.isfile(TTS) and MODEL and VOICE):
        raise SystemExit('请设置 TTS_SCRIPT（TTS 脚本路径）、TTS_MODEL 与 TTS_VOICE 环境变量')
    os.makedirs(OUT, exist_ok=True)
    lessons = load_lessons()
    assert len(lessons) == 100, 'Lesson 数量应为 100，实际 %d' % len(lessons)
    force = set(sys.argv[2:]) if len(sys.argv) > 2 and sys.argv[1] == '--force' else set()
    todo = [
        it for it in lessons
        if it['char'] in force or not os.path.isfile(os.path.join(OUT, it['audio'] + '.mp3'))
    ]
    print('共 %d 关，待生成 %d 条音频' % (len(lessons), len(todo)))
    if not todo:
        return
    failed = []
    done = 0
    with ThreadPoolExecutor(max_workers=3) as pool:
        futs = [pool.submit(synth, it) for it in todo]
        for f in as_completed(futs):
            item, err = f.result()
            done += 1
            if err:
                failed.append((item['audio'], err))
                print('[失败 %d/%d] %s %s: %s' % (done, len(todo), item['char'], item['audio'], err))
            else:
                print('[完成 %d/%d] %s -> %s.mp3' % (done, len(todo), item['char'], item['audio']))
    if failed:
        print('有 %d 条失败：' % len(failed))
        for name, err in failed:
            print('  -', name, err)
        sys.exit(1)
    print('全部生成完成')


if __name__ == '__main__':
    main()

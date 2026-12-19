#!/usr/bin/env python3
"""把 hanzi-writer-data 的标准笔顺数据转换为 App 可用的归一化坐标。

数据源：`assets/hanzi/package/<汉字>.json`（hanzi-writer-data）
字表：`app/.../Lessons.kt` 中 Lesson 的 char 与 audio（learn_<name>），
      输出文件名即 `<name>.json`，同时生成 `index.json`（字 -> 文件名）供 App 读取。

原始坐标系：1024x1024 网格，原点左下、y 轴向上，字顶约 y=900、基线 y=0。
输出坐标系：0..1，原点左上、y 轴向下，统一映射到「米字格」内（留边距）。
"""
import json
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, 'package')
OUT = os.path.abspath(os.path.join(HERE, '..', '..', 'app', 'src', 'main', 'assets', 'hanzi'))
LESSONS_KT = os.path.abspath(
    os.path.join(HERE, '..', '..', 'app', 'src', 'main', 'java', 'com', 'workbuddy', 'mitvlearn', 'Lessons.kt')
)

ARG_COUNT = {'M': 2, 'L': 2, 'Q': 4, 'C': 6, 'Z': 0}


def load_lessons():
    """从 Lessons.kt 解析顺次排列的字表、拼音文件名与笔画数。"""
    text = open(LESSONS_KT, encoding='utf-8').read()
    items = []
    for m in re.finditer(r'\n        Lesson\(\n(.*?)\n        \)(?:,|\n)', text, re.S):
        block = m.group(1)

        def field(name, pattern=r'"([^"]*)"'):
            fm = re.search(name + r'\s*=\s*' + pattern, block)
            return fm.group(1) if fm else None

        char = field('char')
        audio = field('audio')
        strokes = field('strokeCount', r'(\d+)')
        if not char or not audio or not strokes:
            continue
        items.append({
            'char': char,
            'audio': audio,
            'name': audio.split('learn_', 1)[-1],
            'strokeCount': int(strokes),
            'pinyin': field('pinyin'),
        })
    return items


def nx(x):
    return 0.05 + (x / 1024.0) * 0.90


def ny(y):
    return 0.06 + ((900.0 - y) / 900.0) * 0.88


def fmt(v):
    return ('%.4f' % v).rstrip('0').rstrip('.')


def convert_path(d):
    tokens = d.replace(',', ' ').split()
    out = []
    i = 0
    while i < len(tokens):
        cmd = tokens[i].upper()
        n = ARG_COUNT[cmd]
        i += 1
        if n == 0:
            out.append('Z')
            continue
        args = [float(t) for t in tokens[i:i + n]]
        i += n
        pts = []
        for j in range(0, n, 2):
            pts.append(fmt(nx(args[j])) + ' ' + fmt(ny(args[j + 1])))
        out.append(cmd + ' ' + ' '.join(pts))
    return ' '.join(out)


def main():
    os.makedirs(OUT, exist_ok=True)
    lessons = load_lessons()
    chars = [x['char'] for x in lessons]
    names = [x['name'] for x in lessons]
    assert len(lessons) == 100, 'Lesson 数量应为 100，实际 %d' % len(lessons)
    assert len(set(chars)) == len(chars), '存在重复汉字'
    assert len(set(names)) == len(names), '存在重复音频/笔顺名: %s' % names

    index = {}
    errors = []
    for item in lessons:
        ch, name = item['char'], item['name']
        src = os.path.join(SRC, ch + '.json')
        if not os.path.isfile(src):
            errors.append('%s: 缺少笔顺源数据' % ch)
            continue
        raw = json.load(open(src, encoding='utf-8'))
        if len(raw['strokes']) != item['strokeCount']:
            errors.append('%s(%s): strokeCount=%d，实际笔顺 %d 笔' % (
                ch, item['pinyin'], item['strokeCount'], len(raw['strokes'])))
            continue
        data = {
            'char': ch,
            'strokes': [convert_path(s) for s in raw['strokes']],
            'medians': [
                [[round(nx(x), 4), round(ny(y), 4)] for x, y in m]
                for m in raw['medians']
            ],
        }
        dst = os.path.join(OUT, name + '.json')
        with open(dst, 'w', encoding='utf-8') as f:
            json.dump(data, f, ensure_ascii=False, separators=(',', ':'))
        index[ch] = name
        print('%s -> %s (%d bytes, %d strokes)' % (ch, dst, os.path.getsize(dst), len(data['strokes'])))

    if errors:
        print('\n校验失败:')
        for e in errors:
            print('  -', e)
        sys.exit(1)

    # 清理不再使用的旧笔顺文件
    keep = {name + '.json' for name in names} | {'index.json'}
    for fn in os.listdir(OUT):
        if fn.endswith('.json') and fn not in keep:
            os.remove(os.path.join(OUT, fn))
            print('删除旧文件:', fn)

    with open(os.path.join(OUT, 'index.json'), 'w', encoding='utf-8') as f:
        json.dump(index, f, ensure_ascii=False, separators=(',', ':'))
    print('\n共生成 %d 个字的笔顺数据与 index.json' % len(index))


if __name__ == '__main__':
    main()

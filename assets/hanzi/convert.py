#!/usr/bin/env python3
"""把 hanzi-writer-data 的标准笔顺数据转换为 App 可用的归一化坐标。

原始坐标系：1024x1024 网格，原点左下、y 轴向上，字顶约 y=900、基线 y=0。
输出坐标系：0..1，原点左上、y 轴向下，统一映射到「米字格」内（留边距）。
"""
import json
import os
import sys

SRC = os.path.join(os.path.dirname(__file__), 'package')
OUT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..', 'app', 'src', 'main', 'assets', 'hanzi'))
CHARS = {
    '天': 'tian',
    '地': 'di',
    '人': 'ren',
    '你': 'ni',
    '我': 'wo',
    '他': 'ta',
    '一': 'yi',
    '二': 'er',
    '三': 'san',
    '四': 'si',
}

ARG_COUNT = {'M': 2, 'L': 2, 'Q': 4, 'C': 6, 'Z': 0}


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
    for ch, name in CHARS.items():
        raw = json.load(open(os.path.join(SRC, ch + '.json'), encoding='utf-8'))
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
        print('%s -> %s (%d bytes, %d strokes)' % (ch, dst, os.path.getsize(dst), len(data['strokes'])))


if __name__ == '__main__':
    main()

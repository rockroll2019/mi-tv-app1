#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""歌曲（童谣）选篇配置（唯一数据源）。

素材目录由环境变量 SONGS_SRC 指定（目录内每个童谣工程含 lyric_timeline.json
与 voices/ 音轨），仓库不包含原始素材与视频工程。

每首童谣字段：
  id / title / subtitle   应用内的标识、标题与副标题
  ep                      素材工程目录名
  audio                   相对素材工程目录的成品音轨（用于转码）
  scene                   动画分镜标识（与 SongStageView 对应）
  lines                   逐句歌词（与 lyric_timeline.json 的 l01.. 顺序一一对应）

后续增删童谣只改本文件，再运行：
  python3 assets/gen_songs_content.py        # 生成 Songs.kt 并转码音频
"""
from __future__ import annotations

import os

SOURCE_DIR = os.environ.get("SONGS_SRC", "").strip()

# 首批试点 2 首；顺序即首页与连播顺序
SONGS = [
    {
        "id": "shengxiao",
        "title": "十二生肖歌",
        "subtitle": "十二生肖排队唱童谣",
        "ep": "papercraft_shengxiao",
        "audio": "voices/song_v2.mp3",
        "scene": "shengxiao",
        "lines": [
            "老鼠前面走",
            "跟着老黄牛",
            "老虎一声吼",
            "兔子抖三抖",
            "天上龙在游",
            "草里蛇在扭",
            "马儿过山沟",
            "碰见羊老头",
            "猴子翻筋斗",
            "金鸡喊加油",
            "黄狗半夜守门口",
            "肥猪整天睡不够",
        ],
    },
    {
        "id": "tongyao",
        "title": "一园青菜成了精",
        "subtitle": "一把蔬菜演出的热闹戏",
        "ep": "papercraft_tongyao",
        "audio": "voices/song2_v2.mp3",
        "scene": "tongyao",
        "lines": [
            "出了城门往正东",
            "一园青菜成了精",
            "绿头萝卜坐大殿",
            "红头萝卜掌正宫",
            "豆芽菜跪下奏一本",
            "胡萝卜挂帅去出征",
            "小葱使的银杆枪",
            "韭菜使的两刃锋",
            "打得辣椒满身红",
            "打得茄子一身紫",
            "打得大蒜裂了瓣",
            "打得黄瓜上下青",
        ],
    },
]

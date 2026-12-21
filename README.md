# 宝宝识字 · 小米电视学习 App

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%206.0%2B%20%C2%B7%20Android%20TV-brightgreen.svg)](#环境要求)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.8-7F52FF.svg)](https://kotlinlang.org/)
[![Version](https://img.shields.io/badge/version-1.3.0-orange.svg)](CHANGELOG.md)

面向学龄前儿童（3–6 岁）的电视端学习应用：**识字 100 关 + 英语 100 关 + 古诗词 38 关 + 蒙学 32 关，共 270 关**，另有 **2 首纸艺童谣动画**（《十二生肖歌》《一园青菜成了精》，试点）。
全程用遥控器操作，学习内容与语音全部离线内置（2,034 条 mp3，约 34 MB），**无广告、无账号、不申请任何权限（包括网络权限）**。

界面为宣纸暖底 + 大圆角白卡，所有插画、角色、动画均由 Kotlin Canvas 纯代码绘制，不使用第三方图片素材；支持 Android 6.0（API 23）及以上，在小米电视 4（Android 6.0.1，1920×1080）上完成真机验收。

---

## 下载安装

不想自己构建？直接下载签名正式版安装包（约 36 MB，支持 Android 6.0 及以上电视 / 盒子）：

| 版本 | 安装包 | 大小 | 发布日期 |
| --- | --- | --- | --- |
| **v1.3.0（最新）** | [`releases/baobao-shizi-v1.3.0.apk`](releases/baobao-shizi-v1.3.0.apk) | 35.8 MB | 2026-12-21 |

- 在 GitHub 上打开上面的链接后，点击文件页面右上角的 **Download / Raw** 即可下载；校验值、签名指纹与历史版本见 [`releases/README.md`](releases/README.md)。
- 安装：`adb connect <电视IP>:5555 && adb install releases/baobao-shizi-v1.3.0.apk`，或把 APK 拷到 U 盘在电视文件管理器中安装（详见[安装到电视 / 设备](#安装到电视--设备)）。
- 正式版使用项目发布密钥签名（私钥不入库）；若电视上装过自行构建的 debug 包，需先卸载再安装正式版（签名不同不能覆盖，卸载会清空应用内进度）。

---

## 目录

- [下载安装](#下载安装)
- [功能总览](#功能总览)
- [界面截图](#界面截图)
- [玩法说明](#玩法说明)
- [快速开始](#快速开始)
- [项目结构](#项目结构)
- [内容与音频](#内容与音频)
- [文档](#文档)
- [已知限制](#已知限制)
- [许可证与素材声明](#许可证与素材声明)

---

## 功能总览

| 模块 | 关卡 | 内容 | 学习模式 | 闯关模式 |
| --- | --- | --- | --- | --- |
| **识字** | 100 关 | 天地人你我他一二三四…共 100 个常用字，含拼音、字形拆解、记忆小提示、场景插图 | 老师语音讲解 + 米字格笔顺书写动画 + 场景图，小黑猫陪伴 | 听读音看拼音选字，答对加星、猫咪表情反馈 |
| **英语** | 100 关 | 14 个类别：水果、颜色、彩虹、动物、数字、形状、家人、身体、食物、交通、学习用品、家居、自然、玩具 | 情景单词卡 + 露西（Lucy）情景短剧，中英对照，可关中文翻译 | 提问「××用英语怎么读呢？」→ 中文短剧逐句定格跟读 → 家长/孩子判对错 |
| **古诗词** | 38 关 | 学龄前最常见的篇目：静夜思、咏鹅、画、风、春晓、咏柳、江雪、梅花、小池、村居、登鹳雀楼、望庐山瀑布、元日、清明、草（节选）、游子吟、相思、山村咏怀…全部带拼音 | 逐行朗读，当前行高亮；超过 4 行自动分两列；支持「听解读」 | 一行一题：提示开时先读前两个字并高亮，小朋友接后面的内容，家长判对错 |
| **蒙学** | 32 关 | 三字经 3 关、弟子规 7 关、小儿语 15 关、笠翁对韵 6 关，全部带拼音 | 同上 | 同上（笠翁对韵暂无解读，按钮置灰） |
| **设置** | — | 护眼亮度（应用内 10 档压暗） | — | — |
| **歌曲（童谣）** | 2 首试点 | 《十二生肖歌》《一园青菜成了精》两首传统童谣，纯汉字逐句字幕 | 纸艺风格 Canvas 动画（十二生肖排队唱 / 菜园四色混战），字幕与动画由同一条音轨时间轴驱动 | —（播放页：确认暂停/继续、←→ 切歌、↓ 重听） |

其他细节：

- **星星与进度**：每关首次通过 +1 颗星，进度、星星、最近进入的关卡均本地持久化（`SharedPreferences`）；童谣首次听完一首同样 +1 颗星。
- **听解读**：古诗逐句讲解、蒙学段落讲解；自动连播，↑ / ↓ 换段，「确定」重听本段，「返回」回到诗文并恢复原来的学习 / 闯关状态。
- **闯关提示开关**：控制闯关时是否由系统先读前两个字。首页有卡片，**关卡内顶部也有「提示：开 / 关」按钮可一键切换**，两边共用同一持久化状态。
- **分页关卡网格**：每页 10 关（识字 10 页、英语 10 页、古诗词与蒙学各 4 页），遥控器左右翻页。
- **主界面 2×3 六卡**：识字、英语、古诗词、蒙学、歌曲、设置，完整的方向键焦点导航与返回焦点记忆；底部文案「识字 100 关 · 英语 100 关 · 古诗词 38 关 · 蒙学 32 关 · 童谣 2 首」。

---

## 界面截图

### 主界面与各模块首页

| 主界面（2×3 六卡） | 识字乐园 | 英语乐园 |
| --- | --- | --- |
| ![主界面](docs/images/main.png) | ![识字乐园](docs/images/literacy-home.png) | ![英语乐园](docs/images/english-home.png) |

| 古诗词乐园 | 蒙学乐园 | 古诗词 · 学习模式 |
| --- | --- | --- |
| ![古诗词乐园](docs/images/classics-home.png) | ![蒙学乐园](docs/images/classics-home-mengxue.png) | ![古诗词学习模式](docs/images/classics-learn.png) |

### 学习场景

| 识字：老师讲解 + 笔顺 + 插图 | 英语：情景短剧 | 蒙学：8 行两列排版 |
| --- | --- | --- |
| ![识字关卡](docs/images/literacy-lesson.png) | ![英语关卡](docs/images/english-lesson.png) | ![蒙学学习模式](docs/images/classics-learn-columns.png) |

### 古诗词 / 蒙学：听解读与闯关

| 听解读（自动连播） | 闯关：提示开（前两字高亮） | 答对：整行变绿 | 整关完成：加 1 星 |
| --- | --- | --- | --- |
| ![听解读](docs/images/classics-explain.png) | ![闯关提示开](docs/images/classics-quiz-hint.png) | ![闯关答对](docs/images/classics-quiz-correct.png) | ![整关完成](docs/images/classics-quiz-done.png) |

> 以上截图取自真机验收归档（`assets/screenshots/`，不入库；README 用图在 `docs/images/`）；各截图对应的验收项见 `docs/DEV_NOTES.md` §9 的 `058023f` 变更记录。

### 歌曲（童谣 · 纸艺动画）

| 童谣首页 | 十二生肖歌（逐句字幕 + 生肖动作） | 一园青菜成了精（葱枪韭刃 + 大蒜裂瓣） |
| --- | --- | --- |
| ![童谣首页](docs/images/song-home.png) | ![十二生肖歌](docs/images/song-shengxiao.png) | ![一园青菜成了精](docs/images/song-tongyao.png) |

> 舞台为 1600×900 设计坐标的纯 Canvas 纸艺动画：宣纸底纹 + 哑光卡纸角色 + 暖褐投影；底部字幕为纯汉字一句一显（淡入淡出），与角色动作共用同一条音频时间轴。真机验收归档见 `assets/screenshots/v18/`。

---

## 玩法说明

遥控器按键：方向键移动焦点，**确定（OK）** 进入 / 触发，**返回** 回到上一级。关卡内切到顶部的模式胶囊，按 **确定** 即可在学习 / 闯关之间切换（聚焦胶囊时 ← / → 直接选模式）；古诗词、蒙学在顶部还有「提示：开 / 关」按钮，一键开关。

| 场景 | 操作 |
| --- | --- |
| 主界面 | 方向键在六张卡片间移动，确定进入；返回退出应用 |
| 模块首页 | 左右切换 学习模式 / 闯关模式 / 闯关提示（英语为中文翻译）；下移到关卡网格；网格底部左右翻页 |
| 识字 · 学习 / 闯关 | 学习：老师讲解 → 笔顺书写动画 → 场景图，可连续「下一关」；闯关：先书写再提问，家长按「答错了 / 答对了 / 再来一次 / 下一关」 |
| 英语 · 学习 / 闯关 | 学习：情景单词卡 + 露西短剧，跟读 3 秒倒计时内按确定可跳过；闯关：提问后播放中文短剧并逐句定格，按「下一句」推进；顶部可开关中文翻译 |
| 古诗词 / 蒙学 · 学习模式 | 自动逐行朗读并高亮当前行；底部「再读一遍 / 听解读 / 去闯关」 |
| 古诗词 / 蒙学 · 闯关模式 | 顶部「提示：开 / 关」一键切换；家长按「再来一次 / 答错了 / 答对了 / 下一句」；答对后整行变绿并自动聚焦「下一句」；整关完成自动加星 |
| 古诗词 / 蒙学 · 听解读 | ↑ / ↓ 换段，「确定」重听本段，「返回」退出解读 |
| 歌曲 / 童谣 | 首页左右选歌、确定播放；播放页 **确定** 暂停 / 继续（听完后进入下一首），**← / →** 上一首 / 下一首（循环），**↓** 重听当前首，**返回** 回童谣首页；首次听完自动 +1 星，播完停留 2 秒自动连播下一首，末首自动回歌单 |
| 设置 | 上下调节护眼亮度 |

---

## 快速开始

### 环境要求

| 项目 | 要求 |
| --- | --- |
| JDK | 17（Amazon Corretto 17 已验证） |
| Android SDK | `compileSdk 33`、`build-tools` 30+；设置 `ANDROID_HOME` 或 `local.properties` 中的 `sdk.dir` |
| Gradle | 7.5（仓库自带 Gradle Wrapper `./gradlew`，首次运行自动下载） |
| 设备 / 模拟器 | Android 6.0（API 23）及以上；建议 1920×1080 横屏电视或平板，配遥控器 / 方向键 |
| 网络 | 应用运行完全离线；**首次构建**需联网下载 Gradle 7.5 发行包与 AndroidX / Material 依赖 |

### 构建

```bash
# 1) 准备 JDK 17 与 Android SDK 环境变量
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME=/path/to/android-sdk

# 2) Windows 用 gradlew.bat，macOS / Linux 用 ./gradlew
./gradlew assembleDebug

# 产物：app/build/outputs/apk/debug/app-debug.apk（约 39 MB，其中内置语音与童谣约 34 MB）
```

> 想生成可发布的签名包：`./gradlew assembleRelease`，产物为 `app/build/outputs/apk/release/app-release.apk`。本机存在 `tools/keystore.properties`（字段 `storeFile` / `storePassword` / `keyAlias` / `keyPassword`，不入库）时使用项目发布密钥签名，否则自动回退 debug 签名，任何人都能构建出可安装的 release 包。应用保持 `targetSdk 30` 以兼容 Android 6 电视侧载，因此 release 构建关闭了 Google Play 专用的 `ExpiredTargetSdkVersion` lint 检查。
> 首次执行 `./gradlew` 会下载 Gradle 7.5 发行包（并按其 SHA-256 校验和验证）；如果官方源速度慢，可把 `gradle/wrapper/gradle-wrapper.properties` 中的 `distributionUrl` 换成可信镜像，保留 `distributionSha256Sum` 即可；依赖仓库在 `settings.gradle.kts`，同样可替换为国内镜像。
> 仓库不含 `local.properties`、`/tools/` 本地工具链、`build/` 构建产物与普通 `*.apk`（均已在 `.gitignore` 中排除）；仅 `releases/` 下已发布的正式版 APK 随仓库分发。

### 安装到电视 / 设备

```bash
# 开启电视的 ADB 调试后连接（小米电视：设置 → 账号与安全 → ADB 调试）
adb connect <电视IP>:5555
adb install -r app/build/outputs/apk/debug/app-debug.apk

# 清除学习数据，回到初始状态
adb shell pm clear com.workbuddy.mitvlearn

# 启动
adb shell am start -n com.workbuddy.mitvlearn/.MainActivity
```

也可以把 APK 拷贝到 U 盘，在电视文件管理器中安装。

---

## 项目结构

```text
mitv-app1/
├── LICENSE                     MIT 许可证
├── README.md                   本文件
├── CHANGELOG.md                版本更新记录
├── CONTRIBUTING.md             贡献指南
├── releases/                   已发布版本的签名 APK（直接下载安装）
│   ├── README.md               版本 / 大小 / SHA-256 / 签名指纹 / 安装说明
│   └── baobao-shizi-v1.3.0.apk v1.3.0 正式版安装包（35.8 MB）
├── gradlew / gradlew.bat        Gradle Wrapper（Gradle 7.5）
├── gradle/wrapper/             Wrapper 配置与校验和
├── docs/
│   ├── DEV_NOTES.md            开发记录与维护手册（架构、时间轴、踩坑、变更记录）
│   └── images/                 README 截图
├── assets/                     内容生产脚本（可选，重新生成数据/音频时使用；参数均从环境变量读取）
│   ├── classics_select.py      古诗词 / 蒙学选篇配置（CLASSICS_SRC）
│   ├── gen_classics_content.py 生成 ClassicLessons.kt + 复制源音频
│   ├── gen_classics_hint_audio.py  合成前两字提示音
│   ├── songs_select.py         童谣歌单与 12 句歌词配置（SONGS_SRC）
│   ├── gen_songs_content.py    生成 Songs.kt + 截断转码童谣 mp3
│   ├── english_lessons_ext.py  英语第 22–100 关数据源
│   ├── gen_lesson_seeds.py     生成 EnglishLessonSeed.kt
│   ├── gen_learn_audio.py      识字讲解音频
│   ├── gen_english_audio.py    英语语音与音效
│   └── hanzi/convert.py        笔顺数据转换
└── app/src/main/
    ├── AndroidManifest.xml
    ├── java/com/workbuddy/mitvlearn/   Kotlin 源码（28 个文件）
    │   ├── MainActivity.kt            主界面六卡
    │   ├── LiteracyHomeActivity.kt / LessonActivity.kt / Lessons.kt / GlyphView.kt
    │   ├── EnglishHomeActivity.kt / EnglishLessonActivity.kt / EnglishLessons.kt
    │   ├── EnglishStageView.kt / EnglishLessonSeed.kt / WordGlyphs.kt
    │   ├── ClassicsHomeActivity.kt / ClassicsLessonActivity.kt / ClassicLessons.kt
    │   ├── SongHomeActivity.kt / SongPlayerActivity.kt / Songs.kt
    │   ├── SongStageView.kt / SongStageScenes.kt
    │   ├── SceneView.kt / PetView.kt / AvatarView.kt / Ui.kt
    │   └── AudioManager.kt / DisplaySettings.kt / SettingsActivity.kt / LevelSlider.kt / HanziData.kt
    ├── res/layout/                     10 个页面布局
    ├── res/drawable* / mipmap* / values/  启动图标、TV 横幅、宣纸底纹、主题
    └── assets/
        ├── audio/                  2,034 条语音、音效与童谣（约 34 MB，已入库）
        ├── hanzi/                  100 个汉字的笔顺 JSON（已入库）
        └── images/                 预留
```

各源码文件与脚本的职责、每关的时间轴与交互细节见 [`docs/DEV_NOTES.md`](docs/DEV_NOTES.md)。

---

## 内容与音频

**仓库开箱即用**：克隆后无需重新生成任何数据或语音，`app/src/main/assets/` 已包含应用运行所需的全部资源。

| 资源 | 数量 | 位置 | 说明 |
| --- | --- | --- | --- |
| 识字语音 | 107 条 | `assets/audio/learn_*.mp3`、`intro_*`、`quiz_prompt`、`fb_*` | 100 个汉字讲解 + 开场 + 反馈 |
| 英语语音与音效 | 1,009 条 | `assets/audio/en_*.mp3`、`zh_*.mp3` | 100 关 × 10 条语音 + 公共追问 + 4 条程序化音效 |
| 古诗词 / 蒙学语音 | 916 条 | `assets/audio/classics/<workId>/`、`classics/hints/` | 571 条行朗读与解读 + 345 条「前两字」提示音 |
| 童谣歌曲 | 2 条 | `assets/audio/songs/` | 《十二生肖歌》《一园青菜成了精》，96 kbps 立体声 48 kHz，无元数据标签（约 1.0 MB） |
| 笔顺数据 | 101 个 JSON | `assets/hanzi/` | 100 个字 + `index.json` |
| 文字内容 | 270 关 + 2 首童谣 | Kotlin 源码内 | `Lessons.kt`（识字）、`EnglishLessons.kt` / `EnglishLessonSeed.kt`（英语）、`ClassicLessons.kt`（古诗词 38 关 / 蒙学 32 关）、`Songs.kt`（童谣 2 首 + 逐句字幕时间轴） |

### 重新生成（可选）

只有修改了关卡内容或想调整语音时才需要执行，普通构建与使用不需要。生成脚本依赖外部语音合成服务凭据与原始素材库，这些不在仓库中；脚本只从环境变量读取接口地址、凭据、模型、音色与素材目录（仓库内不含任何密钥或供应商信息）：

```bash
python3 assets/gen_lesson_seeds.py        # 改过 english_lessons_ext.py 后生成 EnglishLessonSeed.kt（不依赖网络）
python3 assets/gen_learn_audio.py         # 识字 100 条讲解（需设置 TTS_SCRIPT / TTS_MODEL / TTS_VOICE）
python3 assets/gen_english_audio.py --workers 4    # 英语 1005 条语音 + 4 条音效（需设置 TTS_SCRIPT，音色用 TTS_VOICE_* 指定）
python3 assets/gen_classics_content.py    # 古诗词 / 蒙学：生成 ClassicLessons.kt 并复制 571 条源音频（需素材源 gushi.json / qimeng.json，可用 CLASSICS_SRC 指定目录）
python3 assets/gen_classics_hint_audio.py --workers 4  # 345 条前两字提示音（需设置 TTS_API_URL / TTS_API_KEY 等）
SONGS_SRC=/path/to/songs python3 assets/gen_songs_content.py   # 童谣：读素材目录的 lyric_timeline.json 与音轨，生成 Songs.kt 并截断转码为 audio/songs/*.mp3（96 kbps、无标签）；加 --no-audio 仅重生成 Kotlin
python3 assets/hanzi/convert.py           # 由 hanzi-writer-data 重新生成笔顺 JSON
```

### 内容来源

- **古诗词**：历代公版唐诗宋词名篇，选篇面向学龄前儿童（五言绝句、七言绝句与短篇乐府为主）。
- **蒙学**：三字经、弟子规、小儿语、笠翁对韵，均为公版传统蒙学读物，按适合幼儿的篇幅节选。
- **童谣**：传统公有领域童谣《十二生肖歌》《一园青菜成了精》两首，歌词与纸艺动画用于幼儿听唱启蒙；演唱音频为 AI 合成。
- **拼音、解读文本、朗读与讲解语音**：来自项目自有素材库，语音由语音合成服务（AI 合成）生成，仅用于本项目教学朗读；入库音频均已去除生成器元数据标签。

---

## 文档

| 文档 | 内容 |
| --- | --- |
| [`docs/DEV_NOTES.md`](docs/DEV_NOTES.md) | 开发记录与维护手册：产品结构、里程碑、工程结构、音频生产流程、构建与真机调试、踩坑清单、标准改动流程、逐次变更记录 |
| [`CHANGELOG.md`](CHANGELOG.md) | 版本更新记录（按 Keep a Changelog 格式整理） |
| [`CONTRIBUTING.md`](CONTRIBUTING.md) | 贡献指南：开发环境、提交规范、代码约定、文档要求 |
| [`LICENSE`](LICENSE) | MIT 许可证 |

---

## 已知限制

- **设备验证范围**：仅在小米电视 4（Android 6.0.1，1920×1080，density 320）真机上完成完整走查；其他 Android TV / 平板未逐一验证，布局以 1080p 横屏为基准设计。
- **交互方式**：为遥控器方向键设计（焦点高亮 + 确定 / 返回），触摸屏可点击但未做触控适配。
- **歌曲模块**：目前为 2 首童谣试点（《十二生肖歌》《一园青菜成了精》），后续按同样管线扩充；字幕只含纯汉字（无拼音），入库音频统一转码为 96 kbps 立体声 48 kHz 且无平台或生成器元数据标签。
- **内容范围**：古诗素材库中暂无《悯农》《敕勒歌》《七步诗》《江南》《送元二使安西》等，首批未收录；笠翁对韵 6 关暂无解读语音，按钮置灰并提示「本关暂无解读」。
- **共享设置**：古诗词与蒙学共用 `cl_home_mode`、`cl_hint_on` 两个偏好键，在一个类别里切换模式或提示开关，另一个类别同步生效。
- **分页留白**：蒙学 32 关按每页 10 关分为 4 页，第 4 页只有 2 张卡片。
- **构建签名**：源码构建默认 debug 签名，`releases/` 中的正式版用项目发布密钥签名（私钥不入库、不对外提供），两者签名不同、不能互相覆盖安装；装过 debug 包需先卸载再装正式版，后续正式版之间可直接升级。

---

## 许可证与素材声明

本项目以 **MIT License** 开源，详见 [`LICENSE`](LICENSE)。

```text
MIT License · Copyright (c) 2026 rockroll2019
```

- **第三方依赖**：Kotlin（Apache-2.0）、AndroidX Core / AppCompat / ConstraintLayout、Material Components（Apache-2.0），各依赖保留其原始许可证。
- **笔顺数据**：`app/src/main/assets/hanzi/` 下的笔顺 JSON 由 [hanzi-writer-data](https://github.com/chanind/hanzi-writer-data) 转换而来；其数据源自 [Make Me a Hanzi](https://github.com/skishore/makemeahanzi)，基于 Arphic Public License 字体数据衍生，请同时遵守其原始许可。
- **图片与插画**：应用内所有角色（老师、小黑猫、露西）、场景插图、图标均为代码 Canvas 自绘或项目自制；未使用第三方图片、字体或图标素材。
- **声音**：语音与童谣演唱由语音合成服务生成，仅作教学朗读与听唱；音效为脚本正弦 / 噪声合成；音频文件均不含平台或生成器元数据标签。
- **内容合规**：古诗文、蒙学与童谣原文属于公有领域。若权利人认为仓库中某段内容、音频或图片不妥，请通过 Issue 联系，我们会尽快核实并处理。

---

## English

**Baobao Shizi (宝宝识字)** is an offline Android TV learning app for preschoolers (ages 3–6): 100 Chinese characters, 100 English words (14 categories with picture-stories), 38 classic Chinese poems, 32 traditional *mengxue* lessons, and 2 papercraft nursery-rhyme animations — operated entirely with a TV remote. All audio (2,034 MP3s) and stroke-order data are bundled in the repository; the app requests no permissions and needs no network. Built with Kotlin and plain Android Views, all artwork is drawn procedurally on Canvas. Signed release APKs are tracked under [`releases/`](releases/) for direct download. Licensed under the MIT License; see [`docs/DEV_NOTES.md`](docs/DEV_NOTES.md) (Chinese) for architecture and maintenance details.

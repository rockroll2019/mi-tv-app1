# 宝宝识字（小米电视 Android TV）· 开发记录与维护手册

> 本文档是本项目的唯一长期记录：制作过程、产品规划、技术方案、踩坑注意点、构建与发布流程、逐次变更记录。
> **约定：以后遇到任何改动、新发现的问题或注意点，都要在文末「变更记录」追加一条，并把可复用的经验补进「注意点清单」；做到「改代码必更文档」。**

---

## 1. 项目概览

| 项目 | 内容 |
| --- | --- |
| 应用名 | 宝宝识字 |
| 包名 | `com.workbuddy.mitvlearn` |
| 目标设备 | 小米电视 4（MiTV4-ANSM0，Android 6.0.1，1920×1080，density 320），遥控器方向键 + 确定 + 返回 |
| 技术栈 | Kotlin + 原生 View/XML 布局 + Canvas 纯代码自绘（无 Jetpack Compose、无外部图片素材依赖） |
| SDK | minSdk 23 / targetSdk 30 / compileSdk 33 |
| 构建 | Gradle 7.5（`tools/gradle-7.5`）+ JDK 17（`tools/jdk/amazon-corretto-17.jdk`），Kotlin 1.7.x |
| 版本 | versionCode 2 / versionName 1.1 |
| 视觉基调 | 宣纸暖底 + 白卡大圆角 + 柔和投影；焦点统一「靛蓝实心反白 + 放大 + 抬升」 |
| 远程仓库 | `git@github.com:rockroll2019/mi-tv-app1.git`（main 分支；**音频文件不入库、不推送**） |

---

## 2. 产品结构与玩法

### 2.1 主界面（MainActivity）

四张方形卡片，方向键移动焦点、确定进入：

| 卡片 | 状态 | 去向 |
| --- | --- | --- |
| 识字 | 已开放 | `LiteracyHomeActivity`（100 关） |
| 英语 | 已开放（情景单词 · 磨耳朵） | `EnglishLessonActivity`（目前 1 关） |
| 歌曲 | 敬请期待（占位，未实现） | — |
| 设置 | 护眼亮度 | `SettingsActivity` |

- 顶栏：老师头像 logo + 「宝宝识字」+ 引导语；右上角星数角标（`progress` prefs 的 `stars`）。
- 底部：`识字 100 关 · 英语情景单词`。

### 2.2 识字大类（100 关）

- **数据**：`Lessons.kt` 维护 100 个 `Lesson`（汉字、拼音、释义、讲解音频名、场景类型等）。改字表或加字需同步笔顺 JSON、场景分支与讲解音频（见 §5）。
- **识字首页（LiteracyHomeActivity）**：关卡分页浏览（每页 10 关）+ 学习/闯关模式选择 + 进度与星星；翻页后焦点保留在翻页按钮上（`goPage` 记录原焦点）；开场语音 `intro_01`（「小腿盘盘坐」1.31s）+ 6 秒后 `intro_02`（「开始学习识字」2.22s），循环播放。
- **关卡页（LessonActivity）**：
  - 学习模式：老师讲解音频 → 米字格笔顺书写动画（`GlyphView`）→ 居中书写后延时移左出图注（`SceneView` 代码插图）→ 右侧「下一关」可连续学习。
  - 闯关模式：先居中书写再提问；家长用「答错了 / 答对了 / 再来一次 / 下一关」控制；答对后才揭示图注并加星；下一关后焦点回到「答对了」。
  - 左侧 3D 小黑猫（`PetView`）随状态做表情动作：`IDLE / TALK / CORRECT / WRONG / RETRY / NEXT`。
- **笔顺数据**：`HanziData` 读取 `assets/hanzi/index.json`（字→文件名）与各字 JSON（hanzi-writer-data 归一化到 0..1 米字格，原点左上）。

### 2.3 英语大类（第一关 `apple` · The Apple Tree）

- **入口与首页（`EnglishHomeActivity`）**：主界面英语卡进入英语首页（不再直接进第一关）。
  - 顶栏「英语乐园 / 听单词 · 看短剧 · 磨耳朵」+ 星数；老师开场卡；当前进度快捷卡（未全通关显示「当前进度 / 第 N 关 · word / 按确定直接继续这一关」，全通关显示「全部通关 / 按确定复习上次停留关卡」，点击进入 `continueIndex()` 对应关卡）。
  - 三张选择卡（←/→ 切换）：**学习模式 / 闯关模式 / 中文翻译**。所选模式与翻译开关持久化到 `progress` prefs（`en_home_mode`、`en_translate`，翻译默认开）。
  - 翻译卡：开启「开启：朗读中文翻译」，关闭「关闭：只朗读英文」。**中文文字始终显示**（方便家长看懂），关闭只影响朗读，供孩子切纯英文聆听。
  - 学习进度条（`x / N 关`、已学会数）+ 「选择关卡」分页网格（每页 10 关，5 列 × 2 行；卡片：第 N 关、已学会/进行中/未开始、单词块、中文释义；聚焦整卡靛蓝实心、单词块白底）。底部翻页栏（`第 x / y 页`）。
  - 键位：↑ 进度快捷卡；模式/翻译卡 ↓ 进入当前页当前关卡；←/→ 在模式卡与翻译卡之间移动；翻页按钮 ↑ 回关卡网格。
- **关卡页顶部**：模式切换卡（学习 / 闯关）右侧新增「翻译：开/关」按钮（`transToggle`），点击/确定切换，与首页读写同一 `en_translate`。
- **数据**：`EnglishLessons.kt`
  - `EnglishLesson(id, word, translation, sceneId, wordAudioEn, wordAudioZh, titleEn, titleZh, titleAudio, lines)`
  - `EnglishLine(speaker, en, zh, enAudio, zhAudio)`
  - 首关：`apple / 苹果`，Lucy 三句台词：`This is an apple.` / `Yum! I am eating an apple.` / `I like apples.`
- **学习模式**（`EnglishLessonActivity`）：
  1. 词卡：左侧英文 `apple`（大字）+ 中文胶囊「苹果」，右侧代码绘制的红苹果 + 星光；气泡「今日单词」；
  2. 朗读英文单词；**翻译开启**时再朗读中文翻译，**翻译关闭**时跳过中文朗读直接进倒计时（中文文字照常显示）；
  3. **3 秒**跟读倒计时环（`COUNTDOWN_MS = 3000`；气泡「跟我读 / 大声读一读，按确定键可以跳过」），期间按「确定」可跳过（`skipKeyConsumed` 连带吞掉抬起事件）；
  4. 词卡与图片缩放淡出并散成彩色粒子（消散转场）；
  5. 约 24 秒的果园短剧：露西走进果园 → 指着苹果说 *This is an apple.* → 苹果从枝头掉落、她伸手接住咬一口 → *Yum! I am eating an apple.* → 举着苹果挥手 *I like apples.* → 收尾回扣 `apple / 苹果`；
  6. 短剧语音用 `scheduleVoices` **严格排队**：到达最早开始时间且上一条播完才播下一条（根治抢读/重叠）。翻译开启：标题 + 每句英文 + 中文（中文以 0.32 alpha 占位，中文朗读开始时 `revealZhLine` 揭示）+ 收尾英/中单词；翻译关闭：只播英文（标题 / 三句英文 / 收尾英文单词），气泡中文完整显示（`dimZh = 1f`）；
  7. 画面播满 `DRAMA_DURATION` 且语音队列全部播完才 `onDramaEnd`（气泡保持、小猫 CORRECT、聚焦「下一关」）。
- **闯关模式**：
  - 提问：气泡「老师提问 / What's this in English? / `<中文释义>`用英语怎么读呢？」并播 `en_quiz_prompt`（同文案）；词卡不显示中文，替换为「读给爸爸妈妈听」呼吸胶囊；底部 `quizBar`：「再来一次 / 答错了 / 答对了 / 下一关 / 回首页」。
  - 答错：词卡抖动、小猫难过、`en_fb_wrong`、「再想一想 Try again!」；再来一次重播提示与提问。
  - 答对：★ +1、记 `en_done_<id>` 与 `last_en_index`、揭示中文、`en_fb_correct`，随后切入**中文短剧**：`quizBar` 隐藏，底部换成 `quizDramaBar`（提示文案 + 「下一句」+ 「回首页」，不再有「答对了 / 答错了」）。
  - **中文短剧（逐句停顿引导）**：
    - 只朗读中文台词，**不播英文语音**；每句中文读完，气泡切为「用英语怎么说？ / `<英文句子>` / `<中文>`」并播 `zh_ask_sentence`（「用英语怎么说呢？」）；
    - 动画在固定短剧时间点 **6.35s / 13.0s / 20.9s** 精确冻结（`EnglishStageView` 帧循环内按虚拟时钟判定 `pauseAtMs`，不受主线程消息延迟影响），底部提示改为「请引导孩子说出这句英语，再按「下一句」继续」；
    - 动画已定格且追问语音读完（`quizDramaFrozen && quizAskDone`）后才响应「下一句」（`quizDramaPaused`）；家长按「下一句」→ 恢复动画并进入下一段，共 4 段（三句台词 + 尾声）；
    - 尾声：只读 `zh_word_apple`，到达 `DRAMA_DURATION` 且读完 → 气泡「学会了 / apple / 苹果」，按钮变「下一关」；再按 → 「全部完成」态（提示「这一关已经完成啦，按「回首页」返回英语乐园」，焦点「回首页」）。
  - 短剧时间轴（`DRAMA_DURATION = 24150ms`，与 `EnglishStageView` 视觉关键帧一一对应）：

| 时间 (ms) | 画面关键帧（EnglishStageView） | 学习模式气泡 / 音频（`startDrama`） |
| --- | --- | --- |
| 0 | 暖白淡入；Lucy 从左侧入场走到 x=450 | 气泡「Story / The Apple Tree / 苹果树」；350 播 `en_l1_title` |
| 2250 | Lucy 抬右臂指向树上苹果（2.28s 到位） | 气泡「Lucy / This is an apple. / 这是一个苹果。」（中文 0.32）；2350 播 `en_l1_01` |
| 4550 | 保持指向 | 翻译开：4550 播 `zh_l1_01`（播前揭示中文） |
| 6650 | 苹果离枝下落（6.65–7.35s，枝头→手中） | 气泡「Lucy / Yum! I am eating an apple. / 嗯，真好吃！我在吃一个苹果。」；7350 `en_sfx_thud` |
| 7750 | 咬一口（出现咬痕、6 粒果屑）；7.9 举到嘴边 | `en_sfx_crunch` |
| 8300 | 咀嚼（口型、腮帮鼓动） | 播 `en_l1_02` |
| 12100 | 咀嚼/手放回胸前 | 翻译开：12100 播 `zh_l1_02`（播前揭示中文） |
| 16650 | 举高苹果、笑眼；21.45 起左手挥手 | 气泡「Lucy / I like apples. / 我喜欢苹果。」；16750 播 `en_l1_03` |
| 19050 | 举高、挥手、爱心飘起 | 翻译开：19050 播 `zh_l1_03`（播前揭示中文） |
| 21150 | 继续挥手 | 气泡「学会了 / apple / 苹果」；21200 `en_word_apple`；翻译开：22600 `zh_word_apple` |
| 24150 | 结束定格（星光、爱心） | 等画面与语音都结束 → `onDramaEnd`：猫 CORRECT、聚焦「下一关」 |

  - 闯关中文短剧时间表（只播中文，`quizDramaBar` 显示）：

| 段 | 气泡「旁白」时刻 / 中文语音 | 追问「用英语怎么说？」气泡 + `zh_ask_sentence` | 定格时间点 |
| --- | --- | --- | --- |
| 0（`This is an apple.`） | 2250 / 2350 播 `zh_l1_01` | 中文读完时切换气泡并追问 | 6350ms |
| 1（`Yum! I am eating an apple.`） | 6650 / 6750 播 `zh_l1_02` | 同上 | 13000ms |
| 2（`I like apples.`） | 16650 / 16750 播 `zh_l1_03` | 同上 | 20900ms |
| 3（尾声） | 21150 气泡「学会了」/ 21200 播 `zh_word_apple` | — | 24150ms 短剧结束 → 「下一关」 |

> 改动画关键帧或改台词文案/语速后，**必须同步** `EnglishLessonActivity.startDrama()` / `runQuizDramaSegment()` 的时间表（含 `QUIZ_PAUSE_1/2/3`）、`EnglishLessons.kt` 与音频文件；两处目前都硬编码 `lines[0..2]`，超过 3 句需扩展时间表。

- **角色与音色约定（外部 TTS VoiceType）**：

| 用途 | 音色 ID | 名称 | 语言 |
| --- | --- | --- | --- |
| 英语老师/露西（Lucy） | 403006 | YunMia（超自然 2.0 · 美音女） | 英文 |
| 短剧英文标题 / 男声备选 | 403007 | YunLeo（超自然 2.0 · 美音男） | 英文 |
| 英文备选女/男 | 501009 / 501008 | WeWinny / WeJames（大模型） | 英文 |
| 英语大类中文旁白（统一，含 `zh_ask_sentence` 追问） | 601009 | 爱小芊（多情感大模型女） | 中文 |
| 中文童声/女声备选 | 101015 / 603007 | 智萌 / 邻家女孩 | 中文 |

### 2.4 设置（SettingsActivity）

- 仅「护眼亮度」：10 档滑条（`LevelSlider`，←/→ 步进 100%→10%，默认 100%），`app_settings` prefs 持久化。
- 实现：`DisplaySettings.apply(activity)` 在 decorView 顶层叠加不拦截按键的半透明黑膜（`alpha = (1-brightness)*0.58`，最暗约压到 42%）。Main/LiteracyHome/Lesson/EnglishLesson/Settings 的 `onCreate` + `onResume` 均调用。
- 未做音量设置（原因见 §7.1 第 6 条）。

---

## 3. 制作过程（里程碑）

| 阶段 | 内容 |
| --- | --- |
| 0. 调研 | 通过局域网 adb 连接小米电视（`<电视IP>:5555`）；评估电视语音交互限制 → 采用遥控器方向键交互；评估 TTS：外部 TTS `<TTS_MODEL>`（老师音色 `<TTS_VOICE>`）用于汉字讲解，外部 TTS（英文/多情感音色）用于英语。 |
| 1. 首个可运行版本 | 3 关识字、毛玻璃 UI、本地生成 TTS 讲解音频（commit `d701197`）。 |
| 2. 视觉与交互重构 | 建立设计令牌 `Ui.kt`（宣纸暖底 + 靛蓝焦点）、分段模式切换、`GlyphView` 笔顺书写动画、笔顺数据改用 `hanzi-writer-data` 标准数据（`cb2749a`、`c75cd47`、`bf36fbc`）。 |
| 3. 内容与玩法扩展 | 主界面方形卡片；识字首页学习/闯关模式；10 关→**100 关**（100 字笔顺 JSON + 90 条新讲解音频 + 82 个新场景插图，`SceneView` 纯代码绘制）；左侧 3D 小黑猫 `PetView`；老师头像 logo 与 TV banner（`ff9927a`→`d482746`）。 |
| 4. 体验打磨 | 六项修正（分页焦点保留、小猫眼泪位置、老师 logo、首页副标题内联、下一关稳定推进、学习模式加下一关）；设置页护眼亮度（应用内遮罩）+ versionCode 升 2 刷新桌面图标缓存（`f4af6f3`、`aa5b3d5`）。 |
| 5. 英语大类 | 第一关 `apple`：`EnglishLessons.kt` + `EnglishStageView.kt`（1600+ 行纯 Canvas 矢量舞台）+ `EnglishLessonActivity.kt` 双模式 + 布局；外部 TTS 生成 14 条语音 + 4 条程序化音效；真机验收并修 3 处问题（跳过键抬起事件泄漏重播、词卡中文胶囊压字、收尾挥手手位）（`64e7f7d`）。 |
| 6. 仓库治理 | 将 TTS 音频从全部历史中清除并加入 `.gitignore`；新增本开发记录文档；首次推送 GitHub。 |
| 7. 英语体验完善 | 英语首页（`EnglishHomeActivity`）+ 中文翻译开关（首页 / 关卡页，关闭后只朗读英文、文字仍显示）；跟读倒计时 6→3 秒；短剧语音严格排队消除抢读；修复短剧天空随帧闪烁（Paint alpha 调制 shader）；闯关提问改「苹果用英语怎么读呢？」；答对后改播中文短剧并逐句追问「用英语怎么说呢？」+ 精确定格等待家长按「下一句」；露西手臂肘部改外弯；开场语音改「小腿盘盘坐，开始学习识字」。截图 v14。 |

---

## 4. 工程结构

### 4.1 Kotlin 源码（`app/src/main/java/com/workbuddy/mitvlearn/`）

| 文件 | 职责 |
| --- | --- |
| `MainActivity.kt` | 主界面四卡（识字/英语/歌曲/设置）、星数、模式入口 Intent |
| `LiteracyHomeActivity.kt` | 识字首页：分页、学习/闯关切换、进度、焦点保留 |
| `LessonActivity.kt` | 识字关卡页：学习/闯关流程、老师讲解、笔顺、场景图、小黑猫调度、双 AudioManager 音频时序 |
| `Lessons.kt` | 100 关汉字数据（含 `CharShape` 场景枚举） |
| `GlyphView.kt` | 米字格 + 笔顺书写动画（读 `HanziData`） |
| `HanziData.kt` | 懒加载 `assets/hanzi/index.json` 与各字笔顺 JSON |
| `SceneView.kt` | 每个汉字的纯代码场景插图（约 2650 行） |
| `PetView.kt` | 3D 风格小黑猫：IDLE/TALK/CORRECT/WRONG/RETRY/NEXT 表情动作与粒子（约 970 行） |
| `Ui.kt` | 设计令牌：`Palette`、`Tone(s)`、`dp/dpf`、`roundBg`、`withAlpha`、`makePressable`、`setBgKeepPadding`、`setTextColorInt`、`bounceOnClick` |
| `AudioManager.kt` | 播放 `assets/audio/<name>.mp3`；`play(name, onComplete?)`、`playSequence`、`stop`、`release` |
| `AvatarView.kt` | 老师头像圆形视图（logo/顶栏） |
| `DisplaySettings.kt` | 护眼亮度：prefs + 顶层遮罩 |
| `SettingsActivity.kt` / `LevelSlider.kt` | 设置页与 10 档滑条 |
| `EnglishLessons.kt` | 英语关卡数据模型与关卡列表 |
| `EnglishHomeActivity.kt` | 英语首页：老师开场卡、当前进度快捷卡、学习/闯关/中文翻译三张选择卡、进度与分页关卡网格、持久化 `en_home_mode` / `en_translate`、进入关卡传 `index/mode` |
| `EnglishStageView.kt` | 英语舞台：词卡/苹果、倒计时环、消散粒子、果园短剧（露西两段 IK 手臂肘部外弯、关键帧走路/指向/接苹果/咬/咀嚼/挥手；蝴蝶、飞鸟、花草、星光、爱心）；**虚拟暂停时钟**（`pauseAnimation/resumeAnimation/dramaTimeMs`）与帧循环精确定格点（`setPausePoint` + `onPausePoint`） |
| `EnglishLessonActivity.kt` | 英语关卡页：学习/闯关双模式、顶部翻译开关、`scheduleVoices` 严格排队语音、闯关中文短剧四段与三处定格（`QUIZ_PAUSE_1/2/3`）、`quizAskDone` 门控的「下一句」、跳过键吞 UP、星星持久化、下一关/回首页 |

### 4.2 布局（`app/src/main/res/layout/`）

`activity_main.xml`、`activity_literacy_home.xml`、`activity_lesson.xml`、`activity_english_home.xml`（英语首页）、`activity_english_lesson.xml`（含 `modeGroup` 模式切换 + `transToggle` 翻译按钮、`quizBar` 与 `quizDramaBar`）、`activity_settings.xml`。

### 4.3 资源

- `app/src/main/res/drawable/`：`bg_canvas.webp`（宣纸底纹）、`teacher_avatar.webp`、`drawable-xhdpi/app_banner.png`（TV 横幅 640×360）、`mipmap-*/ic_launcher.png`（老师头像圆角方形图标）、`mipmap-*/ic_launcher_round.png` 等。
- `app/src/main/assets/hanzi/`：`index.json` + 100 个笔顺 JSON（**入库**）。
- `app/src/main/assets/audio/`：126 条 mp3（**不入库，脚本重建**，见 §5）：
  - 识字：`learn_<name>.mp3` ×100、`intro_01/02`（小腿盘盘坐 / 开始学习识字）、`quiz_prompt`、`fb_correct/wrong/retry/next`；
  - 英语第一关：`en_word_apple`、`zh_word_apple`、`en_l1_title`、`en_l1_01..03`、`zh_l1_01..03`、`en_quiz_prompt`（「苹果用英语怎么读呢？」）、`zh_ask_sentence`（「用英语怎么说呢？」）、`en_fb_correct/wrong/retry/next`（15 条语音）+ `en_sfx_chime/whoosh/crunch/thud`（4 条程序化音效）。

### 4.4 生产脚本（`assets/`）

| 脚本 | 作用 |
| --- | --- |
| `gen_learn_audio.py` | 解析 `Lessons.kt` 补齐/重生成汉字讲解音频（外部 TTS flash + `<TTS_VOICE>`，rate 0.92） |
| `gen_english_audio.py` | 生成英语第一关 19 条（15 条外部 TTS 语音 + 4 条程序化音效），ffmpeg 裁静音转 24kHz 单声道 48kbps；`--force` 重生成全部，否则跳过已存在 |
| `hanzi/convert.py` | 把 `assets/hanzi/package/<汉字>.json`（hanzi-writer-data）转成归一化笔顺 JSON + `index.json` |
| `gen_audio.sh` | 早期音频生成脚本（路径已过时，仅作历史参考；现行用 `gen_learn_audio.py`） |

---

## 5. 素材与音频生产流程

1. **音频不随仓库分发**，克隆后必须在本机重建，否则应用可运行但无声：
   ```bash
   python3 assets/gen_learn_audio.py          # 补齐 100 条汉字讲解（依赖本机 $TTS_SCRIPT_DIR 及凭据）
   python3 assets/gen_english_audio.py        # 生成英语第一关 19 条（15 语音 + 4 音效；依赖 外部 TTS 技能与 <TTS 凭据文件>）
   ```
   - `intro_01/02`（识字开场「小腿盘盘坐」「开始学习识字」）用外部 TTS `<TTS_MODEL>` / `<TTS_VOICE>` 单独生成后覆盖 `assets/audio/intro_01.mp3`、`intro_02.mp3`；`gen_audio.sh` 里已同步文案仅作参考。
2. **生成规则**：
   - 汉字讲解文案：`<字>，读<pinyin>，<meaning>`（`gen_learn_audio.py` 从 `Lessons.kt` 解析）；
   - 英语：英文必须传 `--primary-language 2`，中文传 `1`；`TRIM_FILTER` 裁首尾静音（-45dB）并前置 80ms 静音、尾垫 180ms，便于动画对时；
   - 音效（`en_sfx_*`）由脚本用 `wave` 合成正弦/噪声再经 ffmpeg 转 mp3，不引入外部版权素材。
3. **笔顺数据**：新增/修改汉字后重跑 `python3 assets/hanzi/convert.py`（会校验 100 关、无重名、笔画数与 `Lessons.kt` 的 `strokeCount` 一致），产出写入 `app/src/main/assets/hanzi/`（该目录入库）。
4. **Logo / banner**：由 `assets/teacher_avatar.webp` 生成 `mipmap-*/ic_launcher.png` 与 `drawable-xhdpi/app_banner.png`；改图后需 versionCode+1 并清理电视桌面缓存（见 §7.1）。
5. **截图归档**：`assets/screenshots/vN/`（不入库），每个里程碑留主界面、关键玩法、修正前后对比图。

---

## 6. 构建 / 安装 / 真机调试

```bash
# 1) 构建
export JAVA_HOME=$PWD/tools/jdk/amazon-corretto-17.jdk/Contents/Home
export ANDROID_HOME=$PWD/tools/sdk
./tools/gradle-7.5/bin/gradle assembleDebug --no-daemon -q
# 产物：app/build/outputs/apk/debug/app-debug.apk（约 18.6MB，其中音频约 12MB）

# 2) adb 统一用函数包装（切忌把 "-s host:port" 存进 zsh 变量）
A() { ./tools/platform-tools/adb -s <电视IP>:5555 "$@"; }

# 3) 安装 / 清测试数据 / 启动
A install -r app/build/outputs/apk/debug/app-debug.apk
A shell am force-stop com.workbuddy.mitvlearn
A shell run-as com.workbuddy.mitvlearn rm -f shared_prefs/progress.xml shared_prefs/app_settings.xml   # 不要套 sh -c '…'，引号会被设备 shell 拆散
A shell am start -n com.workbuddy.mitvlearn/.MainActivity

# 4) 模拟遥控器与截图
A shell "input keyevent 19"   # 上；20 下；21 左；22 右；23 确定；4 返回
A shell "screencap -p /sdcard/x.png" && A pull /sdcard/x.png /tmp/x.png
A shell "dumpsys activity activities | grep mResumedActivity"

# 4b) 精确时序验收：后台录屏 + 定时遥控，再抽帧分析
A shell "screenrecord --time-limit 60 --size 960x540 --bit-rate 1600000 /sdcard/rec.mp4"   # 后台运行
# ……按脚本定时发送 keyevent 23……
A pull /sdcard/rec.mp4 /tmp/rec.mp4 && ffmpeg -v error -i /tmp/rec.mp4 -vf fps=2 /tmp/qf/f%03d.png
# 帧间差 mad=0 即完全定格，可用来核对暂停点/闪烁/气泡切换时刻

# 5) 验收收尾
#    清空 progress/app_settings → 重启到主界面 → 确认截图；追加本文档「变更记录」→ git 提交 → 推送（不带音频）
```

---

## 7. 注意点清单（踩坑与约定）

### 7.1 电视系统 / Android 6.0.1

1. **非导出 Activity 不能用 `am start` 直接启动**（`exported=false`；调试时若临时改 exported，结束必须还原）。
2. **`getExternalFilesDir` 在该电视写文件报 EACCES**：调试导出（如审计拼图）写 `filesDir`，再用 `adb exec-out run-as com.workbuddy.mitvlearn cat files/x.png` 取回。
3. **`adb exec-out screencap` 产出非 PNG**：改用设备内 `screencap -p /sdcard/x.png` 再 `adb pull`。
4. **MIUI TV 桌面图标缓存**：APK 换了 icon 桌面仍可能显示默认图标 → 递增 versionCode、`install -r` 或卸载重装，必要时 `am force-stop com.mitv.tvhome` 或 `am start -n com.mitv.tvhome/.NewMyAppActivity` 触发刷新。
5. **亮度**：该电视忽略窗口级 `screenBrightness`，普通应用也无法改系统亮度（MIUI 背光走私有 `backLightForNormal`），所以用 `DisplaySettings` 应用内遮罩；**不要尝试写系统亮度**。原值参考：`screen_brightness=102`、`backLightForNormal=80`（误改需还原）。
6. **音量**：`AudioManager` 媒体通道读数（0/50）与系统 `volume_music=11` 不一致，未做音量设置，避免误改电视音量。
7. **`run-as` 可用**：用于清 prefs、读私有文件。每次真机验收后必须清空 `progress.xml`、`app_settings.xml` 并重启到主界面，避免把测试星数/设置留给用户。
8. **adb + zsh**：多条 adb 命令时不要写 `D="-s ip:port"; $A $D ...`（zsh 拆词导致 `-s requires an argument`），统一用函数 `A() { ./tools/platform-tools/adb -s <电视IP>:5555 "$@"; }`。
9. **设备 shell 单条命令内可用 `sleep` + `input keyevent` + `screencap` 串行**做时间点截图；注意 `screencap` 本身需 1~2 秒，做精确时序（如倒计时中按键）要把这段时间算进去，必要时先按键再截图。
10. **主线程消息会滞后**：电视机 CPU 弱（尤其同时 `screenrecord` 时），`handler.postDelayed` 实测可晚 0.8~1.8 秒执行；MediPlayer 起播也有约 0.4~0.8 秒延迟。**靠时间点精确对齐的画面动作（如定格暂停）必须放在视图帧循环里判断，不能只靠 `postDelayed`。**
11. **遥控器键值**：上=19、下=20、左=21、右=22、确定=23、返回=4（20 是「下」不是「上」，脚本里别写反）。

### 7.2 焦点与按键（遥控器）

1. 可聚焦控件统一 `View.makePressable(normalBg, focusBg, focusScale, normalElev, focusElev, onFocus?)`（自动设 `isFocusable/isClickable`）；焦点态＝靛蓝实心白字；改背景用 `setBgKeepPadding` 保留 padding；文字色用 `setTextColorInt`。
2. 切页/切模式/重播后必须显式 `post { requestFocus() }` 恢复焦点；分页组件在刷新后保留触发按钮焦点。
3. **自动推进不要依赖音频完成回调**：`AudioManager.play` 缺文件会立即回调 `onComplete`。关键跳转用固定 `after(tk, ms)`（如 `NEXT_DELAY_MS=700`）。
4. **拦截「确定」跳过必须同时吞 ACTION_DOWN（含长按连发）和 ACTION_UP**：只吞 DOWN 会让 UP 落到当前聚焦按钮（如「再听一遍」）造成重播。实现见 `EnglishLessonActivity.dispatchKeyEvent` 的 `skipKeyConsumed` 与 `onKeyUp`。
5. 自动播放期间（如英语闯关答对后自动进短剧）焦点已在「下一关」，提前按确定会打断短剧直接完成——属已知行为，改版时如需禁止可临时禁用按钮。
6. `modeSwitch.setKeyListener` 直接处理 ←/→/确定/↓ 切换模式与落焦；底部按钮 `nextFocusUpId = modeSwitch`。
7. **闯关中文短剧的「只响应一次」控制**：定格后不立即递增 `stageToken`（本段语音回调还要用）；`quizDramaPaused` 只在「动画已定格（`quizDramaFrozen`）且追问读完（`quizAskDone`）」同时成立时为真，`onQuizNextClick` 只认它；家长提前按「下一句」被忽略；按下续播时才 `++stageToken` 并进入下一段，旧回调自然失效。切模式 / 重播 / 回首页由 `stageToken` 统一作废旧回调（`startDrama` / `showWord` / `startDissolve` 会 `resetClockPause` 清定格点）。
8. 「翻译：开/关」按钮在模式切换卡右侧：模式卡 →（右）→ `transToggle`；`transToggle` 左/右回 `modeSwitch`，↓ 落到主按钮。首页三张卡（学习/闯关/翻译）←/→ 循环移动，↑ 到进度快捷卡，↓ 到当前页当前关卡。

### 7.3 动画 / Canvas（Skia）

1. 自绘舞台统一在 1600×600（`DW/DH`）设计坐标里画，`onDraw` 中 `canvas.scale(w/DW, h/DH)` 适配。
2. 该电视 Skia 对**小坐标 Path 的椭圆失真**：圆/椭圆用 `drawCircle` 或大坐标多段贝塞尔。
3. Paint 线宽属性是 `stroke.strokeWidth`（写成 `stroke.width` 编译报错）。
4. 自驱动帧：`frame` Runnable + `postOnAnimation`，`Alive` 条件限制绘制时长，`onDetachedFromWindow` 移除回调；时间统一 `SystemClock.uptimeMillis()`。
5. 延时统一 `handler.postDelayed` + 令牌：`after(tk, ms) { if (tk == stageToken && !isFinishing && !isDestroyed) action() }`；切模式/重播/下一关/销毁时 `++stageToken`，`onDestroy` 里 `removeCallbacksAndMessages(null)` 并释放两个 AudioManager。
6. 短剧关键帧：`kf(t, vararg pts: Pair<Float, Float>)` smoothstep 插值；手臂用两段 IK（`solveArm`，两段长 42，肘取 y 较小侧）；口型 `talk(t,start,end)`、眨眼 `blinkAt(t)`。
7. **英语词卡布局坐标**（`EnglishStageView.drawWordScene`）：`apple` 中心 (332, 264)、字号 148；中文/提示胶囊 `pillCy=394`；倒计时环 (332, 476) r34；底部提示 y=545。改字号/文案后检查垂直间距（曾因 288/386 重叠导致「苹果」压住字母）。
8. 果园短剧绘制顺序：天空/太阳/云/山 → 远景树 → 草地花草 → 蝴蝶/落叶 → 树上苹果 → **下落苹果** → 露西（腿→裙→头→手持苹果→手臂/手，注意手盖苹果）→ 特效（星光/果屑/爱心）→ 开场暖白淡入。
9. 露西坐标以脚底为原点（地面 y≈552），`drawLucy` 内关键帧约定见 `EnglishStageView.kt`；改姿势后要连拍确认手不贴脸/不穿模（收尾挥手手位曾从 -74 外移到 -96）。
10. **Paint 设置 shader 后，`Paint.alpha` / 颜色 alpha 会调制 shader**：复用同一 `fill` Paint 画半透明元素后再设 shader，残留的 alpha 会让天空/背景随上一帧变透明而**闪烁变色**。每次设 shader 前必须先 `fill.color = 0xFFFFFFFF.toInt()`（见 `drawWordScene` / `drawDramaScene` 的天空、草地、词景渐变）。
11. **短剧暂停时钟**：`EnglishStageView` 用虚拟时钟 `now = (暂停时取 pauseRealStart，否则 uptimeMillis()) - pausedTotal`；`pauseAnimation()` 记录 `pauseRealStart` 并移出帧回调（画面冻结、时间不再前进），`resumeAnimation()` 累加 `pausedTotal` 并 `ensureLoop()`；`showWord/startDrama/resetClockPause` 清空暂停状态。`dramaTimeMs()` 返回虚拟已播时长（暂停期间不变），`afterAbs(tk, absMs)` 才能与画面同步。
12. **精确定格点**：`stageView.setPausePoint(atMs)` 后，`frame.run()` 在 `phase == DRAMA && now - dramaStart >= pauseAtMs` 的那一帧先 `pauseAnimation()` 再回调 `onPausePoint`（业务层切提示、宠物反应）。不要用 `handler.postDelayed` 来「按时间点定格动画」——消息排队延迟会让动画多走 1 秒以上。
13. **手臂 IK 肘部朝向**：`solveArm` 两解取「肘部朝身体外侧」— 右臂（`sx >= 0`）取 x 更大者、左臂取 x 更小者；两解 x 几乎相同（肩手水平）时取 y 较大（较低）的解。改臂长/角度后连拍确认肘部不内弯。

### 7.4 音频 / TTS

1. `AudioManager.play(name, onComplete?)` 读 `assets/audio/<name>.mp3`；双实例 `audioVoice`（语音，会互相打断）+ `audioSfx`（音效）实现叠放；切换页面/重播前 `stop()`。
2. **改台词/语速后必须裁静音并用实际时长核对时间表**；不同音色语速不同。
3. 外部 TTS：超自然 2.0 / 超自然 / 大模型音色**不返回字级时间戳**；英文必须 `--primary-language 2`；外部 TTS `<TTS_MODEL>` 仅 4 个中文音色，项目汉字讲解用 flash 模型（88 音色）的 `<TTS_VOICE>`。
4. 音频文件**不入库**（`/app/src/main/assets/audio/` 已加入 `.gitignore`）；旧版 `.gitignore` 的 `/assets/audio/` 只指旧素材目录。
5. 音频生成脚本不要写入任何密钥；凭据由本机 TTS 技能配置读取。
6. **`AudioManager.play` 的回调顺序**：`setOnCompletionListener` 里必须先把 `player` 摘掉并 `release()` 旧 MediaPlayer，再调用 `onComplete()`；否则回调里立刻 `play()` 下一条会创建新 player，而外层旧 `stop()/releasePlayer()` 会把新播放器误杀（表现为连播丢失第二条语音）。当前写法用局部 `mp`：`if (player === mp) player = null; mp.release(); onComplete?.invoke()`；`afd.close()` 在 `start()` 后关闭 AssetFileDescriptor。
7. **严格排队**：学习模式短剧用 `scheduleVoices(tk, cues, onDone)`（每条 `VoiceCue(atMs, name, onStart)` 等到「到达 atMs 且上一条 onComplete」才播下一条）；闯关中文短剧用回调链「中文句 `onComplete` → 切追问气泡 → `zh_ask_sentence` `onComplete` → `quizAskDone = true`」。不要回到固定时间点各自 `postDelayed` 播放的写法（会上一句没读完就切下一句）。
8. **实测时长**（用于核对时间表）：`en_word_apple 1.27s、zh_word_apple 1.13s、en_l1_title 1.61s、en_l1_01 1.99s、zh_l1_01 1.78s、en_l1_02 3.58s、zh_l1_02 4.25s、en_l1_03 2.06s、zh_l1_03 1.78s、en_fb_correct 1.66s、zh_ask_sentence 1.42s、en_quiz_prompt 2.52s；intro_01 1.31s、intro_02 2.22s`。另含每段 0.08s 前置静音 + 0.18s 尾部留白与电视起播延迟。

### 7.5 内容 / 文案

1. 英文台词必须语法正确、短句、可跟读；教学顺序＝先「单词+翻译+图片」建立印象，再用情景短剧重复目标词与句型（磨耳朵）。
2. 气泡区中英同显：英文为主，中文先 0.32 alpha 占位，旁白朗读时揭示（`revealZhLine`）；**翻译关闭**时中文仍完整显示（`dimZh = 1f`），只是不朗读——显示文字给爷爷奶奶看懂，不朗读让孩子听纯英文。
3. 闯关模式词卡一律不显示中文（「读给爸爸妈妈听」胶囊占位）；中文短剧阶段气泡可显示中文（引导家长提问）；闯关提问必须用孩子听得懂的中文含义发问（「苹果用英语怎么读呢？」而非「这个单词读什么」），答对后只朗读中文台词并逐句追问「用英语怎么说呢？」。
4. 识字开场语音文案：`intro_01`「小腿盘盘坐」、`intro_02`「开始学习识字」（原为「小脚盘盘坐，开始学习识字」）。
5. 新增英语关卡：往 `EnglishLessons.list` 追加（`id` 唯一），备齐 `wordAudio*`、`titleAudio`、每句 `enAudio/zhAudio` 并在 `gen_english_audio.py` 的 `LINES` 追加；`startDrama` 与 `runQuizDramaSegment` 目前只编排 3 句，若句子数不同必须同步扩展两者的时间表、`QUIZ_PAUSE_1/2/3` 与 `EnglishStageView` 短剧关键帧。
6. 新增汉字关卡：`Lessons.kt` 追加（`audio` 唯一，读音重复时用后缀 2 如 `er2/shi2/tian2…`）；同步 `SceneView` 场景分支、重跑 `assets/hanzi/convert.py`、`gen_learn_audio.py` 补音频；检查 `HanziData` 笔画数与 JSON 一致。

### 7.6 Git / 仓库

1. 不提交：`/tools/`（本地 JDK/SDK/adb，约 1.1GB）、`/.workbuddy/`、`/assets/audio/`、`/assets/screenshots/`、`/assets/hanzi/package/` 等下载物、`app/src/main/assets/audio/`（生成音频约 12MB）、`build/`、`*.apk`、`.gradle/` 等。
2. 音频已用 `filter-branch` 从全部历史中移除；远程仓库不含任何 mp3。若之后误提交音频，需再次清理历史后再推送。
3. 远程 `git@github.com:rockroll2019/mi-tv-app1.git`，分支 `main`；提交信息用中文 `type: 摘要`（feat / fix / chore / docs）。
4. `小米电视语音互动app开发.miora` 为本地草稿文件（未跟踪），不入库。
5. **每次提交前先更新本文档「变更记录」**；纯文档改动直接 `docs: …` 提交。

---

## 8. 标准改动流程（Checklist）

1. 读 §7 相关注意点 → 改代码 / 资源。
2. 若涉及音频：改脚本 → 重新生成 → 用实际时长核对时间轴。
3. 构建 → `adb install -r` → 遥控器走通正反流程（学习 / 闯关 / 错答 / 跳读 / 下一关 / 回首页）。
4. 真机截图留档 `assets/screenshots/vN/`；记录发现的问题，当场修复并重测。
5. 清空电视 `progress.xml`、`app_settings.xml`，重启到主界面。
6. 在本文档补「注意点」（若有新坑）与「变更记录」一行 → `git add`（仅源码/资源/文档，无音频）→ commit → `git push origin main`。

---

## 9. 变更记录

| 日期 | 提交 | 类型 | 摘要与注意点 |
| --- | --- | --- | --- |
| 12-19 16:19 | `7a50d62` | chore | 初始化仓库；`.gitignore` 排除本地工具链、会话数据、素材与截图。 |
| 12-19 16:51 | `d701197` | feat | 识字 App 首个可运行版本（3 关、毛玻璃 UI、本地 TTS 音频）。 |
| 12-19 17:15 | `cb2749a` | feat | 全新视觉与交互重构：`Ui.kt` 设计令牌（宣纸暖底、靛蓝焦点）、分段模式切换、字形可视化、笔顺书写动画。 |
| 12-19 17:22 | `c75cd47` | fix | 汉字笔顺改用 `hanzi-writer-data` 标准数据，修正天/地/人字形与书写中线。 |
| 12-19 17:22 | `bf36fbc` | chore | 新增 `assets/hanzi/convert.py` 笔顺数据转换脚本。 |
| 12-19 17:36 | `ff9927a` | feat | 主界面方形卡片；开场语音改「小脚盘盘坐」并加速；学习模式居中书写后延时移左出图注；底部加「回首页」。 |
| 12-19 17:55 | `5f20391` | feat | 识字首页增加学习/闯关模式选择并扩展到 10 关（天地人你我他一二三四）。 |
| 12-19 18:00 | `448baa4` | feat | 闯关模式先居中书写再提问，答对后才揭示图片注解。 |
| 12-19 19:37 | `1e4606e` | feat | 关卡页左侧新增 3D 小黑猫 `PetView`，随答题反馈做表情动作。 |
| 12-19 20:32 | `5ddce44` | fix | 补全 10 关笔顺数据；首页第二行上移回同列卡片；答对双爪与椭圆嘴型。 |
| 12-19 20:45 | `a1cfe35` | fix | 下一关后焦点回到「答对了」，避免误按连续跳关。 |
| 12-19 21:05 | `2b5fe88` | feat | 首页进度快捷卡 + 关卡分页 + 蓝色焦点统一；闯关按钮交换位置。 |
| 12-19 21:40 | `d482746` | feat | 扩充到 100 个汉字关卡：100 字笔顺 JSON + 90 条讲解音频 + 82 个新场景插图 + 首页预览截断。注意：`getExternalFilesDir` 在该电视报 EACCES，审计图改 `filesDir` + `run-as cat`；`drawArc`/路径等 Canvas 细节见 §7.3。 |
| 12-19 22:05 | `f4af6f3` | fix | 六项体验修正：分页保留焦点、小猫眼泪移到脸颊、老师 logo 与 TV banner、首页副标题内联、下一关固定延时推进、学习模式加「下一关」。 |
| 12-19 22:48 | `aa5b3d5` | feat | 设置页护眼亮度（应用内遮罩）+ versionCode 升 2 刷新老师 logo 缓存。注意：窗口 screenBrightness 被电视忽略；桌面图标缓存需升版本并重启桌面。 |
| 12-20 00:41 | `64e7f7d` | feat | 英语第一关 `apple`：`EnglishLessons`/`EnglishStageView`/`EnglishLessonActivity` + 布局 + `gen_english_audio.py`（14 语音 + 4 音效）+ 主界面入口。真机修正：跳过键须连带吞 ACTION_UP 与连发 DOWN；词卡 apple/苹果胶囊间距；露西收尾挥手手位。截图 v13。 |
| 12-20 00:52 | `193d97b` | docs | 新增开发记录与维护手册（本文档）；将 `app/src/main/assets/audio/` 加入 `.gitignore`，并用 `filter-branch` 从全部历史清除音频后首次推送远程（远程不含任何 mp3）。**注意：提交哈希已因重写历史变化，以 `git log` 为准。** |
| 12-20 01:50 | `9bdc0ca` | feat | 英语大类体验完善（六项）：①英语首页 `EnglishHomeActivity` + 中文翻译开关（首页/关卡页，关闭只朗读英文、中文文字仍显示）；②跟读倒计时 6→3 秒；③短剧语音严格排队 `scheduleVoices` + `AudioManager` 先释放旧播放器再回调；④修复短剧天空闪烁（Paint alpha 调制 shader，设 shader 前重置白色）；⑤闯关提问改「苹果用英语怎么读呢？」，答对后改播中文短剧：只读中文、每句追问「用英语怎么说呢？」、在 6.35/13.0/20.9 秒帧循环精确定格等待「下一句」，去掉答对/答错按钮；⑥露西手臂肘部改外弯（IK 取外侧解）。另：识字开场语音改「小腿盘盘坐，开始学习识字」。注意：定格勿用 `postDelayed`（实测滞后 0.8~1.8s）。截图 v14。 |

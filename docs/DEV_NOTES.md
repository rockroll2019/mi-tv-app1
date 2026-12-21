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
| 版本 | versionCode 4 / versionName 1.3.0（含歌曲/童谣 2 首试点；`releases/baobao-shizi-v1.3.0.apk` 为签名正式版） |
| 视觉基调 | 宣纸暖底 + 白卡大圆角 + 柔和投影；焦点统一「靛蓝实心反白 + 放大 + 抬升」 |
| 开源协议 | MIT（`LICENSE`，Copyright (c) 2026 rockroll2019）；对外文档 `README.md` / `CHANGELOG.md` / `CONTRIBUTING.md` |
| 远程仓库 | `git@github.com:rockroll2019/mi-tv-app1.git`（main 分支；**MIT 开源，运行所需音频与笔顺数据全部随仓库分发**） |

---

## 2. 产品结构与玩法

### 2.1 主界面（MainActivity）

六张方形卡片，**2 行 × 3 列**（基准边长 172dp，按可用宽高自适应；显式串好上下左右焦点），方向键移动焦点、确定进入：

| 卡片 | 主题色 | 状态 | 去向 |
| --- | --- | --- | --- |
| 识字 | 朱砂 brand | 已开放 | `LiteracyHomeActivity`（100 关） |
| 英语 | 靛蓝 indigo | 已开放（情景单词 · 磨耳朵） | `EnglishHomeActivity`（100 关：水果 6 / 颜色 9 / 彩虹 1 / 动物 7 / 数字 20 / 形状 5 / 家人 7 / 身体 6 / 食物 10 / 交通 6 / 学习用品 6 / 家居 5 / 自然 7 / 玩具 5） |
| 古诗词 | 杏黄 amber | 已开放 | `ClassicsHomeActivity`（`category=poem`，38 关） |
| 蒙学 | 玫红 rose | 已开放 | `ClassicsHomeActivity`（`category=mengxue`，32 关） |
| 歌曲 | 青瓷 jade | 已开放（童谣 · 纸艺动画，2 首试点） | `SongHomeActivity`（十二生肖歌 / 一园青菜成了精） |
| 设置 | 灰 slate | 护眼亮度 | `SettingsActivity` |

- 上排：识字 / 英语 / 古诗词；下排：蒙学 / 歌曲 / 设置。
- 顶栏：老师头像 logo + 「宝宝识字」+ 引导语；右上角星数角标（`progress` prefs 的 `stars`）。
- 底部：`识字 100 关 · 英语 100 关 · 古诗词 38 关 · 蒙学 32 关 · 童谣 2 首`（`MainActivity` 按各题库 `list.size` 动态拼接）。

### 2.2 识字大类（100 关）

- **数据**：`Lessons.kt` 维护 100 个 `Lesson`（汉字、拼音、释义、讲解音频名、场景类型等）。改字表或加字需同步笔顺 JSON、场景分支与讲解音频（见 §5）。
- **识字首页（LiteracyHomeActivity）**：关卡分页浏览（每页 10 关）+ 学习/闯关模式选择 + 进度与星星；翻页后焦点保留在翻页按钮上（`goPage` 记录原焦点）；开场语音 `intro_01`（「小腿盘盘坐」1.31s）+ 6 秒后 `intro_02`（「开始学习识字」2.22s），循环播放。
- **关卡页（LessonActivity）**：
  - 学习模式：老师讲解音频 → 米字格笔顺书写动画（`GlyphView`）→ 居中书写后延时移左出图注（`SceneView` 代码插图）→ 右侧「下一关」可连续学习。
  - 闯关模式：先居中书写再提问；家长用「答错了 / 答对了 / 再来一次 / 下一关」控制；答对后才揭示图注并加星；下一关后焦点回到「答对了」。
  - 左侧 3D 小黑猫（`PetView`）随状态做表情动作：`IDLE / TALK / CORRECT / WRONG / RETRY / NEXT`。
- **笔顺数据**：`HanziData` 读取 `assets/hanzi/index.json`（字→文件名）与各字 JSON（hanzi-writer-data 归一化到 0..1 米字格，原点左上）。

### 2.3 英语大类（100 关：14 个类别，按单词类型定制三句句型）

- **入口与首页（`EnglishHomeActivity`）**：主界面英语卡进入英语首页（不再直接进第一关）。
  - 顶栏「英语乐园 / 听单词 · 看短剧 · 磨耳朵」+ 星数；老师开场卡；当前进度快捷卡（未全通关显示「当前进度 / 第 N 关 · word / 按确定直接继续这一关」，全通关显示「全部通关 / 按确定复习上次停留关卡」，点击进入 `continueIndex()` 对应关卡）。
  - 三张选择卡（←/→ 切换）：**学习模式 / 闯关模式 / 中文翻译**。所选模式与翻译开关持久化到 `progress` prefs（`en_home_mode`、`en_translate`，翻译默认开）。
  - 翻译卡：开启「开启：朗读中文翻译」，关闭「关闭：只朗读英文」。**中文文字始终显示**（方便家长看懂），关闭只影响朗读，供孩子切纯英文聆听。
  - 学习进度条（`x / N 关`、已学会数）+ 「选择关卡」分页网格（每页 10 关，5 列 × 2 行；卡片：第 N 关、已学会/进行中/未开始、单词块、中文释义；聚焦整卡靛蓝实心、单词块白底）。底部翻页栏（`第 x / y 页`）。
  - 键位：↑ 进度快捷卡；模式/翻译卡 ↓ 进入当前页当前关卡；←/→ 在模式卡与翻译卡之间移动；翻页按钮 ↑ 回关卡网格。
- **关卡页顶部**：模式切换卡（学习 / 闯关）右侧新增「翻译：开/关」按钮（`transToggle`），点击/确定切换，与首页读写同一 `en_translate`。
- **数据（单一数据源 + 生成）**：
  - 第 1~21 关心智不变：`EnglishLessons.kt` 内 `listOf(lesson(...))`（水果 6 / 颜色 7 / 彩虹 1 / 动物 7），字段 `EnglishLesson(id, word, translation, art, wordAudioEn, wordAudioZh, titleEn, titleZh, titleAudio, quizPromptAudio, lines)`、`EnglishLine(speaker, en, zh, enAudio, zhAudio)`；`lesson()` 工厂中第 1 关提问音频沿用 `en_quiz_prompt`，其余为 `en_quiz_<id>`（`<中文释义>用英语怎么读呢？`）。
  - **第 22~100 关的唯一数据源是 `assets/english_lessons_ext.py`**（79 条 `EXT_LESSONS`，构造函数 `L(n, lid, word, zh, art, title_en, title_zh, l1, l2, l3, quiz=None, word_en=None)`；`quiz` 默认 `"<zh>用英语怎么读呢？"`，`word_en` 默认 `"<Word>."`，个别单音节词用感叹号覆盖）。`python3 assets/gen_lesson_seeds.py` 读该文件生成 Kotlin `EnglishLessonSeed.kt`（`LessonSeed` + `EXT_LESSON_SEEDS`），`EnglishLessons.list = 21 关开关列表 + EXT_LESSON_SEEDS.map { lesson(...) }`。**改第 22~100 关的文案/单词/顺序只改 py 文件并重跑生成脚本**，不要手改 Kotlin 种子文件。
  - `enum WordCategory { FRUIT, COLOR, RAINBOW, ANIMAL, NUMBER, SHAPE, FAMILY, BODY, FOOD, VEHICLE, SCHOOL, HOME, NATURE, TOY }`；`enum WordArt(val category: WordCategory)` 共 100 项（水果 6、颜色 9 含 `BLACK`/`BROWN`、`RAINBOW`、动物 7、数字 `ONE..TWENTY` 20、形状 `CIRCLE/SQUARE/TRIANGLE/STAR/HEART` 5、家人 `MOM/DAD/BROTHER/SISTER/BABY/GRANDMA/GRANDPA` 7、身体 `EYE/EAR/NOSE/MOUTH/HAND/FOOT` 6、食物 `BREAD/EGG/MILK/WATER/RICE/CAKE/COOKIE/CANDY/ICE_CREAM/JUICE` 10、交通 `CAR/BUS/BIKE/TRAIN/PLANE/BOAT` 6、学习用品 `BOOK/PEN/PENCIL/BAG/RULER/CRAYON` 6、家居 `CUP/SPOON/BED/DOOR/CLOCK` 5、自然 `SUN/MOON/CLOUD/RAIN/SNOW/TREE/FLOWER` 7、玩具 `BALL/KITE/BALLOON/DOLL/ROBOT` 5）。`WordArt.isFruit` 现为 `category == WordCategory.FRUIT`；`WordArt.numberValue: Int?` 给数字关取 1..20。
  - 单词选词原则：简单、常见、适合学龄前儿童（优先单音节 / 常用词）。

| 关 | 类别 | 词 | 三句句型规则（每关按词义定制，不套模板） | 标题 / 中文 |
| --- | --- | --- | --- | --- |
| 1~6 | 水果 | apple / banana / orange / pear / grape / peach | `This is an <fruit>.` / 摘果吃果句（`Yum! I am eating an <fruit>.` 等） / `I like <fruits>.` | `<Fruit> Tree`（苹果树…葡萄藤）/ 见原表 |
| 7~13 | 颜色 | red / yellow / blue / green / pink / purple / white | `This is <color>.` / `The balloon is <color>.` / `I like <color>.` | `<Color> Balloons / <色>气球` |
| 14 | 彩虹 | rainbow | `Look! A rainbow!` / `It has many colors.` / `I love the rainbow.` | The Rainbow / 彩虹 |
| 15~21 | 动物 | cat / dog / bird / fish / duck / rabbit / panda | `This is a <animal>.` / 动物特征句（`The cat says meow.` 等） / `I like <animals>.` | The Little <Animal> / 小<动物> |
| 22~41 | 数字 | one ~ twenty | **苹果计数**：`I have <n> apple(s).` / `I see <n> apple(s).` 交互起句，第二句讲这些苹果的位置或状态（`One apple is red.` / `Two apples in my bag.` / `Three apples on the tree.` / `Seven apples look yummy.` / `Eight apples in a row.` / `Ten apples for my friends.` / `Fifteen apples in the box.` / `Sixteen apples grow on the tree.` / `Twenty apples fill the box.` …，20 关各不相同），第三句 `I can count to <n>.`（twenty 为 `I can count to twenty!`）。词卡/提问中文为「数字一…数字二十」，提问「数字五用英语怎么读呢？」 | One Apple / 一个苹果 … Twenty Apples / 二十个苹果 |
| 42~43 | 颜色（补） | black / brown | `This is black.` / `The cat is black.` / `I like black.`（brown：`The bear is brown.`） | Black Balloons / 黑气球；Brown Balloons / 棕气球（词卡为颜料滴；短剧 BLACK 场景加夜空星光、BROWN 场景加草地蘑菇与蝴蝶） |
| 44~48 | 形状 | circle / square / triangle / star / heart | `This is a <shape>.` / 形状特征句（`A circle is round.` / `A square has four sides.` / `A triangle has three sides.` / `The star shines at night.` / `A heart means I love you.`） / `I can draw a <shape>.` | The Little Circle/Square/Triangle/Star/Heart / 小圆形·小正方形·小三角形·小星星·小爱心 |
| 49~55 | 家人 | mom / dad / brother / sister / baby / grandma / grandpa | `This is my <member>.`（baby 为 `This is a baby.`） / 陪伴动作句（`My mom gives me a hug.` / `My dad plays with me.` / `My brother reads with me.` / `My sister sings with me.` / `The baby smiles at me.` / `My grandma tells me stories.` / `My grandpa walks with me.`） / `I love my <member>.`（baby 为 `The baby is so cute.`） | My Mom/Dad/Brother/Sister/Grandma/Grandpa / 我的…；The Little Baby / 小宝宝 |
| 56~61 | 身体 | eye / ear / nose / mouth / hand / foot | `This is an/a <part>.` / `I <see/hear/smell/eat/clap/walk> with my <parts>.` / 指令句（`Close your eyes!` / `Listen with your ears!` / `Touch your nose!` / `Open your mouth!` / `Wash your hands!` / `Touch your feet!`） | My Eyes/Ears/Nose/Mouth/Hands/Feet / 我的眼睛·耳朵·鼻子·嘴巴·小手·小脚 |
| 62~71 | 食物 | bread / egg / milk / water / rice / cake / cookie / candy / ice cream / juice | `This is <food>.`（egg/ cake/ cookie 加 a，ice cream 不加） / 食用场景句（`I eat bread for breakfast.` / `I drink milk every day.` / `We eat cake on my birthday.` / `I drink orange juice.` …） / 评价句（`Milk makes me strong.` / `The cake is sweet.` / `Too much candy is not good.` …） | Yummy Bread / 香香的面包、The Little Egg / 小鸡蛋、A Glass of Milk / 一杯牛奶 等 |
| 72~77 | 交通 | car / bus / bike / train / plane / boat | `This is a <vehicle>.` / 出行句（`The car goes fast.` / `I go to school by bus.` / `I ride my bike in the park.` / `The train goes choo choo.` / `The plane flies in the sky.` / `The boat sails on the water.`） / 补充句（`Let's go in the car!` / `The bus is big and yellow.` / `I like to ride the train.` / `Row row row your boat!` …） | The Little Car / 小汽车、The Big Bus / 大公交车、My Little Bike / 我的小自行车 等 |
| 78~83 | 学习用品 | book / pen / pencil / bag / ruler / crayon | `This is a <item>.` / 用法句（`I read a book every day.` / `I write with a pen.` / `I draw with a pencil.` / `My bag is full of books.` / `I draw a line with a ruler.` / `I draw with crayons.`） / 评价或提醒句（`Books are fun.` / `Put the cap on the pen.` / `Crayons are colorful.` …） | My Little Book / 我的小书、My Pen / 我的钢笔、The Little Pencil / 小铅笔 等 |
| 84~88 | 家居 | cup / spoon / bed / door / clock | `This is a <item>.` / 使用场景句（`I drink water with my cup.` / `I eat rice with a spoon.` / `I sleep in my bed at night.` / `Please open the door.` / `The clock says tick tock.`） / 指令/评价句（`Put the cup on the table.` / `Make your bed!` / `Close the door, please.` / `It is time to sleep.`） | My Little Cup / 我的小杯子、The Little Spoon / 小勺子、My Little Bed / 我的小床、The Little Door / 小门、The Little Clock / 小时钟 |
| 89~95 | 自然 | sun / moon / cloud / rain / snow / tree / flower | 介绍句（`Look! The sun is up.` / `Look! The moon is up.` / `This is a cloud.` / `Look! It is raining.` / `This is snow.` / `This is a tree.` / `This is a flower.`） / 特征句（`The sun is bright and warm.` / `The moon shines at night.` / `The cloud is soft and white.` / `Snow is white and cold.` / `The flower smells sweet.` …） / 感受句（`I like the sun.` / `Good night, moon!` / `Let's build a snowman!` / `Birds sing in the tree.` / `I water the flowers.` …） | The Bright Sun / 明亮的太阳、The Little Moon / 小月亮、The White Cloud / 白云、Rain Rain / 下雨啦、White Snow / 白白的雪、The Big Tree / 大树、The Little Flower / 小花 |
| 96~100 | 玩具 | ball / kite / balloon / doll / robot | `This is a <toy>.` / 玩耍句（`I play with my ball.` / `I fly a kite in the park.` / `I have a big red balloon.` / `I play with my doll.` / `The robot can walk and dance.`） / 感叹/指令句（`Throw the ball to me!` / `The kite flies high.` / `Balloons can fly up high.` / `I love my doll.` / `I like my robot.`） | Play with the Ball / 一起玩球、Fly a Kite / 放风筝、The Red Balloon / 红气球、My Little Doll / 我的洋娃娃、The Little Robot / 小机器人 |

  - 参考 21 关通用句型（上面表格 1~21 行）：水果 `This is an apple.` / `Yum! I am eating an apple.` / `I like apples.`；颜色 `This is <color>.` / `The balloon is <color>.` / `I like <color>.`；彩虹 / 动物见原说明。
  - **语法一致性**：数字 1 用单数 `apple` / `is`，≥2 用复数 `apples` / `are`；`quiz` 中文用「数字N」而非单字，避免「一用英语怎么读呢？」不自然。
- **词卡与短剧图形**（`EnglishStageView` + `WordGlyphs.kt`）：
  - `EnglishStageView.drawWordIcon` 分派：水果 `drawFruit`、颜色 `drawPaintBlob`、彩虹 `drawRainbowIcon`、**数字 `drawNumberIcon`**（浅黄圆底 r=152、蓝色大数字 196px + 下方 n 个小苹果：≤5 个 ar=17 单行 y=88；≤8 个 ar=13；≤10 个 ar=11.5；≥11 个 ar=11 分两行 y=66/行距 2.35ar）、其余类别 **`drawObjWordIcon`**（落影 + `WordGlyphs.draw` 以 `r/106` 缩放）；动物仍走原 `drawAnimal` 分支。
  - **`WordGlyphs.kt`**（约 1650 行，`internal object WordGlyphs`）：新建统一矢量图标库，`draw(c, art, t, react)` 在中心原点 ±100 坐标系画约 60 个图标（形状、7 个人物 `person(style 0..5)`、五官手脚、食物、交通工具、文具、家居、自然、玩具）；含 `face` 表情（`react > 0.6` 笑眼弧线）与 `fill/stroke/textPaint/path/oval` 原语。
  - **短剧场景**（`drawSceneFeature` 按 `art.category` 分派）：水果 → `drawOrchardTree`；颜色 → `drawColorScene`（BLACK 加夜空 7 颗星、BROWN 加草地蘑菇与蝴蝶）；彩虹 → `drawRainbowScene`；动物 → `drawAnimalScene`；**数字 → `drawNumberScene`**（中心白圆底、顶部木牌显示数字、苹果按 n 逐颗弹出并随 6.68/16.82/17.42s 三组跳跃；`showFxCenter` 为 (1010,330)）；其余类别 → **`drawObjectScene`**（中心 (952,338) 白圆底 + `WordGlyphs.draw` 2.35 倍缩放、idle 浮动与 6.70/16.84/17.42s 三次跳起；`showFxCenter` 为 (952,338)）。
  - 非水果、非数字的新类别关卡短剧语音/时间轴完全复用 21 关时间表（2250/6650/16650 气泡，2350/4550/8300/12100/16750/19050/21200/22600 播报，6.72s `en_sfx_chime`）。

| # | 单词 | 释义 | 标题 | 图画类型 / 短剧场景 |
| --- | --- | --- | --- | --- |
| 1 | `apple` | 苹果 | The Apple Tree / 苹果树 | 果园苹果树 |
| 2 | `banana` | 香蕉 | The Banana Tree / 香蕉树 | 香蕉树（假茎 + 大宽叶 + 香蕉串） |
| 3 | `orange` | 橙子 | The Orange Tree / 橙子树 | 深绿果树 |
| 4 | `pear` | 梨 | The Pear Tree / 梨树 | 暖绿果树 |
| 5 | `grape` | 葡萄 | The Grape Vine / 葡萄藤 | 木架葡萄藤（垂挂葡萄串） |
| 6 | `peach` | 桃子 | The Peach Tree / 桃树 | 嫩绿果树 + 粉色桃花 |
| 7 | `red` | 红色 | Red Balloons / 红气球 | 颜料滴词卡；三个红气球 + 红蝴蝶 / 红花 |
| 8 | `yellow` | 黄色 | Yellow Balloons / 黄气球 | 黄气球 + 暖阳光芒 / 黄蝴蝶 |
| 9 | `blue` | 蓝色 | Blue Balloons / 蓝气球 | 蓝气球 + 蓝蝴蝶 |
| 10 | `green` | 绿色 | Green Balloons / 绿气球 | 绿气球 + 小灌木 / 绿蝴蝶 |
| 11 | `pink` | 粉色 | Pink Balloons / 粉气球 | 粉气球 + 粉色花枝 / 粉蝴蝶 |
| 12 | `purple` | 紫色 | Purple Balloons / 紫气球 | 紫气球 + 紫花 / 紫蝴蝶 |
| 13 | `white` | 白色 | White Balloons / 白气球 | 白气球 + 白云（白颜料滴靠深色描边看清） |
| 14 | `rainbow` | 彩虹 | The Rainbow / 彩虹 | 六色彩虹词卡；雨后大彩虹从两端向中间画出，两朵大云托住两端 |
| 15 | `cat` | 猫 | The Little Cat / 小猫 | 橘猫坐姿（额纹 + 胡须 + 摇尾） |
| 16 | `dog` | 狗 | The Little Dog / 小狗 | 棕狗坐姿（垂耳 + 吐舌 + 摇尾） |
| 17 | `bird` | 鸟 | The Little Bird / 小鸟 | 蓝色小鸟（扇翅蹦跳） |
| 18 | `fish` | 鱼 | The Little Fish / 小鱼 | 池塘场景：橙色小鱼探头 / 跃出水面 + 水花 |
| 19 | `duck` | 鸭子 | The Little Duck / 小鸭 | 池塘场景：黄鸭浮水拍翅 |
| 20 | `rabbit` | 兔子 | The Little Rabbit / 小兔 | 奶白小兔（长耳 + 门牙 + 圆尾） |
| 21 | `panda` | 熊猫 | The Little Panda / 熊猫 | 黑白熊猫抱青竹 |
  - 颜色 / 彩虹 / 动物关与水果关共用同一套 3 句与短剧时间轴：颜色台词 `This is <color>.` / `The balloon is <color>.` / `I like <color>.`；彩虹 `Look! A rainbow!` / `It has many colors.` / `I love the rainbow.`；动物 `This is a <animal>.` / `<动物特征句：The cat says meow. / The rabbit can hop. …>` / `I like <复数>.`。
- **学习模式**（`EnglishLessonActivity`）：
  1. 词卡：左侧英文（大字，按长度 86/102/126/148 自适应）+ 中文胶囊，右侧代码绘制的对应图（水果 / 颜料滴 / 彩虹 / 小动物）+ 星光；气泡「今日单词」；
  2. 朗读英文单词；**翻译开启**时再朗读中文翻译，**翻译关闭**时跳过中文朗读直接进倒计时（中文文字照常显示）；
  3. **3 秒**跟读倒计时环（`COUNTDOWN_MS = 3000`；气泡「跟我读 / 大声读一读，按确定键可以跳过」），期间按「确定」可跳过（`skipKeyConsumed` 连带吞掉抬起事件）；
  4. 词卡与图片缩放淡出并散成彩色粒子（消散转场）；
  5. 约 24 秒情景短剧（100 关共用同一套角色动作关键帧，主体与场景按 `art.category` 分组变化）：
     - 水果：露西走进果园 → 指着挂在树上/架下的水果 → 水果掉落、接住咬一口 → 举着挥手；
     - 颜色：露西指向三个同色气球 → 6.65s 气球轻弹上浮 → 双手举起欢呼；
     - 彩虹：露西入场时彩虹从两端向中间画出（0.45~2.35s）→ 指着彩虹、挥手指向 → 双手欢呼；
     - 动物：草地（fish / duck 为池塘）小动物在右侧 → 露西指向 → 6.72s 动物跳一下 / 跃出水面 / 拍翅 → 16.88s 连跳、欢呼；
     - 数字：中心白圆底 + 顶部木牌数字 → 苹果按 1..n 逐颗弹出 → 6.7 / 16.8 / 17.4s 苹果分组跳起 → 欢呼；
     - 形状 / 家人 / 身体 / 食物 / 交通 / 学习用品 / 家居 / 自然 / 玩具：`drawObjectScene` 中心白圆底画 `WordGlyphs` 大图标（idle 浮动 + 6.70 / 16.84 / 17.42s 三次跳起），露西走展示模式手势；
     - 收尾统一回扣 `word / 释义`；
  6. 短剧语音用 `scheduleVoices` **严格排队**：到达最早开始时间且上一条播完才播下一条（根治抢读/重叠）。翻译开启：标题 + 每句英文 + 中文（中文以 0.32 alpha 占位，中文朗读开始时 `revealZhLine` 揭示）+ 收尾英/中单词；翻译关闭：只播英文（标题 / 三句英文 / 收尾英文单词），气泡中文完整显示（`dimZh = 1f`）；
  7. 非语音音效：水果关 7.35s `en_sfx_thud`、7.75s `en_sfx_crunch`；颜色 / 彩虹 / 动物关在 6.72s 播一声 `en_sfx_chime`（主体反应）——不要给非水果关播咬水果音效；
  8. 画面播满 `DRAMA_DURATION` 且语音队列全部播完才 `onDramaEnd`（气泡保持、小猫 CORRECT、聚焦「下一关」）。
- **闯关模式**：
  - 提问：气泡「老师提问 / What's this in English? / `<中文释义>`用英语怎么读呢？」并播 `lesson.quizPromptAudio`（每关独立提问音频）；词卡不显示中文，替换为「读给爸爸妈妈听」呼吸胶囊；底部 `quizBar`：「再来一次 / 答错了 / 答对了 / 下一关 / 回首页」。
  - 答错：词卡抖动、小猫难过、`en_fb_wrong`、「再想一想 Try again!」；再来一次重播提示与提问。
  - 答对：★ +1、记 `en_done_<id>` 与 `last_en_index`、揭示中文、`en_fb_correct`，随后切入**中文短剧**：`quizBar` 隐藏，底部换成 `quizDramaBar`（提示文案 + 「下一句」+ 「回首页」，不再有「答对了 / 答错了」）。
  - **中文短剧（逐句停顿引导）**：
    - 只朗读中文台词，**不播英文语音**；每句中文读完，气泡切为「用英语怎么说？ / `<英文句子>` / `<中文>`」并播 `zh_ask_sentence`（「用英语怎么说呢？」）；
    - 动画在固定短剧时间点 **6.35s / 13.0s / 20.9s** 精确冻结（`EnglishStageView` 帧循环内按虚拟时钟判定 `pauseAtMs`，不受主线程消息延迟影响），底部提示改为「请引导孩子说出这句英语，再按「下一句」继续」；
    - 动画已定格且追问语音读完（`quizDramaFrozen && quizAskDone`）后才响应「下一句」（`quizDramaPaused`）；家长按「下一句」→ 恢复动画并进入下一段，共 4 段（三句台词 + 尾声）；
    - 尾声：只读 `lesson.wordAudioZh`（如 `zh_word_apple`），到达 `DRAMA_DURATION` 且读完 → 气泡「学会了 / word / 释义」，按钮变「下一关」；再按 → 下一关的提问（`index + 1 < list.size`）或最后一关「全部完成」态（提示「这一关已经完成啦，按「回首页」返回英语乐园」，焦点「回首页」）。
  - 短剧时间轴（以第 1 关 `apple` 为例，`DRAMA_DURATION = 24150ms`；**所有关卡共用同一时间点**，只替换 `en_lN_* / zh_lN_*`、`en_word_* / zh_word_*` 语音与画面主体；水果关下表里的苹果掉落 / 接住 / 咬 / 咀嚼动作，在颜色 / 彩虹 / 动物关对应为 6.65s 主体反应（气球轻弹 / 彩虹呼吸 / 动物跳一下）与 7.35s 惊喜张嘴；16.75s 的举高改为双手举起欢呼；同一时间点由 `EnglishStageView` 视觉关键帧与 `EnglishLessonActivity` 排程共用）：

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

- **角色与音色约定（外部 TTS）**：

| 用途 | 语言 | 说明 |
| --- | --- | --- |
| 英语老师/露西（Lucy） | 英文 | 女声；露西台词用原速 |
| 短剧英文标题 / 男声备选 | 英文 | 男声 |
| 英语大类中文旁白（统一，含 `zh_ask_sentence` 追问） | 中文 | 女声 |

### 2.4 设置（SettingsActivity）

- 仅「护眼亮度」：10 档滑条（`LevelSlider`，←/→ 步进 100%→10%，默认 100%），`app_settings` prefs 持久化。
- 实现：`DisplaySettings.apply(activity)` 在 decorView 顶层叠加不拦截按键的半透明黑膜（`alpha = (1-brightness)*0.58`，最暗约压到 42%）。Main/LiteracyHome/Lesson/EnglishLesson/Settings 的 `onCreate` + `onResume` 均调用。
- 未做音量设置（原因见 §7.1 第 6 条）。

### 2.5 古诗词与蒙学（古诗 38 关 + 蒙学 32 关 = 70 关）

- **入口**：主界面「古诗词」「蒙学」两张卡分别进入 `ClassicsHomeActivity`（`EXTRA_CATEGORY = "poem" / "mengxue"`），两类共用同一首页与关卡页；主题色古诗杏黄 `Tones.amber`、蒙学玫红 `Tones.rose`。
- **内容来源**：素材导出数据目录（由环境变量 `CLASSICS_SRC` 指定，含 `volumes/gushi.json`、`volumes/qimeng.json`），音频与逐字拼音直接采用源数据（App 不做拼音推算）。选篇配置在 `assets/classics_select.py`：
  - 古诗 38 首（以热度第一档为主 + 少量第四档常见幼儿名篇）：静夜思、咏鹅、画、风、所见、小池、村居、古朗月行、登鹳雀楼、春晓（源题名「春眠」）、咏柳、江雪、寻隐者不遇、鹿柴、竹里馆、独坐敬亭山、池上、梅花、山行、早发白帝城、望庐山瀑布、绝句、枫桥夜泊、九月九日忆山东兄弟、望天门山、元日、小儿垂钓、村晚、题西林壁、饮湖上初晴后雨、草（节选，前四句）、相思、游子吟（六句）、回乡偶书、清明、赠汪伦、山村咏怀、晓出净慈寺送林子方。
  - 蒙学 32 关：三字经 3（教育之要 8+6、礼仪孝悌 6）、弟子规 8（总叙 4、入则孝 8/8/6/6、出则悌 8/8/6）、小儿语 15（每课 8 行）、笠翁对韵 6（一东～六鱼，各 4 行；源数据无解读 → 听解读置灰）。
  - 源数据缺《悯农》《敕勒歌》《七步诗》《江南》《送元二使安西》，首批不含；后续可在 `classics_select.py` 扩充。
- **数据（脚本生成 `ClassicLessons.kt`）**：
  - `ClassicCategory { POEM, MENGXUE }`
  - `ClassicLine(text, pinyin[], midPunctAfter, punct, readAudio, hintAudio)`：`text` 为纯汉字、与 `pinyin` 逐字对齐；`midPunctAfter=3` 用于三字经 / 弟子规 6 字行在中间插「，」；`punct` 为行末标点。
  - `ClassicExplain(text, audio, fromLine, toLine)`：连续相同解读文本 + 相同音频内容合并为一段（古诗逐句 4~6 段、小儿语 4 段、三字经/弟子规整章 1 段、xgs/ygs 整首 1 段、笠翁对韵为空）。
  - `ClassicLesson(n, id, category, title, author, dynasty, lines, explains)`；`ClassicLessons.poems`（38）、`mengxue`（32）、`list(category)`、`findByIndex(category, index)`。
- **首页（`ClassicsHomeActivity`，两类共用）**：结构沿用英语首页——老师开场卡、当前进度快捷卡、三张选择卡「学习模式 / 闯关模式 / 闯关提示」（`cl_home_mode`、`cl_hint_on` 持久化，提示默认开）、进度条（`x / 38` 或 `x / 32` 关，段距 3dp）、分页网格（每页 10 关，5 列 × 2 行；卡片：第 N 关、已学会/进行中/未开始、标题最多两行自适应字号、作者 · 朝代）、分页栏（各 4 页）。提示开关卡：开启「开启：先读前两个字」/ 关闭「关闭：只显示整句，不提示」。
- **关卡页（`ClassicsLessonActivity`，两类共用）**：
  - 顶部：模式切换胶囊（学习模式 / 闯关模式）、**提示：开/关**（关卡内一键切换，与首页写同一 `cl_hint_on`）、右侧 `crumb`（`古诗词 · 第 N 关 / 38` 或 `蒙学 · 第 N 关 / 32`）、星星。
  - **学习模式**：标题 + 作者·朝代 + 带逐字拼音的诗文；进入自动逐行朗读（行间 320ms，当前行主题浅底高亮、其余半透明；读完停留并提示「朗读完成」）。≤4 行单列，>4 行（游子吟 6 行、小儿语 / 三字经 / 弟子规 8 行）自动分两列均衡。底部「回首页 / 听解读 / 去闯关 / 再读一遍」（默认焦点「再读一遍」）。
  - **闯关模式**：一次只显示一句（42sp 大字 + 15sp 拼音）；提示开 → 先读前两字（`hintAudio`，前两字胶囊高亮），气泡「先听前两个字，请接下去。」；提示关 → 不播提示，气泡「请读这一句，家长判对错。」。家长按键「回首页 / 听解读 / 再来一次 / 答错了 / 答对了 / 下一句」：答错抖动 + `fb_wrong`（读完自动重播前两字，提示关不重播）；答对 `fb_correct`、整行转青并自动聚焦「下一句」；最后一行答对 → 整关完成：首次通过 `stars+1` 并写 `classic_done_<id>`，在诗句下方弹出「★ 太棒了！」，按钮变「下一关 ›」（末关变「回首页」）；再按则带着闯关模式进入下一关。
  - **听解读**：按解读段显示「听解读 · 第 x / y 段」、该段原文（20sp 带拼音，>4 行两列）+ 讲解文字卡，自动连播各段（段间 550ms，播完自动下一段、末段停读）；`dispatchKeyEvent` 全局拦截 ↑/↓ 换段（边界重听）、确定/回车重听本段、←/→ 吞掉；返回键退回原界面且保持原状态（学习模式暂停在当前句；闯关保持当前题 / 答对 / 完成状态）。无解读的关卡（笠翁对韵）按钮置灰，点击 Toast「本关暂无解读」。
- **音频**：`assets/audio/classics/<workId>/<原文件名>.mp3`（行朗读 `N_r.mp3`、解读 `g0_t.mp3` / `N_t.mp3`，按原文件名去重，571 个）；前两字提示音 `assets/audio/classics/hints/hNNN.mp3`（345 条去重，统一音色，0.72~0.94s）。合计 916 个、约 8.2MB。

### 2.6 歌曲 · 童谣（2 首试点：十二生肖歌 / 一园青菜成了精）

- **入口**：主界面「歌曲」卡 → `SongHomeActivity`（青瓷 jade 主题）→ 选歌 → `SongPlayerActivity` 全屏播放；当前仅 2 首试点，后续按 `Songs.list` 自动扩展（每页 10 首，每行 5 首）。
- **内容**：传统公有领域童谣 2 首 —— 《十二生肖歌》（12 句：老鼠前面走…肥猪整天睡不够，42.0s）、《一园青菜成了精》（12 句：出了城门往正东…打得黄瓜上下青，43.6s）。字幕为纯汉字一句一显（不含拼音 / 英文）。
- **数据管线**：`assets/songs_select.py`（歌单与 12 句歌词）→ `assets/gen_songs_content.py`（读取环境变量 `SONGS_SRC` 指定的素材目录，校验 `lyric_timeline.json` 句数 / 起点递增 / 末句早于 `last_end`，用 ffmpeg 截取到成曲结尾并转码 → 生成 `Songs.kt` 与 `assets/audio/songs/<id>.mp3`）。
  - 转码：`ffmpeg -i src -t <end> -map_metadata -1 -map_chapters -1 -id3v2_version 0 -write_id3v1 0 -ar 48000 -ac 2 -c:a libmp3lame -b:a 96k`，输出无 ID3 标签（公开分发，不含生成器 AIGC 头）；实测 `shengxiao.mp3` 504,864B / 42.05s、`tongyao.mp3` 524,160B / 43.66s。
  - 数据模型 `Songs.kt`（生成文件）：`SongLine(text, startMs)`、`Song(id, title, subtitle, scene, audio, durationMs, lastEndMs, lines)`、`Songs.list`、`Songs.findByIndex(index)`；`audio` 字段为 `songs/<id>`（不含扩展名）。
- **童谣首页（`SongHomeActivity`）**：顶栏「童谣乐园 / 听童谣 · 看纸艺 · 跟着唱」+ 星星；老师开场卡；听歌进度（`已听完 n / 2 首`、分段进度条、已听完 n 首）；童谣卡片网格（序号「第 N 首」、状态「已听完 / 待听」、卡内标题 + 副标题、时长 · 句数 · 纸艺小剧场）；不足 5 首时卡片自适应铺满一行（>5 首才补列占位保持列宽一致）；一页时隐藏分页栏。焦点记忆与 `MainActivity` 一致（返回保留原聚焦卡片）。
- **播放页（`SongPlayerActivity`）**：全屏 `SongStageView`（1600×900 设计坐标等比铺满，保留 16:9）+ 左上标题胶囊「当前序号 / 总数 · 歌名」+ 右上键位提示；`MediaPlayer` 从 `assets.openFd("audio/songs/<id>.mp3")` 播放，`FLAG_KEEP_SCREEN_ON` 保持常亮。
  - 按键（Activity 级 `onKeyDown` 处理，页面无可聚焦按钮；`onKeyUp` 一并吞掉，长按重复只吞不触发）：**确定** 暂停 / 继续（听完后 → 立即下一首，末首回首页）；**← / →** 上一首 / 下一首（循环）；**↓** 重听当前首；**返回** 回童谣首页。媒体键播放/暂停/切歌同样映射。
  - 暂停：`mp.pause()` + 舞台停止刷新并定格在当前帧，中央浮层「已暂停 / 按确定继续播放」；继续：`mp.start()` + 恢复帧循环。
  - 听完：首次听完写 `progress` prefs `song_done_<id>=true` 并 `stars+1`；浮层「听完啦！ ★ +1 / 马上听下一首：xxx」（末首为「全部听完啦，马上回到歌单」），停留 2 秒自动连播下一首，末首自动返回歌单；期间按确定立即跳转。`onPause` 时取消自动连播并暂停音频（`isFinishing` 不暂停），回到前台后由用户按确定继续。
- **舞台与动画（纯 Canvas 纸艺风格）**：
  - `SongStageView.kt`（约 420 行）：设计坐标 `DW=1600 × DH=900`；`setSong(song)`、`setPlaying(bool)`、`refreshPosition()`、`positionProvider: (() -> Long)?`（播放页接 `MediaPlayer.currentPosition`）；播放时每 33ms 读一次位置重绘（`postDelayed(frame, 33)`），`onAttachedToWindow` 补启帧循环；宣纸底纹一次生成 800×450 小 Bitmap 放大铺底（确定性 LCG，无随机闪烁）；`drawSubtitle` 按 `startMs` 找当前句，句尾取下一句起点 / `lastEndMs`，淡入淡出各 300ms，字号 62/58/52 按字数自适应，宣纸渐变卡片 + 投影 + 细边 + 墨字，位置 `cy=774`。
  - 公共绘制工具与复用对象（`fillPath / oval / roundRect / poly / dot / strokePath / lineSeg / rectOf / drawPaperTree / drawPaperCloud / drawGrassTuft / drawMound`，缓动 `easeOut / smooth01 / pulseAt`，画笔 `fillP / lineP / pathA / rectA / ovalA / notePaint`）全部为顶层 `internal`，两套分镜共用。
  - `SongStageScenes.kt`（约 1250 行）：
    - `drawShengxiaoScene`：远山 / 山道 / 云 / 小屋 / 树 / 草丛 / 花；12 只生肖分两排（上排鼠牛虎兔龙蛇 y=432 k=0.86，下排马羊猴鸡狗猪 y=706 k=1.0），当前句生肖做专属动作（鼠碎步张望、牛慢走点头、虎压低弹起 + 吼声波纹、兔抖三抖 + 花瓣、龙升空 + 小云、蛇扭动、马跳山沟 + 尘土、羊鞠躬、猴翻筋斗、鸡啄 + 音符、狗张望、猪趴下 + Zzz）；镜头按当前句轻推近 4% 并纵向微跟随（**不做横向平移，保证 12 只始终完整入镜**）。
    - `drawTongyaoScene`：城门（第 1 句门洞亮 + 镜头左右轻移）、绿头萝卜 / 红头萝卜（第 3/4 句戴冠）、小葱 6 根（第 7 句依次出银杆枪）、豆芽菜（第 5 句鞠躬递卷轴）、胡萝卜（第 6 句挂帅令旗）、韭菜 6 根（第 8 句双刃）、辣椒 / 茄子 / 大蒜（裂瓣）/ 黄瓜（弹跳）四色混战（第 9~12 句放射命中特效）、篱笆 / 树 / 菜叶丛；彩纸屑在第 2 句、第 11~12 句与尾奏飘落。
- **音频**：`assets/audio/songs/shengxiao.mp3`、`tongyao.mp3`（96kbps 立体声 48kHz，约 1.0MB，入库）。

---

## 3. 制作过程（里程碑）

| 阶段 | 内容 |
| --- | --- |
| 0. 调研 | 通过局域网 adb 连接小米电视（`<电视IP>:5555`）；评估电视语音交互限制 → 采用遥控器方向键交互；评估 TTS：外部中文语音合成用于汉字讲解与英语配音。 |
| 1. 首个可运行版本 | 3 关识字、毛玻璃 UI、本地生成 TTS 讲解音频（commit `d701197`）。 |
| 2. 视觉与交互重构 | 建立设计令牌 `Ui.kt`（宣纸暖底 + 靛蓝焦点）、分段模式切换、`GlyphView` 笔顺书写动画、笔顺数据改用 `hanzi-writer-data` 标准数据（`cb2749a`、`c75cd47`、`bf36fbc`）。 |
| 3. 内容与玩法扩展 | 主界面方形卡片；识字首页学习/闯关模式；10 关→**100 关**（100 字笔顺 JSON + 90 条新讲解音频 + 82 个新场景插图，`SceneView` 纯代码绘制）；左侧 3D 小黑猫 `PetView`；老师头像 logo 与 TV banner（`ff9927a`→`d482746`）。 |
| 4. 体验打磨 | 六项修正（分页焦点保留、小猫眼泪位置、老师 logo、首页副标题内联、下一关稳定推进、学习模式加下一关）；设置页护眼亮度（应用内遮罩）+ versionCode 升 2 刷新桌面图标缓存（`f4af6f3`、`aa5b3d5`）。 |
| 5. 英语大类 | 第一关 `apple`：`EnglishLessons.kt` + `EnglishStageView.kt`（1600+ 行纯 Canvas 矢量舞台）+ `EnglishLessonActivity.kt` 双模式 + 布局；TTS 生成 14 条语音 + 4 条程序化音效；真机验收并修 3 处问题（跳过键抬起事件泄漏重播、词卡中文胶囊压字、收尾挥手手位）（`64e7f7d`）。 |
| 6. 仓库治理 | 将 TTS 音频从全部历史中清除并加入 `.gitignore`；新增本开发记录文档；首次推送 GitHub。 |
| 7. 英语体验完善 | 英语首页（`EnglishHomeActivity`）+ 中文翻译开关（首页 / 关卡页，关闭后只朗读英文、文字仍显示）；跟读倒计时 6→3 秒；短剧语音严格排队消除抢读；修复短剧天空随帧闪烁（Paint alpha 调制 shader）；闯关提问改「苹果用英语怎么读呢？」；答对后改播中文短剧并逐句追问「用英语怎么说呢？」+ 精确定格等待家长按「下一句」；露西手臂肘部改外弯；开场语音改「小腿盘盘坐，开始学习识字」。截图 v14。 |
| 8. 英语 6 关水果 | 新增 5 关水果单词 `banana / orange / pear / grape / peach`（第 2~6 关，`FruitKind` 区分）；`EnglishStageView` 泛化为 6 种水果矢量绘制（苹果/香蕉/橙子/梨/葡萄/桃子）+ 三类果园场景（共用果树 / 香蕉树 / 葡萄架）+ 词卡单词与中文动态化；每关独立闯关中文提问音频；`gen_english_audio.py` 新增 50 条语音（共 65 条英语语音 + 4 音效）；修「Pear.」被读成拼读 5s+ 改读「A pear.」。 |
| 9. 英语扩到 21 关 | 新增 15 关：颜色 7（`red / yellow / blue / green / pink / purple / white`）、彩虹（`rainbow`）、动物 7（`cat / dog / bird / fish / duck / rabbit / panda`）。`FruitKind` 更名 `WordArt`（21 个类型 + `isFruit` 扩展），`EnglishLessons.kt` 用 `lesson(n, …)` 统一构造 21 关；`EnglishStageView` 新增词卡图标（颜料滴 / 六色彩虹 / 7 种小动物）、颜色气球短剧、雨后彩虹短剧、动物草地与池塘（fish / duck）短剧，`drawLucy` 增加「展示模式」手势关键帧（指 → 张手 → 双手欢呼 → 挥手）；`gen_english_audio.py` 按表批量新增 150 条语音（共 215 条语音 + 4 音效，共 326 个 mp3）；修 `Blue. / Rainbow. / I like blue.` 被拖长 2~3.5s（改 `Blue! / Rainbow! / I like blue!`）。真机验收 15 关学习模式（词卡 + 短剧各关键时刻）、红色关闯关中文短剧三处定格与尾声、黄色关下一关衔接、末关全部完成文案；修英语首页布局：3 页分页栏出现后原间距在 1080p 下溢出、分页栏被裁到屏外（压缩顶部/模式/进度/卡片高度至 116dp，1080p 实测分页栏完整可见且可翻 3 页）。截图 v15。 |
| 10. 英语扩到 100 关 | 新增 79 关：数字 20（`one..twenty`）、颜色补 2（black/brown）、形状 5、家人 7、身体 6、食物 10、交通 6、学习用品 6、家居 5、自然 7、玩具 5。**三句句型按类别/词义定制**（如 `five` → `I have five apples. / Five apples in my bag. / I can count to five.`），数据源为 `assets/english_lessons_ext.py` → `gen_lesson_seeds.py` 生成 `EnglishLessonSeed.kt`；`WordArt` 扩到 100 项并引入 `WordCategory` / `numberValue`；新建 `WordGlyphs.kt`（约 60 个矢量图标）；`EnglishStageView` 新增 `drawNumberIcon` / `drawNumberScene` / `drawObjectScene` 与 BLACK/BROWN 颜色场景；首页 100 关 10 页、进度条 100 段段距改 1dp；`gen_english_audio.py` 改为读取 `EXT_LESSONS` 并支持 `--workers`（共 1116 个 mp3：英语 1005 条语音 + 4 音效 + 识字 107）。真机验收：首页 0/100 与第 10/10 页、数字关 `one`/`five` 词卡与苹果计数短剧、闯关提问+中文短剧、第 100 关 robot 闯关全流程、各类别词卡图标抽查。截图 v16。 |
| 11. 古诗词与蒙学两大类的接入 | 主界面改为 2 行 × 3 列六卡（新增古诗词 / 蒙学）；从素材导出数据选篇：古诗 38 首 + 蒙学 32 关（三字经 / 弟子规 / 小儿语 / 笠翁对韵），`assets/classics_select.py` 为选篇配置，`gen_classics_content.py` 生成 `ClassicLessons.kt` 并复制 571 个行朗读 / 解读音频，`gen_classics_hint_audio.py` 用外部 TTS 合成 345 条前两字提示音；新增 `ClassicsHomeActivity` / `ClassicsLessonActivity` 与两套布局：学习模式逐行朗读带拼音、闯关模式一行一题（提示开读前两字并高亮 / 提示关只显示整句）、家长按键判对错、整关完成加星、听解读按段自动连播（↑↓ 换段、确定重听、返回回原状态、无解读置灰）、首页与关卡内均可一键切换提示开关。真机验收通过（`058023f` 四项修正；截图 v17，已清数据复位主界面）。 |
| 12. 开源发布 v1.2.0 | 新增 MIT `LICENSE`；运行音频 2032 个（约 33MB）全部入库；新增 Gradle Wrapper（Gradle 7.5 + SHA-256 校验）；版本号 1.2.0 / versionCode 3；新增 `README.md` / `CHANGELOG.md` / `CONTRIBUTING.md` / `docs/images/`；推送 `main` 并打标签 `v1.2.0`。 |
| 13. 公开分发前敏感信息清理 | 全仓库（跟踪文件 + 34 个历史提交 + 工作区）正则扫描：无硬编码 API Key，历史无 `.env` / 凭据 / keystore。清理三类残留：① 48 个 `classics` mp3 的 ID3v2/v1（`TXXX/AIGC` 生成器信息）剥离；② 5 个生产脚本的 TTS 供应商 / 模型 / 音色 ID / 本机路径 / 凭据路径改为环境变量（`TTS_API_URL` / `TTS_API_KEY` / `TTS_MODEL_ID` / `TTS_VOICE` / `TTS_CONFIG_ENV` / `TTS_SCRIPT` / `TTS_MODEL` / `TTS_VOICE_*` / `OUT_DIR` / `CLASSICS_SRC`）；③ README / DEV_NOTES 的供应商名、音色 ID 表、内网 IP、本机盘路径改写。终扫 0 命中。 |
| 14. 歌曲大类 · 童谣 2 首试点 | 新增歌曲（童谣）大类：`assets/songs_select.py` + `assets/gen_songs_content.py`（`SONGS_SRC` → `Songs.kt` + 截断转码 96kbps 无标签 mp3）→ `SongHomeActivity`（童谣首页）+ `SongPlayerActivity`（全屏纸艺动画 + 纯汉字逐句字幕 + 暂停/继续、←→ 切歌、↓ 重听、听完加星、2 秒连播下一首、末首回首页）；`SongStageView.kt` + `SongStageScenes.kt` 两套分镜（十二生肖歌 / 一园青菜成了精）；主界面歌曲卡开放、底部文案加「童谣 2 首」（动态）、Manifest 注册两 Activity。 |
| 15. 发布 v1.3.0（签名正式版 APK 入库） | 版本号 1.2.0 → 1.3.0（versionCode 3 → 4）；`app/build.gradle.kts` 支持项目发布签名（`tools/keystore.properties`，缺失回退 debug 签名）并关闭 Play 专用的 `ExpiredTargetSdkVersion` 检查；生成 35.8MB 签名正式版 `releases/baobao-shizi-v1.3.0.apk` 入库（`.gitignore` 放行 `releases/*.apk`），新增 `releases/README.md` 与 README「下载安装」；真机复测 release 包（童谣动画/字幕正常）后清数据复位；提交推送并打 `v1.3.0` 标签。 |
| 16. 公开后重写 Git 历史 | 仓库公开后用 `git filter-repo --blob-callback` 重写全部 39 个提交：文本中的供应商标识、模型 / 音色 ID、本机路径、内网 IP、素材来源统一替换为占位符；历史中含 `TXXX/AIGC` 的 48 个 mp3 旧 blob 剥离 ID3v2/v1（与已清理 blob 合并）；`main` 与标签 `v1.2.0`（`127af57`）/ `v1.3.0`（`c1248f4`）force push；`HEAD` 树不变（`d971e25`），全历史文本与 blob 复扫 0 命中；重写前镜像备份留在维护者本机。 |

---

## 4. 工程结构

### 4.1 Kotlin 源码（`app/src/main/java/com/workbuddy/mitvlearn/`）

| 文件 | 职责 |
| --- | --- |
| `MainActivity.kt` | 主界面六卡 2 行 × 3 列（识字/英语/古诗词 上排，蒙学/歌曲/设置 下排）、星数、模块入口 Intent（古诗词/蒙学带 `category`）；底部文案按各题库数量动态拼接 |
| `LiteracyHomeActivity.kt` | 识字首页：分页、学习/闯关切换、进度、焦点保留 |
| `LessonActivity.kt` | 识字关卡页：学习/闯关流程、老师讲解、笔顺、场景图、小黑猫调度、双 AudioManager 音频时序 |
| `Lessons.kt` | 100 关汉字数据（含 `CharShape` 场景枚举） |
| `GlyphView.kt` | 米字格 + 笔顺书写动画（读 `HanziData`） |
| `HanziData.kt` | 懒加载 `assets/hanzi/index.json` 与各字笔顺 JSON |
| `SceneView.kt` | 每个汉字的纯代码场景插图（约 2650 行） |
| `PetView.kt` | 3D 风格小黑猫：IDLE/TALK/CORRECT/WRONG/RETRY/NEXT 表情动作与粒子（约 970 行） |
| `Ui.kt` | 设计令牌：`Palette`、`Tone(s)`（含 `Tones.slate` 灰）、`dp/dpf`、`roundBg`、`withAlpha`、`makePressable`、`setBgKeepPadding`、`setTextColorInt`、`bounceOnClick` |
| `AudioManager.kt` | 播放 `assets/audio/<name>.mp3`；`play(name, onComplete?)`、`playSequence`、`stop`、`release` |
| `AvatarView.kt` | 老师头像圆形视图（logo/顶栏） |
| `DisplaySettings.kt` | 护眼亮度：prefs + 顶层遮罩 |
| `SettingsActivity.kt` / `LevelSlider.kt` | 设置页与 10 档滑条 |
| `EnglishLessons.kt` | 英语关卡数据模型（`WordCategory`、`WordArt(val category)` 100 项、`isFruit`、`numberValue`、`EnglishLesson`、`EnglishLine`）+ 前 21 关 `listOf(lesson(...))` + `EXT_LESSON_SEEDS.map { lesson(...) }` 拼成 100 关 |
| `EnglishLessonSeed.kt` | **生成文件**（`gen_lesson_seeds.py` 产出）：`LessonSeed` + 第 22~100 关 `EXT_LESSON_SEEDS` 79 条；不要手改 |
| `WordGlyphs.kt` | 新图标库（约 1650 行）：`WordGlyphs.draw(c, art, t, react)` 绘制形状/人物/五官/食物/交通/文具/家居/自然/玩具等约 60 个图标（原点中心 ±100 坐标系，`0x8…` 等大十六进制常量需 `.toInt()`） |
| `EnglishHomeActivity.kt` | 英语首页：老师开场卡、当前进度快捷卡、学习/闯关/中文翻译三张选择卡、进度与分页关卡网格（100 关 → 10 页，每页 10 关）、持久化 `en_home_mode` / `en_translate`、进入关卡传 `index/mode`；进度条 ≥41 关时段间距改 1dp |
| `EnglishStageView.kt` | 英语舞台（约 3800 行）：词卡 `drawWordIcon` 分派（水果 `drawFruit` / 颜色颜料滴 / 彩虹 / 动物 `drawAnimal` / 数字 `drawNumberIcon` / 其他 `drawObjWordIcon`→`WordGlyphs`）；短剧 `drawSceneFeature` 按 `WordCategory` 分派（果园 / 颜色气球（含 BLACK 星空、BROWN 蘑菇）/ 彩虹 / 动物 / 数字 `drawNumberScene` 苹果计数 / 其他 `drawObjectScene`）；露西手臂 IK + 展示模式手势；**虚拟暂停时钟**与帧循环精确定格点 |
| `EnglishLessonActivity.kt` | 英语关卡页：学习/闯关双模式、顶部翻译开关、`scheduleVoices` 严格排队语音、闯关中文短剧四段与三处定格（`QUIZ_PAUSE_1/2/3`）、`quizAskDone` 门控的「下一句」、跳过键吞 UP、星星持久化、下一关/回首页 |
| `ClassicLessons.kt` | **生成文件**（`gen_classics_content.py` 产出）：`ClassicCategory`、`ClassicLine`、`ClassicExplain`、`ClassicLesson` 与 `ClassicLessons`（古诗 38 + 蒙学 32）；不要手改 |
| `ClassicsHomeActivity.kt` | 古诗词 / 蒙学首页（`category` 区分）：老师开场卡、当前进度快捷卡、学习/闯关/闯关提示三张选择卡、进度与分页关卡网格（每页 10 关）、持久化 `cl_home_mode` / `cl_hint_on`、进入关卡传 `index/mode/category` |
| `ClassicsLessonActivity.kt` | 古诗词 / 蒙学关卡页：学习模式逐行朗读（当前行高亮、>4 行两列）、闯关模式一行一题（提示开读前两字并高亮 / 提示关不提示）、家长判对错与整关加星、听解读分段自动连播（`dispatchKeyEvent` 拦截 ↑↓/确定、返回退出）、关卡内提示开关切换 |
| `Songs.kt` | **生成文件**（`gen_songs_content.py` 产出）：`SongLine`、`Song`、`Songs.list` / `findByIndex`（2 首童谣 + 12 句字幕时间轴）；不要手改 |
| `SongHomeActivity.kt` | 童谣首页：老师开场卡、听歌进度（已听完 / 分段条）、童谣卡片网格（自适应铺满 / 分页）、进入播放页传 `index`、`song_done_<id>` 与 `stars` 持久化 |
| `SongPlayerActivity.kt` | 童谣播放页：`MediaPlayer` 播 `audio/songs/<id>.mp3`、`positionProvider` 喂位置给舞台、确定暂停/继续、←→ 切歌（循环）、↓ 重听、返回；听完首次加星、2 秒自动连播下一首 / 末首回歌单；`onPause` 暂停与取消自动连播 |
| `SongStageView.kt` | 童谣纸艺舞台框架：1600×900 设计坐标、宣纸底纹、帧循环（读 `positionProvider`，33ms）、底部纯汉字逐句字幕（淡入淡出 300ms）、顶层公共绘制工具与复用画笔 |
| `SongStageScenes.kt` | 两套纸艺分镜：`drawShengxiaoScene`（十二生肖两排 + 各句专属动作 + 轻推近镜头）与 `drawTongyaoScene`（城门 / 萝卜 / 葱韭 / 豆芽 / 胡萝卜 / 四色混战 / 彩纸屑） |


### 4.2 布局（`app/src/main/res/layout/`）

`activity_main.xml`（2 行 × 3 列 `cardRowTop` / `cardRowBottom`）、`activity_literacy_home.xml`、`activity_lesson.xml`、`activity_english_home.xml`（英语首页）、`activity_english_lesson.xml`（含 `modeGroup` 模式切换 + `transToggle` 翻译按钮、`quizBar` 与 `quizDramaBar`）、`activity_classics_home.xml`（古诗词 / 蒙学首页）、`activity_classics_lesson.xml`（学习 / 闯关 / 听解读三套底部栏 `learnBar` / `quizBar` / `explainBar`、`explainScroll` 解读区、`endBanner` 完成横幅）、`activity_song_home.xml`（童谣首页）、`activity_song_player.xml`（全屏 `SongStageView` + 标题胶囊 + 键位提示 + 中央暂停/听完浮层 `overlayCard`）、`activity_settings.xml`。

### 4.3 资源

- `app/src/main/res/drawable/`：`bg_canvas.webp`（宣纸底纹）、`teacher_avatar.webp`、`drawable-xhdpi/app_banner.png`（TV 横幅 640×360）、`mipmap-*/ic_launcher.png`（老师头像圆角方形图标）、`mipmap-*/ic_launcher_round.png` 等。
- `app/src/main/assets/hanzi/`：`index.json` + 100 个笔顺 JSON（**入库**）。
- `app/src/main/assets/audio/`：2034 条 mp3（**入库，约 34MB**，克隆即可构建；重建脚本见 §5）：
  - 识字：`learn_<name>.mp3` ×100、`intro_01/02`（小腿盘盘坐 / 开始学习识字）、`quiz_prompt`、`fb_correct/wrong/retry/next`（共 107 条）；
  - 英语 100 关：每关 10 条语音（`en_word_<id>`、`zh_word_<id>`、`en_lN_title`、`en_lN_01..03`、`zh_lN_01..03`、提问音频；第 1 关为 `en_quiz_prompt`，其余 2~100 关为 `en_quiz_<id>`）共 1000 条，加公共 `zh_ask_sentence`（「用英语怎么说呢？」）与 `en_fb_correct/wrong/retry/next` 共 1005 条语音；`en_sfx_chime/whoosh/crunch/thud` 4 条程序化音效（英语音频文件共 1009 个）；
  - 古诗词与蒙学 70 关：`classics/<workId>/<原文件名>.mp3` 行朗读 `N_r` 与解读 `g0_t` / `N_t`（按原名去重，共 571 个）+ `classics/hints/h001..h345.mp3` 前两字提示音 345 个（共 916 个、约 8.2MB）；其中 48 个较大的 mp3 已剥离 ID3v2/v1（无生成器标签），其余 mp3 的 ID3v2 仅含编码器信息（Lavf / LAME）。
  - 童谣 2 首：`songs/shengxiao.mp3`、`songs/tongyao.mp3`（96kbps 立体声 48kHz、无元数据标签，共约 1.0MB）。

### 4.4 生产脚本（`assets/`）

| 脚本 | 作用 |
| --- | --- |
| `gen_learn_audio.py` | 解析 `Lessons.kt` 补齐/重生成汉字讲解音频（外部 TTS，参数经环境变量提供，rate 0.92） |
| `gen_lesson_seeds.py` | 读取 `english_lessons_ext.py`，生成 `app/src/main/java/com/workbuddy/mitvlearn/EnglishLessonSeed.kt`（Kotlin 列表字面量，`WordArt.<ART>` 枚举名） |
| `english_lessons_ext.py` | **第 22~100 关唯一数据源**：`EXT_LESSONS` 79 条（`L(...)` 构造；末尾断言 `len==79`、`n==22..100`、id 不重复） |
| `gen_english_audio.py` | 生成英语 100 关语音：读取 `EXT_LESSONS` 追加 `LINES`（每关 10 条 + 公共追问/反馈）共 1005 条 TTS 语音 + 4 条程序化音效，ffmpeg 裁静音转 24kHz 单声道 48kbps；支持 `--workers N` 并发、`--force` 全量，否则跳过已存在；标题英文无标点自动补 `.`，中文词读 `zh + "。"` |
| `classics_select.py` | 古诗词 38 首 + 蒙学 32 关选篇配置：`POEM_SELECT` / `MENGXUE_SELECT`（`(workId, 展示标题覆盖或 None, 起始行, 结束行不含)`）、`SOURCE_DIR`（仅取环境变量 `CLASSICS_SRC`，无默认路径）；末尾断言 38 / 32 |
| `gen_classics_content.py` | 读取 `CLASSICS_SRC` 素材目录中的 `gushi.json` / `qimeng.json`：生成 `ClassicLessons.kt`；复制行朗读 / 解读音频到 `assets/audio/classics/<workId>/`（按原名去重并清理未引用文件）；生成 `assets/classics_hints.json`（345 条去重前两字 + 多音字 tone 规则）；校验拼音字数对齐、音频引用齐全 |
| `gen_classics_hint_audio.py` | 读取 `classics_hints.json`，调用外部流式语音合成接口（接口与凭据由 `TTS_API_URL` / `TTS_API_KEY` / `TTS_MODEL_ID` / `TTS_VOICE` 环境变量提供，可用 `TTS_CONFIG_ENV` 指向 .env 文件）合成前两字提示音；ffmpeg 经 stdin 管道裁首尾静音并转 16kHz 单声道 24kbps 写 `assets/audio/classics/hints/hNNN.mp3`；`--force`、`--workers N`、`--limit N`，默认跳过已存在 |
| `songs_select.py` | 童谣歌单配置：`SONGS` 2 首（id / title / subtitle / 素材目录 `ep` / 音轨 `audio` / 分镜 `scene` / 12 句歌词 `lines`）与 `SOURCE_DIR`（仅取环境变量 `SONGS_SRC`，无默认路径）；新增童谣在此追加 |
| `gen_songs_content.py` | 读取 `SONGS_SRC` 素材目录中每首的 `lyric_timeline.json`、`make_lyric_layers.py` 时间轴与 `voices/<track>.mp3`：校验句数 / 起点递增 / 末句早于 `last_end`，ffmpeg 截取到成曲结尾转码 96kbps 48kHz 立体声并去除全部元数据标签、校验时长（±0.35s），生成 `Songs.kt` 与 `assets/audio/songs/<id>.mp3`；`--no-audio` 只生成 Kotlin |
| `hanzi/convert.py` | 把 `assets/hanzi/package/<汉字>.json`（hanzi-writer-data）转成归一化笔顺 JSON + `index.json` |
| `gen_audio.sh` | 早期音频生成脚本（路径已过时，仅作历史参考；现行用 `gen_learn_audio.py`；参数均经环境变量提供） |

### 4.5 仓库与开源文件

| 文件 | 说明 |
| --- | --- |
| `LICENSE` | MIT License（Copyright (c) 2026 rockroll2019） |
| `README.md` | 项目介绍、功能总览、截图、玩法、构建与安装、结构、内容与音频、已知限制、许可证与素材声明 |
| `CHANGELOG.md` | 版本更新记录（Keep a Changelog 格式；`1.2.0` 起发版登记并打 `vX.Y.Z` 标签） |
| `CONTRIBUTING.md` | 贡献指南（开发环境、分支与提交、代码约定、文档要求、走查清单） |
| `gradlew` / `gradlew.bat` / `gradle/wrapper/` | Gradle 7.5 Wrapper；`gradle-wrapper.properties` 附官方发行包 SHA-256 校验 |
| `docs/images/` | README 截图 16 张（取自 `assets/screenshots/` 验收归档） |
| `releases/` | 已发布版本的签名 APK（`baobao-shizi-v<版本>.apk`，随仓库分发便于下载）+ `releases/README.md`（版本 / 大小 / SHA-256 / 签名指纹 / 安装说明）；`.gitignore` 用 `!/releases/*.apk` 单独放行 |
| `docs/DEV_NOTES.md` | 本文档：开发记录与维护手册 |

---

## 5. 素材与音频生产流程

1. **音频随仓库分发**：`app/src/main/assets/audio/` 已全部入库，克隆即可构建并带完整语音，无需本机重建。仅在改动关卡内容或语音时按需重建；脚本依赖外部 TTS 服务与素材目录（配置与素材均不入库）：
   ```bash
   python3 assets/gen_learn_audio.py                    # 补齐 100 条汉字讲解（需设置 TTS_SCRIPT、TTS_MODEL、TTS_VOICE）
   python3 assets/gen_lesson_seeds.py                   # 改过 english_lessons_ext.py 后生成 EnglishLessonSeed.kt（不依赖网络）
   python3 assets/gen_english_audio.py --workers 4      # 生成英语 100 关 1005 条语音 + 4 音效（需设置 TTS_SCRIPT，凭据由该工具读取）；已存在的会跳过
   python3 assets/gen_classics_content.py               # 古诗词 / 蒙学：读 CLASSICS_SRC 素材目录生成 ClassicLessons.kt + 复制 571 个音频（需设置 CLASSICS_SRC）
   python3 assets/gen_classics_hint_audio.py --workers 4  # 合成 345 条前两字提示音（需设置 TTS_API_URL、TTS_API_KEY 等环境变量）；已存在跳过
   SONGS_SRC="/path/to/童谣素材目录" python3 assets/gen_songs_content.py  # 童谣：校验时间轴、截断转码 96kbps 无标签 mp3 → Songs.kt + audio/songs/*.mp3
   SONGS_SRC="/path/to/童谣素材目录" python3 assets/gen_songs_content.py --no-audio  # 只重生成 Songs.kt
   ```
   - 所有生产脚本只从环境变量读取 TTS 接口 / 凭据 / 模型 / 音色 / 素材路径（见 §7.7），仓库内不含任何密钥、供应商名或本机路径；素材目录（`CLASSICS_SRC` / `SONGS_SRC`）不入库。
   - 童谣素材要求：每首一个子目录（`ep` 字段），含 `lyric_timeline.json`（`times.l01..` 与 `last_end` / `end`）与 `voices/<track>.mp3`（48kHz 立体声源）；脚本按 `end` 截断到成曲结尾，避免尾奏过长；字幕时间点取 `lyric_timeline.json` 的句起点（毫秒）。
   - `intro_01/02`（识字开场「小腿盘盘坐」「开始学习识字」）用外部 TTS 单独生成后覆盖 `assets/audio/intro_01.mp3`、`intro_02.mp3`；`gen_audio.sh` 里已同步文案仅作参考（其脚本参数均由环境变量提供）。
2. **生成规则**：
   - 汉字讲解文案：`<字>，读<pinyin>，<meaning>`（`gen_learn_audio.py` 从 `Lessons.kt` 解析）；
   - 英语：英文必须传 `--primary-language 2`，中文传 `1`；`TRIM_FILTER` 裁首尾静音（-45dB）并前置 80ms 静音、尾垫 180ms，便于动画对时；
   - 音效（`en_sfx_*`）由脚本用 `wave` 合成正弦/噪声再经 ffmpeg 转 mp3，不引入外部版权素材。
   - 古诗词 / 蒙学：行朗读与解读音频直接复制素材导出内容（16kHz 单声道 24kbps）；前两字提示音由外部 TTS 合成，多音字按源数据 `notes.poly` 转数字调传 `pronunciation_dictionary.tone`（如 `斜/(xie2)`）。
3. **笔顺数据**：新增/修改汉字后重跑 `python3 assets/hanzi/convert.py`（会校验 100 关、无重名、笔画数与 `Lessons.kt` 的 `strokeCount` 一致），产出写入 `app/src/main/assets/hanzi/`（该目录入库）。
4. **Logo / banner**：由 `assets/teacher_avatar.webp` 生成 `mipmap-*/ic_launcher.png` 与 `drawable-xhdpi/app_banner.png`；改图后需 versionCode+1 并清理电视桌面缓存（见 §7.1）。
5. **截图归档**：`assets/screenshots/vN/`（不入库），每个里程碑留主界面、关键玩法、修正前后对比图。
6. **古诗词 / 蒙学素材**：`classics_select.py` 配置选篇后先跑 `gen_classics_content.py`（不依赖网络，可离线重建除提示音外的 571 个音频），再跑 `gen_classics_hint_audio.py` 补齐提示音；素材目录缺失时需先准备导出数据并将 `CLASSICS_SRC` 指向该目录。

---

## 6. 构建 / 安装 / 真机调试

```bash
# 1) 构建（推荐 Gradle Wrapper：首次自动下载 Gradle 7.5 并校验 SHA-256）
export JAVA_HOME="$PWD/tools/jdk/amazon-corretto-17.jdk/Contents/Home"
export ANDROID_HOME="$PWD/tools/sdk"
./gradlew assembleDebug --no-daemon -q
# 本机离线工具链替代（/tools 不入库）：./tools/gradle-7.5/bin/gradle assembleDebug --no-daemon -q
# 产物：app/build/outputs/apk/debug/app-debug.apk（debug 签名，约 39MB / 39,194,465 字节，其中音频约 34MB / 2034 个 mp3）

# 1b) 正式发布包（项目发布签名；产物 app/build/outputs/apk/release/app-release.apk）
./gradlew assembleRelease --no-daemon -q
# 签名来源：本机 tools/keystore.properties（storeFile=tools/release.keystore、storePassword、keyAlias=baobaoshizi、keyPassword；均不入库）；缺失时自动回退 debug 签名。
# targetSdk 30 面向 Android 6 电视侧载，release 的 lint 关闭了 Play 专用的 ExpiredTargetSdkVersion，其余检查照常执行。
# 发布：把 app-release.apk 复制为 releases/baobao-shizi-v<版本>.apk，更新 releases/README.md（大小 / SHA-256）与 README「下载安装」、CHANGELOG，提交并打标签 v<版本>。
# 签名核对：java -jar tools/sdk/build-tools/30.0.3/lib/apksigner.jar verify --print-certs <apk>（证书 SHA-256 应为 9A:F3:E6:…:4C:F2）
# 注意：正式版与 debug 包签名不同，不能互相覆盖安装；已装 debug 包的电视需先 adb uninstall 再装正式版（会清空应用数据）。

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
#    清空 progress/app_settings → 重启到主界面 → 确认截图；追加本文档「变更记录」与 CHANGELOG.md → git 提交 → 推送（含音频与文档）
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
9. **古诗词 / 蒙学听解读模式**：`ClassicsLessonActivity.dispatchKeyEvent` 全局拦截 ↑/↓ 换段（边界重听当前段）、确定/回车重听本段、←/→ 吞掉，返回键放行给 `onBackPressed` 退出解读；不能靠底部按钮焦点处理——否则「确定」会先被聚焦按钮消费。进入解读时 `explainScroll.requestFocus()`；退出时按原模式恢复界面与焦点（学习模式暂停在当前句、闯关保持当前题 / 答对 / 完成状态）。关卡内「提示：开/关」与首页共用 `cl_hint_on`，切换后立即重绘当前题并按新状态重播或不播前两字。
10. **主界面返回焦点**：`MainActivity` 用 `lastFocusedIndex` 记住最后聚焦的模块卡，`onResume` 调 `restoreCardFocus()` 重新 `requestFocus`；否则从模块页返回后焦点丢失，按方向键会跳回「识字」。古诗词 / 蒙学首页 `progressJump`（右上进度卡）必须显式处理 ←/→：← 到 `modeLearn`、→ 到 `hintCard`（否则在进度卡上按右键无反应，无法直达提示开关）。
11. **adb `input tap` 会进入触摸模式**：触摸模式下 `requestFocus()` 不生效、画面无焦点高亮，且要按一下方向键才会退出。真机遥控器不会进入触摸模式；自动化走查不要用 `input tap`（改用方向键），否则会误判「焦点丢失」。
12. **底部按键提示文案对齐实际键位（已修）**：`activity_lesson.xml` 与 `activity_english_lesson.xml` 底部原写「按「上」可切换 学习 / 闯关 模式」，但 `LessonActivity`、`EnglishLessonActivity` 均未处理全局 ↑ 键（↑/↓ 用于按钮间焦点移动）；实际切换方式是聚焦顶部 `modeSwitch` 胶囊后按确定（聚焦时 ←/→ 直接选模式）。两处文案已改为「顶部可切换 学习 / 闯关 模式」，真机复核识字、英语第 1 关学习页显示正确。
13. **童谣播放页全屏遥控（`SongPlayerActivity`）**：页面没有可聚焦按钮，全部按键在 Activity 级 `onKeyDown` 处理并返回 `true`（确定/回车/按钮 A = 暂停·继续，←/→ 切歌循环，↓ 重听，↑ 吞掉），`onKeyUp` 对同一批键返回 `true` 防止抬起事件触发点击；`event.repeatCount > 0` 一律只吞不触发（防长按连切）。悬浮文字/浮层 `clickable=false, focusable=false`。TV 上不要用 `input tap` 走查（见 §7.2-11）。
14. **童谣暂停不用 `postDelayed` 定格**：暂停 = `mp.pause()` + `stage.setPlaying(false)` + `stage.refreshPosition()`，`SongStageView` 移除帧回调即画面冻结（真机两次截屏 md5 完全一致）；继续 = `mp.start()` + `stage.setPlaying(true)`。`setPlaying(true)` 在视图尚未 attach 时不会启动帧循环 → 已在 `onAttachedToWindow` 补调 `ensureLoop()`，`onResume` 也会 `setPlaying(false)`→`setPlaying(true)` 重新拉起。

### 7.3 动画 / Canvas（Skia）

1. 自绘舞台统一在 1600×600（`DW/DH`）设计坐标里画，`onDraw` 中 `canvas.scale(w/DW, h/DH)` 适配。
2. 该电视 Skia 对**小坐标 Path 的椭圆失真**：圆/椭圆用 `drawCircle` 或大坐标多段贝塞尔。
3. Paint 线宽属性是 `stroke.strokeWidth`（写成 `stroke.width` 编译报错）。
4. 自驱动帧：`frame` Runnable + `postOnAnimation`，`Alive` 条件限制绘制时长，`onDetachedFromWindow` 移除回调；时间统一 `SystemClock.uptimeMillis()`。
5. 延时统一 `handler.postDelayed` + 令牌：`after(tk, ms) { if (tk == stageToken && !isFinishing && !isDestroyed) action() }`；切模式/重播/下一关/销毁时 `++stageToken`，`onDestroy` 里 `removeCallbacksAndMessages(null)` 并释放两个 AudioManager。
6. 短剧关键帧：`kf(t, vararg pts: Pair<Float, Float>)` smoothstep 插值；手臂用两段 IK（`solveArm`，两段长 42，肘取 y 较小侧）；口型 `talk(t,start,end)`、眨眼 `blinkAt(t)`。
7. **英语词卡布局坐标**（`EnglishStageView.drawWordScene`）：单词中心 (332, 264)，字号按 `word.length` 自适应（≥10→86、≥8→102、≥6→126、否则 148）；中文/提示胶囊 `pillCy=394`；倒计时环 (332, 476) r34；底部提示 y=545。改字号/文案后检查垂直间距（曾因 288/386 重叠导致「苹果」压住字母）。
8. 果园短剧绘制顺序：天空/太阳/云/山 → 远景树 → 草地花草 → 蝴蝶/落叶 → 树上苹果 → **下落苹果** → 露西（腿→裙→头→手持苹果→手臂/手，注意手盖苹果）→ 特效（星光/果屑/爱心）→ 开场暖白淡入。
9. 露西坐标以脚底为原点（地面 y≈552），`drawLucy` 内关键帧约定见 `EnglishStageView.kt`；改姿势后要连拍确认手不贴脸/不穿模（收尾挥手手位曾从 -74 外移到 -96）。
10. **Paint 设置 shader 后，`Paint.alpha` / 颜色 alpha 会调制 shader**：复用同一 `fill` Paint 画半透明元素后再设 shader，残留的 alpha 会让天空/背景随上一帧变透明而**闪烁变色**。每次设 shader 前必须先 `fill.color = 0xFFFFFFFF.toInt()`（见 `drawWordScene` / `drawDramaScene` 的天空、草地、词景渐变）。
11. **短剧暂停时钟**：`EnglishStageView` 用虚拟时钟 `now = (暂停时取 pauseRealStart，否则 uptimeMillis()) - pausedTotal`；`pauseAnimation()` 记录 `pauseRealStart` 并移出帧回调（画面冻结、时间不再前进），`resumeAnimation()` 累加 `pausedTotal` 并 `ensureLoop()`；`showWord/startDrama/resetClockPause` 清空暂停状态。`dramaTimeMs()` 返回虚拟已播时长（暂停期间不变），`afterAbs(tk, absMs)` 才能与画面同步。
12. **精确定格点**：`stageView.setPausePoint(atMs)` 后，`frame.run()` 在 `phase == DRAMA && now - dramaStart >= pauseAtMs` 的那一帧先 `pauseAnimation()` 再回调 `onPausePoint`（业务层切提示、宠物反应）。不要用 `handler.postDelayed` 来「按时间点定格动画」——消息排队延迟会让动画多走 1 秒以上。
13. **手臂 IK 肘部朝向**：`solveArm` 两解取「肘部朝身体外侧」— 右臂（`sx >= 0`）取 x 更大者、左臂取 x 更小者；两解 x 几乎相同（肩手水平）时取 y 较大（较低）的解。改臂长/角度后连拍确认肘部不内弯。
14. **多水果绘制与场景**（`EnglishStageView`）：`drawFruit` 按 `WordArt` 分派 `drawApple / drawBanana / drawOrange / drawPear / drawGrape / drawPeach`（统一参数 `rotDeg, bitten, leafSway, alpha, biteAngleDeg`）；咬口统一走 `drawBittenShape`（`tmpPath.set(shape)` + `op(bitePath, DIFFERENCE)`，咬口圆心 `0.54r` 沿 `biteAngleDeg`、半径 `0.40r`）。葡萄是一串 13 个圆的并集（`path.addCircle` 多次再差集，逐粒叠加高光）；香蕉是横向月牙（可 `rotDeg` 转成竖向挂果）。场景由 `drawOrchardTree` 分派：苹果/橙/梨/桃共用 `drawFruitTree`（树冠配色按 `art`，桃树加 `drawBlossom` 粉花），香蕉用 `drawBananaTree`（假茎 + `drawBananaLeaf` 大叶 + 香蕉串），葡萄用 `drawGrapeTrellis`（木柱横梁 + 藤叶团 + 垂挂葡萄串）。**所有水果关卡目标水果统一挂在 (842, 292)**，才能复用露西抬手关键帧、`6.65~7.35s` 掉落路径与 `7.35s` 接住位置——新水果不要改这个坐标；树上普通果沿用 `TREE_APPLES` 位置。
15. **非水果关（颜色 / 彩虹 / 动物）分组与锚点**：`WordArt.isFruit` 是总开关——只有水果关走 `drawOrchardTree`、`drawDramaFx`、咬/咀嚼（`bitten`）、掉落/接住、`en_sfx_thud/crunch`；其余走 `drawColorScene`（三个同色气球，位置固定 `(842,310) r66 / (1172,310) r60 / (1010,246) r80`，6.65~7.35s 轻弹、16.75s 后上浮）、`drawRainbowScene`（半圆彩虹以 `(1062,444)` 为圆心 r336、带宽 30，外层先画、两朵大云 `(706,438)/(1418,432)` 后画盖住两端；`smooth(t,0.45,2.35)` 从两端同时向中间生长）、`drawAnimalScene`（`FISH/DUCK` 先画池塘 `drawPond` 中心 `(1024,520)`，鱼跃两段抛物、鸭浮水 bob；陆地动物在草地 `animalHop(t)` 于 6.72/16.88/17.42/21.40s 跳起。`drawAnimal` 以**身体中心**为锚点，脚底位置由调用方按 `ay` 计算，不能混用）。词卡右卡（中心 `(302, cy)`）统一由 `drawWordIcon(c, cx, cy, scale, rotDeg, wt)` 分派：水果 `drawFruit`、颜色 `drawPaintBlob`（WHITE 靠 `shade(color, 0.74f)` 深描边才看得见）、彩虹 `drawRainbowIcon`、鱼/鸭水面影、陆地动物脚底锚点 `feetY = cy + r*1.02`；`drawShowFx` 的中心 `showFxCenter()` 也按类型区分（颜色 `(1010,262)`、彩虹 `(1062,280)`、鱼鸭 `(960,470)`、其他 `(952,430)`）。露西在非水果关走「展示模式」关键帧（2.28s 指右 → 6.85~11.4s 张手并 8.55s 内收 → 16.75s 双手举起 → 21.45s 挥手），不绘制手持水果；非水果关在 6.72s 播 `en_sfx_chime`。新增 `WordArt` 分支时，`drawFruit` 与 `drawDramaFx` 的 `when` 有 `else` 兜底（默认苹果配色），但 `drawWordIcon`/`drawSceneFeature`/`drawAnimal` 等需显式补分支。
16. **静态词卡/图标缩放的坐标换算**：`drawWordIcon` 里动物 `s = r/126`（鸟 `r/128`）、鱼/鸭带水面影分别按 `s = r/70`、`r/106`；改图标半径后要连拍确认不超出右卡边界。
17. **英语首页高度（1080p / 540dp）**：20 关时出现 2 行卡片 + 分页栏，原间距合计约 606dp 会溢出屏幕（`pagerBar` 在 y≈1120px 被裁掉，翻页无法聚焦）。现紧凑后：顶部 8/40dp、hero 6/40、模式 6/46dp、进度 5/8、卡片 116dp（内容实测约 108dp）、分页栏 36dp+6，合计约 535dp 刚好放满；**再加高任何区块或改卡片高度/边距后，必须在真机确认分页栏仍在 1080px 内**（`uiautomator dump` 看 `pagerBar` bounds 底边 < 1080）。100 关时分页共 `ceil(100/10)=10` 页，每页 2 行 ×5 张正好满页、无单卡页；进度条 100 段在 `EnglishHomeActivity.buildSegments()` 中 `list.size > 40` 时段间距改 `dp(1)`，否则 1080p 下总宽溢出。
18. **数字关词卡/短剧**：词卡 `drawNumberIcon` 浅黄圆底 r=152，蓝色大数字 196px（基线 y+26）+ 下方小苹果；苹果半径随数量自适应（≤5→17、≤8→13、≤10→11.5、≥11→11，间距 2.25×半径，单行 y=88、双行 y=66 起行距 2.35×半径），改半径后要确认苹果不越出圆底（单行 10 个时半宽约 116 已接近 y=88 处圆弦半宽 124）。短剧 `drawNumberScene` 中心 cx=1010：白圆底 `(cx±320, 60..560)`、木牌数字在 (cx,110)，苹果 ≤10 单行 y=366、>10 两行 y=302 行距 112；`showFxCenter()` 为 (1010,330)。
19. **通用物体关**：`drawObjectScene` 中心 (952,338)、`WordGlyphs.draw` 以 `scale = 2.35f*(1+0.05*react)` 绘制（图标坐标系 ±100），idle 浮动 1.7Hz ±6，跳跃窗口 6.70/16.84/17.42s；`drawObjWordIcon` 词卡以 `r/106` 缩放并加落影。`WordGlyphs.kt` 中 `0x8…/0x9…/0xA…/0xF…` 开头的 8 位十六进制颜色字面量在 Kotlin 中超出 Int，必须写 `.toInt()`；`Path`/`RectF` 覆写用 `oval.set(...)` 而非 `oval(...)`。
20. **古诗词 / 蒙学排版（原生 View 拼音网格，不走 Canvas）**：每字一列（上拼音 TextView、下汉字 TextView），标点列用空拼音占位让标点底部与汉字对齐；三字经 / 弟子规 `midPunctAfter=3` 在行中插「，」；`buildLineRow` 统一画一行；≤4 行单列、>4 行两列均衡（`addRowsBalanced`）。字号：学习 26/11.5sp、闯关 42/15sp、解读 20/9sp。舞台内容区在 1080p 下约 281dp：学习 4 行约 232dp、两列 4 行同样 232dp；解读 4 行 + 讲解卡刚好贴合，**再加字号/行高/讲解文字字号前要核对 8 行两列与解读段不溢出**。
21. **完成横幅与学习高亮**：`endBanner`（★ 太棒了！）不能放在 `poemArea` 内居中——会盖住居中的单行诗句；现移到 `poemArea` 之后（`stageContent` 直接子节点，`layout_gravity=center_horizontal`），完成时参与纵向排版、诗文区自动让位。学习模式 `buildLearnRow` 用 `active = i == learnLine && !learnDone`：朗读完成后最后一行不再保留主题高亮。
22. **童谣舞台（`SongStageView` / `SongStageScenes`）**：设计坐标 1600×900（与英语舞台 1600×600 不同），`onDraw` 中 `min(w/DW, h/DH)` 等比缩放居中并 `clipRect`；宣纸底纹只生成一次（800×450 Bitmap 放大）。共享画笔 `fillP / lineP / pathA / rectA / ovalA / notePaint` 与工具函数全部顶层 `internal`（场景文件里直接写 `pathA.reset()`、`fillP.color = …`），**不要在 View 类里再声明同名字段**，否则顶层扩展函数找不到。`RectF.set(l, t, r, b)` 在 Kotlin 映射为返回 Unit，不能写 `c.drawOval(ovalA.set(...), fillP)`；统一用 `rectOf(l, t, r, b)`（设置并返回 `rectA`）或 `drawOval` 后单独设。所有绘制只在主线程 `onDraw` 内复用这些对象，不要跨线程或保存引用。
23. **童谣字幕**：`drawSubtitle` 在场景之后、Canvas `restore()` 之前绘制（所以固定尺寸、不随镜头缩放），`cy=774` 位于底部草丛/土壤区上方；当前句按 `startMs` 取最后一个已开始的句，句末取下一句 `startMs`（末句取 `lastEndMs`），`fadeIn/fadeOut` 各 300ms，`t >= lastEndMs` 或 `t < lines[0].startMs` 不显示。新增分镜时保证画面下方 y≈700~850 之间不要放关键角色。
24. **十二生肖镜头**：早先按当前句向左右平移 + 4.5% 推近，实测聚焦右侧生肖时最左列（鼠 / 马）被裁出画面；现改为固定横向中心 800、仅推近 4% 与纵向跟随 16%，12 只生肖在任意时刻都完整入镜（真机截图核对）。一园青菜第 1 句镜头仅 ±34 水平缓移，不裁城门。

### 7.4 音频 / TTS

1. `AudioManager.play(name, onComplete?)` 读 `assets/audio/<name>.mp3`；双实例 `audioVoice`（语音，会互相打断）+ `audioSfx`（音效）实现叠放；切换页面/重播前 `stop()`。
2. **改台词/语速后必须裁静音并用实际时长核对时间表**；不同音色语速不同。
3. 外部 TTS：部分音色**不返回字级时间戳**；英文必须传 `--primary-language 2`；项目汉字讲解统一使用同一中文女声模型与音色，保证全篇风格一致。
4. 音频文件**已入库**（`app/src/main/assets/audio/`，2034 个 mp3 约 34MB，`1.2.0` 起随仓库分发）；`.gitignore` 的 `/assets/audio/` 只指旧素材目录，切勿与 `app/src/main/assets/audio/` 混淆。改音频后需同步脚本 / 数据并重新构建核对。`audio/classics/`、`audio/classics/hints/`、`audio/songs/` 子目录不要误删。
5. 音频生成脚本不要写入任何密钥；凭据由本机 TTS 技能配置读取。
6. **`AudioManager.play` 的回调顺序**：`setOnCompletionListener` 里必须先把 `player` 摘掉并 `release()` 旧 MediaPlayer，再调用 `onComplete()`；否则回调里立刻 `play()` 下一条会创建新 player，而外层旧 `stop()/releasePlayer()` 会把新播放器误杀（表现为连播丢失第二条语音）。当前写法用局部 `mp`：`if (player === mp) player = null; mp.release(); onComplete?.invoke()`；`afd.close()` 在 `start()` 后关闭 AssetFileDescriptor。
7. **严格排队**：学习模式短剧用 `scheduleVoices(tk, cues, onDone)`（每条 `VoiceCue(atMs, name, onStart)` 等到「到达 atMs 且上一条 onComplete」才播下一条）；闯关中文短剧用回调链「中文句 `onComplete` → 切追问气泡 → `zh_ask_sentence` `onComplete` → `quizAskDone = true`」。不要回到固定时间点各自 `postDelayed` 播放的写法（会上一句没读完就切下一句）。
8. **实测时长**（用于核对时间表）：第 1 关 `en_word_apple 1.27s、zh_word_apple 1.13s、en_l1_title 1.61s、en_l1_01 1.99s、zh_l1_01 1.78s、en_l1_02 3.58s、zh_l1_02 4.25s、en_l1_03 2.06s、zh_l1_03 1.78s、en_quiz_prompt 2.52s；zh_ask_sentence 1.42s、en_fb_correct 1.66s；intro_01 1.31s、intro_02 2.22s`。第 2~6 关（`en / zh` 成对；`title` 与 `quiz` 单列）：
   - banana：`word 1.25/1.15、title 1.30、01 2.16/1.82、02 3.43/4.25、03 2.28/1.73、quiz 2.66`
   - orange：`word 1.25/1.13、title 1.51、01 1.99/1.75、02 4.37/4.03、03 1.80/1.70、quiz 2.52`
   - pear：`word 1.27/0.77、title 1.51、01 1.90/1.51、02 3.62/3.89、03 1.82/1.46、quiz 2.14`
   - grape：`word 1.08/0.91、title 1.42、01 1.94/1.73、02 4.58/3.62、03 2.11/1.68、quiz 2.45`
   - peach：`word 1.08/1.10、title 1.42、01 1.61/1.73、02 3.77/3.91、03 2.40/1.70、quiz 2.52`
   （另含每段 0.08s 前置静音 + 0.18s 尾部留白与电视起播延迟；`scheduleVoices` 严格排队可吸收个别长句的小幅顺延，最紧的 `en_l5_02 4.58s` 也能在 `DRAMA_DURATION=24150ms` 前播完。）
   第 7~21 关（`word 英/中、title、01 英/中、02 英/中、03 英/中、quiz`）：
   - red：`word 0.96/0.91、title 1.75、01 1.34/1.32、02 1.70/2.04、03 1.99/1.73、quiz 2.47`
   - yellow：`word 1.30/0.96、title 1.58、01 1.82/1.37、02 1.99/2.11、03 1.85/1.68、quiz 2.47`
   - blue：`word 0.91/1.06、title 1.42、01 1.46/1.32、02 2.06/2.02、03 1.78/1.78、quiz 2.42`
   - green：`word 1.08/1.03、title 1.66、01 1.80/1.39、02 2.09/2.16、03 1.92/1.75、quiz 2.45`
   - pink：`word 1.13/1.08、title 1.39、01 1.25/1.39、02 1.68/2.09、03 1.49/1.70、quiz 2.47`
   - purple：`word 1.10/0.96、title 1.54、01 1.78/1.37、02 2.04/2.11、03 2.04/1.73、quiz 2.42`
   - white：`word 1.06/0.98、title 1.56、01 1.49/1.37、02 1.82/2.04、03 1.75/1.73、quiz 2.42`
   - rainbow：`word 1.34/1.10、title 1.13、01 2.28/2.18、02 2.45/2.18、03 1.97/1.56、quiz 2.52`
   - cat：`word 0.74/0.74、title 1.39、01 2.33/1.42、02 2.59/1.82、03 2.04/1.34、quiz 2.14`
   - dog：`word 1.08/0.79、title 1.39、01 2.11/1.49、02 2.11/1.80、03 1.68/1.37、quiz 2.11`
   - bird：`word 0.74/0.70、title 1.32、01 1.58/1.54、02 2.04/1.54、03 1.70/1.37、quiz 2.11`
   - fish：`word 1.01/0.77、title 1.70、01 1.61/1.61、02 1.80/1.63、03 2.02/1.39、quiz 2.06`
   - duck：`word 0.86/1.03、title 1.37、01 1.20/1.78、02 2.16/1.63、03 1.73/1.61、quiz 2.38`
   - rabbit：`word 1.13/1.06、title 1.49、01 1.66/1.75、02 1.82/2.14、03 2.42/1.80、quiz 2.42`
   - panda：`word 1.13/1.18、title 1.34、01 1.90/1.70、02 2.23/2.04、03 1.99/1.73、quiz 2.66`
9. **单音节词 TTS 坑**：`"Pear."` 单独成句会被 TTS 读成拼读并插入长停顿（生成 5.09s、内部多段静音）；`en_word_pear` 文案改为 `"A pear."` 后正常（1.27s）。同类：`"Blue."` 2.21s（内部 0.87s 静音）、`"Rainbow."` 2.74s、`"I like blue."` 3.53s → 改为 `"Blue!"` 0.91s、`"Rainbow!"` 1.34s、`"I like blue!"` 1.78s。**短词/单音节句一律用感叹号（或带冠词）**；新增音频后要听/看时长并扫 `silencedetect`（内部静音 >0.3s 即重做），异常长（>2.5s 的单音节词）就换读法。100 关阶段同类问题：`Four. / Heart. / Train. / Moon. / Ear. / Candy.` 生成 2.0~2.8s 且内部插 0.7~1.05s 静音 → 数据文件用 `word_en` 覆盖为 `Four! / Heart! / Train! / Moon! / Ear! / Candy!` 后为 0.84/0.96/1.42/1.20/0.94/1.10s。`Look! The sun is up.` 等含感叹词的句子会在感叹号处自然停顿约 0.5s，属正常，不算故障。
10. **新增 79 关实测时长**：`en_word/zh_word` 0.6~1.4s，标题 1.1~1.8s，三句英文 1.8~3.9s，三句中文 1.5~3.0s，提问 `en_quiz_<id>` 2.2~2.9s；最长为 `en_l37_02`（3.86s）等长数字句，仍能在严格排队下于 `DRAMA_DURATION=24150ms` 内播完（`en_l27_01 3.82s` 等顺延到 16.75s 段内一并确认过）。数字关中文词 `zh_word_one..twenty` 为「数字一…数字二十」（约 1.4~1.7s），与词卡/提问的「数字N」一致。
11. **前两字提示音**：`gen_classics_hint_audio.py` 读取 `assets/classics_hints.json`（345 条去重前两字），调用外部流式语音合成接口（环境变量 `TTS_API_URL` / `TTS_API_KEY` 等配置，接口地址支持 `{voice}` 占位符）合成；多音字按源 `notes.poly` 的选定读音转数字调（如 `斜/(xie2)`）放入 `pronunciation_dictionary.tone`。实测全部 0.72~0.94s（异常阈值 <0.25s 或 >1.6s，脚本会列出）。**原始音频要用 stdin 管道交给 ffmpeg 裁剪转码**（`ffmpeg -f mp3 -i pipe:0 …`），不要落到工程目录再删除——批量删除临时文件会被环境的批量删除保护拦截。缺失提示音时 `AudioManager.play` 会静默失败并按无提示继续，不影响流程。
12. **童谣音频转码**：`gen_songs_content.py` 用 `ffmpeg -i src -t <end> -map_metadata -1 -map_chapters -1 -id3v2_version 0 -write_id3v1 0 -ar 48000 -ac 2 -c:a libmp3lame -b:a 96k` 截取到 `end`（`lyric_timeline.json` 的成曲结尾，`last_end` 之后约 3~5 秒尾奏也保留），并校验输出时长与 `end` 相差 ≤0.35s。**必须带 `-id3v2_version 0 -write_id3v1 0`** 且对已入库音频做标签清理（见 §7.7），否则会在 mp3 里留下生成器 / 平台标签。
13. **48 个 classic mp3 去标签**：ID3v2 头（`TXXX/AIGC` 等）位于文件头、ID3v1 位于末尾 128 字节；剥离后保留 MP3 帧数据，`ffprobe` 验证 16kHz 单声道 / 时长与原来一致（如 1.728s）即可。现仓库 2034 个 mp3 中：48 个 classics + 2 首童谣无 ID3 标签；其余 1984 个带 ID3v2，但仅含编码器信息（`TSSE Lavf60.3.100` / `LAME3.100` / `TXXX comment LAME3.100`），经脚本解析全部标签文本确认**无任何供应商、模型、生成器或本机路径**。

### 7.5 内容 / 文案

1. 英文台词必须语法正确、短句、可跟读；教学顺序＝先「单词+翻译+图片」建立印象，再用情景短剧重复目标词与句型（磨耳朵）。
2. 气泡区中英同显：英文为主，中文先 0.32 alpha 占位，旁白朗读时揭示（`revealZhLine`）；**翻译关闭**时中文仍完整显示（`dimZh = 1f`），只是不朗读——显示文字给爷爷奶奶看懂，不朗读让孩子听纯英文。
3. 闯关模式词卡一律不显示中文（「读给爸爸妈妈听」胶囊占位）；中文短剧阶段气泡可显示中文（引导家长提问）；闯关提问必须用孩子听得懂的中文含义发问（「苹果用英语怎么读呢？」而非「这个单词读什么」），答对后只朗读中文台词并逐句追问「用英语怎么说呢？」。
4. 识字开场语音文案：`intro_01`「小腿盘盘坐」、`intro_02`「开始学习识字」（原为「小脚盘盘坐，开始学习识字」）。
5. 新增英语关卡：**第 22 关起一律改 `assets/english_lessons_ext.py` 的 `EXT_LESSONS`**（`L(n, id, word, zh, art, title_en, title_zh, l1, l2, l3, quiz=None, word_en=None)`；三句必须按单词类别/含义定制，不要复制上一关模板；`zh` 同时用于词卡胶囊、闯关提问与 `zh_word_<id>` 朗读；`word_en` 仅在 TTS 读法异常时覆盖）→ `python3 assets/gen_lesson_seeds.py` 重生成 `EnglishLessonSeed.kt` → `python3 assets/gen_english_audio.py --workers 4` 补音频（只生成缺失项；改过旧文案要先删对应 mp3）→ 重新编译。`art` 决定词卡图与短剧场景：水果/颜色/彩虹/动物走各自场景与句型；数字走 `drawNumberScene` 苹果计数；其余类别统一 `drawObjectScene` + `WordGlyphs`（新增 `WordArt` 需补 `WordGlyphs.draw` 分支，并在 `EnglishStageView` 的 `colorOf` / `drawColorScene` / 场景分支里确认归类）；新水果统一挂 `(842, 292)` 才能复用掉落接住动作；每关保持 3 句结构即可复用现有时间表（`startDrama` 与 `runQuizDramaSegment` 只编排 `lines[0..2]`，句子数不同必须同步扩展时间表、`QUIZ_PAUSE_1/2/3` 与短剧关键帧）；首页进度与分页按 `EnglishLessons.list.size` 自动生成（每页 10 关），改关卡数后注意 `activity_english_home.xml` 的默认文案（`0 / N 关`、`第 1 / M 页`）；标题英文与词卡英文会做长度适配，但中文胶囊太宽时需检查（`drawWordScene` 自动按文字宽度撑开）。
6. 新增汉字关卡：`Lessons.kt` 追加（`audio` 唯一，读音重复时用后缀 2 如 `er2/shi2/tian2…`）；同步 `SceneView` 场景分支、重跑 `assets/hanzi/convert.py`、`gen_learn_audio.py` 补音频；检查 `HanziData` 笔画数与 JSON 一致。
7. **古诗词 / 蒙学内容**：新增或调整篇目只改 `assets/classics_select.py`（标题覆盖 / 起始行 / 结束行不含；长文拆关用同 workId 多条），再跑 `gen_classics_content.py` → `gen_classics_hint_audio.py`。标点：源数据 `notes.punct` 整篇都是「。」时视为无句读，诗句用隔行兜底（奇句「，」偶句「。」，个别问号放 `PUNCT_OVERRIDES`）；三字经 / 弟子规 6 字行固定 `midPunctAfter=3` + 「。」；笠翁对韵用隔行兜底。解读分段按「连续相同解读文本 + 相同音频 md5」合并（小儿语每 2 行一段、古诗逐句、三字经 / 弟子规整章一段、xgs/ygs 整首一段）；无解读篇目 `explains` 为空、按钮置灰并提示。`cl_home_mode` 与 `cl_hint_on` 由古诗词 / 蒙学两个首页共用（在一个类别切到闯关模式，另一个类别首页也默认闯关；提示开关同理）；若以后需要分开记忆，把键名加上 `catKey`。

### 7.6 Git / 仓库

1. 不提交：`/tools/`（本地 JDK/SDK/adb、发布签名 keystore 与 `keystore.properties`，约 1.1GB）、`/.workbuddy/`、`/assets/audio/`（原始素材副本）、`/assets/raw/`、`/assets/screenshots/`、`/assets/hanzi/package/` 等下载物、`build/`、`*.apk`（`releases/` 下已发布版本除外）、`.gradle/`、`local.properties`、`*.miora` 等。
2. **运行所需音频入库**：`app/src/main/assets/audio/` 的 2034 个 mp3（约 34MB，含童谣 2 首）随仓库分发（`1.2.0` 起；早期「音频不入库」约定作废——仓库早期历史曾用 `filter-branch` 清除音频，旧提交中无 mp3）。删改音频后需同步脚本 / 数据并重新构建核对；单个文件远小于 GitHub 100MB 限制。
3. 开源协议：MIT（`LICENSE`）；对外文档 `README.md` / `CHANGELOG.md` / `CONTRIBUTING.md`，截图放 `docs/images/`；素材来源与版权声明见 README「许可证与素材声明」。
4. 远程 `git@github.com:rockroll2019/mi-tv-app1.git`，分支 `main`；提交信息用中文 `type: 摘要`（feat / fix / docs / chore / refactor）。发版时在 `app/build.gradle.kts` 递增 `versionCode`、更新 `versionName`，在 `CHANGELOG.md` 把「未发布」改为带日期的版本号，并打标签 `vX.Y.Z`（如 `v1.3.0`）。`v1.3.0` 起每个版本把签名 APK 放入 `releases/baobao-shizi-v<版本>.apk` 随仓库分发（单个约 36MB，远小于 GitHub 100MB 限制；若后续仓库体积敏感，可改为只挂 GitHub Releases 附件并在 README 链接）。**发布签名 keystore `tools/release.keystore` 与 `tools/keystore.properties` 不入库，必须由维护者另行备份；丢失后新版本无法覆盖升级已安装的正式版（只能换包名或让用户卸载重装）。**
5. `小米电视语音互动app开发.miora` 为本地草稿文件（已由 `.gitignore` 的 `*.miora` 排除），不入库。
6. **每次提交前先更新本文档「变更记录」与 `CHANGELOG.md`**；纯文档改动直接 `docs: …` 提交。

### 7.7 敏感信息与公开分发约定

1. **仓库中不允许出现**：任何 API Key / Token / 密码；TTS 供应商名称、模型 ID、音色 ID、接口域名；本机绝对路径（`/Users/...`、`/Volumes/...`、`~/.config/...`）；内网 IP（电视 `192.168.x.x`）；素材目录 / 外部项目名；桌面快捷方式或凭据文件路径。
2. **生产脚本一律用环境变量**：
   - `gen_classics_hint_audio.py`：`TTS_API_URL`（支持 `{voice}` 占位符）、`TTS_API_KEY`（或 `TTS_CONFIG_ENV` 指向含 `TTS_API_KEY=` 的配置文件）、`TTS_MODEL_ID`、`TTS_VOICE`；
   - `gen_english_audio.py`：`TTS_SCRIPT`、`TTS_VOICE_EN_TEACHER`、`TTS_VOICE_EN_LUCY`、`TTS_VOICE_EN_TITLE`、`TTS_VOICE_ZH`（无默认值，缺失报错退出）；
   - `gen_learn_audio.py`：`TTS_SCRIPT`、`TTS_MODEL`、`TTS_VOICE`；
   - `gen_audio.sh`：`TTS_SCRIPT`、`TTS_MODEL`、`TTS_VOICE_MAIN`、`TTS_VOICE_CHEER`、`TTS_VOICE_RETRY`、`OUT_DIR`；
   - `classics_select.py` / `gen_classics_content.py`：`CLASSICS_SRC`；`songs_select.py` / `gen_songs_content.py`：`SONGS_SRC`。
   新增脚本同样遵守：地址、凭据、模型、音色、素材路径全部从环境变量读取，缺参数直接报错退出，不写默认值。
3. **音频元数据**：外部生成 / 下载的 mp3 入库前必须确认 ID3 中不含生成器 / 供应商 / 本机路径信息（如 `TXXX/AIGC`）；最稳妥是去除全部 ID3v2 与 ID3v1（童谣转码命令已带 `-map_metadata -1 -id3v2_version 0 -write_id3v1 0`）。仅含编码器信息（`Lavf` / `LAME`）的标签不含敏感信息，可保留。
4. **文档与截图**：README / DEV_NOTES / CHANGELOG / 截图说明中不写供应商名、音色 ID、内网 IP、本机路径；电视地址写 `<电视IP>:5555`；构建命令用 `$PWD/tools/...`。TalkBack / 截图 / 日志中同样避免出现上述信息。
5. **提交前扫描**（对跟踪文件、git 历史、工作区各扫一遍，应 0 命中）：
   ```bash
   git grep -nEi 'api[_-]?key|sk-|X-Api-Key|AIGC|192\.168\.|/Users/|/Volumes/|~/.config|~/.workbuddy|credentials'
   git log -p --all | grep -nEi 'sk-[A-Za-z0-9]{16,}|api[_-]?key["'"'"' ]*[:=]|BEGIN (RSA |EC )?PRIVATE KEY'
   for f in $(git ls-files '*.mp3'); do head -c 3 "$f" | grep -q ID3 && echo "ID3: $f"; done
   ```
   （`git grep` 会把 `docs/DEV_NOTES.md` 本节自身的示例词也扫出来，属误报；以排除本节后的结果为准。）
6. **历史已于 2026-12-21 重写**：公开后发现旧提交仍含供应商标识、模型 / 音色 ID、本机路径、内网 IP 与带 `TXXX/AIGC` 的 mp3，即用 `git filter-repo --blob-callback` 重写全部 39 个提交：文本按固定规则替换为占位符（`<TTS_VOICE>` / `<TTS_MODEL>` / `<TTS_API_URL>` / `<TTS 凭据文件>` / `$TTS_SCRIPT` / `<素材目录>` / `<本地素材库>` / `<电视IP>` 等）；历史中 48 个含 `TXXX/AIGC` 的 mp3 blob 剥离 ID3v2/v1（与已清理 blob 合并）；`main` 与 `v1.2.0` / `v1.3.0` 标签 force push。复扫新历史文本与全部 blob：0 命中；`HEAD` 树与重写前一致（`d971e25…`），APK 不变。**注意：① 重写后历史提交哈希全部变化，本文档 §9 中 2026-12-21 23:40 之前记录的哈希是旧编号，仅作历史记录；② GitHub 上旧对象不再被分支 / 标签引用，但按已知旧 SHA 通过 API 仍可能暂时可取，要彻底清除只能删除仓库后重建或联系 GitHub Support 清理缓存；③ 重写前的完整镜像备份含旧内容，只留维护者本机，勿上传、确认无误后可删除。**
7. **发布签名密钥**：`tools/release.keystore` 与 `tools/keystore.properties` 只存本机、不入库（`/tools/` 已忽略），keystore 与密码不得提交或写入文档；可公开的只有证书 DN 与 SHA-256 指纹（见 `releases/README.md`，供用户核对下载包）。`tools/keystore.properties` 字段：`storeFile=tools/release.keystore`、`storePassword`、`keyAlias=baobaoshizi`、`keyPassword`；缺失时 gradle 自动回退 debug 签名。
8. **正式版 APK 入库**：`releases/baobao-shizi-v<版本>.apk` 是仓库中唯一允许提交的 APK（`.gitignore` 用 `!/releases/*.apk` 放行）；`app/build/outputs/` 等构建产物仍不入库。替换/升级版本时保留旧版文件还是只保留最新版，由发版时决定（当前策略：目录内保留所有已发布版本，同步更新 `releases/README.md` 表格与 SHA-256）。

---

## 8. 标准改动流程（Checklist）

1. 读 §7 相关注意点 → 改代码 / 资源。
2. 若涉及音频：改脚本 → 重新生成 → 用实际时长核对时间轴。
3. 构建 → `adb install -r` → 遥控器走通正反流程（学习 / 闯关 / 错答 / 跳读 / 下一关 / 回首页）。
4. 真机截图留档 `assets/screenshots/vN/`；记录发现的问题，当场修复并重测。
5. 清空电视 `progress.xml`、`app_settings.xml`，重启到主界面。
6. 在本文档补「注意点」（若有新坑）与「变更记录」一行，并更新 `CHANGELOG.md` → `git add`（源码 / 资源 / 文档 / 音频）→ commit → `git push origin main`。

---

## 9. 变更记录

> 注：2026-12-21 23:35 公开前重写历史后，涉及敏感内容的提交哈希均已变化。本表在此之前的哈希按旧编号记录（内容已随重写脱敏），仅作历史对照；重写后的记录从 `a8681c7` 起。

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
| 12-20 08:11 | `f4325b6` | feat | 英语扩到 21 关（新增 15 关）：水果 6 → 21 关 = 水果 6 + 颜色 7（red/yellow/blue/green/pink/purple/white）+ 彩虹 1（rainbow）+ 动物 7（cat/dog/bird/fish/duck/rabbit/panda），按「简单常见、适合学龄前」选词。`FruitKind` → `WordArt`（+ `isFruit`），`EnglishLesson.fruit` → `art`；`EnglishStageView` 新增颜色气球场景 / 彩虹生长场景 / 池塘与草地动物场景（7 种动物矢量自绘）、颜料滴与彩虹词卡图、露西展示模式手势、非水果关 `drawShowFx` 与 `en_sfx_chime`；`EnglishLessons` 用 `lesson()` 工厂；`gen_english_audio.py` 新增 `NEW_LESSONS` 生成 150 条语音（共 326 个 mp3；`Blue!` / `Rainbow!` / `I like blue!` 修正短词 TTS 拉长）。首页动态 3 页、默认文案 `0 / 21 关`、`第 1 / 3 页`。**待电视开机后真机验收 15 关画面/语音/闯关。** |
| 12-20 11:50 | `99d62a1` | feat | 英语扩到 100 关（新增 79 关）：数字 `one..twenty`（20 关苹果计数短剧：`I have/see <n> apples.` + 各关不同的位置/状态句 + `I can count to <n>.`，中文用「数字N」与「数字N用英语怎么读呢？」）、颜色补 `black/brown`、形状 5（circle/square/triangle/star/heart）、家人 7、身体 6、食物 10、交通 6、学习用品 6、家居 5、自然 7、玩具 5；每关三句均按单词类别与词义定制。数据源 `assets/english_lessons_ext.py` → `assets/gen_lesson_seeds.py` → `EnglishLessonSeed.kt`（79 条）；`WordCategory` + `WordArt(val category)` 100 项 + `numberValue`；新建 `WordGlyphs.kt`（约 60 个矢量图标，人物 7 种、形状、五官、食物、交通、文具、家居、自然、玩具）；`EnglishStageView` 新增数字词卡 `drawNumberIcon`、数字短剧 `drawNumberScene`、通用物体短剧 `drawObjectScene`、`drawObjWordIcon`、BLACK/BROWN 颜色场景与 `showFxCenter` 新锚点；英语首页 100 关 10 页、进度条 100 段段距 1dp、XML 默认文案改 `0 / 100 关`、`第 1 / 10 页`；`gen_english_audio.py` 读取 `EXT_LESSONS`、支持 `--workers`（英语 1005 条语音 + 4 音效，总 1116 个 mp3 约 25MB）；`Four!/Heart!/Train!/Moon!/Ear!/Candy!` 修正单音节 TTS 拉长。真机验收：首页 0/100 与第 10/10 页、one/five 词卡与苹果计数短剧、闯关提问「数字一用英语怎么读呢？」+中文短剧逐句定格、第 100 关 robot 闯关全流程、14 类词卡图标全量截图 + 短剧代表帧。截图 v16。 |
| 12-20 08:52 | `2100148` | fix | 英语首页 21 关 3 页分页适配：压缩顶部/hero/模式/进度/标题/网格间距，关卡卡片 136→116dp，`pagerBar` 在 1080p 下完整可见（原溢出被裁）。真机验收 15 个新关学习模式词卡与短剧（颜色气球 / 彩虹 / 池塘与草地动物）、红色关闯关中文短剧 6.35/13.0/20.9s 三处定格与尾声、下一关衔接、末关全部完成文案与首页 3 页翻页、进度/星星持久化。截图 v15，电视清数据复位主界面。 |
| 12-21 18:10 | `1409317` | feat | 新增古诗词（38 关）与蒙学（32 关）两大类：主界面改为 2 行 × 3 列六卡（新增古诗词 / 蒙学入口，显式焦点导航）；数据源 `assets/classics_select.py` → `gen_classics_content.py` → `ClassicLessons.kt`（70 关 / 372 行 / 205 解读段）+ 复制 571 个行朗读与解读音频（assets/audio/classics/<workId>/）；`gen_classics_hint_audio.py` 用外部 TTS 合成 345 条前两字提示音（ffmpeg stdin 管道裁静音转 16k/24k）；新增 `ClassicsHomeActivity`（学习 / 闯关 / 闯关提示三卡、38 或 32 关 4 页分页、`cl_home_mode` / `cl_hint_on`）、`ClassicsLessonActivity`（学习模式逐行朗读 + 当前行高亮 + >4 行两列；闯关一行一题、提示开读前两字并高亮 / 提示关只显示整句、家长「再来一次 / 答错了 / 答对了 / 下一句」、整关完成加星 `classic_done_<id>`、下一关/回首页；听解读分段自动连播、↑↓ 换段 / 确定重听 / 返回恢复原状态、无解读置灰并提示；关卡内一键切换提示并持久化）与两套布局；APK 约 41MB（音频 2032 个约 33MB）。**提交时电视离线，真机验收待电视开机后执行。** |
| 12-21 21:40 | `058023f` | fix | 古诗词 / 蒙学真机验收（补齐 `1409317` 待验收项）与四项修正：①主界面返回焦点记忆（`lastFocusedIndex` + `restoreCardFocus`）；②古诗词 / 蒙学首页进度卡 ←/→ 焦点（← `modeLearn`、→ `hintCard`）；③整关完成横幅「★ 太棒了！」移到诗文区下方，不再遮挡诗句；④学习模式朗读完成后不再高亮最后一行。真机验收通过：主界面 2×3 六卡与焦点导航、古诗词首页 0/38 与第 4/4 页、蒙学首页 0/32 与第 4/4 页（2 张卡）、静夜思学习完成 / 游子吟 6 行两列 / 三字经 8 行两列 / 笠翁对韵学习与闯关、听解读（古诗 4 段 ↑↓ 换段 / 三字经整章 1 段 / 笠翁对韵置灰 Toast「本关暂无解读」/ 返回恢复原状态）、闯关提示开（前两字高亮 + 读提示）与提示关（整句无高亮）、答错 / 答对 / 下一句 / 整关完成（首次 +1 星、复习不改星）/ 下一关衔接、关卡内 `提示：开/关` 一键切换与首页卡片双向持久化、进度 2/38 与星星 2 持久化。**注意 adb `input tap` 会进入触摸模式导致无焦点高亮，验收一律用方向键（见 §7.2-11）。** 截图 v17，验收后已清应用数据复位主界面。 |
| 12-21 22:14 | `f1a5048` | chore | 开源发布 v1.2.0：新增 MIT `LICENSE`（Copyright (c) 2026 rockroll2019）；运行音频 2032 个（约 33MB）全部入库并移除 `.gitignore` 的音频忽略项、新增 `*.miora` 忽略；新增 Gradle Wrapper（Gradle 7.5 + SHA-256 校验，已用 Wrapper 构建通过）；`versionCode` 2→3、`versionName` 1.1→1.2.0（APK 37,585,513 字节）；新增 `README.md` / `CHANGELOG.md` / `CONTRIBUTING.md` / `docs/images/`（13 张截图）；本文档更新 §1 / §3 / §4.3 / §4.5 / §5 / §6 / §7.2-12 / §7.6 / §8；推送 `main` 并打标签 `v1.2.0`。**注：`activity_lesson.xml` / `activity_english_lesson.xml` 底部「按「上」可切换」提示文案与实际键位不符，待后续修正。** |
| 12-21 22:28 | `85643b9` | fix | 识字 / 英语关卡页底部提示文案改为「顶部可切换 学习 / 闯关 模式」：原「按「上」可切换」与实际键位不符（两页均无全局 ↑ 键处理，需聚焦顶部 `modeSwitch` 胶囊后按确定或 ←/→ 选模式）；真机复核识字、英语第 1 关学习页文案显示正确。 |
| 12-21 23:10 | `0a21025` | chore | 公开分发前敏感信息清理：全仓库扫描确认无硬编码 API Key、历史无 `.env`/凭据/keystore；48 个 classics mp3 剥离 ID3v2/v1（清除 `TXXX/AIGC` 生成器标识）；5 个生产脚本（`gen_classics_hint_audio.py` / `gen_english_audio.py` / `gen_learn_audio.py` / `gen_audio.sh` / `classics_select.py`）的接口、凭据、模型、音色、素材目录全部改环境变量且缺参数报错退出；`classics_select.py` 不再有默认素材路径；`ClassicLessons.kt` 注释改「素材数据」。**注意：旧提交历史中仍保留当时版本的供应商信息、本机路径与带 ID3 的音频（`git log` 可查）；仓库公开前如需彻底清除，需重写历史（见 §7.7）。** |
| 12-21 23:10 | `eb1af21` | feat | 歌曲（童谣）大类 2 首试点：《十二生肖歌》《一园青菜成了精》。数据 `assets/songs_select.py` → `gen_songs_content.py`（`SONGS_SRC` 读取 `lyric_timeline.json`，ffmpeg 截断转码 96kbps 48kHz 立体声无标签 → `Songs.kt` + `audio/songs/*.mp3` 约 1.0MB）；`SongHomeActivity`（开场卡、进度、卡片网格、焦点记忆）、`SongPlayerActivity`（全屏舞台 + 标题胶囊 + 键位提示 + 暂停/听完浮层；确定暂停/继续、←→ 切歌循环、↓ 重听、返回；首次听完 `song_done_<id>` +1 星，2 秒自动连播下一首，末首回歌单；`onPause` 暂停并取消自动连播）；`SongStageView`（1600×900、宣纸底纹、`positionProvider` 33ms 帧循环、纯汉字逐句字幕 62/58/52 字号 + 淡入淡出、顶层共享画笔与 `rectOf` 工具、`onAttachedToWindow` 补启帧循环）；`SongStageScenes`（十二生肖两排 12 只逐句动作 + 轻推近纵向镜头；一园青菜城门/萝卜戴冠/豆芽奏本/胡萝卜挂旗/葱枪韭刃/四色混战/彩纸屑）。主界面歌曲卡开放、底部文案按题库动态生成加「童谣 2 首」、Manifest 注册两 Activity、`.gitignore` 忽略 `__pycache__/`。README/CHANGELOG/DEV_NOTES 同步（新增 3 张截图 `docs/images/song-*.png`）；清洗文档中供应商名、音色 ID 表、内网 IP、本机路径。真机验收通过（截图 v18）：主界面与童谣首页、十二生肖歌第 2 句字幕与全部 12 只完整入镜（修正镜头横向平移裁边）、↓ 重听回到开头、确定暂停画面完全冻结（两次截屏 md5 一致）与继续、←→ 在两首间循环切换、播完「听完啦！ ★ +1」浮层、2 秒自动连播、末首自动回歌单、进度 2/2 与 ★2 持久化、返回回上一级；验收后清 `progress.xml` 复位主界面。 |
| 12-21 23:30 | `8d0d429` | chore | 发布 v1.3.0：versionCode 3→4 / versionName 1.2.0→1.3.0（含童谣 2 首试点）；`app/build.gradle.kts` 增加 release 签名配置（读取本机 `tools/keystore.properties` → `tools/release.keystore`，别名 `baobaoshizi`；缺失回退 debug 签名），lint 关闭 `ExpiredTargetSdkVersion`（targetSdk 保持 30 面向 Android 6 电视）；生成并提交签名正式版 `releases/baobao-shizi-v1.3.0.apk`（37,547,574 字节，SHA-256 `ec3016b1…ea276a`；`.gitignore` 增加 `!/releases/*.apk`）；新增 `releases/README.md` 与 README「下载安装」，CHANGELOG 登记 1.3.0 并拆分「未发布」计划项；真机卸载旧 debug 包后安装 release 包复测（versionCode 4 / versionName 1.3.0 / 非 debuggable / v1+v2 签名通过，童谣页播放《十二生肖歌》动画与字幕正常），测试后 `pm clear` 复位主界面；推送 `main` 并打标签 `v1.3.0`。**注意：发布 keystore 与密码只存本机 `tools/`（不入库），须另行备份，丢失后新版本无法覆盖升级已安装的正式版。** |
| 12-21 23:35 | `a8681c7` | chore | 公开后重写 Git 历史（`git filter-repo --blob-callback`）：全部 39 个提交的文本脱敏——供应商 / 产品名 → `外部 TTS`，模型 / 音色 ID → `<TTS_MODEL>` / `<TTS_VOICE>`，接口 URL → `<TTS_API_URL>`，凭据与本机路径 → `<TTS 凭据文件>` / `$TTS_SCRIPT` / `$PWD` / `<本机用户目录>` / `<本地盘>`，内网 IP → `<电视IP>`，素材来源 → `<素材目录>` / `本地素材库`；历史中 48 个含 `TXXX/AIGC` 的 mp3 blob 剥离 ID3v2/v1 并与已清理 blob 合并；`main`、`v1.2.0`（新 `127af57`）、`v1.3.0`（新 `c1248f4`）force push。`HEAD` 树不变（`d971e25…`，工作树与 APK 字节一致）；重写后新历史文本与全部 blob 复扫 0 命中；重写前镜像备份含旧内容，仅存维护者本机。**注意：GitHub 上按旧 SHA 通过 API 仍可能暂时可取旧对象，要彻底清除需删除重建仓库或联系 GitHub Support；本文档旧行中的哈希与测试记录为旧编号。** |

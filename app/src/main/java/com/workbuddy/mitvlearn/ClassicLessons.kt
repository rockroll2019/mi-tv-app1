package com.workbuddy.mitvlearn

/**
 * 古诗词与蒙学关卡数据（38 + 32 关）。
 * 本文件由 assets/gen_classics_content.py 根据 assets/classics_select.py 与本地素材库素材自动生成，
 * 请勿手改；增删篇目请改 classics_select.py 后重新运行脚本。
 */

enum class ClassicCategory { POEM, MENGXUE }

data class ClassicLine(
    /** 纯汉字正文（不含标点），与 pinyin 逐字对齐。 */
    val text: String,
    val pinyin: List<String>,
    /** 行中逗号插入位置：0 表示无（如「人之初，性本善」为 3）。 */
    val midPunctAfter: Int,
    /** 行末标点（，。？！等）。 */
    val punct: String,
    /** 行朗读音频（classics/<workId>/<src>）。 */
    val readAudio: String,
    /** 前两字提示音（classics/hints/hNNN）。 */
    val hintAudio: String
)

data class ClassicExplain(
    /** 解读文字（古诗逐句 / 蒙学按段）。 */
    val text: String,
    /** 解读音频（可为空字符串）。 */
    val audio: String,
    /** 覆盖的行范围（含端点，本关内下标）。 */
    val fromLine: Int,
    val toLine: Int
)

data class ClassicLesson(
    val n: Int,
    val id: String,
    val category: ClassicCategory,
    /** 展示标题（古诗题名 / 蒙学章节）。 */
    val title: String,
    val author: String,
    val dynasty: String,
    val lines: List<ClassicLine>,
    val explains: List<ClassicExplain>
)

internal object ClassicLessons {
    val poems: List<ClassicLesson> = listOf(
        ClassicLesson(
            n = 1,
            id = "gs01",
            category = ClassicCategory.POEM,
            title = "静夜思",
            author = "李白",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "床前明月光",
                pinyin = listOf("chuáng", "qián", "míng", "yuè", "guāng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/gs01/0_r",
                hintAudio = "classics/hints/h001"
            ),
            ClassicLine(
                text = "疑是地上霜",
                pinyin = listOf("yí", "shì", "dì", "shàng", "shuāng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/gs01/1_r",
                hintAudio = "classics/hints/h002"
            ),
            ClassicLine(
                text = "举头望明月",
                pinyin = listOf("jǔ", "tóu", "wàng", "míng", "yuè"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/gs01/2_r",
                hintAudio = "classics/hints/h003"
            ),
            ClassicLine(
                text = "低头思故乡",
                pinyin = listOf("dī", "tóu", "sī", "gù", "xiāng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/gs01/3_r",
                hintAudio = "classics/hints/h004"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "床前洒满了明亮的月光，像铺了一层薄薄的白纱。",
                audio = "classics/gs01/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "他揉揉眼睛，还以为是地上结了一层白白的秋霜呢。",
                audio = "classics/gs01/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "他抬起头来，望着天上那轮又圆又亮的明月。",
                audio = "classics/gs01/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "又低下头，想起了家乡，心里暖暖的，又有点酸酸的。",
                audio = "classics/gs01/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 2,
            id = "gs02",
            category = ClassicCategory.POEM,
            title = "咏鹅",
            author = "骆宾王",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "鹅鹅鹅",
                pinyin = listOf("é", "é", "é"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/gs02/0_r",
                hintAudio = "classics/hints/h005"
            ),
            ClassicLine(
                text = "曲项向天歌",
                pinyin = listOf("qū", "xiàng", "xiàng", "tiān", "gē"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/gs02/1_r",
                hintAudio = "classics/hints/h006"
            ),
            ClassicLine(
                text = "白毛浮绿水",
                pinyin = listOf("bái", "máo", "fú", "lǜ", "shuǐ"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/gs02/2_r",
                hintAudio = "classics/hints/h007"
            ),
            ClassicLine(
                text = "红掌拨清波",
                pinyin = listOf("hóng", "zhǎng", "bō", "qīng", "bō"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/gs02/3_r",
                hintAudio = "classics/hints/h008"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "大白鹅嘎嘎地叫着，好像在说：你们好呀，你们好呀。",
                audio = "classics/gs02/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "曲项就是弯着脖子。它弯着脖子，朝着天空唱歌呢。",
                audio = "classics/gs02/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "雪白的羽毛，浮在绿绿的河水上面，像一只小白船。",
                audio = "classics/gs02/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "红红的脚掌，在清清的水里划呀划，划出一圈圈波纹。",
                audio = "classics/gs02/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 3,
            id = "qjs51",
            category = ClassicCategory.POEM,
            title = "画",
            author = "王维",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "远看山有色",
                pinyin = listOf("yuǎn", "kàn", "shān", "yǒu", "sè"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs51/0_r",
                hintAudio = "classics/hints/h009"
            ),
            ClassicLine(
                text = "近听水无声",
                pinyin = listOf("jìn", "tīng", "shuǐ", "wú", "shēng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs51/1_r",
                hintAudio = "classics/hints/h010"
            ),
            ClassicLine(
                text = "春去花还在",
                pinyin = listOf("chūn", "qù", "huā", "hái", "zài"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs51/2_r",
                hintAudio = "classics/hints/h011"
            ),
            ClassicLine(
                text = "人来鸟不惊",
                pinyin = listOf("rén", "lái", "niǎo", "bù", "jīng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs51/3_r",
                hintAudio = "classics/hints/h012"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "远远地看，山是有颜色的，",
                audio = "classics/qjs51/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "走近了听，水却没有声音，",
                audio = "classics/qjs51/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "春天过去了，花还开在那里，",
                audio = "classics/qjs51/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "人走过来，鸟儿也不害怕。",
                audio = "classics/qjs51/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 4,
            id = "qjs49",
            category = ClassicCategory.POEM,
            title = "风",
            author = "李峤",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "解落三秋叶",
                pinyin = listOf("jiě", "luò", "sān", "qiū", "yè"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs49/0_r",
                hintAudio = "classics/hints/h013"
            ),
            ClassicLine(
                text = "能开二月花",
                pinyin = listOf("néng", "kāi", "èr", "yuè", "huā"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs49/1_r",
                hintAudio = "classics/hints/h014"
            ),
            ClassicLine(
                text = "过江千尺浪",
                pinyin = listOf("guò", "jiāng", "qiān", "chǐ", "làng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs49/2_r",
                hintAudio = "classics/hints/h015"
            ),
            ClassicLine(
                text = "入竹万竿斜",
                pinyin = listOf("rù", "zhú", "wàn", "gān", "xié"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs49/3_r",
                hintAudio = "classics/hints/h016"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "风能吹落深秋的树叶，",
                audio = "classics/qjs49/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "也能吹开二月的鲜花，",
                audio = "classics/qjs49/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "刮过江面能掀起千尺高的浪，",
                audio = "classics/qjs49/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "钻进竹林能让万竿竹子都倾斜。",
                audio = "classics/qjs49/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 5,
            id = "qjs32",
            category = ClassicCategory.POEM,
            title = "所见",
            author = "袁枚",
            dynasty = "清",
            lines = listOf(
            ClassicLine(
                text = "牧童骑黄牛",
                pinyin = listOf("mù", "tóng", "qí", "huáng", "niú"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs32/0_r",
                hintAudio = "classics/hints/h017"
            ),
            ClassicLine(
                text = "歌声振林樾",
                pinyin = listOf("gē", "shēng", "zhèn", "lín", "yuè"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs32/1_r",
                hintAudio = "classics/hints/h018"
            ),
            ClassicLine(
                text = "意欲捕鸣蝉",
                pinyin = listOf("yì", "yù", "bǔ", "míng", "chán"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs32/2_r",
                hintAudio = "classics/hints/h019"
            ),
            ClassicLine(
                text = "忽然闭口立",
                pinyin = listOf("hū", "rán", "bì", "kǒu", "lì"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs32/3_r",
                hintAudio = "classics/hints/h020"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "一个牧童骑在黄牛的背上，",
                audio = "classics/qjs32/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "嘹亮的歌声在路旁成荫的树林里回荡。",
                audio = "classics/qjs32/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "忽然，他想要捉住那只正在鸣叫的知了，",
                audio = "classics/qjs32/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "于是马上闭上嘴巴，一动不动地站住了。",
                audio = "classics/qjs32/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 6,
            id = "qjs50",
            category = ClassicCategory.POEM,
            title = "小池",
            author = "杨万里",
            dynasty = "宋",
            lines = listOf(
            ClassicLine(
                text = "泉眼无声惜细流",
                pinyin = listOf("quán", "yǎn", "wú", "shēng", "xī", "xì", "liú"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs50/0_r",
                hintAudio = "classics/hints/h021"
            ),
            ClassicLine(
                text = "树阴照水爱晴柔",
                pinyin = listOf("shù", "yīn", "zhào", "shuǐ", "ài", "qíng", "róu"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs50/1_r",
                hintAudio = "classics/hints/h022"
            ),
            ClassicLine(
                text = "小荷才露尖尖角",
                pinyin = listOf("xiǎo", "hé", "cái", "lù", "jiān", "jiān", "jiǎo"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs50/2_r",
                hintAudio = "classics/hints/h023"
            ),
            ClassicLine(
                text = "早有蜻蜓立上头",
                pinyin = listOf("zǎo", "yǒu", "qīng", "tíng", "lì", "shàng", "tóu"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs50/3_r",
                hintAudio = "classics/hints/h024"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "泉水的出口静悄悄的，舍不得让细细的水流走，",
                audio = "classics/qjs50/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "树荫映在水面上，喜欢这晴天里的柔和，",
                audio = "classics/qjs50/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "小荷叶刚刚露出尖尖的角，",
                audio = "classics/qjs50/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "就已经有一只小蜻蜓站在上头了。",
                audio = "classics/qjs50/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 7,
            id = "qjs33",
            category = ClassicCategory.POEM,
            title = "村居",
            author = "高鼎",
            dynasty = "清",
            lines = listOf(
            ClassicLine(
                text = "草长莺飞二月天",
                pinyin = listOf("cǎo", "zhǎng", "yīng", "fēi", "èr", "yuè", "tiān"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs33/0_r",
                hintAudio = "classics/hints/h025"
            ),
            ClassicLine(
                text = "拂堤杨柳醉春烟",
                pinyin = listOf("fú", "dī", "yáng", "liǔ", "zuì", "chūn", "yān"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs33/1_r",
                hintAudio = "classics/hints/h026"
            ),
            ClassicLine(
                text = "儿童散学归来早",
                pinyin = listOf("ér", "tóng", "sàn", "xué", "guī", "lái", "zǎo"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs33/2_r",
                hintAudio = "classics/hints/h027"
            ),
            ClassicLine(
                text = "忙趁东风放纸鸢",
                pinyin = listOf("máng", "chèn", "dōng", "fēng", "fàng", "zhǐ", "yuān"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs33/3_r",
                hintAudio = "classics/hints/h028"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "农历二月，青草发芽，黄莺飞来飞去。",
                audio = "classics/qjs33/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "杨柳的枝条轻轻拂着堤岸，陶醉在春天的雾气里。",
                audio = "classics/qjs33/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "小朋友们放了学，早早地就回家来了，",
                audio = "classics/qjs33/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "急忙趁着春风，把风筝放上了蓝天。",
                audio = "classics/qjs33/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 8,
            id = "gs03",
            category = ClassicCategory.POEM,
            title = "古朗月行",
            author = "李白",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "小时不识月",
                pinyin = listOf("xiǎo", "shí", "bù", "shí", "yuè"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/gs03/0_r",
                hintAudio = "classics/hints/h029"
            ),
            ClassicLine(
                text = "呼作白玉盘",
                pinyin = listOf("hū", "zuò", "bái", "yù", "pán"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/gs03/1_r",
                hintAudio = "classics/hints/h030"
            ),
            ClassicLine(
                text = "又疑瑶台镜",
                pinyin = listOf("yòu", "yí", "yáo", "tái", "jìng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/gs03/2_r",
                hintAudio = "classics/hints/h031"
            ),
            ClassicLine(
                text = "飞在青云端",
                pinyin = listOf("fēi", "zài", "qīng", "yún", "duān"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/gs03/3_r",
                hintAudio = "classics/hints/h032"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "小时候不认识月亮，觉得天上这个又圆又亮的东西，好神奇。",
                audio = "classics/gs03/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "就喊它白玉盘——像家里那只圆圆的白玉盘子。",
                audio = "classics/gs03/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "又怀疑它是神仙的镜子。瑶台，就是神仙住的地方。",
                audio = "classics/gs03/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "它飞呀飞，挂在蓝蓝的云彩边上，亮晶晶的。",
                audio = "classics/gs03/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 9,
            id = "qjs13",
            category = ClassicCategory.POEM,
            title = "登鹳雀楼",
            author = "王之涣",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "白日依山尽",
                pinyin = listOf("bái", "rì", "yī", "shān", "jìn"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs13/0_r",
                hintAudio = "classics/hints/h033"
            ),
            ClassicLine(
                text = "黄河入海流",
                pinyin = listOf("huáng", "hé", "rù", "hǎi", "liú"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs13/1_r",
                hintAudio = "classics/hints/h034"
            ),
            ClassicLine(
                text = "欲穷千里目",
                pinyin = listOf("yù", "qióng", "qiān", "lǐ", "mù"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs13/2_r",
                hintAudio = "classics/hints/h035"
            ),
            ClassicLine(
                text = "更上一层楼",
                pinyin = listOf("gèng", "shàng", "yī", "céng", "lóu"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs13/3_r",
                hintAudio = "classics/hints/h036"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "夕阳正依着远处的群山，慢慢沉下去。",
                audio = "classics/qjs13/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "奔腾的黄河水，一直滚滚流向大海。",
                audio = "classics/qjs13/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "我想把这千里之外的风景，全都看个够。",
                audio = "classics/qjs13/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "那就再登上一层楼，往更远更高处望。",
                audio = "classics/qjs13/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 10,
            id = "qjs11",
            category = ClassicCategory.POEM,
            title = "春晓",
            author = "孟浩然",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "春眠不觉晓",
                pinyin = listOf("chūn", "mián", "bù", "jué", "xiǎo"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs11/0_r",
                hintAudio = "classics/hints/h037"
            ),
            ClassicLine(
                text = "处处闻啼鸟",
                pinyin = listOf("chù", "chù", "wén", "tí", "niǎo"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs11/1_r",
                hintAudio = "classics/hints/h038"
            ),
            ClassicLine(
                text = "夜来风雨声",
                pinyin = listOf("yè", "lái", "fēng", "yǔ", "shēng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs11/2_r",
                hintAudio = "classics/hints/h039"
            ),
            ClassicLine(
                text = "花落知多少",
                pinyin = listOf("huā", "luò", "zhī", "duō", "shǎo"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs11/3_r",
                hintAudio = "classics/hints/h040"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "春天的觉睡得格外香甜，一觉醒来已经天亮了。",
                audio = "classics/qjs11/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "四面八方都能听到鸟儿在欢快地啼叫。",
                audio = "classics/qjs11/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "回想昨夜，下过一阵风雨。",
                audio = "classics/qjs11/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "那些娇嫩的花朵不知被打落了多少。",
                audio = "classics/qjs11/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 11,
            id = "qjs25",
            category = ClassicCategory.POEM,
            title = "咏柳",
            author = "贺知章",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "碧玉妆成一树高",
                pinyin = listOf("bì", "yù", "zhuāng", "chéng", "yī", "shù", "gāo"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs25/0_r",
                hintAudio = "classics/hints/h041"
            ),
            ClassicLine(
                text = "万条垂下绿丝绦",
                pinyin = listOf("wàn", "tiáo", "chuí", "xià", "lǜ", "sī", "tāo"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs25/1_r",
                hintAudio = "classics/hints/h042"
            ),
            ClassicLine(
                text = "不知细叶谁裁出",
                pinyin = listOf("bù", "zhī", "xì", "yè", "shuí", "cái", "chū"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs25/2_r",
                hintAudio = "classics/hints/h043"
            ),
            ClassicLine(
                text = "二月春风似剪刀",
                pinyin = listOf("èr", "yuè", "chūn", "fēng", "sì", "jiǎn", "dāo"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs25/3_r",
                hintAudio = "classics/hints/h044"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "高高的柳树，像是用碧玉打扮过的一样。",
                audio = "classics/qjs25/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "千万条柳枝垂下来，像一根根绿色的丝带。",
                audio = "classics/qjs25/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "不知道这些细细的柳叶，是谁剪出来的呢？",
                audio = "classics/qjs25/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "原来二月的春风，就是一把灵巧的剪刀呀。",
                audio = "classics/qjs25/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 12,
            id = "qjs22",
            category = ClassicCategory.POEM,
            title = "江雪",
            author = "柳宗元",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "千山鸟飞绝",
                pinyin = listOf("qiān", "shān", "niǎo", "fēi", "jué"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs22/0_r",
                hintAudio = "classics/hints/h045"
            ),
            ClassicLine(
                text = "万径人踪灭",
                pinyin = listOf("wàn", "jìng", "rén", "zōng", "miè"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs22/1_r",
                hintAudio = "classics/hints/h046"
            ),
            ClassicLine(
                text = "孤舟蓑笠翁",
                pinyin = listOf("gū", "zhōu", "suō", "lì", "wēng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs22/2_r",
                hintAudio = "classics/hints/h047"
            ),
            ClassicLine(
                text = "独钓寒江雪",
                pinyin = listOf("dú", "diào", "hán", "jiāng", "xuě"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs22/3_r",
                hintAudio = "classics/hints/h048"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "一座座山上，都看不见鸟儿飞过的影子。",
                audio = "classics/qjs22/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "千百条小路上，也找不到一个人的脚印。",
                audio = "classics/qjs22/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "江面上只有一只小船，船上坐着一位披蓑衣、戴斗笠的老爷爷。",
                audio = "classics/qjs22/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "他一个人，在飘着大雪的寒江上安安静静地钓鱼。",
                audio = "classics/qjs22/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 13,
            id = "qjs12",
            category = ClassicCategory.POEM,
            title = "寻隐者不遇",
            author = "贾岛",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "松下问童子",
                pinyin = listOf("sōng", "xià", "wèn", "tóng", "zǐ"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs12/0_r",
                hintAudio = "classics/hints/h049"
            ),
            ClassicLine(
                text = "言师采药去",
                pinyin = listOf("yán", "shī", "cǎi", "yào", "qù"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs12/1_r",
                hintAudio = "classics/hints/h050"
            ),
            ClassicLine(
                text = "只在此山中",
                pinyin = listOf("zhǐ", "zài", "cǐ", "shān", "zhōng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs12/2_r",
                hintAudio = "classics/hints/h051"
            ),
            ClassicLine(
                text = "云深不知处",
                pinyin = listOf("yún", "shēn", "bù", "zhī", "chù"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs12/3_r",
                hintAudio = "classics/hints/h052"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "我在松树下面，问一位小童子。",
                audio = "classics/qjs12/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "小童子回答说，他的师傅采药去了。",
                audio = "classics/qjs12/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "人就在这座大山里面。",
                audio = "classics/qjs12/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "可是山里云雾缭绕，不知道他到底在哪一处。",
                audio = "classics/qjs12/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 14,
            id = "qjs18",
            category = ClassicCategory.POEM,
            title = "鹿柴",
            author = "王维",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "空山不见人",
                pinyin = listOf("kōng", "shān", "bù", "jiàn", "rén"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs18/0_r",
                hintAudio = "classics/hints/h053"
            ),
            ClassicLine(
                text = "但闻人语响",
                pinyin = listOf("dàn", "wén", "rén", "yǔ", "xiǎng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs18/1_r",
                hintAudio = "classics/hints/h054"
            ),
            ClassicLine(
                text = "返景入深林",
                pinyin = listOf("fǎn", "jǐng", "rù", "shēn", "lín"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs18/2_r",
                hintAudio = "classics/hints/h055"
            ),
            ClassicLine(
                text = "复照青苔上",
                pinyin = listOf("fù", "zhào", "qīng", "tái", "shàng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs18/3_r",
                hintAudio = "classics/hints/h056"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "空旷的山里，看不见一个人影。",
                audio = "classics/qjs18/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "却能隐隐听到人说话的声音。",
                audio = "classics/qjs18/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "落日的余晖，斜斜地照进了深深的树林。",
                audio = "classics/qjs18/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "又把一片金黄的光，洒在青苔上面。",
                audio = "classics/qjs18/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 15,
            id = "qjs14",
            category = ClassicCategory.POEM,
            title = "竹里馆",
            author = "王维",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "独坐幽篁里",
                pinyin = listOf("dú", "zuò", "yōu", "huáng", "lǐ"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs14/0_r",
                hintAudio = "classics/hints/h057"
            ),
            ClassicLine(
                text = "弹琴复长啸",
                pinyin = listOf("tán", "qín", "fù", "cháng", "xiào"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs14/1_r",
                hintAudio = "classics/hints/h058"
            ),
            ClassicLine(
                text = "深林人不知",
                pinyin = listOf("shēn", "lín", "rén", "bù", "zhī"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs14/2_r",
                hintAudio = "classics/hints/h059"
            ),
            ClassicLine(
                text = "明月来相照",
                pinyin = listOf("míng", "yuè", "lái", "xiāng", "zhào"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs14/3_r",
                hintAudio = "classics/hints/h060"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "我独自坐在幽静的竹林深处。",
                audio = "classics/qjs14/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "一边弹着古琴，一边纵情长啸。",
                audio = "classics/qjs14/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "深林之中，没有外人知道我在这里。",
                audio = "classics/qjs14/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "只有天上一轮明月，悄悄来与我相伴。",
                audio = "classics/qjs14/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 16,
            id = "qjs15",
            category = ClassicCategory.POEM,
            title = "独坐敬亭山",
            author = "李白",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "众鸟高飞尽",
                pinyin = listOf("zhòng", "niǎo", "gāo", "fēi", "jìn"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs15/0_r",
                hintAudio = "classics/hints/h061"
            ),
            ClassicLine(
                text = "孤云独去闲",
                pinyin = listOf("gū", "yún", "dú", "qù", "xián"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs15/1_r",
                hintAudio = "classics/hints/h062"
            ),
            ClassicLine(
                text = "相看两不厌",
                pinyin = listOf("xiāng", "kàn", "liǎng", "bù", "yàn"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs15/2_r",
                hintAudio = "classics/hints/h063"
            ),
            ClassicLine(
                text = "只有敬亭山",
                pinyin = listOf("zhǐ", "yǒu", "jìng", "tíng", "shān"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs15/3_r",
                hintAudio = "classics/hints/h064"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "许多鸟儿高高地飞走了，越来越远，直到看不见。",
                audio = "classics/qjs15/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "天上一片孤云，也悠悠地独自飘远。",
                audio = "classics/qjs15/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "我和敬亭山互相望着，谁也不觉得厌烦。",
                audio = "classics/qjs15/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "能一直陪伴我的，只有眼前的这座敬亭山。",
                audio = "classics/qjs15/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 17,
            id = "qjs27",
            category = ClassicCategory.POEM,
            title = "池上",
            author = "白居易",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "小娃撑小艇",
                pinyin = listOf("xiǎo", "wá", "chēng", "xiǎo", "tǐng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs27/0_r",
                hintAudio = "classics/hints/h065"
            ),
            ClassicLine(
                text = "偷采白莲回",
                pinyin = listOf("tōu", "cǎi", "bái", "lián", "huí"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs27/1_r",
                hintAudio = "classics/hints/h066"
            ),
            ClassicLine(
                text = "不解藏踪迹",
                pinyin = listOf("bù", "jiě", "cáng", "zōng", "jì"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs27/2_r",
                hintAudio = "classics/hints/h067"
            ),
            ClassicLine(
                text = "浮萍一道开",
                pinyin = listOf("fú", "píng", "yí", "dào", "kāi"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs27/3_r",
                hintAudio = "classics/hints/h068"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "一个小娃娃，双手撑着一只小船。",
                audio = "classics/qjs27/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "他偷偷采了白莲蓬，正在往回划。",
                audio = "classics/qjs27/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "他还不懂得要把痕迹藏起来，",
                audio = "classics/qjs27/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "水面的浮萍，被小船划开了一道长长的口子。",
                audio = "classics/qjs27/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 18,
            id = "qjs29",
            category = ClassicCategory.POEM,
            title = "梅花",
            author = "苏轼",
            dynasty = "宋",
            lines = listOf(
            ClassicLine(
                text = "墙角数枝梅",
                pinyin = listOf("qiáng", "jiǎo", "shù", "zhī", "méi"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs29/0_r",
                hintAudio = "classics/hints/h069"
            ),
            ClassicLine(
                text = "凌寒独自开",
                pinyin = listOf("líng", "hán", "dú", "zì", "kāi"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs29/1_r",
                hintAudio = "classics/hints/h070"
            ),
            ClassicLine(
                text = "遥知不是雪",
                pinyin = listOf("yáo", "zhī", "bù", "shì", "xuě"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs29/2_r",
                hintAudio = "classics/hints/h071"
            ),
            ClassicLine(
                text = "为有暗香来",
                pinyin = listOf("wèi", "yǒu", "àn", "xiāng", "lái"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs29/3_r",
                hintAudio = "classics/hints/h072"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "在墙角边，伸出来好几枝梅花。",
                audio = "classics/qjs29/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "冒着严寒，梅花自己悄悄地开了花。",
                audio = "classics/qjs29/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "远远看去白白的一片，还以为是雪呢，",
                audio = "classics/qjs29/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "可是有一股淡淡的清香飘过来，才知道是梅花。",
                audio = "classics/qjs29/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 19,
            id = "qjs09",
            category = ClassicCategory.POEM,
            title = "山行",
            author = "杜牧",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "远上寒山石径斜",
                pinyin = listOf("yuǎn", "shàng", "hán", "shān", "shí", "jìng", "xié"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs09/0_r",
                hintAudio = "classics/hints/h073"
            ),
            ClassicLine(
                text = "白云生处有人家",
                pinyin = listOf("bái", "yún", "shēng", "chù", "yǒu", "rén", "jiā"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs09/1_r",
                hintAudio = "classics/hints/h074"
            ),
            ClassicLine(
                text = "停车坐爱枫林晚",
                pinyin = listOf("tíng", "chē", "zuò", "ài", "fēng", "lín", "wǎn"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs09/2_r",
                hintAudio = "classics/hints/h075"
            ),
            ClassicLine(
                text = "霜叶红于二月花",
                pinyin = listOf("shuāng", "yè", "hóng", "yú", "èr", "yuè", "huā"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs09/3_r",
                hintAudio = "classics/hints/h076"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "沿着弯曲的石子小路，远远登上寒冷的山。",
                audio = "classics/qjs09/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "白云升起的地方，隐隐约约有几户人家。",
                audio = "classics/qjs09/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "我停下马车，只因太爱这傍晚的枫林。",
                audio = "classics/qjs09/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "经霜的枫叶，比二月的春花还要红。",
                audio = "classics/qjs09/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 20,
            id = "qjs17",
            category = ClassicCategory.POEM,
            title = "早发白帝城",
            author = "李白",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "朝辞白帝彩云间",
                pinyin = listOf("zhāo", "cí", "bái", "dì", "cǎi", "yún", "jiān"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs17/0_r",
                hintAudio = "classics/hints/h077"
            ),
            ClassicLine(
                text = "千里江陵一日还",
                pinyin = listOf("qiān", "lǐ", "jiāng", "líng", "yí", "rì", "huán"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs17/1_r",
                hintAudio = "classics/hints/h078"
            ),
            ClassicLine(
                text = "两岸猿声啼不住",
                pinyin = listOf("liǎng", "àn", "yuán", "shēng", "tí", "bù", "zhù"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs17/2_r",
                hintAudio = "classics/hints/h079"
            ),
            ClassicLine(
                text = "轻舟已过万重山",
                pinyin = listOf("qīng", "zhōu", "yǐ", "guò", "wàn", "chóng", "shān"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs17/3_r",
                hintAudio = "classics/hints/h080"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "早晨，我告别了白帝城，那里有满天的彩云。",
                audio = "classics/qjs17/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "一千里外的江陵，只要一天就能回到。",
                audio = "classics/qjs17/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "长江两岸的猿猴，叫声一声接一声停不下来。",
                audio = "classics/qjs17/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "小船轻快，已经穿过了一座又一座的山。",
                audio = "classics/qjs17/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 21,
            id = "qjs16",
            category = ClassicCategory.POEM,
            title = "望庐山瀑布",
            author = "李白",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "日照香炉生紫烟",
                pinyin = listOf("rì", "zhào", "xiāng", "lú", "shēng", "zǐ", "yān"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs16/0_r",
                hintAudio = "classics/hints/h081"
            ),
            ClassicLine(
                text = "遥看瀑布挂前川",
                pinyin = listOf("yáo", "kàn", "pù", "bù", "guà", "qián", "chuān"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs16/1_r",
                hintAudio = "classics/hints/h082"
            ),
            ClassicLine(
                text = "飞流直下三千尺",
                pinyin = listOf("fēi", "liú", "zhí", "xià", "sān", "qiān", "chǐ"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs16/2_r",
                hintAudio = "classics/hints/h083"
            ),
            ClassicLine(
                text = "疑是银河落九天",
                pinyin = listOf("yí", "shì", "yín", "hé", "luò", "jiǔ", "tiān"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs16/3_r",
                hintAudio = "classics/hints/h002"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "太阳照在庐山的香炉峰上，升起了一缕紫色的云烟。",
                audio = "classics/qjs16/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "从远处看，瀑布像一条长长的白河挂在山前。",
                audio = "classics/qjs16/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "瀑布飞流直下，足有三千尺那么长。",
                audio = "classics/qjs16/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "让人怀疑是天上的银河，从九重天落了下来。",
                audio = "classics/qjs16/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 22,
            id = "qjs02",
            category = ClassicCategory.POEM,
            title = "绝句",
            author = "杜甫",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "两个黄鹂鸣翠柳",
                pinyin = listOf("liǎng", "gè", "huáng", "lí", "míng", "cuì", "liǔ"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs02/0_r",
                hintAudio = "classics/hints/h084"
            ),
            ClassicLine(
                text = "一行白鹭上青天",
                pinyin = listOf("yì", "háng", "bái", "lù", "shàng", "qīng", "tiān"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs02/1_r",
                hintAudio = "classics/hints/h085"
            ),
            ClassicLine(
                text = "窗含西岭千秋雪",
                pinyin = listOf("chuāng", "hán", "xī", "lǐng", "qiān", "qiū", "xuě"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs02/2_r",
                hintAudio = "classics/hints/h086"
            ),
            ClassicLine(
                text = "门泊东吴万里船",
                pinyin = listOf("mén", "bó", "dōng", "wú", "wàn", "lǐ", "chuán"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs02/3_r",
                hintAudio = "classics/hints/h087"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "两个黄鹂在翠绿的柳树上鸣叫。",
                audio = "classics/qjs02/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "一行白鹭飞上了蓝天。",
                audio = "classics/qjs02/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "窗外是西岭千年不化的积雪。",
                audio = "classics/qjs02/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "门口停泊着开往东吴的万里船。",
                audio = "classics/qjs02/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 23,
            id = "qjs10",
            category = ClassicCategory.POEM,
            title = "枫桥夜泊",
            author = "张继",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "月落乌啼霜满天",
                pinyin = listOf("yuè", "luò", "wū", "tí", "shuāng", "mǎn", "tiān"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs10/0_r",
                hintAudio = "classics/hints/h088"
            ),
            ClassicLine(
                text = "江枫渔火对愁眠",
                pinyin = listOf("jiāng", "fēng", "yú", "huǒ", "duì", "chóu", "mián"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs10/1_r",
                hintAudio = "classics/hints/h089"
            ),
            ClassicLine(
                text = "姑苏城外寒山寺",
                pinyin = listOf("gū", "sū", "chéng", "wài", "hán", "shān", "sì"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs10/2_r",
                hintAudio = "classics/hints/h090"
            ),
            ClassicLine(
                text = "夜半钟声到客船",
                pinyin = listOf("yè", "bàn", "zhōng", "shēng", "dào", "kè", "chuán"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs10/3_r",
                hintAudio = "classics/hints/h091"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "月亮落下去了，乌鸦在啼叫，满天都是寒霜。",
                audio = "classics/qjs10/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "江边的枫树，渔船上的灯火，伴着我满怀愁绪入睡。",
                audio = "classics/qjs10/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "苏州城外有一座寒山寺。",
                audio = "classics/qjs10/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "半夜时，寒山寺的钟声悠悠传到我的客船。",
                audio = "classics/qjs10/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 24,
            id = "qjs06",
            category = ClassicCategory.POEM,
            title = "九月九日忆山东兄弟",
            author = "王维",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "独在异乡为异客",
                pinyin = listOf("dú", "zài", "yì", "xiāng", "wéi", "yì", "kè"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs06/0_r",
                hintAudio = "classics/hints/h092"
            ),
            ClassicLine(
                text = "每逢佳节倍思亲",
                pinyin = listOf("měi", "féng", "jiā", "jié", "bèi", "sī", "qīn"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs06/1_r",
                hintAudio = "classics/hints/h093"
            ),
            ClassicLine(
                text = "遥知兄弟登高处",
                pinyin = listOf("yáo", "zhī", "xiōng", "dì", "dēng", "gāo", "chù"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs06/2_r",
                hintAudio = "classics/hints/h071"
            ),
            ClassicLine(
                text = "遍插茱萸少一人",
                pinyin = listOf("biàn", "chā", "zhū", "yú", "shǎo", "yī", "rén"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs06/3_r",
                hintAudio = "classics/hints/h094"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "一个人独自漂泊他乡，做个外乡的客人。",
                audio = "classics/qjs06/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "每逢节日，更加思念家乡的亲人。",
                audio = "classics/qjs06/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "我远远知道兄弟们今天都在登高。",
                audio = "classics/qjs06/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "他们头上都插着茱萸，却少了我一个人。",
                audio = "classics/qjs06/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 25,
            id = "gs05",
            category = ClassicCategory.POEM,
            title = "望天门山",
            author = "李白",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "天门中断楚江开",
                pinyin = listOf("tiān", "mén", "zhōng", "duàn", "chǔ", "jiāng", "kāi"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/gs05/0_r",
                hintAudio = "classics/hints/h095"
            ),
            ClassicLine(
                text = "碧水东流至此回",
                pinyin = listOf("bì", "shuǐ", "dōng", "liú", "zhì", "cǐ", "huí"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/gs05/1_r",
                hintAudio = "classics/hints/h096"
            ),
            ClassicLine(
                text = "两岸青山相对出",
                pinyin = listOf("liǎng", "àn", "qīng", "shān", "xiāng", "duì", "chū"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/gs05/2_r",
                hintAudio = "classics/hints/h079"
            ),
            ClassicLine(
                text = "孤帆一片日边来",
                pinyin = listOf("gū", "fān", "yī", "piàn", "rì", "biān", "lái"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/gs05/3_r",
                hintAudio = "classics/hints/h097"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "天门山从中间断开，长江水浩浩荡荡，从中间奔了过去。",
                audio = "classics/gs05/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "碧绿的江水向东流，到这里转了个弯，打起了小旋涡。",
                audio = "classics/gs05/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "两岸的青山，面对面地站着，越看越清楚。",
                audio = "classics/gs05/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "远远的，一只小白帆，从太阳那边慢慢驶过来。",
                audio = "classics/gs05/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 26,
            id = "jr09",
            category = ClassicCategory.POEM,
            title = "元日",
            author = "王安石",
            dynasty = "宋",
            lines = listOf(
            ClassicLine(
                text = "爆竹声中一岁除",
                pinyin = listOf("bào", "zhú", "shēng", "zhōng", "yī", "suì", "chú"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/jr09/0_r",
                hintAudio = "classics/hints/h098"
            ),
            ClassicLine(
                text = "春风送暖入屠苏",
                pinyin = listOf("chūn", "fēng", "sòng", "nuǎn", "rù", "tú", "sū"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/jr09/1_r",
                hintAudio = "classics/hints/h099"
            ),
            ClassicLine(
                text = "千门万户曈曈日",
                pinyin = listOf("qiān", "mén", "wàn", "hù", "tóng", "tóng", "rì"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/jr09/2_r",
                hintAudio = "classics/hints/h100"
            ),
            ClassicLine(
                text = "总把新桃换旧符",
                pinyin = listOf("zǒng", "bǎ", "xīn", "táo", "huàn", "jiù", "fú"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/jr09/3_r",
                hintAudio = "classics/hints/h101"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "在噼里啪啦的爆竹声里，旧的一年过去了。",
                audio = "classics/jr09/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "春风把暖意送进来，人们喝着屠苏酒。",
                audio = "classics/jr09/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "千家万户都被初升的太阳照得亮堂堂。",
                audio = "classics/jr09/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "每家每户都把旧的桃符换成新的。",
                audio = "classics/jr09/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 27,
            id = "qjs28",
            category = ClassicCategory.POEM,
            title = "小儿垂钓",
            author = "胡令能",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "蓬头稚子学垂纶",
                pinyin = listOf("péng", "tóu", "zhì", "zǐ", "xué", "chuí", "lún"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs28/0_r",
                hintAudio = "classics/hints/h102"
            ),
            ClassicLine(
                text = "侧坐莓苔草映身",
                pinyin = listOf("cè", "zuò", "méi", "tái", "cǎo", "yìng", "shēn"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs28/1_r",
                hintAudio = "classics/hints/h103"
            ),
            ClassicLine(
                text = "路人借问遥招手",
                pinyin = listOf("lù", "rén", "jiè", "wèn", "yáo", "zhāo", "shǒu"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs28/2_r",
                hintAudio = "classics/hints/h104"
            ),
            ClassicLine(
                text = "怕得鱼惊不应人",
                pinyin = listOf("pà", "dé", "yú", "jīng", "bù", "yìng", "rén"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs28/3_r",
                hintAudio = "classics/hints/h105"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "一个头发蓬乱的小孩，正在学着钓鱼。",
                audio = "classics/qjs28/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "他侧着身子坐在长满青苔的石头边，青草遮住了身子。",
                audio = "classics/qjs28/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "有过路人想问路，他远远地摆摆手，",
                audio = "classics/qjs28/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "生怕惊跑了鱼儿，一点声音也不敢答应人。",
                audio = "classics/qjs28/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 28,
            id = "qjs26",
            category = ClassicCategory.POEM,
            title = "村晚",
            author = "雷震",
            dynasty = "宋",
            lines = listOf(
            ClassicLine(
                text = "草满池塘水满陂",
                pinyin = listOf("cǎo", "mǎn", "chí", "táng", "shuǐ", "mǎn", "bēi"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs26/0_r",
                hintAudio = "classics/hints/h106"
            ),
            ClassicLine(
                text = "山衔落日浸寒漪",
                pinyin = listOf("shān", "xián", "luò", "rì", "jìn", "hán", "yī"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs26/1_r",
                hintAudio = "classics/hints/h107"
            ),
            ClassicLine(
                text = "牧童归去横牛背",
                pinyin = listOf("mù", "tóng", "guī", "qù", "héng", "niú", "bèi"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs26/2_r",
                hintAudio = "classics/hints/h017"
            ),
            ClassicLine(
                text = "短笛无腔信口吹",
                pinyin = listOf("duǎn", "dí", "wú", "qiāng", "xìn", "kǒu", "chuī"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs26/3_r",
                hintAudio = "classics/hints/h108"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "青草长满了池塘，池子里的水涨得满满的。",
                audio = "classics/qjs26/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "远山像含着落日一样，落日的影子浸在水波里。",
                audio = "classics/qjs26/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "放牛的小朋友回家了，横着坐在牛背上。",
                audio = "classics/qjs26/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "手里拿着短笛，随口吹着不成调的曲子。",
                audio = "classics/qjs26/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 29,
            id = "qjs24",
            category = ClassicCategory.POEM,
            title = "题西林壁",
            author = "苏轼",
            dynasty = "宋",
            lines = listOf(
            ClassicLine(
                text = "横看成岭侧成峰",
                pinyin = listOf("héng", "kàn", "chéng", "lǐng", "cè", "chéng", "fēng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs24/0_r",
                hintAudio = "classics/hints/h109"
            ),
            ClassicLine(
                text = "远近高低各不同",
                pinyin = listOf("yuǎn", "jìn", "gāo", "dī", "gè", "bù", "tóng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs24/1_r",
                hintAudio = "classics/hints/h110"
            ),
            ClassicLine(
                text = "不识庐山真面目",
                pinyin = listOf("bù", "shí", "lú", "shān", "zhēn", "miàn", "mù"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs24/2_r",
                hintAudio = "classics/hints/h111"
            ),
            ClassicLine(
                text = "只缘身在此山中",
                pinyin = listOf("zhǐ", "yuán", "shēn", "zài", "cǐ", "shān", "zhōng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs24/3_r",
                hintAudio = "classics/hints/h112"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "横着看，庐山是一道道山岭；侧着看，又变成一座座山峰。",
                audio = "classics/qjs24/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "站得远、站得近、站得高、站得低，看到的样子都不一样。",
                audio = "classics/qjs24/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "看不清庐山真正的样子，",
                audio = "classics/qjs24/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "只因为我们自己也站在这座山里面呀。",
                audio = "classics/qjs24/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 30,
            id = "qjs05",
            category = ClassicCategory.POEM,
            title = "饮湖上初晴后雨",
            author = "苏轼",
            dynasty = "宋",
            lines = listOf(
            ClassicLine(
                text = "水光潋滟晴方好",
                pinyin = listOf("shuǐ", "guāng", "liàn", "yàn", "qíng", "fāng", "hǎo"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs05/0_r",
                hintAudio = "classics/hints/h113"
            ),
            ClassicLine(
                text = "山色空蒙雨亦奇",
                pinyin = listOf("shān", "sè", "kōng", "méng", "yǔ", "yì", "qí"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs05/1_r",
                hintAudio = "classics/hints/h114"
            ),
            ClassicLine(
                text = "欲把西湖比西子",
                pinyin = listOf("yù", "bǎ", "xī", "hú", "bǐ", "xī", "zǐ"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs05/2_r",
                hintAudio = "classics/hints/h115"
            ),
            ClassicLine(
                text = "淡妆浓抹总相宜",
                pinyin = listOf("dàn", "zhuāng", "nóng", "mǒ", "zǒng", "xiāng", "yí"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs05/3_r",
                hintAudio = "classics/hints/h116"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "晴天，西湖水波荡漾真美。",
                audio = "classics/qjs05/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "雨天，山色朦胧也很神奇。",
                audio = "classics/qjs05/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "想把西湖比作美人西施。",
                audio = "classics/qjs05/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "淡妆浓抹都恰到好处。",
                audio = "classics/qjs05/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 31,
            id = "qjs42",
            category = ClassicCategory.POEM,
            title = "草（节选）",
            author = "白居易",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "离离原上草",
                pinyin = listOf("lí", "lí", "yuán", "shàng", "cǎo"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs42/0_r",
                hintAudio = "classics/hints/h117"
            ),
            ClassicLine(
                text = "一岁一枯荣",
                pinyin = listOf("yī", "suì", "yī", "kū", "róng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs42/1_r",
                hintAudio = "classics/hints/h118"
            ),
            ClassicLine(
                text = "野火烧不尽",
                pinyin = listOf("yě", "huǒ", "shāo", "bù", "jìn"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/qjs42/2_r",
                hintAudio = "classics/hints/h119"
            ),
            ClassicLine(
                text = "春风吹又生",
                pinyin = listOf("chūn", "fēng", "chuī", "yòu", "shēng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/qjs42/3_r",
                hintAudio = "classics/hints/h099"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "古老的原野上，野草长得又密又茂盛，一眼望不到边。",
                audio = "classics/qjs42/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "每一年都要枯黄一回，又繁盛一回，年年就这么循环。",
                audio = "classics/qjs42/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "就算野火把这片草烧光了，也烧不完它。",
                audio = "classics/qjs42/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "春风一吹过来，它就又冒出来了。",
                audio = "classics/qjs42/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 32,
            id = "xgs0061",
            category = ClassicCategory.POEM,
            title = "相思",
            author = "王维",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "红豆生南国",
                pinyin = listOf("hóng", "dòu", "shēng", "nán", "guó"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xgs0061/0_r",
                hintAudio = "classics/hints/h120"
            ),
            ClassicLine(
                text = "春来发几枝",
                pinyin = listOf("chūn", "lái", "fā", "jǐ", "zhī"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xgs0061/1_r",
                hintAudio = "classics/hints/h121"
            ),
            ClassicLine(
                text = "愿君多采撷",
                pinyin = listOf("yuàn", "jūn", "duō", "cǎi", "xié"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xgs0061/2_r",
                hintAudio = "classics/hints/h122"
            ),
            ClassicLine(
                text = "此物最相思",
                pinyin = listOf("cǐ", "wù", "zuì", "xiāng", "sī"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xgs0061/3_r",
                hintAudio = "classics/hints/h123"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "鲜红浑圆的红豆，生长在阳光明媚的南方，春暖花开的季节，不知又生出多少？希望思念的人儿多多采集，小小红豆引人相思。 这是借咏物而寄相思的诗，是眷怀友人之作。起句因物起兴，语虽单纯，却富于想象；接着以设问寄语，意味深长地寄托情思；第三句暗示珍重友谊，表面似乎嘱人相思，背面却深寓自身相思之重；最后一语双关，既切中题意，又关合情思，妙笔生花，婉曲动人。全诗情调健美高雅，怀思饱满奔放，语言朴素无华，韵律和谐柔美。可谓绝句的上乘佳品。红豆产于",
                audio = "classics/xgs0061/g0_t",
                fromLine = 0,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 33,
            id = "xgs0103",
            category = ClassicCategory.POEM,
            title = "游子吟",
            author = "孟郊",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "慈母手中线",
                pinyin = listOf("cí", "mǔ", "shǒu", "zhōng", "xiàn"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xgs0103/0_r",
                hintAudio = "classics/hints/h124"
            ),
            ClassicLine(
                text = "游子身上衣",
                pinyin = listOf("yóu", "zi", "shēn", "shàng", "yī"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xgs0103/1_r",
                hintAudio = "classics/hints/h125"
            ),
            ClassicLine(
                text = "临行密密缝",
                pinyin = listOf("lín", "xíng", "mì", "mì", "fèng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xgs0103/2_r",
                hintAudio = "classics/hints/h126"
            ),
            ClassicLine(
                text = "意恐迟迟归",
                pinyin = listOf("yì", "kǒng", "chí", "chí", "guī"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xgs0103/3_r",
                hintAudio = "classics/hints/h127"
            ),
            ClassicLine(
                text = "谁言寸草心",
                pinyin = listOf("shuí", "yán", "cùn", "cǎo", "xīn"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xgs0103/4_r",
                hintAudio = "classics/hints/h128"
            ),
            ClassicLine(
                text = "报得三春晖",
                pinyin = listOf("bào", "dé", "sān", "chūn", "huī"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xgs0103/5_r",
                hintAudio = "classics/hints/h129"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "慈母用手中的针线，为远行的儿子赶制身上的衣衫。临行前一针针密密地缝缀，怕的是儿子回来得晚衣服破损。有谁敢说，子女像小草那样微弱的孝心，能够报答得了像春晖普泽的慈母恩情呢？ 孟郊的这首《游子吟》以朴素而真挚的语言，深切地表达了慈母对游子的关爱与牵挂。诗中开篇“慈母手中线，游子身上衣”，通过极为常见的场景，展现出母亲为即将远行的孩子缝制衣裳这一充满温情的画面。“临行密密缝，意恐迟迟归”，细致地描绘了母亲临行前密密缝衣的动作，以及背后那份担忧孩子迟迟不归的心情，尽显母亲的慈爱与不舍。最后两句“",
                audio = "classics/xgs0103/g0_t",
                fromLine = 0,
                toLine = 5
            )
            )
        ),
        ClassicLesson(
            n = 34,
            id = "xgs0015",
            category = ClassicCategory.POEM,
            title = "回乡偶书",
            author = "贺知章",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "少小离家老大回",
                pinyin = listOf("shào", "xiǎo", "lí", "jiā", "lǎo", "dà", "huí"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xgs0015/0_r",
                hintAudio = "classics/hints/h130"
            ),
            ClassicLine(
                text = "乡音无改鬓毛衰",
                pinyin = listOf("xiāng", "yīn", "wú", "gǎi", "bìn", "máo", "shuāi"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xgs0015/1_r",
                hintAudio = "classics/hints/h131"
            ),
            ClassicLine(
                text = "儿童相见不相识",
                pinyin = listOf("ér", "tóng", "xiāng", "jiàn", "bù", "xiāng", "shí"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xgs0015/2_r",
                hintAudio = "classics/hints/h027"
            ),
            ClassicLine(
                text = "笑问客从何处来",
                pinyin = listOf("xiào", "wèn", "kè", "cóng", "hé", "chù", "lái"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xgs0015/3_r",
                hintAudio = "classics/hints/h132"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "年少的时候离开家乡，年老的时候才回来。家乡的口音没有改变，但是两鬓的头发已经斑白稀疏了。小孩子看见我，都不认识，还笑着问我是从哪里来的客人。 贺知章的这首《回乡偶书》，以朴素而真挚的笔触，道尽了久别回乡的复杂情感。诗中开篇“少小离家老大回”，短短七字，概括了诗人漫长的离乡岁月，一个“老大回”凸显出时光的沧桑流转。尽管“乡音无改”，然而“鬓毛衰”却无情地昭示着年华的逝去。“儿童相见不相识，笑问客从何处来”，更是极具画面感和感染力，孩子们天真的询问，与诗人的感慨",
                audio = "classics/xgs0015/g0_t",
                fromLine = 0,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 35,
            id = "ygs0002",
            category = ClassicCategory.POEM,
            title = "清明",
            author = "杜牧",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "清明时节雨纷纷",
                pinyin = listOf("qīng", "míng", "shí", "jié", "yǔ", "fēn", "fēn"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/ygs0002/0_r",
                hintAudio = "classics/hints/h133"
            ),
            ClassicLine(
                text = "路上行人欲断魂",
                pinyin = listOf("lù", "shàng", "xíng", "rén", "yù", "duàn", "hún"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/ygs0002/1_r",
                hintAudio = "classics/hints/h134"
            ),
            ClassicLine(
                text = "借问酒家何处有",
                pinyin = listOf("jiè", "wèn", "jiǔ", "jiā", "hé", "chù", "yǒu"),
                midPunctAfter = 0,
                punct = "？",
                readAudio = "classics/ygs0002/2_r",
                hintAudio = "classics/hints/h135"
            ),
            ClassicLine(
                text = "牧童遥指杏花村",
                pinyin = listOf("mù", "tóng", "yáo", "zhǐ", "xìng", "huā", "cūn"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/ygs0002/3_r",
                hintAudio = "classics/hints/h017"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "清明节的时候，雨丝细细密密地下个不停，路上赶路的人心里有点难过，像丢了魂一样。有人问：哪里有卖酒的小店呀？放牛的小哥哥远远地指着前面开满杏花的小村庄。整首诗像一幅水墨画，雨丝、行人、牧童、杏花村连成一片，最妙的是‘牧童遥指杏花村’，手指一指，春天就跟着出来了！",
                audio = "classics/ygs0002/g0_t",
                fromLine = 0,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 36,
            id = "ygs0017",
            category = ClassicCategory.POEM,
            title = "赠汪伦",
            author = "李白",
            dynasty = "唐",
            lines = listOf(
            ClassicLine(
                text = "李白乘舟将欲行",
                pinyin = listOf("lǐ", "bái", "chéng", "zhōu", "jiāng", "yù", "xíng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/ygs0017/0_r",
                hintAudio = "classics/hints/h136"
            ),
            ClassicLine(
                text = "忽闻岸上踏歌声",
                pinyin = listOf("hū", "wén", "àn", "shàng", "tà", "gē", "shēng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/ygs0017/1_r",
                hintAudio = "classics/hints/h137"
            ),
            ClassicLine(
                text = "桃花潭水深千尺",
                pinyin = listOf("táo", "huā", "tán", "shuǐ", "shēn", "qiān", "chǐ"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/ygs0017/2_r",
                hintAudio = "classics/hints/h138"
            ),
            ClassicLine(
                text = "不及汪伦送我情",
                pinyin = listOf("bù", "jí", "wāng", "lún", "sòng", "wǒ", "qíng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/ygs0017/3_r",
                hintAudio = "classics/hints/h139"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "李白坐上小船正要出发，忽然听见岸上传来汪伦一边用脚打拍子一边唱歌的声音。桃花潭的水啊，深得有上千尺那么深，可它也比不上汪伦送我时那浓浓的友情！整首诗像一幅会动的画：小船、歌声、潭水、好朋友挥手告别；最打动人的就是最后那句，把看不见的友情比作看得见的潭水，还说情比水更深，真聪明又真暖心！",
                audio = "classics/ygs0017/g0_t",
                fromLine = 0,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 37,
            id = "ygs0169",
            category = ClassicCategory.POEM,
            title = "山村咏怀",
            author = "邵雍",
            dynasty = "宋",
            lines = listOf(
            ClassicLine(
                text = "一去二三里",
                pinyin = listOf("yī", "qù", "èr", "sān", "lǐ"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/ygs0169/0_r",
                hintAudio = "classics/hints/h140"
            ),
            ClassicLine(
                text = "烟村四五家",
                pinyin = listOf("yān", "cūn", "sì", "wǔ", "jiā"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/ygs0169/1_r",
                hintAudio = "classics/hints/h141"
            ),
            ClassicLine(
                text = "亭台六七座",
                pinyin = listOf("tíng", "tái", "liù", "qī", "zuò"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/ygs0169/2_r",
                hintAudio = "classics/hints/h142"
            ),
            ClassicLine(
                text = "八九十枝花",
                pinyin = listOf("bā", "jiǔ", "shí", "zhī", "huā"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/ygs0169/3_r",
                hintAudio = "classics/hints/h143"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "我走着走着，走了二三里路，看见炊烟袅袅的小村庄，住着四五户人家；路边有六七座小亭子和小台子，还有八九十朵盛开的小花。整首诗像一幅清清亮亮的春日散步画，数着数就走进了春天里；最妙的是把数字从一到十全串起来，像念儿歌一样又好玩又记得牢！",
                audio = "classics/ygs0169/g0_t",
                fromLine = 0,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 38,
            id = "gs04",
            category = ClassicCategory.POEM,
            title = "晓出净慈寺送林子方",
            author = "杨万里",
            dynasty = "宋",
            lines = listOf(
            ClassicLine(
                text = "毕竟西湖六月中",
                pinyin = listOf("bì", "jìng", "xī", "hú", "liù", "yuè", "zhōng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/gs04/0_r",
                hintAudio = "classics/hints/h144"
            ),
            ClassicLine(
                text = "风光不与四时同",
                pinyin = listOf("fēng", "guāng", "bù", "yǔ", "sì", "shí", "tóng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/gs04/1_r",
                hintAudio = "classics/hints/h145"
            ),
            ClassicLine(
                text = "接天莲叶无穷碧",
                pinyin = listOf("jiē", "tiān", "lián", "yè", "wú", "qióng", "bì"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/gs04/2_r",
                hintAudio = "classics/hints/h146"
            ),
            ClassicLine(
                text = "映日荷花别样红",
                pinyin = listOf("yìng", "rì", "hé", "huā", "bié", "yàng", "hóng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/gs04/3_r",
                hintAudio = "classics/hints/h147"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "六月里的西湖，到底和别的季节不一样。",
                audio = "classics/gs04/0_t",
                fromLine = 0,
                toLine = 0
            ),
            ClassicExplain(
                text = "这里的风景，跟春夏秋冬其他时候都不同。",
                audio = "classics/gs04/1_t",
                fromLine = 1,
                toLine = 1
            ),
            ClassicExplain(
                text = "莲叶一大片一大片，一直铺到天边，绿得望不到头。",
                audio = "classics/gs04/2_t",
                fromLine = 2,
                toLine = 2
            ),
            ClassicExplain(
                text = "太阳一照，荷花开得格外红，格外好看。",
                audio = "classics/gs04/3_t",
                fromLine = 3,
                toLine = 3
            )
            )
        )
    )

    val mengxue: List<ClassicLesson> = listOf(
        ClassicLesson(
            n = 39,
            id = "szj01_1",
            category = ClassicCategory.MENGXUE,
            title = "三字经·教育之要（一）",
            author = "佚名",
            dynasty = "宋",
            lines = listOf(
            ClassicLine(
                text = "人之初性本善",
                pinyin = listOf("rén", "zhī", "chū", "xìng", "běn", "shàn"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj01/0_r",
                hintAudio = "classics/hints/h148"
            ),
            ClassicLine(
                text = "性相近习相远",
                pinyin = listOf("xìng", "xiāng", "jìn", "xí", "xiāng", "yuǎn"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj01/1_r",
                hintAudio = "classics/hints/h149"
            ),
            ClassicLine(
                text = "苟不教性乃迁",
                pinyin = listOf("gǒu", "bù", "jiào", "xìng", "nǎi", "qiān"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj01/2_r",
                hintAudio = "classics/hints/h150"
            ),
            ClassicLine(
                text = "教之道贵以专",
                pinyin = listOf("jiào", "zhī", "dào", "guì", "yǐ", "zhuān"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj01/3_r",
                hintAudio = "classics/hints/h151"
            ),
            ClassicLine(
                text = "昔孟母择邻处",
                pinyin = listOf("xī", "mèng", "mǔ", "zé", "lín", "chǔ"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj01/4_r",
                hintAudio = "classics/hints/h152"
            ),
            ClassicLine(
                text = "子不学断机杼",
                pinyin = listOf("zǐ", "bù", "xué", "duàn", "jī", "zhù"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj01/5_r",
                hintAudio = "classics/hints/h153"
            ),
            ClassicLine(
                text = "窦燕山有义方",
                pinyin = listOf("dòu", "yān", "shān", "yǒu", "yì", "fāng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj01/6_r",
                hintAudio = "classics/hints/h154"
            ),
            ClassicLine(
                text = "教五子名俱扬",
                pinyin = listOf("jiào", "wǔ", "zǐ", "míng", "jù", "yáng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj01/7_r",
                hintAudio = "classics/hints/h155"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "人刚出生的时候 本性都是善良的",
                audio = "classics/szj01/g0_t",
                fromLine = 0,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 40,
            id = "szj01_2",
            category = ClassicCategory.MENGXUE,
            title = "三字经·教育之要（二）",
            author = "佚名",
            dynasty = "宋",
            lines = listOf(
            ClassicLine(
                text = "养不教父之过",
                pinyin = listOf("yǎng", "bù", "jiào", "fù", "zhī", "guò"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj01/8_r",
                hintAudio = "classics/hints/h156"
            ),
            ClassicLine(
                text = "教不严师之惰",
                pinyin = listOf("jiào", "bù", "yán", "shī", "zhī", "duò"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj01/9_r",
                hintAudio = "classics/hints/h157"
            ),
            ClassicLine(
                text = "子不学非所宜",
                pinyin = listOf("zǐ", "bù", "xué", "fēi", "suǒ", "yí"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj01/10_r",
                hintAudio = "classics/hints/h153"
            ),
            ClassicLine(
                text = "幼不学老何为",
                pinyin = listOf("yòu", "bù", "xué", "lǎo", "hé", "wéi"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj01/11_r",
                hintAudio = "classics/hints/h158"
            ),
            ClassicLine(
                text = "玉不琢不成器",
                pinyin = listOf("yù", "bù", "zhuó", "bù", "chéng", "qì"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj01/12_r",
                hintAudio = "classics/hints/h159"
            ),
            ClassicLine(
                text = "人不学不知义",
                pinyin = listOf("rén", "bù", "xué", "bù", "zhī", "yì"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj01/13_r",
                hintAudio = "classics/hints/h160"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "人刚出生的时候 本性都是善良的",
                audio = "classics/szj01/g0_t",
                fromLine = 0,
                toLine = 5
            )
            )
        ),
        ClassicLesson(
            n = 41,
            id = "szj02",
            category = ClassicCategory.MENGXUE,
            title = "三字经·礼仪孝悌",
            author = "佚名",
            dynasty = "宋",
            lines = listOf(
            ClassicLine(
                text = "为人子方少时",
                pinyin = listOf("wéi", "rén", "zǐ", "fāng", "shào", "shí"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj02/0_r",
                hintAudio = "classics/hints/h161"
            ),
            ClassicLine(
                text = "亲师友习礼仪",
                pinyin = listOf("qīn", "shī", "yǒu", "xí", "lǐ", "yí"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj02/1_r",
                hintAudio = "classics/hints/h162"
            ),
            ClassicLine(
                text = "香九龄能温席",
                pinyin = listOf("xiāng", "jiǔ", "líng", "néng", "wēn", "xí"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj02/2_r",
                hintAudio = "classics/hints/h163"
            ),
            ClassicLine(
                text = "孝于亲所当执",
                pinyin = listOf("xiào", "yú", "qīn", "suǒ", "dāng", "zhí"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj02/3_r",
                hintAudio = "classics/hints/h164"
            ),
            ClassicLine(
                text = "融四岁能让梨",
                pinyin = listOf("róng", "sì", "suì", "néng", "ràng", "lí"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj02/4_r",
                hintAudio = "classics/hints/h165"
            ),
            ClassicLine(
                text = "弟于长宜先知",
                pinyin = listOf("tì", "yú", "zhǎng", "yí", "xiān", "zhī"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/szj02/5_r",
                hintAudio = "classics/hints/h166"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "做人家的小孩 在年纪小的时候",
                audio = "classics/szj02/g0_t",
                fromLine = 0,
                toLine = 5
            )
            )
        ),
        ClassicLesson(
            n = 42,
            id = "dzg01",
            category = ClassicCategory.MENGXUE,
            title = "弟子规·总叙",
            author = "李毓秀",
            dynasty = "清",
            lines = listOf(
            ClassicLine(
                text = "弟子规圣人训",
                pinyin = listOf("dì", "zǐ", "guī", "shèng", "rén", "xùn"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg01/0_r",
                hintAudio = "classics/hints/h167"
            ),
            ClassicLine(
                text = "首孝悌次谨信",
                pinyin = listOf("shǒu", "xiào", "tì", "cì", "jǐn", "xìn"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg01/1_r",
                hintAudio = "classics/hints/h168"
            ),
            ClassicLine(
                text = "泛爱众而亲仁",
                pinyin = listOf("fàn", "ài", "zhòng", "ér", "qīn", "rén"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg01/2_r",
                hintAudio = "classics/hints/h169"
            ),
            ClassicLine(
                text = "有余力则学文",
                pinyin = listOf("yǒu", "yú", "lì", "zé", "xué", "wén"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg01/3_r",
                hintAudio = "classics/hints/h170"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "这本书叫《弟子规》，讲的是圣人留下的规矩",
                audio = "classics/dzg01/g0_t",
                fromLine = 0,
                toLine = 3
            )
            )
        ),
        ClassicLesson(
            n = 43,
            id = "dzg02_1",
            category = ClassicCategory.MENGXUE,
            title = "弟子规·入则孝（一）",
            author = "李毓秀",
            dynasty = "清",
            lines = listOf(
            ClassicLine(
                text = "父母呼应勿缓",
                pinyin = listOf("fù", "mǔ", "hū", "yīng", "wù", "huǎn"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/0_r",
                hintAudio = "classics/hints/h171"
            ),
            ClassicLine(
                text = "父母命行勿懒",
                pinyin = listOf("fù", "mǔ", "mìng", "xíng", "wù", "lǎn"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/1_r",
                hintAudio = "classics/hints/h171"
            ),
            ClassicLine(
                text = "父母教须敬听",
                pinyin = listOf("fù", "mǔ", "jiào", "xū", "jìng", "tīng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/2_r",
                hintAudio = "classics/hints/h171"
            ),
            ClassicLine(
                text = "父母责须顺承",
                pinyin = listOf("fù", "mǔ", "zé", "xū", "shùn", "chéng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/3_r",
                hintAudio = "classics/hints/h171"
            ),
            ClassicLine(
                text = "冬则温夏则凊",
                pinyin = listOf("dōng", "zé", "wēn", "xià", "zé", "qìng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/4_r",
                hintAudio = "classics/hints/h172"
            ),
            ClassicLine(
                text = "晨则省昏则定",
                pinyin = listOf("chén", "zé", "shěng", "hūn", "zé", "dìng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/5_r",
                hintAudio = "classics/hints/h173"
            ),
            ClassicLine(
                text = "出必告反必面",
                pinyin = listOf("chū", "bì", "gào", "fǎn", "bì", "miàn"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/6_r",
                hintAudio = "classics/hints/h174"
            ),
            ClassicLine(
                text = "居有常业无变",
                pinyin = listOf("jū", "yǒu", "cháng", "yè", "wú", "biàn"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/7_r",
                hintAudio = "classics/hints/h175"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "父母叫你，马上答应，别拖拖拉拉",
                audio = "classics/dzg02/g0_t",
                fromLine = 0,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 44,
            id = "dzg02_2",
            category = ClassicCategory.MENGXUE,
            title = "弟子规·入则孝（二）",
            author = "李毓秀",
            dynasty = "清",
            lines = listOf(
            ClassicLine(
                text = "事虽小勿擅为",
                pinyin = listOf("shì", "suī", "xiǎo", "wù", "shàn", "wéi"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/8_r",
                hintAudio = "classics/hints/h176"
            ),
            ClassicLine(
                text = "苟擅为子道亏",
                pinyin = listOf("gǒu", "shàn", "wéi", "zi", "dào", "kuī"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/9_r",
                hintAudio = "classics/hints/h177"
            ),
            ClassicLine(
                text = "物虽小勿私藏",
                pinyin = listOf("wù", "suī", "xiǎo", "wù", "sī", "cáng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/10_r",
                hintAudio = "classics/hints/h178"
            ),
            ClassicLine(
                text = "苟私藏亲心伤",
                pinyin = listOf("gǒu", "sī", "cáng", "qīn", "xīn", "shāng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/11_r",
                hintAudio = "classics/hints/h179"
            ),
            ClassicLine(
                text = "亲所好力为具",
                pinyin = listOf("qīn", "suǒ", "hào", "lì", "wéi", "jù"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/12_r",
                hintAudio = "classics/hints/h180"
            ),
            ClassicLine(
                text = "亲所恶谨为去",
                pinyin = listOf("qīn", "suǒ", "wù", "jǐn", "wéi", "qù"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/13_r",
                hintAudio = "classics/hints/h180"
            ),
            ClassicLine(
                text = "身有伤贻亲忧",
                pinyin = listOf("shēn", "yǒu", "shāng", "yí", "qīn", "yōu"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/14_r",
                hintAudio = "classics/hints/h181"
            ),
            ClassicLine(
                text = "德有伤贻亲羞",
                pinyin = listOf("dé", "yǒu", "shāng", "yí", "qīn", "xiū"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/15_r",
                hintAudio = "classics/hints/h182"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "父母叫你，马上答应，别拖拖拉拉",
                audio = "classics/dzg02/g0_t",
                fromLine = 0,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 45,
            id = "dzg02_3",
            category = ClassicCategory.MENGXUE,
            title = "弟子规·入则孝（三）",
            author = "李毓秀",
            dynasty = "清",
            lines = listOf(
            ClassicLine(
                text = "亲爱我孝何难",
                pinyin = listOf("qīn", "ài", "wǒ", "xiào", "hé", "nán"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/16_r",
                hintAudio = "classics/hints/h183"
            ),
            ClassicLine(
                text = "亲憎我孝方贤",
                pinyin = listOf("qīn", "zēng", "wǒ", "xiào", "fāng", "xián"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/17_r",
                hintAudio = "classics/hints/h184"
            ),
            ClassicLine(
                text = "亲有过谏使更",
                pinyin = listOf("qīn", "yǒu", "guò", "jiàn", "shǐ", "gèng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/18_r",
                hintAudio = "classics/hints/h185"
            ),
            ClassicLine(
                text = "怡吾色柔吾声",
                pinyin = listOf("yí", "wú", "sè", "róu", "wú", "shēng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/19_r",
                hintAudio = "classics/hints/h186"
            ),
            ClassicLine(
                text = "谏不入悦复谏",
                pinyin = listOf("jiàn", "bù", "rù", "yuè", "fù", "jiàn"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/20_r",
                hintAudio = "classics/hints/h187"
            ),
            ClassicLine(
                text = "号泣随挞无怨",
                pinyin = listOf("hào", "qì", "suí", "tà", "wú", "yuàn"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/21_r",
                hintAudio = "classics/hints/h188"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "父母叫你，马上答应，别拖拖拉拉",
                audio = "classics/dzg02/g0_t",
                fromLine = 0,
                toLine = 5
            )
            )
        ),
        ClassicLesson(
            n = 46,
            id = "dzg02_4",
            category = ClassicCategory.MENGXUE,
            title = "弟子规·入则孝（四）",
            author = "李毓秀",
            dynasty = "清",
            lines = listOf(
            ClassicLine(
                text = "亲有疾药先尝",
                pinyin = listOf("qīn", "yǒu", "jí", "yào", "xiān", "cháng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/22_r",
                hintAudio = "classics/hints/h185"
            ),
            ClassicLine(
                text = "昼夜侍不离床",
                pinyin = listOf("zhòu", "yè", "shì", "bù", "lí", "chuáng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/23_r",
                hintAudio = "classics/hints/h189"
            ),
            ClassicLine(
                text = "丧三年常悲咽",
                pinyin = listOf("sàng", "sān", "nián", "cháng", "bēi", "yè"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/24_r",
                hintAudio = "classics/hints/h190"
            ),
            ClassicLine(
                text = "居处变酒肉绝",
                pinyin = listOf("jū", "chǔ", "biàn", "jiǔ", "ròu", "jué"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/25_r",
                hintAudio = "classics/hints/h191"
            ),
            ClassicLine(
                text = "丧尽礼祭尽诚",
                pinyin = listOf("sāng", "jìn", "lǐ", "jì", "jìn", "chéng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/26_r",
                hintAudio = "classics/hints/h192"
            ),
            ClassicLine(
                text = "事死者如事生",
                pinyin = listOf("shì", "sǐ", "zhě", "rú", "shì", "shēng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg02/27_r",
                hintAudio = "classics/hints/h193"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "父母叫你，马上答应，别拖拖拉拉",
                audio = "classics/dzg02/g0_t",
                fromLine = 0,
                toLine = 5
            )
            )
        ),
        ClassicLesson(
            n = 47,
            id = "dzg03_1",
            category = ClassicCategory.MENGXUE,
            title = "弟子规·出则悌（一）",
            author = "李毓秀",
            dynasty = "清",
            lines = listOf(
            ClassicLine(
                text = "兄道友弟道恭",
                pinyin = listOf("xiōng", "dào", "yǒu", "dì", "dào", "gōng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/0_r",
                hintAudio = "classics/hints/h194"
            ),
            ClassicLine(
                text = "兄弟睦孝在中",
                pinyin = listOf("xiōng", "dì", "mù", "xiào", "zài", "zhōng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/1_r",
                hintAudio = "classics/hints/h195"
            ),
            ClassicLine(
                text = "财物轻怨何生",
                pinyin = listOf("cái", "wù", "qīng", "yuàn", "hé", "shēng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/2_r",
                hintAudio = "classics/hints/h196"
            ),
            ClassicLine(
                text = "言语忍忿自泯",
                pinyin = listOf("yán", "yǔ", "rěn", "fèn", "zì", "mǐn"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/3_r",
                hintAudio = "classics/hints/h197"
            ),
            ClassicLine(
                text = "或饮食或坐走",
                pinyin = listOf("huò", "yǐn", "shí", "huò", "zuò", "zǒu"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/4_r",
                hintAudio = "classics/hints/h198"
            ),
            ClassicLine(
                text = "长者先幼者后",
                pinyin = listOf("zhǎng", "zhě", "xiān", "yòu", "zhě", "hòu"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/5_r",
                hintAudio = "classics/hints/h199"
            ),
            ClassicLine(
                text = "长者立幼勿坐",
                pinyin = listOf("zhǎng", "zhě", "lì", "yòu", "wù", "zuò"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/6_r",
                hintAudio = "classics/hints/h199"
            ),
            ClassicLine(
                text = "长呼人即代叫",
                pinyin = listOf("zhǎng", "hū", "rén", "jí", "dài", "jiào"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/7_r",
                hintAudio = "classics/hints/h200"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "哥哥友爱弟弟，弟弟尊敬哥哥",
                audio = "classics/dzg03/g0_t",
                fromLine = 0,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 48,
            id = "dzg03_2",
            category = ClassicCategory.MENGXUE,
            title = "弟子规·出则悌（二）",
            author = "李毓秀",
            dynasty = "清",
            lines = listOf(
            ClassicLine(
                text = "人不在己即到",
                pinyin = listOf("rén", "bù", "zài", "jǐ", "jí", "dào"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/8_r",
                hintAudio = "classics/hints/h160"
            ),
            ClassicLine(
                text = "称尊长勿呼名",
                pinyin = listOf("chēng", "zūn", "zhǎng", "wù", "hū", "míng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/9_r",
                hintAudio = "classics/hints/h201"
            ),
            ClassicLine(
                text = "对尊长勿见能",
                pinyin = listOf("duì", "zūn", "zhǎng", "wù", "jiàn", "néng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/10_r",
                hintAudio = "classics/hints/h202"
            ),
            ClassicLine(
                text = "路遇长疾趋揖",
                pinyin = listOf("lù", "yù", "zhǎng", "jí", "qū", "yī"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/11_r",
                hintAudio = "classics/hints/h203"
            ),
            ClassicLine(
                text = "长无言退恭立",
                pinyin = listOf("zhǎng", "wú", "yán", "tuì", "gōng", "lì"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/12_r",
                hintAudio = "classics/hints/h204"
            ),
            ClassicLine(
                text = "骑下马乘下车",
                pinyin = listOf("qí", "xià", "mǎ", "chéng", "xià", "chē"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/13_r",
                hintAudio = "classics/hints/h205"
            ),
            ClassicLine(
                text = "过犹待百步余",
                pinyin = listOf("guò", "yóu", "dài", "bǎi", "bù", "yú"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/14_r",
                hintAudio = "classics/hints/h206"
            ),
            ClassicLine(
                text = "长者坐命乃坐",
                pinyin = listOf("zhǎng", "zhě", "zuò", "mìng", "nǎi", "zuò"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/15_r",
                hintAudio = "classics/hints/h199"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "哥哥友爱弟弟，弟弟尊敬哥哥",
                audio = "classics/dzg03/g0_t",
                fromLine = 0,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 49,
            id = "dzg03_3",
            category = ClassicCategory.MENGXUE,
            title = "弟子规·出则悌（三）",
            author = "李毓秀",
            dynasty = "清",
            lines = listOf(
            ClassicLine(
                text = "尊长前声要低",
                pinyin = listOf("zūn", "zhǎng", "qián", "shēng", "yào", "dī"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/16_r",
                hintAudio = "classics/hints/h207"
            ),
            ClassicLine(
                text = "低不闻却非宜",
                pinyin = listOf("dī", "bù", "wén", "què", "fēi", "yí"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/17_r",
                hintAudio = "classics/hints/h208"
            ),
            ClassicLine(
                text = "进必趋退必迟",
                pinyin = listOf("jìn", "bì", "qū", "tuì", "bì", "chí"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/18_r",
                hintAudio = "classics/hints/h209"
            ),
            ClassicLine(
                text = "问起对视勿移",
                pinyin = listOf("wèn", "qǐ", "duì", "shì", "wù", "yí"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/19_r",
                hintAudio = "classics/hints/h210"
            ),
            ClassicLine(
                text = "事诸父如事父",
                pinyin = listOf("shì", "zhū", "fù", "rú", "shì", "fù"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/20_r",
                hintAudio = "classics/hints/h211"
            ),
            ClassicLine(
                text = "事诸兄如事兄",
                pinyin = listOf("shì", "zhū", "xiōng", "rú", "shì", "xiōng"),
                midPunctAfter = 3,
                punct = "。",
                readAudio = "classics/dzg03/21_r",
                hintAudio = "classics/hints/h211"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "哥哥友爱弟弟，弟弟尊敬哥哥",
                audio = "classics/dzg03/g0_t",
                fromLine = 0,
                toLine = 5
            )
            )
        ),
        ClassicLesson(
            n = 50,
            id = "xey01",
            category = ClassicCategory.MENGXUE,
            title = "小儿语·第一课 沉静不慌",
            author = "吕得胜",
            dynasty = "明",
            lines = listOf(
            ClassicLine(
                text = "一切言动",
                pinyin = listOf("yī", "qiè", "yán", "dòng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey01/0_r",
                hintAudio = "classics/hints/h212"
            ),
            ClassicLine(
                text = "都要安详",
                pinyin = listOf("dōu", "yào", "ān", "xiáng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey01/1_r",
                hintAudio = "classics/hints/h213"
            ),
            ClassicLine(
                text = "十差九错",
                pinyin = listOf("shí", "chà", "jiǔ", "cuò"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey01/2_r",
                hintAudio = "classics/hints/h214"
            ),
            ClassicLine(
                text = "只为慌张",
                pinyin = listOf("zhǐ", "wèi", "huāng", "zhāng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey01/3_r",
                hintAudio = "classics/hints/h215"
            ),
            ClassicLine(
                text = "沉静立身",
                pinyin = listOf("chén", "jìng", "lì", "shēn"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey01/4_r",
                hintAudio = "classics/hints/h216"
            ),
            ClassicLine(
                text = "从容说话",
                pinyin = listOf("cóng", "róng", "shuō", "huà"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey01/5_r",
                hintAudio = "classics/hints/h217"
            ),
            ClassicLine(
                text = "先学耐烦",
                pinyin = listOf("xiān", "xué", "nài", "fán"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey01/6_r",
                hintAudio = "classics/hints/h218"
            ),
            ClassicLine(
                text = "快休使气",
                pinyin = listOf("kuài", "xiū", "shǐ", "qì"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey01/7_r",
                hintAudio = "classics/hints/h219"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "说话做事都放慢一点，稳稳当当，大家一听就觉得你靠得住。",
                audio = "classics/xey01/0_t",
                fromLine = 0,
                toLine = 1
            ),
            ClassicExplain(
                text = "十个错有九个是因为急。越急越容易错，先停三秒再动手。",
                audio = "classics/xey01/2_t",
                fromLine = 2,
                toLine = 3
            ),
            ClassicExplain(
                text = "安安静静站好，慢慢把话说清楚，不抢话，也不小声嘟囔。",
                audio = "classics/xey01/4_t",
                fromLine = 4,
                toLine = 5
            ),
            ClassicExplain(
                text = "遇到难题先学耐心，别乱发脾气；性子一急，事情更做不好。",
                audio = "classics/xey01/6_t",
                fromLine = 6,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 51,
            id = "xey02",
            category = ClassicCategory.MENGXUE,
            title = "小儿语·第二课 认错不谎",
            author = "吕得胜",
            dynasty = "明",
            lines = listOf(
            ClassicLine(
                text = "自家过失",
                pinyin = listOf("zì", "jiā", "guò", "shī"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey02/0_r",
                hintAudio = "classics/hints/h220"
            ),
            ClassicLine(
                text = "不消遮掩",
                pinyin = listOf("bù", "xiāo", "zhē", "yǎn"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey02/1_r",
                hintAudio = "classics/hints/h221"
            ),
            ClassicLine(
                text = "无心之失",
                pinyin = listOf("wú", "xīn", "zhī", "shī"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey02/2_r",
                hintAudio = "classics/hints/h222"
            ),
            ClassicLine(
                text = "说开罢手",
                pinyin = listOf("shuō", "kāi", "bà", "shǒu"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey02/3_r",
                hintAudio = "classics/hints/h223"
            ),
            ClassicLine(
                text = "宁好忍错",
                pinyin = listOf("nìng", "hǎo", "rěn", "cuò"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey02/4_r",
                hintAudio = "classics/hints/h224"
            ),
            ClassicLine(
                text = "休要说谎",
                pinyin = listOf("xiū", "yào", "shuō", "huǎng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey02/5_r",
                hintAudio = "classics/hints/h225"
            ),
            ClassicLine(
                text = "要成好人",
                pinyin = listOf("yào", "chéng", "hǎo", "rén"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey02/6_r",
                hintAudio = "classics/hints/h226"
            ),
            ClassicLine(
                text = "须寻好友",
                pinyin = listOf("xū", "xún", "hǎo", "yǒu"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey02/7_r",
                hintAudio = "classics/hints/h227"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "做错了别藏着，越遮越像有大事。坦白说出来，反而更容易被原谅。",
                audio = "classics/xey02/0_t",
                fromLine = 0,
                toLine = 1
            ),
            ClassicExplain(
                text = "不小心弄坏了东西，说清楚就好，别一个人躲着偷偷害怕。",
                audio = "classics/xey02/2_t",
                fromLine = 2,
                toLine = 3
            ),
            ClassicExplain(
                text = "宁可认错挨一句说，也别撒谎。谎一被戳穿，就没人信你了。",
                audio = "classics/xey02/4_t",
                fromLine = 4,
                toLine = 5
            ),
            ClassicExplain(
                text = "想变好，先找好朋友。染缸是酸的，酒也不会甜。",
                audio = "classics/xey02/6_t",
                fromLine = 6,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 52,
            id = "xey03",
            category = ClassicCategory.MENGXUE,
            title = "小儿语·第三课 说话有度",
            author = "吕得胜",
            dynasty = "明",
            lines = listOf(
            ClassicLine(
                text = "与人讲话",
                pinyin = listOf("yǔ", "rén", "jiǎng", "huà"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey03/0_r",
                hintAudio = "classics/hints/h228"
            ),
            ClassicLine(
                text = "看人面色",
                pinyin = listOf("kàn", "rén", "miàn", "sè"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey03/1_r",
                hintAudio = "classics/hints/h229"
            ),
            ClassicLine(
                text = "意不相投",
                pinyin = listOf("yì", "bù", "xiāng", "tóu"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey03/2_r",
                hintAudio = "classics/hints/h230"
            ),
            ClassicLine(
                text = "不须强说",
                pinyin = listOf("bù", "xū", "qiáng", "shuō"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey03/3_r",
                hintAudio = "classics/hints/h231"
            ),
            ClassicLine(
                text = "当面证人",
                pinyin = listOf("dāng", "miàn", "zhèng", "rén"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey03/4_r",
                hintAudio = "classics/hints/h232"
            ),
            ClassicLine(
                text = "惹祸最大",
                pinyin = listOf("rě", "huò", "zuì", "dà"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey03/5_r",
                hintAudio = "classics/hints/h233"
            ),
            ClassicLine(
                text = "造言起事",
                pinyin = listOf("zào", "yán", "qǐ", "shì"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey03/6_r",
                hintAudio = "classics/hints/h234"
            ),
            ClassicLine(
                text = "谁不怕你",
                pinyin = listOf("shéi", "bù", "pà", "nǐ"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey03/7_r",
                hintAudio = "classics/hints/h235"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "跟人说话看看对方脸色：人家忙、人家烦，就先停一停。",
                audio = "classics/xey03/0_t",
                fromLine = 0,
                toLine = 1
            ),
            ClassicExplain(
                text = "聊不到一块儿就别硬聊，换个话题，或者安静一会儿。",
                audio = "classics/xey03/2_t",
                fromLine = 2,
                toLine = 3
            ),
            ClassicExplain(
                text = "当着大家的面指证别人，最容易结仇。是不是，让人家自己说。",
                audio = "classics/xey03/4_t",
                fromLine = 4,
                toLine = 5
            ),
            ClassicExplain(
                text = "编话挑事，谁都怕你；王法和道理，早晚找上门。",
                audio = "classics/xey03/6_t",
                fromLine = 6,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 53,
            id = "xey04",
            category = ClassicCategory.MENGXUE,
            title = "小儿语·第四课 勤谨立身",
            author = "吕得胜",
            dynasty = "明",
            lines = listOf(
            ClassicLine(
                text = "既做生人",
                pinyin = listOf("jì", "zuò", "shēng", "rén"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey04/0_r",
                hintAudio = "classics/hints/h236"
            ),
            ClassicLine(
                text = "便有生理",
                pinyin = listOf("biàn", "yǒu", "shēng", "lǐ"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey04/1_r",
                hintAudio = "classics/hints/h237"
            ),
            ClassicLine(
                text = "个个安闲",
                pinyin = listOf("gè", "gè", "ān", "xián"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey04/2_r",
                hintAudio = "classics/hints/h238"
            ),
            ClassicLine(
                text = "谁养活你",
                pinyin = listOf("shéi", "yǎng", "huó", "nǐ"),
                midPunctAfter = 0,
                punct = "？",
                readAudio = "classics/xey04/3_r",
                hintAudio = "classics/hints/h239"
            ),
            ClassicLine(
                text = "世间生艺",
                pinyin = listOf("shì", "jiān", "shēng", "yì"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey04/4_r",
                hintAudio = "classics/hints/h240"
            ),
            ClassicLine(
                text = "要会一件",
                pinyin = listOf("yào", "huì", "yī", "jiàn"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey04/5_r",
                hintAudio = "classics/hints/h241"
            ),
            ClassicLine(
                text = "饱食足衣",
                pinyin = listOf("bǎo", "shí", "zú", "yī"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey04/6_r",
                hintAudio = "classics/hints/h242"
            ),
            ClassicLine(
                text = "乱说闲耍",
                pinyin = listOf("luàn", "shuō", "xián", "shuǎ"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey04/7_r",
                hintAudio = "classics/hints/h243"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "人活一世，得自己养得活自己，不能总等着别人养。",
                audio = "classics/xey04/0_t",
                fromLine = 0,
                toLine = 1
            ),
            ClassicExplain(
                text = "人人都图清闲，饭从哪儿来？总得有人动手做事。",
                audio = "classics/xey04/2_t",
                fromLine = 2,
                toLine = 3
            ),
            ClassicExplain(
                text = "世上手艺，至少学会一样。穷的时候，它能救你。",
                audio = "classics/xey04/4_t",
                fromLine = 4,
                toLine = 5
            ),
            ClassicExplain(
                text = "吃饱穿暖就闲聊胡玩，一天昏昏沉沉，还不如牛马勤快。",
                audio = "classics/xey04/6_t",
                fromLine = 6,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 54,
            id = "xey05",
            category = ClassicCategory.MENGXUE,
            title = "小儿语·第五课 让字传家",
            author = "吕得胜",
            dynasty = "明",
            lines = listOf(
            ClassicLine(
                text = "兄弟分家",
                pinyin = listOf("xiōng", "dì", "fēn", "jiā"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey05/0_r",
                hintAudio = "classics/hints/h195"
            ),
            ClassicLine(
                text = "含糊相让",
                pinyin = listOf("hán", "hú", "xiāng", "ràng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey05/1_r",
                hintAudio = "classics/hints/h244"
            ),
            ClassicLine(
                text = "子孙争家",
                pinyin = listOf("zǐ", "sūn", "zhēng", "jiā"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey05/2_r",
                hintAudio = "classics/hints/h245"
            ),
            ClassicLine(
                text = "厮打告状",
                pinyin = listOf("sī", "dǎ", "gào", "zhuàng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey05/3_r",
                hintAudio = "classics/hints/h246"
            ),
            ClassicLine(
                text = "强取巧图",
                pinyin = listOf("qiáng", "qǔ", "qiǎo", "tú"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey05/4_r",
                hintAudio = "classics/hints/h247"
            ),
            ClassicLine(
                text = "只嫌不彀",
                pinyin = listOf("zhǐ", "xián", "bù", "gòu"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey05/5_r",
                hintAudio = "classics/hints/h248"
            ),
            ClassicLine(
                text = "横来之物",
                pinyin = listOf("hèng", "lái", "zhī", "wù"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey05/6_r",
                hintAudio = "classics/hints/h249"
            ),
            ClassicLine(
                text = "要你承受",
                pinyin = listOf("yào", "nǐ", "chéng", "shòu"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey05/7_r",
                hintAudio = "classics/hints/h250"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "分家时糊涂一点、多让一步，往后才不结仇。",
                audio = "classics/xey05/0_t",
                fromLine = 0,
                toLine = 1
            ),
            ClassicExplain(
                text = "斤斤计较，孩子就学样，争到最后打官司。",
                audio = "classics/xey05/2_t",
                fromLine = 2,
                toLine = 3
            ),
            ClassicExplain(
                text = "硬抢巧骗，永远嫌不够；贪来的东西留不住。",
                audio = "classics/xey05/4_t",
                fromLine = 4,
                toLine = 5
            ),
            ClassicExplain(
                text = "来路不正的财物，早晚要你自己担着。",
                audio = "classics/xey05/6_t",
                fromLine = 6,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 55,
            id = "xey06",
            category = ClassicCategory.MENGXUE,
            title = "小儿语·第六课 不轻浮",
            author = "吕得胜",
            dynasty = "明",
            lines = listOf(
            ClassicLine(
                text = "不要轻薄",
                pinyin = listOf("bù", "yào", "qīng", "bó"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey06/0_r",
                hintAudio = "classics/hints/h251"
            ),
            ClassicLine(
                text = "惹人笑骂",
                pinyin = listOf("rě", "rén", "xiào", "mà"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey06/1_r",
                hintAudio = "classics/hints/h252"
            ),
            ClassicLine(
                text = "能有几句",
                pinyin = listOf("néng", "yǒu", "jǐ", "jù"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey06/2_r",
                hintAudio = "classics/hints/h253"
            ),
            ClassicLine(
                text = "见人胡讲",
                pinyin = listOf("jiàn", "rén", "hú", "jiǎng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey06/3_r",
                hintAudio = "classics/hints/h254"
            ),
            ClassicLine(
                text = "洪钟无声",
                pinyin = listOf("hóng", "zhōng", "wú", "shēng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey06/4_r",
                hintAudio = "classics/hints/h255"
            ),
            ClassicLine(
                text = "满瓶不响",
                pinyin = listOf("mǎn", "píng", "bù", "xiǎng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey06/5_r",
                hintAudio = "classics/hints/h256"
            ),
            ClassicLine(
                text = "性躁心粗",
                pinyin = listOf("xìng", "zào", "xīn", "cū"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey06/6_r",
                hintAudio = "classics/hints/h257"
            ),
            ClassicLine(
                text = "一生不济",
                pinyin = listOf("yī", "shēng", "bù", "jì"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey06/7_r",
                hintAudio = "classics/hints/h258"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "起哄取笑的话说着痛快，人家心里却轻看你。",
                audio = "classics/xey06/0_t",
                fromLine = 0,
                toLine = 1
            ),
            ClassicExplain(
                text = "只懂一点点就到处讲，讲得越多，别人越看出你不会。",
                audio = "classics/xey06/2_t",
                fromLine = 2,
                toLine = 3
            ),
            ClassicExplain(
                text = "真会的人不必喊，半懂的人才急着证明自己。",
                audio = "classics/xey06/4_t",
                fromLine = 4,
                toLine = 5
            ),
            ClassicExplain(
                text = "急着写完、粗心一看，错了还得重来一遍。",
                audio = "classics/xey06/6_t",
                fromLine = 6,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 56,
            id = "xey07",
            category = ClassicCategory.MENGXUE,
            title = "小儿语·第七课 认错不辩",
            author = "吕得胜",
            dynasty = "明",
            lines = listOf(
            ClassicLine(
                text = "遮掩不得",
                pinyin = listOf("zhē", "yǎn", "bù", "dé"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey07/0_r",
                hintAudio = "classics/hints/h259"
            ),
            ClassicLine(
                text = "又添一短",
                pinyin = listOf("yòu", "tiān", "yī", "duǎn"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey07/1_r",
                hintAudio = "classics/hints/h260"
            ),
            ClassicLine(
                text = "一差半错",
                pinyin = listOf("yī", "chā", "bàn", "cuò"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey07/2_r",
                hintAudio = "classics/hints/h261"
            ),
            ClassicLine(
                text = "那个没有",
                pinyin = listOf("nǎ", "ge", "méi", "yǒu"),
                midPunctAfter = 0,
                punct = "？",
                readAudio = "classics/xey07/3_r",
                hintAudio = "classics/hints/h262"
            ),
            ClassicLine(
                text = "教人识破",
                pinyin = listOf("jiào", "rén", "shí", "pò"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey07/4_r",
                hintAudio = "classics/hints/h263"
            ),
            ClassicLine(
                text = "谁肯作养",
                pinyin = listOf("shuí", "kěn", "zuò", "yǎng"),
                midPunctAfter = 0,
                punct = "？",
                readAudio = "classics/xey07/5_r",
                hintAudio = "classics/hints/h264"
            ),
            ClassicLine(
                text = "是与不是",
                pinyin = listOf("shì", "yǔ", "bù", "shì"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey07/6_r",
                hintAudio = "classics/hints/h265"
            ),
            ClassicLine(
                text = "尽他说罢",
                pinyin = listOf("jìn", "tā", "shuō", "bà"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey07/7_r",
                hintAudio = "classics/hints/h266"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "错盖上一层，就多一条说谎；盖不住了，两样都得认。",
                audio = "classics/xey07/0_t",
                fromLine = 0,
                toLine = 1
            ),
            ClassicExplain(
                text = "一点半点的差错，谁都会有，认了就过去了。",
                audio = "classics/xey07/2_t",
                fromLine = 2,
                toLine = 3
            ),
            ClassicExplain(
                text = "谎话被看穿一次，以后谁还肯教你、帮你？",
                audio = "classics/xey07/4_t",
                fromLine = 4,
                toLine = 5
            ),
            ClassicExplain(
                text = "人家说你不是，先别急着顶回去，听一听再说。",
                audio = "classics/xey07/6_t",
                fromLine = 6,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 57,
            id = "xey08",
            category = ClassicCategory.MENGXUE,
            title = "小儿语·第八课 害人害己",
            author = "吕得胜",
            dynasty = "明",
            lines = listOf(
            ClassicLine(
                text = "我打人还",
                pinyin = listOf("wǒ", "dǎ", "rén", "huán"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey08/0_r",
                hintAudio = "classics/hints/h267"
            ),
            ClassicLine(
                text = "自打几下",
                pinyin = listOf("zì", "dǎ", "jǐ", "xià"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey08/1_r",
                hintAudio = "classics/hints/h268"
            ),
            ClassicLine(
                text = "我骂人还",
                pinyin = listOf("wǒ", "mà", "rén", "huán"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey08/2_r",
                hintAudio = "classics/hints/h269"
            ),
            ClassicLine(
                text = "换口自骂",
                pinyin = listOf("huàn", "kǒu", "zì", "mà"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey08/3_r",
                hintAudio = "classics/hints/h270"
            ),
            ClassicLine(
                text = "也要堤防",
                pinyin = listOf("yě", "yào", "dī", "fáng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey08/4_r",
                hintAudio = "classics/hints/h271"
            ),
            ClassicLine(
                text = "王法天理",
                pinyin = listOf("wáng", "fǎ", "tiān", "lǐ"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey08/5_r",
                hintAudio = "classics/hints/h272"
            ),
            ClassicLine(
                text = "引酵若酸",
                pinyin = listOf("yǐn", "jiào", "ruò", "suān"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey08/6_r",
                hintAudio = "classics/hints/h273"
            ),
            ClassicLine(
                text = "那得甜酒",
                pinyin = listOf("nǎ", "dé", "tián", "jiǔ"),
                midPunctAfter = 0,
                punct = "？",
                readAudio = "classics/xey08/7_r",
                hintAudio = "classics/hints/h274"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "你打人一下，那一下也会回到自己身上。",
                audio = "classics/xey08/0_t",
                fromLine = 0,
                toLine = 1
            ),
            ClassicExplain(
                text = "骂出去的脏话，先脏的是自己的嘴。",
                audio = "classics/xey08/2_t",
                fromLine = 2,
                toLine = 3
            ),
            ClassicExplain(
                text = "编人坏话、害人名声，别以为没人记账。",
                audio = "classics/xey08/4_t",
                fromLine = 4,
                toLine = 5
            ),
            ClassicExplain(
                text = "跟着爱惹事的人混，自己也会变成那样。",
                audio = "classics/xey08/6_t",
                fromLine = 6,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 58,
            id = "xey09",
            category = ClassicCategory.MENGXUE,
            title = "小儿语·第九课 手脚要勤",
            author = "吕得胜",
            dynasty = "明",
            lines = listOf(
            ClassicLine(
                text = "有时贫穷",
                pinyin = listOf("yǒu", "shí", "pín", "qióng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey09/0_r",
                hintAudio = "classics/hints/h275"
            ),
            ClassicLine(
                text = "救你患难",
                pinyin = listOf("jiù", "nǐ", "huàn", "nàn"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey09/1_r",
                hintAudio = "classics/hints/h276"
            ),
            ClassicLine(
                text = "终日昏昏",
                pinyin = listOf("zhōng", "rì", "hūn", "hūn"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey09/2_r",
                hintAudio = "classics/hints/h277"
            ),
            ClassicLine(
                text = "不如牛马",
                pinyin = listOf("bù", "rú", "niú", "mǎ"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey09/3_r",
                hintAudio = "classics/hints/h278"
            ),
            ClassicLine(
                text = "担头车尾",
                pinyin = listOf("dàn", "tóu", "chē", "wěi"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey09/4_r",
                hintAudio = "classics/hints/h279"
            ),
            ClassicLine(
                text = "穷汉营生",
                pinyin = listOf("qióng", "hàn", "yíng", "shēng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey09/5_r",
                hintAudio = "classics/hints/h280"
            ),
            ClassicLine(
                text = "日求升合",
                pinyin = listOf("rì", "qiú", "shēng", "gě"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey09/6_r",
                hintAudio = "classics/hints/h281"
            ),
            ClassicLine(
                text = "休与相争",
                pinyin = listOf("xiū", "yǔ", "xiāng", "zhēng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey09/7_r",
                hintAudio = "classics/hints/h282"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "学会一门手艺，手头紧的时候，它能救你的急。",
                audio = "classics/xey09/0_t",
                fromLine = 0,
                toLine = 1
            ),
            ClassicExplain(
                text = "整天昏昏沉沉、什么都不想干，还不如牛马勤快。",
                audio = "classics/xey09/2_t",
                fromLine = 2,
                toLine = 3
            ),
            ClassicExplain(
                text = "挑担推车的人一天只赚一点点，别为几毛钱跟他争。",
                audio = "classics/xey09/4_t",
                fromLine = 4,
                toLine = 5
            ),
            ClassicExplain(
                text = "一天挣一升一合也是辛苦钱，争赢了也不光彩。",
                audio = "classics/xey09/6_t",
                fromLine = 6,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 59,
            id = "xey10",
            category = ClassicCategory.MENGXUE,
            title = "小儿语·第十课 怜贫惜食",
            author = "吕得胜",
            dynasty = "明",
            lines = listOf(
            ClassicLine(
                text = "世间第一好事",
                pinyin = listOf("shì", "jiān", "dì", "yī", "hǎo", "shì"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey10/0_r",
                hintAudio = "classics/hints/h240"
            ),
            ClassicLine(
                text = "莫如救难怜贫",
                pinyin = listOf("mò", "rú", "jiù", "nàn", "lián", "pín"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey10/1_r",
                hintAudio = "classics/hints/h283"
            ),
            ClassicLine(
                text = "人若不遭天祸",
                pinyin = listOf("rén", "ruò", "bù", "zāo", "tiān", "huò"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey10/2_r",
                hintAudio = "classics/hints/h284"
            ),
            ClassicLine(
                text = "舍施能费几文",
                pinyin = listOf("shě", "shī", "néng", "fèi", "jǐ", "wén"),
                midPunctAfter = 0,
                punct = "？",
                readAudio = "classics/xey10/3_r",
                hintAudio = "classics/hints/h285"
            ),
            ClassicLine(
                text = "乞儿口干力尽",
                pinyin = listOf("qǐ", "ér", "kǒu", "gān", "lì", "jìn"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey10/4_r",
                hintAudio = "classics/hints/h286"
            ),
            ClassicLine(
                text = "终日不得一钱",
                pinyin = listOf("zhōng", "rì", "bù", "dé", "yī", "qián"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey10/5_r",
                hintAudio = "classics/hints/h277"
            ),
            ClassicLine(
                text = "败子羹肉满桌",
                pinyin = listOf("bài", "zǐ", "gēng", "ròu", "mǎn", "zhuō"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey10/6_r",
                hintAudio = "classics/hints/h287"
            ),
            ClassicLine(
                text = "吃着只恨不甜",
                pinyin = listOf("chī", "zhe", "zhǐ", "hèn", "bù", "tián"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey10/7_r",
                hintAudio = "classics/hints/h288"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "看见有人摔倒、有人没饭吃，能帮就帮一把。",
                audio = "classics/xey10/0_t",
                fromLine = 0,
                toLine = 1
            ),
            ClassicExplain(
                text = "帮人不用等有钱，几块钱对难的人就是救命的。",
                audio = "classics/xey10/2_t",
                fromLine = 2,
                toLine = 3
            ),
            ClassicExplain(
                text = "有的孩子喊哑嗓子，一天也讨不到一顿饭钱。",
                audio = "classics/xey10/4_t",
                fromLine = 4,
                toLine = 5
            ),
            ClassicExplain(
                text = "满桌鱼肉还嫌不甜，这样的家迟早要败光。",
                audio = "classics/xey10/6_t",
                fromLine = 6,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 60,
            id = "xey11",
            category = ClassicCategory.MENGXUE,
            title = "小儿语·第十一课",
            author = "吕得胜",
            dynasty = "明",
            lines = listOf(
            ClassicLine(
                text = "儿小任情娇惯",
                pinyin = listOf("ér", "xiǎo", "rèn", "qíng", "jiāo", "guàn"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey11/0_r",
                hintAudio = "classics/hints/h289"
            ),
            ClassicLine(
                text = "大来负了亲心",
                pinyin = listOf("dà", "lái", "fù", "le", "qīn", "xīn"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey11/1_r",
                hintAudio = "classics/hints/h290"
            ),
            ClassicLine(
                text = "费尽千辛万苦",
                pinyin = listOf("fèi", "jìn", "qiān", "xīn", "wàn", "kǔ"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey11/2_r",
                hintAudio = "classics/hints/h291"
            ),
            ClassicLine(
                text = "分明养个仇人",
                pinyin = listOf("fēn", "míng", "yǎng", "gè", "chóu", "rén"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey11/3_r",
                hintAudio = "classics/hints/h292"
            ),
            ClassicLine(
                text = "为人若肯学好",
                pinyin = listOf("wéi", "rén", "ruò", "kěn", "xué", "hǎo"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey11/4_r",
                hintAudio = "classics/hints/h161"
            ),
            ClassicLine(
                text = "羞甚担柴卖草",
                pinyin = listOf("xiū", "shèn", "dān", "chái", "mài", "cǎo"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey11/5_r",
                hintAudio = "classics/hints/h293"
            ),
            ClassicLine(
                text = "为人若不学好",
                pinyin = listOf("wéi", "rén", "ruò", "bù", "xué", "hǎo"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey11/6_r",
                hintAudio = "classics/hints/h161"
            ),
            ClassicLine(
                text = "夸甚尚书阁老",
                pinyin = listOf("kuā", "shèn", "shàng", "shū", "gé", "lǎo"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey11/7_r",
                hintAudio = "classics/hints/h294"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "从小要什么就给什么，长大反而会怨爸妈、不领情。",
                audio = "classics/xey11/0_t",
                fromLine = 0,
                toLine = 1
            ),
            ClassicExplain(
                text = "千辛万苦地惯着孩子，最后可能惯出一个仇人来。",
                audio = "classics/xey11/2_t",
                fromLine = 2,
                toLine = 3
            ),
            ClassicExplain(
                text = "肯学好，就算做再普通的工作，也活得抬得起头。",
                audio = "classics/xey11/4_t",
                fromLine = 4,
                toLine = 5
            ),
            ClassicExplain(
                text = "不学好，就算当了大官，也谈不上半点光荣。",
                audio = "classics/xey11/6_t",
                fromLine = 6,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 61,
            id = "xey12",
            category = ClassicCategory.MENGXUE,
            title = "小儿语·第十二课",
            author = "吕得胜",
            dynasty = "明",
            lines = listOf(
            ClassicLine(
                text = "蜂蛾也害饥寒",
                pinyin = listOf("fēng", "é", "yě", "hài", "jī", "hán"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey12/0_r",
                hintAudio = "classics/hints/h295"
            ),
            ClassicLine(
                text = "蝼蚁都知疼痛",
                pinyin = listOf("lóu", "yǐ", "dōu", "zhī", "téng", "tòng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey12/1_r",
                hintAudio = "classics/hints/h296"
            ),
            ClassicLine(
                text = "谁不怕死求活",
                pinyin = listOf("shéi", "bù", "pà", "sǐ", "qiú", "huó"),
                midPunctAfter = 0,
                punct = "？",
                readAudio = "classics/xey12/2_r",
                hintAudio = "classics/hints/h235"
            ),
            ClassicLine(
                text = "休要杀人害命",
                pinyin = listOf("xiū", "yào", "shā", "rén", "hài", "mìng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey12/3_r",
                hintAudio = "classics/hints/h225"
            ),
            ClassicLine(
                text = "休与小人为仇",
                pinyin = listOf("xiū", "yǔ", "xiǎo", "rén", "wéi", "chóu"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey12/4_r",
                hintAudio = "classics/hints/h282"
            ),
            ClassicLine(
                text = "小人自有对头",
                pinyin = listOf("xiǎo", "rén", "zì", "yǒu", "duì", "tóu"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey12/5_r",
                hintAudio = "classics/hints/h297"
            ),
            ClassicLine(
                text = "干事休伤天理",
                pinyin = listOf("gàn", "shì", "xiū", "shāng", "tiān", "lǐ"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey12/6_r",
                hintAudio = "classics/hints/h298"
            ),
            ClassicLine(
                text = "防备儿孙辱你",
                pinyin = listOf("fáng", "bèi", "ér", "sūn", "rǔ", "nǐ"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey12/7_r",
                hintAudio = "classics/hints/h299"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "小虫子也怕冷怕疼，和咱们一样会饿会痛。",
                audio = "classics/xey12/0_t",
                fromLine = 0,
                toLine = 1
            ),
            ClassicExplain(
                text = "谁都想好好活着，所以别去伤害任何小生命。",
                audio = "classics/xey12/2_t",
                fromLine = 2,
                toLine = 3
            ),
            ClassicExplain(
                text = "别跟爱使坏的人纠缠，自有会收拾他的人。",
                audio = "classics/xey12/4_t",
                fromLine = 4,
                toLine = 5
            ),
            ClassicExplain(
                text = "不做亏心事，孩子看着你学，这是给全家攒福气。",
                audio = "classics/xey12/6_t",
                fromLine = 6,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 62,
            id = "xey13",
            category = ClassicCategory.MENGXUE,
            title = "小儿语·第十三课",
            author = "吕得胜",
            dynasty = "明",
            lines = listOf(
            ClassicLine(
                text = "自家认了不是",
                pinyin = listOf("zì", "jiā", "rèn", "le", "bú", "shì"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey13/0_r",
                hintAudio = "classics/hints/h220"
            ),
            ClassicLine(
                text = "人可不好说你",
                pinyin = listOf("rén", "kě", "bù", "hǎo", "shuō", "nǐ"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey13/1_r",
                hintAudio = "classics/hints/h300"
            ),
            ClassicLine(
                text = "自家倒在地下",
                pinyin = listOf("zì", "jiā", "dǎo", "zài", "dì", "xià"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey13/2_r",
                hintAudio = "classics/hints/h220"
            ),
            ClassicLine(
                text = "人再不好跌你",
                pinyin = listOf("rén", "zài", "bù", "hǎo", "diē", "nǐ"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey13/3_r",
                hintAudio = "classics/hints/h301"
            ),
            ClassicLine(
                text = "使他不辨不难",
                pinyin = listOf("shǐ", "tā", "bù", "biàn", "bù", "nán"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey13/4_r",
                hintAudio = "classics/hints/h302"
            ),
            ClassicLine(
                text = "要他心上无言",
                pinyin = listOf("yào", "tā", "xīn", "shàng", "wú", "yán"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey13/5_r",
                hintAudio = "classics/hints/h303"
            ),
            ClassicLine(
                text = "任你心术奸险",
                pinyin = listOf("rèn", "nǐ", "xīn", "shù", "jiān", "xiǎn"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey13/6_r",
                hintAudio = "classics/hints/h304"
            ),
            ClassicLine(
                text = "哄瞒不过天眼",
                pinyin = listOf("hǒng", "mán", "bú", "guò", "tiān", "yǎn"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey13/7_r",
                hintAudio = "classics/hints/h305"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "自己先认了错，别人就不好意思再怪你了。",
                audio = "classics/xey13/0_t",
                fromLine = 0,
                toLine = 1
            ),
            ClassicExplain(
                text = "已经先服软了，别人就不好意思再踩你一脚。",
                audio = "classics/xey13/2_t",
                fromLine = 2,
                toLine = 3
            ),
            ClassicExplain(
                text = "让人没话说容易，让人心里服气才是真本事。",
                audio = "classics/xey13/4_t",
                fromLine = 4,
                toLine = 5
            ),
            ClassicExplain(
                text = "耍小聪明、装假撒谎，早晚会被大家看穿。",
                audio = "classics/xey13/6_t",
                fromLine = 6,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 63,
            id = "xey14",
            category = ClassicCategory.MENGXUE,
            title = "小儿语·第十四课",
            author = "吕得胜",
            dynasty = "明",
            lines = listOf(
            ClassicLine(
                text = "气恼他家富贵",
                pinyin = listOf("qì", "nǎo", "tā", "jiā", "fù", "guì"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey14/0_r",
                hintAudio = "classics/hints/h306"
            ),
            ClassicLine(
                text = "畅快人有灾殃",
                pinyin = listOf("chàng", "kuài", "rén", "yǒu", "zāi", "yāng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey14/1_r",
                hintAudio = "classics/hints/h307"
            ),
            ClassicLine(
                text = "一些不由自己",
                pinyin = listOf("yī", "xiē", "bù", "yóu", "zì", "jǐ"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey14/2_r",
                hintAudio = "classics/hints/h308"
            ),
            ClassicLine(
                text = "可惜坏了心肠",
                pinyin = listOf("kě", "xī", "huài", "le", "xīn", "cháng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey14/3_r",
                hintAudio = "classics/hints/h309"
            ),
            ClassicLine(
                text = "人言未必皆真",
                pinyin = listOf("rén", "yán", "wèi", "bì", "jiē", "zhēn"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey14/4_r",
                hintAudio = "classics/hints/h310"
            ),
            ClassicLine(
                text = "听言只听三分",
                pinyin = listOf("tīng", "yán", "zhǐ", "tīng", "sān", "fēn"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey14/5_r",
                hintAudio = "classics/hints/h311"
            ),
            ClassicLine(
                text = "恶名儿难揭",
                pinyin = listOf("è", "míng", "ér", "nán", "jiē"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey14/6_r",
                hintAudio = "classics/hints/h312"
            ),
            ClassicLine(
                text = "好字儿难得",
                pinyin = listOf("hǎo", "zì", "ér", "nán", "dé"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey14/7_r",
                hintAudio = "classics/hints/h313"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "盼着别人倒霉，先坏掉的是自己的心肠。",
                audio = "classics/xey14/0_t",
                fromLine = 0,
                toLine = 1
            ),
            ClassicExplain(
                text = "嫉妒一上来人就失控，白白伤了自己的心。",
                audio = "classics/xey14/2_t",
                fromLine = 2,
                toLine = 3
            ),
            ClassicExplain(
                text = "听来的话不全是真的，别听到什么就信什么。",
                audio = "classics/xey14/4_t",
                fromLine = 4,
                toLine = 5
            ),
            ClassicExplain(
                text = "坏名声沾上就难洗掉，好名声要一点一点攒。",
                audio = "classics/xey14/6_t",
                fromLine = 6,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 64,
            id = "xey15",
            category = ClassicCategory.MENGXUE,
            title = "小儿语·第十五课",
            author = "吕得胜",
            dynasty = "明",
            lines = listOf(
            ClassicLine(
                text = "大嚼多噎",
                pinyin = listOf("dà", "jué", "duō", "yē"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey15/0_r",
                hintAudio = "classics/hints/h314"
            ),
            ClassicLine(
                text = "大走多蹶",
                pinyin = listOf("dà", "zǒu", "duō", "jué"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey15/1_r",
                hintAudio = "classics/hints/h315"
            ),
            ClassicLine(
                text = "话多不如话少",
                pinyin = listOf("huà", "duō", "bù", "rú", "huà", "shǎo"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey15/2_r",
                hintAudio = "classics/hints/h316"
            ),
            ClassicLine(
                text = "语少不如语好",
                pinyin = listOf("yǔ", "shǎo", "bù", "rú", "yǔ", "hǎo"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey15/3_r",
                hintAudio = "classics/hints/h317"
            ),
            ClassicLine(
                text = "小辱不肯放下",
                pinyin = listOf("xiǎo", "rǔ", "bù", "kěn", "fàng", "xià"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey15/4_r",
                hintAudio = "classics/hints/h318"
            ),
            ClassicLine(
                text = "惹起大辱倒罢",
                pinyin = listOf("rě", "qǐ", "dà", "rǔ", "dào", "bà"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey15/5_r",
                hintAudio = "classics/hints/h319"
            ),
            ClassicLine(
                text = "一争两丑",
                pinyin = listOf("yī", "zhēng", "liǎng", "chǒu"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/xey15/6_r",
                hintAudio = "classics/hints/h320"
            ),
            ClassicLine(
                text = "一让两有",
                pinyin = listOf("yī", "ràng", "liǎng", "yǒu"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/xey15/7_r",
                hintAudio = "classics/hints/h321"
            )
            ),
            explains = listOf(
            ClassicExplain(
                text = "吃太急会噎着，跑太快会摔跤，凡事别过头。",
                audio = "classics/xey15/0_t",
                fromLine = 0,
                toLine = 1
            ),
            ClassicExplain(
                text = "话说得多不如说得对，一句好话顶十句闲话。",
                audio = "classics/xey15/2_t",
                fromLine = 2,
                toLine = 3
            ),
            ClassicExplain(
                text = "小小的委屈忍不下，就会惹出大大的麻烦。",
                audio = "classics/xey15/4_t",
                fromLine = 4,
                toLine = 5
            ),
            ClassicExplain(
                text = "争来争去双方都丢脸，让一让双方都得益。",
                audio = "classics/xey15/6_t",
                fromLine = 6,
                toLine = 7
            )
            )
        ),
        ClassicLesson(
            n = 65,
            id = "lw01",
            category = ClassicCategory.MENGXUE,
            title = "笠翁对韵·一东",
            author = "李渔",
            dynasty = "清",
            lines = listOf(
            ClassicLine(
                text = "天对地",
                pinyin = listOf("tiān", "duì", "dì"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/lw01/0_r",
                hintAudio = "classics/hints/h322"
            ),
            ClassicLine(
                text = "雨对风",
                pinyin = listOf("yǔ", "duì", "fēng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/lw01/1_r",
                hintAudio = "classics/hints/h323"
            ),
            ClassicLine(
                text = "大陆对长空",
                pinyin = listOf("dà", "lù", "duì", "cháng", "kōng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/lw01/2_r",
                hintAudio = "classics/hints/h324"
            ),
            ClassicLine(
                text = "山花对海树",
                pinyin = listOf("shān", "huā", "duì", "hǎi", "shù"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/lw01/3_r",
                hintAudio = "classics/hints/h325"
            )
            ),
            explains = emptyList()
        ),
        ClassicLesson(
            n = 66,
            id = "lw02",
            category = ClassicCategory.MENGXUE,
            title = "笠翁对韵·二冬",
            author = "李渔",
            dynasty = "清",
            lines = listOf(
            ClassicLine(
                text = "晨对午",
                pinyin = listOf("chén", "duì", "wǔ"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/lw02/0_r",
                hintAudio = "classics/hints/h326"
            ),
            ClassicLine(
                text = "夏对冬",
                pinyin = listOf("xià", "duì", "dōng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/lw02/1_r",
                hintAudio = "classics/hints/h327"
            ),
            ClassicLine(
                text = "下晌对高舂",
                pinyin = listOf("xià", "shǎng", "duì", "gāo", "chōng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/lw02/2_r",
                hintAudio = "classics/hints/h328"
            ),
            ClassicLine(
                text = "青春对白昼",
                pinyin = listOf("qīng", "chūn", "duì", "bái", "zhòu"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/lw02/3_r",
                hintAudio = "classics/hints/h329"
            )
            ),
            explains = emptyList()
        ),
        ClassicLesson(
            n = 67,
            id = "lw03",
            category = ClassicCategory.MENGXUE,
            title = "笠翁对韵·三江",
            author = "李渔",
            dynasty = "清",
            lines = listOf(
            ClassicLine(
                text = "奇对偶",
                pinyin = listOf("qí", "duì", "ǒu"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/lw03/0_r",
                hintAudio = "classics/hints/h330"
            ),
            ClassicLine(
                text = "只对双",
                pinyin = listOf("zhǐ", "duì", "shuāng"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/lw03/1_r",
                hintAudio = "classics/hints/h331"
            ),
            ClassicLine(
                text = "大海对长江",
                pinyin = listOf("dà", "hǎi", "duì", "cháng", "jiāng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/lw03/2_r",
                hintAudio = "classics/hints/h332"
            ),
            ClassicLine(
                text = "金盘对玉盏",
                pinyin = listOf("jīn", "pán", "duì", "yù", "zhǎn"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/lw03/3_r",
                hintAudio = "classics/hints/h333"
            )
            ),
            explains = emptyList()
        ),
        ClassicLesson(
            n = 68,
            id = "lw04",
            category = ClassicCategory.MENGXUE,
            title = "笠翁对韵·四支",
            author = "李渔",
            dynasty = "清",
            lines = listOf(
            ClassicLine(
                text = "泉对石",
                pinyin = listOf("quán", "duì", "shí"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/lw04/0_r",
                hintAudio = "classics/hints/h334"
            ),
            ClassicLine(
                text = "干对枝",
                pinyin = listOf("gàn", "duì", "zhī"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/lw04/1_r",
                hintAudio = "classics/hints/h335"
            ),
            ClassicLine(
                text = "吹竹对弹丝",
                pinyin = listOf("chuī", "zhú", "duì", "dàn", "sī"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/lw04/2_r",
                hintAudio = "classics/hints/h336"
            ),
            ClassicLine(
                text = "山亭对水榭",
                pinyin = listOf("shān", "tíng", "duì", "shuǐ", "xiè"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/lw04/3_r",
                hintAudio = "classics/hints/h337"
            )
            ),
            explains = emptyList()
        ),
        ClassicLesson(
            n = 69,
            id = "lw05",
            category = ClassicCategory.MENGXUE,
            title = "笠翁对韵·五微",
            author = "李渔",
            dynasty = "清",
            lines = listOf(
            ClassicLine(
                text = "贤对圣",
                pinyin = listOf("xián", "duì", "shèng"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/lw05/0_r",
                hintAudio = "classics/hints/h338"
            ),
            ClassicLine(
                text = "是对非",
                pinyin = listOf("shì", "duì", "fēi"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/lw05/1_r",
                hintAudio = "classics/hints/h339"
            ),
            ClassicLine(
                text = "觉奥对参微",
                pinyin = listOf("jué", "ào", "duì", "cān", "wēi"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/lw05/2_r",
                hintAudio = "classics/hints/h340"
            ),
            ClassicLine(
                text = "鱼书对雁字",
                pinyin = listOf("yú", "shū", "duì", "yàn", "zì"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/lw05/3_r",
                hintAudio = "classics/hints/h341"
            )
            ),
            explains = emptyList()
        ),
        ClassicLesson(
            n = 70,
            id = "lw06",
            category = ClassicCategory.MENGXUE,
            title = "笠翁对韵·六鱼",
            author = "李渔",
            dynasty = "清",
            lines = listOf(
            ClassicLine(
                text = "羹对饭",
                pinyin = listOf("gēng", "duì", "fàn"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/lw06/0_r",
                hintAudio = "classics/hints/h342"
            ),
            ClassicLine(
                text = "柳对榆",
                pinyin = listOf("liǔ", "duì", "yú"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/lw06/1_r",
                hintAudio = "classics/hints/h343"
            ),
            ClassicLine(
                text = "短袖对长裾",
                pinyin = listOf("duǎn", "xiù", "duì", "zhǎng", "jū"),
                midPunctAfter = 0,
                punct = "，",
                readAudio = "classics/lw06/2_r",
                hintAudio = "classics/hints/h344"
            ),
            ClassicLine(
                text = "鸡冠对凤尾",
                pinyin = listOf("jī", "guān", "duì", "fèng", "wěi"),
                midPunctAfter = 0,
                punct = "。",
                readAudio = "classics/lw06/3_r",
                hintAudio = "classics/hints/h345"
            )
            ),
            explains = emptyList()
        )
    )

    fun list(category: ClassicCategory): List<ClassicLesson> =
        if (category == ClassicCategory.POEM) poems else mengxue

    fun findByIndex(category: ClassicCategory, index: Int): ClassicLesson {
        val list = list(category)
        return list[index.coerceIn(0, list.size - 1)]
    }
}

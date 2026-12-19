package com.workbuddy.mitvlearn

/** 汉字关卡数据。 */
data class Lesson(
    val char: String,
    val pinyin: String,
    val meaning: String,
    val mnemonic: String,
    val structure: String,
    val breakdown: List<String>,
    val strokeCount: Int,
    val audio: String,
    val shape: CharShape,
    val tint: Tone
)

/** 折纸场景类型。 */
enum class CharShape {
    SKY, EARTH, PERSON,
    YOU, ME, OTHER,
    ONE, TWO, THREE, FOUR
}

/** 10 关识字内容，按小学一年级识字顺序：天 地 人 你 我 他 一 二 三 四。 */
object Lessons {
    val list = listOf(
        Lesson(
            char = "天",
            pinyin = "tiān",
            meaning = "天空的天。抬头看一看，蓝蓝的天空。",
            mnemonic = "大字头上加一横，高高的就是天空。",
            structure = "上下结构",
            breakdown = listOf("一", "大"),
            strokeCount = 4,
            audio = "learn_tian",
            shape = CharShape.SKY,
            tint = Tone(0xFFEAF4FF.toInt(), 0xFF4A90D9.toInt(), 0xFF2F6FB5.toInt())
        ),
        Lesson(
            char = "地",
            pinyin = "dì",
            meaning = "大地的地。我们的脚下，是宽厚的大地。",
            mnemonic = "左边是土，右边是也，脚下就是大地。",
            structure = "左右结构",
            breakdown = listOf("土", "也"),
            strokeCount = 6,
            audio = "learn_di",
            shape = CharShape.EARTH,
            tint = Tone(0xFFECF7EE.toInt(), 0xFF3E9B64.toInt(), 0xFF2C7A4C.toInt())
        ),
        Lesson(
            char = "人",
            pinyin = "rén",
            meaning = "人们的人。站得直直的，就是一个「人」字。",
            mnemonic = "一撇一捺，像人张开双腿站立。",
            structure = "独体字",
            breakdown = listOf("撇", "捺"),
            strokeCount = 2,
            audio = "learn_ren",
            shape = CharShape.PERSON,
            tint = Tone(0xFFFDECE7.toInt(), 0xFFE8563A.toInt(), 0xFFC9452A.toInt())
        ),
        Lesson(
            char = "你",
            pinyin = "nǐ",
            meaning = "「你好」的你。对面站着的那个人，就是你。",
            mnemonic = "左边单人旁，右边一个尔，说的就是对面的你。",
            structure = "左右结构",
            breakdown = listOf("亻", "尔"),
            strokeCount = 7,
            audio = "learn_ni",
            shape = CharShape.YOU,
            tint = Tone(0xFFEAF0FF.toInt(), 0xFF5B7BE8.toInt(), 0xFF3F5BCB.toInt())
        ),
        Lesson(
            char = "我",
            pinyin = "wǒ",
            meaning = "「我们」的我。伸出小手指一指，自己就是「我」。",
            mnemonic = "手拿小戈，指着自己，就是「我」。",
            structure = "独体字",
            breakdown = listOf("手", "戈"),
            strokeCount = 7,
            audio = "learn_wo",
            shape = CharShape.ME,
            tint = Tone(0xFFFDF0E4.toInt(), 0xFFE08A34.toInt(), 0xFFBF6C1D.toInt())
        ),
        Lesson(
            char = "他",
            pinyin = "tā",
            meaning = "「他们」的他。除了你和我，另外一个人就是他。",
            mnemonic = "左边单人旁，右边一个也，说的是另外一个人。",
            structure = "左右结构",
            breakdown = listOf("亻", "也"),
            strokeCount = 5,
            audio = "learn_ta",
            shape = CharShape.OTHER,
            tint = Tone(0xFFF1ECFB.toInt(), 0xFF8B6FD6.toInt(), 0xFF6F52BC.toInt())
        ),
        Lesson(
            char = "一",
            pinyin = "yī",
            meaning = "数字一。短短一横，就是一。",
            mnemonic = "只有一横，简简单单，就是数字一。",
            structure = "独体字",
            breakdown = listOf("一横"),
            strokeCount = 1,
            audio = "learn_yi",
            shape = CharShape.ONE,
            tint = Tone(0xFFE8F6F3.toInt(), 0xFF2FA39A.toInt(), 0xFF1E837B.toInt())
        ),
        Lesson(
            char = "二",
            pinyin = "èr",
            meaning = "数字二。上面一横短，下面一横长。",
            mnemonic = "两横排排坐，上短下长，就是数字二。",
            structure = "独体字",
            breakdown = listOf("一", "一"),
            strokeCount = 2,
            audio = "learn_er",
            shape = CharShape.TWO,
            tint = Tone(0xFFFDECEF.toInt(), 0xFFD9607E.toInt(), 0xFFBC4764.toInt())
        ),
        Lesson(
            char = "三",
            pinyin = "sān",
            meaning = "数字三。三横排好队，就是三。",
            mnemonic = "三横排好队，上中下三道，就是数字三。",
            structure = "独体字",
            breakdown = listOf("一", "一", "一"),
            strokeCount = 3,
            audio = "learn_san",
            shape = CharShape.THREE,
            tint = Tone(0xFFFBF4DC.toInt(), 0xFFC79A2B.toInt(), 0xFFA67E17.toInt())
        ),
        Lesson(
            char = "四",
            pinyin = "sì",
            meaning = "数字四。四四方方，像一扇四格窗。",
            mnemonic = "一个大方框，里面藏个儿，就是数字四。",
            structure = "全包围结构",
            breakdown = listOf("囗", "儿"),
            strokeCount = 5,
            audio = "learn_si",
            shape = CharShape.FOUR,
            tint = Tone(0xFFEAF5E6.toInt(), 0xFF4E9E5B.toInt(), 0xFF397F45.toInt())
        )
    )
}

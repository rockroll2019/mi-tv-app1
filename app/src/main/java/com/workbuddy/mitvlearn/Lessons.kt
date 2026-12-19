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
enum class CharShape { SKY, EARTH, PERSON }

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
        )
    )
}

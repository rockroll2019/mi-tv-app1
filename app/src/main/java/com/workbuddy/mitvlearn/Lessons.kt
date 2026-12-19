package com.workbuddy.mitvlearn

/** 汉字关卡数据：部编版一年级上册识字顺序前三字。 */
data class Lesson(
    val char: String,
    val pinyin: String,
    val meaning: String,
    val audio: String,
    val shape: CharShape
)

/** 折纸图形类型——用原生 Canvas 绘制，避免 WebGL 依赖。 */
enum class CharShape { SKY, EARTH, PERSON }

object Lessons {
    val list = listOf(
        Lesson("天", "tiān", "天空的天。抬头看一看，蓝蓝的天空。", "learn_tian", CharShape.SKY),
        Lesson("地", "dì", "大地的地。我们的脚下，是宽厚的大地。", "learn_di", CharShape.EARTH),
        Lesson("人", "rén", "人们的人。站得直直的，就是一个'人'字。", "learn_ren", CharShape.PERSON)
    )
}

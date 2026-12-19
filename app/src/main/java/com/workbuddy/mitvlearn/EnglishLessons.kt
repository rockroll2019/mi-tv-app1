package com.workbuddy.mitvlearn

/** 英语关卡里的一句情景对话。 */
data class EnglishLine(
    val speaker: String,
    val en: String,
    val zh: String,
    val enAudio: String,
    val zhAudio: String
)

/**
 * 英语关卡数据：一个单词 + 一段情景短剧。
 * 短剧动画目前按 sceneId 在 EnglishStageView 中实现（第一关 apple）。
 */
data class EnglishLesson(
    val id: String,
    val word: String,
    val translation: String,
    val sceneId: String,
    val wordAudioEn: String,
    val wordAudioZh: String,
    val titleEn: String,
    val titleZh: String,
    val titleAudio: String,
    val lines: List<EnglishLine>
)

object EnglishLessons {
    val list = listOf(
        EnglishLesson(
            id = "apple",
            word = "apple",
            translation = "苹果",
            sceneId = "apple_tree",
            wordAudioEn = "en_word_apple",
            wordAudioZh = "zh_word_apple",
            titleEn = "The Apple Tree",
            titleZh = "苹果树",
            titleAudio = "en_l1_title",
            lines = listOf(
                EnglishLine("Lucy", "This is an apple.", "这是一个苹果。", "en_l1_01", "zh_l1_01"),
                EnglishLine("Lucy", "Yum! I am eating an apple.", "嗯，真好吃！我在吃一个苹果。", "en_l1_02", "zh_l1_02"),
                EnglishLine("Lucy", "I like apples.", "我喜欢苹果。", "en_l1_03", "zh_l1_03")
            )
        )
    )
}

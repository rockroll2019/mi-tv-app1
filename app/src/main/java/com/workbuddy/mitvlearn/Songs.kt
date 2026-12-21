package com.workbuddy.mitvlearn

/**
 * 歌曲（童谣）数据。
 * 本文件由 assets/gen_songs_content.py 根据 assets/songs_select.py 与素材数据自动生成，
 * 请勿手改；增删童谣请改 songs_select.py 后重新运行脚本。
 */

data class SongLine(val text: String, val startMs: Long)

data class Song(
    val id: String,
    val title: String,
    val subtitle: String,
    val scene: String,
    val audio: String,
    val durationMs: Long,
    val lastEndMs: Long,
    val lines: List<SongLine>
)

object Songs {
    val list: List<Song> = listOf(
        Song(
            id = "shengxiao",
            title = "十二生肖歌",
            subtitle = "十二生肖排队唱童谣",
            scene = "shengxiao",
            audio = "songs/shengxiao",
            durationMs = 42020L,
            lastEndMs = 38750L,
            lines = listOf(
                SongLine("老鼠前面走", 9700L),
                SongLine("跟着老黄牛", 11720L),
                SongLine("老虎一声吼", 14050L),
                SongLine("兔子抖三抖", 16270L),
                SongLine("天上龙在游", 18700L),
                SongLine("草里蛇在扭", 21000L),
                SongLine("马儿过山沟", 23550L),
                SongLine("碰见羊老头", 25830L),
                SongLine("猴子翻筋斗", 28250L),
                SongLine("金鸡喊加油", 30550L),
                SongLine("黄狗半夜守门口", 33150L),
                SongLine("肥猪整天睡不够", 35950L),
            )
        ),
        Song(
            id = "tongyao",
            title = "一园青菜成了精",
            subtitle = "一把蔬菜演出的热闹戏",
            scene = "tongyao",
            audio = "songs/tongyao",
            durationMs = 43630L,
            lastEndMs = 37980L,
            lines = listOf(
                SongLine("出了城门往正东", 9630L),
                SongLine("一园青菜成了精", 11940L),
                SongLine("绿头萝卜坐大殿", 14250L),
                SongLine("红头萝卜掌正宫", 16550L),
                SongLine("豆芽菜跪下奏一本", 18860L),
                SongLine("胡萝卜挂帅去出征", 21500L),
                SongLine("小葱使的银杆枪", 24130L),
                SongLine("韭菜使的两刃锋", 26440L),
                SongLine("打得辣椒满身红", 28750L),
                SongLine("打得茄子一身紫", 31060L),
                SongLine("打得大蒜裂了瓣", 33360L),
                SongLine("打得黄瓜上下青", 35670L),
            )
        )
    )

    fun findByIndex(index: Int): Song? = list.getOrNull(index)
}

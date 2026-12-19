package com.workbuddy.mitvlearn

import android.content.Context
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import org.json.JSONObject

/**
 * 标准笔顺数据（来源：hanzi-writer-data / Make Me a Hanzi，Arphic 公共许可）。
 *
 * assets/hanzi/<拼音>.json 的坐标已归一化到 0..1，左上为原点：
 *  - strokes：每一笔的轮廓路径（闭合），用于绘制真实字形
 *  - medians：每一笔的书写中线，用于逐笔动画
 */
data class HanziGlyph(
    val char: String,
    val strokeDefs: List<String>,
    val medians: List<List<PointF>>
)

object HanziData {

    /** 汉字 -> 笔顺文件名（由 assets/hanzi/convert.py 根据 Lessons.kt 自动生成）。 */
    private var nameIndex: Map<String, String>? = null
    private val cache = HashMap<String, HanziGlyph?>()

    private fun index(context: Context): Map<String, String> {
        nameIndex?.let { return it }
        val map = try {
            val text = context.assets.open("hanzi/index.json")
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
            val obj = JSONObject(text)
            obj.keys().asSequence().associateWith { obj.getString(it) }
        } catch (e: Exception) {
            emptyMap()
        }
        nameIndex = map
        return map
    }

    fun load(context: Context, char: String): HanziGlyph? {
        if (cache.containsKey(char)) return cache[char]
        val name = index(context)[char]
        val glyph = if (name == null) null else try {
            val text = context.assets.open("hanzi/$name.json")
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
            val obj = JSONObject(text)
            val strokes = obj.getJSONArray("strokes")
            val mediansJson = obj.getJSONArray("medians")
            val defs = (0 until strokes.length()).map { strokes.getString(it) }
            val medians = (0 until mediansJson.length()).map { i ->
                val arr = mediansJson.getJSONArray(i)
                (0 until arr.length()).map { j ->
                    val p = arr.getJSONArray(j)
                    PointF(p.getDouble(0).toFloat(), p.getDouble(1).toFloat())
                }
            }
            HanziGlyph(char, defs, medians)
        } catch (e: Exception) {
            null
        }
        // 只缓存成功加载的字，避免数据缺失时把 null 留在缓存里
        if (glyph != null) cache[char] = glyph
        return glyph
    }

    /** 把归一化轮廓路径（M/L/Q/C/Z）映射到目标矩形，生成可直接绘制的 Path。 */
    fun buildOutline(def: String, rect: RectF): Path {
        val path = Path()
        val t = def.trim().split(Regex("\\s+"))
        var i = 0
        fun x(s: String) = rect.left + s.toFloat() * rect.width()
        fun y(s: String) = rect.top + s.toFloat() * rect.height()
        while (i < t.size) {
            when (t[i].uppercase()) {
                "M" -> { path.moveTo(x(t[i + 1]), y(t[i + 2])); i += 3 }
                "L" -> { path.lineTo(x(t[i + 1]), y(t[i + 2])); i += 3 }
                "Q" -> { path.quadTo(x(t[i + 1]), y(t[i + 2]), x(t[i + 3]), y(t[i + 4])); i += 5 }
                "C" -> {
                    path.cubicTo(
                        x(t[i + 1]), y(t[i + 2]), x(t[i + 3]), y(t[i + 4]),
                        x(t[i + 5]), y(t[i + 6])
                    )
                    i += 7
                }
                "Z" -> { path.close(); i += 1 }
                else -> i += 1
            }
        }
        return path
    }

    /** 把归一化中线映射到目标矩形，使用二次贝塞尔平滑成顺滑的书写路径。 */
    fun buildMedian(median: List<PointF>, rect: RectF): Path {
        val path = Path()
        if (median.isEmpty()) return path
        val mapped = median.map {
            PointF(rect.left + it.x * rect.width(), rect.top + it.y * rect.height())
        }
        path.moveTo(mapped[0].x, mapped[0].y)
        if (mapped.size == 2) {
            path.lineTo(mapped[1].x, mapped[1].y)
            return path
        }
        for (i in 1 until mapped.size - 1) {
            val mx = (mapped[i].x + mapped[i + 1].x) / 2f
            val my = (mapped[i].y + mapped[i + 1].y) / 2f
            path.quadTo(mapped[i].x, mapped[i].y, mx, my)
        }
        val last = mapped.last()
        path.lineTo(last.x, last.y)
        return path
    }
}

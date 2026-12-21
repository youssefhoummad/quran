package com.yousef.quran

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import org.json.JSONObject

/**
 * The printed mushaf page, drawn from the KFGQPC Warsh page-glyph fonts.
 *
 * The page is the printed page's own geometry: 571 x 814, a 476 px column ending at x = 550,
 * body type 29.2 px, and per page the first line's centre and the pitch measured off the printed
 * page. A line is drawn at the font's natural advances and the finished line is scaled
 * horizontally - the glyph shapes and the advances narrow together, so the joins inside a word
 * stay exactly as the font drew them. Nothing is scaled vertically.
 *
 * Lines that are short (the end of a surah) are centred instead of justified, and Al-Fatiha and
 * the opening of Al-Baqara are centred throughout. The basmala is one step larger than the verses,
 * condensed with the same factor, centred alone on its line.
 */
object MushafPages {

    class Item(val basmala: Boolean, val glyphs: String)

    class Page(
        val number: Int,
        val fontRange: Int,
        val top: Float,
        val pitch: Float,
        val items: List<Item>,
    )

    private var pages: List<Page>? = null
    private var layout: JSONObject? = null
    private val faces = HashMap<Int, Typeface>()

    private const val ASSET = "mushaf-pages.json"
    private const val BASMALA = '\uF8DD'

    @Synchronized
    fun load(context: Context) {
        if (pages != null) return
        val text = context.assets.open(ASSET).bufferedReader().use { it.readText() }
        val doc = JSONObject(text)
        layout = doc.getJSONObject("layout")
        val arr = doc.getJSONArray("pages")
        val list = ArrayList<Page>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val raw = o.getJSONArray("i")
            val items = ArrayList<Item>(raw.length())
            for (j in 0 until raw.length()) {
                val s = raw.getString(j)
                items.add(if (s == "B") Item(true, BASMALA.toString()) else Item(false, s))
            }
            list.add(Page(o.getInt("p"), o.getInt("f"), o.getDouble("top").toFloat(),
                o.getDouble("pitch").toFloat(), items))
        }
        pages = list
    }

    fun page(number: Int): Page? = pages?.getOrNull(number - 1)

    fun pageCount(): Int = pages?.size ?: 0

    fun face(context: Context, range: Int): Typeface = synchronized(faces) {
        faces.getOrPut(range) {
            val name = "fonts/QCF4_Warsh_%02d_W.ttf".format(range.coerceIn(1, 50))
            Typeface.createFromAsset(context.assets, name)
        }
    }

    fun body(): Float = layout?.optDouble("body", 29.2)?.toFloat() ?: 29.2f
    fun basSize(): Float = layout?.optDouble("bas_size", 35.0)?.toFloat() ?: 35.0f
    fun lineScale(): Float = layout?.optDouble("line_scale", 0.918)?.toFloat() ?: 0.918f
    fun shortShare(): Float = layout?.optDouble("short_share", 0.80)?.toFloat() ?: 0.80f
    fun column(): Float = layout?.optDouble("width", 476.0)?.toFloat() ?: 476.0f
    fun rightEdge(): Float = layout?.optDouble("right", 550.0)?.toFloat() ?: 550.0f
    fun pageWidth(): Float = layout?.optDouble("page_w", 571.0)?.toFloat() ?: 571.0f
    fun pageHeight(): Float = layout?.optDouble("page_h", 814.0)?.toFloat() ?: 814.0f
    fun isCentredPage(p: Int): Boolean = p == 1 || p == 2
}

/**
 * One printed page, scaled to whatever space it is given. No reflow: the lines are the printed
 * lines and the words are where the printed page puts them.
 */
@Composable
fun MushafPageView(
    context: Context,
    pageNumber: Int,
    modifier: Modifier = Modifier,
) {
    MushafPages.load(context)
    val page = remember(pageNumber) { MushafPages.page(pageNumber) }
    if (page == null) return

    val face = remember(page.fontRange) { MushafPages.face(context, page.fontRange) }
    val body = remember(face) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = face
            textSize = MushafPages.body()
            color = android.graphics.Color.BLACK
        }
    }
    val bas = remember(face) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = face
            textSize = MushafPages.basSize()
            color = android.graphics.Color.BLACK
        }
    }

    Canvas(modifier = modifier) {
        val pw = MushafPages.pageWidth()
        val ph = MushafPages.pageHeight()
        val col = MushafPages.column()
        val right = MushafPages.rightEdge()
        val shortShare = MushafPages.shortShare()
        val scaleCentred = MushafPages.lineScale()
        val centredPage = MushafPages.isCentredPage(pageNumber)
        val sx = size.width / pw
        val sy = size.height / ph
        drawIntoCanvas { canvas ->
            val nc = canvas.nativeCanvas
            nc.save()
            nc.scale(sx, sy)
            for ((i, item) in page.items.withIndex()) {
                val yc = page.top + i * page.pitch
                if (item.basmala) {
                    val w = bas.measureText(item.glyphs)
                    nc.save()
                    nc.scale(scaleCentred, 1f)
                    nc.drawText(item.glyphs, (pw / scaleCentred - w) / 2f,
                        yc - (bas.ascent() + bas.descent()) / 2f, bas)
                    nc.restore()
                    continue
                }
                val glyphs = item.glyphs
                var total = 0f
                for (ch in glyphs) total += body.measureText(ch.toString())
                val centred = centredPage || total < shortShare * col
                val factor = if (centred) scaleCentred else col / total
                val width = total * factor
                val left = if (centred) (pw - width) / 2f else right - width
                nc.save()
                nc.translate(left, 0f)
                nc.scale(factor, 1f)
                var x = 0f
                val baseline = yc - (body.ascent() + body.descent()) / 2f
                for (ch in glyphs) {
                    val s = ch.toString()
                    nc.drawText(s, x, baseline, body)
                    x += body.measureText(s)
                }
                nc.restore()
            }
            nc.restore()
        }
    }
}

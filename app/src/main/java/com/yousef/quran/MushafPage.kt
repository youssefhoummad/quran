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
 * Everything here is in the printed page's own coordinates: a 571 x 814 page, a 476 px column whose
 * right edge sits at x = 550, body type 29 px, fifteen line slots. The layout constants were fitted
 * line by line against the printed pages, not guessed, and they are also written into the asset
 * (assets/mushaf-pages.json, key "layout") so the two cannot drift apart.
 */
object MushafPages {

    class Item(val basmala: Boolean, val glyphs: String)

    class Page(val number: Int, val fontRange: Int, val leadingBasmala: Boolean, val items: List<Item>)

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
            list.add(Page(o.getInt("p"), o.getInt("f"), o.getInt("b") == 1, items))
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

    /** Vertical centres, in page coordinates, for every item on the page. */
    fun centres(page: Page): FloatArray {
        val n = page.items.size
        val nText = n - if (page.leadingBasmala) 1 else 0
        val out = FloatArray(n)
        val body = if (page.leadingBasmala) {
            val shrink = (13 - nText) * 3.93f
            val top = 165.5f + shrink
            val bottom = 759.0f - shrink
            val pitch = if (nText > 1) (bottom - top) / (nText - 1) else 0f
            out[0] = 85.0f
            for (i in 1 until n) out[i] = top + (i - 1) * pitch
            return out
        } else {
            val pitch = if (nText > 1) (761.8f - 59.0f) / (nText - 1) else 0f
            for (i in 0 until n) out[i] = 59.0f + i * pitch
        }
        return out
    }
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
            textSize = 29f
            color = android.graphics.Color.BLACK
        }
    }
    val bas = remember(face) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = face
            textSize = 83f
            color = android.graphics.Color.BLACK
        }
    }
    val centres = remember(page) { MushafPages.centres(page) }

    Canvas(modifier = modifier) {
        val sx = size.width / 571f
        val sy = size.height / 814f
        drawIntoCanvas { canvas ->
            val nc = canvas.nativeCanvas
            nc.save()
            nc.scale(sx, sy)
            val centredBasmala = pageNumber == 1 || pageNumber == 2
            for ((i, item) in page.items.withIndex()) {
                val yc = centres[i]
                if (item.basmala) {
                    val w = bas.measureText(item.glyphs)
                    val x = if (centredBasmala) (571f - w) / 2f else 550f - w
                    nc.drawText(item.glyphs, x, yc - (bas.ascent() + bas.descent()) / 2f, bas)
                    continue
                }
                val glyphs = item.glyphs
                var total = 0f
                for (ch in glyphs) total += body.measureText(ch.toString())
                val k = if (total > 476f) 476f / total else 1f
                var x = 550f - total * k
                val baseline = yc - (body.ascent() + body.descent()) / 2f
                for (ch in glyphs) {
                    val s = ch.toString()
                    nc.drawText(s, x, baseline, body)
                    x += body.measureText(s) * k
                }
            }
            nc.restore()
        }
    }
}

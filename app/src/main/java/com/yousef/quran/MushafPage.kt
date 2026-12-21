package com.yousef.quran

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Typeface
import android.util.Log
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
 * The layout is the one the reference Warsh mushaf app uses, which he asked for by name: the page
 * fills the view, the margins and rows come from the view itself, one text size is chosen for the
 * whole page so the longest line fits, and every full line is stretched from the right margin to
 * fill the column exactly. The line division, the glyph strings and the page fonts are ours and
 * are untouched.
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
    private val logged = HashSet<Int>()

    private const val ASSET = "mushaf-pages.json"
    private const val BASMALA = '\uF8DD'
    private const val TAG = "MushafPage"
    private const val GRID_ROWS = 15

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

    fun fontAsset(range: Int): String = "fonts/QCF4_Warsh_%02d_W.ttf".format(range.coerceIn(1, 50))

    fun face(context: Context, range: Int): Typeface = synchronized(faces) {
        faces.getOrPut(range) { Typeface.createFromAsset(context.assets, fontAsset(range)) }
    }

    fun basSize(): Float = layout?.optDouble("bas_size", 35.0)?.toFloat() ?: 35.0f
    fun shortShare(): Float = layout?.optDouble("short_share", 0.80)?.toFloat() ?: 0.80f
    fun isCentredPage(p: Int): Boolean = p == 1 || p == 2

    private fun inkPaint(context: Context, range: Int, align: Paint.Align): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = face(context, range)
            color = android.graphics.Color.BLACK
            textAlign = align
        }

    /** The digits of the page number, as the mushaf prints them. */
    fun arabicDigits(n: Int): String {
        val sb = StringBuilder()
        for (c in n.toString()) sb.append(if (c in '0'..'9') ('\u0660' + (c - '0')) else c)
        return sb.toString()
    }

    /**
     * Draws one page into [nc], filling [width] x [height] - the whole view, no page rectangle and
     * no aspect ratio of its own.
     */
    fun drawPage(nc: AndroidCanvas, context: Context, pageNumber: Int, width: Float, height: Float) {
        load(context)
        val page = page(pageNumber) ?: return

        val w = width
        val h = height
        val mx = w * 0.05f
        val maxW = w - 2f * mx
        val top = h * 0.055f
        val bottom = h * 0.935f
        // A fixed grid of fifteen rows, counted from the top: a page with fewer lines keeps them at
        // the top and leaves the rest blank, exactly as his printed pages do (page 1 and page 604).
        val rows = GRID_ROWS
        val rowH = (bottom - top) / rows

        val right = inkPaint(context, page.fontRange, Paint.Align.RIGHT)
        val centre = inkPaint(context, page.fontRange, Paint.Align.CENTER)
        val bas = inkPaint(context, page.fontRange, Paint.Align.CENTER)

        // One size for the whole page: start tall and come down until the longest line fits.
        var size = rowH * 0.95f
        right.textSize = size
        var steps = 0
        while (steps < 300) {
            var fits = true
            for (item in page.items) {
                if (item.basmala) continue
                if (right.measureText(item.glyphs.reversed()) > maxW) {
                    fits = false
                    break
                }
            }
            if (fits) break
            size *= 0.97f
            right.textSize = size
            steps++
        }
        val converged = steps < 300

        val centredPage = isCentredPage(pageNumber)
        val shortShare = shortShare()
        var stretched = 0
        var centred = 0
        var basmalas = 0

        for ((i, item) in page.items.withIndex()) {
            val cy = top + i * rowH + rowH / 2f
            // the published glyph strings are in logical order; the page fonts are visual order,
            // so the run is reversed before it is set - exactly as the proof renderer did
            val line = item.glyphs.reversed()
            if (item.basmala) {
                var bs = rowH * 0.34f
                bas.textSize = bs
                var g = 0
                while (bas.measureText(line) > maxW * 0.92f && g < 200) {
                    bs *= 0.96f
                    bas.textSize = bs
                    g++
                }
                nc.drawText(line, w / 2f, cy + bs * 0.30f, bas)
                basmalas++
                continue
            }
            val baseline = cy + size * 0.32f
            val lineWidth = right.measureText(line)
            if (centredPage || lineWidth < shortShare * maxW) {
                centre.textSize = size
                nc.drawText(line, w / 2f, baseline, centre)
                centred++
            } else if (lineWidth > 0f) {
                nc.save()
                nc.scale(maxW / lineWidth, 1f, w - mx, baseline)
                nc.drawText(line, w - mx, baseline, right)
                nc.restore()
                stretched++
            }
        }

        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.BLACK
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT
            textSize = h * 0.022f
        }
        nc.drawText(arabicDigits(pageNumber), w / 2f, h * 0.968f, numPaint)

        val logOnce = synchronized(logged) { logged.add(pageNumber) }
        if (logOnce) {
            val version = runCatching {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName
            }.getOrNull() ?: "?"
            Log.i(TAG, "draw v=$version page=$pageNumber font=${fontAsset(page.fontRange)} " +
                "grid=$rows lines=${page.items.size} size=%.2f steps=$steps converged=$converged rowH=%.2f " +
                "stretched=$stretched centred=$centred basmala=$basmalas canvas=${width.toInt()}x${height.toInt()}"
                    .format(size, rowH))
        }
    }
}

@Composable
fun MushafPageView(
    context: Context,
    pageNumber: Int,
    modifier: Modifier = Modifier,
) {
    MushafPages.load(context)
    val page = remember(pageNumber) { MushafPages.page(pageNumber) }
    if (page == null) return

    Canvas(modifier = modifier) {
        drawIntoCanvas { canvas ->
            MushafPages.drawPage(canvas.nativeCanvas, context, pageNumber, size.width, size.height)
        }
    }
}

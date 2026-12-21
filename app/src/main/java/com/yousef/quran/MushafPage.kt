package com.yousef.quran

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Rect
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
 * A line is not drawn straight onto the page: it is set at the font's natural advances into its own
 * small bitmap, the bitmap is cropped to the line's ink and scaled horizontally as a picture, and
 * that picture is placed on the page. This is exactly how the approved proof renders were made -
 * the joins inside a word are the font's own, and the horizontal scale is applied once, to the
 * finished line, never to the glyphs one by one.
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
    private val paints = HashMap<Int, Array<Paint>>()
    private val lineCache = HashMap<Long, Bitmap>()
    private val logged = HashSet<Int>()

    private const val ASSET = "mushaf-pages.json"
    private const val BASMALA = '\uF8DD'
    private const val TAG = "MushafPage"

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

    fun body(): Float = layout?.optDouble("body", 29.2)?.toFloat() ?: 29.2f
    fun basSize(): Float = layout?.optDouble("bas_size", 35.0)?.toFloat() ?: 35.0f
    fun lineScale(): Float = layout?.optDouble("line_scale", 0.918)?.toFloat() ?: 0.918f
    fun shortShare(): Float = layout?.optDouble("short_share", 0.80)?.toFloat() ?: 0.80f
    fun column(): Float = layout?.optDouble("width", 476.0)?.toFloat() ?: 476.0f
    fun rightEdge(): Float = layout?.optDouble("right", 550.0)?.toFloat() ?: 550.0f
    fun pageWidth(): Float = layout?.optDouble("page_w", 571.0)?.toFloat() ?: 571.0f
    fun pageHeight(): Float = layout?.optDouble("page_h", 814.0)?.toFloat() ?: 814.0f
    fun isCentredPage(p: Int): Boolean = p == 1 || p == 2

    private fun paintsFor(context: Context, range: Int): Array<Paint> = synchronized(paints) {
        paints.getOrPut(range) {
            val f = face(context, range)
            val b = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = f
                textSize = body()
                color = android.graphics.Color.BLACK
            }
            val s = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = f
                textSize = basSize()
                color = android.graphics.Color.BLACK
            }
            arrayOf(b, s)
        }
    }

    /** The line set at natural advances, cropped to its ink. Cached per text and paint size. */
    fun lineBitmap(text: String, paint: Paint, key: Long): Bitmap = synchronized(lineCache) {
        lineCache.getOrPut(key) {
            val box = Rect()
            paint.getTextBounds(text, 0, text.length, box)
            val w = (box.width() + 4).coerceAtLeast(1)
            val h = (box.height() + 4).coerceAtLeast(1)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val c = AndroidCanvas(bmp)
            c.drawText(text, 2f - box.left, 2f - box.top, paint)
            bmp
        }
    }

    /**
     * Draws one page into [nc] filling [width] x [height]. This is the whole of the printed-page
     * drawing, and it is the only place it happens - the composable below calls it, and so does the
     * instrumented screenshot test, so a screenshot proves what the app itself draws.
     */
    fun drawPage(
        nc: AndroidCanvas,
        context: Context,
        pageNumber: Int,
        width: Float,
        height: Float,
        uniform: Boolean = true,
    ) {
        load(context)
        val page = page(pageNumber) ?: return
        val p = paintsFor(context, page.fontRange)
        val body = p[0]
        val bas = p[1]

        val pw = pageWidth()
        val ph = pageHeight()
        val col = column()
        val right = rightEdge()
        val shortShare = shortShare()
        val scaleCentred = lineScale()
        val centredPage = isCentredPage(pageNumber)
        // One factor for both axes. Scaling x and y separately (width/571 vs height/814) stretches the
        // page on a tall phone - 1080x2400 gave 1.89 across and 2.95 down, so every word came out thin
        // and tall and the lines crowded. The page keeps its printed 571:814 shape and is centred.
        val s = if (uniform) minOf(width / pw, height / ph) else width / pw
        val ox = if (uniform) (width - pw * s) / 2f else 0f
        val oy = if (uniform) (height - ph * s) / 2f else 0f
        val sy = if (uniform) s else height / ph

        val logOnce = synchronized(logged) { logged.add(pageNumber * 10 + if (uniform) 0 else 1) }
        if (logOnce) {
            val version = runCatching {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName
            }.getOrNull() ?: "?"
            Log.i(TAG, "draw v=$version page=$pageNumber font=${fontAsset(page.fontRange)} " +
                "typeface=${body.typeface} body=${body.textSize} lines=${page.items.size} " +
                "canvas=${width.toInt()}x${height.toInt()} uniform=$uniform scale=%.3f sy=%.3f".format(s, sy))
        }

        nc.save()
        nc.translate(ox, oy)
        nc.scale(s, sy)
        for ((i, item) in page.items.withIndex()) {
            val yc = page.top + i * page.pitch
            val paint = if (item.basmala) bas else body
            // the published glyph strings are in logical order; the page fonts are visual order,
            // so the run is reversed before it is set - exactly as the proof renderer did
            val text = item.glyphs.reversed()
            val key = (text.hashCode().toLong() shl 24) xor (paint.textSize.toLong() shl 12) xor page.fontRange.toLong()
            val bmp = lineBitmap(text, paint, key)
            val full = !item.basmala && !centredPage && bmp.width >= shortShare * col
            val target = if (full) col else bmp.width * scaleCentred
            val left = if (full) right - target else (pw - target) / 2f
            val dst = android.graphics.RectF(left, yc - bmp.height / 2f, left + target, yc + bmp.height / 2f)
            nc.drawBitmap(bmp, null, dst, null)
        }
        nc.restore()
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

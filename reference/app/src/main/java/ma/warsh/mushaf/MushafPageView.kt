package ma.warsh.mushaf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import kotlin.math.max

/**
 * رسم صفحة من مصحف ورش بخط الصفحة الخاص بها (خطوط وحي).
 * الأسطر تأتي من pages.json معكوسة أصلا (ترتيب بصري من اليمين إلى اليسار)
 * لذلك ترسم مباشرة بـ drawText مع محاذاة إلى اليمين.
 */
class MushafPageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val bgColor = Color.parseColor("#FFFDF6")
    private val inkColor = Color.parseColor("#151515")
    private val numColor = Color.parseColor("#8A6A2A")
    private val borderColor = Color.parseColor("#B08A3E")

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkColor
        textAlign = Paint.Align.RIGHT
    }
    private val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkColor
        textAlign = Paint.Align.CENTER
    }
    private val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = numColor
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = borderColor
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    private var pageNumber: Int = 0
    private var lines: List<String> = emptyList()
    private var centeredLineIndices: Set<Int> = emptySet()
    private var pageTypeface: Typeface? = null
    private var basmalaTypeface: Typeface? = null

    fun setPage(page: Int, lines: List<String>, centeredLineIndices: Set<Int>, pageTf: Typeface, bsmlTf: Typeface) {
        this.pageNumber = page
        this.lines = lines
        this.centeredLineIndices = centeredLineIndices
        this.pageTypeface = pageTf
        this.basmalaTypeface = bsmlTf
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        canvas.drawColor(bgColor)

        val inset = w * 0.03f
        canvas.drawRect(inset, inset, w - inset, h - inset, borderPaint)

        if (pageNumber == 0 || pageTypeface == null || lines.isEmpty()) return

        val mx = w * 0.05f
        val maxW = w - 2f * mx
        val top = h * 0.055f
        val bottom = h * 0.935f
        val n = max(lines.size, 1)
        val rowH = (bottom - top) / n

        // حجم الخط: أكبر حجم تجي فيه أطول سطر داخل العرض المتاح
        textPaint.typeface = pageTypeface
        var size = rowH * 0.95f
        textPaint.textSize = size
        var guard = 0
        while (guard < 300) {
            var fits = true
            for (ln in lines) {
                if (ln != BASMALA && textPaint.measureText(ln) > maxW) {
                    fits = false
                    break
                }
            }
            if (fits) break
            size *= 0.97f
            textPaint.textSize = size
            guard++
        }

        var i = 0
        for (ln in lines) {
            val cy = top + i * rowH + rowH / 2f
            if (ln == BASMALA) {
                centerPaint.typeface = basmalaTypeface
                var bs = rowH * 0.34f
                centerPaint.textSize = bs
                var g2 = 0
                while (centerPaint.measureText(BASMALA_GLYPH) > maxW * 0.92f && g2 < 200) {
                    bs *= 0.96f
                    centerPaint.textSize = bs
                    g2++
                }
                canvas.drawText(BASMALA_GLYPH, w / 2f, cy + bs * 0.30f, centerPaint)
            } else {
                val baseline = cy + size * 0.32f
                if (i in centeredLineIndices) {
                    centerPaint.typeface = pageTypeface
                    centerPaint.textSize = size
                    centerPaint.textAlign = Paint.Align.CENTER
                    canvas.drawText(ln, w / 2f, baseline, centerPaint)
                } else {
                    val lineWidth = textPaint.measureText(ln)
                    if (lineWidth > 0f) {
                        val stretchX = maxW / lineWidth
                        canvas.save()
                        canvas.scale(stretchX, 1f, w - mx, baseline)
                        canvas.drawText(ln, w - mx, baseline, textPaint)
                        canvas.restore()
                    }
                }
            }
            i++
        }

        numPaint.textSize = h * 0.022f
        canvas.drawText(arabicDigits(pageNumber), w / 2f, h * 0.968f, numPaint)
    }

    companion object {
        const val BASMALA = "b"
        const val BASMALA_GLYPH = "\uF8DC"

        fun arabicDigits(n: Int): String {
            val sb = StringBuilder()
            for (c in n.toString()) {
                sb.append(if (c in '0'..'9') ('\u0660' + (c - '0')) else c)
            }
            return sb.toString()
        }
    }
}

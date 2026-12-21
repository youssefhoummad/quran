package com.yousef.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * Draws the printed pages with the app's own drawing code on the device and writes them out as PNG,
 * so what we look at is what the device's renderer produces, not a desktop replica.
 */
@RunWith(AndroidJUnit4::class)
class PageShotsTest {

    @Test
    fun shootPages() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val dm = ctx.resources.displayMetrics
        val w = dm.widthPixels.toFloat()
        val h = dm.heightPixels.toFloat()
        val out = ctx.getExternalFilesDir(null) ?: File("/data/local/tmp")
        out.mkdirs()
        Log.i("MushafPage", "SHOT start ${w.toInt()}x${h.toInt()} density=${dm.densityDpi} dir=${out.absolutePath}")
        for (p in intArrayOf(1, 2, 4, 604)) {
            for (uniform in booleanArrayOf(true, false)) {
                val bmp = Bitmap.createBitmap(w.toInt(), h.toInt(), Bitmap.Config.ARGB_8888)
                val c = Canvas(bmp)
                c.drawColor(android.graphics.Color.WHITE)
                MushafPages.drawPage(c, ctx, p, w, h, uniform)
                val name = if (uniform) "page-$p.png" else "page-$p-before.png"
                val f = File(out, name)
                FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                Log.i("MushafPage", "SHOT page=$p uniform=$uniform file=${f.absolutePath} size=${bmp.width}x${bmp.height}")
            }
        }
    }
}

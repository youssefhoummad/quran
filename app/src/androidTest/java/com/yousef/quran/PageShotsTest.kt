package com.yousef.quran

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Environment
import android.provider.MediaStore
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
 *
 * The pictures go into Pictures/quran-shots through MediaStore as well as into the app's own files,
 * because the test runner uninstalls the app when it finishes and that takes its private folders
 * with it.
 */
@RunWith(AndroidJUnit4::class)
class PageShotsTest {

    @Test
    fun shootPages() {
        val inst = InstrumentationRegistry.getInstrumentation()
        val ctx = inst.targetContext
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
                FileOutputStream(File(out, name)).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                val published = publish(ctx, bmp, name)
                Log.i("MushafPage", "SHOT page=$p uniform=$uniform file=${out.absolutePath}/$name published=$published")
                bmp.recycle()
            }
        }
    }

    /** Copies the picture into Pictures/quran-shots, which outlives the app being uninstalled. */
    private fun publish(ctx: android.content.Context, bmp: Bitmap, name: String): String {
        return runCatching {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/quran-shots")
            }
            val uri = ctx.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@runCatching "no-uri"
            ctx.contentResolver.openOutputStream(uri).use { stream ->
                if (stream == null) return@runCatching "no-stream"
                bmp.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            uri.toString()
        }.getOrElse { "failed:${it.message}" }
    }
}

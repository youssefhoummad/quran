package com.yousef.quran

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * A picture of page 25 in the continuous reading mode, taken from the real rendered screen after the pagination has landed,
 * with the page's own line counter visible. Written to /downloads so it can be looked at.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RenderPage25Test {

    @get:Rule(order = 0)
    val prefs: TestRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                PageLinesProbe.sync = false
                // These tests exercise the cutting path itself, so they start with no saved pages.
                // The probe is a process-wide object: clear what an earlier test in the same sandbox recorded.
                PageLinesProbe.pagesTotal = -1
                PageLinesProbe.generation = 0
                PageLinesProbe.lines.clear()
                PageLinesProbe.gen.clear()
                PageLinesProbe.textStart.clear()
                PageLinesProbe.textLen.clear()
                PageLinesProbe.drawnWidth.clear()
                PageLinesProbe.hasBanner.clear()
                val ctx = ApplicationProvider.getApplicationContext<Context>()
                ctx.getSharedPreferences("quran_settings", Context.MODE_PRIVATE).edit()
                    .putInt("last_page", 25)
                    .putInt("last_surah", 2)
                    .putInt("last_ayah", 0)
                    .putInt("last_hizb", 2)
                    .putString("last_mode", "الصفحة")
                    .putString("scroll_mode", "vertical")
                    .commit()
                base.evaluate()
            }
        }
    }

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun pageTwentyFiveAsItIsDrawn() {
        val started = System.currentTimeMillis()
        val deadline = started + 180_000
        while (System.currentTimeMillis() < deadline && PageLinesProbe.pagesTotal < 30) {
            Thread.sleep(200)
            rule.waitForIdle()
        }
        rule.waitForIdle()
        println("RENDER paginationMs=${System.currentTimeMillis() - started} pagesTotal=${PageLinesProbe.pagesTotal}")

        // The continuous list: bring page 25 (index 24) to the top.
        rule.onNode(hasScrollToIndexAction()).performScrollToIndex(24)
        rule.waitForIdle()
        Thread.sleep(500)
        rule.waitForIdle()

        println("RENDER page25 drawnLines=${PageLinesProbe.lines[25]} gen=${PageLinesProbe.gen[25]} current=${PageLinesProbe.generation}")
        println("RENDER page25 start=${PageLinesProbe.textStart[25]}")
        println("RENDER page25 textLen=${PageLinesProbe.textLen[25]}")
        println("RENDER laidOut=${PageLinesProbe.lines.toSortedMap()}")

        // Draw the activity's own view tree onto a bitmap: the same pixels the screen shows.
        val view = rule.activity.window.decorView
        println("RENDER viewSize=${view.width}x${view.height}")
        val bitmap = Bitmap.createBitmap(
            view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888
        )
        val canvas = android.graphics.Canvas(bitmap)
        view.draw(canvas)
        val out = File("/downloads/render-0.1.47-page25.png")
        FileOutputStream(out).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        println("RENDER saved=${out.absolutePath} ${bitmap.width}x${bitmap.height}")
    }
}

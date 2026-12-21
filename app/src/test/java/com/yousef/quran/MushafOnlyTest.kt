package com.yousef.quran

import android.content.Context
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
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

/** The reader is back on the mushaf's own pages: 604 of them, no counter, no repagination. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MushafOnlyTest {

    @get:Rule(order = 0)
    val prefs: TestRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                PageLinesProbe.lines.clear(); PageLinesProbe.pageFirst.clear(); PageLinesProbe.pageLast.clear()
                ApplicationProvider.getApplicationContext<Context>()
                    .getSharedPreferences("quran_settings", Context.MODE_PRIVATE).edit()
                    .putInt("last_page", 10).putInt("last_surah", 2).putInt("last_ayah", 61)
                    .putInt("last_hizb", 1).putString("last_mode", "الصفحة").putString("scroll_mode", "vertical")
                    .commit()
                base.evaluate()
            }
        }
    }

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mushafPagesAndNoCounter() {
        rule.mainClock.autoAdvance = true
        val start = System.currentTimeMillis()
        val d1 = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d1 && (PageLinesProbe.lines[10] ?: 0) == 0) { Thread.sleep(20); rule.waitForIdle() }
        val firstTextMs = System.currentTimeMillis() - start
        println("MUSHAF firstTextMs=$firstTextMs page10First=${PageLinesProbe.pageFirst[10]} lines=${PageLinesProbe.lines[10]}")
        val v = rule.activity.window.decorView
        val bmp = android.graphics.Bitmap.createBitmap(v.width.coerceAtLeast(1), v.height.coerceAtLeast(1), android.graphics.Bitmap.Config.ARGB_8888)
        v.draw(android.graphics.Canvas(bmp))
        FileOutputStream(File("/downloads/render-0.1.55-page10.png")).use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        val counterNodes = rule.onAllNodesWithText("سطرا", substring = true).fetchSemanticsNodes().size

        rule.onNode(hasScrollToIndexAction()).performScrollToIndex(603)
        val d2 = System.currentTimeMillis() + 30_000
        while (System.currentTimeMillis() < d2 && (PageLinesProbe.lines[604] ?: 0) == 0) { Thread.sleep(20); rule.waitForIdle() }
        println("MUSHAF lastPageLines=${PageLinesProbe.lines[604]} counterNodes=$counterNodes")

        org.junit.Assert.assertEquals("page 10 of the mushaf starts at 2:61", "2:61", PageLinesProbe.pageFirst[10])
        org.junit.Assert.assertTrue("page 10 drew lines", (PageLinesProbe.lines[10] ?: 0) > 0)
        org.junit.Assert.assertEquals("no line counter on screen", 0, counterNodes)
        org.junit.Assert.assertTrue("the mushaf's last page (604) exists", (PageLinesProbe.lines[604] ?: 0) > 0)
    }
}

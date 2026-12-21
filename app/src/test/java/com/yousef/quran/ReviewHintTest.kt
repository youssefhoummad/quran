package com.yousef.quran

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * «مراجعة الحفظ»: a verse she taps opens on its own in a faint ink, a second tap hides it again, and the faint ink is the
 * page's own colour held back - light enough to read as a hint rather than the answer.
 */
class ReviewHintTest {

    private fun ayah(number: Int) = Ayah(surah = 4, surahName = "النساء", number = number, text = "", page = 100, hizb = 7)

    @Test
    fun aHiddenVerseOpensOnItsOwn() {
        assertEquals(setOf(ayah(135)), revealOnTap(emptySet(), ayah(135), hiddenNow = true))
    }

    @Test
    fun aSecondTapHidesItAgain() {
        assertEquals(emptySet<Ayah>(), revealOnTap(setOf(ayah(135)), ayah(135), hiddenNow = false))
    }

    @Test
    fun anotherVerseOpensBesideTheFirst() {
        assertEquals(setOf(ayah(135), ayah(136)), revealOnTap(setOf(ayah(135)), ayah(136), hiddenNow = true))
    }

    @Test
    fun aVerseThatWasNotHiddenIsLeftAlone() {
        // Already read, or outside this review: a tap changes nothing, so the tap still reaches the reader chrome.
        assertEquals(setOf(ayah(135)), revealOnTap(setOf(ayah(135)), ayah(140), hiddenNow = false))
        assertEquals(emptySet<Ayah>(), revealOnTap(emptySet(), ayah(140), hiddenNow = false))
    }

    @Test
    fun theFaintInkIsThePageInkHeldBack() {
        val ink = Color(0xFFF9F9F9)
        val faint = faintInk(ink)
        assertEquals(ink.red, faint.red, 0f)
        assertEquals(ink.green, faint.green, 0f)
        assertEquals(ink.blue, faint.blue, 0f)
        assertEquals(FAINT_INK_ALPHA, faint.alpha, 0.01f)
        assertTrue("dim enough to read as a hint, not as the page", faint.alpha < 0.6f)
        assertTrue("still readable, not blind", faint.alpha > 0.3f)
    }
}

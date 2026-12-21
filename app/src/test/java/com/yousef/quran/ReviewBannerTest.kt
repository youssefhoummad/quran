package com.yousef.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The review card: its line on screen moves in steps of five words instead of on every word, and its accessibility text does
 * not follow the words at all - a line that changes with every word is read aloud with every word.
 */
class ReviewBannerTest {

    @Test
    fun theCountMovesInStepsOfFive() {
        assertEquals(138, steppedCount(shown = -1, actual = 138))   // first value: take it as it is
        assertEquals(138, steppedCount(shown = 138, actual = 137))
        assertEquals(138, steppedCount(shown = 138, actual = 134))
        assertEquals(133, steppedCount(shown = 138, actual = 133))  // five words later
        assertEquals(133, steppedCount(shown = 133, actual = 134))  // a word coming back does not rewrite the line
        assertEquals(133, steppedCount(shown = 133, actual = 129))
        assertEquals(128, steppedCount(shown = 133, actual = 128))
    }

    @Test
    fun aBigJumpShowsAtOnce() {
        // Opening a verse of thirty-seven words must not leave the line lying about how much is left.
        assertEquals(101, steppedCount(shown = 138, actual = 101))
        assertEquals(0, steppedCount(shown = 40, actual = 0))
    }

    @Test
    fun theSpokenSentenceDoesNotFollowTheWords() {
        // The sentence a screen reader gets is fixed for the whole review, so nothing in the accessibility tree changes
        // while she recites; the moments worth hearing are announced explicitly instead.
        assertTrue(REVIEW_CARD_LABEL.isNotBlank())
        assertFalse("no count in the spoken sentence", REVIEW_CARD_LABEL.any { it in "٠١٢٣٤٥٦٧٨٩" })
        assertFalse("no count in the spoken sentence", REVIEW_CARD_LABEL.any { it in "0123456789" })
        assertTrue("it still says what the card is for", REVIEW_CARD_LABEL.contains("مراجعة الحفظ"))
    }
}

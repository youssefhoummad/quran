package com.yousef.quran

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OffScriptTest {
    private val t = MatchThresholds(minLength = 3, editsShort = 1, editsLong = 2, prefix = true, phonetic = false, gapWrong = GapWrong.WhenIgnored)
    private val nas = listOf(
        Ayah(114, "الناس", 1, "قل أعوذ برب الناس", 604, 60),
        Ayah(114, "الناس", 2, "ملك الناس", 604, 60),
        Ayah(114, "الناس", 3, "إله الناس", 604, 60),
        Ayah(114, "الناس", 4, "من شر الوسواس الخناس", 604, 60),
        Ayah(114, "الناس", 5, "الذي يوسوس في صدور الناس", 604, 60),
    )
    private val words = pageWordSpans(nas)

    @Test fun jumpToAnotherSurahIsFlagged() {
        val spoken = wordsOf("قل أعوذ برب الناس ملك الناس ومن شر حاسد إذا حسد")
        assertTrue(isOffScript(words, 0, spoken, t))
    }

    @Test fun correctRecitationIsNotFlagged() {
        val spoken = wordsOf("قل أعوذ برب الناس ملك الناس إله الناس")
        assertFalse(isOffScript(words, 0, spoken, t))
    }
}

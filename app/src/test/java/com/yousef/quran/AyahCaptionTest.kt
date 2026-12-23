package com.yousef.quran

import org.junit.Assert.assertEquals
import org.junit.Test

// Al-Fatiha's basmala is ayah 0 in the data, so it is named in the search results and in the peek window, not numbered.
class AyahCaptionTest {
    @Test fun theBasmalaRecordIsNamedNotNumbered() {
        assertEquals("البسملة", ayahCaption(Ayah(1, "الفاتحة", 0, "بسم الله الرحمن الرحيم", 1, 1)))
        assertEquals("الآية 7", ayahCaption(Ayah(1, "الفاتحة", 7, "صراط الذين", 1, 1)))
    }
}

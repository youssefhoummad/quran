package com.yousef.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// The listening-range estimate (ListenRange.kt): fractions of a surah's file from the text length of its ayat.
class ListenRangeTest {

    private fun ayah(surah: Int, number: Int, text: String, page: Int = 1) =
        Ayah(surah, "س", number, text, page, 1)

    // A tiny surah of four equal-length ayahs, so each spans a quarter of the file.
    private val surah = listOf(
        ayah(1, 1, "aaaa"),
        ayah(1, 2, "bbbb"),
        ayah(1, 3, "cccc"),
        ayah(1, 4, "dddd"),
    )

    @Test
    fun wholeSurahSpansTheWholeFile() {
        val (f, t) = rangeFractions(surah, 1, 1, 4)
        assertEquals(0.0, f, 1e-9)
        assertEquals(1.0, t, 1e-9)
    }

    @Test
    fun equalAyahsTakeEqualShares() {
        val (f, t) = rangeFractions(surah, 1, 2, 2)
        assertEquals(0.25, f, 1e-9)
        assertEquals(0.5, t, 1e-9)
    }

    @Test
    fun reversedRangeReadsFromTheSmallerAyah() {
        val (f, t) = rangeFractions(surah, 1, 4, 3)
        assertEquals(0.5, f, 1e-9)
        assertEquals(1.0, t, 1e-9)
    }

    @Test
    fun spacesDoNotCountTowardTheShare() {
        val spaced = listOf(ayah(2, 1, "aa aa"), ayah(2, 2, "aaaa"))
        val (f, t) = rangeFractions(spaced, 2, 1, 1)
        assertEquals(0.0, f, 1e-9)
        assertEquals(0.5, t, 1e-9)
    }

    @Test
    fun unknownSurahPlaysTheWholeFile() {
        val (f, t) = rangeFractions(surah, 99, 1, 7)
        assertEquals(0.0, f, 1e-9)
        assertEquals(1.0, t, 1e-9)
    }

    @Test
    fun pageSplitBetweenTwoSurahsGivesTwoOrderedSegments() {
        val s1 = listOf(
            ayah(1, 1, "aaaa", page = 1),
            ayah(1, 2, "bbbb", page = 1),
            ayah(1, 3, "cccc", page = 7),
            ayah(1, 4, "dddd", page = 7),
        )
        val s2 = listOf(
            ayah(2, 0, "بسم", page = 7),
            ayah(2, 1, "xxxx", page = 7),
        )
        val segs = pageSegments(s1 + s2, 7)
        assertEquals(2, segs.size)
        assertEquals(1, segs[0].surah)
        assertEquals(2, segs[1].surah)
        // The first surah's part starts at ayah 3 of 4, the second surah's part starts at the file's beginning.
        assertEquals(0.5, segs[0].fromFraction, 1e-9)
        assertEquals(1.0, segs[0].toFraction, 1e-9)
        assertTrue(segs[1].fromFraction < segs[1].toFraction)
    }
}

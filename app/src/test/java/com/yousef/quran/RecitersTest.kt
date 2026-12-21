package com.yousef.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// The reciter list (Reciters.kt): Warsh only, every entry downloadable with the same file pattern, and the
// historic default stays available so the files already on her phone keep working.
class RecitersTest {

    @Test
    fun keysAreUniqueAndDefaultExists() {
        assertEquals(RECITERS.size, RECITERS.map { it.key }.distinct().size)
        assertTrue(RECITERS.any { it.key == DEFAULT_RECITER_KEY })
    }

    @Test
    fun everyReciterDownloadsWithTheSurahNumberPattern() {
        for (r in RECITERS) {
            assertTrue(r.key, r.baseUrl.startsWith("https://"))
            assertTrue(r.key, r.baseUrl.endsWith("/"))
            assertTrue(r.key, r.url(1).endsWith("/001.mp3"))
            assertTrue(r.key, r.url(114).endsWith("/114.mp3"))
            assertTrue(r.key, r.missingSurahs.all { it in 1..114 })
        }
    }

    @Test
    fun unknownAndMissingKeysFallBackToTheDefault() {
        assertEquals(DEFAULT_RECITER_KEY, reciterByKey(null).key)
        assertEquals(DEFAULT_RECITER_KEY, reciterByKey("no-such-reciter").key)
        assertEquals(DEFAULT_RECITER_KEY, reciterByKey("").key)
    }

    @Test
    fun noReciterClaimsAyahTimingYet() {
        // The custom listening range stays behind the "unavailable" note until a reciter with real per-ayah
        // timing data joins the list and flips the flag.
        for (r in RECITERS) assertTrue(r.key, !r.hasAyahTiming)
        assertTrue(!Reciter("test", "تجربة", "https://example.com/").hasAyahTiming)
    }

    @Test
    fun theDefaultReciterKeepsHisKnownGaps() {
        // The historic reciter's server lacks المائدة، الأنعام and فصلت: the app refuses those with a clear note.
        val d = RECITERS.first { it.key == DEFAULT_RECITER_KEY }
        assertEquals(setOf(5, 6, 41), d.missingSurahs)
        for (r in RECITERS.filter { it.key != DEFAULT_RECITER_KEY }) {
            assertTrue(r.key, r.missingSurahs.isEmpty())
        }
    }
}

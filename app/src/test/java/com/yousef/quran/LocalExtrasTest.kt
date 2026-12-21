package com.yousef.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.zip.GZIPInputStream

/**
 * The word-gloss and surah-theme assets, checked without a device: the folding that joins a tapped
 * mushaf word to its source key, and the two shipped files themselves.
 */
class LocalExtrasTest {
    private fun text(name: String): String {
        val file = File("src/main/assets/$name")
        assertTrue("missing asset $name", file.isFile)
        return GZIPInputStream(file.inputStream()).bufferedReader().readText()
    }

    @Test
    fun foldsTheWarshSpellingToTheSourceKey() {
        // The mushaf writes the alif of «ال» and the final ya as glyphs of its own; the source writes plain letters.
        assertEquals(listOf("الذين"), LocalExtras.foldWord("\u0870\u06ECلذِينَ"))
        assertEquals(listOf("في"), LocalExtras.foldWord("ف\u06D2"))
        assertEquals(listOf("الصلاه"), LocalExtras.foldWord("الصلوٰة"))
        assertEquals(listOf("الحياه"), LocalExtras.foldWord("الحيوٰة"))
        assertEquals(listOf("الزكاه"), LocalExtras.foldWord("الزكوٰة"))
        assertEquals(listOf("التوريه"), LocalExtras.foldWord("التورىٰة"))
        assertEquals(listOf("الدني"), LocalExtras.foldWord("الدُّنْيَا"))
        assertEquals(listOf("الم"), LocalExtras.foldWord("الٓمٓ"))
        assertEquals(emptyList<String>(), LocalExtras.foldWord("۝١"))
    }

    @Test
    fun surahAssetCoversEverySurah() {
        val json = text("surah-info.json.gz")
        for (surah in 1..114) {
            assertTrue("surah $surah missing from surah-info", json.contains("\"$surah\":{"))
        }
        assertTrue(json.contains("\"o\":\""))
        assertTrue(json.contains("\"p\":\""))
    }
}

package com.yousef.quran

import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

// Counts on the real Warsh corpus, so a change to the search rules cannot quietly lose results again.
// The numbers are the ayat that carry each word in the mushaf (quran.ws Warsh, madani-last).
// org.json is not available to unit tests, so the ayah texts are taken from the bundled file in order.
class SearchCorpusTest {
    private fun corpus(): List<Ayah> {
        val f = File("src/main/assets/warsh-quran.json")
        assumeTrue("bundled corpus not found from this working directory", f.exists())
        val raw = f.readText()
        val out = ArrayList<Ayah>()
        var i = 0
        while (true) {
            val at = raw.indexOf("\"text\": \"", i)
            if (at < 0) break
            var j = at + 9
            val sb = StringBuilder()
            while (j < raw.length && raw[j] != '"') {
                if (raw[j] == '\\' && j + 1 < raw.length) {
                    val e = raw[j + 1]
                    when (e) {
                        'u' -> { sb.append(raw.substring(j + 2, j + 6).toInt(16).toChar()); j += 6; continue }
                        'n' -> sb.append('\n')
                        't' -> sb.append('\t')
                        else -> sb.append(e)
                    }
                    j += 2
                    continue
                }
                sb.append(raw[j]); j++
            }
            out += Ayah(1, "", out.size + 1, sb.toString(), 1, 1)
            i = j + 1
        }
        return out
    }

    @Test fun countsForWordsWhoseRasmSpellingDiffersFromTyping() {
        val ayahs = corpus()
        // Before the fix these returned 0.
        assertEquals(61, QuranSearch.search(ayahs, "الصلاة").total)
        assertEquals(28, QuranSearch.search(ayahs, "الزكاة").total)
        assertEquals(64, QuranSearch.search(ayahs, "الحياة").total)
        assertEquals(16, QuranSearch.search(ayahs, "التوراة").total)
        assertEquals(7, QuranSearch.search(ayahs, "الربا").total)
        assertEquals(12, QuranSearch.search(ayahs, "اليتامى").total)
        assertEquals(143, QuranSearch.search(ayahs, "يا أيها").total)
        assertEquals(78, QuranSearch.search(ayahs, "شيئا").total)
    }

    @Test fun wordsThatAlreadyWorkedKeepTheirCounts() {
        val ayahs = corpus()
        assertEquals(10, QuranSearch.search(ayahs, "سورة").total)
        assertEquals(50, QuranSearch.search(ayahs, "القرآن").total)
        assertEquals(131, QuranSearch.search(ayahs, "موسى").total)
        assertEquals(1744, QuranSearch.search(ayahs, "الله").total)
        assertEquals(881, QuranSearch.search(ayahs, "الذين").total)
        assertEquals(425, QuranSearch.search(ayahs, "الأرض").total)
    }
}

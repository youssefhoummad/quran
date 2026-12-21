package com.yousef.quran

/** Strict structural checks for the Warsh Madani-last corpus, before it reaches UI or disk cache. */
internal object QuranDataValidator {
    const val EXPECTED_NUMBERED_AYAHS = 6214
    const val EXPECTED_RECORDS = 6215 // Includes the separate ayah 0 basmala record for Al-Fatiha.
    const val EXPECTED_PAGES = 604
    const val EXPECTED_HIZBS = 60

    // Numbered-ayah counts in the quran.ws Warsh edition (madani-last), observed 2026-12-05.
    internal val expectedAyahCounts = intArrayOf(
        7, 285, 200, 175, 122, 167, 206, 76, 130, 109,
        121, 111, 44, 54, 99, 128, 110, 105, 99, 134,
        111, 76, 119, 62, 77, 226, 95, 88, 69, 59,
        33, 30, 73, 54, 46, 82, 182, 86, 72, 84,
        53, 50, 89, 56, 36, 34, 39, 29, 18, 45,
        60, 47, 61, 55, 77, 99, 28, 21, 24, 13,
        14, 11, 11, 18, 12, 12, 31, 52, 52, 44,
        30, 28, 18, 55, 39, 31, 50, 40, 45, 42,
        29, 19, 36, 25, 22, 17, 19, 26, 32, 20,
        15, 21, 11, 8, 8, 20, 5, 8, 9, 11,
        10, 8, 3, 9, 5, 5, 6, 3, 6, 3,
        5, 4, 5, 6
    )

    fun validate(ayahs: List<Ayah>) {
        require(ayahs.size == EXPECTED_RECORDS) { "Expected $EXPECTED_RECORDS source records, got ${ayahs.size}" }
        require(expectedAyahCounts.size == 114 && expectedAyahCounts.sum() == EXPECTED_NUMBERED_AYAHS) {
            "Internal Warsh reference counts are inconsistent"
        }

        var offset = 0
        var previousPage = 0
        var previousHizb = 0
        val seenPages = mutableSetOf<Int>()
        val seenHizbs = mutableSetOf<Int>()

        for (surah in 1..114) {
            val numberedCount = expectedAyahCounts[surah - 1]
            val rows = numberedCount + if (surah == 1) 1 else 0
            val name = ayahs.getOrNull(offset)?.surahName
            require(!name.isNullOrBlank()) { "Surah $surah has no Arabic name" }

            repeat(rows) { localIndex ->
                val ayah = ayahs.getOrNull(offset)
                    ?: throw IllegalArgumentException("Missing record in surah $surah")
                require(ayah.surah == surah) { "Expected surah $surah at record $offset, got ${ayah.surah}" }
                val expectedNumber = if (surah == 1) localIndex else localIndex + 1
                require(ayah.number == expectedNumber) {
                    "Expected ayah $expectedNumber in surah $surah, got ${ayah.number}"
                }
                require(ayah.surahName == name) { "Surah name changes inside surah $surah" }
                require(ayah.text.isNotBlank()) { "Empty text at $surah:${ayah.number}" }
                require(ayah.page in 1..EXPECTED_PAGES) { "Page out of range at $surah:${ayah.number}: ${ayah.page}" }
                require(ayah.hizb in 1..EXPECTED_HIZBS) { "Hizb out of range at $surah:${ayah.number}: ${ayah.hizb}" }
                require(ayah.page >= previousPage) { "Page order regresses at $surah:${ayah.number}" }
                require(ayah.hizb >= previousHizb) { "Hizb order regresses at $surah:${ayah.number}" }
                previousPage = ayah.page
                previousHizb = ayah.hizb
                seenPages += ayah.page
                seenHizbs += ayah.hizb
                offset++
            }
        }
        require(offset == ayahs.size) { "Unexpected trailing Quran records: ${ayahs.size - offset}" }
        require(seenPages == (1..EXPECTED_PAGES).toSet()) { "Quran pages are missing or incomplete" }
        require(seenHizbs == (1..EXPECTED_HIZBS).toSet()) { "Quran hizbs are missing or incomplete" }
    }
}

package com.yousef.quran

// Listening to a range of the recitation (her request: هذه الصفحة، كامل السورة، مخصص). Each reciter's file holds
// one whole surah, and no per-ayah timing data exists for these reciters, so a range is played by estimating
// where each ayah sits in the file from the length of its text: an ayah is taken to span the same fraction of
// the audio as its share of the surah's letters. The estimate is honest but rough: a boundary can land a few
// seconds early or late, and a basmala at a surah's start is part of the estimate only when the text carries it.

// One piece of a listening plan: a slice of one surah's file, between two fractions of its duration.
internal class ListenSegment(val surah: Int, val fromFraction: Double, val toFraction: Double)

// The text length of an ayah, counting letters only: spaces and pause marks differ between the written text and
// the recitation and would skew the share.
private fun ayahWeight(text: String): Int = text.count { !it.isWhitespace() }.coerceAtLeast(1)

// The [start, end) fractions of a surah's audio that span ayahs [fromAyah..toAyah] (ayah numbers as in the text;
// a reversed range is read from the smaller to the larger). Bounds outside the surah clamp to the file's ends.
internal fun rangeFractions(ayahs: List<Ayah>, surah: Int, fromAyah: Int, toAyah: Int): Pair<Double, Double> {
    val list = ayahs.filter { it.surah == surah }
    if (list.isEmpty()) return 0.0 to 1.0
    val weights = list.map { ayahWeight(it.text) }
    val total = weights.sum().toDouble()
    val starts = HashMap<Int, Double>()
    val ends = HashMap<Int, Double>()
    var cum = 0.0
    list.forEachIndexed { i, a ->
        starts[a.number] = cum / total
        cum += weights[i]
        ends[a.number] = cum / total
    }
    val from = minOf(fromAyah, toAyah)
    val to = maxOf(fromAyah, toAyah)
    return (starts[from] ?: 0.0) to (ends[to] ?: 1.0)
}

// The whole surah, from its first entry (the basmala where the text carries one) to its last ayah.
internal fun surahSegment(ayahs: List<Ayah>, surah: Int): ListenSegment {
    val list = ayahs.filter { it.surah == surah }
    if (list.isEmpty()) return ListenSegment(surah, 0.0, 1.0)
    val (f, t) = rangeFractions(ayahs, surah, list.first().number, list.last().number)
    return ListenSegment(surah, f, t)
}

// Segments for "هذه الصفحة": the page's ayahs, surah by surah, in page order (a page can span two surahs; each
// surah's part is one segment, and the segments play one after the other).
internal fun pageSegments(ayahs: List<Ayah>, page: Int): List<ListenSegment> {
    val onPage = ayahs.filter { it.page == page && it.number > 0 }
    return onPage.map { it.surah }.distinct().map { s ->
        val nums = onPage.filter { it.surah == s }.map { it.number }
        val (f, t) = rangeFractions(ayahs, s, nums.min(), nums.max())
        ListenSegment(s, f, t)
    }
}

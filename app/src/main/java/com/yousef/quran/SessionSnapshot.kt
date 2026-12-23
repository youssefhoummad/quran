package com.yousef.quran

// Encodes the review/reading session as one string so it survives rotation (rememberSaveable), and decodes
// it back once the Quran text is loaded again. WordSpans are stored as surah:ayah:wordIndex and rebuilt from
// the loaded text, so the same data-class equality the page rendering relies on still holds.

internal class SessionSnapshot(
    var memoActive: Boolean = false,
    var memoPage: Int = 0,
    var memoStartIndex: Int = 0,
    var memoCursor: Int = 0,
    var memoStuck: Int = -1,
    var memoSeeking: Boolean = false,
    var memoSeekAttempts: Int = 0,
    var memoSkipWords: Int = 0,
    // Review without the microphone: the session must come back silent after a rotation, not start listening.
    var memoNoMic: Boolean = false,
    var memoTick: Int = 0,
    var memoMarks: Map<WordSpan, WordMark> = emptyMap(),
    var memoLive: Map<WordSpan, WordMark> = emptyMap(),
    var memoManual: Set<Ayah> = emptySet(),
    var memoWrong: WordSpan? = null,
    var memoRed: Set<WordSpan> = emptySet(),
    var readingActive: Boolean = false,
    var readingPage: Int = 0,
    var readingFirst: Int = 0,
    var readingLast: Int = -1,
    var readingLive: Int = -1,
    var readingShown: Int = -1,
    var readingStuck: Int = -1,
    var readingMini: Boolean = false,
    var readingWrong: Set<WordSpan> = emptySet(),
)

private fun spanKey(w: WordSpan): String = "${w.ayah.surah}:${w.ayah.number}:${w.index}"
private fun ayahKey(a: Ayah): String = "${a.surah}:${a.number}"

internal fun encodeSession(s: SessionSnapshot): String = buildString {
    fun put(k: String, v: Any?) { if (isNotEmpty()) append(';'); append(k); append('='); append(v) }
    put("ma", if (s.memoActive) 1 else 0)
    if (s.memoActive) {
        put("mp", s.memoPage); put("msi", s.memoStartIndex); put("mc", s.memoCursor); put("mst", s.memoStuck)
        put("msk", if (s.memoSeeking) 1 else 0); put("msa", s.memoSeekAttempts); put("msw", s.memoSkipWords)
        put("mnm", if (s.memoNoMic) 1 else 0)
        put("mt", s.memoTick)
        put("mm", s.memoMarks.entries.joinToString(",") { "${spanKey(it.key)}.${it.value.ordinal}" })
        put("ml", s.memoLive.entries.joinToString(",") { "${spanKey(it.key)}.${it.value.ordinal}" })
        put("mman", s.memoManual.joinToString(",") { ayahKey(it) })
        put("mw", s.memoWrong?.let { spanKey(it) } ?: "")
        put("mr", s.memoRed.joinToString(",") { spanKey(it) })
    }
    put("ra", if (s.readingActive) 1 else 0)
    if (s.readingActive) {
        put("rp", s.readingPage); put("rf", s.readingFirst); put("rl", s.readingLast)
        put("rlv", s.readingLive); put("rsh", s.readingShown); put("rst", s.readingStuck)
        put("rmini", if (s.readingMini) 1 else 0)
        put("rw", s.readingWrong.joinToString(",") { spanKey(it) })
    }
}

// Decodes a snapshot. Ayahs are resolved from the loaded text; entries whose ayah or word index no longer
// resolves are dropped, so a stale snapshot can never crash the restore.
internal fun decodeSession(text: String, ayahs: List<Ayah>): SessionSnapshot {
    val out = SessionSnapshot()
    if (text.isBlank()) return out
    val byKey = HashMap<String, Ayah>()
    for (a in ayahs) byKey.putIfAbsent(ayahKey(a), a)
    val spanCache = HashMap<String, WordSpan?>()
    fun spanOf(key: String): WordSpan? = spanCache.getOrPut(key) {
        val parts = key.split(":")
        if (parts.size != 3) return@getOrPut null
        val ayah = byKey["${parts[0]}:${parts[1]}"] ?: return@getOrPut null
        wordSpans(ayah).getOrNull(parts[2].toIntOrNull() ?: -1)
    }
    fun spanSet(value: String): Set<WordSpan> =
        if (value.isBlank()) emptySet() else value.split(",").mapNotNullTo(LinkedHashSet()) { spanOf(it) }
    fun markMap(value: String): Map<WordSpan, WordMark> {
        if (value.isBlank()) return emptyMap()
        val outMap = LinkedHashMap<WordSpan, WordMark>()
        for (entry in value.split(",")) {
            val dot = entry.lastIndexOf('.')
            if (dot < 0) continue
            val span = spanOf(entry.substring(0, dot)) ?: continue
            val mark = WordMark.entries.getOrNull(entry.substring(dot + 1).toIntOrNull() ?: -1) ?: continue
            outMap[span] = mark
        }
        return outMap
    }
    for (field in text.split(";")) {
        val eq = field.indexOf('=')
        if (eq < 0) continue
        val k = field.substring(0, eq)
        val v = field.substring(eq + 1)
        val i = v.toIntOrNull()
        when (k) {
            "ma" -> out.memoActive = v == "1"
            "mp" -> i?.let { out.memoPage = it }
            "msi" -> i?.let { out.memoStartIndex = it }
            "mc" -> i?.let { out.memoCursor = it }
            "mst" -> i?.let { out.memoStuck = it }
            "msk" -> out.memoSeeking = v == "1"
            "msa" -> i?.let { out.memoSeekAttempts = it }
            "msw" -> i?.let { out.memoSkipWords = it }
            "mnm" -> out.memoNoMic = v == "1"
            "mt" -> i?.let { out.memoTick = it }
            "mm" -> out.memoMarks = markMap(v)
            "ml" -> out.memoLive = markMap(v)
            "mman" -> out.memoManual = if (v.isBlank()) emptySet() else v.split(",").mapNotNullTo(LinkedHashSet()) { byKey[it] }
            "mw" -> out.memoWrong = if (v.isBlank()) null else spanOf(v)
            "mr" -> out.memoRed = spanSet(v)
            "ra" -> out.readingActive = v == "1"
            "rp" -> i?.let { out.readingPage = it }
            "rf" -> i?.let { out.readingFirst = it }
            "rl" -> i?.let { out.readingLast = it }
            "rlv" -> i?.let { out.readingLive = it }
            "rsh" -> i?.let { out.readingShown = it }
            "rst" -> i?.let { out.readingStuck = it }
            "rmini" -> out.readingMini = v == "1"
            "rw" -> out.readingWrong = spanSet(v)
        }
    }
    return out
}

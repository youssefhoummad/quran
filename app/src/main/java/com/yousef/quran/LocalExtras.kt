package com.yousef.quran

import android.content.Context
import android.util.Log
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.util.zip.GZIPInputStream

/**
 * The two offline lookups behind the reader gestures:
 *
 *  - word glosses: غريب القرآن من كتابَي «السراج في بيان غريب القرآن» للخضيري و«التبيان في تفسير غريب
 *    القرآن» لابن الهائم (نسخة Quranpedia), one explanation per word of each ayah (word-glosses.json).
 *  - surah themes: موضوعات السورة ومقاصدها ونبذة عنها (نسخة Quranpedia).
 *
 * Both ship inside the APK, so nothing here touches the network. A word or a surah with no entry returns
 * null and the reader says so plainly rather than filling the gap.
 */
internal object LocalExtras {
    private var surahRoot: JSONObject? = null
    private var surahTried = false
    private var surahNote = "لم يُقرأ بعد"

    /** Opens an asset as text, whether the packager stored it gzipped or plain. */
    private fun openText(context: Context, base: String): BufferedReader? {
        for (name in listOf("$base.json.gz", "$base.json")) {
            try {
                val raw = BufferedInputStream(context.assets.open(name))
                raw.mark(2)
                val b0 = raw.read()
                val b1 = raw.read()
                raw.reset()
                val stream: InputStream = if (b0 == 0x1F && b1 == 0x8B) GZIPInputStream(raw) else raw
                return BufferedReader(InputStreamReader(stream, Charsets.UTF_8))
            } catch (_: Throwable) {
                // Try the other name; a missing or unreadable asset must never take the app down.
            }
        }
        return null
    }

    // Word explanations supplied as a per-word list (surah, ayah, word number in the ayah), aligned to this exact Warsh
    // text: only pairs that matched a run of at least two words in context are in the file, and a word with no entry is
    // shown as having no explanation rather than guessed. The file stores each distinct explanation once and points at it,
    // so repeated explanations cost one index instead of a copy of the text. Read once, kept in memory, works offline.
    private var supplied: Pair<List<String>, Map<String, Map<Int, Int>>>? = null

    @Synchronized
    private fun suppliedTable(context: Context): Pair<List<String>, Map<String, Map<Int, Int>>>? {
        supplied?.let { return it }
        val loaded = runCatching {
            val root = org.json.JSONObject(String(context.assets.open("word-glosses.json").use { it.readBytes() }, Charsets.UTF_8))
            val texts = root.getJSONArray("m")
            val list = ArrayList<String>(texts.length())
            for (i in 0 until texts.length()) list.add(texts.getString(i))
            val groups = root.getJSONObject("g")
            val map = HashMap<String, Map<Int, Int>>(groups.length())
            for (key in groups.keys()) {
                val words = groups.getJSONObject(key)
                val slots = HashMap<Int, Int>(words.length())
                for (w in words.keys()) slots[w.toInt()] = words.getInt(w)
                map[key] = slots
            }
            list to map
        }.getOrNull() ?: return null
        supplied = loaded
        return loaded
    }

    /** Reads the word-gloss file ahead of the first long press, on a background thread, so the gesture never waits for it. */
    fun warmUp(context: Context) { suppliedTable(context) }

    fun csvGloss(context: Context, surah: Int, ayah: Int, wordNumber: Int): String? {
        val (texts, groups) = suppliedTable(context) ?: return null
        val idx = groups["$surah:$ayah"]?.get(wordNumber) ?: return null
        return texts.getOrNull(idx)
    }

    class SurahInfo(val type: String, val intro: String, val topics: String, val purposes: String)

    @Synchronized
    private fun surahs(context: Context): JSONObject? {
        if (surahTried) return surahRoot
        surahTried = true
        surahRoot = try {
            openText(context, "surah-info")?.use { reader ->
                JSONObject(reader.readText())
            }
        } catch (t: Throwable) {
            surahNote = "تعذّر قراءة مواضيع السور: ${t.javaClass.simpleName}"
            null
        }
        if (surahRoot != null) surahNote = "surah-info: ${surahRoot?.length() ?: 0} surahs"
        return surahRoot
    }

    fun surah(context: Context, surah: Int): SurahInfo? {
        val item = surahs(context)?.optJSONObject(surah.toString()) ?: return null
        return SurahInfo(
            type = item.optString("t").trim(),
            intro = item.optString("i").trim(),
            topics = item.optString("o").trim(),
            purposes = item.optString("p").trim(),
        )
    }

    /** A one-line state of both lookups for the source sheet, and why a file failed to read. */
    fun status(context: Context): String {
        val glossState = try {
            suppliedTable(context)?.let { "شرح الكلمات: ${it.second.size} آية" } ?: "شرح الكلمات: تعذّر فتح الملف"
        } catch (t: Throwable) {
            "شرح الكلمات: ${t.javaClass.simpleName}"
        }
        surahs(context)
        val line = "$glossState · مواضيع السور: $surahNote"
        Log.i("LocalExtras", line)
        return line
    }

    /**
     * The folding the asset was built with, word for word. The Warsh text of this mushaf writes the alif
     * of the definite article and of the wasla as one of U+0870..U+0879 and the final ya as U+06D1/U+06D2,
     * so those are mapped first; then the marks go, the hamza seats and the alif are unified, ة is written
     * ه, a doubled alif collapses, and the word-final spellings settle (الصلوٰة -> الصلاه, الدنيا -> الدني).
     * A tapped mushaf word and its source key meet on this form.
     */
    fun foldWord(word: String): List<String> {
        val kept = StringBuilder()
        for (c in word) {
            val code = c.code
            if (code in 0x0870..0x0879) { kept.append('ا'); continue }
            if (code == 0x06D1 || code == 0x06D2) { kept.append('ي'); continue }
            if (code in 0x08C9..0x08E1) continue
            if (code == 0x06DE || code == 0x06E9 || code == 0x06E5 || code == 0x06E6) continue
            if (code == 0x0640 || code == 0x0621 || code == 0x06DD || code == 0xFD3E || code == 0xFD3F) continue
            when (Character.getType(c)) {
                Character.NON_SPACING_MARK.toInt(), Character.ENCLOSING_MARK.toInt(), Character.FORMAT.toInt() -> continue
            }
            if (code in 0x06D6..0x06ED) continue
            when (c) {
                'أ', 'إ', 'آ', 'ٱ' -> kept.append('ا')
                'ى', 'ی', 'ئ' -> kept.append('ي')
                'ؤ' -> kept.append('و')
                'ة' -> kept.append('ه')
                else -> when {
                    c.isDigit() -> {}
                    c.isWhitespace() -> kept.append(' ')
                    else -> kept.append(c)
                }
            }
        }
        val tokens = kept.split(Regex("[^\\w\\u0600-\\u06FF]+")).filter { it.isNotEmpty() }
        return tokens.map { raw ->
            var w = raw
            while (w.contains("اا")) w = w.replace("اا", "ا")
            for ((tail, head) in FOLD_TAILS) {
                if (w.length > tail.length && w.endsWith(tail)) {
                    w = w.dropLast(tail.length) + head
                    break
                }
            }
            w
        }
    }

    /**
     * The one gloss shown for a word when the source has more than one: the fewest words, counted by splitting on
     * whitespace. A tie keeps the first gloss in source order. An empty list gives an empty string.
     */
    fun shortestGloss(entries: List<Pair<String, String>>): String {
        var best = ""
        var bestWords = Int.MAX_VALUE
        for ((_, meaning) in entries) {
            val words = meaning.trim().split(Regex("\\s+")).count { it.isNotBlank() }
            if (words < bestWords) { bestWords = words; best = meaning }
        }
        return best
    }

    private val FOLD_TAILS = listOf("واه" to "اه", "ياه" to "اه", "واا" to "ا", "وه" to "اه", "يا" to "ي")
}

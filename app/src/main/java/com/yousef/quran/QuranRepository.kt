package com.yousef.quran

import android.content.Context
import android.graphics.Typeface
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

data class Ayah(val surah: Int, val surahName: String, val number: Int, val text: String, val page: Int, val hizb: Int)

object QuranRepository {
    private const val FONT_SHA = "b644f1c6665baa95c9c0ab40b01a7f3e89edc42a0f50d3b244318a843bec81a9"
    // The text ships inside the app. A copy in filesDir with this name is a leftover of the versions that downloaded it,
    // and it is deleted on first load so an old copy can never shadow the bundled text.
    private const val ASSET_FILE = "warsh-quran.json"
    private const val FONT_FILE = "UthmanicWarsh-v-3.0.ttf"
    private const val MIN_AYAHS = 6000

    @Volatile private var memory: List<Ayah>? = null

    // Writes to a temporary file first, so an interrupted write never leaves a half-written file behind.
    private fun writeAtomically(target: File, bytes: ByteArray) {
        val tmp = File(target.path + ".tmp")
        tmp.writeBytes(bytes)
        if (!tmp.renameTo(target)) { target.delete(); tmp.renameTo(target) }
    }

    // The Warsh text has no ayah-end sign or digit of its own: the app draws the ayah marker after each ayah.
    // An end-of-ayah sign (U+06DD), the ornate bracket glyphs (U+FD3E, U+FD3F, which this font draws as a medallion
    // with a fixed "286") or any digit that a source or an older saved copy carries is removed here, at parse time.
    // Every ayah then ends with exactly one marker, and the search index and word matching see the same text.
    private val AYAH_END_NOISE = Regex("[۝﴾﴿\\p{Nd}]")
    fun cleanAyahText(raw: String): String = AYAH_END_NOISE.replace(raw, "").trimEnd()

    internal fun parse(bytes: ByteArray): List<Ayah> {
        val root = JSONObject(String(bytes, Charsets.UTF_8))
        val meta = root.getJSONObject("meta")
        val edition = meta.getJSONObject("edition")
        require(edition.getString("key") == "warsh") { "Unexpected Quran edition" }
        require(edition.getString("counting_system") == "madani-last") { "Unexpected ayah numbering system" }
        require(edition.getInt("ayah_count") == QuranDataValidator.EXPECTED_NUMBERED_AYAHS) {
            "Unexpected numbered-ayah count in source metadata"
        }
        require(meta.getInt("records") == QuranDataValidator.EXPECTED_RECORDS && !meta.getBoolean("limited")) {
            "Quran source response is limited or has an unexpected record count"
        }

        val result = mutableListOf<Ayah>()
        val surahs = root.getJSONArray("surahs")
        require(surahs.length() == 114) { "Expected 114 surahs, got ${surahs.length()}" }
        for (i in 0 until surahs.length()) {
            val s = surahs.getJSONObject(i)
            val arr = s.getJSONArray("ayahs")
            val surahName = s.getString("name_ar")
            val surahNumber = s.getInt("number")
            for (j in 0 until arr.length()) {
                val a = arr.getJSONObject(j)
                val text = cleanAyahText(a.getString("text"))
                result += Ayah(surahNumber, surahName, a.getInt("ayah"), text, a.getInt("page"), a.getInt("hizb"))
            }
        }
        QuranDataValidator.validate(result)
        return result.toList()
    }

    // Uses the in-memory copy first, then the bundled text. No network and no saved copy are involved.
    @Synchronized
    fun load(context: Context): List<Ayah> {
        memory?.let { return it }
        runCatching { File(context.filesDir, ASSET_FILE).delete() }
        val result = runCatching {
            parse(context.assets.open(ASSET_FILE).use { it.readBytes() })
        }.getOrNull() ?: error("Bundled Quran text is missing or invalid")
        memory = result
        return result
    }

    // The font is read and hashed once per run, not once per call: the copy on disk if it is already the right font,
    // otherwise the bundled one, which is written to disk and loaded from there. The result is kept, so a second call
    // costs nothing.
    @Volatile private var face: Typeface? = null

    @Synchronized
    fun font(context: Context): Typeface? {
        // Only a font that loaded is kept: a first attempt that fails is retried on the next call, not remembered.
        face?.let { return it }
        val loaded = try {
            val bundled = File(context.filesDir, FONT_FILE)
            val onDisk = if (bundled.exists()) bundled.readBytes() else null
            if (onDisk != null && sha256(onDisk) == FONT_SHA) {
                Typeface.createFromFile(bundled)
            } else {
                val fromAssets = runCatching { context.assets.open(FONT_FILE).use { it.readBytes() } }.getOrNull()
                if (fromAssets != null && sha256(fromAssets) == FONT_SHA) {
                    writeAtomically(bundled, fromAssets)
                    Typeface.createFromFile(bundled)
                } else null
            }
        } catch (_: Exception) { null }
        if (loaded != null) face = loaded
        return loaded
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
}

package ma.warsh.mushaf

import android.content.Context
import android.graphics.Typeface
import android.util.LruCache
import org.json.JSONArray
import org.json.JSONObject

data class PageData(val number: Int, val lines: List<String>, val centeredLineIndices: Set<Int> = emptySet())

data class SurahInfo(val number: Int, val name: String, val page: Int, val ayahs: Int)

object MushafRepository {

    private val tfCache = object : LruCache<Int, Typeface>(8) {}

    @Volatile
    private var bsml: Typeface? = null

    fun loadPages(ctx: Context): List<PageData> {
        val txt = ctx.assets.open("pages.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val arr = JSONObject(txt).getJSONArray("pages")
        val out = ArrayList<PageData>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val la = o.getJSONArray("l")
            val lines = ArrayList<String>(la.length())
            for (j in 0 until la.length()) lines.add(la.getString(j))
            out.add(PageData(o.getInt("p"), lines))
        }
        val centered = out.map { mutableSetOf<Int>() }
        for (pageIndex in out.indices) {
            val pageLines = out[pageIndex].lines
            for (lineIndex in pageLines.indices) {
                if (pageLines[lineIndex] == MushafPageView.BASMALA && lineIndex > 0) {
                    centered[pageIndex].add(lineIndex - 1)
                }
            }
            if (pageIndex > 0 && pageLines.firstOrNull() == MushafPageView.BASMALA) {
                centered[pageIndex - 1].add(out[pageIndex - 1].lines.lastIndex)
            }
        }
        if (out.isNotEmpty()) centered[out.lastIndex].add(out.last().lines.lastIndex)
        return out.mapIndexed { index, page -> page.copy(centeredLineIndices = centered[index]) }
    }

    fun loadSurahs(ctx: Context): List<SurahInfo> {
        val txt = ctx.assets.open("surahs.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val arr = JSONObject(txt).getJSONArray("surahs")
        val out = ArrayList<SurahInfo>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(SurahInfo(o.getInt("n"), o.getString("name"), o.getInt("page"), o.getInt("ayahs")))
        }
        return out
    }

    // Our font set is fifty range fonts, one per group of pages, not 604 per-page files: 604 copies
    // would make an APK over a gigabyte. pagefonts.json maps each page to its range font. Nothing
    // else in this app is changed.
    private var ranges: List<Int>? = null

    fun pageTypeface(ctx: Context, page: Int): Typeface {
        tfCache.get(page)?.let { return it }
        val map = ranges ?: run {
            val arr = JSONArray(ctx.assets.open("pagefonts.json").bufferedReader().use { it.readText() })
            val list = ArrayList<Int>(arr.length())
            for (i in 0 until arr.length()) list.add(arr.getInt(i))
            list.also { ranges = it }
        }
        val range = map.getOrElse(page - 1) { 1 }
        val tf = Typeface.createFromAsset(ctx.assets, "fonts/QCF4_Warsh_%02d_W.ttf".format(range))
        tfCache.put(page, tf)
        return tf
    }

    fun basmalaTypeface(ctx: Context): Typeface {
        bsml?.let { return it }
        val tf = Typeface.createFromAsset(ctx.assets, "fonts/bsml.ttf")
        bsml = tf
        return tf
    }
}

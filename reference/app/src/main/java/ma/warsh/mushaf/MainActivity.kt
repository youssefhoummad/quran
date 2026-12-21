package ma.warsh.mushaf

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var pager: ViewPager2
    private lateinit var tvTitle: TextView
    private var pages: List<PageData> = emptyList()
    private var surahs: List<SurahInfo> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        pager = findViewById(R.id.pager)
        tvTitle = findViewById(R.id.tvTitle)

        pages = MushafRepository.loadPages(this)
        surahs = MushafRepository.loadSurahs(this)

        pager.layoutDirection = View.LAYOUT_DIRECTION_RTL
        pager.offscreenPageLimit = 1

        pager.adapter = object : RecyclerView.Adapter<PageVH>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageVH {
                val v = MushafPageView(parent.context)
                v.layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                return PageVH(v)
            }

            override fun onBindViewHolder(holder: PageVH, position: Int) {
                val pd = pages[position]
                val ctx = holder.view.context
                holder.view.setPage(
                    pd.number,
                    pd.lines,
                    pd.centeredLineIndices,
                    MushafRepository.pageTypeface(ctx, pd.number),
                    MushafRepository.basmalaTypeface(ctx)
                )
            }

            override fun getItemCount(): Int = pages.size
        }

        val prefs = getSharedPreferences("mushaf", MODE_PRIVATE)
        val saved = prefs.getInt("last_page", 1).coerceIn(1, pages.size)
        pager.setCurrentItem(saved - 1, false)
        updateTitle(saved)

        pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                val p = pages[position].number
                updateTitle(p)
                prefs.edit().putInt("last_page", p).apply()
            }
        })

        findViewById<Button>(R.id.btnSurahs).setOnClickListener { showSurahs() }
        findViewById<Button>(R.id.btnPage).setOnClickListener { askPage() }
    }

    private fun updateTitle(p: Int) {
        tvTitle.text = "الصفحة " + MushafPageView.arabicDigits(p) + " / " +
            MushafPageView.arabicDigits(pages.size)
    }

    private fun showSurahs() {
        val names = surahs.map {
            "${it.number}. ${it.name}  (ص ${MushafPageView.arabicDigits(it.page)})"
        }.toTypedArray()
        MaterialAlertDialogBuilder(this)
            .setTitle("فهرس السور")
            .setItems(names) { _, which ->
                pager.setCurrentItem(surahs[which].page - 1, false)
            }
            .setNegativeButton("إغلاق", null)
            .show()
    }

    private fun askPage() {
        val et = EditText(this)
        et.inputType = InputType.TYPE_CLASS_NUMBER
        et.hint = "رقم الصفحة (1 - ${pages.size})"
        MaterialAlertDialogBuilder(this)
            .setTitle("الانتقال إلى صفحة")
            .setView(et)
            .setPositiveButton("انتقال") { _, _ ->
                val n = et.text.toString().toIntOrNull()
                if (n != null && n in 1..pages.size) pager.setCurrentItem(n - 1, false)
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    class PageVH(val view: MushafPageView) : RecyclerView.ViewHolder(view)
}

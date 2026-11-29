package com.brunoos.launcher.settings

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.BaseAdapter
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import com.brunoos.launcher.app.BrunoApp
import com.brunoos.launcher.applications.AppInfo
import com.brunoos.launcher.applications.AppRepository
import com.brunoos.launcher.components.CardStyle
import com.brunoos.launcher.launcher.HomeActivity
import com.brunoos.launcher.theme.Palette
import com.brunoos.launcher.utils.DateText
import com.brunoos.launcher.utils.Ui
import java.util.Calendar

private class Row(
    val title: String,
    var sub: String = "",
    var value: String = "",
    val header: Boolean = false,
    var action: (() -> Unit)? = null
)

private class RowView(ctx: android.content.Context) : LinearLayout(ctx) {
    private val title = Ui.text(ctx, 30f, Palette.TEXT, false)
    private val sub = Ui.text(ctx, 22f, Palette.TEXT_DIM, false)
    private val value = Ui.text(ctx, 26f, Palette.accent, true)

    init {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(Ui.px(28f), Ui.px(12f), Ui.px(28f), Ui.px(12f))
        val left = LinearLayout(ctx)
        left.orientation = LinearLayout.VERTICAL
        left.addView(title, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP))
        left.addView(sub, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply { topMargin = Ui.px(4f) })
        addView(left, LinearLayout.LayoutParams(0, Ui.WRAP, 1f))
        addView(value, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply { leftMargin = Ui.px(20f) })
    }

    fun bind(r: Row) {
        background = CardStyle.background(0x1AFFFFFF, 0x1AFFFFFF, 18f)
        title.text = r.title
        sub.text = r.sub
        sub.visibility = if (r.sub.isEmpty()) View.GONE else View.VISIBLE
        value.text = r.value
        value.setTextColor(Palette.accent)
    }
}

class SettingsActivity : Activity() {
    private lateinit var list: ListView
    private lateinit var tvTitle: TextView
    private lateinit var tvSub: TextView
    private val adapter = RowAdapter()
    private var rows: List<Row> = emptyList()
    private var appsPage = false
    private var installed: List<AppInfo> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Ui.init(this)
        val root = FrameLayout(this)
        root.setBackgroundColor(Color.BLACK)
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(Ui.px(40f), Ui.px(44f), Ui.px(40f), Ui.px(24f))
        root.addView(col, FrameLayout.LayoutParams(minOf(Ui.px(1100f), Ui.screenW), Ui.MATCH, Gravity.CENTER_HORIZONTAL))

        tvTitle = Ui.text(this, 50f, Palette.TEXT, true)
        tvSub = Ui.text(this, 27f, Palette.TEXT_DIM, false)
        col.addView(tvTitle, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP))
        col.addView(tvSub, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply { topMargin = Ui.px(8f) })

        list = ListView(this)
        list.divider = ColorDrawable(Color.TRANSPARENT)
        list.dividerHeight = Ui.px(8f)
        list.setSelector(ColorDrawable(Color.TRANSPARENT))
        list.isVerticalScrollBarEnabled = false
        list.clipToPadding = false
        list.setPadding(Ui.px(14f), Ui.px(20f), Ui.px(14f), Ui.px(24f))
        list.adapter = adapter
        list.setOnItemClickListener { _, _, p, _ -> rows.getOrNull(p)?.action?.invoke() }
        col.addView(list, LinearLayout.LayoutParams(Ui.MATCH, 0, 1f))

        setContentView(root)
        Ui.immersive(window)
        showRoot()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) Ui.immersive(window)
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (appsPage) showRoot() else finish()
    }

    // ---------- páginas ----------

    private fun showRoot() {
        appsPage = false
        tvTitle.text = "Configurações"
        tvSub.text = "BrunoOS • Sempre com você."
        val p = BrunoApp.prefs
        val version = try {
            packageManager.getPackageInfo(packageName, 0).versionName ?: "?"
        } catch (e: Exception) { "?" }
        val now = Calendar.getInstance()
        rows = listOf(
            Row("APARÊNCIA", header = true),
            Row("Cor de destaque", "Muda a cor principal do BrunoOS", Palette.ACCENTS[p.accentIndex].name) {
                p.accentIndex = (p.accentIndex + 1) % Palette.ACCENTS.size
                Palette.load(p)
                showRoot()
            },
            Row("Fundo decorativo", "Desligue para deixar mais leve em aparelhos fracos",
                if (p.decorBackground) "Ligado" else "Desligado") {
                p.decorBackground = !p.decorBackground
                showRoot()
            },
            Row("APLICATIVOS", header = true),
            Row("Aplicativos visíveis", "Escolha o que aparece no início e na lista", "›") { showApps() },
            Row("SISTEMA", header = true),
            Row("Data e horário", DateText.date(now) + " • " + DateText.time(now), "Ajustar") {
                openSystem(Settings.ACTION_DATE_SETTINGS)
            },
            Row("Launcher padrão",
                if (isDefaultLauncher()) "O BrunoOS está definido como padrão" else "Outro launcher está definido como padrão",
                "Alterar") { openSystem(Settings.ACTION_HOME_SETTINGS) },
            Row("SOBRE O BRUNOOS", header = true),
            Row("Versão instalada", "", version),
            Row("Dispositivo", Build.MANUFACTURER + " " + Build.MODEL + " • Android " + Build.VERSION.RELEASE +
                " (API " + Build.VERSION.SDK_INT + ")"),
            Row("Reiniciar o launcher", "Fecha e abre o BrunoOS novamente", "OK") { restart() }
        )
        adapter.notifyDataSetChanged()
    }

    private fun showApps() {
        appsPage = true
        tvTitle.text = "Aplicativos visíveis"
        tvSub.text = "OK mostra ou oculta. Voltar retorna às configurações."
        if (installed.isEmpty()) installed = AppRepository.streamingFirst(AppRepository.loadInstalled(this))
        val p = BrunoApp.prefs
        rows = if (installed.isEmpty()) {
            listOf(Row("NENHUM APLICATIVO ENCONTRADO", header = true))
        } else {
            installed.map { app ->
                val r = Row(app.label, app.packageName, if (p.isHidden(app.packageName)) "Oculto" else "Visível")
                r.action = {
                    val hide = !p.isHidden(app.packageName)
                    p.setHidden(app.packageName, hide)
                    r.value = if (hide) "Oculto" else "Visível"
                    adapter.notifyDataSetChanged()
                }
                r
            }
        }
        adapter.notifyDataSetChanged()
        list.setSelection(0)
    }

    // ---------- ações ----------

    private fun isDefaultLauncher(): Boolean {
        val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val ri = packageManager.resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY)
        return ri?.activityInfo?.packageName == packageName
    }

    private fun openSystem(action: String) {
        try {
            startActivity(Intent(action))
        } catch (e: Exception) {
            try {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            } catch (e2: Exception) {
                Toast.makeText(this, "Este aparelho não permite abrir essa tela", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun restart() {
        val i = Intent(this, HomeActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(i)
        Handler(Looper.getMainLooper()).postDelayed({ Process.killProcess(Process.myPid()) }, 400)
    }

    // ---------- adapter ----------

    private inner class RowAdapter : BaseAdapter() {
        override fun getCount() = rows.size
        override fun getItem(position: Int): Any = rows[position]
        override fun getItemId(position: Int) = position.toLong()
        override fun getViewTypeCount() = 2
        override fun getItemViewType(position: Int) = if (rows[position].header) 0 else 1
        override fun areAllItemsEnabled() = false
        override fun isEnabled(position: Int) = !rows[position].header

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val r = rows[position]
            if (r.header) {
                val t = (convertView as? TextView) ?: Ui.text(this@SettingsActivity, 23f, Palette.accent, true).also {
                    it.setPadding(Ui.px(14f), Ui.px(18f), 0, Ui.px(2f))
                    it.layoutParams = AbsListView.LayoutParams(Ui.MATCH, Ui.WRAP)
                }
                t.text = r.title
                t.setTextColor(Palette.accent)
                return t
            }
            val v = (convertView as? RowView) ?: RowView(this@SettingsActivity).also {
                it.layoutParams = AbsListView.LayoutParams(Ui.MATCH, Ui.WRAP)
            }
            v.bind(r)
            return v
        }
    }
}

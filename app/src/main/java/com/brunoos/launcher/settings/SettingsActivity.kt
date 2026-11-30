package com.brunoos.launcher.settings

import android.app.Activity
import android.content.Context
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
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.BaseAdapter
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import com.brunoos.launcher.R
import com.brunoos.launcher.app.BrunoApp
import com.brunoos.launcher.applications.AppInfo
import com.brunoos.launcher.applications.AppRepository
import com.brunoos.launcher.components.CardStyle
import com.brunoos.launcher.launcher.HomeActivity
import com.brunoos.launcher.theme.BackgroundView
import com.brunoos.launcher.theme.Design
import com.brunoos.launcher.theme.Palette
import com.brunoos.launcher.utils.DateText
import com.brunoos.launcher.utils.SystemIntents
import com.brunoos.launcher.utils.Ui
import java.util.Calendar

private class Row(
    val title: String,
    var sub: String = "",
    var value: String = "",
    val header: Boolean = false,
    var action: (() -> Unit)? = null
)

private val ICONS = mapOf(
    "Cor de destaque" to R.drawable.ic_palette,
    "Fundo decorativo" to R.drawable.ic_display,
    "Modo noturno" to R.drawable.ic_moon,
    "Modo de desempenho" to R.drawable.ic_speed,
    "Reduzir animações" to R.drawable.ic_speed,
    "Modo ambiente" to R.drawable.ic_clock,
    "Aplicativos visíveis" to R.drawable.ic_apps,
    "Ordem dos cartões" to R.drawable.ic_sort,
    "Wi-Fi" to R.drawable.ic_wifi,
    "Bluetooth" to R.drawable.ic_bluetooth,
    "Entradas (HDMI/TV)" to R.drawable.ic_display,
    "Som" to R.drawable.ic_sound,
    "Tela" to R.drawable.ic_display,
    "Data e horário" to R.drawable.ic_clock,
    "Launcher padrão" to R.drawable.ic_home,
    "Versão instalada" to R.drawable.ic_info,
    "Dispositivo" to R.drawable.ic_info,
    "Teclas de atalho" to R.drawable.ic_info,
    "Reiniciar o launcher" to R.drawable.ic_restart
)

private class RowView(ctx: Context) : LinearLayout(ctx) {
    private val icon = ImageView(ctx)
    private val title = Ui.text(ctx, 30f, Palette.TEXT, false)
    private val sub = Ui.text(ctx, 22f, Palette.TEXT_DIM, false)
    private val value = Ui.text(ctx, 26f, Palette.accent, true)

    init {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(Ui.px(28f), Ui.px(12f), Ui.px(28f), Ui.px(12f))
        addView(icon, LinearLayout.LayoutParams(Ui.px(36f), Ui.px(36f)).apply { rightMargin = Ui.px(22f) })
        val left = LinearLayout(ctx)
        left.orientation = LinearLayout.VERTICAL
        left.addView(title, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP))
        left.addView(sub, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply { topMargin = Ui.px(4f) })
        addView(left, LinearLayout.LayoutParams(0, Ui.WRAP, 1f))
        addView(value, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply { leftMargin = Ui.px(20f) })
    }

    fun bind(r: Row) {
        background = CardStyle.background(0xB30B120C.toInt(), 0xB3070C08.toInt(), Design.RADIUS_S)
        val res = ICONS[r.title] ?: 0
        if (res != 0) {
            icon.setImageResource(res)
            icon.setColorFilter(Palette.accent)
            icon.visibility = View.VISIBLE
        } else {
            icon.visibility = View.GONE
        }
        title.text = r.title
        sub.text = r.sub
        sub.visibility = if (r.sub.isEmpty()) View.GONE else View.VISIBLE
        value.text = r.value
        value.setTextColor(Palette.accent)
    }
}

class SettingsActivity : Activity() {
    private companion object {
        const val ROOT = 0
        const val APPS = 1
        const val ORDER = 2
        val NIGHT = arrayOf("Automático (22h–6h)", "Desligado", "Sempre ligado")
        val PERF = arrayOf("Automático", "Completo", "Leve")
        val AMBIENT = intArrayOf(0, 5, 10, 20)
    }

    private lateinit var list: ListView
    private lateinit var tvTitle: TextView
    private lateinit var tvSub: TextView
    private val adapter = RowAdapter()
    private var rows: List<Row> = emptyList()
    private var pageId = ROOT
    private var installed: List<AppInfo> = emptyList()
    private var orderList: MutableList<String> = ArrayList()
    private var moving = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Ui.init(this)
        val root = FrameLayout(this)
        root.addView(BackgroundView(this, BrunoApp.prefs.decor), FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH))
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(Ui.px(40f), Ui.px(44f), Ui.px(40f), Ui.px(24f))
        root.addView(col, FrameLayout.LayoutParams(minOf(Ui.px(1100f), Ui.screenW), Ui.MATCH, Gravity.CENTER_HORIZONTAL))

        tvTitle = Ui.text(this, 50f, Palette.TEXT, true)
        tvSub = Ui.text(this, 27f, Palette.TEXT_DIM, false)
        Ui.shadow(tvTitle)
        Ui.shadow(tvSub)
        val head = LinearLayout(this)
        head.orientation = LinearLayout.HORIZONTAL
        head.gravity = Gravity.CENTER_VERTICAL
        val logo = ImageView(this)
        logo.setImageResource(R.drawable.ic_launcher)
        head.addView(logo, LinearLayout.LayoutParams(Ui.px(64f), Ui.px(64f)))
        val titles = LinearLayout(this)
        titles.orientation = LinearLayout.VERTICAL
        titles.addView(tvTitle, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP))
        titles.addView(tvSub, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply { topMargin = Ui.px(6f) })
        head.addView(titles, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply { leftMargin = Ui.px(22f) })
        col.addView(head, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP))

        list = ListView(this)
        list.divider = ColorDrawable(Color.TRANSPARENT)
        list.dividerHeight = Ui.px(8f)
        list.setSelector(ColorDrawable(Color.TRANSPARENT))
        list.isVerticalScrollBarEnabled = false
        list.clipToPadding = false
        list.setPadding(Ui.px(14f), Ui.px(20f), Ui.px(14f), Ui.px(24f))
        list.adapter = adapter
        list.setOnItemClickListener { _, _, p, _ -> rows.getOrNull(p)?.action?.invoke() }
        // Reordenar: com um cartão "pego", ▲ ▼ movem e OK solta
        list.setOnKeyListener { _, keyCode, ev ->
            if (pageId == ORDER && moving >= 0 && ev.action == KeyEvent.ACTION_DOWN) {
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP -> moveItem(-1)
                    KeyEvent.KEYCODE_DPAD_DOWN -> moveItem(1)
                    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                        val at = moving
                        moving = -1
                        showOrder(at)
                    }
                    else -> return@setOnKeyListener false
                }
                true
            } else false
        }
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
        when {
            pageId == ORDER && moving >= 0 -> {
                val at = moving
                moving = -1
                showOrder(at)
            }
            pageId != ROOT -> showRoot()
            else -> finish()
        }
    }

    // ---------- páginas ----------

    private fun showRoot() {
        pageId = ROOT
        tvTitle.text = "Configurações"
        tvSub.text = "BrunoOS • Sempre com você."
        val p = BrunoApp.prefs
        val version = try {
            packageManager.getPackageInfo(packageName, 0).versionName ?: "?"
        } catch (e: Exception) { "?" }
        val now = Calendar.getInstance()
        val ambIdx = AMBIENT.indexOf(p.ambientMinutes).coerceAtLeast(0)
        val perfNow = if (p.lite) "Leve" else "Completo"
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
            Row("Modo noturno", "Escurece a interface à noite", NIGHT[p.night.coerceIn(0, 2)]) {
                p.night = (p.night + 1) % 3
                showRoot()
            },
            Row("DESEMPENHO", header = true),
            Row("Modo de desempenho",
                "Agora: " + perfNow + if (p.lowRam) " • pouca RAM detectada" else "",
                PERF[p.perfMode.coerceIn(0, 2)]) {
                p.perfMode = (p.perfMode + 1) % 3
                showRoot()
            },
            Row("Reduzir animações", "Cartões e menu mudam de estado sem animar",
                if (p.reduceAnim) "Ligado" else "Desligado") {
                p.reduceAnim = !p.reduceAnim
                showRoot()
            },
            Row("TELA", header = true),
            Row("Modo ambiente", "Relógio discreto após um tempo parado (protege a imagem)",
                if (AMBIENT[ambIdx] == 0) "Desligado" else AMBIENT[ambIdx].toString() + " min") {
                p.ambientMinutes = AMBIENT[(ambIdx + 1) % AMBIENT.size]
                showRoot()
            },
            Row("APLICATIVOS", header = true),
            Row("Aplicativos visíveis", "Escolha o que aparece no início e na lista", "›") { showApps() },
            Row("Ordem dos cartões", "Reordene os apps de streaming da Home", "›") { showOrder(0) },
            Row("ATALHOS DO SISTEMA", header = true),
            Row("Wi-Fi", "", "Abrir") { SystemIntents.open(this, Settings.ACTION_WIFI_SETTINGS) },
            Row("Bluetooth", "", "Abrir") { SystemIntents.open(this, Settings.ACTION_BLUETOOTH_SETTINGS) },
            Row("Entradas (HDMI/TV)", "Só funciona em aparelhos com TV Input Framework", "Abrir") {
                SystemIntents.open(this, SystemIntents.TV_INPUTS)
            },
            Row("Som", "", "Abrir") { SystemIntents.open(this, Settings.ACTION_SOUND_SETTINGS) },
            Row("Tela", "", "Abrir") { SystemIntents.open(this, Settings.ACTION_DISPLAY_SETTINGS) },
            Row("SISTEMA", header = true),
            Row("Data e horário", DateText.date(now) + " • " + DateText.time(now), "Ajustar") {
                SystemIntents.open(this, Settings.ACTION_DATE_SETTINGS)
            },
            Row("Launcher padrão",
                if (isDefaultLauncher()) "O BrunoOS está definido como padrão" else "Outro launcher está definido como padrão",
                "Alterar") { SystemIntents.open(this, Settings.ACTION_HOME_SETTINGS) },
            Row("SOBRE O BRUNOOS", header = true),
            Row("Versão instalada", "", version),
            Row("Dispositivo", Build.MANUFACTURER + " " + Build.MODEL + " • Android " + Build.VERSION.RELEASE +
                " (API " + Build.VERSION.SDK_INT + ")"),
            Row("Teclas de atalho", "Vermelha, verde, amarela, azul e 1–7 abrem os cartões da Home. OK longo abre o menu do app."),
            Row("Reiniciar o launcher", "Fecha e abre o BrunoOS novamente", "OK") { restart() }
        )
        adapter.notifyDataSetChanged()
    }

    private fun showApps() {
        pageId = APPS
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

    private fun showOrder(select: Int) {
        pageId = ORDER
        tvTitle.text = "Ordem dos cartões"
        tvSub.text = if (moving >= 0) "▲ ▼ movem o cartão. OK solta."
        else "OK pega um cartão; depois use ▲ ▼ e OK para soltar."
        if (orderList.isEmpty()) orderList = AppRepository.orderedLabels(BrunoApp.prefs.order)
        rows = orderList.mapIndexed { i, label ->
            Row((i + 1).toString() + ". " + label, "", if (i == moving) "◆ movendo" else "") {
                moving = i
                showOrder(i)
            }
        }
        adapter.notifyDataSetChanged()
        list.setSelection(select)
    }

    private fun moveItem(d: Int) {
        val to = moving + d
        if (to < 0 || to >= orderList.size) return
        val t = orderList[moving]
        orderList[moving] = orderList[to]
        orderList[to] = t
        moving = to
        BrunoApp.prefs.order = orderList
        showOrder(to)
    }

    // ---------- ações ----------

    private fun isDefaultLauncher(): Boolean {
        val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val ri = packageManager.resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY)
        return ri?.activityInfo?.packageName == packageName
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

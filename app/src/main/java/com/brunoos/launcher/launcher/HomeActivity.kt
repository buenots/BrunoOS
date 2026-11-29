package com.brunoos.launcher.launcher

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.net.ConnectivityManager
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.brunoos.launcher.R
import com.brunoos.launcher.app.BrunoApp
import com.brunoos.launcher.applications.AppInfo
import com.brunoos.launcher.applications.AppRepository
import com.brunoos.launcher.components.CardStyle
import com.brunoos.launcher.components.HeaderButton
import com.brunoos.launcher.components.MenuItem
import com.brunoos.launcher.settings.SettingsActivity
import com.brunoos.launcher.theme.BackgroundView
import com.brunoos.launcher.theme.Palette
import com.brunoos.launcher.ui.AppGrid
import com.brunoos.launcher.ui.SearchPage
import com.brunoos.launcher.utils.DateText
import com.brunoos.launcher.utils.Ui
import java.util.Calendar

class HomeActivity : Activity() {
    private lateinit var tvTime: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvGreeting: TextView
    private lateinit var wifi: ImageView
    private lateinit var gear: HeaderButton
    private lateinit var content: FrameLayout
    private lateinit var homeGrid: AppGrid
    private lateinit var homeEmpty: TextView
    private val menu = ArrayList<MenuItem>()
    private var appsGrid: AppGrid? = null
    private var search: SearchPage? = null

    private var page = 0
    private var stamp = 0L
    private var loaded = false
    private var hasStreaming = false
    private var signature = "?"
    private var visibleApps: List<AppInfo> = emptyList()
    private var receiverOn = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context?, i: Intent?) {
            updateClock()
            updateNetwork()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Ui.init(this)
        stamp = BrunoApp.prefs.stamp
        setContentView(buildUi())
        Ui.immersive(window)
        linkFocus()
        menu[0].requestFocus()
    }

    private fun buildUi(): View {
        val prefs = BrunoApp.prefs
        val root = FrameLayout(this)
        root.clipChildren = false
        root.addView(BackgroundView(this, prefs.decorBackground), FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH))

        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.clipChildren = false
        root.addView(col, FrameLayout.LayoutParams(minOf(Ui.px(1672f), Ui.screenW), Ui.MATCH, Gravity.CENTER_HORIZONTAL))

        // Cabeçalho: logo, nome, Wi-Fi, configurações
        val header = LinearLayout(this)
        header.orientation = LinearLayout.HORIZONTAL
        header.gravity = Gravity.CENTER_VERTICAL
        header.setPadding(Ui.px(64f), Ui.px(32f), Ui.px(56f), 0)
        val logo = ImageView(this)
        logo.setImageResource(R.drawable.ic_launcher)
        header.addView(logo, LinearLayout.LayoutParams(Ui.px(68f), Ui.px(68f)))
        val name = Ui.text(this, 46f, Palette.TEXT, true)
        val sp = SpannableString("BrunoOS")
        sp.setSpan(ForegroundColorSpan(Palette.accent), 5, 7, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        name.text = sp
        header.addView(name, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply { leftMargin = Ui.px(22f) })
        header.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        wifi = ImageView(this)
        wifi.setImageResource(R.drawable.ic_wifi)
        wifi.setColorFilter(Palette.TEXT)
        header.addView(wifi, LinearLayout.LayoutParams(Ui.px(54f), Ui.px(54f)))
        gear = HeaderButton(this, R.drawable.ic_settings)
        gear.contentDescription = "Configurações"
        gear.setOnClickListener { openSettings() }
        header.addView(gear, LinearLayout.LayoutParams(Ui.px(66f), Ui.px(66f)).apply { leftMargin = Ui.px(36f) })
        col.addView(header, LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP))

        // Relógio + saudação
        val clockRow = LinearLayout(this)
        clockRow.orientation = LinearLayout.HORIZONTAL
        clockRow.gravity = Gravity.CENTER_VERTICAL
        clockRow.setPadding(Ui.px(82f), 0, 0, 0)
        val timeBox = LinearLayout(this)
        timeBox.orientation = LinearLayout.VERTICAL
        timeBox.gravity = Gravity.CENTER_HORIZONTAL
        tvTime = Ui.text(this, 88f, Palette.TEXT, true)
        tvDate = Ui.text(this, 24f, Palette.TEXT, false)
        timeBox.addView(tvTime, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP))
        timeBox.addView(tvDate, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply { topMargin = Ui.px(6f) })
        clockRow.addView(timeBox, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP))
        val divider = View(this)
        divider.setBackgroundColor(Palette.accent)
        clockRow.addView(divider, LinearLayout.LayoutParams(Ui.px(3f), Ui.px(134f)).apply { leftMargin = Ui.px(42f) })
        val greetBox = LinearLayout(this)
        greetBox.orientation = LinearLayout.VERTICAL
        tvGreeting = Ui.text(this, 54f, Palette.TEXT, true)
        val tvSub = Ui.text(this, 31f, Palette.TEXT_DIM, false)
        tvSub.text = "Aproveite seu BrunoOS"
        greetBox.addView(tvGreeting, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP))
        greetBox.addView(tvSub, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply { topMargin = Ui.px(10f) })
        clockRow.addView(greetBox, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply { leftMargin = Ui.px(60f) })
        col.addView(clockRow, LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.px(55f) })

        // Corpo: menu lateral + conteúdo
        val body = LinearLayout(this)
        body.orientation = LinearLayout.HORIZONTAL
        body.clipChildren = false
        col.addView(body, LinearLayout.LayoutParams(Ui.MATCH, 0, 1f).apply { topMargin = Ui.px(50f) })

        val menuCol = LinearLayout(this)
        menuCol.orientation = LinearLayout.VERTICAL
        menuCol.setPadding(Ui.px(25f), Ui.px(30f), 0, 0)
        val labels = arrayOf("Início", "Aplicativos", "Buscar", "Configurações")
        val icons = intArrayOf(R.drawable.ic_home, R.drawable.ic_apps, R.drawable.ic_search, R.drawable.ic_settings)
        for (i in 0 until 4) {
            val m = MenuItem(this, icons[i], labels[i])
            m.active = i == 0
            m.setOnClickListener { if (i == 3) openSettings() else showPage(i) }
            if (i < 3) m.setOnFocusChangeListener { _, has -> if (has) showPage(i) }
            menu.add(m)
            menuCol.addView(m, LinearLayout.LayoutParams(Ui.px(285f), Ui.px(76f)))
        }
        menu[0].nextFocusUpId = gear.id
        body.addView(menuCol, LinearLayout.LayoutParams(Ui.WRAP, Ui.MATCH))

        content = FrameLayout(this)
        content.clipChildren = false
        content.clipToPadding = false
        body.addView(content, LinearLayout.LayoutParams(0, Ui.MATCH, 1f).apply { leftMargin = Ui.px(10f) })

        homeGrid = AppGrid(this, 4, Ui.px(295f), Ui.px(186f), Ui.px(26f), false)
        homeGrid.nextFocusUpId = gear.id
        homeGrid.visibility = View.GONE
        content.addView(homeGrid, FrameLayout.LayoutParams(Ui.px(4 * 295f + 3 * 26f + 30f), Ui.MATCH, Gravity.START))

        homeEmpty = TextView(this)
        homeEmpty.id = View.generateViewId()
        homeEmpty.text = "Nenhum app de streaming encontrado.\nAbra Aplicativos para ver tudo que está instalado."
        homeEmpty.setTextColor(Palette.TEXT)
        homeEmpty.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, Ui.f(28f))
        homeEmpty.gravity = Gravity.CENTER
        homeEmpty.isFocusable = true
        homeEmpty.background = CardStyle.background(0xFF1B1D1B.toInt(), 0xFF0E100E.toInt(), 26f)
        homeEmpty.nextFocusUpId = gear.id
        homeEmpty.visibility = View.GONE
        homeEmpty.setOnClickListener { showPage(1); menu[1].requestFocus() }
        content.addView(homeEmpty, FrameLayout.LayoutParams(Ui.px(4 * 295f + 3 * 26f), Ui.px(186f), Gravity.START).apply {
            topMargin = Ui.px(14f)
            leftMargin = Ui.px(14f)
        })
        return root
    }

    // ---------- páginas ----------

    private fun showPage(i: Int) {
        if (i == page) return
        page = i
        for (k in 0 until 3) menu[k].active = (k == i)
        if (i == 1) ensureApps()
        if (i == 2) ensureSearch()
        applyVisibility()
        linkFocus()
        val shown: View? = when (i) { 0 -> if (hasStreaming) homeGrid else homeEmpty; 1 -> appsGrid; else -> search }
        shown?.let {
            it.alpha = 0f
            it.translationX = Ui.f(40f)
            it.animate().alpha(1f).translationX(0f).setDuration(220)
                .setInterpolator(android.view.animation.DecelerateInterpolator()).start()
        }
    }

    private fun ensureApps(): AppGrid {
        appsGrid?.let { return it }
        val g = AppGrid(this, 5, Ui.px(232f), Ui.px(150f), Ui.px(22f), true)
        g.nextFocusUpId = gear.id
        g.items = visibleApps
        content.addView(g, FrameLayout.LayoutParams(Ui.px(5 * 232f + 4 * 22f + 30f), Ui.MATCH, Gravity.START))
        appsGrid = g
        return g
    }

    private fun ensureSearch(): SearchPage {
        search?.let { return it }
        val s = SearchPage(this)
        s.field.nextFocusUpId = gear.id
        s.setSource(visibleApps)
        content.addView(s, FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH, Gravity.START))
        search = s
        return s
    }

    private fun applyVisibility() {
        val h = loaded && page == 0
        homeGrid.visibility = if (h && hasStreaming) View.VISIBLE else View.GONE
        homeEmpty.visibility = if (h && !hasStreaming) View.VISIBLE else View.GONE
        appsGrid?.visibility = if (page == 1) View.VISIBLE else View.GONE
        search?.visibility = if (page == 2) View.VISIBLE else View.GONE
    }

    /** Liga o foco entre menu <-> página ativa <-> botão de configurações. */
    private fun linkFocus() {
        val target = when (page) {
            0 -> if (hasStreaming) homeGrid.id else homeEmpty.id
            1 -> appsGrid?.id ?: homeGrid.id
            else -> search?.field?.id ?: homeGrid.id
        }
        for (m in menu) m.nextFocusRightId = target
        gear.nextFocusDownId = target
        val left = menu[page].id
        homeGrid.nextFocusLeftId = left
        homeEmpty.nextFocusLeftId = left
        appsGrid?.nextFocusLeftId = left
        search?.let {
            it.field.nextFocusLeftId = left
            it.grid.nextFocusLeftId = left
            it.grid.nextFocusUpId = it.field.id
        }
    }

    // ---------- dados ----------

    private fun reloadApps() {
        Thread {
            val all = AppRepository.loadInstalled(this)
            runOnUiThread { if (!isFinishing && !isDestroyed) applyApps(all) }
        }.start()
    }

    private fun applyApps(all: List<AppInfo>) {
        val first = !loaded
        loaded = true
        val hidden = BrunoApp.prefs.hidden
        val visible = all.filter { it.packageName !in hidden }
        val stream = AppRepository.streaming(visible)
        val sig = visible.joinToString(",") { it.packageName } + "|" + stream.joinToString(",") { it.label }
        if (sig != signature) {
            signature = sig
            com.brunoos.launcher.applications.IconCache.clear()
            visibleApps = visible
            hasStreaming = stream.isNotEmpty()
            homeGrid.items = stream
            appsGrid?.items = visible
            search?.setSource(visible)
        }
        applyVisibility()
        linkFocus()
        if (first && (currentFocus == null || currentFocus === menu[0])) {
            if (hasStreaming) homeGrid.requestFocus() else menu[0].requestFocus()
        }
    }

    // ---------- relógio / rede ----------

    private fun updateClock() {
        val c = Calendar.getInstance()
        tvTime.text = DateText.time(c)
        tvDate.text = DateText.date(c)
        tvGreeting.text = DateText.greeting(c.get(Calendar.HOUR_OF_DAY))
    }

    @Suppress("DEPRECATION")
    private fun updateNetwork() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val on = try { cm.activeNetworkInfo?.isConnected == true } catch (e: Exception) { false }
        wifi.alpha = if (on) 1f else 0.3f
        wifi.contentDescription = if (on) "Conectado" else "Sem conexão"
    }

    // ---------- ciclo de vida ----------

    @Suppress("DEPRECATION")
    override fun onStart() {
        super.onStart()
        if (BrunoApp.prefs.stamp != stamp) {
            recreate()
            return
        }
        val f = IntentFilter()
        f.addAction(Intent.ACTION_TIME_TICK)
        f.addAction(Intent.ACTION_TIME_CHANGED)
        f.addAction(Intent.ACTION_TIMEZONE_CHANGED)
        f.addAction(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(receiver, f)
        receiverOn = true
        updateClock()
        updateNetwork()
        reloadApps()
    }

    override fun onStop() {
        if (receiverOn) {
            unregisterReceiver(receiver)
            receiverOn = false
        }
        super.onStop()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (page != 0) {
            showPage(0)
            menu[0].requestFocus()
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) Ui.immersive(window)
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        // Launcher nunca fecha: Voltar só retorna ao Início.
        if (page != 0) {
            showPage(0)
            menu[0].requestFocus()
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_SETTINGS || keyCode == KeyEvent.KEYCODE_MENU) {
            openSettings()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun openSettings() {
        startActivity(Intent(this, SettingsActivity::class.java))
    }
}

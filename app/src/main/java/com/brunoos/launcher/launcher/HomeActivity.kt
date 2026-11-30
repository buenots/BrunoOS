package com.brunoos.launcher.launcher

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.brunoos.launcher.R
import com.brunoos.launcher.app.BrunoApp
import com.brunoos.launcher.applications.AppInfo
import com.brunoos.launcher.applications.AppLauncher
import com.brunoos.launcher.applications.AppRepository
import com.brunoos.launcher.applications.IconCache
import com.brunoos.launcher.components.CardStyle
import com.brunoos.launcher.components.HeaderButton
import com.brunoos.launcher.components.MenuItem
import com.brunoos.launcher.settings.SettingsActivity
import com.brunoos.launcher.theme.BackgroundView
import com.brunoos.launcher.theme.Palette
import com.brunoos.launcher.ui.AmbientView
import com.brunoos.launcher.ui.AppGrid
import com.brunoos.launcher.ui.AppMenu
import com.brunoos.launcher.ui.SearchPage
import com.brunoos.launcher.utils.DateText
import com.brunoos.launcher.utils.SystemIntents
import com.brunoos.launcher.utils.Ui
import java.util.Calendar

class HomeActivity : Activity() {
    private lateinit var col: LinearLayout
    private lateinit var tvTime: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvGreeting: TextView
    private lateinit var wifi: HeaderButton
    private lateinit var gear: HeaderButton
    private lateinit var content: FrameLayout
    private lateinit var homeGrid: AppGrid
    private lateinit var homeEmpty: TextView
    private lateinit var nightOverlay: View
    private lateinit var ambient: AmbientView
    private val menu = ArrayList<MenuItem>()
    private var appsGrid: AppGrid? = null
    private var search: SearchPage? = null

    private val handler = Handler(Looper.getMainLooper())
    private val reload = Runnable { reloadApps() }
    private val idle = Runnable { showAmbient() }

    private var page = 0
    private var stamp = 0L
    private var loaded = false
    private var hasHome = false
    private var ambientOn = false
    private var signature = "?"
    private var pkgSignature = "?"
    private var allApps: List<AppInfo> = emptyList()
    private var visibleApps: List<AppInfo> = emptyList()
    private var orderedApps: List<AppInfo> = emptyList()
    private var streamApps: List<AppInfo> = emptyList()
    private var receiversOn = false

    private val timeReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context?, i: Intent?) {
            updateClock()
            updateNetwork()
        }
    }

    // instalação/remoção/atualização de apps: atualiza a lista na hora (com pequeno atraso para juntar eventos)
    private val pkgReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context?, i: Intent?) {
            handler.removeCallbacks(reload)
            handler.postDelayed(reload, 600)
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
        root.addView(BackgroundView(this, prefs.decor), FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH))

        col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.clipChildren = false
        root.addView(col, FrameLayout.LayoutParams(minOf(Ui.px(1672f), Ui.screenW), Ui.MATCH, Gravity.CENTER_HORIZONTAL))

        // Cabeçalho
        val header = LinearLayout(this)
        header.orientation = LinearLayout.HORIZONTAL
        header.gravity = Gravity.CENTER_VERTICAL
        header.setPadding(Ui.px(64f), Ui.px(32f), Ui.px(50f), 0)
        val logo = ImageView(this)
        logo.setImageResource(R.drawable.ic_launcher)
        header.addView(logo, LinearLayout.LayoutParams(Ui.px(68f), Ui.px(68f)))
        val name = Ui.text(this, 46f, Palette.TEXT, true)
        val sp = SpannableString("BrunoOS")
        sp.setSpan(ForegroundColorSpan(Palette.accent), 5, 7, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        name.text = sp
        header.addView(name, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply { leftMargin = Ui.px(22f) })
        header.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        wifi = HeaderButton(this, R.drawable.ic_wifi, false)
        wifi.contentDescription = "Wi-Fi"
        wifi.setOnClickListener { SystemIntents.open(this, Settings.ACTION_WIFI_SETTINGS) }
        header.addView(wifi, LinearLayout.LayoutParams(Ui.px(66f), Ui.px(66f)))
        gear = HeaderButton(this, R.drawable.ic_settings, true)
        gear.contentDescription = "Configurações"
        gear.setOnClickListener { openSettings() }
        header.addView(gear, LinearLayout.LayoutParams(Ui.px(66f), Ui.px(66f)).apply { leftMargin = Ui.px(30f) })
        col.addView(header, LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP))
        gear.nextFocusLeftId = wifi.id
        wifi.nextFocusRightId = gear.id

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

        // Corpo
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
        homeGrid.onLongPress = { app -> openAppMenu(app) }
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

        // Modo noturno (um único retângulo translúcido) e modo ambiente
        nightOverlay = View(this)
        nightOverlay.setBackgroundColor(0x70000000)
        nightOverlay.visibility = View.GONE
        root.addView(nightOverlay, FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH))
        ambient = AmbientView(this)
        ambient.visibility = View.GONE
        root.addView(ambient, FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH))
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
        if (BrunoApp.prefs.animations) {
            val shown: View? = when (i) { 0 -> if (hasHome) homeGrid else homeEmpty; 1 -> appsGrid; else -> search }
            shown?.let {
                it.alpha = 0f
                it.translationX = Ui.f(40f)
                it.animate().alpha(1f).translationX(0f).setDuration(220)
                    .setInterpolator(DecelerateInterpolator()).start()
            }
        }
    }

    private fun ensureApps(): AppGrid {
        appsGrid?.let { return it }
        val g = AppGrid(this, 5, Ui.px(232f), Ui.px(150f), Ui.px(22f), true)
        g.nextFocusUpId = gear.id
        g.onLongPress = { app -> openAppMenu(app) }
        g.items = orderedApps
        content.addView(g, FrameLayout.LayoutParams(Ui.px(5 * 232f + 4 * 22f + 30f), Ui.MATCH, Gravity.START))
        appsGrid = g
        return g
    }

    private fun ensureSearch(): SearchPage {
        search?.let { return it }
        val s = SearchPage(this)
        s.field.nextFocusUpId = gear.id
        s.grid.onLongPress = { app -> openAppMenu(app) }
        s.setSource(visibleApps)
        content.addView(s, FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH, Gravity.START))
        search = s
        return s
    }

    private fun applyVisibility() {
        val h = loaded && page == 0
        homeGrid.visibility = if (h && hasHome) View.VISIBLE else View.GONE
        homeEmpty.visibility = if (h && !hasHome) View.VISIBLE else View.GONE
        appsGrid?.visibility = if (page == 1) View.VISIBLE else View.GONE
        search?.visibility = if (page == 2) View.VISIBLE else View.GONE
    }

    /** Liga o foco entre menu <-> página ativa <-> Wi-Fi/configurações. */
    private fun linkFocus() {
        val target = when (page) {
            0 -> if (hasHome) homeGrid.id else homeEmpty.id
            1 -> appsGrid?.id ?: homeGrid.id
            else -> search?.field?.id ?: homeGrid.id
        }
        for (m in menu) m.nextFocusRightId = target
        gear.nextFocusDownId = target
        wifi.nextFocusDownId = target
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

    private fun openAppMenu(app: AppInfo) {
        AppMenu(this, app) {
            signature = "?"
            applyApps(allApps)
        }.show()
    }

    // ---------- dados ----------

    private fun reloadApps() {
        Thread {
            val all = AppRepository.loadInstalled(this)
            runOnUiThread { if (!isFinishing && !isDestroyed) applyApps(all) }
        }.start()
    }

    private fun applyApps(all: List<AppInfo>) {
        allApps = all
        val first = !loaded
        loaded = true
        val p = BrunoApp.prefs
        val hidden = p.hidden
        val visible = all.filter { it.packageName !in hidden }
        streamApps = AppRepository.streaming(visible, p.order)
        val home = AppRepository.homeItems(visible, streamApps, p.favorites)
        val apps = AppRepository.appsOrdered(visible, p.favorites, p.recents)

        val pkgSig = visible.joinToString(",") { it.packageName }
        if (pkgSig != pkgSignature) {
            pkgSignature = pkgSig
            IconCache.clear()
        }
        val sig = pkgSig + "|" + home.joinToString(",") { it.packageName } + "|" +
            apps.take(20).joinToString(",") { it.packageName } + "|" + p.favorites.joinToString(",")
        if (sig != signature) {
            signature = sig
            visibleApps = visible
            orderedApps = apps
            hasHome = home.isNotEmpty()
            homeGrid.items = home
            appsGrid?.items = apps
            search?.setSource(visible)
        }
        applyVisibility()
        linkFocus()
        if (first && (currentFocus == null || currentFocus === menu[0])) {
            if (hasHome) homeGrid.requestFocus() else menu[0].requestFocus()
        }
    }

    // ---------- relógio / rede / noite / ambiente ----------

    private val shiftX = intArrayOf(0, 6, 6, 0)
    private val shiftY = intArrayOf(0, 0, 6, 6)

    private fun updateClock() {
        val c = Calendar.getInstance()
        tvTime.text = DateText.time(c)
        tvDate.text = DateText.date(c)
        val h = c.get(Calendar.HOUR_OF_DAY)
        tvGreeting.text = DateText.greeting(h)
        // proteção contra burn-in: o layout anda alguns pixels a cada 10 minutos
        val k = (c.get(Calendar.MINUTE) / 10) % 4
        col.translationX = Ui.f(shiftX[k].toFloat())
        col.translationY = Ui.f(shiftY[k].toFloat())
        // modo noturno
        val mode = BrunoApp.prefs.night
        val night = mode == 2 || (mode == 0 && (h >= 22 || h < 6))
        nightOverlay.visibility = if (night) View.VISIBLE else View.GONE
        if (ambientOn) ambient.update(c)
    }

    @Suppress("DEPRECATION")
    private fun updateNetwork() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val on = try { cm.activeNetworkInfo?.isConnected == true } catch (e: Exception) { false }
        wifi.alpha = if (on) 1f else 0.3f
        wifi.contentDescription = if (on) "Wi-Fi: conectado" else "Wi-Fi: sem conexão"
    }

    private fun resetIdle() {
        handler.removeCallbacks(idle)
        val m = BrunoApp.prefs.ambientMinutes
        if (m > 0 && !ambientOn) handler.postDelayed(idle, m * 60_000L)
    }

    private fun showAmbient() {
        ambientOn = true
        ambient.update(Calendar.getInstance())
        ambient.visibility = View.VISIBLE
    }

    private fun hideAmbient() {
        ambientOn = false
        ambient.visibility = View.GONE
        resetIdle()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (ambientOn) {
            if (event.action == KeyEvent.ACTION_UP) hideAmbient()
            return true
        }
        resetIdle()
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ambientOn) {
            if (ev.action == MotionEvent.ACTION_UP) hideAmbient()
            return true
        }
        resetIdle()
        return super.dispatchTouchEvent(ev)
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
        registerReceiver(timeReceiver, f)
        val pf = IntentFilter()
        pf.addAction(Intent.ACTION_PACKAGE_ADDED)
        pf.addAction(Intent.ACTION_PACKAGE_REMOVED)
        pf.addAction(Intent.ACTION_PACKAGE_CHANGED)
        pf.addDataScheme("package")
        registerReceiver(pkgReceiver, pf)
        receiversOn = true
        updateClock()
        updateNetwork()
        reloadApps()
        resetIdle()
    }

    override fun onStop() {
        if (receiversOn) {
            unregisterReceiver(timeReceiver)
            unregisterReceiver(pkgReceiver)
            receiversOn = false
        }
        handler.removeCallbacks(idle)
        handler.removeCallbacks(reload)
        if (ambientOn) {
            ambientOn = false
            ambient.visibility = View.GONE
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

    /** Teclas coloridas e números 1–7 abrem os cartões de streaming; Buscar abre a busca. */
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_SETTINGS, KeyEvent.KEYCODE_MENU -> {
                openSettings()
                return true
            }
            KeyEvent.KEYCODE_SEARCH -> {
                showPage(2)
                search?.field?.requestFocus()
                return true
            }
            KeyEvent.KEYCODE_PROG_RED -> if (openStream(0)) return true
            KeyEvent.KEYCODE_PROG_GREEN -> if (openStream(1)) return true
            KeyEvent.KEYCODE_PROG_YELLOW -> if (openStream(2)) return true
            KeyEvent.KEYCODE_PROG_BLUE -> if (openStream(3)) return true
            in KeyEvent.KEYCODE_1..KeyEvent.KEYCODE_7 -> if (openStream(keyCode - KeyEvent.KEYCODE_1)) return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun openStream(i: Int): Boolean {
        val a = streamApps.getOrNull(i) ?: return false
        AppLauncher.launch(this, a)
        return true
    }

    private fun openSettings() {
        startActivity(Intent(this, SettingsActivity::class.java))
    }
}

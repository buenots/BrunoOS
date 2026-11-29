package com.bruno.brunoos

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val background = Color.rgb(12, 16, 15)
    private val panel = Color.rgb(24, 31, 29)
    private val accent = Color.rgb(116, 210, 151)
    private val muted = Color.rgb(163, 177, 169)
    private lateinit var root: LinearLayout
    private var selectedIndex = 0
    private val appCards = mutableListOf<TextView>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = background
        window.navigationBarColor = background
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        buildHome()
    }

    private fun buildHome() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(26), dp(22), dp(26), dp(20))
            setBackgroundColor(this@MainActivity.background)
            isFocusableInTouchMode = true
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "BrunoOS"
            textSize = 27f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }
        val spacer = View(this)
        val date = TextView(this).apply {
            text = SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date())
            textSize = 14f
            setTextColor(muted)
        }
        header.addView(brand)
        header.addView(spacer, LinearLayout.LayoutParams(0, 1, 1f))
        header.addView(date)
        root.addView(header)

        val greeting = TextView(this).apply {
            text = "Tudo no seu lugar."
            textSize = 15f
            setTextColor(muted)
            setPadding(0, dp(8), 0, dp(20))
        }
        root.addView(greeting)

        val section = TextView(this).apply {
            text = "SEUS APLICATIVOS"
            textSize = 11f
            letterSpacing = 0.12f
            setTextColor(accent)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, dp(12))
        }
        root.addView(section)

        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val apps = loadLaunchableApps()
        if (apps.isEmpty()) {
            val empty = TextView(this).apply {
                text = "Nenhum aplicativo encontrado."
                textSize = 16f
                setTextColor(Color.WHITE)
                setPadding(dp(16), dp(20), dp(16), dp(20))
            }
            list.addView(empty)
        } else {
            apps.forEachIndexed { index, app ->
                val card = TextView(this).apply {
                    text = "  ${app.loadLabel(packageManager)}"
                    textSize = 17f
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(16), 0, dp(16), 0)
                    minHeight = dp(58)
                    setBackground(rounded(panel, dp(13)))
                    isFocusable = true
                    isFocusableInTouchMode = true
                    tag = app.activityInfo.packageName
                    setOnClickListener { launchApp(tag as String) }
                    setOnFocusChangeListener { view, hasFocus ->
                        view.background = rounded(if (hasFocus) Color.rgb(43, 76, 58) else panel, dp(13))
                        if (hasFocus) selectedIndex = index
                    }
                }
                val params = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(58)
                )
                params.bottomMargin = dp(9)
                list.addView(card, params)
                appCards.add(card)
            }
        }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val footer = TextView(this).apply {
            text = "BRUNOOS  •  VERSÃO 0.1.0"
            textSize = 10f
            letterSpacing = 0.1f
            setTextColor(muted)
            setPadding(0, dp(14), 0, 0)
        }
        root.addView(footer)
        setContentView(root)
        root.requestFocus()
        appCards.firstOrNull()?.requestFocus()
    }

    private fun loadLaunchableApps(): List<android.content.pm.ResolveInfo> {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.getDefault()) }
    }

    private fun launchApp(packageName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName) ?: return
        try {
            startActivity(launch)
        } catch (_: Exception) {
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}

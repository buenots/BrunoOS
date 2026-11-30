package com.brunoos.launcher.ui

import android.app.Activity
import android.app.Dialog
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.view.ViewGroup
import android.view.Window
import android.widget.LinearLayout
import com.brunoos.launcher.app.BrunoApp
import com.brunoos.launcher.applications.AppInfo
import com.brunoos.launcher.applications.AppLauncher
import com.brunoos.launcher.components.CardStyle
import com.brunoos.launcher.theme.Palette
import com.brunoos.launcher.utils.SystemIntents
import com.brunoos.launcher.utils.Ui

/** Menu do OK longo: Abrir, Fixar/Remover favorito, Ocultar, Informações. */
class AppMenu(private val act: Activity, private val app: AppInfo, private val onChanged: () -> Unit) {
    fun show() {
        val prefs = BrunoApp.prefs
        val d = Dialog(act)
        d.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val box = LinearLayout(act)
        box.orientation = LinearLayout.VERTICAL
        val pad = Ui.px(28f)
        box.setPadding(pad, pad, pad, pad)
        val bg = GradientDrawable()
        bg.setColor(0xFF121412.toInt())
        bg.cornerRadius = Ui.f(28f)
        bg.setStroke(Ui.px(2f), 0x33FFFFFF)
        box.background = bg

        val title = Ui.text(act, 32f, Palette.TEXT, true)
        title.text = app.label
        box.addView(title, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply { bottomMargin = Ui.px(6f) })

        fun add(text: String, action: () -> Unit) {
            val t = Ui.text(act, 28f, Palette.TEXT, false)
            t.text = text
            t.isFocusable = true
            t.setPadding(Ui.px(24f), Ui.px(16f), Ui.px(24f), Ui.px(16f))
            t.background = CardStyle.background(0x1AFFFFFF, 0x1AFFFFFF, 18f)
            t.setOnClickListener {
                d.dismiss()
                action()
            }
            box.addView(t, LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.px(10f) })
        }

        add("Abrir") { AppLauncher.launch(act, app) }
        add(if (prefs.isFavorite(app.packageName)) "Remover dos favoritos" else "Fixar nos favoritos") {
            prefs.toggleFavorite(app.packageName)
            onChanged()
        }
        add("Ocultar do BrunoOS") {
            prefs.setHidden(app.packageName, true)
            onChanged()
        }
        add("Informações do app") { SystemIntents.appInfo(act, app.packageName) }

        d.setContentView(box, ViewGroup.LayoutParams(Ui.px(560f), Ui.WRAP))
        d.window?.setBackgroundDrawable(ColorDrawable(0))
        d.show()
        d.window?.setLayout(Ui.px(560f), Ui.WRAP)
        box.getChildAt(1)?.requestFocus()
    }
}

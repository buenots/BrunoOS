package com.brunoos.launcher.components

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import com.brunoos.launcher.app.BrunoApp
import com.brunoos.launcher.applications.AppInfo
import com.brunoos.launcher.applications.IconCache
import com.brunoos.launcher.theme.Palette
import com.brunoos.launcher.utils.Ui

class AppCard(ctx: Context, compact: Boolean, private val cardW: Int, private val cardH: Int) : FrameLayout(ctx) {
    private val iconSize = Ui.px(if (compact) 76f else 104f)
    private val inset = Ui.px(3f)
    private val column = LinearLayout(ctx)
    private val icon = ImageView(ctx)
    private val label = Ui.text(ctx, if (compact) 22f else 27f, Palette.TEXT, false)
    private val banner = ImageView(ctx)
    private val star = Ui.text(ctx, if (compact) 26f else 34f, Palette.accent, true)

    init {
        column.orientation = LinearLayout.VERTICAL
        column.gravity = Gravity.CENTER
        val pad = Ui.px(10f)
        column.setPadding(pad, 0, pad, 0)
        column.addView(icon, LinearLayout.LayoutParams(iconSize, iconSize))
        label.gravity = Gravity.CENTER
        column.addView(label, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply {
            topMargin = Ui.px(if (compact) 8f else 12f)
        })
        addView(column, FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH))

        banner.scaleType = ImageView.ScaleType.FIT_XY
        addView(banner, FrameLayout.LayoutParams(cardW - 2 * inset, cardH - 2 * inset, Gravity.CENTER))

        star.text = "★"
        star.setShadowLayer(Ui.f(6f), 0f, 0f, Color.BLACK)
        addView(star, FrameLayout.LayoutParams(Ui.WRAP, Ui.WRAP, Gravity.TOP or Gravity.END).apply {
            topMargin = Ui.px(10f)
            rightMargin = Ui.px(16f)
        })
    }

    fun bind(app: AppInfo) {
        val e = app.entry
        background = CardStyle.background(e?.tint ?: 0xFF1B1D1B.toInt(), e?.tintEnd ?: 0xFF0E100E.toInt(), 26f)
        val pm = context.packageManager
        val b = IconCache.banner(pm, app, cardW - 2 * inset, cardH - 2 * inset, Ui.f(23f))
        if (b != null) {
            banner.setImageBitmap(b)
            banner.visibility = View.VISIBLE
            column.visibility = View.GONE
        } else {
            banner.visibility = View.GONE
            column.visibility = View.VISIBLE
            label.text = app.label
            icon.setImageBitmap(IconCache.get(pm, app, iconSize))
        }
        star.visibility = if (BrunoApp.prefs.isFavorite(app.packageName)) View.VISIBLE else View.GONE
        contentDescription = app.label
    }

    override fun setSelected(selected: Boolean) {
        super.setSelected(selected)
        val t = if (selected) 1.09f else 1f
        val lift = if (selected) -Ui.f(6f) else 0f
        if (!BrunoApp.prefs.animations) {
            animate().cancel()
            scaleX = if (selected) 1.04f else 1f
            scaleY = scaleX
            translationY = 0f
            return
        }
        animate().scaleX(t).scaleY(t).translationY(lift)
            .setInterpolator(if (selected) OvershootInterpolator(2.2f) else DecelerateInterpolator())
            .setDuration(if (selected) 220L else 140L)
            .start()
    }
}

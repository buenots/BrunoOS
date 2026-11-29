package com.brunoos.launcher.components

import android.content.Context
import android.view.Gravity
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import com.brunoos.launcher.applications.AppInfo
import com.brunoos.launcher.applications.IconCache
import com.brunoos.launcher.theme.Palette
import com.brunoos.launcher.utils.Ui

class AppCard(ctx: Context, compact: Boolean) : LinearLayout(ctx) {
    private val iconSize = Ui.px(if (compact) 76f else 104f)
    private val icon = ImageView(ctx)
    private val label = Ui.text(ctx, if (compact) 22f else 27f, Palette.TEXT, false)

    init {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        val pad = Ui.px(10f)
        setPadding(pad, 0, pad, 0)
        addView(icon, LinearLayout.LayoutParams(iconSize, iconSize))
        label.gravity = Gravity.CENTER
        addView(label, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply {
            topMargin = Ui.px(if (compact) 8f else 12f)
        })
    }

    fun bind(app: AppInfo) {
        val e = app.entry
        background = CardStyle.background(e?.tint ?: 0xFF1B1D1B.toInt(), e?.tintEnd ?: 0xFF0E100E.toInt(), 26f)
        label.text = app.label
        icon.setImageBitmap(IconCache.get(context.packageManager, app, iconSize))
        contentDescription = app.label
    }

    override fun setSelected(selected: Boolean) {
        super.setSelected(selected)
        val t = if (selected) 1.09f else 1f
        val lift = if (selected) -Ui.f(6f) else 0f
        animate().scaleX(t).scaleY(t).translationY(lift)
            .setInterpolator(if (selected) OvershootInterpolator(2.2f) else DecelerateInterpolator())
            .setDuration(if (selected) 220L else 140L)
            .start()
    }
}

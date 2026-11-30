package com.brunoos.launcher.components

import android.content.Context
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import com.brunoos.launcher.app.BrunoApp
import com.brunoos.launcher.theme.Palette
import com.brunoos.launcher.utils.Ui

class MenuItem(ctx: Context, iconRes: Int, text: String) : LinearLayout(ctx) {
    private val icon = ImageView(ctx)
    private val label = Ui.text(ctx, 28f, Palette.TEXT_DIM, false)

    var active: Boolean = false
        set(v) { field = v; refresh() }

    init {
        id = View.generateViewId()
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        isFocusable = true
        setPadding(Ui.px(30f), 0, Ui.px(16f), 0)
        icon.setImageResource(iconRes)
        addView(icon, LinearLayout.LayoutParams(Ui.px(40f), Ui.px(40f)))
        label.text = text
        addView(label, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply { leftMargin = Ui.px(26f) })
        refresh()
    }

    private fun refresh() {
        val bg = GradientDrawable()
        bg.cornerRadius = Ui.f(38f)
        val color: Int
        if (active) {
            bg.setColor(Palette.accent)
            if (isFocused) bg.setStroke(Ui.px(3f), Color.WHITE)
            color = Palette.ON_ACCENT
        } else if (isFocused) {
            bg.setColor(0x26FFFFFF)
            bg.setStroke(Ui.px(3f), Palette.accent)
            color = Palette.TEXT
        } else {
            bg.setColor(Color.TRANSPARENT)
            color = Palette.TEXT_DIM
        }
        background = bg
        label.setTextColor(color)
        icon.setColorFilter(color)
    }

    override fun onFocusChanged(gainFocus: Boolean, direction: Int, previouslyFocusedRect: Rect?) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
        refresh()
        pivotX = 0f
        pivotY = height / 2f
        val t = if (gainFocus) 1.07f else 1f
        if (!BrunoApp.prefs.animations) {
            animate().cancel()
            scaleX = t
            scaleY = t
            return
        }
        animate().scaleX(t).scaleY(t)
            .setInterpolator(if (gainFocus) OvershootInterpolator(2f) else DecelerateInterpolator())
            .setDuration(if (gainFocus) 200L else 130L).start()
    }
}

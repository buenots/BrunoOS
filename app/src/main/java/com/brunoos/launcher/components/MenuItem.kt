package com.brunoos.launcher.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import com.brunoos.launcher.app.BrunoApp
import com.brunoos.launcher.theme.Palette
import com.brunoos.launcher.theme.Type
import com.brunoos.launcher.utils.Ui

class MenuItem(ctx: Context, iconRes: Int, text: String) : LinearLayout(ctx) {
    private val icon = ImageView(ctx)
    private val label = Ui.text(ctx, Type.BODY, Palette.TEXT_DIM, false)
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    var active: Boolean = false
        set(v) { field = v; refresh() }

    init {
        id = View.generateViewId()
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        isFocusable = true
        setPadding(Ui.px(44f), 0, Ui.px(16f), 0)
        icon.setImageResource(iconRes)
        addView(icon, LinearLayout.LayoutParams(Ui.px(40f), Ui.px(40f)))
        label.text = text
        addView(label, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply { leftMargin = Ui.px(26f) })
        refresh()
    }

    private fun refresh() {
        val bg: GradientDrawable
        val color: Int
        if (active) {
            // pílula com gradiente sutil
            bg = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Palette.accent, Palette.mix(Palette.accent, Color.BLACK, 0.22f)))
            if (isFocused) bg.setStroke(Ui.px(3f), Color.WHITE)
            color = Palette.ON_ACCENT
        } else if (isFocused) {
            bg = GradientDrawable()
            bg.setColor(0x26FFFFFF)
            bg.setStroke(Ui.px(3f), Palette.accent)
            color = Palette.TEXT
        } else {
            bg = GradientDrawable()
            bg.setColor(Color.TRANSPARENT)
            color = Palette.TEXT_DIM
        }
        bg.cornerRadius = Ui.f(38f)
        background = InsetDrawable(bg, Ui.px(14f), 0, 0, 0)
        label.setTextColor(color)
        icon.setColorFilter(color)
        barPaint.color = Palette.accent
        invalidate()
    }

    /** Barrinha vertical que marca a página ativa. */
    override fun dispatchDraw(c: Canvas) {
        super.dispatchDraw(c)
        if (active) {
            val bh = height * 0.5f
            val top = (height - bh) / 2f
            c.drawRoundRect(Ui.f(3f), top, Ui.f(8f), top + bh, Ui.f(3f), Ui.f(3f), barPaint)
        }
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

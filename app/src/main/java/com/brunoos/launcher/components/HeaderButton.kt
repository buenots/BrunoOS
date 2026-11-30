package com.brunoos.launcher.components

import android.content.Context
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import com.brunoos.launcher.app.BrunoApp
import com.brunoos.launcher.theme.Palette
import com.brunoos.launcher.utils.Ui

class HeaderButton(ctx: Context, res: Int, private val spin: Boolean = false) : ImageView(ctx) {
    init {
        id = View.generateViewId()
        setImageResource(res)
        setColorFilter(Palette.TEXT)
        scaleType = ImageView.ScaleType.FIT_CENTER
        val p = Ui.px(9f)
        setPadding(p, p, p, p)
        isFocusable = true
        val ring = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(0x26FFFFFF)
            setStroke(Ui.px(3f), Palette.accent)
        }
        background = StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_focused), ring)
            addState(intArrayOf(), ColorDrawable(0))
        }
    }

    override fun onFocusChanged(gainFocus: Boolean, direction: Int, previouslyFocusedRect: Rect?) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
        val t = if (gainFocus) 1.18f else 1f
        val rot = if (gainFocus && spin) 45f else 0f
        if (!BrunoApp.prefs.animations) {
            animate().cancel()
            scaleX = t
            scaleY = t
            rotation = rot
            return
        }
        animate().scaleX(t).scaleY(t).rotation(rot)
            .setInterpolator(DecelerateInterpolator()).setDuration(200).start()
    }
}

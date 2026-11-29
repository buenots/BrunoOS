package com.brunoos.launcher.components

import android.content.Context
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.view.View
import android.widget.ImageView
import com.brunoos.launcher.theme.Palette
import com.brunoos.launcher.utils.Ui

class HeaderButton(ctx: Context, res: Int) : ImageView(ctx) {
    override fun onFocusChanged(gainFocus: Boolean, direction: Int, previouslyFocusedRect: android.graphics.Rect?) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
        val t = if (gainFocus) 1.18f else 1f
        animate().scaleX(t).scaleY(t).rotation(if (gainFocus) 45f else 0f)
            .setInterpolator(android.view.animation.DecelerateInterpolator()).setDuration(200).start()
    }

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
}

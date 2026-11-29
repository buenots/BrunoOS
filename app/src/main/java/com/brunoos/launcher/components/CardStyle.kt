package com.brunoos.launcher.components

import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import com.brunoos.launcher.theme.Palette
import com.brunoos.launcher.utils.Ui

object CardStyle {
    /** Fundo arredondado; selecionado/focado ganha borda na cor de destaque. */
    fun background(c1: Int, c2: Int, radius: Float): StateListDrawable {
        fun shape(stroke: Int, w: Int) =
            GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(c1, c2)).apply {
                cornerRadius = Ui.f(radius)
                setStroke(w, stroke)
            }
        val on = shape(Palette.accent, Ui.px(4f).coerceAtLeast(2))
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_selected), on)
            addState(intArrayOf(android.R.attr.state_focused), on)
            addState(intArrayOf(), shape(0x2EFFFFFF, Ui.px(1.5f).coerceAtLeast(1)))
        }
    }
}

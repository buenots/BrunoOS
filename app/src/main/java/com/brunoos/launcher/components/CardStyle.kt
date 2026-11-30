package com.brunoos.launcher.components

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.StateListDrawable
import com.brunoos.launcher.theme.Design
import com.brunoos.launcher.theme.Palette
import com.brunoos.launcher.utils.Ui

object CardStyle {
    /** Fundo arredondado. Selecionado/focado: borda dupla (halo translúcido + linha) na cor de destaque. */
    fun background(c1: Int, c2: Int, radius: Float = Design.RADIUS): StateListDrawable {
        val r = Ui.f(radius)
        val thin = Ui.px(Design.BORDER).coerceAtLeast(1)
        val h = Ui.px(Design.BORDER_ON).coerceAtLeast(2)
        fun fill() = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(c1, c2)).apply { cornerRadius = r }
        val rest = fill().apply { setStroke(thin, 0x2EFFFFFF) }
        val halo = GradientDrawable().apply {
            cornerRadius = r + h
            setColor(Color.TRANSPARENT)
            setStroke(h, Palette.alpha(Palette.accent, 110))
        }
        val core = fill().apply { setStroke(Ui.px(3f).coerceAtLeast(2), Palette.accent) }
        val on = LayerDrawable(arrayOf<Drawable>(halo, core))
        on.setLayerInset(1, h, h, h, h)
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_selected), on)
            addState(intArrayOf(android.R.attr.state_focused), on)
            addState(intArrayOf(), rest)
        }
    }
}

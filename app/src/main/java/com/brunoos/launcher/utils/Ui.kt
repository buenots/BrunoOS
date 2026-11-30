package com.brunoos.launcher.utils

import android.content.Context
import android.graphics.Typeface
import android.text.TextUtils
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.TextView

/** Escala a interface (desenhada em 1672x941) para qualquer resolução/proporção. */
object Ui {
    const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
    const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

    var s = 1f
    var screenW = 1672
    var screenH = 941

    fun init(ctx: Context) {
        val m = ctx.resources.displayMetrics
        screenW = maxOf(m.widthPixels, m.heightPixels)
        screenH = minOf(m.widthPixels, m.heightPixels)
        s = minOf(screenW / 1672f, screenH / 941f)
    }

    fun f(v: Float): Float = v * s
    fun px(v: Float): Int = (v * s + 0.5f).toInt()

    fun text(ctx: Context, size: Float, color: Int, bold: Boolean = false): TextView {
        val t = TextView(ctx)
        t.setTextSize(TypedValue.COMPLEX_UNIT_PX, f(size))
        t.setTextColor(color)
        t.typeface = if (bold) Typeface.create("sans-serif", Typeface.BOLD)
        else Typeface.create("sans-serif-medium", Typeface.NORMAL)
        t.setIncludeFontPadding(false)
        t.maxLines = 1
        t.ellipsize = TextUtils.TruncateAt.END
        return t
    }

    /** Sombra leve para texto sobre o fundo com gradiente. */
    fun shadow(t: TextView) = t.setShadowLayer(f(8f), 0f, f(2f), 0xCC000000.toInt())

    @Suppress("DEPRECATION")
    fun immersive(w: Window) {
        w.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
    }
}

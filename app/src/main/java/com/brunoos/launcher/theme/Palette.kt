package com.brunoos.launcher.theme

import android.graphics.Color
import com.brunoos.launcher.settings.Prefs

object Palette {
    val BLACK = Color.BLACK
    val TEXT = Color.WHITE
    val TEXT_DIM = 0xFFB4BAB4.toInt()
    val ON_ACCENT = 0xFF04130A.toInt()

    class Accent(val name: String, val color: Int)

    val ACCENTS = arrayOf(
        Accent("Verde", 0xFF3DE860.toInt()),
        Accent("Ciano", 0xFF22D3EE.toInt()),
        Accent("Laranja", 0xFFFF9F1C.toInt()),
        Accent("Roxo", 0xFFA78BFA.toInt())
    )

    var accent: Int = ACCENTS[0].color

    fun load(p: Prefs) {
        accent = ACCENTS[p.accentIndex.coerceIn(0, ACCENTS.size - 1)].color
    }

    fun alpha(c: Int, a: Int): Int = (c and 0x00FFFFFF) or (a shl 24)

    fun mix(a: Int, b: Int, t: Float): Int {
        val r = (Color.red(a) * (1 - t) + Color.red(b) * t).toInt()
        val g = (Color.green(a) * (1 - t) + Color.green(b) * t).toInt()
        val bl = (Color.blue(a) * (1 - t) + Color.blue(b) * t).toInt()
        return Color.rgb(r, g, bl)
    }
}

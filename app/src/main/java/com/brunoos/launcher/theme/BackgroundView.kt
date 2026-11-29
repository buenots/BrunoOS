package com.brunoos.launcher.theme

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View

/** Fundo estático: preto + gradientes verdes. Sem animação, sem blur. Desenhado só quando o tamanho muda. */
class BackgroundView(ctx: Context, private val decor: Boolean) : View(ctx) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val wave1 = Path()
    private val wave2 = Path()
    private var glowTR: Shader? = null
    private var glowBL: Shader? = null
    private var sh1: Shader? = null
    private var sh2: Shader? = null

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        if (!decor) return
        val a = Palette.accent
        val dark = Palette.mix(a, Color.BLACK, 0.55f)
        val fw = w.toFloat()
        val fh = h.toFloat()
        glowTR = RadialGradient(
            fw, fh * 0.28f, fw * 0.55f,
            intArrayOf(Palette.alpha(a, 120), Palette.alpha(dark, 70), 0),
            floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP
        )
        glowBL = RadialGradient(
            0f, fh, fw * 0.35f,
            intArrayOf(Palette.alpha(a, 110), 0), null, Shader.TileMode.CLAMP
        )
        wave1.reset()
        wave1.moveTo(fw * 0.77f, 0f)
        wave1.cubicTo(fw * 0.74f, fh * 0.22f, fw * 0.90f, fh * 0.33f, fw, fh * 0.27f)
        wave1.lineTo(fw, 0f)
        wave1.close()
        sh1 = LinearGradient(fw * 0.75f, 0f, fw, fh * 0.3f,
            Palette.alpha(dark, 200), Palette.alpha(a, 230), Shader.TileMode.CLAMP)
        wave2.reset()
        wave2.moveTo(fw * 0.42f, fh)
        wave2.cubicTo(fw * 0.62f, fh * 0.80f, fw * 0.82f, fh * 0.60f, fw, fh * 0.70f)
        wave2.lineTo(fw, fh)
        wave2.close()
        sh2 = LinearGradient(fw * 0.4f, fh, fw, fh * 0.6f,
            Palette.alpha(dark, 0), Palette.alpha(a, 220), Shader.TileMode.CLAMP)
    }

    override fun onDraw(c: Canvas) {
        c.drawColor(Color.BLACK)
        if (!decor) return
        val w = width.toFloat()
        val h = height.toFloat()
        paint.shader = glowTR
        c.drawRect(0f, 0f, w, h, paint)
        paint.shader = sh1
        c.drawPath(wave1, paint)
        paint.shader = sh2
        c.drawPath(wave2, paint)
        paint.shader = glowBL
        c.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
    }
}

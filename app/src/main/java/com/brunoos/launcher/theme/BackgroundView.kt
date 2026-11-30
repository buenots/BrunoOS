package com.brunoos.launcher.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.Shader
import android.view.View

/**
 * Fundo estático: os gradientes são desenhados UMA vez num bitmap RGB_565 de meia resolução
 * e depois só copiados para a tela. Sem animação, sem blur.
 */
class BackgroundView(ctx: Context, private val decor: Boolean) : View(ctx) {
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
    private val dst = Rect()
    private var bmp: Bitmap? = null

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        bmp?.recycle()
        bmp = null
        if (!decor || w <= 0 || h <= 0) return
        val sw = maxOf(1, w / 2)
        val sh = maxOf(1, h / 2)
        val b = Bitmap.createBitmap(sw, sh, Bitmap.Config.RGB_565)
        val c = Canvas(b)
        c.drawColor(Color.BLACK)
        c.scale(sw / w.toFloat(), sh / h.toFloat())
        render(c, w.toFloat(), h.toFloat())
        bmp = b
    }

    private fun render(c: Canvas, fw: Float, fh: Float) {
        val a = Palette.accent
        val dark = Palette.mix(a, Color.BLACK, 0.55f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)

        p.shader = RadialGradient(
            fw, fh * 0.28f, fw * 0.55f,
            intArrayOf(Palette.alpha(a, 120), Palette.alpha(dark, 70), 0),
            floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP
        )
        c.drawRect(0f, 0f, fw, fh, p)

        val wave1 = Path()
        wave1.moveTo(fw * 0.77f, 0f)
        wave1.cubicTo(fw * 0.74f, fh * 0.22f, fw * 0.90f, fh * 0.33f, fw, fh * 0.27f)
        wave1.lineTo(fw, 0f)
        wave1.close()
        p.shader = LinearGradient(fw * 0.75f, 0f, fw, fh * 0.3f,
            Palette.alpha(dark, 200), Palette.alpha(a, 230), Shader.TileMode.CLAMP)
        c.drawPath(wave1, p)

        val wave2 = Path()
        wave2.moveTo(fw * 0.42f, fh)
        wave2.cubicTo(fw * 0.62f, fh * 0.80f, fw * 0.82f, fh * 0.60f, fw, fh * 0.70f)
        wave2.lineTo(fw, fh)
        wave2.close()
        p.shader = LinearGradient(fw * 0.4f, fh, fw, fh * 0.6f,
            Palette.alpha(dark, 0), Palette.alpha(a, 220), Shader.TileMode.CLAMP)
        c.drawPath(wave2, p)

        p.shader = RadialGradient(0f, fh, fw * 0.35f,
            intArrayOf(Palette.alpha(a, 110), 0), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, fw, fh, p)
    }

    override fun onDraw(c: Canvas) {
        c.drawColor(Color.BLACK)
        bmp?.let {
            dst.set(0, 0, width, height)
            c.drawBitmap(it, null, dst, paint)
        }
    }
}

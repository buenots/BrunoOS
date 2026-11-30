package com.brunoos.launcher.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.view.View
import com.brunoos.launcher.theme.Palette
import com.brunoos.launcher.utils.DateText
import com.brunoos.launcher.utils.Ui
import java.util.Calendar

/** Modo ambiente: tela preta com relógio discreto que muda de lugar a cada minuto (protege contra burn-in). */
class AmbientView(ctx: Context) : View(ctx) {
    private val tp = Paint(Paint.ANTI_ALIAS_FLAG)
    private val dp = Paint(Paint.ANTI_ALIAS_FLAG)
    private var time = ""
    private var date = ""
    private var minute = 0

    init {
        setBackgroundColor(Color.BLACK)
        val c = Palette.mix(Palette.accent, Color.BLACK, 0.62f)
        tp.color = c
        tp.textSize = Ui.f(170f)
        tp.typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        tp.textAlign = Paint.Align.CENTER
        dp.color = c
        dp.textSize = Ui.f(34f)
        dp.textAlign = Paint.Align.CENTER
    }

    fun update(c: Calendar) {
        time = DateText.time(c)
        date = DateText.date(c)
        minute = c.get(Calendar.MINUTE)
        invalidate()
    }

    override fun onDraw(c: Canvas) {
        val fx = ((minute * 37) % 100) / 100f
        val fy = ((minute * 61) % 100) / 100f
        val cx = width * (0.30f + 0.40f * fx)
        val cy = height * (0.35f + 0.30f * fy)
        c.drawText(time, cx, cy, tp)
        c.drawText(date, cx, cy + Ui.f(64f), dp)
    }
}

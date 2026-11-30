package com.brunoos.launcher.components

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import com.brunoos.launcher.app.BrunoApp
import com.brunoos.launcher.applications.AppInfo
import com.brunoos.launcher.applications.IconCache
import com.brunoos.launcher.theme.Design
import com.brunoos.launcher.theme.Palette
import com.brunoos.launcher.theme.Type
import com.brunoos.launcher.utils.Ui

class AppCard(ctx: Context, compact: Boolean, private val cardW: Int, private val cardH: Int) : FrameLayout(ctx) {
    private val iconSize = (cardH * (if (compact) 0.50f else 0.56f)).toInt()
    private val inset = Ui.px(Design.BORDER_ON + 4f)
    private val strip = View(ctx)
    private val icon = ImageView(ctx)
    private val label = Ui.text(ctx, if (compact) Type.CAPTION else Type.BODY, Palette.TEXT, false)
    private val banner = ImageView(ctx)
    private val star = Ui.text(ctx, if (compact) 26f else 34f, Palette.accent, true)

    init {
        // faixa escura embaixo: o rótulo fica legível em qualquer cor de cartão
        val r = Ui.f(Design.RADIUS - 4f)
        strip.background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(0, 0xB3000000.toInt()))
            .apply { cornerRadii = floatArrayOf(0f, 0f, 0f, 0f, r, r, r, r) }
        addView(strip, FrameLayout.LayoutParams(cardW - 2 * inset, (cardH * 0.40f).toInt(),
            Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply { bottomMargin = inset })

        addView(icon, FrameLayout.LayoutParams(iconSize, iconSize, Gravity.TOP or Gravity.CENTER_HORIZONTAL)
            .apply { topMargin = (cardH * 0.10f).toInt() })

        label.gravity = Gravity.CENTER
        addView(label, FrameLayout.LayoutParams(Ui.WRAP, Ui.WRAP, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
            .apply {
                bottomMargin = (cardH * 0.07f).toInt()
                leftMargin = Ui.px(10f)
                rightMargin = Ui.px(10f)
            })

        banner.scaleType = ImageView.ScaleType.FIT_XY
        addView(banner, FrameLayout.LayoutParams(cardW - 2 * inset, cardH - 2 * inset, Gravity.CENTER))

        star.text = "★"
        star.setShadowLayer(Ui.f(6f), 0f, 0f, Color.BLACK)
        addView(star, FrameLayout.LayoutParams(Ui.WRAP, Ui.WRAP, Gravity.TOP or Gravity.END).apply {
            topMargin = Ui.px(10f)
            rightMargin = Ui.px(16f)
        })
    }

    fun bind(app: AppInfo) {
        val e = app.entry
        background = CardStyle.background(e?.tint ?: 0xFF1B1D1B.toInt(), e?.tintEnd ?: 0xFF0E100E.toInt())
        val pm = context.packageManager
        val b = IconCache.banner(pm, app, cardW - 2 * inset, cardH - 2 * inset, Ui.f(Design.RADIUS - 4f))
        if (b != null) {
            banner.setImageBitmap(b)
            banner.visibility = View.VISIBLE
            strip.visibility = View.GONE
            icon.visibility = View.GONE
            label.visibility = View.GONE
        } else {
            banner.visibility = View.GONE
            strip.visibility = View.VISIBLE
            icon.visibility = View.VISIBLE
            label.visibility = View.VISIBLE
            label.text = app.label
            icon.setImageBitmap(IconCache.get(pm, app, iconSize))
        }
        star.visibility = if (BrunoApp.prefs.isFavorite(app.packageName)) View.VISIBLE else View.GONE
        contentDescription = app.label
    }

    /** Selecionado: cresce com "mola". Pressionado (OK): afunda levemente antes de abrir. */
    private fun applyScale() {
        val anim = BrunoApp.prefs.animations
        val pressed = isPressed
        val sel = isSelected
        val t = when {
            pressed -> 0.95f
            sel -> if (anim) 1.09f else 1.04f
            else -> 1f
        }
        if (!anim) {
            animate().cancel()
            scaleX = t
            scaleY = t
            translationY = 0f
            return
        }
        val lift = if (sel && !pressed) -Ui.f(6f) else 0f
        animate().scaleX(t).scaleY(t).translationY(lift)
            .setInterpolator(if (sel && !pressed) OvershootInterpolator(2.2f) else DecelerateInterpolator())
            .setDuration(if (pressed) 90L else if (sel) 220L else 140L)
            .start()
    }

    override fun setSelected(selected: Boolean) {
        super.setSelected(selected)
        applyScale()
    }

    override fun setPressed(pressed: Boolean) {
        super.setPressed(pressed)
        applyScale()
    }
}

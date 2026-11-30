package com.brunoos.launcher.applications

import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.util.LruCache

/** Ícones e banners reais dos apps, em bitmaps pequenos e cache limitado. */
object IconCache {
    private val icons = LruCache<String, Bitmap>(48)
    private val banners = LruCache<String, Bitmap>(16)
    private val noBanner = HashSet<String>()

    fun get(pm: PackageManager, app: AppInfo, size: Int): Bitmap {
        val key = app.packageName + "@" + size
        icons.get(key)?.let { return it }
        val d: Drawable = try {
            pm.getActivityIcon(app.component)
        } catch (e: Exception) {
            pm.defaultActivityIcon
        }
        val src = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        d.setBounds(0, 0, size, size)
        d.draw(Canvas(src))
        val b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        val rad = size * 0.22f
        Canvas(b).drawRoundRect(RectF(0f, 0f, size.toFloat(), size.toFloat()), rad, rad, p)
        src.recycle()
        icons.put(key, b)
        return b
    }

    /** Banner de apps de TV (Leanback), com cantos arredondados. null se o app não tiver. */
    fun banner(pm: PackageManager, app: AppInfo, w: Int, h: Int, radius: Float): Bitmap? {
        if (w <= 0 || h <= 0) return null
        val key = app.packageName + "#" + w + "x" + h
        banners.get(key)?.let { return it }
        if (noBanner.contains(app.packageName)) return null
        val d: Drawable? = try {
            pm.getActivityBanner(app.component) ?: pm.getApplicationBanner(app.packageName)
        } catch (e: Exception) {
            null
        }
        if (d == null) {
            noBanner.add(app.packageName)
            return null
        }
        val src = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        d.setBounds(0, 0, w, h)
        d.draw(Canvas(src))
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        Canvas(out).drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), radius, radius, p)
        src.recycle()
        banners.put(key, out)
        return out
    }

    fun clear() {
        icons.evictAll()
        banners.evictAll()
        noBanner.clear()
    }
}

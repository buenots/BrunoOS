package com.brunoos.launcher.applications

import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.LruCache

/** Ícones reais dos apps, convertidos em bitmaps pequenos e guardados num cache limitado. */
object IconCache {
    private val cache = LruCache<String, Bitmap>(48)

    fun get(pm: PackageManager, app: AppInfo, size: Int): Bitmap {
        val key = app.packageName + "@" + size
        cache.get(key)?.let { return it }
        val d: Drawable = try {
            pm.getActivityIcon(app.component)
        } catch (e: Exception) {
            pm.defaultActivityIcon
        }
        val b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        d.setBounds(0, 0, size, size)
        d.draw(Canvas(b))
        cache.put(key, b)
        return b
    }

    fun clear() = cache.evictAll()
}

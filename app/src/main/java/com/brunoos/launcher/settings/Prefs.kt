package com.brunoos.launcher.settings

import android.content.Context

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("brunoos", Context.MODE_PRIVATE)

    var accentIndex: Int
        get() = sp.getInt("accent", 0)
        set(v) { sp.edit().putInt("accent", v).putLong("stamp", System.nanoTime()).apply() }

    var decorBackground: Boolean
        get() = sp.getBoolean("decor", true)
        set(v) { sp.edit().putBoolean("decor", v).putLong("stamp", System.nanoTime()).apply() }

    /** Muda a cada alteração; a Home compara para saber se precisa se reconstruir. */
    val stamp: Long get() = sp.getLong("stamp", 0L)

    val hidden: Set<String> get() = sp.getStringSet("hidden", null)?.toSet() ?: emptySet()

    fun isHidden(pkg: String): Boolean = hidden.contains(pkg)

    fun setHidden(pkg: String, hide: Boolean) {
        val s = hidden.toMutableSet()
        if (hide) s.add(pkg) else s.remove(pkg)
        sp.edit().putStringSet("hidden", s).putLong("stamp", System.nanoTime()).apply()
    }
}

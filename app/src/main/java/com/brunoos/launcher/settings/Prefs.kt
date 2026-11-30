package com.brunoos.launcher.settings

import android.app.ActivityManager
import android.content.Context
import android.content.SharedPreferences

class Prefs(ctx: Context) {
    private val sp = ctx.applicationContext.getSharedPreferences("brunoos", Context.MODE_PRIVATE)
    private val am = ctx.applicationContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager

    /** rebuild=true muda o "stamp": a Home se reconstrói ao voltar (cores, fundo, desempenho). */
    private fun edit(rebuild: Boolean, f: SharedPreferences.Editor.() -> Unit) {
        val e = sp.edit()
        e.f()
        if (rebuild) e.putLong("stamp", System.nanoTime())
        e.apply()
    }

    val stamp: Long get() = sp.getLong("stamp", 0L)

    var accentIndex: Int
        get() = sp.getInt("accent", 0)
        set(v) = edit(true) { putInt("accent", v) }

    var decorBackground: Boolean
        get() = sp.getBoolean("decor", true)
        set(v) = edit(true) { putBoolean("decor", v) }

    /** 0 = automático, 1 = completo, 2 = leve */
    var perfMode: Int
        get() = sp.getInt("perf", 0)
        set(v) = edit(true) { putInt("perf", v) }

    var reduceAnim: Boolean
        get() = sp.getBoolean("reduceAnim", false)
        set(v) = edit(true) { putBoolean("reduceAnim", v) }

    /** 0 = automático (22h–6h), 1 = desligado, 2 = sempre */
    var night: Int
        get() = sp.getInt("night", 0)
        set(v) = edit(false) { putInt("night", v) }

    /** Minutos parado até o modo ambiente (0 = desligado). */
    var ambientMinutes: Int
        get() = sp.getInt("ambient", 10)
        set(v) = edit(false) { putInt("ambient", v) }

    var introSeen: Boolean
        get() = sp.getBoolean("intro", false)
        set(v) = edit(false) { putBoolean("intro", v) }

    val lowRam: Boolean by lazy { am.isLowRamDevice || am.memoryClass <= 96 }
    val lite: Boolean get() = perfMode == 2 || (perfMode == 0 && lowRam)
    val decor: Boolean get() = decorBackground && !lite
    val animations: Boolean get() = !reduceAnim && !lite

    // ---- listas (ordem preservada, separadas por "|") ----
    private fun getList(key: String): MutableList<String> {
        val s = sp.getString(key, "") ?: ""
        return if (s.isEmpty()) ArrayList() else s.split("|").toMutableList()
    }

    private fun putList(key: String, l: List<String>) = edit(false) { putString(key, l.joinToString("|")) }

    private val favs = getList("fav")
    private val recs = getList("rec")

    val favorites: List<String> get() = favs
    val recents: List<String> get() = recs

    fun isFavorite(pkg: String) = favs.contains(pkg)

    fun toggleFavorite(pkg: String) {
        if (!favs.remove(pkg)) favs.add(pkg)
        putList("fav", favs)
    }

    fun addRecent(pkg: String) {
        recs.remove(pkg)
        recs.add(0, pkg)
        while (recs.size > 8) recs.removeAt(recs.size - 1)
        putList("rec", recs)
    }

    var order: List<String>
        get() = getList("order")
        set(v) = putList("order", v)

    // ---- apps ocultos ----
    val hidden: Set<String> get() = sp.getStringSet("hidden", null)?.toSet() ?: emptySet()

    fun isHidden(pkg: String): Boolean = hidden.contains(pkg)

    fun setHidden(pkg: String, hide: Boolean) {
        val s = hidden.toMutableSet()
        if (hide) s.add(pkg) else s.remove(pkg)
        edit(false) { putStringSet("hidden", s) }
    }
}

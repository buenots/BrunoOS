package com.brunoos.launcher.applications

import android.content.ComponentName
import android.content.Context
import android.content.Intent

object AppRepository {
    /** Lista apps lançáveis (Leanback tem prioridade sobre o launcher comum). Rodar fora da thread principal. */
    fun loadInstalled(ctx: Context): List<AppInfo> {
        val pm = ctx.packageManager
        val map = LinkedHashMap<String, AppInfo>()
        fun scan(category: String, leanback: Boolean) {
            val i = Intent(Intent.ACTION_MAIN).addCategory(category)
            for (ri in pm.queryIntentActivities(i, 0)) {
                val ai = ri.activityInfo ?: continue
                if (ai.packageName == ctx.packageName || map.containsKey(ai.packageName)) continue
                map[ai.packageName] = AppInfo(
                    ri.loadLabel(pm).toString(), ai.packageName,
                    ComponentName(ai.packageName, ai.name), leanback
                )
            }
        }
        scan(Intent.CATEGORY_LEANBACK_LAUNCHER, true)
        scan(Intent.CATEGORY_LAUNCHER, false)
        return map.values.sortedBy { it.label.lowercase() }
    }

    /** Só os de streaming realmente instalados, na ordem do catálogo. */
    fun streaming(installed: List<AppInfo>): List<AppInfo> {
        val byPkg = installed.associateBy { it.packageName }
        val out = ArrayList<AppInfo>()
        for (e in AppCatalog.STREAMING) {
            val hit = e.packages.firstNotNullOfOrNull { byPkg[it] } ?: continue
            out.add(AppInfo(e.label, hit.packageName, hit.component, hit.leanback, e))
        }
        return out
    }

    fun streamingFirst(all: List<AppInfo>): List<AppInfo> {
        val pkgs = HashSet<String>()
        for (e in AppCatalog.STREAMING) for (p in e.packages) pkgs.add(p)
        return all.filter { it.packageName in pkgs } + all.filter { it.packageName !in pkgs }
    }
}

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

    /** Nomes do catálogo na ordem escolhida pelo usuário (novos ficam no fim). */
    fun orderedLabels(order: List<String>): MutableList<String> =
        AppCatalog.STREAMING.map { it.label }
            .sortedBy { val i = order.indexOf(it); if (i >= 0) i else 1000 }
            .toMutableList()

    /** Só os de streaming realmente instalados, na ordem escolhida. */
    fun streaming(installed: List<AppInfo>, order: List<String>): List<AppInfo> {
        val byPkg = installed.associateBy { it.packageName }
        val out = ArrayList<AppInfo>()
        for (label in orderedLabels(order)) {
            val e = AppCatalog.STREAMING.first { it.label == label }
            val hit = e.packages.firstNotNullOfOrNull { byPkg[it] } ?: continue
            out.add(AppInfo(e.label, hit.packageName, hit.component, hit.leanback, e))
        }
        return out
    }

    /** Home: streaming + favoritos fixados. */
    fun homeItems(visible: List<AppInfo>, stream: List<AppInfo>, favs: List<String>): List<AppInfo> {
        val used = stream.map { it.packageName }.toHashSet()
        val extras = favs.mapNotNull { f -> visible.firstOrNull { it.packageName == f } }
            .filter { it.packageName !in used }
        return stream + extras
    }

    /** Aplicativos: favoritos, depois recentes, depois o resto em ordem alfabética. */
    fun appsOrdered(visible: List<AppInfo>, favs: List<String>, recents: List<String>): List<AppInfo> {
        val byPkg = visible.associateBy { it.packageName }
        val seen = HashSet<String>()
        val out = ArrayList<AppInfo>()
        for (p in favs) byPkg[p]?.let { if (seen.add(p)) out.add(it) }
        for (p in recents) byPkg[p]?.let { if (seen.add(p)) out.add(it) }
        for (a in visible) if (seen.add(a.packageName)) out.add(a)
        return out
    }

    fun streamingFirst(all: List<AppInfo>): List<AppInfo> {
        val pkgs = HashSet<String>()
        for (e in AppCatalog.STREAMING) for (p in e.packages) pkgs.add(p)
        return all.filter { it.packageName in pkgs } + all.filter { it.packageName !in pkgs }
    }
}

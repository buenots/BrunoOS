package com.brunoos.launcher.applications

import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.brunoos.launcher.app.BrunoApp

object AppLauncher {
    fun launch(ctx: Context, app: AppInfo) {
        try {
            val i = Intent(Intent.ACTION_MAIN)
                .addCategory(if (app.leanback) Intent.CATEGORY_LEANBACK_LAUNCHER else Intent.CATEGORY_LAUNCHER)
                .setComponent(app.component)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            ctx.startActivity(i)
            BrunoApp.prefs.addRecent(app.packageName)
        } catch (e: Exception) {
            Toast.makeText(ctx, "Não foi possível abrir " + app.label, Toast.LENGTH_SHORT).show()
        }
    }
}

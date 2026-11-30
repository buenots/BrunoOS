package com.brunoos.launcher.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast

object SystemIntents {
    const val TV_INPUTS = "android.media.tv.action.SETUP_INPUTS"

    fun open(ctx: Context, action: String) = start(ctx, Intent(action))

    fun appInfo(ctx: Context, pkg: String) =
        start(ctx, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + pkg)))

    private fun start(ctx: Context, i: Intent) {
        try {
            ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            try {
                ctx.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (e2: Exception) {
                Toast.makeText(ctx, "Este aparelho não permite abrir essa tela", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

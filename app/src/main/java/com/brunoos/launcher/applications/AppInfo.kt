package com.brunoos.launcher.applications

import android.content.ComponentName

class AppInfo(
    val label: String,
    val packageName: String,
    val component: ComponentName,
    val leanback: Boolean,
    val entry: AppCatalog.Entry? = null
)

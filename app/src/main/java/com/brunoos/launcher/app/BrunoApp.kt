package com.brunoos.launcher.app

import android.app.Application
import com.brunoos.launcher.settings.Prefs
import com.brunoos.launcher.theme.Palette

class BrunoApp : Application() {
    companion object {
        lateinit var prefs: Prefs
            private set
    }

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        Palette.load(prefs)
    }
}

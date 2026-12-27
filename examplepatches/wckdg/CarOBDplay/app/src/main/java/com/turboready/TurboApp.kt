package com.turboready

import android.app.Application
import com.turboready.data.DiagLog
import com.turboready.data.Prefs

class TurboApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Prefs.init(this)
        DiagLog.init(this)
    }
}

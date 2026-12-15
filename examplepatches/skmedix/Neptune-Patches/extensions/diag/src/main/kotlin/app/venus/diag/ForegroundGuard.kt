package app.venus.diag

import android.app.Notification
import android.app.Service
import android.app.ServiceStartNotAllowedException
import android.os.Build
import android.util.Log

/**
 * Discord's foreground service is a dataSync service, which Android 15 and newer allow 6 hours in every 24. Once that
 * time is used up, Android still restarts the sticky service, and its startForeground throws
 * ForegroundServiceStartNotAllowedException, which crashes Discord. Discord's startForeground calls come here instead:
 * when Android refuses, the service stops itself and Discord keeps running. Discord promotes it again the next time it
 * starts the service with time left.
 *
 * Parameters are nullable so the compiler adds no null checks: the host's Kotlin helpers are obfuscated.
 */
object ForegroundGuard {
    @JvmStatic
    fun startForeground(service: Service?, id: Int, notification: Notification?) {
        try {
            service?.startForeground(id, notification)
        } catch (e: IllegalStateException) {
            refused(service, e)
        }
    }

    @JvmStatic
    fun startForeground(service: Service?, id: Int, notification: Notification?, type: Int) {
        try {
            if (service != null && notification != null) service.startForeground(id, notification, type)
        } catch (e: IllegalStateException) {
            refused(service, e)
        }
    }

    private fun refused(service: Service?, e: IllegalStateException) {
        if (Build.VERSION.SDK_INT < 31 || e !is ServiceStartNotAllowedException) throw e
        Log.w("Venus", "Android refused to start Discord's foreground service, stopping it: " + e.message)
        service?.stopSelf()
    }
}

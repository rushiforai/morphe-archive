package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import android.net.wifi.WifiManager
import android.os.PowerManager

/**
 * Keeps the phone and its Wi-Fi awake for a run, but not while the run only waits for Wi-Fi: that
 * can take a whole day.
 */
internal class RunLocks(context: Context) {
    private val wake =
        runCatching {
                context
                    .getSystemService(PowerManager::class.java)
                    .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Morphe:ToolkitExportWakeLock")
                    .apply { setReferenceCounted(false) }
            }
            .getOrNull()
    private val wifi =
        runCatching {
                context.applicationContext
                    .getSystemService(WifiManager::class.java)
                    .createWifiLock(
                        WifiManager.WIFI_MODE_FULL_HIGH_PERF,
                        "Morphe:ToolkitExportWifiLock",
                    )
                    .apply { setReferenceCounted(false) }
            }
            .getOrNull()
    private var closed = false

    @Synchronized
    fun take() {
        // The wait can end on another thread just after the run did.
        if (closed) return
        runCatching { wake?.acquire() }
        runCatching { wifi?.acquire() }
    }

    @Synchronized
    fun letGo() {
        wake?.takeIf { it.isHeld }?.let { runCatching { it.release() } }
        wifi?.takeIf { it.isHeld }?.let { runCatching { it.release() } }
    }

    @Synchronized
    fun close() {
        closed = true
        letGo()
    }
}

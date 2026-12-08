package app.fdroidbackends.extension.updates

import android.content.Context
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import app.fdroidbackends.extension.InstallBackendPrefs
import app.fdroidbackends.extension.InstallerType
import app.fdroidbackends.extension.installer.DhizukuInstaller
import app.fdroidbackends.extension.installer.ShizukuInstaller
import org.fdroid.updates.AppUpdateWorker

object AutoUpdateHelper {
    private const val TRIGGER_COOLDOWN_MS = 30_000L

    @Volatile
    private var lastTriggerMs = 0L

    @Volatile
    private var lastUpdateCount = -1

    @JvmStatic
    fun isAutoUpdateSupportedOverride(): Boolean =
        InstallBackendPrefs.silentAutoUpdateBackend

    @JvmStatic
    fun onUpdatesAvailable(context: Context, updates: List<*>?) {
        if (updates == null || updates.isEmpty()) return
        val cfg = InstallBackendPrefs.ensureLoaded(context)
        val shouldAutoInstall = when (cfg.installerType) {
            InstallerType.DHIZUKU ->
                cfg.autoInstallOnDhizuku && DhizukuInstaller.isPermissionGranted(context)
            InstallerType.SHIZUKU -> {
                if (!cfg.autoInstallOnShizuku) {
                    false
                } else {
                    ShizukuInstaller.ensureSuiInit(context)
                    ShizukuInstaller.isShizukuAlive() && ShizukuInstaller.isShizukuGranted()
                }
            }
            else -> false
        }
        if (!shouldAutoInstall) return

        // Respect explicit "Never" setting from F-Droid if the user disabled auto-updates there.
        val appAutoUpdate = InstallBackendPrefs.prefs(context)
            .getString("appAutoUpdates", "OnlyWifi")
        if (appAutoUpdate == "Never") return

        val now = System.currentTimeMillis()
        val count = updates.size
        synchronized(this) {
            if (count == lastUpdateCount && (now - lastTriggerMs) < TRIGGER_COOLDOWN_MS) {
                return
            }
            lastUpdateCount = count
            lastTriggerMs = now
        }

        runCatching {
            val request = OneTimeWorkRequest.from(AppUpdateWorker::class.java)
            WorkManager.getInstance(context.applicationContext).enqueue(request)
        }
    }
}

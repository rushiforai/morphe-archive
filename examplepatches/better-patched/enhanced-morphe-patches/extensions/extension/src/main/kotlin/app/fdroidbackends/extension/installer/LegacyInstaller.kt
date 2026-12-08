package app.fdroidbackends.extension.installer

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import app.fdroidbackends.extension.InstallBackendPrefs
import app.fdroidbackends.extension.LegacyInstallerMode
import org.fdroid.install.InstallState
import org.fdroid.install.InstallStateWithInfo
import java.io.File

data class DetectedInstallerApp(
    val label: String,
    val packageName: String,
    val activityName: String,
    val isSystemApp: Boolean,
)

object LegacyInstaller {
    private const val APK_MIME = "application/vnd.android.package-archive"

    @Suppress("DEPRECATION")
    fun install(
        context: Context,
        state: InstallStateWithInfo,
        apkFile: File,
    ): InstallState {
        return try {
            val cfg = InstallBackendPrefs.ensureLoaded(context)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile,
            )
            val baseIntent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
                setDataAndType(uri, APK_MIME)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                putExtra(Intent.EXTRA_RETURN_RESULT, true)
                putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
                if (cfg.legacyMode == LegacyInstallerMode.COMPONENT &&
                    !app.fdroidbackends.extension.JavaUtil.isBlank(cfg.legacyPackage) &&
                    !app.fdroidbackends.extension.JavaUtil.isBlank(cfg.legacyActivity)
                ) {
                    component = ComponentName(cfg.legacyPackage, cfg.legacyActivity)
                }
            }
            val finalIntent = if (cfg.legacyMode == LegacyInstallerMode.ALWAYS_CHOOSE) {
                val title = if (InstallBackendPrefs.isRussian()) {
                    "Выберите установщик"
                } else {
                    "Select installer"
                }
                Intent.createChooser(baseIntent, title).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            } else {
                baseIntent
            }
            try {
                context.startActivity(finalIntent)
            } catch (e: android.content.ActivityNotFoundException) {
                if (cfg.legacyMode == LegacyInstallerMode.COMPONENT &&
                    !app.fdroidbackends.extension.JavaUtil.isBlank(cfg.legacyPackage) &&
                    !app.fdroidbackends.extension.JavaUtil.isBlank(cfg.legacyActivity)
                ) {
                    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, APK_MIME)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        component = ComponentName(cfg.legacyPackage, cfg.legacyActivity)
                    }
                    context.startActivity(viewIntent)
                } else {
                    throw e
                }
            }
            // External installer runs asynchronously; return UserAborted so F-Droid
            // clears its Installing notification/service cleanly while InstalledAppsCache
            // still updates once installation completes.
            InstallState.UserAborted
        } catch (e: Exception) {
            InstallState.Error("${e.javaClass.simpleName}: ${e.message}", state)
        }
    }

    @Suppress("DEPRECATION")
    fun queryInstallerApps(context: Context): List<DetectedInstallerApp> {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= 23) {
            PackageManager.MATCH_ALL
        } else {
            PackageManager.MATCH_DEFAULT_ONLY
        }
        val installIntent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
            setDataAndType(Uri.parse("content://"), APK_MIME)
        }
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(Uri.parse("content://"), APK_MIME)
        }

        val resolved = LinkedHashMap<String, DetectedInstallerApp>()
        for (queryIntent in listOf(installIntent, viewIntent)) {
            val list = runCatching { pm.queryIntentActivities(queryIntent, flags) }
                .getOrDefault(emptyList())
            for (ri in list) {
                val ai = ri.activityInfo ?: continue
                val pkgName: String = ai.packageName ?: continue
                val actName: String = ai.name ?: continue
                if (pkgName == context.packageName) continue
                val key = "$pkgName/$actName"
                if (resolved.containsKey(key)) continue
                val appFlags = ai.applicationInfo?.flags ?: 0
                val isSystem = (appFlags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0
                val label = runCatching {
                    val raw = ri.loadLabel(pm).toString()
                    if (app.fdroidbackends.extension.JavaUtil.isBlank(raw)) {
                        InstallBackendPrefs.resolveAppLabel(context, pkgName)
                    } else {
                        raw
                    }
                }.getOrElse { pkgName }
                resolved[key] = DetectedInstallerApp(
                    label = label,
                    packageName = pkgName,
                    activityName = actName,
                    isSystemApp = isSystem,
                )
            }
        }
        return app.fdroidbackends.extension.JavaUtil.sortInstallerApps(
            java.util.ArrayList(resolved.values),
        )
    }
}

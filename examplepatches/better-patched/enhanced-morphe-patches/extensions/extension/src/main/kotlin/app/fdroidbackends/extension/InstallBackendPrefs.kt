package app.fdroidbackends.extension

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class InstallerType {
    SESSION,
    LEGACY,
    SHIZUKU,
    DHIZUKU,
    ROOT,
}

enum class LegacyInstallerMode {
    UNSPECIFIED,
    ALWAYS_CHOOSE,
    COMPONENT,
}

data class InstallerConfig(
    val installerType: InstallerType = InstallerType.SESSION,
    val legacyMode: LegacyInstallerMode = LegacyInstallerMode.UNSPECIFIED,
    val legacyPackage: String = "",
    val legacyActivity: String = "",
    val deleteApkOnInstall: Boolean = false,
    val autoInstallOnDhizuku: Boolean = true,
    val autoInstallOnShizuku: Boolean = true,
)

object InstallBackendPrefs {
    private const val KEY_INSTALLER_TYPE = "fdroid_enhanced_installer_type"
    private const val KEY_LEGACY_MODE = "fdroid_enhanced_legacy_mode"
    private const val KEY_LEGACY_PACKAGE = "fdroid_enhanced_legacy_package"
    private const val KEY_LEGACY_ACTIVITY = "fdroid_enhanced_legacy_activity"
    private const val KEY_DELETE_APK = "fdroid_enhanced_delete_apk"
    private const val KEY_DHIZUKU_AUTO_UPDATE = "fdroid_enhanced_dhizuku_auto_update"
    private const val KEY_SHIZUKU_AUTO_UPDATE = "fdroid_enhanced_shizuku_auto_update"

    @Volatile
    var silentAutoUpdateBackend: Boolean = false
        private set

    private val _configFlow = MutableStateFlow(InstallerConfig())
    val configFlow: StateFlow<InstallerConfig> = _configFlow.asStateFlow()

    @Volatile
    private var initialized = false

    fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(
            "${context.packageName}_preferences",
            Context.MODE_PRIVATE,
        )

    fun ensureLoaded(context: Context): InstallerConfig {
        val current = readConfig(prefs(context))
        silentAutoUpdateBackend = current.installerType == InstallerType.DHIZUKU ||
            current.installerType == InstallerType.SHIZUKU ||
            current.installerType == InstallerType.ROOT
        if (!initialized || _configFlow.value != current) {
            _configFlow.value = current
            initialized = true
        }
        return current
    }

    fun getInstallerType(context: Context): InstallerType =
        ensureLoaded(context).installerType

    fun setInstallerType(context: Context, type: InstallerType) {
        prefs(context).edit().putString(KEY_INSTALLER_TYPE, type.name).apply()
        ensureLoaded(context)
    }

    fun setLegacyComponent(
        context: Context,
        mode: LegacyInstallerMode,
        packageName: String = "",
        activityName: String = "",
    ) {
        prefs(context).edit()
            .putString(KEY_LEGACY_MODE, mode.name)
            .putString(KEY_LEGACY_PACKAGE, packageName)
            .putString(KEY_LEGACY_ACTIVITY, activityName)
            .apply()
        ensureLoaded(context)
    }

    fun setDeleteApkOnInstall(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_DELETE_APK, enabled).apply()
        ensureLoaded(context)
    }

    fun setAutoInstallOnDhizuku(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_DHIZUKU_AUTO_UPDATE, enabled).apply()
        ensureLoaded(context)
    }

    fun setAutoInstallOnShizuku(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_SHIZUKU_AUTO_UPDATE, enabled).apply()
        ensureLoaded(context)
    }

    fun isDynamicColorsEnabled(context: Context): Boolean =
        prefs(context).getBoolean("dynamicColors", false)

    fun getThemeMode(context: Context): String =
        prefs(context).getString("theme", "followSystem") ?: "followSystem"

    fun isRussian(context: Context? = null): Boolean {
        val locales = context?.resources?.configuration?.locales
        val lang = if (locales != null && !locales.isEmpty) {
            locales.get(0)?.language
        } else {
            Locale.getDefault().language
        }
        return JavaUtil.equalsIgnoreCase(lang, "ru")
    }

    fun getSummaryText(context: Context): String {
        val cfg = ensureLoaded(context)
        val ru = isRussian(context)
        return when (cfg.installerType) {
            InstallerType.SESSION -> if (ru) "Сессионный (по умолчанию)" else "Session (Default)"
            InstallerType.LEGACY -> when (cfg.legacyMode) {
                LegacyInstallerMode.UNSPECIFIED -> if (ru) "Устаревший — системный по умолчанию" else "Legacy — System default"
                LegacyInstallerMode.ALWAYS_CHOOSE -> if (ru) "Устаревший — всегда спрашивать" else "Legacy — Always ask"
                LegacyInstallerMode.COMPONENT -> {
                    val label = resolveAppLabel(context, cfg.legacyPackage)
                    if (ru) "Устаревший — $label" else "Legacy — $label"
                }
            }
            InstallerType.SHIZUKU -> "Shizuku / Sui"
            InstallerType.DHIZUKU -> if (ru) "Dhizuku (тихий)" else "Dhizuku (Silent)"
            InstallerType.ROOT -> "Root (su)"
        }
    }

    fun resolveAppLabel(context: Context, packageName: String): String {
        if (JavaUtil.isBlank(packageName)) return ""
        return runCatching {
            val pm = context.packageManager
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString()
        }.getOrElse { packageName }
    }

    private fun readConfig(sp: SharedPreferences): InstallerConfig {
        val type = sp.getString(KEY_INSTALLER_TYPE, null)?.let {
            runCatching { InstallerType.valueOf(it) }.getOrNull()
        } ?: InstallerType.SESSION
        val mode = sp.getString(KEY_LEGACY_MODE, null)?.let {
            runCatching { LegacyInstallerMode.valueOf(it) }.getOrNull()
        } ?: LegacyInstallerMode.UNSPECIFIED
        val pkg = sp.getString(KEY_LEGACY_PACKAGE, "") ?: ""
        val act = sp.getString(KEY_LEGACY_ACTIVITY, "") ?: ""
        val del = sp.getBoolean(KEY_DELETE_APK, false)
        val dhizukuAuto = sp.getBoolean(KEY_DHIZUKU_AUTO_UPDATE, true)
        val shizukuAuto = sp.getBoolean(KEY_SHIZUKU_AUTO_UPDATE, true)
        return InstallerConfig(type, mode, pkg, act, del, dhizukuAuto, shizukuAuto)
    }
}

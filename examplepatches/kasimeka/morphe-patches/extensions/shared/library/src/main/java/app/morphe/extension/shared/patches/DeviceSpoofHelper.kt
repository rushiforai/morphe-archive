package app.morphe.extension.shared.patches

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils

/**
 * Shows Photos a Pixel XL (Original quality) or Pixel 5 (Storage saver) so backup is unlimited. The
 * patch routes Build identity reads, system features, system properties and the backup-quality
 * screen through here; [DeviceSpoofRules] makes the decisions.
 */
@Suppress(
    "FunctionOnlyReturningConstant", // isPatchIncluded and getDefaultProfile are patched
    "TooManyFunctions", // one static hook per patched call site, plus the settings screen's API
)
object DeviceSpoofHelper {
    const val PROFILE_AUTO = "auto"
    const val PROFILE_PIXEL_XL = "pixel-xl"
    const val PROFILE_PIXEL_5 = "pixel-5"
    const val PROFILE_ORIGINAL = "original"

    private const val SETTINGS_PREFS = "morphe_settings"
    private const val PROFILE_KEY = "morphe_backup_profile"
    private const val BACKUP_PREFS = "photos.backup.backup_prefs"
    private const val STORAGE_POLICY_KEY = "backup_prefs_storage_policy"
    private const val RESTART_DELAY_MS = 800L

    @Volatile private var selectedProfile: SpoofProfile? = null

    // Held strongly: SharedPreferences keeps its listeners only weakly.
    private var policyListener: SharedPreferences.OnSharedPreferenceChangeListener? = null
    private var lastStoragePolicy: StoragePolicy? = null

    @JvmStatic fun isPatchIncluded(): Boolean = false

    /** The profile chosen at patch time, used until the user picks one. */
    @JvmStatic fun getDefaultProfile(): String = PROFILE_AUTO

    @JvmStatic
    fun init(context: Context?) {
        if (!isPatchIncluded() || context == null) return
        selectedProfile = runCatching { readProfile(context) }.getOrNull()
        syncStoragePolicy(context, profile())
        registerPolicyListener(context)
    }

    @JvmStatic fun getSelectedProfile(): String = profile().key

    @JvmStatic
    fun setProfile(context: Context?, profile: String?) {
        val chosen = DeviceSpoofRules.profileOf(profile)
        selectedProfile = chosen
        if (context == null) return
        runCatching { settings(context).edit().putString(PROFILE_KEY, chosen.key).commit() }
            .onFailure { Logger.printException({ "Error saving backup profile" }, it) }
        syncStoragePolicy(context, chosen)
    }

    @JvmStatic
    fun getProfileDisplayName(): String {
        val profile = profile()
        val effective =
            if (DeviceSpoofRules.deviceFor(profile, storagePolicy()) == SpoofDevice.PIXEL_5) {
                "Storage Saver • Pixel 5"
            } else {
                "Original Quality • Pixel XL"
            }
        return when (profile) {
            SpoofProfile.ORIGINAL -> "Original Device (Disabled)"
            SpoofProfile.AUTO -> "Auto ($effective)"
            SpoofProfile.PIXEL_XL,
            SpoofProfile.PIXEL_5 -> effective
        }
    }

    @JvmStatic
    fun restartApp(context: Context?) {
        val target = context ?: Utils.getContextOrNull() ?: return
        runCatching { Utils.restartApp(target) }
            .onFailure { Logger.printException({ "Error restarting Photos app" }, it) }
    }

    @JvmStatic fun getModel(): String = spoofedDevice()?.model ?: Build.MODEL

    @JvmStatic fun getDevice(): String = spoofedDevice()?.codename ?: Build.DEVICE

    @JvmStatic fun getProduct(): String = spoofedDevice()?.codename ?: Build.PRODUCT

    @JvmStatic fun getFingerprint(): String = spoofedDevice()?.fingerprint ?: Build.FINGERPRINT

    @JvmStatic
    fun getManufacturer(): String = if (spoofedDevice() == null) Build.MANUFACTURER else "Google"

    @JvmStatic fun getBrand(): String = if (spoofedDevice() == null) Build.BRAND else "google"

    @JvmStatic
    fun resolveSystemFeature(feature: String?): String? =
        DeviceSpoofRules.resolveSystemFeature(feature, spoofedDevice())

    @JvmStatic
    @Suppress("UnusedParameter") // part of the JVM signature the patch calls
    fun shouldShowQualitySelector(originalVisibility: Boolean): Boolean =
        DeviceSpoofRules.isQualitySelectorVisible(profile())

    @JvmStatic
    fun getEnhancedQualityDescriptions(
        qualityType: Int,
        originalDescriptions: List<String>?,
    ): List<String>? {
        val note = DeviceSpoofRules.backupQualityOf(qualityType)?.let(DeviceSpoofRules::qualityNote)
        val annotate = spoofedDevice() != null && profile() == SpoofProfile.AUTO
        return if (annotate && originalDescriptions != null) {
            originalDescriptions + listOfNotNull(note)
        } else {
            originalDescriptions
        }
    }

    // An id Photos does not use is left enabled, as stock does.
    @JvmStatic
    fun isQualityOptionEnabled(qualityType: Int): Boolean =
        DeviceSpoofRules.backupQualityOf(qualityType)?.let {
            DeviceSpoofRules.isQualityOptionEnabled(profile(), it)
        } ?: true

    @JvmStatic
    fun getSystemProperty(key: String?): String? =
        DeviceSpoofRules.systemProperty(key, "", spoofedDevice())

    private fun profile(): SpoofProfile =
        selectedProfile
            ?: Utils.getContextOrNull()?.let { context ->
                runCatching { readProfile(context) }
                    .getOrNull()
                    ?.also {
                        selectedProfile = it
                        registerPolicyListener(context)
                    }
            }
            ?: DeviceSpoofRules.profileOf(getDefaultProfile())

    private fun spoofedDevice(): SpoofDevice? =
        if (isPatchIncluded()) DeviceSpoofRules.deviceFor(profile(), storagePolicy()) else null

    private fun storagePolicy(): StoragePolicy {
        val context = Utils.getContextOrNull() ?: return StoragePolicy.ORIGINAL_QUALITY
        return runCatching {
                DeviceSpoofRules.storagePolicyOf(
                    backupPrefs(context)
                        .getInt(STORAGE_POLICY_KEY, StoragePolicy.ORIGINAL_QUALITY.id)
                )
            }
            .getOrDefault(StoragePolicy.ORIGINAL_QUALITY)
    }

    private fun readProfile(context: Context): SpoofProfile =
        DeviceSpoofRules.profileOf(settings(context).getString(PROFILE_KEY, getDefaultProfile()))

    private fun settings(context: Context) =
        context.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)

    private fun backupPrefs(context: Context) =
        context.getSharedPreferences(BACKUP_PREFS, Context.MODE_PRIVATE)

    // Auto starts on Original quality; a forced device needs its own tier.
    private fun syncStoragePolicy(context: Context, profile: SpoofProfile) {
        runCatching {
                val prefs = backupPrefs(context)
                val required =
                    DeviceSpoofRules.requiredStoragePolicy(profile)
                        ?: StoragePolicy.ORIGINAL_QUALITY.takeIf {
                            profile == SpoofProfile.AUTO && !prefs.contains(STORAGE_POLICY_KEY)
                        }
                val current = prefs.getInt(STORAGE_POLICY_KEY, StoragePolicy.ORIGINAL_QUALITY.id)
                if (
                    required != null &&
                        (current != required.id || !prefs.contains(STORAGE_POLICY_KEY))
                ) {
                    prefs.edit().putInt(STORAGE_POLICY_KEY, required.id).commit()
                    Logger.printInfo { "Backup storage policy set to $required for $profile" }
                }
            }
            .onFailure { Logger.printException({ "Error updating $STORAGE_POLICY_KEY" }, it) }
    }

    @Synchronized
    private fun registerPolicyListener(context: Context) {
        if (policyListener != null) return
        runCatching {
                val appContext = context.applicationContext ?: context
                val prefs = backupPrefs(appContext)
                lastStoragePolicy =
                    prefs
                        .takeIf { it.contains(STORAGE_POLICY_KEY) }
                        ?.let { DeviceSpoofRules.storagePolicyOf(it.getInt(STORAGE_POLICY_KEY, 0)) }
                val listener = SharedPreferences.OnSharedPreferenceChangeListener { changed, key ->
                    if (key == STORAGE_POLICY_KEY && changed.contains(STORAGE_POLICY_KEY)) {
                        onStoragePolicyChanged(appContext, changed.getInt(STORAGE_POLICY_KEY, 0))
                    }
                }
                prefs.registerOnSharedPreferenceChangeListener(listener)
                policyListener = listener
            }
            .onFailure { Logger.printException({ "Error registering backup prefs listener" }, it) }
    }

    // In Auto the device follows the quality, and Photos reads it only at startup: restart.
    private fun onStoragePolicyChanged(appContext: Context, id: Int) {
        val policy = DeviceSpoofRules.storagePolicyOf(id)
        if (policy == lastStoragePolicy) return
        Logger.printInfo { "Photos backup storage policy changed: $lastStoragePolicy -> $policy" }
        lastStoragePolicy = policy
        if (profile() != SpoofProfile.AUTO) return
        val device =
            if (policy == StoragePolicy.STORAGE_SAVER) {
                "Pixel 5 (Storage Saver)"
            } else {
                "Pixel XL (Original Quality)"
            }
        Utils.showToastShort("Backup quality changed! Applying $device unmetered backup...")
        Utils.runOnMainThreadDelayed({ restartApp(appContext) }, RESTART_DELAY_MS)
    }
}

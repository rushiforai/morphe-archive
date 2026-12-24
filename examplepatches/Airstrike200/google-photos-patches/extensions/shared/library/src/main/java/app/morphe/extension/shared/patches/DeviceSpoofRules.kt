package app.morphe.extension.shared.patches

/** The backup profile picked in Morphe settings; [key] is the stored value. */
enum class SpoofProfile(val key: String) {
    AUTO("auto"),
    PIXEL_XL("pixel-xl"),
    PIXEL_5("pixel-5"),
    ORIGINAL("original"),
}

/** A device Photos grants unlimited backup to: Pixel XL for Original, Pixel 5 for Storage saver. */
enum class SpoofDevice(val model: String, val codename: String, val fingerprint: String) {
    PIXEL_XL(
        "Pixel XL",
        "marlin",
        "google/marlin/marlin:10/QP1A.191005.007.A3/5972272:user/release-keys",
    ),
    PIXEL_5(
        "Pixel 5",
        "redfin",
        "google/redfin/redfin:14/UP1A.231105.001.B2/11264870:user/release-keys",
    ),
}

/** Photos' backup storage policy, stored as its [id] in `backup_prefs_storage_policy`. */
enum class StoragePolicy(val id: Int) {
    ORIGINAL_QUALITY(0),
    STORAGE_SAVER(1),
}

/** A row of Photos' backup-quality screen, identified by the [id] Photos passes. */
enum class BackupQuality(val id: Int) {
    ORIGINAL(0),
    STORAGE_SAVER(1),
    EXPRESS(2),
}

/** Which device to show Photos, and how its backup-quality screen and features follow. */
object DeviceSpoofRules {
    private const val BLOCKED_FEATURE = "morphe.blocked.feature"
    private const val WIFI_FEATURE = "android.hardware.wifi"
    private const val PIXEL_FEATURE_PREFIX = "com.google.android.feature.PIXEL_"
    private const val PHOTOS_PIXEL_FEATURE_PREFIX = "com.google.android.apps.photos.PIXEL_"
    private const val PIXEL_2020_FEATURE = "com.google.android.feature.PIXEL_2020_EXPERIENCE"
    private val NEXUS_PRELOAD_FEATURES =
        setOf(
            "com.google.android.apps.photos.NEXUS_PRELOAD",
            "com.google.android.apps.photos.nexus_preload",
        )

    // Pixel features a Pixel 5 also had, so they stay visible under the Pixel 5 profile.
    private val PIXEL_5_ERA_MARKERS = listOf("2020", "2019", "2018", "2017")
    private val PIXEL_5_ERA_FEATURES =
        setOf(
            "com.google.android.feature.PIXEL_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_PRELOAD",
        )

    fun profileOf(key: String?): SpoofProfile =
        SpoofProfile.entries.firstOrNull { it.key.equals(key, ignoreCase = true) }
            ?: SpoofProfile.AUTO

    // Photos treats any policy but Storage saver as Original quality.
    fun storagePolicyOf(id: Int): StoragePolicy =
        if (id == StoragePolicy.STORAGE_SAVER.id) {
            StoragePolicy.STORAGE_SAVER
        } else {
            StoragePolicy.ORIGINAL_QUALITY
        }

    fun backupQualityOf(id: Int): BackupQuality? = BackupQuality.entries.firstOrNull { it.id == id }

    /** Null when Photos should see the real device. */
    fun deviceFor(profile: SpoofProfile, storagePolicy: StoragePolicy): SpoofDevice? =
        when (profile) {
            SpoofProfile.ORIGINAL -> null
            SpoofProfile.PIXEL_XL -> SpoofDevice.PIXEL_XL
            SpoofProfile.PIXEL_5 -> SpoofDevice.PIXEL_5
            SpoofProfile.AUTO ->
                when (storagePolicy) {
                    StoragePolicy.ORIGINAL_QUALITY -> SpoofDevice.PIXEL_XL
                    StoragePolicy.STORAGE_SAVER -> SpoofDevice.PIXEL_5
                }
        }

    /** The storage policy a forced profile needs; null when the profile leaves it alone. */
    fun requiredStoragePolicy(profile: SpoofProfile): StoragePolicy? =
        when (profile) {
            SpoofProfile.PIXEL_XL -> StoragePolicy.ORIGINAL_QUALITY
            SpoofProfile.PIXEL_5 -> StoragePolicy.STORAGE_SAVER
            SpoofProfile.AUTO,
            SpoofProfile.ORIGINAL -> null
        }

    /**
     * The feature name Photos should query instead of [feature]. The unlimited-backup feature of
     * the spoofed device maps to one every phone has; newer Pixel features are masked so Photos
     * falls through to it.
     */
    fun resolveSystemFeature(feature: String?, device: SpoofDevice?): String? =
        when {
            device == null -> feature
            feature in NEXUS_PRELOAD_FEATURES ->
                if (device == SpoofDevice.PIXEL_XL) WIFI_FEATURE else feature
            feature == PIXEL_2020_FEATURE ->
                if (device == SpoofDevice.PIXEL_5) WIFI_FEATURE else feature
            feature == null || !isPixelFeature(feature) -> feature
            device == SpoofDevice.PIXEL_XL -> BLOCKED_FEATURE
            isPixel5EraFeature(feature) -> feature
            else -> BLOCKED_FEATURE
        }

    // A forced Pixel XL only ever had Original quality, so the row is hidden like on that phone.
    fun isQualitySelectorVisible(profile: SpoofProfile): Boolean = profile != SpoofProfile.PIXEL_XL

    /**
     * A forced device allows only its own tier, since the other tiers would count against quota;
     * Auto allows both unlimited tiers.
     */
    fun isQualityOptionEnabled(profile: SpoofProfile, quality: BackupQuality): Boolean =
        when (profile) {
            SpoofProfile.ORIGINAL -> true
            SpoofProfile.PIXEL_XL -> quality == BackupQuality.ORIGINAL
            SpoofProfile.PIXEL_5 -> quality == BackupQuality.STORAGE_SAVER
            SpoofProfile.AUTO -> quality != BackupQuality.EXPRESS
        }

    /** The note Auto mode adds under a quality option, or null for none. */
    fun qualityNote(quality: BackupQuality): String? =
        when (quality) {
            BackupQuality.ORIGINAL -> "• Morphe: Google Pixel XL configuration (Unlimited storage)"
            BackupQuality.STORAGE_SAVER ->
                "• Morphe: Google Pixel 5 configuration (Unlimited storage)"
            BackupQuality.EXPRESS -> null
        }

    fun systemProperty(key: String?, originalValue: String?, device: SpoofDevice?): String? =
        if (device == null) {
            originalValue
        } else {
            when (key) {
                "ro.product.model",
                "ro.product.model_for_attestation" -> device.model
                "ro.product.device",
                "ro.product.device_for_attestation",
                "ro.product.name",
                "ro.product.name_for_attestation" -> device.codename
                "ro.product.brand" -> "google"
                "ro.product.manufacturer" -> "Google"
                "ro.build.fingerprint" -> device.fingerprint
                else -> originalValue
            }
        }

    private fun isPixelFeature(feature: String): Boolean =
        feature.startsWith(PIXEL_FEATURE_PREFIX) || feature.startsWith(PHOTOS_PIXEL_FEATURE_PREFIX)

    private fun isPixel5EraFeature(feature: String): Boolean =
        feature in PIXEL_5_ERA_FEATURES || PIXEL_5_ERA_MARKERS.any { it in feature }
}

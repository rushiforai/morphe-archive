// patches/src/main/kotlin/app/zaxor/patches/brave/shared/BraveConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Canonical Brave X0R multi-channel constants & 25 Feature IDs

package app.zaxor.patches.brave.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

internal object BraveConstants {
    const val PACKAGE_STABLE = "com.brave.browser"
    const val PACKAGE_BETA = "com.brave.browser_beta"
    const val PACKAGE_NIGHTLY = "com.brave.browser_nightly"

    const val EXTENSION_FILE = "extensions/brave.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/brave/"

    /**
     * Verified official Brave Browser signing certificate SHA-256 (CN=Chris Lacy, O=Digital Ashes)
     * verified via apksigner against official brave/brave-browser GitHub Releases v1.100.62, v1.102.64, v1.103.19.
     */
    const val BRAVE_SIGNATURE_SHA256 =
        "9c2db70513515fdbfbbc585b3edf3d7123d4dc67c94ffd306361c1d79bbf18ac"

    const val RUNTIME_CLASS = "Lapp/zaxor/extension/brave/BraveRuntime;"
    const val SETTINGS_CLASS = "Lapp/zaxor/extension/brave/BraveSettings;"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/brave/BraveHooks;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.brave.BraveSettingsActivity"
    const val SPLIT_APP_CLASS = "Lorg/chromium/chrome/browser/base/SplitChromeApplication;"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_PRIVACY = "Privacy & Telemetry"
    const val CATEGORY_UI = "Ads & Clean UI"
    const val CATEGORY_PERF = "Performance & Tabs"
    const val CATEGORY_SYSTEM = "Display & System"

    private const val BRAVE_DESCRIPTION =
        "Customize Brave Browser (Stable, Beta & Nightly) with Brave X0R: Aurora X0R v4.0 Control Hub " +
            "(96 languages + 9 RTL + Support Center), Zero-I/O Startup Optimization, AMOLED Black Theme, " +
            "120Hz+ Max Refresh Rate, Clean New Tab Page, 4-Column NTP Grid, Turn Off Brave News, " +
            "Strip Wallet/Leo/News/VPN Menu & Settings Bloat, Block Telemetry/Crashpad/P3A, Tracking URL Sanitizer, " +
            "Block Motion Sensors, Stop ContentCapture & Background Wakeups, Keep All Tabs Loaded, " +
            "Close Tab in Group Order, Privacy Permissions, Optional Incognito Screenshots, and Side-by-Side Clone " +
            "(100% non-root, preserves paid Brave Origin/VPN/Leo subscription entitlements)."

    val COMPATIBILITY_BRAVE_STABLE = Compatibility(
        name = "Brave Browser",
        packageName = PACKAGE_STABLE,
        description = BRAVE_DESCRIPTION,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF4500,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(BRAVE_SIGNATURE_SHA256),
        targets = listOf(
            AppTarget(
                version = "1.100.62",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 430006204),
                minSdk = 29,
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 29,
            ),
        ),
    )

    val COMPATIBILITY_BRAVE_BETA = Compatibility(
        name = "Brave Beta",
        packageName = PACKAGE_BETA,
        description = BRAVE_DESCRIPTION,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF4500,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(BRAVE_SIGNATURE_SHA256),
        targets = listOf(
            AppTarget(
                version = "1.102.64",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 430206404),
                minSdk = 29,
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 29,
            ),
        ),
    )

    val COMPATIBILITY_BRAVE_NIGHTLY = Compatibility(
        name = "Brave Nightly",
        packageName = PACKAGE_NIGHTLY,
        description = BRAVE_DESCRIPTION,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF4500,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(BRAVE_SIGNATURE_SHA256),
        targets = listOf(
            AppTarget(
                version = "1.103.19",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 430301904),
                minSdk = 29,
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 29,
            ),
        ),
    )

    val COMPATIBILITY_BRAVE_ALL = arrayOf(
        COMPATIBILITY_BRAVE_STABLE,
        COMPATIBILITY_BRAVE_BETA,
        COMPATIBILITY_BRAVE_NIGHTLY,
    )
}

internal object BraveFeatureId {
    // Privacy & Telemetry (8)
    const val BLOCK_TELEMETRY = "block_telemetry"
    const val STRIP_TRACKING_PARAMS = "strip_tracking_params"
    const val BLOCK_MOTION_SENSORS = "block_motion_sensors"
    const val STOP_CONTENT_CAPTURE = "stop_content_capture"
    const val PRIVACY_PERMISSIONS = "privacy_permissions"
    const val ALLOW_INCOGNITO_SCREENSHOTS = "allow_incognito_screenshots"
    const val PRIVACY_RECENTS_SHIELD = "privacy_recents_shield"
    const val STOP_PROMO_NOTIFICATIONS = "stop_promo_notifications"

    // Ads, Clean UI & NTP (8)
    const val DISABLE_ADS = "disable_ads"
    const val CLEAN_NEW_TAB = "clean_new_tab"
    const val TURN_OFF_BRAVE_NEWS = "turn_off_brave_news"
    const val STRIP_MENU_BLOAT = "strip_menu_bloat"
    const val BLOCK_POPUPS_RATINGS = "block_popups_ratings"
    const val SKIP_FIRST_RUN = "skip_first_run"
    const val NTP_FOUR_COLUMN_TILES = "ntp_four_column_tiles"
    const val AUTO_HIDE_TOOLBAR_A11Y = "auto_hide_toolbar_a11y"

    // Performance, Tabs & Display (6)
    const val STARTUP_PERF_OPT = "startup_perf_opt"
    const val STOP_BACKGROUND_WAKEUPS = "stop_background_wakeups"
    const val KEEP_TABS_LOADED = "keep_tabs_loaded"
    const val CLOSE_TAB_GROUP_ORDER = "close_tab_group_order"
    const val AMOLED_BLACK_THEME = "amoled_black_theme"
    const val FORCE_MAX_REFRESH_RATE = "force_max_refresh_rate"

    // Display Comfort, System & Cloning (3)
    const val DISPLAY_COMFORT = "display_comfort"
    const val FLOATING_PILL_AND_DIAG = "floating_pill_and_diag"
    const val CLONE_PACKAGE_BRANDING = "clone_package_branding"
}

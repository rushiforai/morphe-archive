/*
 * Copyright 2026 rushiranpise
 * https://github.com/rushiranpise/morphe-patches
 *
 * Ported from the nzb360 "Unlock All Access" patch in rushiranpise/morphe-patches
 * (GPLv3), re-resolved for 25.5.
 */

package dev.hyzor.patches.nzb360.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /** `NZB360LicenseHelper`: the All Access flag plus every per-service unlock. */
    const val LICENSE_HELPER = "Lcom/kevinforeman/nzb360/helpers/NZB360LicenseHelper;"

    /**
     * `NZB360LicenseHelper$Service`: the per-module enum whose entries gate the dashboard
     * modules (SABnzbd, NZBget, Torrents, Radarr, Sonarr, Lidarr, Readarr, Prowlarr,
     * Tautulli, Overseerr, Unraid, Search, Bazarr, WebInterfaces, Tracearr).
     */
    const val LICENSE_SERVICE = "Lcom/kevinforeman/nzb360/helpers/NZB360LicenseHelper\$Service;"

    /** `UpgradeCenterKt`: the Compose upgrade screen; `SubscriptionSection` is the plan toggle. */
    const val UPGRADE_CENTER = "Lcom/kevinforeman/nzb360/upgradecenter/UpgradeCenterKt;"

    /** `Contract$UIState`: the upgrade-center state object, including `isSubscribed`. */
    const val UPGRADE_CENTER_STATE = "Lcom/kevinforeman/nzb360/upgradecenter/Contract\$UIState;"

    /**
     * `AnalyticsManager$Companion`: the app's own collection switch. It calls
     * `FirebaseAnalytics.setAnalyticsCollectionEnabled` and
     * `FirebaseCrashlytics.setCrashlyticsCollectionEnabled`, and rewrites the Crashlytics
     * preference, for the value the user picked in Settings.
     */
    const val ANALYTICS_MANAGER_COMPANION =
        "Lcom/kevinforeman/nzb360/helpers/AnalyticsManager\$Companion;"

    /** `FirebaseAnalytics`: the SDK facade; R8 renames `logEvent` to `a` in 25.5. */
    const val FIREBASE_ANALYTICS = "Lcom/google/firebase/analytics/FirebaseAnalytics;"

    /**
     * `SettingsSectionsViewModel`: builds the `key -> value` map the settings screen renders,
     * including the "Crash logs and analytics" toggle.
     */
    const val SETTINGS_VIEW_MODEL =
        "Lcom/kevinforeman/nzb360/settings/common/SettingsSectionsViewModel;"

    /** `LegacySetting$TogglePref`: the settings row object `reload()` reads the value for. */
    const val TOGGLE_PREF = "Lcom/kevinforeman/nzb360/settings/components/LegacySetting\$TogglePref;"

    val NZB360 = Compatibility(
        name = "nzb360",
        packageName = "com.kevinforeman.nzb360",

        // The tested artifact is the APKMirror universal APK for 25.5 (versionCode 540, all
        // four ABIs in one file). nzb360 is APK-only on APKMirror, so a single APK target
        // covers it; there is no bundle to merge. The APK declares minSdkVersion 26 and
        // Morphe needs the target to say so (25.4 omitted it).
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1565C0,

        targets = listOf(
            AppTarget(version = "25.5", versionCode = 540, minSdk = 26),
        ),
    )
}

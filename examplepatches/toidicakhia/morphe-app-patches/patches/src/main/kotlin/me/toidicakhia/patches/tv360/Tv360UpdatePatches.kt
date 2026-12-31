package me.toidicakhia.patches.tv360

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.TV360_COMPATIBILITY
import me.toidicakhia.patches.shared.disablePlayStoreUpdatesPatch

/**
 * TV360 asks the server for update settings on every launch and stores the
 * `isForceUpdateApp` / `isUpdateApp` flags in `AppSettings`. When the forced
 * flag is set the splash screen shows a blocking update dialog and never
 * continues; the normal flag shows a dismissible update dialog. Reporting
 * both flags as zero keeps the patched build usable without touching the
 * server response.
 */
@Suppress("unused")
val tv360BypassForcedUpdatesPatch = patch(
    name = "Bypass forced updates",
    description = "Reports the server's forced-update and update-prompt flags as off so TV360 never blocks on or asks about a newer release.",
    default = false,
) {
    compatibleWith(TV360_COMPATIBILITY)
    dependsOn(tv360PairIpBypassPatch)

    execute {
        AppSettingsIsForceUpdateFingerprint.matchSingle().method.returnEarly(0)
        AppSettingsIsUpdateFingerprint.matchSingle().method.returnEarly(0)
    }
}

/**
 * Sets the manifest `android:versionCode` to `Int.MAX_VALUE` so Google Play
 * never overwrites the patched TV360 with a stock update, while spoofing
 * every in-app `PackageInfo` version-code lookup back to the genuine code.
 * Applied at APK build time (not runtime-toggleable).
 */
@Suppress("unused")
val tv360DisablePlayStoreAutoUpdatesPatch = disablePlayStoreUpdatesPatch(
    name = "Disable Play Store auto-updates",
    description = "Sets manifest android:versionCode to Int.MAX_VALUE so Google Play " +
        "never overwrites patched TV360, while returning the genuine versionCode " +
        "inside the app. Applied at APK build time (not runtime-toggleable).",
    default = false,
    compatibilities = listOf(TV360_COMPATIBILITY),
    packageName = "com.viettel.tv360",
    mainActivityType = "Lcom/viettel/tv360/ui/home/HomeBoxActivity;",
    helperMethodPrefix = "tv360",
    extraDependencies = listOf(tv360PairIpBypassPatch),
)

package me.toidicakhia.patches.tv360smarttv

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.TV360_SMARTTV_COMPATIBILITY
import me.toidicakhia.patches.shared.disablePlayStoreUpdatesPatch

/**
 * TV360 SmartTV asks the server for update settings on every launch and
 * stores the `isForceUpdateApp` / `isUpdateApp` flags in `AcQh0` (from the
 * network response model `JkuFd`). A nonzero force flag shows a blocking
 * update dialog on the splash screen and home activity; a nonzero update flag
 * shows a dismissible prompt. Reporting all three flags as off keeps the
 * patched build usable without touching the server response.
 */
@Suppress("unused")
val tv360SmartTvBypassForcedUpdatesPatch = patch(
    name = "Bypass forced updates",
    description = "Reports the server's forced-update and update-prompt flags as off so TV360 SmartTV never blocks on or asks about a newer release.",
    default = false,
) {
    compatibleWith(TV360_SMARTTV_COMPATIBILITY)

    execute {
        AppSettingsForceUpdateFlagFingerprint.matchSingle().method.returnEarly(0)
        AppSettingsForceUpdatePredicateFingerprint.matchSingle().method.returnEarly(false)
        AppSettingsUpdatePromptFingerprint.matchSingle().method.returnEarly(false)
    }
}

/**
 * Sets the manifest `android:versionCode` to `Int.MAX_VALUE` so Google Play
 * never overwrites patched TV360 SmartTV with a stock update, while spoofing
 * every in-app `PackageInfo` version-code lookup back to the genuine 653.
 * Applied at APK build time (not runtime-toggleable).
 */
@Suppress("unused")
val tv360SmartTvDisablePlayStoreAutoUpdatesPatch = disablePlayStoreUpdatesPatch(
    name = "Disable Play Store auto-updates",
    description = "Sets manifest android:versionCode to Int.MAX_VALUE so Google Play " +
        "never overwrites patched TV360 SmartTV, while returning the genuine versionCode " +
        "inside the app. Applied at APK build time (not runtime-toggleable).",
    default = false,
    compatibilities = listOf(TV360_SMARTTV_COMPATIBILITY),
    packageName = "com.viettel.tv360.tv",
    mainActivityType = "Lcom/viettel/tv360/tv/screen/splash/SplashActivity;",
    helperMethodPrefix = "tv360smarttv",
)

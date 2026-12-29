package app.ytvr.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * The preference key the app reads its version name from (`AppVersionOverride`).
 *
 * It is an anchor, not just a setting: the version spoof finds its accessors by this literal
 * instead of by the class's obfuscated name. (The retired osName spoof used it to tell that
 * class apart from the other `Z(Context)` feature checks; that patch was removed 2026-10-12,
 * see FINGERPRINTS.md for its measurement record.)
 */
const val VERSION_NAME_OVERRIDE_KEY = "pref_override_build_version_name"

/**
 * The app version this bundle is verified against -- the newest normal (non-experimental)
 * AppTarget below, single-sourced so the Spoof app version option default cannot drift from
 * the support pinning on a version bump. scripts/check-upstream-version.mjs reads this
 * constant alongside the literal AppTarget versions.
 */
const val SUPPORTED_APP_VERSION = "1.94.08"

object Constants {
    val COMPATIBILITY_YOUTUBE_XR = Compatibility(
        name = "YouTube XR", // App name as it appears in the launcher on Android XR devices.
        packageName = "com.google.android.apps.youtube.xr",
        description = "The Android XR build of YouTube (Snapdragon XR devices). These patches " +
            "aim to make playback ad-free, add SponsorBlock and a starting video quality, and " +
            "install as a clone beside the installed app.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF0000, // Icon color in Morphe Manager. Usually the same color as the icon background.
        targets = listOf(
            // ---------------------------------------------------------------------------------
            // Support policy for app versions (see docs/VERSIONING.md).
            //
            // A version is listed here once every fingerprint has been re-derived against that
            // exact build and the bundle has been verified on an Android XR device.
            // ---------------------------------------------------------------------------------
            // Kept: the current store build on the Puck (2026-12 update) -- every name-bound
            // fingerprint re-derived against this exact dex (see docs/FINGERPRINTS.md 1.94.08
            // ledger); sign-in, feeds, playback and the mod settings screen device-proven.
            AppTarget(
                version = "1.94.08",
                isExperimental = false,
                description = "Verified on an Android XR headset: every fingerprint was " +
                    "re-derived against this build, and sign-in, the home and subscriptions " +
                    "feeds and playback were verified on device.",
            ),
            // Kept: the XR build this bundle was verified against before the 2026-12 store
            // update -- still applies 15/15 against its dex; kept as the second normal target.
            AppTarget(
                version = "1.91.10",
                isExperimental = false,
                description = "Verified on an Android XR headset: every fingerprint was " +
                    "re-derived against this build, and sign-in, the home and subscriptions " +
                    "feeds and playback were verified on device.",
            ),
        ),
    )
}

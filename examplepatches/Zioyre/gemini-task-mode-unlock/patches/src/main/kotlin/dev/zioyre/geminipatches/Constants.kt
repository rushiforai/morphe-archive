package dev.zioyre.geminipatches

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val GOOGLE_APP_PACKAGE = "com.google.android.googlequicksearchbox"
internal const val VERIFIED_GOOGLE_APP_VERSION = "17.82.15.ve.arm64"

internal val COMPATIBILITY_GOOGLE_APP = Compatibility(
    name = "Google",
    packageName = GOOGLE_APP_PACKAGE,
    appIconColor = 0x4285F4,
    targets = listOf(
        AppTarget(
            version = VERIFIED_GOOGLE_APP_VERSION,
            isExperimental = false,
            description = "Verified target (Google app / AGSA base APK, versionCode 301847836).",
        ),
    ),
)

package io.github.mohamedbm.googlephone

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val GOOGLE_PHONE_NAME = "Google Phone"
internal const val GOOGLE_PHONE_PACKAGE = "com.google.android.dialer"
internal const val GOOGLE_PHONE_ICON_COLOR = 0x1A73E8

internal val GOOGLE_PHONE_COMPATIBILITY = Compatibility(
    name = GOOGLE_PHONE_NAME,
    packageName = GOOGLE_PHONE_PACKAGE,
    apkFileType = ApkFileType.APK,
    appIconColor = GOOGLE_PHONE_ICON_COLOR,
    targets = listOf(
        AppTarget(
            version = "251.0.1043207106-publicbeta-downloadable",
            minSdk = 30,
            description = "Public beta downloadable APK for non-Pixel devices",
        ),
        AppTarget(
            version = "249.0.1032220020-publicbeta-pixel2026",
            minSdk = 30,
            description = "Experimental public beta for Pixel 2026 devices",
            isExperimental = true,
        ),
        AppTarget(
            version = "248.0.1033038984-downloadable",
            minSdk = 30,
            description = "Downloadable APK for non-Pixel devices",
        ),
        AppTarget(
            version = "248.0.1022333004",
            minSdk = 30,
            description = "Standard APK",
        ),
    ),
)

package io.gitlab.resurfacegroup.patches.tvpvod

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

private const val ICON_COLOR = 0x3C60C8

// The versions are those the patches were applied to without errors. Both apps are published only as
// split APK bundles.

internal val TVP_VOD = Compatibility(
    name = "TVP VOD",
    packageName = "com.tvp.vodtv.mobile",
    apkFileType = ApkFileType.APKM,
    appIconColor = ICON_COLOR,
    signatures = setOf(
        "61c95668a11debf97a98e18f00108f96e6a875c624850d9c17c50c3f988e7b48",
    ),
    targets = listOf(
        AppTarget(version = "3.6.4", minSdk = 24),
    ),
)

internal val TVP_VOD_TV = Compatibility(
    name = "TVP VOD (Android TV)",
    packageName = "com.tvp.vodtv.tv",
    apkFileType = ApkFileType.APKM,
    appIconColor = ICON_COLOR,
    // Morphe Manager marks the app as a TV build and asks download helpers for the TV build.
    formFactor = FormFactor.TV,
    signatures = setOf(
        // TVP's signing certificate (OU=omi, O=tvp).
        "520ed5f4966b394c7f272c21af5ca6736ed2bc249e25d2470060406e289bdde7",
    ),
    targets = listOf(
        AppTarget(version = "3.3.11", minSdk = 24),
    ),
)

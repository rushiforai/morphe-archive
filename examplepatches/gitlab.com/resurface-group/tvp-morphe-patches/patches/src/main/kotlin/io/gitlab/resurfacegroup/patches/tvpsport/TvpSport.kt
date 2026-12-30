package io.gitlab.resurfacegroup.patches.tvpsport

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

private const val ICON_COLOR = 0x2C243D

// The versions are those the patches were applied to without errors.

internal val TVP_SPORT = Compatibility(
    name = "TVP Sport",
    packageName = "pl.tvp.tvp_sport",
    apkFileType = ApkFileType.APK,
    appIconColor = ICON_COLOR,
    signatures = setOf(
        "d16d5d7c9c03aa07aa417526ddd2931995b7eaf25d422f1d848a6acbfc244edb",
    ),
    targets = listOf(
        AppTarget(version = "4.3.2", minSdk = 21),
    ),
)

internal val TVP_SPORT_TV = Compatibility(
    name = "TVP Sport (Android TV)",
    packageName = "pl.tvp.sport.tv",
    // Google Play delivers the app as split APKs.
    apkFileType = ApkFileType.APKS,
    appIconColor = ICON_COLOR,
    // Morphe Manager marks the app as a TV build and asks download helpers for the TV build.
    formFactor = FormFactor.TV,
    signatures = setOf(
        // Google Play's signing certificate, read from an install from Google Play.
        "21b7dfb219811bea7da6055c72561114f2966009b2dc25eb9a8eda35b17a3353",
    ),
    targets = listOf(
        AppTarget(version = "1.0.19", minSdk = 23),
    ),
)

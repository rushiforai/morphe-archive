package app.woyken.patches.reolink

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Reolink, version 4.65.4.20261130 (versionCode 801), as distributed on
 * APKMirror / UpToDown as an APKM bundle.
 *
 * Everything here is targeted at that exact build. The class names used by the
 * player (com.android.bc.*) are not obfuscated, but the surrounding code is,
 * so a new app version needs a fresh check.
 */
internal val REOLINK = Compatibility(
    name = "Reolink",
    packageName = "com.mcu.reolink",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x0050E0,
    targets = listOf(
        AppTarget(version = "4.65.4.20261130", versionCode = 801),
    ),
)

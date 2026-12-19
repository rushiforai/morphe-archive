package app.nexyr.patches.gboard

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val GBOARD_PACKAGE = "com.google.android.inputmethod.latin"

// Same targets as Noam's Morphe Patches, which these patches are used alongside.
internal val COMPATIBILITY_GBOARD = Compatibility(
    name = "Gboard",
    packageName = GBOARD_PACKAGE,
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x1A73E8,
    targets = listOf(
        AppTarget(version = "18.5.4.993608717-release-arm64-v8a"),
        AppTarget(version = null, isExperimental = true),
    ),
)

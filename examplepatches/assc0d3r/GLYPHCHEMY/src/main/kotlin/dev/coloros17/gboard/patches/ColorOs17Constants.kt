package dev.coloros17.gboard.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object ColorOs17Constants {
    const val GBOARD_PACKAGE_NAME = "com.google.android.inputmethod.latin"

    // Scoped strictly to the 18.8.3 release build, per GLYPHCHEMY's target.
    val COMPATIBILITY_GBOARD = Compatibility(
        name = "Gboard",
        packageName = GBOARD_PACKAGE_NAME,
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x1A73E8,
        targets = listOf(
            AppTarget(
                version = "18.8.3.1022711984-release-arm64-v8a",
                isExperimental = false,
            ),
        ),
    )
}
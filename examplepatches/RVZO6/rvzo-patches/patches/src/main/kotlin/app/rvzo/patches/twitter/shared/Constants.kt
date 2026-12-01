package app.rvzo.patches.twitter.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /** The new X app (Piko calls it "NewX"). */
    val COMPATIBILITY_X = Compatibility(
        name = "X",
        packageName = "com.twitter.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            // Tested version (also supported by Piko 3.12.0-dev NewX patches).
            AppTarget(version = "12.46.1-prod.01"),
        ),
    )

    const val EXTENSION_PACKAGE = "Lapp/rvzo/extension"
}

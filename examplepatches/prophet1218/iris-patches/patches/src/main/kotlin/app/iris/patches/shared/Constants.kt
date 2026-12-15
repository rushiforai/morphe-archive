package app.iris.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_INSTAGRAM = Compatibility(
        name = "Instagram",
        packageName = "com.instagram.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE1306C,
        targets = listOf(
            // The version HushGram recommends: the one to patch with both bundles.
            AppTarget(version = "459.0.0.47.68", description = "Build 386513489"),
            // The version the patches were made with.
            AppTarget(version = "457.0.0.55.73"),
            // Newer versions: the patch only relies on names Instagram rarely changes.
            AppTarget(version = null, isExperimental = true)
        )
    )
}

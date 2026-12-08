package app.degener.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_360_ONLINE = Compatibility(
        name = "360° online 2.0",
        packageName = "de.degener.clicklearn.forms",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x005080,
        targets = listOf(
            AppTarget(version = "25.2.9"),
            // Other versions may work: each patch fails if it does not find exactly what it changes.
            AppTarget(version = null, isExperimental = true)
        )
    )
}

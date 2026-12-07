package app.geotrivia.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_GEOTRIVIA = Compatibility(
        name = "Geotrivia",
        packageName = "com.geotrivia",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1B5E20,
        targets = listOf(
            AppTarget(version = "3.3.1"),
        ),
    )
}

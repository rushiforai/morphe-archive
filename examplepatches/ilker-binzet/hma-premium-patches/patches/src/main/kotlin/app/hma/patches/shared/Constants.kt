package app.hma.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_HIDEMYANDROID = Compatibility(
        name = "Hide My Android",
        packageName = "com.wowsoftware.hidemyandroid",
        apkFileType = ApkFileType.APK,
        // Background color of the app icon.
        appIconColor = 0x1B5E20,
        targets = listOf(
            // Versions the patches were developed and verified on.
            AppTarget(version = "1.8.7"),
            AppTarget(version = "1.9.0"),
        ),
    )
}

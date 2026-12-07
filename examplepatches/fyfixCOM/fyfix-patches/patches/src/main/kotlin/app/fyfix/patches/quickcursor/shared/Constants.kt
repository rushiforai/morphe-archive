package app.fyfix.patches.quickcursor.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_QUICKCURSOR = Compatibility(
        name = "Quick Cursor",
        packageName = "com.quickcursor",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x29B6F6,
        targets = listOf(
            AppTarget(version = "3.4.2"),
            AppTarget(version = "3.1.0"),
            AppTarget(version = "3.0.2")
        )
    )
}

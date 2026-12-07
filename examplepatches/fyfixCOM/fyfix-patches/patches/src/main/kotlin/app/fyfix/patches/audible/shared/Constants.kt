package app.fyfix.patches.audible.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_AUDIBLE = Compatibility(
        name = "Audible",
        packageName = "com.audible.application",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF8991D,
        targets = listOf(
            AppTarget(version = "26.41.07"),
            AppTarget(version = "26.41.06"),
            AppTarget(version = "26.38.08"),
            AppTarget(version = "26.30.05")
        )
    )
}

package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPAT = Compatibility(
        name = "YouTube for Fire TV",
        packageName = "com.amazon.firetv.youtube",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF0000,
        targets = listOf(
            AppTarget(version = "25.50.r1.v197.0"),
            AppTarget(version = null, isExperimental = true)
        )
    )
}

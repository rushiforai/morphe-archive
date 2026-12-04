package app.viktormax3.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_CARMIN = Compatibility(
        name = "Carmin",
        packageName = "com.min.car",
        description = "Carmin - Car Wiring Diagrams",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "4.3.0"),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

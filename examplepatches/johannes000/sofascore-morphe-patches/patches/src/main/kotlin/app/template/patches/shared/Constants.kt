package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SOFASCORE = Compatibility(
        name = "Sofascore",
        packageName = "com.sofascore.results",
        // Sofascore is a split APK (XAPK on APKPure, APKM on APKMirror).
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x374DF5,
        targets = listOf(
            // Hooks only the FCM service, whose name is kept, so newer versions should work.
            AppTarget(
                version = null,
                isExperimental = true,
            ),
            // Developed and tested with this version.
            AppTarget(
                version = "26.11.23",
            ),
        ),
    )
}

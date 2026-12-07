package app.morphe.patches.ghome.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_GOOGLE_HOME = Compatibility(
        name = "Google Home",
        packageName = "com.google.android.apps.chromecast.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4285F4,
        targets = listOf(
            AppTarget(version = "4.39.10.1"),
        ),
    )
}

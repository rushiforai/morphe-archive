package app.stylus.patches.vlc.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_VLC = Compatibility(
        name = "VLC for Android",
        packageName = "org.videolan.vlc",
        apkFileType = ApkFileType.APK_REQUIRED,
        appIconColor = 0xFF8800,
        signatures = setOf(
            "c8768d2cea0c4b622e419b4b4715981946821e4ebc035fb41776cad395a7f68e"
        ),
        targets = listOf(
            AppTarget(
                version = "3.7.2",
                minSdk = 21,
            ),
        ),
    )
}

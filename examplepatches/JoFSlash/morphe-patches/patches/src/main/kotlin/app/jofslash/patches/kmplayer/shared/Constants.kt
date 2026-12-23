package app.jofslash.patches.kmplayer.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.kmplayer"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "d6bd050ea0aba99f819f655795c32f14d9c56c34"

    val COMPATIBILITY_KMPLAYER = Compatibility(
        name = "KMPlayer",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x6C3FF5,
        targets = listOf(
            AppTarget(version = "46.04.235"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

package app.jofslash.patches.pikpak.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.pikcloud.pikpak"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "d1ac8ffe217b5e0f57f3a3cf8a5aefbbd5f34a23"

    val COMPATIBILITY_PIKPAK = Compatibility(
        name = "PikPak",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x306EFF,
        targets = listOf(
            AppTarget(version = "2.7.1"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

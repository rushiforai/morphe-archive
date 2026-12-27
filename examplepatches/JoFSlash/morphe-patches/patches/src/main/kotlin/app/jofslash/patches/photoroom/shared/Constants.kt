package app.jofslash.patches.photoroom.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.photoroom.app"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "0424a4898a4b33940d8bf16e44251b876e97f8d0"

    val COMPATIBILITY_PHOTOROOM = Compatibility(
        name = "Photoroom",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x6C47FF,
        targets = listOf(
            AppTarget(version = "2026.52.03"),
            AppTarget(version = "2026.51.02"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

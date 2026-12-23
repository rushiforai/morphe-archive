package app.jofslash.patches.vsco.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.vsco.cam"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "7dfb7a507b051033f0e1ea4be1d9d4995b2d59a9"

    val COMPATIBILITY_VSCO = Compatibility(
        name = "VSCO",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(version = "508"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

package app.jofslash.patches.udemy.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.udemy.android"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "0c9956018212eeff31f18bdedd74dcaf6a209b64"

    val COMPATIBILITY_UDEMY = Compatibility(
        name = "Udemy",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xA435F0,
        targets = listOf(
            AppTarget(version = "9.77.1"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

package app.jofslash.patches.via.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "mark.via.gp"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "af5d11b1703127167e23b45fa706f0dd9865499b"

    val COMPATIBILITY_VIA = Compatibility(
        name = "Via Browser",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2196F3,
        targets = listOf(
            AppTarget(version = "7.6.1"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

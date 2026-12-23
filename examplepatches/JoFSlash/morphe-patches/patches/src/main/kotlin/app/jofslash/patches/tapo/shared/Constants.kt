package app.jofslash.patches.tapo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.tplink.iot"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "c2864363ef24dec324fb6c557c40b8c4aee672e0"

    val COMPATIBILITY_TAPO = Compatibility(
        name = "Tapo",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x00B4C5,
        targets = listOf(
            AppTarget(version = "3.23.510"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

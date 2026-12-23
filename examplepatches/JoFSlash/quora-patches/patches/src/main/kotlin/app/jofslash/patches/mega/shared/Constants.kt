package app.jofslash.patches.mega.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "mega.privacy.android.app"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "0cc7f762b2b1d3e44092f2c8ab8b0eb42e5a60fd"

    val COMPATIBILITY_MEGA = Compatibility(
        name = "MEGA",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xD90007,
        targets = listOf(
            AppTarget(version = "16.16(263310231)(c5321e722c)"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

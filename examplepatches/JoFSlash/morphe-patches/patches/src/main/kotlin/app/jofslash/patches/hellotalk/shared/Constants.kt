package app.jofslash.patches.hellotalk.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.hellotalk"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "83ad88b215fba74a69a059d467b7731eaa4b8ee0"

    val COMPATIBILITY_HELLOTALK = Compatibility(
        name = "HelloTalk",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x2B6BFF,
        targets = listOf(
            AppTarget(version = "6.4.70"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

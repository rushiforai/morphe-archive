package app.jofslash.patches.app9gag.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.ninegag.android.app"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "ba8f9725606919412fad4a70d99d085051fb4703"

    val COMPATIBILITY_NINE_GAG = Compatibility(
        name = "9GAG",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(version = "8.30.07"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

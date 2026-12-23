package app.jofslash.patches.beelinguapp.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.david.android.languageswitch"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "a556ec20aae280ee4d0c063bb160c3ab24bee0e0"

    val COMPATIBILITY_BEELINGUAPP = Compatibility(
        name = "Beelinguapp",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xF9A01B,
        targets = listOf(
            AppTarget(version = "3.307"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

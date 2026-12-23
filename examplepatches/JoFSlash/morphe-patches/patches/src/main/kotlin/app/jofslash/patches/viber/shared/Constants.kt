package app.jofslash.patches.viber.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.viber.voip"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "f836a66f8779785d51933547a1048c2e42adab9e"

    val COMPATIBILITY_VIBER = Compatibility(
        name = "Viber",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x7360F2,
        targets = listOf(
            AppTarget(version = "29.9.0.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

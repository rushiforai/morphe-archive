package app.jofslash.patches.simkl.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.simkl.lists"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "951c9f2bc62914d9ddca8b53b685beba1b73977d"

    val COMPATIBILITY_SIMKL = Compatibility(
        name = "Simkl Lists",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0B0F10,
        targets = listOf(
            AppTarget(version = "1.6.1"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

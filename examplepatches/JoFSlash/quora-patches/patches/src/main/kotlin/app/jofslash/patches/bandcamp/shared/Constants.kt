package app.jofslash.patches.bandcamp.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.bandcamp.android"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "4d35d46444e950e98e1b908489374d7dea0f9a85"

    val COMPATIBILITY_BANDCAMP = Compatibility(
        name = "Bandcamp",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1DA0C3,
        targets = listOf(
            AppTarget(version = "3.3.6"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

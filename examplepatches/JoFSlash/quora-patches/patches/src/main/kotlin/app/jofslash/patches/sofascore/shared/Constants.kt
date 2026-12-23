package app.jofslash.patches.sofascore.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.sofascore.results"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "e235776bc0ad3837b01359177c438658b1424d23"

    val COMPATIBILITY_SOFASCORE = Compatibility(
        name = "Sofascore",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x374DF5,
        targets = listOf(
            AppTarget(version = "26.12.14"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

package app.jofslash.patches.getcontact.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "app.source.getcontact"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "1e713aa3a55f9ecb25e224d95bd96ca0e4aa4c0d"

    val COMPATIBILITY_GETCONTACT = Compatibility(
        name = "Getcontact",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1E88E5,
        targets = listOf(
            AppTarget(version = "9.0.0"),
            AppTarget(version = "8.19.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

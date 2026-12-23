package app.jofslash.patches.mcpedl.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.overwolf.mcpedl"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "9995569b7b99c2dbec077a23b9574ef72ddc835f"

    val COMPATIBILITY_MCPEDL = Compatibility(
        name = "MCPEDL",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x3C8527,
        targets = listOf(
            AppTarget(version = "2.4.7"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

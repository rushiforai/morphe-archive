package app.jofslash.patches.app1dm.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "idm.internet.download.manager"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "68a67060c1c3ca6dc5f341241b6e9e04ad77fee5"

    val COMPATIBILITY_ONE_DM = Compatibility(
        name = "1DM",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1E88E5,
        targets = listOf(
            AppTarget(version = "21.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

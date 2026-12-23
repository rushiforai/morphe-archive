package app.jofslash.patches.tdm.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.tdm.manager"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "218726a86138c12ab98acb224a6ab02c84939542"

    val COMPATIBILITY_TDM = Compatibility(
        name = "TDM",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x2196F3,
        targets = listOf(
            AppTarget(version = "2.2.4"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

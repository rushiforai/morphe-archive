package app.jofslash.patches.obsidian.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "md.obsidian"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "0282155e10281d1066d47f06992c31c35bee5b55"

    val COMPATIBILITY_OBSIDIAN = Compatibility(
        name = "Obsidian",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x7C3AED,
        targets = listOf(
            AppTarget(version = "1.16.2"),
            AppTarget(version = "1.15.1"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

package app.jofslash.patches.lingq.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.linguist"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "ae86639acf06aa48403837819cb50ffd1a386fa3"

    val COMPATIBILITY_LINGQ = Compatibility(
        name = "LingQ",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x2E9E5B,
        targets = listOf(
            AppTarget(version = "7.1.0"),
            AppTarget(version = "7.0.39"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

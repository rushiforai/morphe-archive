package app.jofslash.patches.soulbrowser.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.mycompany.app.soulbrowser"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "c809d4bac1d44d28e4de93762d574fbb78f4c9f1"

    val COMPATIBILITY_SOUL_BROWSER = Compatibility(
        name = "Soul Browser",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x4A90E2,
        targets = listOf(
            AppTarget(version = "1.4.86"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

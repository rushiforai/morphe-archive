package app.jofslash.patches.truecaller.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.truecaller"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "0ac1169ae6cead75264c725febd8e8d941f25e31"

    val COMPATIBILITY_TRUECALLER = Compatibility(
        name = "Truecaller",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0087FF,
        targets = listOf(
            AppTarget(version = "26.49.9"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

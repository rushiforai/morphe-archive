package app.jofslash.patches.filesbygoogle.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.google.android.apps.nbu.files"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "9f591218c092ce2ae72aeb71c2ea00a7cbf20030"

    val COMPATIBILITY_FILES_BY_GOOGLE = Compatibility(
        name = "Files by Google",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x4285F4,
        targets = listOf(
            AppTarget(version = "1.13615.1043354034.0-release"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

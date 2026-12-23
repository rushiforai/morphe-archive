package app.jofslash.patches.audible.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.audible.application"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "1cf0e08999ac70dc96bc7fb8e1b2b063feb8e15d"

    val COMPATIBILITY_AUDIBLE = Compatibility(
        name = "Audible",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF8991C,
        targets = listOf(
            AppTarget(version = "26.49.03"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

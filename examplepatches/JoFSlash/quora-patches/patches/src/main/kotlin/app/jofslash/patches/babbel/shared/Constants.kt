package app.jofslash.patches.babbel.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.babbel.mobile.android.en"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "a342c54603e6f4eca5090b719ecd5fbff6a5c700"

    val COMPATIBILITY_BABBEL = Compatibility(
        name = "Babbel",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFF6A00,
        targets = listOf(
            AppTarget(version = "22.27.1"),
            AppTarget(version = "22.27.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

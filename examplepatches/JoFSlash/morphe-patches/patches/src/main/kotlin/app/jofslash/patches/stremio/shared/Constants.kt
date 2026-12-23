package app.jofslash.patches.stremio.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.stremio.one"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "ddaf1f8b77ee9c78e08ce76ba068e71bae5d56ca"

    val COMPATIBILITY_STREMIO = Compatibility(
        name = "Stremio",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x7B5BF5,
        targets = listOf(
            AppTarget(version = "1.6.13"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

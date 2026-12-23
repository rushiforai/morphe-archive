package app.jofslash.patches.deepl.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.deepl.mobiletranslator"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "b9f70a5d6affa23c6710a28590f29bee1f898dd4"

    val COMPATIBILITY_DEEPL = Compatibility(
        name = "DeepL",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0F2B46,
        targets = listOf(
            AppTarget(version = "26.50"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}

package app.fbglass.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_FACEBOOK = Compatibility(
        name = "Facebook",
        packageName = "com.facebook.katana",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1877F2,
        targets = listOf(
            // The version Hushfacebook 0.26.0 targets; the patch was made for it.
            AppTarget(version = "588.0.0.42.55"),
            // Newer versions: the patch only relies on names Facebook keeps (manifest and kept classes).
            AppTarget(version = null, isExperimental = true)
        )
    )

    val COMPATIBILITY_MESSENGER = Compatibility(
        name = "Messenger",
        packageName = "com.facebook.orca",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0866FF,
        targets = listOf(
            // The version HushMessenger 0.32.0 targets; the patch was made for it.
            AppTarget(version = "588.1.0.66.98"),
            AppTarget(version = null, isExperimental = true)
        )
    )
}

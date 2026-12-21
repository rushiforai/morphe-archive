package app.morphe.patches.aurora.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility

object Constants {
    internal val COMPATIBILITY_AURORA = arrayOf(
        Compatibility(
            name = "Aurora Store",
            packageName = "com.aurora.store",
            apkFileType = ApkFileType.APK,
            appIconColor = 0x6C63FF,
        ),
        Compatibility(
            name = "Aurora Store (Nightly)",
            packageName = "com.aurora.store.nightly",
            apkFileType = ApkFileType.APK,
            appIconColor = 0x6C63FF,
        ),
        Compatibility(
            name = "Aurora Store (Debug)",
            packageName = "com.aurora.store.debug",
            apkFileType = ApkFileType.APK,
            appIconColor = 0x6C63FF,
        )
    )
}

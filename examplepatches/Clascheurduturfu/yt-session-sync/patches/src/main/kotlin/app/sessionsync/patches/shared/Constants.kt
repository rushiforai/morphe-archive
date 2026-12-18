package app.sessionsync.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_YOUTUBE = Compatibility(
        name = "YouTube",
        packageName = "com.google.android.youtube",
        apkFileType = ApkFileType.APK_REQUIRED,
        appIconColor = 0xFF0033,
        signatures = setOf(
            // Android 13+
            "5aad2bee6db95d17e05a08d7d1e64c10a1511879154483916b6ae6c7fd9cb0c6",
            // Android 7+
            "3d7a1223019aa39d9ea0e3436ab7c0896bfb4fb679f4de5fe7c23f326c8f994a"
        ),
        targets = listOf(
            // Universal target: this add-on only hooks unobfuscated Morphe extension classes,
            // so it stays compatible with any YouTube version official Morphe supports.
            AppTarget(
                version = null,
                minSdk = 29,
                isExperimental = true
            ),
            AppTarget(
                version = "21.49.128",
                minSdk = 29,
                isExperimental = true
            ),
            AppTarget(
                version = "21.49.127",
                minSdk = 29,
                isExperimental = true
            ),
            AppTarget(
                version = "21.35.448",
                minSdk = 29
            )
        )
    )
}

package app.southstar21.patches.youtube.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_YOUTUBE = Compatibility(
        name = "YouTube",
        packageName = "com.google.android.youtube",
        // Morphe Patches only take the plain APK, and most people patch YouTube with both.
        apkFileType = ApkFileType.APK_REQUIRED,
        appIconColor = 0xFF0033,
        signatures = setOf(
            // Google's two keys for YouTube: the one Android 13 and newer check, and the older one.
            "5aad2bee6db95d17e05a08d7d1e64c10a1511879154483916b6ae6c7fd9cb0c6",
            "3d7a1223019aa39d9ea0e3436ab7c0896bfb4fb679f4de5fe7c23f326c8f994a",
        ),
        targets = listOf(
            // The newest version Morphe Patches call stable (from their 2.9). The bar's flags and its
            // room are found by their numbers and shapes, so no "any version" target.
            AppTarget(
                version = "21.40.166",
                minSdk = 29,
            ),
            // The stable version of Morphe Patches 2.8, which don't know 21.40.166 yet.
            AppTarget(
                version = "21.35.448",
                minSdk = 29,
            ),
        ),
    )
}

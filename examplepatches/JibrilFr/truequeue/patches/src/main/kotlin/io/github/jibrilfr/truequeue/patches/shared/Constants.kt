package io.github.jibrilfr.truequeue.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val COMPATIBILITY_YOUTUBE_MUSIC = Compatibility(
        name = "YouTube Music",
        packageName = "com.google.android.apps.youtube.music",
        apkFileType = ApkFileType.APK_REQUIRED,
        appIconColor = 0xFF0000,
        // The certificates Google signs the app with, so Morphe can refuse a modified one.
        signatures = setOf(
            // Android 13 and newer.
            "6a2f65ec694a6a632acdcb5080912a565f903d4b8d83f0eb8e44fbdf2660d8e1",
            // Older versions of Android.
            "a2a1ad7ba7f41dfca4514e2afeb90691719af6d0fdbed4b09bbf0ed897701ceb",
        ),
        targets = listOf(
            // The newest version that the official Morphe patches do not mark as experimental.
            AppTarget(version = "9.35.54", minSdk = 26),
        ),
    )
}

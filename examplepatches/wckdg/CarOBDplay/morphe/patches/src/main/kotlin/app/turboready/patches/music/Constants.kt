package app.turboready.patches.music

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    /** Extension class with the runtime code, see extensions/extension. */
    const val EXTENSION_CLASS = "Lapp/turboready/extension/TurboStatus;"

    // TurboReady data contract (copied from shared/contract/TurboStateContract.kt, keep in sync).
    const val TURBOREADY_PERMISSION = "com.turboready.permission.READ_STATE"
    const val TURBOREADY_AUTHORITY = "com.turboready.state"

    /**
     * Same app declaration as the Morphe YouTube Music patches, so Morphe Manager treats both
     * bundles as patches for the same app. The hook only uses android.media.session.MediaSession,
     * which is never obfuscated, so any version works (version = null).
     */
    val COMPATIBILITY_YOUTUBE_MUSIC = Compatibility(
        name = "YouTube Music",
        packageName = "com.google.android.apps.youtube.music",
        apkFileType = ApkFileType.APK_REQUIRED,
        appIconColor = 0xFF0000,
        signatures = setOf(
            // Android 13+
            "6a2f65ec694a6a632acdcb5080912a565f903d4b8d83f0eb8e44fbdf2660d8e1",
            // Android 7+
            "a2a1ad7ba7f41dfca4514e2afeb90691719af6d0fdbed4b09bbf0ed897701ceb"
        ),
        targets = listOf(
            AppTarget(version = null, minSdk = 28)
        )
    )
}

package app.spotifybyd.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Spotify for phones and tablets (com.spotify.music), as APKMirror's APKM (9.2) or APK (8.9), for the patches based on BYD Multi Patcher
 * (https://github.com/AR-D-R/BYD-Multi-Patcher). Rename it with "Package name" (or Morphe's own "Clone app") to
 * install it next to another Spotify, as BYD Multi Patcher does (com.spotify.musia).
 */
internal val COMPATIBILITY_SPOTIFY = Compatibility(
    name = "Spotify",
    packageName = "com.spotify.music",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x1DB954,
    signatures = setOf("6505b181933344f93893d586e399b94616183f04349cb572a9e81a3335e28ffd"),
    targets = listOf(
        AppTarget(version = "9.2.14.22", minSdk = 24),
        AppTarget(version = "8.9.76.538", minSdk = 24),
    ),
)

internal const val EXTENSION = "extensions/extension.mpe"

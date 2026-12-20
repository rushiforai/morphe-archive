package dev.filmcraft.patches.spotify

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

val SPOTIFY_COMPATIBILITY = Compatibility(
    name = "Spotify",
    packageName = "com.spotify.music",
    description = "Spotify Android (9.2.4.2644 universal / ARM64 build 148916300)",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1DB954,
    signatures = setOf("6505b181933344f93893d586e399b94616183f04349cb572a9e81a3335e28ffd"),
    targets = listOf(
        AppTarget(
            version = "9.2.4.2644",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 148916300),
            minSdk = 24,
            isExperimental = false,
            description = "Verified on Galaxy A35 and Android 15 emulator against Spotify 9.2.4.2644 (build 148916300) for SongCraft Mornye downloader. Other versions are untested.",
        ),
    ),
)

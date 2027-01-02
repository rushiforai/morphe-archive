package dev.ytmruskippper.patches

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.patch

/**
 * The fingerprints avoid obfuscated names, but NotificationTrack.java reads obfuscated members by
 * name, so a version is only listed here once it was checked.
 */
internal val youtubeMusic = Compatibility(
    packageName = "com.google.android.apps.youtube.music",
    name = "YouTube Music",
    targets = listOf(
        AppTarget(
            version = "9.40.51",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 94051240),
            minSdk = 26,
        )
    ),
)

private const val EXTENSION_PACKAGE = "Ldev/ytmruskippper/skipper"
internal const val PLAYBACK_PROBE = "$EXTENSION_PACKAGE/PlaybackProbe;"
internal const val TRACK_SKIPPER = "$EXTENSION_PACKAGE/TrackSkipper;"
internal const val SKIPPER_SETTINGS = "$EXTENSION_PACKAGE/SkipperSettings;"
internal const val CACHE_PREFILL = "$EXTENSION_PACKAGE/CachePrefill;"
internal const val ARTIST_FLAGS = "$EXTENSION_PACKAGE/ArtistFlags;"

/** Adds the extension code (extensions/skipper) to the app. */
internal val skipperExtension = patch {
    extendWith("extensions/skipper.mpe")
}

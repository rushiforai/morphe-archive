/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/MusicCaptionSpooferPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Now Playing Music Caption Spoofer & Custom Song Studio

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.ensureNotificationListenerService
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

private const val LOCKET_MEDIA_LISTENER_SERVICE_NAME =
    "app.zaxor.extension.locket.LocketMediaListenerService"
private val ALLOWED_MUSIC_PROVIDERS = setOf("spotify", "apple_music", "youtube_music")

/**
 * Intercepts Locket's native "Now Playing" button (`t5` on `NowPlayingButton.onPress`) and
 * rendered music pill (`t4` on `MusicInfo.onPress`) inside `MusicCaptionOverlayWritePath`,
 * bridging live to `LocketOverlayFallback` / `LocketLiveMusicReader` so YouTube Music, Spotify,
 * Apple Music, SoundCloud, Zing MP3 & custom spoofed tracks inject natively without restart, and
 * extends `isValidMusicUrl` to trust HTTPS YouTube Music and SoundCloud links.
 */
@Suppress("unused")
val musicCaptionSpooferPatch = patch(
    name = "Now Playing Music spoofer",
    description = "Auto-detects live Now Playing tracks from YouTube Music, Spotify, SoundCloud, Zing MP3 & more (with HD album art & 30s audio preview) plus instant custom song spoofing in Settings Studio. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(
        spoofFirebaseCertPatch,
        locketSettingsMenuPatch,
        unlockOverlaysPatch,
        fixWeatherLocationOverlaysPatch,
    )

    val musicSpoofProvider by stringOption(
        key = "musicSpoofProvider",
        default = "spotify",
        values = mapOf(
            "Spotify (Default)" to "spotify",
            "Apple Music" to "apple_music",
            "YouTube Music" to "youtube_music",
        ),
        title = "Spoofed music platform",
        description = "Default streaming service badge shown in spoofed Now Playing music cards.",
        required = false,
    ) { value -> value in ALLOWED_MUSIC_PROVIDERS }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MUSIC_CAPTION_SPOOFER)

        val resolvedProvider = (musicSpoofProvider ?: "spotify")
            .takeIf { it in ALLOWED_MUSIC_PROVIDERS } ?: "spotify"
        applyPatchDefaultInMainApplication(PatchOptionId.MUSIC_SPOOF_PROVIDER, resolvedProvider)

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml does not contain an <application> element.")
            application.ensureNotificationListenerService(
                serviceName = LOCKET_MEDIA_LISTENER_SERVICE_NAME,
                label = "Locket Live Now Playing",
            )
        }

        queueBundleMutations(
            "Now Playing Music spoofer",
            HermesMutation.SpoofMusicCaption(
                configKey = "musicCaptionData",
                payloadKey = "song_title",
            ),
        )
    }
}

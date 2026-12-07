// patches/src/main/kotlin/app/zaxor/patches/locket/camera/MusicCaptionSpooferPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Now Playing Music Caption Spoofer & Custom Song Studio

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

private val ALLOWED_MUSIC_PROVIDERS = setOf("spotify", "apple_music", "youtube_music")

/**
 * Intercepts Locket's native "Now Playing" button (`NowPlayingButton.onPress` inside
 * `MusicCaptionOverlayWritePath`) and injects any custom track JSON configured in the
 * interactive Music Spoofer Studio directly via Locket's real `setMusicCaptionData` closure.
 */
@Suppress("unused")
val musicCaptionSpooferPatch = patch(
    name = "Now Playing Music spoofer",
    description = "Spoofs Locket's native Now Playing caption card with any custom song title, artist, album art URL, and Spotify / Apple Music / YouTube Music badge (includes 8 one-tap hit presets in Settings Studio). [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, unlockOverlaysPatch)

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

        queueBundleMutations(
            "Now Playing Music spoofer",
            HermesMutation.SpoofMusicCaption(
                configKey = "musicCaptionData",
                payloadKey = "song_title",
            ),
        )
    }
}

// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/MusicCaptionSpooferPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Live Now Playing Auto-Sync (YT Music, Spotify, SoundCloud) & Custom Music Spoofer
//
// Upstream concept & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (MusicCaptionOverlayWritePath live Now Playing + MediaSession sync concept)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAPTIONS
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_MEDIA_LISTENER_SERVICE_NAME
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.ensureNotificationListenerService
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.installOverlayFallbackCallableHook
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

private val ALLOWED_MUSIC_PROVIDERS = setOf("spotify", "apple_music", "youtube_music")

/**
 * Attachment:
 * - `MusicCaptionOverlayWritePath` (`NowPlayingButton.onPress` + `MusicInfo.onPress`) and
 *   `isValidMusicUrl` (`PreviewSongSheet` allowlist) in HBC v96.
 * - `ReactNativeFirebaseFunctionsModule.httpsCallable` / `httpsCallableFromUrl` (idempotent
 *   `LocketOverlayFallback` bridge) and `LocketMediaListenerService` in `AndroidManifest.xml`.
 * Mechanism:
 * Tapping "Now Playing" or the rendered music pill invokes `LocketOverlayFallback` live (zero
 * restart): detects currently playing tracks from YouTube Music, ReVanced YT Music, Spotify,
 * SoundCloud, Apple Music, or standard Android players (enriched with HD album art & 30s audio
 * preview via iTunes Search API), or injects a custom spoofed track from Akira Patches Settings.
 * Constraint: Live toggleable in Akira Patches Settings with zero restart.
 */
@Suppress("unused")
val musicCaptionSpooferPatch = patch(
    name = "Now Playing Music spoofer",
    description = "Auto-detects live playing music from YouTube Music, ReVanced YT Music, Spotify, SoundCloud & Apple Music with HD cover art and 30s previews, or spoofs any custom song live with zero restart. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAPTIONS)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch, unlockOverlaysPatch)

    val autoSyncLiveMusic by booleanOption(
        key = "autoSyncLiveMusic",
        default = true,
        title = "Auto-sync live playing music",
        description = "Reads the active song from YouTube Music, ReVanced YT Music, Spotify, SoundCloud & Apple Music via non-root MediaSession before falling back to custom tracks.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val musicSpoofProvider by stringOption(
        key = "musicSpoofProvider",
        default = "spotify",
        values = mapOf(
            "Spotify (Default)" to "spotify",
            "Apple Music" to "apple_music",
            "YouTube Music" to "youtube_music",
        ),
        title = "Spoofed music platform",
        description = "Default streaming service badge shown in custom spoofed Now Playing music cards.",
        required = false,
    ) { value -> value == null || value in ALLOWED_MUSIC_PROVIDERS }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MUSIC_CAPTION_SPOOFER)

        val resolvedProvider = (musicSpoofProvider ?: "spotify")
            .takeIf { it in ALLOWED_MUSIC_PROVIDERS } ?: "spotify"
        applyPatchDefaultInMainApplication(PatchOptionId.MUSIC_AUTO_SYNC_LIVE, (autoSyncLiveMusic ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.MUSIC_SPOOF_PROVIDER, resolvedProvider)

        installOverlayFallbackCallableHook()

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml does not contain an <application> element.")
            application.ensureNotificationListenerService(
                serviceName = LOCKET_MEDIA_LISTENER_SERVICE_NAME,
                label = "Locket Now Playing Sync",
            )
        }

        queueBundleMutations(
            "Now Playing Music spoofer",
            HermesMutation.SpoofMusicCaption(),
        )
    }
}

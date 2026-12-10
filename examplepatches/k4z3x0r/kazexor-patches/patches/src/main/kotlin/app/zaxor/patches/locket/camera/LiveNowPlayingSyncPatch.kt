/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/LiveNowPlayingSyncPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Real-Time YouTube Music, ReVanced, Spotify & SoundCloud Now-Playing Sync

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_NOW_PLAYING_LISTENER_SERVICE_NAME
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.ensureNotificationListenerService
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Registers the standard Non-Root `LocketNowPlayingListenerService` (`NotificationListenerService` +
 * `MediaSessionManager.getActiveSessions`) in `AndroidManifest.xml` and wires live `CommandChannel`
 * `"song_title"` updates into Locket's native "Now Playing" decoration button (<1 ms response, zero
 * restart) for YouTube Music, ReVanced/RVX YT Music, Spotify, SoundCloud, Apple Music & Zing MP3
 * (resolves GitHub Issue #12).
 */
@Suppress("unused")
val liveNowPlayingSyncPatch = patch(
    name = "Live Now-Playing Auto-Sync (YT Music / Spotify)",
    description = "Automatically reads real playing songs from YouTube Music, ReVanced YT Music, Spotify, SoundCloud & Zing MP3 via non-root MediaSession/Broadcasts and populates Locket's Now Playing decoration live (<1 ms). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, musicCaptionSpooferPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.LIVE_NOW_PLAYING_SYNC)
        applyPatchDefaultInMainApplication(PatchOptionId.NOW_PLAYING_AUTO_SYNC, "true")
        applyPatchDefaultInMainApplication(PatchOptionId.NOW_PLAYING_SYNC_BADGE, "true")

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml does not contain an <application> element.")
            application.ensureNotificationListenerService(
                serviceName = LOCKET_NOW_PLAYING_LISTENER_SERVICE_NAME,
                label = "Locket Now Playing Sync",
            )
        }
    }
}

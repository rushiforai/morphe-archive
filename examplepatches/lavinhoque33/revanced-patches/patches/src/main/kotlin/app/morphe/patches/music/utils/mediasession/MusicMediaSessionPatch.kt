/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-02.
 */

package app.morphe.patches.music.utils.mediasession

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.music.utils.extension.Constants.UTILS_PATH
import app.morphe.patches.music.utils.extension.sharedExtensionPatch
import app.morphe.patches.music.utils.playservice.is_8_51_or_greater
import app.morphe.patches.music.utils.playservice.versionCheckPatch
import app.morphe.patches.shared.misc.media.MediaSessionSetMetadataFingerprint
import app.morphe.patches.shared.misc.media.hookMediaSessionReceiver

private const val EXTENSION_CLASS_DESCRIPTOR =
    "$UTILS_PATH/MusicMediaSession;"

/**
 * Tells the extension which media session YouTube Music publishes to, so that the miniplayer buttons,
 * Track crossfade and the audio/video switch skip through it and never through a media key, which Android
 * gives to whichever app last played audio.
 *
 * Older versions need no hook: the miniplayer buttons of 8.50 and older use the notification actions of
 * YouTube Music, and Track crossfade and the audio/video switch are not applied before 9.00.
 */
@Suppress("unused")
val musicMediaSessionPatch = bytecodePatch(
    description = "musicMediaSessionPatch"
) {
    dependsOn(
        sharedExtensionPatch,
        versionCheckPatch,
    )

    execute {
        if (!is_8_51_or_greater) {
            return@execute
        }

        MediaSessionSetMetadataFingerprint.hookMediaSessionReceiver(
            "$EXTENSION_CLASS_DESCRIPTOR->onMediaSessionMetadata(Landroid/media/session/MediaSession;)V"
        )
    }
}

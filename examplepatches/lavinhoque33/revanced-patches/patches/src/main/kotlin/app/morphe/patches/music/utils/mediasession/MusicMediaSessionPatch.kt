/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-02.
 */

package app.morphe.patches.music.utils.mediasession

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.music.utils.extension.Constants.UTILS_PATH
import app.morphe.patches.music.utils.extension.sharedExtensionPatch
import app.morphe.patches.music.utils.playservice.is_8_51_or_greater
import app.morphe.patches.music.utils.playservice.versionCheckPatch
import app.morphe.patches.shared.misc.media.MediaSessionSetMetadataFingerprint
import app.morphe.patches.shared.misc.media.hookMediaSessionReceiver
import app.morphe.util.Utils.printWarn
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val EXTENSION_CLASS_DESCRIPTOR =
    "$UTILS_PATH/MusicMediaSession;"

/**
 * Tells the extension which media session YouTube Music publishes to, so that the miniplayer buttons,
 * Track crossfade and the audio/video switch skip through it and never through a media key, which Android
 * gives to whichever app last played audio.
 *
 * Older versions use notification actions for skips. Only Ignore audio focus needs the session there.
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

        if (hasSessionReceiver()) hookMusicMediaSession()
        else printWarn("Music media session unavailable; skipping the session hook.")
    }
}

// The session is already captured on newer versions. Older versions need it only for Open in YouTube.
internal fun BytecodePatchContext.prepareMusicHandoff(): Boolean {
    if (!hasSessionReceiver()) {
        printWarn("Ignore audio focus: no Music session to pause during Open in YouTube; skipping.")
        return false
    }
    if (!is_8_51_or_greater) hookMusicMediaSession()
    return true
}

private fun BytecodePatchContext.hasSessionReceiver(): Boolean {
    MediaSessionSetMetadataFingerprint.clearMatch()
    val metadata = MediaSessionSetMetadataFingerprint.matchOrNull() ?: return false
    return metadata.instructionMatches.first().instruction is FiveRegisterInstruction
}

private fun BytecodePatchContext.hookMusicMediaSession() {
    MediaSessionSetMetadataFingerprint.hookMediaSessionReceiver(
        "$EXTENSION_CLASS_DESCRIPTOR->onMediaSessionMetadata(Landroid/media/session/MediaSession;)V"
    )
}

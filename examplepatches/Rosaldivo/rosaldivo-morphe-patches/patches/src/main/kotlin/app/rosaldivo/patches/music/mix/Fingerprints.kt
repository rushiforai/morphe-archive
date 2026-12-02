/*
 * Copyright 2026 Rosaldivo.
 * https://github.com/Rosaldivo/rosaldivo-morphe-patches
 *
 * Licensed under the GNU General Public License v3.0.
 */

package app.rosaldivo.patches.music.mix

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Puts the songs of a server reply in the queue. Method of the queue class, whose static initializer
 * holds its class path. Takes the reply's song list, a holder of the parsed songs (a list, an optional
 * autoplay command and the index of the current song) and a callback.
 */
internal object QueueLoadFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        name = "<clinit>",
        returnType = "V",
        parameters = listOf(),
        filters = listOf(
            string("com/google/android/apps/youtube/music/player/queue/MusicPlaybackQueue")
        )
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "L", "L"),
    filters = listOf(
        string("maybeUpdateCurrentPlaybackItem")
    )
)

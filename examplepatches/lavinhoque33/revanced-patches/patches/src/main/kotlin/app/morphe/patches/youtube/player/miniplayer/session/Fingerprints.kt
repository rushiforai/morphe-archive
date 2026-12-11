/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11.
 *
 * Ported from Morphe's "Continue watching on startup":
 * Copyright 2026 Morphe. https://github.com/MorpheApp/morphe-patches/pull/5436
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.youtube.player.miniplayer.session

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patches.youtube.video.playbackstart.PlaybackStartDescriptorToStringFingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/** Presence bit of the start paused field of the playback start descriptor proto. */
private const val START_PAUSED_PRESENCE_BIT = 0x4000L

/** Presence bit of the start position field of the playback start descriptor proto. */
private const val START_POSITION_PRESENCE_BIT = 0x200L

/** Starts the video paused. Used by the native startup miniplayer of YouTube Premium. */
internal object PlaybackStartDescriptorStartPausedFingerprint : Fingerprint(
    classFingerprint = PlaybackStartDescriptorToStringFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        literal(START_PAUSED_PRESENCE_BIT),
        fieldAccess(opcode = Opcode.IPUT_BOOLEAN, type = "Z")
    )
)

/** Sets the start position in milliseconds. */
internal object PlaybackStartDescriptorStartPositionFingerprint : Fingerprint(
    classFingerprint = PlaybackStartDescriptorToStringFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("J"),
    filters = listOf(
        literal(START_POSITION_PRESENCE_BIT),
        fieldAccess(opcode = Opcode.IPUT_WIDE, type = "J")
    )
)

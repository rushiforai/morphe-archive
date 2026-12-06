/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 *
 * The fingerprints were moved from the SponsorBlock patch (Copyright (C) 2026 anddea).
 */

package app.morphe.patches.youtube.utils.seekbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.OpcodesFilter
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * The shared timebar dispatches event 3 when scrubbing finishes. Calling this method routes
 * seeking through the active Shorts controller, including versions with preloaded players.
 */
internal val shortsSeekCompleteFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PROTECTED, AccessFlags.FINAL),
    parameters = listOf("J"),
    returnType = "V",
    filters = listOf(
        literal(3),
        methodCall(parameters = listOf("I", "J"), returnType = "V"),
    ),
)

internal val shortsIsScrubbingFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    returnType = "Z",
    filters = OpcodesFilter.opcodesToFilters(
        Opcode.IGET_OBJECT,
        Opcode.IGET_BOOLEAN,
        Opcode.RETURN,
    ),
)

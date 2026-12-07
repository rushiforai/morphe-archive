/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5645
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 * Modified by lavinhoque33, 2026-12-04
 */

package app.morphe.patches.youtube.shorts.incognito

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Requests new Shorts to replace the Shorts after the current Short (soft refresh).
 * The server sends the command to do so, and the literal is the server flag that enables it.
 * Not present in YouTube 20.05, which has no soft refresh.
 */
internal object ReelSoftRefreshFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        literal(45681255L),
    ),
)

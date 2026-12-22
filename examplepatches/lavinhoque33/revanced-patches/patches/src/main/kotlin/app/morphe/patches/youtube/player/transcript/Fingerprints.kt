/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6567
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.player.transcript

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patches.youtube.player.seekbar.SeekbarFingerprint

/**
 * Sets the bounds of the bar from the bounds of the seekbar view.
 */
internal object SeekbarOnLayoutFingerprint : Fingerprint(
    classFingerprint = SeekbarFingerprint,
    name = "onLayout",
    returnType = "V",
    parameters = listOf("Z", "I", "I", "I", "I"),
    filters = listOf(
        methodCall(smali = "Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V")
    )
)

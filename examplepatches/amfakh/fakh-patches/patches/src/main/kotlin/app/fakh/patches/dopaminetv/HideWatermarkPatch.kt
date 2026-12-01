/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.dopaminetv

import app.fakh.patches.dopaminetv.shared.Constants.COMPATIBILITY_DOPAMINETV
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

/**
 * `WatermarkDtv-*` is a standalone Compose function that draws the translucent `"DTV"` text overlay
 * in the bottom-left corner of the video player. Returning before `startRestartGroup` skips the
 * overlay while leaving the caller's Compose slot table balanced.
 */
private val watermarkFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf("DTV"),
    custom = { method, _ -> method.name.startsWith("WatermarkDtv") },
)

@Suppress("unused")
val hideWatermarkPatch = patch(
    name = "Hide watermark",
    description = "Removes the DTV watermark shown in the bottom-left corner during playback.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DOPAMINETV)
    category("Feature")

    execute {
        watermarkFingerprint.method.addInstruction(0, "return-void")
    }
}

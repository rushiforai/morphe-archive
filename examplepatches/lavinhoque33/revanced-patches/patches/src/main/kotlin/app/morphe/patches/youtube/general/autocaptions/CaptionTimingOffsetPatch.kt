/*
 * Copyright 2026 lavinhoque33.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Written by lavinhoque33, 2026-12-11
 */

package app.morphe.patches.youtube.general.autocaptions

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.Utils.printWarn

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/CaptionTimingPatch;"

internal val captionTimingOffsetPatch = bytecodePatch(
    description = "Shifts when caption cues are shown by a number of milliseconds.",
) {
    execute {
        val constructor = CaptionScheduledCueConstructorFingerprint.matchOrNull()?.method
            ?: return@execute printWarn("Caption timing offset is not supported in this version.")

        // The cue constructor takes the start (p1, p2) and the end (p3, p4) of the cue.
        // Every caption cue of the player is scheduled with the shifted times, with stable blocks too.
        constructor.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p2 }, $EXTENSION_CLASS->shiftStart(J)J
                move-result-wide p1
                invoke-static/range { p3 .. p4 }, $EXTENSION_CLASS->shiftEnd(J)J
                move-result-wide p3
            """
        )
    }
}

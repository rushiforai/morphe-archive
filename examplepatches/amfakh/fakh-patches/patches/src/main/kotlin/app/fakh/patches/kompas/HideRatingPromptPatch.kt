/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.kompas

import app.fakh.patches.kompas.shared.Constants.COMPATIBILITY_KOMPAS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/** The lifecycle callback that opens the rating sheet unless the preference says the app is already rated. */
private object RatingCheckFingerprint : Fingerprint(
    name = "onActivityResumed",
    returnType = "V",
    filters = listOf(string("googlePlayisRated")),
)

@Suppress("unused")
val hideRatingPromptPatch = patch(
    name = "Hide rating prompt",
    description = "Removes the \"Beri rating aplikasi Kompas.com\" sheet that asks to rate the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_KOMPAS)
    category("Feature")

    execute {
        val method = RatingCheckFingerprint.method
        val key = RatingCheckFingerprint.instructionMatches.first().index
        val result = method.instructions.withIndex().first { (index, instruction) ->
            index > key && instruction.opcode == Opcode.MOVE_RESULT
        }
        // Read the app as already rated.
        val register = (result.value as OneRegisterInstruction).registerA
        method.addInstructions(result.index + 1, "const/16 v$register, 0x1")
    }
}

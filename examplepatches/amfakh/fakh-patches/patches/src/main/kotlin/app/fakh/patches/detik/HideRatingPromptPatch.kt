/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.detik

import app.fakh.patches.detik.shared.Constants.COMPATIBILITY_DETIK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * The news list's resume step, which opens the rating sheet once enough articles were read. The splash screen also
 * names the first rule, but only this method reads the time of the last rating.
 */
private object RatingCheckFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("RULES_RATING_READ_COUNT"), string("RATING_TIME_COUNT")),
)

@Suppress("unused")
val hideRatingPromptPatch = patch(
    name = "Hide rating prompt",
    description = "Removes the \"Suka membaca detikcom?\" sheet that asks to rate the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DETIK)
    category("Feature")

    execute {
        val method = RatingCheckFingerprint.method
        val rule = RatingCheckFingerprint.instructionMatches.first().index
        val result = method.instructions.withIndex().first { (index, instruction) ->
            index > rule && instruction.opcode == Opcode.MOVE_RESULT
        }
        // Require more read articles than the counter can reach.
        val register = (result.value as OneRegisterInstruction).registerA
        method.addInstructions(result.index + 1, "const v$register, 0x7fffffff")
    }
}

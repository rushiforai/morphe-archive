/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.fixes

import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val fixSavedPostSortPatch = patch(
    name = "Fix saved post sort",
    description = "Corrects how Sync reads saved default and per-feed post sorts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        SavedPostSortFingerprint.method.apply {
            val rising = indexOfFirstInstructionOrThrow { getReference<StringReference>()?.string == "sort=Rising" }
            val pair = indexOfFirstInstructionOrThrow {
                getReference<MethodReference>()?.let { it.definingClass == "Landroid/util/Pair;" && it.name == "create" } == true
            }
            val access = getInstruction<FiveRegisterInstruction>(pair).registerC

            // Use the picker's (Rising, null) pair instead of treating Rising as a modifier of New.
            replaceInstruction(rising, "const-string v$access, \"Rising\"")
        }
    }
}

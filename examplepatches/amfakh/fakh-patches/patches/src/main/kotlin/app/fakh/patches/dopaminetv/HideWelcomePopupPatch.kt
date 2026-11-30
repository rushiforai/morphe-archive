/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.dopaminetv

import app.fakh.patches.dopaminetv.shared.Constants.COMPATIBILITY_DOPAMINETV
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * `PlaylistUiState` (R8-obfuscated, located through its Kotlin `toString()` label) holds a
 * `showWelcomePopup` boolean that the ViewModel resets to `true` on every launch. Dropping the
 * constructor write to that field leaves it at Java's default `false`, so the welcome/donation
 * dialog never appears.
 */
private const val WELCOME_POPUP_LABEL = ", showWelcomePopup="

@Suppress("unused")
val hideWelcomePopupPatch = patch(
    name = "Hide welcome popup",
    description = "Removes the welcome and donation popup shown on startup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DOPAMINETV)
    category("Feature")

    execute {
        val stateClassDef = classDefByStrings(WELCOME_POPUP_LABEL).singleOrNull()
            ?: throw PatchException("DopamineTV: PlaylistUiState class not found.")
        val stateClass = mutableClassDefBy(stateClassDef)

        val toStringMethod = stateClass.methods.firstOrNull { it.name == "toString" }
            ?: throw PatchException("DopamineTV: PlaylistUiState.toString() not found.")
        val toStringInsns = toStringMethod.implementation!!.instructions.toList()
        val labelIdx = toStringInsns.indexOfFirst { inst ->
            ((inst as? ReferenceInstruction)?.reference as? StringReference)?.string == WELCOME_POPUP_LABEL
        }
        if (labelIdx < 0) {
            throw PatchException("DopamineTV: showWelcomePopup label not found in toString().")
        }

        val fieldName = (labelIdx + 1..minOf(labelIdx + 6, toStringInsns.lastIndex))
            .mapNotNull { i ->
                val inst = toStringInsns[i]
                if (inst.opcode != Opcode.IGET_BOOLEAN) return@mapNotNull null
                val ref = (inst as ReferenceInstruction).reference as? FieldReference ?: return@mapNotNull null
                if (ref.definingClass == stateClass.type && ref.type == "Z") ref.name else null
            }
            .firstOrNull()
            ?: throw PatchException("DopamineTV: showWelcomePopup field not found after label in toString().")

        var patched = 0
        for (ctor in stateClass.methods.filter { it.name == "<init>" }) {
            val insns = ctor.implementation?.instructions?.toList() ?: continue
            insns.forEachIndexed { idx, inst ->
                if (inst.opcode != Opcode.IPUT_BOOLEAN) return@forEachIndexed
                val ref = (inst as ReferenceInstruction).reference as? FieldReference ?: return@forEachIndexed
                if (ref.definingClass == stateClass.type && ref.name == fieldName) {
                    ctor.replaceInstruction(idx, "nop")
                    patched++
                }
            }
        }
        if (patched == 0) {
            throw PatchException("DopamineTV: no write to $fieldName found in PlaylistUiState constructors.")
        }
    }
}

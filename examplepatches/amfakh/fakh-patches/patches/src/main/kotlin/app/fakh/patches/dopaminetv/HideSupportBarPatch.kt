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
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * The portrait `PlayerScreen` renders a divider followed by a `Row` containing two buttons
 * (`💬 Komunitas` and `☕ Traktir`, the latter styled with `0xffe11d48L`). Nopping the divider and
 * both `Button` calls while zeroing the `Row`'s `2.dp` vertical padding collapses the footer to
 * `0dp` without disturbing Compose's group table or register flow.
 */
private const val TRAKTIR_BUTTON_COLOR = 0xFFE11D48L
private const val ROW_PADDING_2DP_BITS = 0x40000000L

@Suppress("unused")
val hideSupportBarPatch = patch(
    name = "Hide community and donation bar",
    description = "Removes the Komunitas and Traktir buttons at the bottom of the player screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DOPAMINETV)
    category("Feature")

    execute {
        val playerClassDef = classDefByStrings("☕ Traktir").singleOrNull()
            ?: throw PatchException("DopamineTV: PlayerScreen host class not found.")
        val playerClass = mutableClassDefBy(playerClassDef)
        val playerScreen = playerClass.methods.firstOrNull { it.name == "PlayerScreen" }
            ?: throw PatchException("DopamineTV: PlayerScreen method not found.")
        val insns = playerScreen.implementation!!.instructions.toList()

        fun isMethod(idx: Int, namePrefix: String): Boolean {
            val inst = insns.getOrNull(idx) ?: return false
            if (inst.opcode != Opcode.INVOKE_STATIC && inst.opcode != Opcode.INVOKE_STATIC_RANGE) return false
            val ref = (inst as ReferenceInstruction).reference as? MethodReference ?: return false
            return ref.name.startsWith(namePrefix)
        }

        val traktirColorIdx = insns.indexOfFirst { inst ->
            inst.opcode == Opcode.CONST_WIDE && (inst as WideLiteralInstruction).wideLiteral == TRAKTIR_BUTTON_COLOR
        }
        if (traktirColorIdx < 0) {
            throw PatchException("DopamineTV: Traktir button color not found in PlayerScreen.")
        }

        val komunitasButtonIdx = (traktirColorIdx - 1 downTo maxOf(0, traktirColorIdx - 25))
            .firstOrNull { isMethod(it, "Button") }
            ?: throw PatchException("DopamineTV: Komunitas Button call not found before Traktir button.")

        val traktirButtonIdx = (traktirColorIdx + 1..minOf(insns.lastIndex, traktirColorIdx + 40))
            .firstOrNull { isMethod(it, "Button") }
            ?: throw PatchException("DopamineTV: Traktir Button call not found after Traktir color.")

        val dividerIdx = (komunitasButtonIdx - 1 downTo maxOf(0, komunitasButtonIdx - 140))
            .firstOrNull { isMethod(it, "HorizontalDivider") }
            ?: throw PatchException("DopamineTV: HorizontalDivider not found above Komunitas/Traktir row.")

        val paddingIdx = (dividerIdx + 1..minOf(komunitasButtonIdx - 1, dividerIdx + 15))
            .firstOrNull { idx ->
                val inst = insns[idx]
                inst.opcode == Opcode.CONST_HIGH16 && (inst as WideLiteralInstruction).wideLiteral == ROW_PADDING_2DP_BITS
            }
            ?: throw PatchException("DopamineTV: 2.dp Row padding not found after HorizontalDivider.")

        val paddingReg = (insns[paddingIdx] as OneRegisterInstruction).registerA
        playerScreen.replaceInstruction(dividerIdx, "nop")
        playerScreen.replaceInstruction(paddingIdx, "const/high16 v$paddingReg, 0x0")
        playerScreen.replaceInstruction(komunitasButtonIdx, "nop")
        playerScreen.replaceInstruction(traktirButtonIdx, "nop")
    }
}

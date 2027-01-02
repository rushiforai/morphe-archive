/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.muslimpro

import app.fakh.patches.muslimpro.shared.Constants.COMPATIBILITY_MUSLIMPRO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The invite section of the profile screen. */
private object ProfileReferralFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.bitsmedia.android.profile.viewholder.ProfileHeaderReferralSection (ProfileReferralViewHolder.kt:68)"),
)

/** The profile options content includes a separate Invite friends row. */
private const val STRING_INVITE_FRIENDS = 0x7f150669

private object ProfileOptionsContentFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("com.bitsmedia.android.profile.viewholder.ProfileOptionsSection.<anonymous> (ProfileOptionViewHolder.kt:106)"),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            (it as? NarrowLiteralInstruction)?.narrowLiteral == STRING_INVITE_FRIENDS
        } == true
    },
)

@Suppress("unused")
val hideGuestPassPatch = patch(
    name = "Hide Guest Pass",
    description = "Removes the invite section and row in the profile.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MUSLIMPRO)
    category("Feature")

    execute {
        ProfileReferralFingerprint.method.addInstructions(0, "return-void")

        val options = ProfileOptionsContentFingerprint.method
        val instructions = options.implementation!!.instructions.toList()
        val label = instructions.indexOfFirst {
            (it as? NarrowLiteralInstruction)?.narrowLiteral == STRING_INVITE_FRIENDS
        }
        val row = (label + 1 until instructions.size).firstOrNull {
            ((instructions[it] as? ReferenceInstruction)?.reference as? MethodReference).let { call ->
                call?.returnType == "V" && call.parameterTypes == listOf(
                    "I", "Ljava/lang/String;", "Ljava/lang/String;", "Z", "Z",
                    "Lkotlin/jvm/functions/Function0;", "Landroidx/compose/runtime/Composer;", "I", "I",
                )
            }
        } ?: throw PatchException("Muslim Pro: Invite friends row not found.")
        options.replaceInstruction(row, "nop")
    }
}

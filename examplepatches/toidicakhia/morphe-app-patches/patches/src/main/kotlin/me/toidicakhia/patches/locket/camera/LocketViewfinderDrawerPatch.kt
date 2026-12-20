/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Collapsible bottom-right viewfinder tool drawer.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import me.toidicakhia.patches.locket.LocketCameraLayoutFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainActivityOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.locketCameraControlsPatch
import me.toidicakhia.patches.locket.locketSettingsInitPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val VIEWFINDER_DRAWER =
    "Lme/toidicakhia/extension/locket/camera/LocketViewfinderDrawer;"
private const val CONTROLS_GROUP_KEY = 0xf5213d67.toInt()
private const val COMPOSER_START_GROUP = "Lso6;->h0(I)V"
private const val COMPOSER_END_GROUP = "Lso6;->r(Z)V"
private const val MODE_SELECTOR_CALL = "Lsfa;->c("

@Suppress("unused")
val locketViewfinderDrawerPatch = bytecodePatch(
    name = "Viewfinder tool drawer",
    description = "Adds a collapsible bottom-right camera viewfinder tool drawer " +
            "(Grid, Timer, Mic, Drafts) rendered natively in Jetpack Compose.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketSettingsInitPatch, locketCameraControlsPatch, locketCameraZoomClampPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(
            1,
            "invoke-static {}, $SETTINGS->markViewfinderDrawerPatchApplied()V"
        )

        val onCreate = LocketMainActivityOnCreateFingerprint.matchSingle().method
        val returnIndex = onCreate.implementation!!.instructions
            .indexOfLast { it.opcode == Opcode.RETURN_VOID }
        onCreate.addInstruction(
            returnIndex,
            // Range form: p0 is v16 in MainActivity.onCreate (.locals 16) in Locket 2.5.2.
            "invoke-static/range {p0 .. p0}, $VIEWFINDER_DRAWER->install(Landroid/app/Activity;)V"
        )

        // Hook Lhk2.a structurally inside the clipped viewfinder controls group (0xf5213d67):
        //   0xf5213d67 Lso6;->h0(I)V -> Lsfa;->b(...) -> matching closing Lso6;->r(Z)V.
        // Patch-order independent with LocketCompactCameraPreviewPatch and sibling hooks in Lhk2.a.
        val layoutMethod = LocketCameraLayoutFingerprint.matchSingle().method
        val insns = layoutMethod.instructions.toList()

        fun isComposerEndGroup(insn: Instruction): Boolean =
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    (insn as? ReferenceInstruction)?.reference?.toString() == COMPOSER_END_GROUP

        fun isGoto(opcode: Opcode): Boolean =
            opcode == Opcode.GOTO || opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32

        val controlsGroupMatches = insns.indices.filter { idx ->
            val insn = insns[idx]
            (insn as? NarrowLiteralInstruction)?.narrowLiteral == CONTROLS_GROUP_KEY &&
                    (idx + 1..minOf(insns.lastIndex, idx + 2)).any { nextIdx ->
                        val next = insns[nextIdx]
                        next.opcode == Opcode.INVOKE_VIRTUAL &&
                                (next as? ReferenceInstruction)?.reference?.toString() == COMPOSER_START_GROUP
                    }
        }
        if (controlsGroupMatches.size != 1) {
            throw PatchException(
                "Expected one 0xf5213d67 controls group start in Lhk2.a, found ${controlsGroupMatches.size}."
            )
        }
        val controlsGroupStart = controlsGroupMatches.single()

        val dh8Matches = (controlsGroupStart + 1..insns.lastIndex).filter { idx ->
            val insn = insns[idx]
            (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    (insn as? ReferenceInstruction)?.reference?.toString()?.contains(MODE_SELECTOR_CALL) == true
        }
        if (dh8Matches.size != 1) {
            throw PatchException(
                "Expected one Lsfa;->b call after 0xf5213d67 in Lhk2.a, found ${dh8Matches.size}."
            )
        }
        val dh8Index = dh8Matches.single()

        val closeEndLimit = minOf(insns.lastIndex - 2, dh8Index + 80)
        val closeMatches = (dh8Index + 1..closeEndLimit).filter { idx ->
            isComposerEndGroup(insns[idx]) &&
                    isComposerEndGroup(insns[idx + 1]) &&
                    isGoto(insns[idx + 2].opcode)
        }
        if (closeMatches.size != 1) {
            throw PatchException(
                "Expected one controls-group closing Lso6;->r(Z)V after Lsfa;->c in Lxk2.a, found ${closeMatches.size}."
            )
        }
        val closeControlsIndex = closeMatches.single()
        val closeInvoke = insns[closeControlsIndex] as? FiveRegisterInstruction
            ?: throw PatchException("Unexpected Lso6;->r(Z)V instruction format in Lhk2.a.")
        val composerReg = closeInvoke.registerC
        val endFlagReg = closeInvoke.registerD

        val lastCaptureUiReadIndex = (controlsGroupStart + 1 until closeControlsIndex).lastOrNull { idx ->
            val insn = insns[idx]
            (insn.opcode == Opcode.IGET_BOOLEAN || insn.opcode == Opcode.IGET_OBJECT) &&
                    (insn as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lwm2;->") == true
        } ?: throw PatchException("Could not locate live Lhm2 register inside 0xf5213d67 controls group in Lhk2.a.")

        val captureUiReg = (insns[lastCaptureUiReadIndex] as TwoRegisterInstruction).registerB
        val captureUiClobbered = (lastCaptureUiReadIndex + 1 until closeControlsIndex).any { idx ->
            val insn = insns[idx]
            insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == captureUiReg
        }
        if (captureUiClobbered) {
            throw PatchException(
                "Lhm2 register v$captureUiReg was overwritten before controls-group closing Lso6;->r(Z)V in Lhk2.a."
            )
        }
        if (composerReg !in 0..15 || captureUiReg !in 0..15 || endFlagReg !in 0..15) {
            throw PatchException(
                "Expected 4-bit live registers in Lhk2.a (composer=v$composerReg, captureUi=v$captureUiReg, endFlag=v$endFlagReg)."
            )
        }

        // Preserve incoming branch labels targeting closeControlsIndex (e.g. goto from Lne7;->n
        // branch closing Lso6;->r(Z)V) by replacing closeControlsIndex with our zero-scratch
        // composeDrawer(composer, captureUi) call and re-emitting the original Lso6;->r(Z)V right after.
        layoutMethod.replaceInstruction(
            closeControlsIndex,
            "invoke-static {v$composerReg, v$captureUiReg}, $VIEWFINDER_DRAWER->composeDrawer(Ljava/lang/Object;Ljava/lang/Object;)V"
        )
        layoutMethod.addInstruction(
            closeControlsIndex + 1,
            "invoke-virtual {v$composerReg, v$endFlagReg}, $COMPOSER_END_GROUP"
        )
    }
}

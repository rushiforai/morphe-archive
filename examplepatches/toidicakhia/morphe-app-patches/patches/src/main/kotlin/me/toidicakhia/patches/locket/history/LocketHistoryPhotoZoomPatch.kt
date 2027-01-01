/*
 * Copyright (C) 2026 toidicakhia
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
package me.toidicakhia.patches.locket.history

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketHistoryCardLayoutFingerprint
import me.toidicakhia.patches.locket.LocketHistoryZoomLayerFingerprint
import me.toidicakhia.patches.locket.LocketHistoryZoomResetFingerprint
import me.toidicakhia.patches.locket.LocketHistoryZoomTransformFingerprint
import me.toidicakhia.patches.locket.extractArgRegister
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val HISTORY_ZOOM = "Lme/toidicakhia/extension/locket/history/LocketHistoryZoom;"

@Suppress("unused")
val locketHistoryPhotoZoomPatch = patch(
    name = "History photo pan & zoom",
    description = "Allows panning around zoomed photos in History instead of locking zoom to the center.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.HISTORY)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Bind zoomState (Lsea) to animatedZoom (Lb60) in Lgl7;->c.
        val cardMethod = LocketHistoryCardLayoutFingerprint.matchSingle().method
        val cardBody = cardMethod.instructions.toList()
        val xh6InitIndex = cardBody.indices.singleOrNull {
            (cardBody[it] as? ReferenceInstruction)?.reference?.toString() ==
                "Lxh6;-><init>(Lsea;Lsea;B)V"
        } ?: throw PatchException("Could not locate Lxh6;-><init> in History card layout.")
        val zoomStateReg = extractArgRegister(cardBody[xh6InitIndex], 1, "Lxh6;-><init>")
        val photoZoomStrIndex = cardBody.indices.singleOrNull {
            (cardBody[it] as? ReferenceInstruction)?.reference?.toString() == "photo zoom"
        } ?: throw PatchException("Could not locate \"photo zoom\" in History card layout.")
        val animateCallIndex = (photoZoomStrIndex until cardBody.size).firstOrNull {
            (cardBody[it] as? ReferenceInstruction)?.reference?.toString() ==
                "Ld60;->b(FLj70;FLjava/lang/String;Lkotlin/jvm/functions/Function1;Lso6;II)Lb60;"
        } ?: throw PatchException("Could not locate photo zoom animation call in History card layout.")
        val moveResult = cardBody.getOrNull(animateCallIndex + 1)
        if (moveResult?.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Expected move-result-object after photo zoom animation call.")
        }
        val animatedZoomReg = (moveResult as OneRegisterInstruction).registerA
        if (zoomStateReg > 15 || animatedZoomReg > 15) {
            throw PatchException("History zoom state registers exceed 4-bit invoke-static range.")
        }
        cardMethod.addInstruction(
            animateCallIndex + 2,
            "invoke-static {v$zoomStateReg, v$animatedZoomReg}, $HISTORY_ZOOM->bind(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        // 2. Capture pan + zoom + rotation in Lxh6;->a.
        val transformMethod = LocketHistoryZoomTransformFingerprint.matchSingle().method
        val transformBody = transformMethod.instructions.toList()
        val panCastIndex = transformBody.indices.singleOrNull {
            val insn = transformBody[it]
            insn.opcode == Opcode.CHECK_CAST &&
                (insn as? ReferenceInstruction)?.reference?.toString() == "Lasa;"
        } ?: throw PatchException("Could not locate pan check-cast Lasa; in Lxh6;->a.")
        val panReg = (transformBody[panCastIndex] as OneRegisterInstruction).registerA
        val zoomFieldIndex = transformBody.indices.singleOrNull {
            val insn = transformBody[it]
            insn.opcode == Opcode.IGET_OBJECT &&
                (insn as? ReferenceInstruction)?.reference?.toString() == "Lxh6;->b:Lsea;"
        } ?: throw PatchException("Could not locate Lxh6;->b:Lsea; load in Lxh6;->a.")
        val rotFieldIndex = transformBody.indices.singleOrNull {
            val insn = transformBody[it]
            insn.opcode == Opcode.IGET_OBJECT &&
                (insn as? ReferenceInstruction)?.reference?.toString() == "Lxh6;->c:Lsea;"
        } ?: throw PatchException("Could not locate Lxh6;->c:Lsea; load in Lxh6;->a.")
        val zoomReg = (transformBody[zoomFieldIndex] as TwoRegisterInstruction).registerA
        val rotReg = (transformBody[rotFieldIndex] as TwoRegisterInstruction).registerA
        val zoomChangeMove = (panCastIndex - 1 downTo 0).firstOrNull {
            transformBody[it].opcode == Opcode.MOVE_RESULT
        } ?: throw PatchException("Could not locate zoomChange move-result before Lasa; cast in Lxh6;->a.")
        val zoomChangeReg = (transformBody[zoomChangeMove] as OneRegisterInstruction).registerA
        if (zoomReg > 15 || rotReg > 15 || panReg > 15 || zoomChangeReg > 15) {
            throw PatchException("Lxh6;->a registers exceed 4-bit invoke-static range.")
        }
        transformMethod.addInstruction(
            panCastIndex + 1,
            "invoke-static {v$zoomReg, v$rotReg, v$panReg, v$zoomChangeReg}, " +
                "$HISTORY_ZOOM->onTransform(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;F)V",
        )

        // 3. Reset pan smoothly when zoom gesture ends in Ljd7;->invokeSuspend.
        val resetMethod = LocketHistoryZoomResetFingerprint.matchSingle().method
        val resetBody = resetMethod.instructions.toList()
        val transformActiveIndex = resetBody.indices.singleOrNull {
            (resetBody[it] as? ReferenceInstruction)?.reference?.toString() == "Lc64;->a()Z"
        } ?: throw PatchException("Could not locate Lc64;->a()Z in Ljd7;->invokeSuspend.")
        val resetSetValueIndex = (transformActiveIndex until resetBody.size).firstOrNull {
            (resetBody[it] as? ReferenceInstruction)?.reference?.toString() ==
                "Lsea;->setValue(Ljava/lang/Object;)V"
        } ?: throw PatchException("Could not locate zoomState setValue reset in Ljd7;->invokeSuspend.")
        val resetZoomReg = extractArgRegister(resetBody[resetSetValueIndex], 0, "Lsea;->setValue")
        resetMethod.addInstruction(
            resetSetValueIndex + 1,
            "invoke-static/range {v$resetZoomReg .. v$resetZoomReg}, $HISTORY_ZOOM->onRelease(Ljava/lang/Object;)V",
        )

        // 4. Apply translationX / translationY inside Ls67;->invoke graphicsLayer block.
        val layerMethod = LocketHistoryZoomLayerFingerprint.matchSingle().method
        val layerBody = layerMethod.instructions.toList()
        val rotZIndex = layerBody.indices.singleOrNull {
            (layerBody[it] as? ReferenceInstruction)?.reference?.toString() == "Lk4d;->o(F)V"
        } ?: throw PatchException("Could not locate Lk4d;->o(F)V in Ls67;->invoke.")
        val scaleXIndex = (rotZIndex - 1 downTo 0).firstOrNull {
            (layerBody[it] as? ReferenceInstruction)?.reference?.toString() == "Lk4d;->r(F)V"
        } ?: throw PatchException("Could not locate Lk4d;->r(F)V before Lk4d;->o(F)V in Ls67;->invoke.")
        val animZoomFieldIndex = layerBody.indices.singleOrNull {
            val insn = layerBody[it]
            insn.opcode == Opcode.IGET_OBJECT &&
                (insn as? ReferenceInstruction)?.reference?.toString() == "Ls67;->b:Lb60;"
        } ?: throw PatchException("Could not locate Ls67;->b:Lb60; load in Ls67;->invoke.")
        val scopeReg = extractArgRegister(layerBody[scaleXIndex], 0, "Lk4d;->r")
        val layerZoomReg = extractArgRegister(layerBody[scaleXIndex], 1, "Lk4d;->r")
        val layerAnimZoomReg = (layerBody[animZoomFieldIndex] as TwoRegisterInstruction).registerA
        if (layerAnimZoomReg > 15 || scopeReg > 15 || layerZoomReg > 15) {
            throw PatchException("Ls67;->invoke registers exceed 4-bit invoke-static range.")
        }
        layerMethod.addInstruction(
            scaleXIndex + 1,
            "invoke-static {v$layerAnimZoomReg, v$scopeReg, v$layerZoomReg}, " +
                "$HISTORY_ZOOM->applyToLayer(Ljava/lang/Object;Ljava/lang/Object;F)V",
        )
    }
}

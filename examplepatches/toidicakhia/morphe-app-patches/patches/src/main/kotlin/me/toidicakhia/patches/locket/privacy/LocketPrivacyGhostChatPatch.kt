/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
// Ghost mode for chat.

package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketChatMarkAsReadAutoFingerprint
import me.toidicakhia.patches.locket.LocketChatViewModelClearedFingerprint
import me.toidicakhia.patches.locket.LocketChatViewModelInitFingerprint
import me.toidicakhia.patches.locket.LocketGroupMarkAsReadFingerprint
import me.toidicakhia.patches.locket.LocketMainActivityOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.history.writesRegister
import me.toidicakhia.patches.locket.lastReturnVoidIndex
import me.toidicakhia.patches.locket.locketCameraControlsPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val GHOST_MODE = "Lme/toidicakhia/extension/locket/privacy/LocketGhostMode;"

@Suppress("unused")
val locketPrivacyGhostChatPatch = bytecodePatch(
    name = "Ghost mode for chat",
    description = "Stops Locket from telling the other person that you read their chat " +
        "messages, with a live manual Mark-as-Read eye button in the Chat header. " +
        "Off by default; enable it in Locket Extra. Takes effect immediately.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketCameraControlsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 🐉 privacy-ghost-chat-b11c7f
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markGhostChatPatchApplied()V")
        }

        // Install the floating Chat header Mark-as-Read eye button in MainActivity.onCreate.
        // MainActivity.onCreate has .locals 16 (p0=v16), so range-form invoke is required.
        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            val retIdx = lastReturnVoidIndex(this, "MainActivity.onCreate")
            addInstruction(retIdx, "invoke-static/range {p0 .. p0}, $GHOST_MODE->install(Landroid/app/Activity;)V")
        }

        // Capture active Ld87 ChatViewModel on construction and clear it on ViewModel.onCleared (Ld87.d).
        val chatInit = LocketChatViewModelInitFingerprint.matchSingle().method
        val chatInitRet = lastReturnVoidIndex(chatInit, "Ld87.<init>")
        chatInit.addInstruction(chatInitRet,
            "invoke-static/range {p0 .. p0}, $GHOST_MODE->captureActiveChat(Ljava/lang/Object;)V")

        val chatCleared = LocketChatViewModelClearedFingerprint.matchSingle().method
        chatCleared.addInstruction(0,
            "invoke-static/range {p0 .. p0}, $GHOST_MODE->clearActiveChat(Ljava/lang/Object;)V")

        // Capture active Ld87 + latest message timestamp inside Lug0.invokeSuspend (tag 3)
        // right before Llz3.W(Ljmg;) -> Ly77.<init>(Ld87;JLem3;B)V.
        val autoReadMethod = LocketChatMarkAsReadAutoFingerprint.matchSingle().method
        val autoBody = autoReadMethod.instructions.toList()
        val lm77InitIdx = autoBody.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_DIRECT_RANGE &&
                (insn as? ReferenceInstruction)?.reference?.toString() == "Ly77;-><init>(Ld87;JLem3;B)V"
        }
        if (lm77InitIdx < 0) {
            throw PatchException("Could not locate Ly77.<init> in Lug0.invokeSuspend.")
        }
        val lm77Range = autoBody[lm77InitIdx] as RegisterRangeInstruction
        if (lm77Range.registerCount < 4) {
            throw PatchException(
                "Expected at least 4 range registers for Ly77.<init> in Lug0.invokeSuspend, found ${lm77Range.registerCount}.",
            )
        }
        val vmReg = lm77Range.startRegister + 1
        val tsLoReg = vmReg + 1
        val tsHiReg = vmReg + 2

        val scopeIdx = (lm77InitIdx - 1 downTo 0).firstOrNull { idx ->
            autoBody[idx].opcode == Opcode.INVOKE_STATIC &&
                (autoBody[idx] as? ReferenceInstruction)?.reference?.toString() == "Llz3;->W(Ljmg;)La23;"
        } ?: throw PatchException("Could not locate Llz3.W(Ljmg;) before Ly77.<init> in Lug0.invokeSuspend.")
        val scopeVmReg = (autoBody[scopeIdx] as FiveRegisterInstruction).registerC
        if (scopeVmReg != vmReg) {
            throw PatchException(
                "Register mismatch in Lug0.invokeSuspend: Llz3.W uses v$scopeVmReg, Ly77.<init> uses v$vmReg.",
            )
        }
        val tsModifiedBetween = (scopeIdx until lm77InitIdx).any { idx ->
            writesRegister(autoBody[idx], tsLoReg) || writesRegister(autoBody[idx], tsHiReg)
        }
        if (tsModifiedBetween) {
            throw PatchException(
                "Timestamp registers v$tsLoReg..v$tsHiReg are written between Llz3.W ($scopeIdx) and Ly77.<init> ($lm77InitIdx) in Lug0.invokeSuspend.",
            )
        }
        autoReadMethod.addInstruction(scopeIdx,
            "invoke-static/range {v$vmReg .. v$tsHiReg}, $GHOST_MODE->captureActiveChat(Ljava/lang/Object;J)V")

        // Guard Lgd.d(String, long, Lem3;) using conversationId (registerD of Lza.<init>)
        // and atomic one-shot token consumption.
        val method = LocketGroupMarkAsReadFingerprint.matchSingle().method
        val body = method.instructions.toList()
        val insertions = body.indices.filter { index ->
            body[index].opcode == Opcode.NEW_INSTANCE &&
                (body[index] as? ReferenceInstruction)?.reference?.toString() == "Lza;"
        }
        if (insertions.isEmpty()) {
            throw PatchException("Could not locate the markAsRead command sites.")
        }
        for (index in insertions.sortedDescending()) {
            val scratch = (body[index] as OneRegisterInstruction).registerA
            val initInsn = body.getOrNull(index + 1) as? FiveRegisterInstruction
            val initRef = (initInsn as? ReferenceInstruction)?.reference?.toString()
            if (initInsn == null || initRef != "Lza;-><init>(Ljava/lang/String;J)V") {
                throw PatchException("Could not locate Lza.<init>(String, J)V after new-instance Lza; at index $index.")
            }
            val convIdReg = initInsn.registerD
            method.addInstructions(
                index,
                """
                    invoke-static/range {v$convIdReg .. v$convIdReg}, $GHOST_MODE->shouldBlockMarkChatRead(Ljava/lang/String;)Z
                    move-result v$scratch
                    if-eqz v$scratch, :send
                    sget-object v$scratch, Lqz6;->a:Lqz6;
                    return-object v$scratch
                    :send
                    nop
                """.trimIndent(),
            )
        }
    }
}

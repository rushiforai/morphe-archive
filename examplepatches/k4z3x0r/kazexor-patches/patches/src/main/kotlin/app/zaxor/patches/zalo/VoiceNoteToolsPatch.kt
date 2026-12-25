/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object VoicePlayerPrepareFingerprint : Fingerprint(
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("SoundManager"),
        string("Prepare async: "),
        methodCall(definingClass = "Landroid/media/MediaPlayer;", name = "setDataSource"),
        methodCall(definingClass = "Landroid/media/MediaPlayer;", name = "prepareAsync"),
    ),
)

internal val voiceNoteToolsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.VOICE_NOTE_TOOLS, selfReportedHook = true)
        installSharedMessageMenuHook(PatchId.VOICE_NOTE_TOOLS)
        enableMessageMenuContributor("isVoiceNotePatchApplied")

        check(VoicePlayerPrepareFingerprint.matchAll(1..1).size == 1)
        val prepare = VoicePlayerPrepareFingerprint.method
        val playerCls = mutableClassDefBy(prepare.definingClass)

        // Audio export and transcription use the selected message only. Never cache a player path.
        val startMethod = playerCls.methods.single {
            it.name == "start" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val startInsns = startMethod.implementation!!.instructions.toList()
        val mpStartIdx = startInsns.indices.single { idx ->
            (startInsns[idx].opcode == Opcode.INVOKE_VIRTUAL || startInsns[idx].opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                ((startInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == "Landroid/media/MediaPlayer;" && it.name == "start"
                } == true
        }
        val mpStartInsn = startInsns[mpStartIdx]
        val mpStartRef = (mpStartInsn as ReferenceInstruction).reference.toString()
        val mpReg = when (mpStartInsn) {
            is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction -> mpStartInsn.registerC
            is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction -> mpStartInsn.startRegister
            else -> error("Unsupported MediaPlayer.start() instruction format: ${mpStartInsn.opcode}")
        }
        // A single range argument also supports player registers above v15.
        startMethod.replaceInstruction(mpStartIdx, "invoke-virtual/range {v$mpReg .. v$mpReg}, $mpStartRef")
        startMethod.addInstructions(
            mpStartIdx + 1,
            "invoke-static/range {v$mpReg .. v$mpReg}, $VOICE_NOTE_TOOLS->onActiveVoicePlayerStart(Landroid/media/MediaPlayer;)V",
        )
        registerHooks(PatchId.VOICE_NOTE_TOOLS, startMethod)
        attachZaxorSettings("attachVoiceNoteTools")
    }
}

/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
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

        val pathField = playerCls.fields.single { it.type == "Ljava/lang/String;" }
        val mpField = playerCls.fields.single { it.type == "Landroid/media/MediaPlayer;" }

        // Hook start()V right before MediaPlayer.start() to apply user's chosen PlaybackParams speed
        // and record the active voice note path for instant export.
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
        // High-register & D8-clobber-safe hook: emit 1-arg range invoke after MediaPlayer.start() first,
        // then capture `this` (p0) at entry index 0 where p0 is guaranteed live.
        startMethod.replaceInstruction(mpStartIdx, "invoke-virtual/range {v$mpReg .. v$mpReg}, $mpStartRef")
        startMethod.addInstructions(
            mpStartIdx + 1,
            "invoke-static/range {v$mpReg .. v$mpReg}, $VOICE_NOTE_TOOLS->onActiveVoicePlayerStart(Landroid/media/MediaPlayer;)V",
        )
        startMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $VOICE_NOTE_TOOLS->beginVoiceStart(Ljava/lang/Object;)V",
        )
        bakeStringStub(VOICE_NOTE_TOOLS, "bakedPlayerPathField", pathField.name)
        registerHooks(PatchId.VOICE_NOTE_TOOLS, startMethod)
        attachZaxorSettings("attachVoiceNoteTools")
    }
}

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
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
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

@Suppress("unused")
val voiceNoteToolsPatch = patch(
    name = "Voice note tools",
    description = "Adds Save voice note (.m4a/.aac) to the message long-press menu and configurable playback speed (1.0x / 1.25x / 1.5x / 2.0x) for chat voice messages in Zaxor Settings.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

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
            startInsns[idx].opcode == Opcode.INVOKE_VIRTUAL &&
                ((startInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == "Landroid/media/MediaPlayer;" && it.name == "start"
                } == true
        }
        val mpStartInsn = startInsns[mpStartIdx]
        val mpStartRef = (mpStartInsn as ReferenceInstruction).reference.toString()
        val mpReg = (mpStartInsn as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction).registerC
        check(mpReg < 16 && startMethod.implementation!!.registerCount <= 16)
        val p0Reg = startMethod.implementation!!.registerCount - 1
        assertRegistersNotWritten(startInsns.take(mpStartIdx + 1), intArrayOf(p0Reg), "VoiceNoteTools start")
        // Replace MediaPlayer.start() in-place and invoke onVoicePlayerStart right after start() so
        // incoming branches never skip the hook and MediaPlayer is already in Started state for PlaybackParams.
        startMethod.replaceInstruction(mpStartIdx, "invoke-virtual {v$mpReg}, $mpStartRef")
        startMethod.addInstructions(
            mpStartIdx + 1,
            "invoke-static {v$mpReg, p0}, $VOICE_NOTE_TOOLS->onVoicePlayerStart(Landroid/media/MediaPlayer;Ljava/lang/Object;)V",
        )
        bakeStringStub(VOICE_NOTE_TOOLS, "bakedPlayerPathField", pathField.name)
        registerHooks(PatchId.VOICE_NOTE_TOOLS, startMethod)
        attachZaxorSettings("attachVoiceNoteTools")
    }
}

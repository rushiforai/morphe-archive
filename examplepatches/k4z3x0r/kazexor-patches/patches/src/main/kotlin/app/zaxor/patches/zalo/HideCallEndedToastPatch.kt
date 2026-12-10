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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object CallEndedToastFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "str_call_other_hangup_toast"),
    ),
)

@Suppress("unused")
val hideCallEndedToastPatch = patch(
    name = "Hide call ended toast",
    description = "Suppresses the toast popup when the other party ends a call, toggleable in Zaxor Settings.",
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
        registerApplied(PatchId.HIDE_CALL_ENDED_TOAST)
        check(CallEndedToastFingerprint.matchAll(1..1).size == 1)

        val method = CallEndedToastFingerprint.method
        val instructions = method.implementation!!.instructions.toList()
        val sgetMatch = CallEndedToastFingerprint.instructionMatches.first()
        val sgetIndex = sgetMatch.index
        // The sget destination holds the string resource id passed to getString() right after; dead at the toast call.
        val scratchReg = (instructions[sgetIndex] as OneRegisterInstruction).registerA
        check(scratchReg < 16) { "Call ended toast scratch register v$scratchReg out of invoke range" }

        val window = (sgetIndex + 1..minOf(sgetIndex + 12, instructions.lastIndex - 1))
        val toastIndex = window.single { i ->
            val ins = instructions[i]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ins.opcode == Opcode.INVOKE_STATIC && ref != null &&
                ref.returnType == "V" &&
                ref.parameterTypes.map { it.toString() } == listOf("I", "Landroid/content/Context;", "Ljava/lang/String;")
        }
        val toastCall = instructions[toastIndex] as FiveRegisterInstruction
        val usedByToast = setOf(toastCall.registerC, toastCall.registerD, toastCall.registerE)
        check(scratchReg !in usedByToast) { "Scratch register v$scratchReg is live at the toast call" }

        method.addInstructionsWithLabels(toastIndex, """
            invoke-static {}, $ZAXOR_EXTRAS->isCallEndedToastHidden()Z
            move-result v$scratchReg
            if-nez v$scratchReg, :zaxor_skip_call_toast
        """.trimIndent(), ExternalLabel("zaxor_skip_call_toast", method.getInstruction(toastIndex + 1)))

        registerHooks(PatchId.HIDE_CALL_ENDED_TOAST, method)
        attachZaxorSettings("attachHideCallEndedToast")
    }
}

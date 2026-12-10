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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val INAPP_REVIEW_ENABLE_KEY = "platform.inapp_review.enable"
private const val RATING_CALL_VIEW = "Lcom/zing/zalo/ui/zviews/RatingCallView;"

private object InAppReviewIntervalFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("platform.inapp_review"),
        string("interval_millis"),
        string("InAppReviewManager"),
    ),
)

private object InAppReviewActionFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("ActionCommonInAppReview"),
        string("-- RegisterAndShowInAppReview with "),
        string(INAPP_REVIEW_ENABLE_KEY),
        string("InAppReview flow not enable!"),
    ),
)

private object LaunchRatingCallViewFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("message_id"),
        string("ratingJsonType"),
    ),
)

@Suppress("unused")
val blockRatingPromptsPatch = patch(
    name = "Block rating prompts",
    description = "Opt-in toggle in Zaxor Settings to suppress post-call quality rating screens and Google Play in-app review prompts.",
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
        // Self-reported via ZaxorExtras.isRatingPromptsBlocked() to avoid false-positive breadcrumbs on Lxu1.invokeSuspend.
        registerApplied(PatchId.BLOCK_RATING_PROMPTS, selfReportedHook = true)

        // Hook 1: Lf8d.c — blocks interval-gated Play In-App Review eligibility (caller cleans up Lf8d state).
        check(InAppReviewIntervalFingerprint.matchAll(1..1).size == 1)
        val intervalMethod = InAppReviewIntervalFingerprint.method
        val intervalImpl = intervalMethod.implementation!!
        check(intervalImpl.registerCount - 1 >= 1) {
            "Block rating prompts: ${intervalMethod.definingClass}->${intervalMethod.name} lacks a free local register"
        }
        intervalMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isRatingPromptsBlocked()Z
                move-result v0
                if-eqz v0, :zaxor_allow_review_interval
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_allow_review_interval", intervalImpl.instructions.first()),
        )

        // Hook 2: Lu7d.b — filters "platform.inapp_review.enable" to 0 so Zalo takes its native disabled path and resolves D1(...) cleanly.
        check(InAppReviewActionFingerprint.matchAll(1..1).size == 1)
        val actionMethod = InAppReviewActionFingerprint.method
        run {
            val insns = actionMethod.implementation!!.instructions.toList()
            val keyIdx = insns.indices.single { idx ->
                ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == INAPP_REVIEW_ENABLE_KEY
            }
            val keyReg = (insns[keyIdx] as OneRegisterInstruction).registerA
            val invokeIdx = (keyIdx + 1 until minOf(keyIdx + 8, insns.size - 1)).first { idx ->
                val ins = insns[idx]
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                val firstArg = (ins as? FiveRegisterInstruction)?.registerC
                    ?: (ins as? RegisterRangeInstruction)?.startRegister
                ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                    ref != null &&
                    ref.returnType == "I" &&
                    ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "I") &&
                    firstArg == keyReg &&
                    insns[idx + 1].opcode == Opcode.MOVE_RESULT
            }
            val reg = (insns[invokeIdx + 1] as OneRegisterInstruction).registerA
            actionMethod.addInstructions(
                invokeIdx + 2,
                """
                    invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->filterRatingPromptFlag(I)I
                    move-result v$reg
                """.trimIndent(),
            )
        }

        // Hook 3: Lxu1.invokeSuspend — skips launching RatingCallView when blocked, asserting strict ART/CFG invariants.
        check(LaunchRatingCallViewFingerprint.matchAll(1..1).size == 1)
        val ratingCallMethod = LaunchRatingCallViewFingerprint.method
        val ratingImpl = ratingCallMethod.implementation!!
        val insns = ratingImpl.instructions.toList()
        val constClassIdx = insns.indices.single { idx ->
            val ins = insns[idx]
            ins.opcode == Opcode.CONST_CLASS &&
                ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type == RATING_CALL_VIEW
        }
        val targetInsn = insns[constClassIdx]
        val scratchReg = (targetInsn as OneRegisterInstruction).registerA
        check(scratchReg <= 15) {
            "Block rating prompts: scratch register v$scratchReg exceeds 4-bit if-nez range"
        }
        val callIdx = (constClassIdx + 1 until minOf(constClassIdx + 6, insns.size - 1)).first { idx ->
            val ins = insns[idx]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            val classArgReg = (ins as? FiveRegisterInstruction)?.registerG
                ?: (ins as? RegisterRangeInstruction)?.let { it.startRegister + 4 }
            ins.opcode in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) &&
                ref != null &&
                ref.definingClass == "Lcom/zing/zalo/ui/chat/ChatView;" &&
                ref.returnType == "V" &&
                ref.parameterTypes.map { it.toString() } == listOf(
                    "I",
                    "I",
                    "Landroid/os/Bundle;",
                    "Ljava/lang/Class;",
                ) &&
                classArgReg == scratchReg
        }
        val skippedRange = constClassIdx..callIdx
        val protectedInsns = skippedRange.map { insns[it] }.toSet()
        val hasIncomingBranch = insns.any { ins ->
            (ins is BuilderOffsetInstruction && ins.target.location.instruction in protectedInsns) ||
                (ins is BuilderSwitchPayload && ins.switchElements.any { it.target.location.instruction in protectedInsns })
        }
        check(!hasIncomingBranch) {
            "Block rating prompts: branch or switch unexpectedly targets skipped range $skippedRange"
        }
        val hasOverlappingTry = ratingImpl.tryBlocks.any { tb ->
            val tryStart = tb.start.location.index
            val tryEnd = tb.end.location.index
            val handlerIdx = tb.exceptionHandler.handler.location.index
            !(tryEnd <= constClassIdx || tryStart > callIdx + 1) || handlerIdx in constClassIdx..(callIdx + 1)
        }
        check(!hasOverlappingTry) {
            "Block rating prompts: try/catch block unexpectedly overlaps [$constClassIdx, ${callIdx + 1}]"
        }
        for (gapIdx in (constClassIdx + 1) until callIdx) {
            check(insns[gapIdx].opcode in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16)) {
                "Block rating prompts: unexpected side-effecting opcode ${insns[gapIdx].opcode} between const-class and ChatView call"
            }
        }
        val afterCall = insns[callIdx + 1]
        check(afterCall.opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)) {
            "Block rating prompts: expected GOTO after ChatView call, got ${afterCall.opcode}"
        }
        val gotoTarget = (afterCall as BuilderOffsetInstruction).target.location.instruction
        val gotoTargetIdx = insns.indexOfFirst { it === gotoTarget }
        check(
            gotoTargetIdx >= 0 &&
                gotoTargetIdx + 1 < insns.size &&
                insns[gotoTargetIdx].opcode == Opcode.SGET_OBJECT &&
                (insns[gotoTargetIdx] as OneRegisterInstruction).registerA == scratchReg &&
                insns[gotoTargetIdx + 1].opcode == Opcode.RETURN_OBJECT &&
                (insns[gotoTargetIdx + 1] as OneRegisterInstruction).registerA == scratchReg,
        ) {
            "Block rating prompts: jump target at $gotoTargetIdx does not immediately overwrite and return v$scratchReg"
        }

        ratingCallMethod.addInstructionsWithLabels(
            constClassIdx,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isRatingPromptsBlocked()Z
                move-result v$scratchReg
                if-nez v$scratchReg, :zaxor_skip_rating_call
            """.trimIndent(),
            ExternalLabel("zaxor_skip_rating_call", afterCall),
        )

        registerTouched(PatchId.BLOCK_RATING_PROMPTS, intervalMethod)
        registerTouched(PatchId.BLOCK_RATING_PROMPTS, actionMethod)
        registerTouched(PatchId.BLOCK_RATING_PROMPTS, ratingCallMethod)
        attachZaxorSettings("attachBlockRatingPrompts")
    }
}

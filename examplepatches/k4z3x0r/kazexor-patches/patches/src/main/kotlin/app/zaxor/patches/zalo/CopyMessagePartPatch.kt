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
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val COPY_STRING = "Ljava/lang/String;"
private const val COPY_MESSAGE_ID = "Lcom/zing/zalo/data/entity/chat/message/MessageId;"

private object PartialCopyMessageGateFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(
        string("rtf"),
        methodCall(definingClass = "Landroid/text/TextUtils;", name = "equals"),
        opcode(Opcode.INSTANCE_OF),
        opcode(Opcode.CHECK_CAST),
        methodCall(name = "isEmpty", parameters = emptyList(), returnType = "Z"),
    ),
)

private object PartialCopySendTextFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(COPY_STRING, COPY_STRING, "L", "L", "L", "Z", "Z", "L", "L"),
    filters = listOf(
        methodCall(definingClass = COPY_STRING, name = "trim"),
        string("ENABLE_REMINDER_FROM_MESSAGE"),
        string("SRC_DETECT_TIME_REMINDER_FROM_MESSAGE"),
        string("1000403"),
    ),
)

private object PartialCopyHandlerFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("L", "L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = COPY_MESSAGE_ID, type = COPY_STRING),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "size"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "toArray"),
        checkCast("[Ljava/lang/CharSequence;"),
        string("ChatDialogView"),
    ),
)

internal val copyMessagePartPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.SELECTABLE_PARTIAL_TEXT_COPY)
        check(PartialCopyMessageGateFingerprint.matchAll(1..1).size == 1)
        check(PartialCopySendTextFingerprint.matchAll(1..1).size == 1)
        check(PartialCopyHandlerFingerprint.matchAll(1..1).size == 1)

        val messageType = PartialCopyMessageGateFingerprint.originalMethod.definingClass

        // Structurally resolve message.text String field from SendTextMessage builder (identical to RichTextFormattingPatch).
        val sendOriginal = PartialCopySendTextFingerprint.originalMethod
        val sendCode = sendOriginal.implementation!!.instructions.toList()
        val buildIndex = sendCode.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.returnType == messageType && ref.parameterTypes.isEmpty()
                } == true
        }
        check(buildIndex >= 0) { "Partial copy: message builder call not found" }
        val textParam = sendOriginal.implementation!!.registerCount - 9
        val buildCall = (sendCode[buildIndex] as ReferenceInstruction).reference as MethodReference
        val builderText = sendCode.take(buildIndex).mapNotNull { insn ->
            if (insn.opcode != Opcode.IPUT_OBJECT || (insn as TwoRegisterInstruction).registerA != textParam) {
                return@mapNotNull null
            }
            ((insn as? ReferenceInstruction)?.reference as? FieldReference)
                ?.takeIf { it.definingClass == buildCall.definingClass && it.type == COPY_STRING }
        }.single().let { "${it.definingClass}->${it.name}:${it.type}" }

        val builderMethod = classDefBy(buildCall.definingClass).methods.single {
            it.name == buildCall.name && it.parameterTypes.isEmpty() && it.returnType == messageType
        }
        val builderCode = builderMethod.implementation!!.instructions.toList()
        val textField = builderCode.indices.mapNotNull { idx ->
            val read = builderCode[idx]
            val write = builderCode.getOrNull(idx + 1) ?: return@mapNotNull null
            if (read.opcode != Opcode.IGET_OBJECT || write.opcode != Opcode.IPUT_OBJECT) return@mapNotNull null
            val src = (read as ReferenceInstruction).reference as FieldReference
            if ("${src.definingClass}->${src.name}:${src.type}" != builderText) return@mapNotNull null
            if ((write as TwoRegisterInstruction).registerA != (read as TwoRegisterInstruction).registerA) return@mapNotNull null
            ((write as ReferenceInstruction).reference as FieldReference)
                .takeIf { it.definingClass == messageType && it.type == COPY_STRING }
        }.single().let { "${it.definingClass}->${it.name}:${it.type}" }

        val copy = PartialCopyHandlerFingerprint.method
        val p1Type = copy.parameterTypes[1].toString()
        check(copy.parameterTypes[0].toString() == messageType) { "Partial copy: unexpected message param" }
        val localCount = copy.implementation!!.registerCount - 2
        check(localCount >= 4) { "Partial copy: insufficient local registers ($localCount)" }
        val code = copy.implementation!!.instructions.toList()
        val contextGetter = code.mapNotNull { insn ->
            if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@mapNotNull null
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                it.definingClass == p1Type && it.parameterTypes.isEmpty() && it.returnType == "Landroid/content/Context;"
            }
        }.first()

        // Locate the single-option copy branch inside Lzq00;->c:
        //   iget-object vList, vHelper, ...ArrayList;   (before MessageId read overwrites p0)
        //   ... Lnog;->a0(msgId.c) guard ...
        //   invoke-virtual {vList}, ArrayList.size()I
        //   move-result vSize
        //   const/4 vOne, 1
        //   if-ne vSize, vOne, :multi_option_chooser
        //   <single-option branch>   <-- insert PartialTextCopy.tryShow here!
        //
        // Inserting after the ArrayList field read and inside the size()==1 branch guarantees:
        // 1. RichTextFormattingPatch (at index 0) ALWAYS runs first, preserving rich-text "Copy all".
        // 2. Multi-option choosers (translations/links/captions) stay native (size != 1).
        // 3. Conversation/message guard (Lnog;->a0) still runs unchanged.
        val msgIdReadIdx = code.indexOfFirst { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.type == COPY_MESSAGE_ID
        }
        check(msgIdReadIdx > 0) { "Partial copy: MessageId read not found in copy handler" }
        val optionsListIdx = code.subList(0, msgIdReadIdx).indexOfLast { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.type == "Ljava/util/ArrayList;"
        }
        check(optionsListIdx >= 0) { "Partial copy: copy options ArrayList read not found" }
        val sizeCallIdx = code.indices.firstOrNull { idx ->
            idx > msgIdReadIdx &&
                code[idx].opcode == Opcode.INVOKE_VIRTUAL &&
                ((code[idx] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == "Ljava/util/ArrayList;" && it.name == "size" && it.returnType == "I"
                } == true
        }
        check(sizeCallIdx != null) { "Partial copy: ArrayList.size() call not found" }
        val ifNeIdx = (sizeCallIdx + 1..minOf(sizeCallIdx + 4, code.lastIndex)).firstOrNull {
            code[it].opcode == Opcode.IF_NE
        }
        check(ifNeIdx != null && ifNeIdx + 1 < code.size) { "Partial copy: single-option branch if-ne not found" }
        val singleBranchIdx = ifNeIdx + 1
        val singleReturnIdx = (singleBranchIdx..code.lastIndex).firstOrNull {
            code[it].opcode == Opcode.RETURN_VOID
        }
        check(singleReturnIdx != null) { "Partial copy: single-option return-void not found" }

        // Choose two low scratch registers (< 16):
        // - textReg: not used by optionsListIdx (e.g. Lj04/ArrayList), completely untouched across
        //   [optionsListIdx + 1 .. singleReturnIdx], and not read before being overwritten on the
        //   multi-option branch after singleReturnIdx (e.g. v3 in 26.12.01).
        // - tmpReg: free inside the terminal single-option branch [singleBranchIdx .. singleReturnIdx]
        //   (never branches to the multi-option path; e.g. v2 in 26.12.01).
        val liveAtCapture = code[optionsListIdx].usedRegisters().toSet()
        val usedBetweenCaptureAndReturn = mutableSetOf<Int>()
        for (i in (optionsListIdx + 1)..singleReturnIdx) {
            usedBetweenCaptureAndReturn += code[i].usedRegisters()
        }
        val usedInSingleBranch = mutableSetOf<Int>()
        for (i in singleBranchIdx..singleReturnIdx) {
            usedInSingleBranch += code[i].usedRegisters()
        }
        val postSingle = code.subList(singleReturnIdx + 1, code.size)
        fun safeBeforeMultiOption(reg: Int): Boolean {
            val firstUse = postSingle.firstOrNull { reg in it.usedRegisters() } ?: return true
            // Safe if the multi-option path unconditionally overwrites `reg` before reading it.
            val op = firstUse.opcode
            return op == Opcode.MOVE_RESULT || op == Opcode.MOVE_RESULT_OBJECT ||
                op == Opcode.CONST_4 || op == Opcode.CONST_16 || op == Opcode.CONST ||
                op == Opcode.CONST_STRING || op == Opcode.NEW_INSTANCE
        }
        val lowLocals = 0 until minOf(localCount, 16)
        val textReg = lowLocals.firstOrNull {
            it !in liveAtCapture && it !in usedBetweenCaptureAndReturn && safeBeforeMultiOption(it)
        }
        val tmpReg = lowLocals.firstOrNull {
            it != textReg && it !in liveAtCapture && it !in usedInSingleBranch
        }
        check(tmpReg != null) { "Partial copy: no free low register available in single-option branch" }

        if (textReg != null) {
            // Insert higher index first so optionsListIdx + 1 stays valid.
            copy.addInstructionsWithLabels(
                singleBranchIdx,
                """
                    invoke-virtual/range {p1 .. p1}, ${contextGetter.definingClass}->${contextGetter.name}()Landroid/content/Context;
                    move-result-object v$tmpReg
                    invoke-static {v$tmpReg, v$textReg}, $PARTIAL_TEXT_COPY->tryShow(Landroid/content/Context;Ljava/lang/String;)Z
                    move-result v$tmpReg
                    if-eqz v$tmpReg, :zaxor_partial_copy_skip
                    return-void
                """.trimIndent(),
                ExternalLabel("zaxor_partial_copy_skip", copy.getInstruction(singleBranchIdx)),
            )
            copy.addInstructions(
                optionsListIdx + 1,
                """
                    move-object/from16 v$textReg, p0
                    iget-object v$textReg, v$textReg, $textField
                """.trimIndent(),
            )
        } else {
            val postCapture = code.subList(optionsListIdx + 1, code.size)
            val captureReg = lowLocals.firstOrNull { reg ->
                if (reg in liveAtCapture) return@firstOrNull false
                val firstUse = postCapture.firstOrNull { reg in it.usedRegisters() } ?: return@firstOrNull true
                val op = firstUse.opcode
                op == Opcode.MOVE_RESULT || op == Opcode.MOVE_RESULT_OBJECT ||
                    op == Opcode.CONST_4 || op == Opcode.CONST_16 || op == Opcode.CONST ||
                    op == Opcode.CONST_STRING || op == Opcode.NEW_INSTANCE || op == Opcode.SGET_OBJECT
            } ?: tmpReg
            copy.addInstructionsWithLabels(
                singleBranchIdx,
                """
                    invoke-virtual/range {p1 .. p1}, ${contextGetter.definingClass}->${contextGetter.name}()Landroid/content/Context;
                    move-result-object v$tmpReg
                    invoke-static {v$tmpReg}, $PARTIAL_TEXT_COPY->tryShowCaptured(Landroid/content/Context;)Z
                    move-result v$tmpReg
                    if-eqz v$tmpReg, :zaxor_partial_copy_skip
                    return-void
                """.trimIndent(),
                ExternalLabel("zaxor_partial_copy_skip", copy.getInstruction(singleBranchIdx)),
            )
            copy.addInstructions(
                optionsListIdx + 1,
                """
                    move-object/from16 v$captureReg, p0
                    iget-object v$captureReg, v$captureReg, $textField
                    invoke-static {v$captureReg}, $PARTIAL_TEXT_COPY->capturePendingText(Ljava/lang/String;)V
                """.trimIndent(),
            )
        }
        registerHooks(PatchId.SELECTABLE_PARTIAL_TEXT_COPY, copy)
        attachZaxorSettings("attachPartialTextCopy")
    }
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.usedRegisters(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

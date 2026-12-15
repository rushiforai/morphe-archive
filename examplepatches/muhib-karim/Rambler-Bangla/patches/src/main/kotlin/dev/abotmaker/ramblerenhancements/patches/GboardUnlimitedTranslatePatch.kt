/*
 * Rambler Bangla - Unlimited Google Translate patch for Gboard.
 *
 * Ported and adapted from PixelBoard (Akshay Kadam, @Akshayykadam)
 * Repository: https://github.com/Akshayykadam/PixelBoard
 * Licensed under the GNU General Public License v3.0 (GPL-3.0).
 */
package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload

private const val TRANSLATE_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/GboardTranslateRuntime;"
private const val TRANSLATE_IF_NEEDED_DESCRIPTOR =
    "$TRANSLATE_RUNTIME_TYPE->translateIfNeeded(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Z"
private const val UNLIMITED_TRANSLATE_TOGGLE_METHOD = "isUnlimitedTranslateEnabled"

private const val TRANSLATE_KEYBOARD_TYPE =
    "Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;"
private const val EDIT_TEXT_ON_KEYBOARD_TYPE =
    "Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;"
private const val GET_INPUT_TYPE_METHOD = "$EDIT_TEXT_ON_KEYBOARD_TYPE->getInputType()I"
private const val SET_INPUT_TYPE_METHOD = "$EDIT_TEXT_ON_KEYBOARD_TYPE->setInputType(I)V"
private const val SET_FILTERS_METHOD =
    "Landroid/widget/TextView;->setFilters([Landroid/text/InputFilter;)V"
private const val QUERY_IGNORED_MSG = "Query ignored, length exceeds %d."
private const val THROTTLED_TRANSLATOR_TAG =
    "com/google/android/apps/inputmethod/libs/translate/ThrottledTranslator"
private const val CLOUD_TRANSLATOR_TAG =
    "com/google/android/apps/inputmethod/libs/translate/GoogleCloudTranslator"
private const val TRANSLATED_TEXT_JSON_KEY = "translatedText"
private const val STOCK_TRANSLATE_QUERY_LIMIT = 0x2000L
private const val UNLIMITED_TRANSLATE_QUERY_LIMIT = 0x7fffffffL

internal val gboardUnlimitedTranslateBytecodePatch = bytecodePatch(
    description = "Remove character limits from Gboard's Google Translate input box, query handler, and chunk oversized requests.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerSharedExtensionPatch)

    execute {
        clearTranslateKeyboardMaxLength()
        removeTranslateExtensionQueryLimit()
        installChunkedTranslateHook()
    }
}

@Suppress("unused")
val gboardUnlimitedTranslatePatch = ramblerFeaturePatch(
    name = "Unlimited Translate",
    description = "Removes character limits from Gboard's built-in Google Translate input box " +
        "and query handler, and automatically splits oversized queries (including multi-byte " +
        "Bangla/UTF-8 text) into URL-safe chunks at paragraph/sentence/word boundaries with a " +
        "live Settings toggle (ported from PixelBoard, GPL-3.0). Verified on Gboard 18.5.4 " +
        "(current GboardWu target); newer versions are best-effort and unverified.",
    feature = RamblerFeature.UNLIMITED_TRANSLATE,
    gboardUnlimitedTranslateResourcePatch,
    gboardUnlimitedTranslateBytecodePatch,
)

private fun BytecodePatchContext.clearTranslateKeyboardMaxLength() {
    val keyboardClass = mutableClassDefByOrNull(TRANSLATE_KEYBOARD_TYPE)
        ?: throw PatchException("FAIL-CLOSED: Missing $TRANSLATE_KEYBOARD_TYPE")
    val syncInputTypeMethod = keyboardClass.methods.firstOrNull { method ->
        method.matchesSig(params = emptyList(), returnType = "V") &&
            method.hasMethodDescriptor(GET_INPUT_TYPE_METHOD) &&
            method.hasMethodDescriptor(SET_INPUT_TYPE_METHOD)
    } ?: throw PatchException(
        "FAIL-CLOSED: Could not locate EditTextOnKeyboard inputType sync method in $TRANSLATE_KEYBOARD_TYPE",
    )
    if (!installTranslateKeyboardFilterHook(syncInputTypeMethod) &&
        !syncInputTypeMethod.hasMethodDescriptor(SET_FILTERS_METHOD)
    ) {
        throw PatchException(
            "FAIL-CLOSED: Could not install TranslateKeyboard filter clear in " +
                "${syncInputTypeMethod.definingClass}->${syncInputTypeMethod.name}",
        )
    }
}

internal fun installTranslateKeyboardFilterHook(method: MutableMethod): Boolean {
    val implementation = method.implementation ?: return false
    val instructions = implementation.instructions.toList()
    if (method.hasMethodDescriptor(SET_FILTERS_METHOD)) return false

    val setInputTypeIdx = instructions.indexOfFirst { it.isExactMethodRef(SET_INPUT_TYPE_METHOD) }
    if (setInputTypeIdx < 0) return false
    val afterSetInputType = instructions.getOrNull(setInputTypeIdx + 1) ?: return false

    val setInsn = instructions[setInputTypeIdx]
    if (!setInsn.opcode.name.uppercase().replace('-', '_').startsWith("INVOKE_")) return false
    val regs = setInsn.invokeRegisters() ?: return false
    if (regs.size != 2) return false
    val (editTextReg, scratchReg) = regs
    if (editTextReg !in 0..15 || scratchReg !in 0..15 || editTextReg == scratchReg) return false
    if (!isRegisterDeadAt(implementation, setInputTypeIdx + 1, scratchReg)) return false

    method.addInstructionsWithLabels(
        setInputTypeIdx + 1,
        """
            invoke-static {}, $FLAG_RUNTIME_TYPE->$UNLIMITED_TRANSLATE_TOGGLE_METHOD()Z
            move-result v$scratchReg
            if-eqz v$scratchReg, :rambler_translate_keep_filters
            const/4 v$scratchReg, 0x0
            new-array v$scratchReg, v$scratchReg, [Landroid/text/InputFilter;
            invoke-virtual {v$editTextReg, v$scratchReg}, $SET_FILTERS_METHOD
        """.trimIndent(),
        ExternalLabel("rambler_translate_keep_filters", afterSetInputType),
    )
    return true
}

private fun BytecodePatchContext.removeTranslateExtensionQueryLimit() {
    val translateMethod = findMethodWithStrings(QUERY_IGNORED_MSG)
        ?: throw PatchException(
            "FAIL-CLOSED: Could not locate TranslateUiExtension method containing '$QUERY_IGNORED_MSG'",
        )
    if (!installTranslateQueryLimitHook(translateMethod) && !translateMethod.hasTranslateLimitHook()) {
        throw PatchException(
            "FAIL-CLOSED: Could not raise 0x2000 Translate query limit in " +
                "${translateMethod.definingClass}->${translateMethod.name}",
        )
    }
}

internal fun installTranslateQueryLimitHook(method: MutableMethod): Boolean {
    val instructions = method.implementation?.instructions?.toList() ?: return false
    if (method.hasTranslateLimitHook()) return false

    val queryIgnoredIdx = instructions.indexOfFirst { it.stringRefOrNull == QUERY_IGNORED_MSG }
    if (queryIgnoredIdx < 0) return false

    val ifLeIdx = (maxOf(0, queryIgnoredIdx - 25) until queryIgnoredIdx)
        .lastOrNull { instructions[it].opcode == Opcode.IF_LE } ?: return false
    val limitReg = (instructions[ifLeIdx] as? TwoRegisterInstruction)?.registerB ?: return false
    if (limitReg !in 0..15) return false

    val constIdx = (maxOf(0, ifLeIdx - 25) until ifLeIdx).lastOrNull { idx ->
        val insn = instructions[idx]
        (insn as? OneRegisterInstruction)?.registerA == limitReg &&
            insn.literalLongValue() == STOCK_TRANSLATE_QUERY_LIMIT
    } ?: return false
    val afterConstInsn = instructions.getOrNull(constIdx + 1) ?: return false

    method.addInstructionsWithLabels(
        constIdx,
        """
            invoke-static {}, $FLAG_RUNTIME_TYPE->$UNLIMITED_TRANSLATE_TOGGLE_METHOD()Z
            move-result v$limitReg
            if-eqz v$limitReg, :rambler_translate_stock_limit
            const v$limitReg, 0x7fffffff
            goto :rambler_translate_limit_done
        """.trimIndent(),
        ExternalLabel("rambler_translate_stock_limit", instructions[constIdx]),
        ExternalLabel("rambler_translate_limit_done", afterConstInsn),
    )
    return true
}

private fun BytecodePatchContext.installChunkedTranslateHook() {
    val throttledType = findClassTypeByMethodStrings(THROTTLED_TRANSLATOR_TAG)
        ?: throw PatchException("FAIL-CLOSED: Could not locate ThrottledTranslator class via '$THROTTLED_TRANSLATOR_TAG'")
    val throttledClass = mutableClassDefBy(throttledType)

    val futureMethod = throttledClass.methods.firstOrNull {
        it.isAbstract && it.parameterTypes.size == 1 && it.returnType != "V"
    } ?: throw PatchException("FAIL-CLOSED: Could not locate abstract translate-future method on $throttledType")
    val reqType = futureMethod.parameterTypes.single().toString()
    val futureMethodDesc = "${throttledClass.type}->${futureMethod.name}($reqType)${futureMethod.returnType}"

    val executeMethod = throttledClass.methods.firstOrNull {
        !it.isAbstract && it.parameterTypes.size == 2 &&
            it.parameterTypes[0].toString() == reqType && it.returnType == "V" &&
            it.hasMethodDescriptor(futureMethodDesc)
    } ?: throw PatchException("FAIL-CLOSED: Could not locate ThrottledTranslator execute method calling $futureMethodDesc")

    val callbackType = executeMethod.parameterTypes[1].toString()
    val callbackClass = mutableClassDefByOrNull(callbackType)
        ?: throw PatchException("FAIL-CLOSED: Missing Translate callback class $callbackType")
    val callbackMethod = callbackClass.methods.singleOrNull { it.parameterTypes.size == 1 && it.returnType == "V" }
        ?: throw PatchException("FAIL-CLOSED: Could not uniquely resolve Translate callback method on $callbackType")
    val resultType = callbackMethod.parameterTypes.single().toString()

    val reqClass = mutableClassDefByOrNull(reqType)
        ?: throw PatchException("FAIL-CLOSED: Missing Translate request class $reqType")
    val reqToString = reqClass.methods.firstOrNull { it.matchesSig("toString", emptyList(), TYPE_STRING) }
        ?: throw PatchException("FAIL-CLOSED: Missing toString() on Translate request class $reqType")
    val reqQueryFieldName = reqToString.implementation?.instructions?.toList()
        ?.findFieldReadName(reqType, TYPE_STRING)
        ?: throw PatchException("FAIL-CLOSED: Could not resolve query String field on $reqType")
    val reqBuilderType = reqClass.methods.singleOrNull { it.name == "<init>" && it.parameterTypes.size == 1 }
        ?.parameterTypes?.single()?.toString()
        ?: throw PatchException("FAIL-CLOSED: Could not resolve single-arg builder <init> on $reqType")

    val resultClass = mutableClassDefByOrNull(resultType)
        ?: throw PatchException("FAIL-CLOSED: Missing Translate result class $resultType")
    val resultStatusFieldName = resultClass.instanceFields.singleOrNull { it.type == "I" }?.name
        ?: throw PatchException("FAIL-CLOSED: Could not resolve single int status field on $resultType")
    val (resultTextFieldName, resultLangsFieldName) = resolveResultFieldsFromCloudTranslator(resultType)
        ?: throw PatchException(
            "FAIL-CLOSED: Could not resolve result text/langs fields for $resultType from GoogleCloudTranslator",
        )

    val metadataSpec = listOf(
        futureMethod.name,
        reqQueryFieldName,
        descriptorToJavaName(reqBuilderType),
        callbackMethod.name,
        descriptorToJavaName(resultType),
        resultStatusFieldName,
        resultTextFieldName,
        resultLangsFieldName,
    ).joinToString("|")

    if (!installThrottledTranslatorChunkHook(executeMethod, metadataSpec) && !executeMethod.hasTranslateRuntimeHook()) {
        throw PatchException(
            "FAIL-CLOSED: Could not install chunked Translate hook in ${executeMethod.definingClass}->${executeMethod.name} " +
                "(registerCount=${executeMethod.implementation?.registerCount})",
        )
    }
}

internal fun installThrottledTranslatorChunkHook(method: MutableMethod, metadataSpec: String): Boolean {
    val executeImpl = method.implementation ?: return false
    val firstInstruction = executeImpl.instructions.firstOrNull() ?: return false
    if (method.hasTranslateRuntimeHook() || executeImpl.registerCount !in 4..16) return false

    method.addInstructionsWithLabels(
        0,
        """
            const-string v0, "$metadataSpec"
            invoke-static {p0, p1, p2, v0}, $TRANSLATE_IF_NEEDED_DESCRIPTOR
            move-result v0
            if-eqz v0, :rambler_translate_single_chunk
            return-void
        """.trimIndent(),
        ExternalLabel("rambler_translate_single_chunk", firstInstruction),
    )
    return true
}

private fun BytecodePatchContext.resolveResultFieldsFromCloudTranslator(resultType: String): Pair<String, String>? {
    val insns = findMethodWithStrings(CLOUD_TRANSLATOR_TAG, TRANSLATED_TEXT_JSON_KEY)
        ?.implementation?.instructions?.toList() ?: return null
    val keyIdx = insns.indexOfFirst { it.stringRefOrNull == TRANSLATED_TEXT_JSON_KEY }
    if (keyIdx < 0) return null

    val textPutIdx = ((keyIdx + 1) until minOf(insns.size, keyIdx + 40)).firstOrNull { idx ->
        val f = insns[idx].fieldRefIf(Opcode.IPUT_OBJECT, resultType)
        f != null && (f.type == TYPE_OBJECT || f.type == TYPE_STRING)
    } ?: return null
    val textFieldName = insns[textPutIdx].fieldRefOrNull!!.name

    val langsFieldName = ((textPutIdx + 1) until minOf(insns.size, textPutIdx + 10)).firstNotNullOfOrNull { idx ->
        val f = insns[idx].fieldRefIf(Opcode.IGET_OBJECT, resultType) ?: return@firstNotNullOfOrNull null
        if (f.name != textFieldName &&
            (f.type == TYPE_OBJECT || f.type == "Ljava/util/List;" || f.type == "Ljava/util/ArrayList;")
        ) f.name else null
    } ?: return null
    return textFieldName to langsFieldName
}

private fun MutableMethod.hasTranslateLimitHook(): Boolean =
    hasMethodCall(FLAG_RUNTIME_TYPE, UNLIMITED_TRANSLATE_TOGGLE_METHOD) ||
        hasInstruction { it.literalLongValue() == UNLIMITED_TRANSLATE_QUERY_LIMIT }

private fun MutableMethod.hasTranslateRuntimeHook(): Boolean =
    hasInstruction { it.methodRefOrNull?.definingClass == TRANSLATE_RUNTIME_TYPE }

private val RETURN_OR_THROW_OPCODES = setOf(
    Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW,
)
private val IF_BRANCH_OPCODES = setOf(
    Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE,
    Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ,
)
private val WIDE_UNARY_SOURCE_OPCODES = setOf(
    Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16,
    Opcode.NEG_LONG, Opcode.NOT_LONG, Opcode.NEG_DOUBLE,
    Opcode.LONG_TO_INT, Opcode.LONG_TO_FLOAT, Opcode.LONG_TO_DOUBLE,
    Opcode.DOUBLE_TO_INT, Opcode.DOUBLE_TO_LONG, Opcode.DOUBLE_TO_FLOAT,
)

/**
 * Conservatively proves that [targetReg] is dead at [startIndex]: no reachable path from
 * [startIndex] (including exception handlers of enclosing try blocks and switch targets) reads
 * [targetReg] narrowly or as part of a wide register pair before overwriting it.
 * Fails closed (`false`) on any live read, unresolved branch/switch target, or unknown opcode.
 */
internal fun isRegisterDeadAt(
    implementation: MethodImplementation,
    startIndex: Int,
    targetReg: Int,
): Boolean {
    val instructions = implementation.instructions.toList()
    if (startIndex !in instructions.indices) return false

    val codeAddrs = instructions.buildCodeAddresses()
    val addrToIdx = HashMap<Int, Int>(instructions.size * 2)
    for (i in instructions.indices) addrToIdx[codeAddrs[i]] = i

    val visited = BooleanArray(instructions.size)
    val worklist = ArrayDeque<Int>()
    fun enqueue(nextIdx: Int): Boolean {
        if (nextIdx !in instructions.indices) return false
        if (!visited[nextIdx]) {
            visited[nextIdx] = true
            worklist.addLast(nextIdx)
        }
        return true
    }
    enqueue(startIndex)

    while (worklist.isNotEmpty()) {
        val idx = worklist.removeFirst()
        val insn = instructions[idx]

        if (insn.mayReadRegisterOrWidePair(targetReg)) return false

        val insnAddr = codeAddrs[idx]
        for (tryBlock in implementation.tryBlocks) {
            val start = tryBlock.startCodeAddress
            val end = start + tryBlock.codeUnitCount
            if (insnAddr in start until end || (idx == startIndex && start < end && insnAddr == end)) {
                for (handler in tryBlock.exceptionHandlers) {
                    val handlerIdx = addrToIdx[handler.handlerCodeAddress] ?: return false
                    if (!enqueue(handlerIdx)) return false
                }
            }
        }

        if (insn.writesRegisterOrWideHighHalf(targetReg)) continue

        when {
            insn.opcode in RETURN_OR_THROW_OPCODES -> Unit
            insn.isGoto() -> {
                val targetIdx = instructions.resolveBranchTargetIndex(codeAddrs, idx) ?: return false
                if (!enqueue(targetIdx)) return false
            }
            insn.opcode in IF_BRANCH_OPCODES -> {
                if (!enqueue(idx + 1)) return false
                val targetIdx = instructions.resolveBranchTargetIndex(codeAddrs, idx) ?: return false
                if (!enqueue(targetIdx)) return false
            }
            insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH -> {
                if (!enqueue(idx + 1)) return false
                val payloadIdx = instructions.resolveBranchTargetIndex(codeAddrs, idx) ?: return false
                val payload = instructions[payloadIdx] as? SwitchPayload ?: return false
                for (element in payload.switchElements) {
                    val caseIdx = addrToIdx[insnAddr + element.offset] ?: return false
                    if (!enqueue(caseIdx)) return false
                }
            }
            else -> if (!enqueue(idx + 1)) return false
        }
    }
    return true
}

private fun Instruction.writesRegisterOrWideHighHalf(reg: Int): Boolean =
    this is OneRegisterInstruction &&
        opcode != Opcode.CHECK_CAST &&
        opcode.setsRegister() &&
        (registerA == reg || (opcode.setsWideRegister() && registerA + 1 == reg))

private fun Instruction.mayReadRegisterOrWidePair(targetReg: Int): Boolean {
    val op = opcode.name.lowercase()
    return when (this) {
        is RegisterRangeInstruction -> targetReg in startRegister until (startRegister + registerCount)
        is FiveRegisterInstruction -> targetReg in invokeRegisters().orEmpty()
        is ThreeRegisterInstruction -> if (!opcode.setsRegister()) {
            registerA == targetReg || (opcode == Opcode.APUT_WIDE && registerA + 1 == targetReg) ||
                registerB == targetReg || registerC == targetReg
        } else {
            val wideB = "-long" in op || "-double" in op
            val wideC = wideB && !op.startsWith("shl-") && !op.startsWith("shr-") && !op.startsWith("ushr-")
            registerB == targetReg || (wideB && registerB + 1 == targetReg) ||
                registerC == targetReg || (wideC && registerC + 1 == targetReg)
        }
        is TwoRegisterInstruction -> when {
            !opcode.setsRegister() ->
                registerA == targetReg || (opcode == Opcode.IPUT_WIDE && registerA + 1 == targetReg) ||
                    registerB == targetReg
            op.endsWith("/2addr") -> {
                val wideA = "-long/" in op || "-double/" in op
                val wideB = wideA && !op.startsWith("shl-") && !op.startsWith("shr-") && !op.startsWith("ushr-")
                registerA == targetReg || (wideA && registerA + 1 == targetReg) ||
                    registerB == targetReg || (wideB && registerB + 1 == targetReg)
            }
            else -> registerB == targetReg || (opcode in WIDE_UNARY_SOURCE_OPCODES && registerB + 1 == targetReg)
        }
        is OneRegisterInstruction -> when {
            opcode == Opcode.CHECK_CAST -> registerA == targetReg
            opcode.setsRegister() -> false
            else -> {
                val wideA = opcode == Opcode.RETURN_WIDE || opcode == Opcode.SPUT_WIDE
                registerA == targetReg || (wideA && registerA + 1 == targetReg)
            }
        }
        else -> when {
            opcode == Opcode.NOP || opcode == Opcode.RETURN_VOID || isGoto() -> false
            else -> this !is SwitchPayload && this !is ArrayPayload
        }
    }
}

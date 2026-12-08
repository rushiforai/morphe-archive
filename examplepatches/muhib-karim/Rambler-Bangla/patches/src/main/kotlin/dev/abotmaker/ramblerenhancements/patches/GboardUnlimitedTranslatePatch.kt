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
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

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
val gboardUnlimitedTranslatePatch = bytecodePatch(
    name = "Unlimited Translate",
    description = "Removes character limits from Gboard's built-in Google Translate input box " +
        "and query handler, and automatically splits oversized queries (including multi-byte " +
        "Bangla/UTF-8 text) into URL-safe chunks at paragraph/sentence/word boundaries with a " +
        "live Settings toggle (ported from PixelBoard, GPL-3.0). Verified on Gboard 18.5.4 " +
        "(current GboardWu target); newer versions are best-effort and unverified.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        gboardUnlimitedTranslateResourcePatch,
        gboardUnlimitedTranslateBytecodePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.UNLIMITED_TRANSLATE)
    }
}

private fun BytecodePatchContext.clearTranslateKeyboardMaxLength() {
    val keyboardClass = mutableClassDefByOrNull(TRANSLATE_KEYBOARD_TYPE)
        ?: throw PatchException("FAIL-CLOSED: Missing $TRANSLATE_KEYBOARD_TYPE")
    val syncInputTypeMethod = keyboardClass.methods.firstOrNull { method ->
        if (method.parameterTypes.isNotEmpty() || method.returnType != "V") return@firstOrNull false
        val instructions = method.implementation?.instructions ?: return@firstOrNull false
        instructions.any { it.isExactMethodRef(GET_INPUT_TYPE_METHOD) } &&
            instructions.any { it.isExactMethodRef(SET_INPUT_TYPE_METHOD) }
    } ?: throw PatchException(
        "FAIL-CLOSED: Could not locate EditTextOnKeyboard inputType sync method in $TRANSLATE_KEYBOARD_TYPE",
    )

    if (!installTranslateKeyboardFilterHook(syncInputTypeMethod) &&
        !syncInputTypeMethod.hasTranslateFilterHook()
    ) {
        throw PatchException(
            "FAIL-CLOSED: Could not install TranslateKeyboard filter clear in " +
                "${syncInputTypeMethod.definingClass}->${syncInputTypeMethod.name}",
        )
    }
}

internal fun installTranslateKeyboardFilterHook(method: MutableMethod): Boolean {
    val instructions = method.implementation?.instructions?.toList() ?: return false
    if (method.hasTranslateFilterHook()) return false

    val setInputTypeIdx = instructions.indexOfFirst { it.isExactMethodRef(SET_INPUT_TYPE_METHOD) }
    if (setInputTypeIdx < 0) return false
    val afterSetInputType = instructions.getOrNull(setInputTypeIdx + 1) ?: return false

    val regs = instructions[setInputTypeIdx].invokeRegistersFor(SET_INPUT_TYPE_METHOD) ?: return false
    if (regs.size != 2) return false
    val editTextReg = regs[0]
    val scratchReg = regs[1]
    if (editTextReg !in 0..15 || scratchReg !in 0..15 || editTextReg == scratchReg) return false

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

    if (!installTranslateQueryLimitHook(translateMethod) &&
        !translateMethod.hasTranslateLimitHook()
    ) {
        throw PatchException(
            "FAIL-CLOSED: Could not raise 0x2000 Translate query limit in " +
                "${translateMethod.definingClass}->${translateMethod.name}",
        )
    }
}

internal fun installTranslateQueryLimitHook(method: MutableMethod): Boolean {
    val instructions = method.implementation?.instructions?.toList() ?: return false
    if (method.hasTranslateLimitHook()) return false

    val queryIgnoredIdx = instructions.indexOfFirst { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ==
            QUERY_IGNORED_MSG
    }
    if (queryIgnoredIdx < 0) return false

    val ifLeIdx = (maxOf(0, queryIgnoredIdx - 25) until queryIgnoredIdx)
        .lastOrNull { index -> instructions[index].opcode == Opcode.IF_LE }
        ?: return false
    val limitReg = (instructions[ifLeIdx] as? TwoRegisterInstruction)?.registerB ?: return false
    if (limitReg !in 0..15) return false

    val constIdx = (maxOf(0, ifLeIdx - 25) until ifLeIdx).lastOrNull { index ->
        instructions[index].isLiteralWriteTo(limitReg, STOCK_TRANSLATE_QUERY_LIMIT)
    } ?: return false
    val stockConstInsn = instructions[constIdx]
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
        ExternalLabel("rambler_translate_stock_limit", stockConstInsn),
        ExternalLabel("rambler_translate_limit_done", afterConstInsn),
    )
    return true
}

private fun BytecodePatchContext.installChunkedTranslateHook() {
    val throttledType = findClassTypeByMethodStrings(THROTTLED_TRANSLATOR_TAG)
        ?: throw PatchException(
            "FAIL-CLOSED: Could not locate ThrottledTranslator class via '$THROTTLED_TRANSLATOR_TAG'",
        )
    val throttledClass = mutableClassDefBy(throttledType)

    val futureMethod = throttledClass.methods.firstOrNull { method ->
        AccessFlags.ABSTRACT.isSet(method.accessFlags) &&
            method.parameterTypes.size == 1 &&
            method.returnType != "V"
    } ?: throw PatchException(
        "FAIL-CLOSED: Could not locate abstract translate-future method on $throttledType",
    )
    val reqType = futureMethod.parameterTypes.single().toString()
    val futureMethodDesc = "${throttledClass.type}->${futureMethod.name}($reqType)${futureMethod.returnType}"

    val executeMethod = throttledClass.methods.firstOrNull { method ->
        !AccessFlags.ABSTRACT.isSet(method.accessFlags) &&
            method.parameterTypes.size == 2 &&
            method.parameterTypes[0].toString() == reqType &&
            method.returnType == "V" &&
            method.implementation?.instructions?.any { it.isExactMethodRef(futureMethodDesc) } == true
    } ?: throw PatchException(
        "FAIL-CLOSED: Could not locate ThrottledTranslator execute method calling $futureMethodDesc",
    )

    val callbackType = executeMethod.parameterTypes[1].toString()
    val callbackClass = mutableClassDefByOrNull(callbackType)
        ?: throw PatchException("FAIL-CLOSED: Missing Translate callback class $callbackType")
    val callbackMethod = callbackClass.methods.singleOrNull {
        it.parameterTypes.size == 1 && it.returnType == "V"
    } ?: throw PatchException(
        "FAIL-CLOSED: Could not uniquely resolve Translate callback method on $callbackType",
    )
    val resultType = callbackMethod.parameterTypes.single().toString()

    val reqClass = mutableClassDefByOrNull(reqType)
        ?: throw PatchException("FAIL-CLOSED: Missing Translate request class $reqType")
    val reqToString = reqClass.methods.firstOrNull {
        it.name == "toString" &&
            it.parameterTypes.isEmpty() &&
            it.returnType == "Ljava/lang/String;"
    } ?: throw PatchException("FAIL-CLOSED: Missing toString() on Translate request class $reqType")
    val reqQueryFieldName = reqToString.implementation?.instructions?.firstNotNullOfOrNull { instruction ->
        if (instruction.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
        val fieldRef = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            ?: return@firstNotNullOfOrNull null
        if (fieldRef.definingClass == reqType && fieldRef.type == "Ljava/lang/String;") {
            fieldRef.name
        } else {
            null
        }
    } ?: throw PatchException("FAIL-CLOSED: Could not resolve query String field on $reqType")
    val reqBuilderType = reqClass.methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.size == 1
    }?.parameterTypes?.single()?.toString()
        ?: throw PatchException("FAIL-CLOSED: Could not resolve single-arg builder <init> on $reqType")

    val resultClass = mutableClassDefByOrNull(resultType)
        ?: throw PatchException("FAIL-CLOSED: Missing Translate result class $resultType")
    val resultStatusFieldName = resultClass.instanceFields.singleOrNull { it.type == "I" }?.name
        ?: throw PatchException("FAIL-CLOSED: Could not resolve single int status field on $resultType")
    val (resultTextFieldName, resultLangsFieldName) =
        resolveResultFieldsFromCloudTranslator(resultType)
            ?: throw PatchException(
                "FAIL-CLOSED: Could not resolve result text/langs fields for $resultType from GoogleCloudTranslator",
            )

    val metadataSpec = listOf(
        futureMethod.name,
        reqQueryFieldName,
        descriptorToBinaryName(reqBuilderType),
        callbackMethod.name,
        descriptorToBinaryName(resultType),
        resultStatusFieldName,
        resultTextFieldName,
        resultLangsFieldName,
    ).joinToString("|")

    if (!installThrottledTranslatorChunkHook(executeMethod, metadataSpec) &&
        !executeMethod.hasTranslateRuntimeHook()
    ) {
        throw PatchException(
            "FAIL-CLOSED: Could not install chunked Translate hook in " +
                "${executeMethod.definingClass}->${executeMethod.name} " +
                "(registerCount=${executeMethod.implementation?.registerCount})",
        )
    }
}

internal fun installThrottledTranslatorChunkHook(
    method: MutableMethod,
    metadataSpec: String,
): Boolean {
    val executeImpl = method.implementation ?: return false
    val instructions = executeImpl.instructions.toList()
    val firstInstruction = instructions.firstOrNull() ?: return false
    if (method.hasTranslateRuntimeHook()) return false

    // Instance method (this, req, callback) has 3 parameter registers (p0..p2).
    // Need registerCount >= 4 (so v0 is a true local) and <= 16 (so p0..p2 fit 4-bit invoke-static).
    if (executeImpl.registerCount !in 4..16) return false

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

private fun BytecodePatchContext.resolveResultFieldsFromCloudTranslator(
    resultType: String,
): Pair<String, String>? {
    val parseMethod = findMethodWithStrings(CLOUD_TRANSLATOR_TAG, TRANSLATED_TEXT_JSON_KEY)
        ?: return null
    val instructions = parseMethod.implementation?.instructions?.toList() ?: return null
    val keyIdx = instructions.indexOfFirst { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ==
            TRANSLATED_TEXT_JSON_KEY
    }
    if (keyIdx < 0) return null

    val textPutIdx = (keyIdx + 1 until minOf(instructions.size, keyIdx + 40)).firstOrNull { index ->
        val instruction = instructions[index]
        if (instruction.opcode != Opcode.IPUT_OBJECT) return@firstOrNull false
        val fieldRef = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            ?: return@firstOrNull false
        fieldRef.definingClass == resultType &&
            (fieldRef.type == "Ljava/lang/Object;" || fieldRef.type == "Ljava/lang/String;")
    } ?: return null
    val textFieldName =
        ((instructions[textPutIdx] as ReferenceInstruction).reference as FieldReference).name

    val langsGetIdx = (textPutIdx + 1 until minOf(instructions.size, textPutIdx + 10)).firstOrNull { index ->
        val instruction = instructions[index]
        if (instruction.opcode != Opcode.IGET_OBJECT) return@firstOrNull false
        val fieldRef = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            ?: return@firstOrNull false
        fieldRef.definingClass == resultType &&
            (
                fieldRef.type == "Ljava/lang/Object;" ||
                    fieldRef.type == "Ljava/util/List;" ||
                    fieldRef.type == "Ljava/util/ArrayList;"
                ) &&
            fieldRef.name != textFieldName
    } ?: return null
    val langsFieldName =
        ((instructions[langsGetIdx] as ReferenceInstruction).reference as FieldReference).name

    return textFieldName to langsFieldName
}

private fun MutableMethod.hasTranslateFilterHook(): Boolean =
    implementation?.instructions?.any { it.isExactMethodRef(SET_FILTERS_METHOD) } == true

private fun MutableMethod.hasTranslateLimitHook(): Boolean {
    val instructions = implementation?.instructions ?: return false
    return instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        (ref?.definingClass == FLAG_RUNTIME_TYPE && ref.name == UNLIMITED_TRANSLATE_TOGGLE_METHOD) ||
            (insn is NarrowLiteralInstruction && insn.narrowLiteral.toLong() == UNLIMITED_TRANSLATE_QUERY_LIMIT) ||
            (insn is WideLiteralInstruction && insn.wideLiteral == UNLIMITED_TRANSLATE_QUERY_LIMIT)
    }
}

private fun MutableMethod.hasTranslateRuntimeHook(): Boolean =
    implementation?.instructions?.any { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass ==
            TRANSLATE_RUNTIME_TYPE
    } == true

private fun Instruction.isExactMethodRef(descriptor: String): Boolean =
    ((this as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == descriptor

private fun Instruction.invokeRegistersFor(descriptor: String): List<Int>? {
    if (!isExactMethodRef(descriptor) ||
        !opcode.name.uppercase().replace('-', '_').startsWith("INVOKE_")
    ) {
        return null
    }
    return when (this) {
        is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
        is FiveRegisterInstruction ->
            listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        else -> null
    }
}

private fun Instruction.isLiteralWriteTo(register: Int, literal: Long): Boolean =
    (this as? OneRegisterInstruction)?.registerA == register &&
        when (this) {
            is WideLiteralInstruction -> wideLiteral == literal
            is NarrowLiteralInstruction -> narrowLiteral.toLong() == literal
            else -> false
        }

private fun BytecodePatchContext.findClassTypeByMethodStrings(vararg required: String): String? {
    var foundType: String? = null
    classDefForEach { cls ->
        if (foundType != null) return@classDefForEach
        if (cls.methods.any { it.containsAllStrings(*required) }) {
            foundType = cls.type
        }
    }
    return foundType
}

private fun BytecodePatchContext.findMethodWithStrings(vararg required: String): MutableMethod? {
    val ownerType = findClassTypeByMethodStrings(*required) ?: return null
    val mutableClass = mutableClassDefBy(ownerType)
    return mutableClass.methods.firstOrNull { it.containsAllStrings(*required) }
}

private fun Method.containsAllStrings(vararg required: String): Boolean {
    val instructions = implementation?.instructions ?: return false
    val remaining = required.toMutableSet()
    for (instruction in instructions) {
        val stringRef = (instruction as? ReferenceInstruction)?.reference as? StringReference
            ?: continue
        remaining.remove(stringRef.string)
        if (remaining.isEmpty()) return true
    }
    return false
}

private fun descriptorToBinaryName(descriptor: String): String =
    descriptor.removePrefix("L").removeSuffix(";").replace('/', '.')

package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val TYPEAHEAD_SCREEN = "Lcom/reddit/typeahead/TypeaheadResultsScreen;"
private const val DYNAMIC_TYPEAHEAD_VM = "Lcom/reddit/typeahead/ui/dynamictypeahead/DynamicTypeaheadViewModel;"
private const val SEARCH_QUERY = "Lcom/reddit/domain/model/search/Query;"
private const val QUERY_MODE = "Lcom/reddit/search/domain/model/TypeaheadQueryMode;"
private const val SEARCH_FIELD_APPEARANCE = "Lcom/reddit/ui/compose/ds/SearchFieldAppearance;"
private const val STRINGS_KT = "Lkotlin/text/StringsKt;"
private const val UNIT = "Lkotlin/Unit;"
private const val IME_ACTION_SEARCH = 0x3
private const val KEYBOARD_OPTIONS_DEFAULT_MASK = 0x77
private const val SCOPED_COPY_KEEP_DISPLAY_MASK = 0x7ffffffd
private const val SCOPED_COPY_UPDATE_DISPLAY_MASK = 0x7ffffffc

private object ExpandedSearchFieldFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    strings = listOf("expanded_search_field"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = QUERY_MODE, name = "isAiMode", returnType = "Z"),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT_RANGE,
            name = "<init>",
            parameters = listOf("I", "Ljava/lang/Boolean;", "I", "I", "I"),
        ),
    ),
)

private object SearchFieldComposableFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "L",
        "L",
        "I",
        "L",
        "Ljava/lang/String;",
        "L",
        "L",
        "L",
        "Ljava/lang/String;",
        SEARCH_FIELD_APPEARANCE,
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function2;",
        "L",
        "I",
        "I",
        "I",
    ),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = SEARCH_FIELD_APPEARANCE,
            name = "Secondary",
            type = SEARCH_FIELD_APPEARANCE,
        ),
    ),
)

private object SearchFieldSubmitFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = TYPEAHEAD_SCREEN),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = STRINGS_KT,
            parameters = listOf("Ljava/lang/CharSequence;"),
            returnType = "Z",
        ),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = SEARCH_QUERY, name = "isScoped", returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        opcode(Opcode.GOTO, location = MatchAfterImmediately()),
        opcode(Opcode.RETURN_VOID, location = MatchAfterImmediately()),
    ),
)

private object ExpandedSearchSubmitFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = TYPEAHEAD_SCREEN),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = STRINGS_KT,
            parameters = listOf("Ljava/lang/CharSequence;"),
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = QUERY_MODE,
            name = "isAiMode",
            returnType = "Z",
            location = MatchAfterWithin(6),
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
    ),
)

private object QuerySubmittedFingerprint : Fingerprint(
    definingClass = DYNAMIC_TYPEAHEAD_VM,
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = SEARCH_QUERY, name = "isScoped", returnType = "Z"),
        literal(SCOPED_COPY_KEEP_DISPLAY_MASK),
        methodCall(opcode = Opcode.INVOKE_STATIC_RANGE, definingClass = SEARCH_QUERY, returnType = SEARCH_QUERY),
    ),
)

/**
 * Allows submitting an empty or blank query via both the soft keyboard Search key and hardware
 * Enter across non-AI Reddit Search surfaces while keeping AI mode ignoring blank prompts, and
 * clears stale `displayQuery` when submitting a new query on a scoped search.
 */
internal fun installQuerylessSearch() {
    patchSearchFieldImeAction()
    patchSearchFieldBlankSubmit()
    patchExpandedSearchBlankSubmit()
    patchScopedDisplayQuery()
}

private fun patchSearchFieldImeAction() {
    val expandedMatch = ExpandedSearchFieldFingerprint.match()
    val ctor = expandedMatch.instructionMatches[1].getMethodCalled()
    val keyboardOptionsType = ctor.definingClass

    val searchField = SearchFieldComposableFingerprint.match()
    val method = searchField.method
    check(method.parameterTypes[5].toString() == keyboardOptionsType) {
        "SearchField parameter 5 is ${method.parameterTypes[5]}, expected $keyboardOptionsType"
    }

    val sgetMatches = method.instructions.withIndex().filter { (_, insn) ->
        insn.opcode == Opcode.SGET_OBJECT &&
            ((insn as ReferenceInstruction).reference as? FieldReference)?.let {
                it.definingClass == keyboardOptionsType && it.type == keyboardOptionsType
            } == true
    }
    check(sgetMatches.size == 1) {
        "Expected 1 KeyboardOptions.Default sget-object in $method, found ${sgetMatches.size}"
    }
    val (sgetIndex, sgetInsn) = sgetMatches.single()
    val destReg = (sgetInsn as OneRegisterInstruction).registerA

    val helperName = "tweakboxSearchKeyboardOptions"
    val owner = searchField.classDef.type
    val helper = MutableMethod(
        ImmutableMethod(
            owner,
            helperName,
            emptyList(),
            keyboardOptionsType,
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(6),
        ),
    )
    helper.addInstructions(
        0,
        """
            new-instance v0, $keyboardOptionsType
            const/4 v1, 0x0
            const/4 v2, 0x0
            const/4 v3, 0x0
            const/4 v4, 0x$IME_ACTION_SEARCH
            const/16 v5, 0x${KEYBOARD_OPTIONS_DEFAULT_MASK.toString(16)}
            invoke-direct/range {v0 .. v5}, $ctor
            return-object v0
        """.trimIndent(),
    )
    searchField.classDef.methods.add(helper)

    // Keep any branch target pointing at sgetIndex attached to invoke-static.
    method.replaceInstruction(sgetIndex, "invoke-static {}, $owner->$helperName()$keyboardOptionsType")
    method.addInstruction(sgetIndex + 1, "move-result-object v$destReg")
}

private fun patchSearchFieldBlankSubmit() {
    val match = SearchFieldSubmitFingerprint.match()
    val returnVoidIndex = match.instructionMatches[6].index
    match.method.replaceInstruction(returnVoidIndex, "nop")
}

private fun patchExpandedSearchBlankSubmit() {
    val match = ExpandedSearchSubmitFingerprint.match()
    val method = match.method
    val instructions = method.instructions.toList()

    val isBlankIfNezIdx = match.instructionMatches[3].index
    val aiIfEqzIdx = match.instructionMatches[6].index
    val isBlankReg = (instructions[isBlankIfNezIdx] as OneRegisterInstruction).registerA
    val isAiReg = (instructions[aiIfEqzIdx] as OneRegisterInstruction).registerA
    check(isBlankReg < 16 && isAiReg < 16) {
        "Expected low registers for blank/AI guards in $method, got v$isBlankReg/v$isAiReg"
    }

    val clobbered = (isBlankIfNezIdx + 1..aiIfEqzIdx).any { idx ->
        val insn = instructions[idx]
        insn.opcode.setsRegister() && insn is OneRegisterInstruction && insn.registerA == isBlankReg
    }
    check(!clobbered) { "Blank-query register v$isBlankReg is overwritten before AI-mode check in $method" }

    val unitField = instructions.first { insn ->
        insn.opcode == Opcode.SGET_OBJECT &&
            ((insn as ReferenceInstruction).reference as? FieldReference)?.definingClass == UNIT
    }.let { (it as ReferenceInstruction).reference as FieldReference }

    // Allow blank queries through to the AI-mode check, then ignore blank prompts only in AI mode.
    method.addInstructions(
        aiIfEqzIdx + 1,
        """
            if-eqz v$isBlankReg, :tweakbox_allow_ai
            sget-object v$isAiReg, $unitField
            return-object v$isAiReg
            :tweakbox_allow_ai
            nop
        """.trimIndent(),
    )
    method.replaceInstruction(isBlankIfNezIdx, "nop")
}

private fun patchScopedDisplayQuery() {
    val match = QuerySubmittedFingerprint.match()
    val method = match.method
    val instructions = method.instructions.toList()

    val maskIdx = match.instructionMatches[1].index
    val copyCallIdx = match.instructionMatches[2].index
    val maskReg = (instructions[maskIdx] as OneRegisterInstruction).registerA
    val copyCall = instructions[copyCallIdx] as RegisterRangeInstruction
    val displayQueryReg = copyCall.startRegister + 1
    val queryReg = copyCall.startRegister + 2
    check(displayQueryReg < 256) { "displayQuery register v$displayQueryReg exceeds move-object/from16 destination limit" }

    method.replaceInstruction(maskIdx, "const v$maskReg, 0x${SCOPED_COPY_UPDATE_DISPLAY_MASK.toString(16)}")
    method.addInstruction(copyCallIdx, "move-object/from16 v$displayQueryReg, v$queryReg")
}

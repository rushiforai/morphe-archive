package me.toidicakhia.patches.t2s

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import me.toidicakhia.patches.shared.Constants.T2S_COMPATIBILITY
import me.toidicakhia.patches.util.addPublicInstanceField

private const val T2S_RULE_NUMBERS_HELPER = "Lme/toidicakhia/extension/t2s/T2sRuleNumbers;"
private const val RULE_LIST_LAMBDA = "Ll/rw5;"
private const val PREMADE_ROW_LAMBDA = "Ll/ow5;"
private const val PREMADE_ROW_CONTENT = "Ll/gw5;"
private const val RULE_ROW_COMPOSABLE = "Ll/ta;"
private const val RULE_ROW_TEXT_LAMBDA = "Ll/xw5;"

/**
 * rw5.M builds the pre-made row lambda from the (possibly search-filtered)
 * list. Keep the full pre-made list on the lambda so the displayed rule
 * numbers do not change while a search filter is active.
 */
private fun patchPremadeListCapture() {
    val method = T2sRuleListFingerprint.matchSingle().method
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("$RULE_LIST_LAMBDA->M has no implementation.")
    val initIndex = instructions.indexOfFirst { instruction ->
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == PREMADE_ROW_LAMBDA && ref.name == "<init>"
    }
    if (initIndex < 0) {
        throw PatchException("Could not find the pre-made row lambda construction in $RULE_LIST_LAMBDA->M.")
    }
    val lambdaRegister = (instructions[initIndex] as? FiveRegisterInstruction)?.registerC
        ?: throw PatchException("Could not read the pre-made row lambda register in $RULE_LIST_LAMBDA->M.")
    method.addInstructions(
        initIndex + 1,
        """
            iget-object v9, p0, $RULE_LIST_LAMBDA->E:Ljava/util/List;
            iput-object v9, v$lambdaRegister, $PREMADE_ROW_LAMBDA->t2sPremade:Ljava/util/List;
        """.trimIndent(),
    )
}

/**
 * ow5.S creates a new gw5 row lambda per row. Store the rule's 1-based
 * position in the full pre-made list on that lambda.
 */
private fun patchPremadeRowNumber() {
    val method = T2sPremadeRowLambdaFingerprint.matchSingle().method
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("$PREMADE_ROW_LAMBDA->S has no implementation.")
    val initIndex = instructions.indexOfFirst { instruction ->
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == PREMADE_ROW_CONTENT && ref.name == "<init>"
    }
    if (initIndex < 0) {
        throw PatchException("Could not find the pre-made row content construction in $PREMADE_ROW_LAMBDA->S.")
    }
    val contentRegister = (instructions[initIndex] as? FiveRegisterInstruction)?.registerC
        ?: throw PatchException("Could not read the pre-made row content register in $PREMADE_ROW_LAMBDA->S.")
    method.addInstructions(
        initIndex + 1,
        """
            iget-object v10, v0, $PREMADE_ROW_LAMBDA->t2sPremade:Ljava/util/List;
            invoke-static {v10, v1}, $T2S_RULE_NUMBERS_HELPER->premadeIndex(Ljava/util/List;Ljava/lang/Object;)I
            move-result v10
            iput v10, v$contentRegister, $PREMADE_ROW_CONTENT->t2sNumber:I
        """.trimIndent(),
    )
}

/**
 * gw5.i0 resolves the pre-made title string; prefix it with the stored rule
 * number before the row composable receives it.
 */
private fun patchPremadeTitle() {
    val method = T2sPremadeRowContentFingerprint.matchSingle().method
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("$PREMADE_ROW_CONTENT->i0 has no implementation.")
    val getTitleIndex = instructions.indexOfFirst { instruction ->
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == "Ll/p84;" && ref.name == "getTitle"
    }
    if (getTitleIndex < 0) {
        throw PatchException("Could not find the pre-made title lookup in $PREMADE_ROW_CONTENT->i0.")
    }
    val titleResolveIndex = (getTitleIndex until instructions.size).firstOrNull { index ->
        val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == "Ll/am2;" && ref.name == "H" &&
            ref.parameterTypes == listOf("I", "Ll/fn0;") &&
            ref.returnType == "Ljava/lang/String;"
    } ?: throw PatchException("Could not find the pre-made title resolution in $PREMADE_ROW_CONTENT->i0.")
    val moveResultIndex = (titleResolveIndex + 1 until instructions.size).firstOrNull { index ->
        instructions[index].opcode == Opcode.MOVE_RESULT_OBJECT
    } ?: throw PatchException("Could not find the pre-made title result in $PREMADE_ROW_CONTENT->i0.")
    val titleRegister = (instructions[moveResultIndex] as OneRegisterInstruction).registerA
    method.addInstructions(
        moveResultIndex + 1,
        """
            iget v2, p0, $PREMADE_ROW_CONTENT->t2sNumber:I
            invoke-static {v2, v$titleRegister}, $T2S_RULE_NUMBERS_HELPER->prefixed(ILjava/lang/String;)Ljava/lang/String;
            move-result-object v$titleRegister
        """.trimIndent(),
    )
}

/**
 * ta.a creates the HTML text lambda (xw5) for the custom rule row. Swap the
 * constructor for the extension helper, which reproduces the same HTML text
 * and prepends the custom rule number. The remaining ta.a callers (row
 * demos/previews) pass lambdas without a rule and keep the stock text.
 */
private fun patchCustomTextLambda() {
    val method = T2sRuleRowComposableFingerprint.matchSingle().method
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("$RULE_ROW_COMPOSABLE->a has no implementation.")
    val newInstanceIndex = instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.NEW_INSTANCE &&
            ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type == RULE_ROW_TEXT_LAMBDA
    }
    if (newInstanceIndex < 0) {
        throw PatchException("Could not find the rule row text lambda construction in $RULE_ROW_COMPOSABLE->a.")
    }
    val newRegister = (instructions[newInstanceIndex] as? OneRegisterInstruction)?.registerA
        ?: throw PatchException("Could not read the rule row text lambda register in $RULE_ROW_COMPOSABLE->a.")
    val initInstruction = instructions.getOrNull(newInstanceIndex + 1)
        ?: throw PatchException("Missing the rule row text lambda constructor in $RULE_ROW_COMPOSABLE->a.")
    val initRef = (initInstruction as? ReferenceInstruction)?.reference as? MethodReference
    if (initRef == null || initRef.definingClass != RULE_ROW_TEXT_LAMBDA || initRef.name != "<init>" ||
        initRef.parameterTypes != listOf("Ljava/lang/String;", "Ljava/lang/String;")
    ) {
        throw PatchException("Unexpected rule row text lambda constructor in $RULE_ROW_COMPOSABLE->a.")
    }
    val initRegisters = initInstruction as? FiveRegisterInstruction
        ?: throw PatchException("Could not read the rule row text lambda arguments in $RULE_ROW_COMPOSABLE->a.")
    if (initRegisters.registerCount != 3 || initRegisters.registerC != newRegister) {
        throw PatchException("Unexpected rule row text lambda arguments in $RULE_ROW_COMPOSABLE->a.")
    }
    // ta.a constructs xw5(replacement, match) and maps the edit lambda (p2)
    // to v3 at entry, leaving it untouched while the row is composed.
    val replacementRegister = initRegisters.registerD
    val matchRegister = initRegisters.registerE
    method.replaceInstruction(
        newInstanceIndex,
        "invoke-static {v$matchRegister, v$replacementRegister, v3}, " +
            "$T2S_RULE_NUMBERS_HELPER->newCustomTextLambda(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;",
    )
    method.replaceInstruction(
        newInstanceIndex + 1,
        "move-result-object v$newRegister",
    )
}

@Suppress("unused")
val t2sRuleNumbersPatch = patch(
    name = "Number rules",
    description = "Shows a 1-based numeric order (1., 2., ...) before every rule in the Speaking text process " +
        "list: pre-made rules use their position in the pre-made rule list and custom rules use their position " +
        "in the full custom rule list (matching the rule numbers in the conflict preview), even while the " +
        "search filter is showing a subset.",
    default = true,
) {
    compatibleWith(T2S_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        mutableClassDefBy(PREMADE_ROW_LAMBDA).addPublicInstanceField("t2sPremade", "Ljava/util/List;")
        mutableClassDefBy(PREMADE_ROW_CONTENT).addPublicInstanceField("t2sNumber", "I")

        patchPremadeListCapture()
        patchPremadeRowNumber()
        patchPremadeTitle()
        patchCustomTextLambda()
    }
}

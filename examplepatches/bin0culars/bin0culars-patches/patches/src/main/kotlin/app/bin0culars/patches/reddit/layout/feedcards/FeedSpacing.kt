package app.bin0culars.patches.reddit.layout.feedcards

import app.bin0culars.patches.reddit.layout.glassnav.fillBridge
import app.bin0culars.patches.reddit.layout.glassnav.toSmali
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val FEED_TYPE_CLASS = "Lcom/reddit/feeds/data/FeedType;"
private const val ARRANGEMENT_DEFAULT_BIT = 0x10

internal fun hookFeedSpacing() {
    val match = FeedLazyColumnFingerprint.match()
    val method = match.method
    val callMatch = match.instructionMatches[1]
    val callIndex = callMatch.index
    val callInst = callMatch.instruction as? RegisterRangeInstruction
        ?: throw PatchException("LazyColumn call is not a RegisterRangeInstruction")
    val modReg = callInst.startRegister
    val argReg = modReg + 4
    if (argReg > 15) {
        throw PatchException("verticalArrangement register v$argReg exceeds 15")
    }
    val maskReg = modReg + 12
    val instructions = method.instructions
    val argIdx = findLastWriter(instructions, callIndex, argReg)
    val modIdx = findLastWriter(instructions, callIndex, modReg)
    checkModifierBeforeArg(modIdx, argIdx)
    val maskIdx = findLastWriter(instructions, callIndex, maskReg)
    val maskLit = validateSpacingWrites(instructions, argIdx, maskIdx)
    val feedTypeField = findFeedTypeFieldRef(match.classDef)
    val modifierType = callMatch.methodReference.parameterTypes[0].toString()
    val stateType = callMatch.methodReference.parameterTypes[1].toString()
    val stateField = findListStateFieldRef(match.classDef, stateType)
    val arrangementType = callMatch.methodReference.parameterTypes[4].toString()

    // Replace both writes in place so any branch label targeting them stays intact.
    method.replaceInstruction(maskIdx, "const/16 v$maskReg, ${maskLit and ARRANGEMENT_DEFAULT_BIT.inv()}")
    method.replaceInstruction(argIdx, "move-object/from16 v$argReg, p0")
    method.addInstructions(
        argIdx + 1,
        """
            iget-object v$argReg, v$argReg, $stateField
            invoke-static { v$modReg, v$argReg }, $EXTENSION_CLASS->feedListModifier(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$modReg
            check-cast v$modReg, $modifierType
            move-object/from16 v$argReg, p0
            iget-object v$argReg, v$argReg, $feedTypeField
            invoke-static { v$argReg }, $EXTENSION_CLASS->feedArrangement(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$argReg
            check-cast v$argReg, $arrangementType
        """.trimIndent(),
    )
}

private fun findFeedTypeFieldRef(classDef: ClassDef): String =
    findFieldRef(classDef, FEED_TYPE_CLASS)

private fun findListStateFieldRef(classDef: ClassDef, stateType: String): String =
    findFieldRef(classDef, stateType)

private fun findFieldRef(classDef: ClassDef, fieldType: String): String {
    val field = classDef.fields.singleOrNull { it.type == fieldType }
        ?: throw PatchException("Expected exactly one $fieldType field in ${classDef.type}")
    return "${classDef.type}->${field.name}:${field.type}"
}

private fun findLastWriter(instructions: List<Instruction>, beforeIndex: Int, reg: Int): Int =
    (beforeIndex - 1 downTo 0).firstOrNull { idx ->
        val inst = instructions[idx]
        inst is OneRegisterInstruction && inst.opcode.setsRegister() && inst.registerA == reg
    } ?: throw PatchException("Could not find instruction writing v$reg before $beforeIndex")

private fun validateSpacingWrites(instructions: List<Instruction>, argIdx: Int, maskIdx: Int): Int {
    val argInst = instructions[argIdx]
    if (argInst.opcode != Opcode.CONST_4 || (argInst as? NarrowLiteralInstruction)?.narrowLiteral != 0) {
        throw PatchException("Expected const/4 0 for verticalArrangement at $argIdx, found ${argInst.opcode}")
    }
    val maskInst = instructions[maskIdx]
    val maskLit = (maskInst as? NarrowLiteralInstruction)?.narrowLiteral
    if (maskInst.opcode != Opcode.CONST_16 || maskLit == null || (maskLit and ARRANGEMENT_DEFAULT_BIT) == 0) {
        throw PatchException("Expected const/16 with bit 0x10 for \$default at $maskIdx")
    }
    return maskLit
}

private fun checkModifierBeforeArg(modIdx: Int, argIdx: Int) {
    if (modIdx >= argIdx) {
        throw PatchException("Expected modifier write ($modIdx) before verticalArrangement write ($argIdx)")
    }
}

internal fun hookFeedLayoutBridges() {
    val wrapMatch = WrapContentHeightFingerprint.match()
    val wrapRef = wrapMatch.originalMethod
    fillBridge(
        "wrapContentHeight",
        """
            check-cast p0, ${wrapRef.parameterTypes[0]}
            check-cast p1, ${wrapRef.parameterTypes[1]}
            invoke-static { p0, p1, p2 }, ${wrapRef.toSmali()}
            move-result-object p0
            return-object p0
        """,
        extensionClass = EXTENSION_CLASS,
    )
    val biasVerticalClass = BiasVerticalToStringFingerprint.originalClassDef.type
    fillBridge(
        "newBiasVertical",
        """
            new-instance p1, $biasVerticalClass
            invoke-direct { p1, p0 }, $biasVerticalClass-><init>(F)V
            return-object p1
        """,
        extensionClass = EXTENSION_CLASS,
    )
    fillSpacedByBridge()
    fillRequiredHeightBridge(EXTENSION_CLASS, wrapMatch.originalClassDef)
}

internal fun fillRequiredHeightBridge(
    extensionClass: String = EXTENSION_CLASS,
    wrapClass: ClassDef = WrapContentHeightFingerprint.match().originalClassDef,
) {
    val reqHeightRef = RequiredHeightFingerprint.match(wrapClass).originalMethod
    fillBridge(
        "requiredHeight",
        """
            check-cast p0, ${reqHeightRef.parameterTypes[0]}
            invoke-static { p0, p1 }, ${reqHeightRef.toSmali()}
            move-result-object p0
            return-object p0
        """,
        extensionClass = extensionClass,
    )
}

package app.bin0culars.patches.reddit.layout.glassnav

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val BUTTON_TAG = "bottom_nav_button"
private const val STRING_TYPE = "Ljava/lang/String;"
private val TOP_SPACER_BITS = 8f.toRawBits()
private val LABEL_SPACER_BITS = 2f.toRawBits()

private data class ColumnCallSite(
    val callIndex: Int,
    val resultIndex: Int,
    val policyReg: Int,
    val tempReg: Int,
    val arg0Reg: Int,
    val arg1Reg: Int,
    val columnType: String,
)

private data class LabelSpacerSite(
    val insertIndex: Int,
    val modifierReg: Int,
    val returnType: String,
)

private data class RowPolicyRefs(
    val arrangementField: FieldReference,
    val centerVerticallyField: FieldReference,
    val rowClassType: String,
    val rowInit: Method,
)

private fun writesRegister(inst: Instruction, reg: Int): Boolean {
    val target = (inst as? OneRegisterInstruction)?.registerA ?: return false
    return if (inst.opcode.setsWideRegister()) {
        target == reg || target + 1 == reg
    } else {
        inst.opcode.setsRegister() && target == reg
    }
}

private fun findColumnCallSite(method: MutableMethod): ColumnCallSite {
    val instructions = method.instructions
    val tagIdx = stringConstIndex(instructions, BUTTON_TAG)
        .orThrow("Could not find \"$BUTTON_TAG\" in ${method.name}")
    val callIdx = ((tagIdx + 1) until instructions.size).firstOrNull { i ->
        invokeRef(instructions[i], Opcode.INVOKE_STATIC)?.let {
            it.parameterTypes.size == 4 &&
                it.parameterTypes[3].toString() == "I" &&
                it.returnType.startsWith("L")
        } == true
    }.orThrow("Could not find column policy call in ${method.name}")

    val callRef = invokeRef(instructions[callIdx], Opcode.INVOKE_STATIC)!!
    val callRegs = instructions[callIdx].registersUsed
        .takeIf { it.size == 4 }
        .orThrow("Unexpected register count on column policy call in ${method.name}")
    val resultIdx = callIdx + 1
    val resultInst = instructions.getOrNull(resultIdx)
        ?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }
        .orThrow("Expected move-result-object after column policy call in ${method.name}")
    val policyReg = (resultInst as OneRegisterInstruction).registerA
    val tempReg = callRegs[3]
    val nextInst = instructions.getOrNull(resultIdx + 1)
        .orThrow("Missing instruction after column policy move-result-object in ${method.name}")
    nextInst.takeIf { writesRegister(it, tempReg) }
        .orThrow("Temp register v$tempReg is not overwritten after column call in ${method.name}")
    (policyReg <= 15 && tempReg <= 15 && policyReg != tempReg).takeIf { it }.orThrow(
        "Invalid Hook C registers in ${method.name}: policy=v$policyReg, temp=v$tempReg",
    )

    return ColumnCallSite(
        callIndex = callIdx,
        resultIndex = resultIdx,
        policyReg = policyReg,
        tempReg = tempReg,
        arg0Reg = callRegs[0],
        arg1Reg = callRegs[1],
        columnType = callRef.returnType,
    )
}

private fun findSgetFieldBefore(method: MutableMethod, beforeIdx: Int, reg: Int): FieldReference {
    val instructions = method.instructions
    val idx = (beforeIdx - 1 downTo 0).firstOrNull { i ->
        instructions[i].opcode == Opcode.SGET_OBJECT &&
            (instructions[i] as? OneRegisterInstruction)?.registerA == reg
    }.orThrow("Could not find sget-object for v$reg before $beforeIdx in ${method.name}")
    return ((instructions[idx] as? ReferenceInstruction)?.reference as? FieldReference)
        .orThrow("sget-object at $idx lacks FieldReference in ${method.name}")
}

private fun findRowClassAndInit(columnType: String): Pair<ClassDef, Method> {
    val columnInterfaces = classDefBy(columnType).interfaces.toSet()
        .takeIf { it.isNotEmpty() }
        .orThrow("Column policy $columnType implements no interfaces")
    var match: Pair<ClassDef, Method>? = null
    classDefForEach { classDef ->
        if (classDef.type != columnType && classDef.interfaces.containsAll(columnInterfaces)) {
            val init = classDef.directMethods.firstOrNull { m ->
                m.name == "<init>" && m.parameterTypes.size == 2 && m.returnType == "V"
            }
            if (init != null) {
                if (match != null) {
                    throw PatchException(
                        "Multiple row policy classes found: ${match!!.first.type}, ${classDef.type}",
                    )
                }
                match = classDef to init
            }
        }
    }
    return match.orThrow("Could not find row policy class for $columnType")
}

private fun isFloatZeroInit(
    clinitInsts: List<Instruction>,
    sputIdx: Int,
    fieldType: String,
): Boolean {
    val writer = (clinitInsts[sputIdx] as? OneRegisterInstruction)?.registerA?.let { objReg ->
        (sputIdx - 1 downTo 0).firstOrNull { i ->
            val ref = invokeRef(clinitInsts[i], Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE)
            ref != null &&
                ref.definingClass == fieldType &&
                ref.name == "<init>" &&
                ref.returnType == "V" &&
                ref.parameterTypes.singleOrNull()?.toString() == "F" &&
                clinitInsts[i].registersUsed.firstOrNull() == objReg
        }
    }?.let { initIdx ->
        clinitInsts[initIdx].registersUsed.getOrNull(1)?.let { floatReg ->
            (initIdx - 1 downTo 0).firstOrNull { writesRegister(clinitInsts[it], floatReg) }
        }
    }?.let { clinitInsts[it] }
    return writer is NarrowLiteralInstruction && writer.narrowLiteral == 0
}

private fun findCenterVerticallyField(holderType: String, rowP2: String): FieldReference {
    val clinit = classDefBy(holderType).directMethods.firstOrNull { it.name == "<clinit>" }
        .orThrow("Could not find <clinit> in $holderType")
    val clinitInsts = clinit.implementation?.instructions?.toList()
        .orThrow("Missing <clinit> implementation in $holderType")
    return clinitInsts.indices.firstNotNullOfOrNull { i ->
        val inst = clinitInsts[i]
        if (inst.opcode != Opcode.SPUT_OBJECT) return@firstNotNullOfOrNull null
        val fieldRef = (inst as? ReferenceInstruction)?.reference as? FieldReference
            ?: return@firstNotNullOfOrNull null
        val cls = classDefByOrNull(fieldRef.type)
        val hasFloatInit = cls != null &&
            (fieldRef.type == rowP2 || cls.interfaces.contains(rowP2)) &&
            cls.directMethods.any { m ->
                m.name == "<init>" && m.returnType == "V" && m.parameterTypes.singleOrNull()?.toString() == "F"
            }
        val validTarget = fieldRef.definingClass == holderType && hasFloatInit
        if (validTarget && isFloatZeroInit(clinitInsts, i, fieldRef.type)) fieldRef else null
    }.orThrow("Could not find CenterVertically field in $holderType.<clinit>")
}

private fun findLabelSpacerSites(method: MutableMethod): List<LabelSpacerSite> {
    val instructions = method.instructions
    val topSpacerIdx = instructions.indexOfFirst { inst ->
        inst is NarrowLiteralInstruction && inst.narrowLiteral == TOP_SPACER_BITS
    }.takeIf { it >= 0 }.orThrow("Could not find 8f top spacer literal in ${method.name}")

    val heightRef = ((topSpacerIdx + 1) until instructions.size).firstNotNullOfOrNull { i ->
        invokeRef(instructions[i], Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
            ?.takeIf { isObjectReturningCall(it, "F") }
    }.orThrow("Could not find Modifier.height call after 8f literal in ${method.name}")
    val heightRefSmali = heightRef.toSmali()
    val heightReturnType = heightRef.returnType

    val sites = (0 until instructions.size - 2).mapNotNull { i ->
        val litInst = instructions[i]
        if (litInst !is NarrowLiteralInstruction || litInst.narrowLiteral != LABEL_SPACER_BITS) {
            return@mapNotNull null
        }
        val callRef = invokeRef(instructions[i + 1], Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
        val moveInst = instructions[i + 2]
        if (callRef?.toSmali() != heightRefSmali || moveInst.opcode != Opcode.MOVE_RESULT_OBJECT) {
            return@mapNotNull null
        }
        val modReg = (moveInst as OneRegisterInstruction).registerA
        LabelSpacerSite(
            insertIndex = i + 3,
            modifierReg = modReg,
            returnType = heightReturnType,
        )
    }
    return sites.takeIf { it.isNotEmpty() }.orThrow("Could not find 2f label spacer in ${method.name}")
}

private fun fillInlineBridges(
    itemType: String,
    rowPolicyRefs: RowPolicyRefs,
) {
    val stateFactoryRef = findMutableStateFactory()
        .orThrow("Could not find Compose mutableStateOf factory")
    fillBridge(
        "createNavState",
        """
            invoke-static { p0 }, ${stateFactoryRef.toSmali()}
            move-result-object p0
            return-object p0
        """,
    )

    val stringFields = classDefBy(itemType).instanceFields.filter { it.type == STRING_TYPE }.toList()
    val itemLabelField = stringFields.singleOrNull()
        .orThrow("Expected 1 String instance field in $itemType, found ${stringFields.size}")
    fillBridge(
        "navItemLabel",
        """
            check-cast p0, $itemType
            iget-object p0, p0, ${itemLabelField.toSmali()}
            return-object p0
        """,
    )

    fillBridge(
        "newRowPolicy",
        """
            sget-object p0, ${rowPolicyRefs.arrangementField.toSmali()}
            sget-object p1, ${rowPolicyRefs.centerVerticallyField.toSmali()}
            new-instance p2, ${rowPolicyRefs.rowClassType}
            invoke-direct { p2, p0, p1 }, ${rowPolicyRefs.rowInit.toSmali()}
            return-object p2
        """,
    )
}

private fun hookButtonMethod(
    method: MutableMethod,
    columnSite: ColumnCallSite,
    spacerSites: List<LabelSpacerSite>,
) {
    val selectedReg = paramRegisterIndex(method, SELECTED_PARAM_INDEX)
    val edits = mutableListOf<Pair<Int, String>>()

    edits += (columnSite.resultIndex + 1) to """
        move/from16 v${columnSite.tempReg}, p$selectedReg
        invoke-static { v${columnSite.policyReg}, v${columnSite.tempReg} }, $EXTENSION_CLASS->navButtonPolicy(Ljava/lang/Object;Z)Ljava/lang/Object;
        move-result-object v${columnSite.policyReg}
    """.trimIndent()

    for (spacer in spacerSites) {
        edits += spacer.insertIndex to """
            invoke-static/range { v${spacer.modifierReg} .. v${spacer.modifierReg} }, $EXTENSION_CLASS->labelGap(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v${spacer.modifierReg}
            check-cast v${spacer.modifierReg}, ${spacer.returnType}
        """.trimIndent()
    }

    edits += 0 to """
        move-object/from16 v0, p0
        move/from16 v1, p$selectedReg
        invoke-static { v0, v1 }, $EXTENSION_CLASS->onNavButton(Ljava/lang/Object;Z)V
    """.trimIndent()

    for ((index, smali) in edits.sortedByDescending { it.first }) {
        if (index > 0) method.requireNoLabelAt(index)
        method.addInstructions(index, smali)
    }
}

internal fun hookNavInlineLabel() {
    val buttonClass = BottomNavButtonFingerprint.classDef
    val buttonMethods = buttonClass.methods.filter(::isNavButtonVariant)
        .takeIf { it.isNotEmpty() }
        .orThrow("No nav button variants found in ${buttonClass.type}")

    val columnSites = buttonMethods.map(::findColumnCallSite)
    val spacerSites = buttonMethods.map(::findLabelSpacerSites)
    val firstButton = buttonMethods.first()
    val firstColumnSite = columnSites.first()
    val arrangementField = findSgetFieldBefore(firstButton, firstColumnSite.callIndex, firstColumnSite.arg0Reg)
    val alignmentHolderType = findSgetFieldBefore(firstButton, firstColumnSite.callIndex, firstColumnSite.arg1Reg).definingClass
    val (rowClass, rowInit) = findRowClassAndInit(firstColumnSite.columnType)
    val centerVerticallyField = findCenterVerticallyField(alignmentHolderType, rowInit.parameterTypes[1].toString())

    fillInlineBridges(
        itemType = firstButton.parameterTypes[0].toString(),
        rowPolicyRefs = RowPolicyRefs(
            arrangementField = arrangementField,
            centerVerticallyField = centerVerticallyField,
            rowClassType = rowClass.type,
            rowInit = rowInit,
        ),
    )
    hookNavInlineMeasure()
    buttonMethods.indices.forEach { i ->
        hookButtonMethod(buttonMethods[i], columnSites[i], spacerSites[i])
    }
}

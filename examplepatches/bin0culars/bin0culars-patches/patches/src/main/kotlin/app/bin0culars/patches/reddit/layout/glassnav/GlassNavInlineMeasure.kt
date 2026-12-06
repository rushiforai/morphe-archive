package app.bin0culars.patches.reddit.layout.glassnav

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val STRING_TYPE = "Ljava/lang/String;"
private const val LAYOUT_DIRECTION_TYPE = "Landroidx/compose/ui/unit/LayoutDirection;"
private const val LIST_TYPE = "Ljava/util/List;"
private const val ARRAY_LIST_TYPE = "Ljava/util/ArrayList;"
private const val WIDTH_HEIGHT_ERROR = "width and height must be >= 0"
private val POSITIONS_PARAMS = listOf("I", "[I", "[I", "Z")
private val CONSTRAINTS_PARAMS = listOf("I", "I", "I", "I")

private data class HookBSite(
    val hookBIndex: Int,
    val vWidth: Int,
    val vMeasured: Int,
)

private data class MeasureSites(
    val hookAIndex: Int,
    val vWidths: Int,
    val vTotal: Int,
    val vPositions: Int,
    val vItems: Int,
    val hookB: HookBSite,
    val tabLabelField: FieldReference,
)

internal fun invokeRef(inst: Instruction, vararg opcodes: Opcode): MethodReference? =
    if (inst.opcode in opcodes) {
        (inst as? ReferenceInstruction)?.reference as? MethodReference
    } else {
        null
    }

internal fun stringConstIndex(
    instructions: List<Instruction>,
    target: String,
    fromIndex: Int = 0,
): Int? = (fromIndex until instructions.size).firstOrNull { i ->
    val inst = instructions[i]
    val isString = inst.opcode == Opcode.CONST_STRING || inst.opcode == Opcode.CONST_STRING_JUMBO
    isString && ((inst as? ReferenceInstruction)?.reference as? StringReference)?.string == target
}

internal fun MutableMethod.requireNoLabelAt(index: Int) {
    val labels = implementation!!.instructions.getOrNull(index)?.location?.labels
        .orThrow("Missing instruction at index $index in $name")
    if (labels.isNotEmpty()) {
        throw PatchException("Refusing to insert before labelled instruction at $index in $name")
    }
}

private fun findLayoutDirectionIdx(method: MutableMethod, beforeIdx: Int): Int {
    val instructions = method.instructions
    val idx = (beforeIdx - 1 downTo 0).firstOrNull { i ->
        invokeRef(instructions[i], Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE)?.let {
            it.name == "getLayoutDirection" &&
                it.parameterTypes.isEmpty() &&
                it.returnType == LAYOUT_DIRECTION_TYPE
        } == true
    }.orThrow("Could not find getLayoutDirection call before \"$WIDTH_HEIGHT_ERROR\" in ${method.name}")
    instructions.getOrNull(idx + 1)
        ?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }
        .orThrow("Expected move-result-object after getLayoutDirection in ${method.name}")
    return idx
}

private fun findPositionsRegs(method: MutableMethod, afterIdx: Int): Triple<Int, Int, Int> {
    val instructions = method.instructions
    val endIdx = minOf(instructions.lastIndex, afterIdx + 30)
    val positionsIdx = ((afterIdx + 1)..endIdx).firstOrNull { i ->
        invokeRef(instructions[i], Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)?.let {
            it.returnType == "V" && it.parameterTypes.map { p -> p.toString() } == POSITIONS_PARAMS
        } == true
    }.orThrow("Could not find positions call within 30 instructions after getLayoutDirection in ${method.name}")
    val posRegs = instructions[positionsIdx].registersUsed
        .takeIf { it.size >= 3 }
        .orThrow("Unexpected registers on positions call in ${method.name}")
    return Triple(posRegs[0], posRegs[1], posRegs[2])
}

private fun findItemsReg(method: MutableMethod, beforeIdx: Int, vWidths: Int): Int {
    val instructions = method.instructions
    val newArrayIdx = (beforeIdx - 1 downTo 0).firstOrNull { i ->
        val inst = instructions[i]
        inst.opcode == Opcode.NEW_ARRAY &&
            (inst as? TwoRegisterInstruction)?.registerA == vWidths &&
            ((inst as? ReferenceInstruction)?.reference as? TypeReference)?.type == "[I"
    }.orThrow("Could not find widths new-array for v$vWidths in ${method.name}")

    val listSizeIdx = (newArrayIdx - 1 downTo maxOf(0, newArrayIdx - 4)).firstOrNull { i ->
        invokeRef(instructions[i], Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE)?.let {
            it.definingClass == LIST_TYPE &&
                it.name == "size" &&
                it.parameterTypes.isEmpty() &&
                it.returnType == "I"
        } == true
    }.orThrow("Could not find items List.size() before widths new-array in ${method.name}")
    return instructions[listSizeIdx].registersUsed.firstOrNull()
        .orThrow("Could not read items register from List.size() in ${method.name}")
}

private fun findTabLabelField(method: MutableMethod, afterIdx: Int, beforeIdx: Int): FieldReference {
    val instructions = method.instructions
    return ((afterIdx + 1) until beforeIdx).firstNotNullOfOrNull { i ->
        val inst = instructions[i]
        if (inst.opcode == Opcode.IGET_OBJECT) {
            ((inst as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf { it.type == STRING_TYPE }
        } else {
            null
        }
    }.orThrow("Could not find tab label String field in ${method.name}")
}

private fun findHookBSite(method: MutableMethod, widthErrIdx: Int): HookBSite {
    val instructions = method.instructions
    val measureCallIdx = ((widthErrIdx + 1) until instructions.size).firstOrNull { i ->
        invokeRef(instructions[i], Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE)?.let {
            it.parameterTypes.singleOrNull()?.toString() == "J" && it.returnType.startsWith("L")
        } == true
    }.orThrow("Could not find measure call after \"$WIDTH_HEIGHT_ERROR\" in ${method.name}")
    val vMeasurable = instructions[measureCallIdx].registersUsed.firstOrNull()
        .orThrow("Could not read measurable register in ${method.name}")

    val constraintsIdx = (measureCallIdx - 1 downTo widthErrIdx + 1).firstOrNull { i ->
        invokeRef(instructions[i], Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)?.let {
            it.returnType == "J" && it.parameterTypes.map { p -> p.toString() } == CONSTRAINTS_PARAMS
        } == true
    }.orThrow("Could not find Constraints call before measure in ${method.name}")
    val vWidth = instructions[constraintsIdx].registersUsed.firstOrNull()
        .orThrow("Could not read width register from Constraints call in ${method.name}")

    val arrayAddIdx = ((measureCallIdx + 1) until instructions.size).firstOrNull { i ->
        invokeRef(instructions[i], Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)?.let {
            it.definingClass == ARRAY_LIST_TYPE &&
                it.name == "add" &&
                it.parameterTypes.singleOrNull()?.toString() == "Ljava/lang/Object;"
        } == true
    }.orThrow("Could not find ArrayList.add after measure in ${method.name}")
    val vMeasured = instructions[arrayAddIdx].registersUsed.firstOrNull()
        .orThrow("Could not read measured list register in ${method.name}")

    (vWidth <= 15 && vMeasured <= 15).takeIf { it }.orThrow(
        "Hook B registers exceed 15 in ${method.name}: width=v$vWidth, measured=v$vMeasured",
    )
    val checkCastIdx = (widthErrIdx - 1 downTo 0).firstOrNull { i ->
        instructions[i].opcode == Opcode.CHECK_CAST &&
            (instructions[i] as? OneRegisterInstruction)?.registerA == vMeasurable
    }.orThrow("Could not find check-cast for v$vMeasurable before \"$WIDTH_HEIGHT_ERROR\" in ${method.name}")

    return HookBSite(hookBIndex = checkCastIdx + 1, vWidth = vWidth, vMeasured = vMeasured)
}

private fun findMeasureSites(method: MutableMethod): MeasureSites {
    val widthErrIdx = stringConstIndex(method.instructions, WIDTH_HEIGHT_ERROR)
        .orThrow("Could not find \"$WIDTH_HEIGHT_ERROR\" in ${method.name}")
    val getLayoutDirIdx = findLayoutDirectionIdx(method, widthErrIdx)
    val (vTotal, vWidths, vPositions) = findPositionsRegs(method, getLayoutDirIdx)
    val vItems = findItemsReg(method, getLayoutDirIdx, vWidths)
    (vWidths <= 15 && vTotal <= 15 && vPositions <= 15 && vItems <= 15).takeIf { it }.orThrow(
        "Hook A registers exceed 15 in ${method.name}: " +
            "widths=v$vWidths, total=v$vTotal, positions=v$vPositions, items=v$vItems",
    )
    return MeasureSites(
        hookAIndex = getLayoutDirIdx + 2,
        vWidths = vWidths,
        vTotal = vTotal,
        vPositions = vPositions,
        vItems = vItems,
        hookB = findHookBSite(method, widthErrIdx),
        tabLabelField = findTabLabelField(method, getLayoutDirIdx, widthErrIdx),
    )
}

internal fun hookNavInlineMeasure() {
    val measureMethod = BottomNavRowHeightFingerprint.method
    val sites = findMeasureSites(measureMethod)
    fillBridge(
        "tabLabel",
        """
            check-cast p0, ${sites.tabLabelField.definingClass}
            iget-object p0, p0, ${sites.tabLabelField.toSmali()}
            return-object p0
        """,
    )
    val hookA = sites.hookAIndex to """
        invoke-static { v${sites.vWidths}, v${sites.vTotal}, v${sites.vItems} }, $EXTENSION_CLASS->navItemWidths([IILjava/util/List;)V
        invoke-static { v${sites.vWidths}, v${sites.vPositions}, v${sites.vItems} }, $EXTENSION_CLASS->navRowLayout([I[ILjava/util/List;)V
    """.trimIndent()
    val hookB = sites.hookB.hookBIndex to """
        invoke-static { v${sites.hookB.vWidth}, v${sites.hookB.vMeasured} }, $EXTENSION_CLASS->navItemWidth(ILjava/util/List;)I
        move-result v${sites.hookB.vWidth}
    """.trimIndent()
    for ((index, smali) in listOf(hookA, hookB).sortedByDescending { it.first }) {
        measureMethod.requireNoLabelAt(index)
        measureMethod.addInstructions(index, smali)
    }
}

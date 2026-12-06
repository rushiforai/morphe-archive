package app.bin0culars.patches.reddit.layout.glassnav

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val ROW_HEIGHT_BITS = 50f.toRawBits()

private fun isPaddingCall(inst: Instruction): MethodReference? {
    val ref = ((inst as? ReferenceInstruction)?.reference as? MethodReference)
        ?.takeIf { inst.opcode == Opcode.INVOKE_STATIC_RANGE }
    val p = ref?.parameterTypes?.map { it.toString() }
    val matches = p != null && p.size == 6 && p[0].startsWith("L") &&
        p.subList(1, 5).all { it == "F" } && p[5] == "I" && ref.returnType == p[0]
    return if (matches) ref else null
}

internal fun findPaddingRef(): MethodReference {
    val method = SideNavRailContentFingerprint.method
    val literalIndex = SideNavRailContentFingerprint.instructionMatches.first().index
    return ((literalIndex + 1) until method.instructions.size).firstNotNullOfOrNull { i ->
        isPaddingCall(method.instructions[i])
    }.orThrow("Could not find padding helper method reference")
}

internal fun hookBarModifier(
    method: MutableMethod,
    bottomNavIndex: Int,
) {
    val (surfaceIndex, surfaceInst) = findSurfaceCall(method, bottomNavIndex)
    val vM = surfaceInst.startRegister
    val ref = ((surfaceInst as? ReferenceInstruction)?.reference as? MethodReference)
        .orThrow("Surface call is not a MethodReference")
    val modifierType = ref.parameterTypes.firstOrNull()
        .orThrow("Surface call has no parameters")

    val smali = """
        invoke-static/range { v$vM .. v$vM }, $EXTENSION_CLASS->barModifier(Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object v$vM
        check-cast v$vM, $modifierType
    """.trimIndent()
    method.addInstructions(surfaceIndex, smali)
}

internal fun hookBarRowHeight(fingerprint: Fingerprint, literalMatchIndex: Int) {
    val method = fingerprint.method
    val index = fingerprint.instructionMatches[literalMatchIndex].index
    val register = method.getInstruction<OneRegisterInstruction>(index).registerA
    method.addInstructions(
        index + 1,
        """
            invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->barRowHeight(F)F
            move-result v$register
        """.trimIndent(),
    )
}

internal fun hookNavRowModifier(fingerprint: Fingerprint) {
    val method = fingerprint.method
    val instructions = method.instructions
    val literalIdx = instructions.indexOfFirst { inst ->
        inst is NarrowLiteralInstruction && inst.narrowLiteral == ROW_HEIGHT_BITS
    }.takeIf { it >= 0 }.orThrow("Could not find 50f literal in ${method.name}")
    val callIdx = ((literalIdx + 1) until instructions.size).firstOrNull { i ->
        val inst = instructions[i]
        val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
        inst.opcode == Opcode.INVOKE_STATIC && ref != null && isObjectReturningCall(ref, "F")
    }.orThrow("Could not find height Modifier call after 50f in ${method.name}")
    val callRef = (instructions[callIdx] as ReferenceInstruction).reference as MethodReference
    val moveIdx = callIdx + 1
    val moveInst = instructions.getOrNull(moveIdx)
        ?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }
        .orThrow("Expected move-result-object after height Modifier call in ${method.name}")
    val vR = (moveInst as OneRegisterInstruction).registerA
    val insertIdx = moveIdx + 1
    method.requireNoLabelAt(insertIdx)
    method.addInstructions(
        insertIdx,
        """
            invoke-static/range { v$vR .. v$vR }, $EXTENSION_CLASS->navRowModifier(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$vR
            check-cast v$vR, ${callRef.returnType}
        """.trimIndent(),
    )
}

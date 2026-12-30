import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/** One instruction as text: opcode, every register it names, literal and reference (no branch offsets). */
internal fun Instruction.code(): String = buildString {
    // A goto or const-string may be emitted in a wider form when code moves or the string pool grows.
    append(if (opcode.name.startsWith("goto")) "goto" else opcode.name.removeSuffix("/jumbo"))
    when (val insn = this@code) {
        is FiveRegisterInstruction ->
            append(listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount))
        is RegisterRangeInstruction -> append(" v${insn.startRegister}..+${insn.registerCount}")
        is ThreeRegisterInstruction -> append(" v${insn.registerA} v${insn.registerB} v${insn.registerC}")
        is TwoRegisterInstruction -> append(" v${insn.registerA} v${insn.registerB}")
        is OneRegisterInstruction -> append(" v${insn.registerA}")
    }
    (this@code as? NarrowLiteralInstruction)?.let { append(" #${it.narrowLiteral}") }
    (this@code as? ReferenceInstruction)?.let { append(" ${it.reference}") }
}

/** The method's code. The alignment nops in front of switch and array payloads are left out: they move with the code size. */
internal fun Method.code(): List<String> {
    val insns = instructions()
    return insns.filterIndexed { i, insn ->
        insn.opcode != Opcode.NOP || insns.getOrNull(i + 1)?.opcode?.name?.endsWith("-payload") != true
    }.map { it.code() }
}

/** The index of the instruction the branch at [index] jumps to. */
internal fun branchTargetOf(insns: List<Instruction>, index: Int): Int {
    val offsets = insns.runningFold(0) { at, insn -> at + insn.codeUnits }
    val target = offsets[index] + (insns[index] as OffsetInstruction).codeOffset
    return offsets.indexOf(target).also { check(it in insns.indices) { "branch at $index lands on no instruction" } }
}

/** The indices of the if/goto instructions that jump to [target]. */
internal fun branchesTo(insns: List<Instruction>, target: Int): List<Int> = insns.indices.filter {
    (insns[it].opcode.name.startsWith("if-") || insns[it].opcode.name.startsWith("goto")) && branchTargetOf(insns, it) == target
}

/** The constant of enum [type] this instruction loads, or null. */
internal fun Instruction.enumConstantOf(type: String): String? = if (opcode != Opcode.SGET_OBJECT) null else
    ((this as ReferenceInstruction).reference as? FieldReference)?.takeIf { it.definingClass == type && it.type == type }?.name

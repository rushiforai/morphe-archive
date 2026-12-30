import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * What a method can still do when some calls have a known answer: the instructions it can reach, each
 * with every constant (Int or String) its registers can hold there. A branch on one known value follows
 * one side only; everything else (fields, other calls, parameters) is [UNKNOWN] and follows both.
 *
 * This is how a smoke test checks the effect of a hook instead of its presence: with "is the score
 * hidden" answering true, the code that writes the score must be out of reach. A hook at a check that
 * does not decide anything passes every "the call is there" test and fails this one (FotMob's fixture
 * row, 2026-12-24). An unknown value never hides a path, so the reachable instructions can only be too
 * many, never too few. What a reachable call does with its arguments is not followed: [formats] sees
 * `String.format` with a constant format, [openFormats] lists the calls whose format is not known.
 */
class ConstantFlow(private val insns: List<Instruction>, private val states: Map<Int, Array<Set<Any>>>) {
    val reachable: Set<Int> get() = states.keys

    /** The reachable instructions matching [predicate], by index. */
    fun reaches(predicate: (Instruction) -> Boolean) = reachable.filter { predicate(insns[it]) }.sorted()

    /** Reachable calls of `String.format`, with or without a Locale, whose format can be [format]. */
    fun formats(format: String) = formatCalls { format in it }

    /** Reachable calls of `String.format` with a format this analysis cannot name (a resource, a field). */
    fun openFormats() = formatCalls { UNKNOWN in it }

    private fun formatCalls(test: (Set<Any>) -> Boolean) = reachable.filter { i ->
        val call = insns[i].methodRef() ?: return@filter false
        if (call.definingClass != "Ljava/lang/String;" || call.name != "format") return@filter false
        val position = call.parameterTypes.indexOfFirst { it.toString() == "Ljava/lang/String;" }
        position >= 0 && test(states.getValue(i)[argument(insns[i], position)])
    }.sorted()

    private fun argument(call: Instruction, position: Int) = when (call) {
        is RegisterRangeInstruction -> call.startRegister + position
        is FiveRegisterInstruction -> listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG)[position]
        else -> error("not a call: ${call.opcode}")
    }
}

/** A value the flow knows nothing about. */
private val UNKNOWN = Any()
private val ANYTHING = setOf(UNKNOWN)

/** Follows this method with [answer] as the result of the calls it knows (null: unknown). */
fun Method.constantFlow(answer: (MethodReference) -> Int?): ConstantFlow {
    val impl = implementation ?: error("$definingClass->$name has no implementation")
    val insns = impl.instructions.toList()
    val offsets = IntArray(insns.size)
    var at = 0
    insns.forEachIndexed { i, insn -> offsets[i] = at; at += insn.codeUnits }
    val indexOf = offsets.withIndex().associate { (i, offset) -> offset to i }
    fun target(from: Int, offset: Int) = indexOf[offsets[from] + offset] ?: error("$definingClass->$name: branch from $from to an unknown offset")
    val handlers = List(insns.size) { i ->
        impl.tryBlocks.filter { offsets[i] in it.startCodeAddress until it.startCodeAddress + it.codeUnitCount }
            .flatMap { block -> block.exceptionHandlers.mapNotNull { indexOf[it.handlerCodeAddress] } }
    }

    val states = HashMap<Int, Array<Set<Any>>>()
    val work = ArrayDeque<Int>()
    fun flow(to: Int, state: Array<Set<Any>>) {
        val known = states[to]
        val joined = if (known == null) state.copyOf() else Array(state.size) { r -> known[r] + state[r] }
        if (known == null || !known.contentEquals(joined)) {
            states[to] = joined
            work += to
        }
    }
    flow(0, Array(impl.registerCount) { ANYTHING })
    while (work.isNotEmpty()) {
        val i = work.removeFirst()
        val before = states.getValue(i)
        val insn = insns[i]
        if (insn.opcode.canThrow()) handlers[i].forEach { flow(it, before) }
        val after = before.copyOf()
        step(insn, insns.getOrNull(i - 1), before, after, answer)
        val taken = decided(insn, before)
        when {
            taken == true -> flow(target(i, (insn as OffsetInstruction).codeOffset), after)
            taken == false -> flow(i + 1, after)
            // Behind a test for zero both sides know the answer.
            insn.opcode == Opcode.IF_EQZ || insn.opcode == Opcode.IF_NEZ -> {
                val tested = (insn as OneRegisterInstruction).registerA
                val zero = after.copyOf().also { it[tested] = setOf(0) }
                val other = after.copyOf().also { it[tested] = before[tested] - 0 }
                flow(target(i, (insn as OffsetInstruction).codeOffset), if (insn.opcode == Opcode.IF_EQZ) zero else other)
                flow(i + 1, if (insn.opcode == Opcode.IF_EQZ) other else zero)
            }
            else -> normalSuccessors(insns, i, ::target).forEach { flow(it, after) }
        }
    }
    return ConstantFlow(insns, states)
}

private fun step(
    insn: Instruction, previous: Instruction?, before: Array<Set<Any>>, after: Array<Set<Any>>, answer: (MethodReference) -> Int?,
) {
    if (!insn.opcode.setsRegister() || insn !is OneRegisterInstruction) return
    after[insn.registerA] = when (insn.opcode) {
        Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16 -> setOf((insn as NarrowLiteralInstruction).narrowLiteral)
        Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> setOf(insn.stringRef()!!)
        Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16, Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 ->
            before[(insn as TwoRegisterInstruction).registerB]
        // An object result that is known is null (0), the only constant an object can be here.
        Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT -> previous?.methodRef()?.let(answer)?.let { setOf(it) } ?: ANYTHING
        // Only flips of a boolean, so the set of values stays small.
        Opcode.XOR_INT_LIT8 -> before[(insn as TwoRegisterInstruction).registerB]
            .map { if (it == 0 || it == 1) (it as Int) xor (insn as NarrowLiteralInstruction).narrowLiteral else UNKNOWN }.toSet()
        Opcode.CHECK_CAST -> before[insn.registerA]
        else -> ANYTHING
    }
    if (insn.opcode.setsWideRegister()) after[insn.registerA + 1] = ANYTHING
}

/** Whether the branch [insn] is taken; null when it is no conditional branch or can go both ways. */
private fun decided(insn: Instruction, state: Array<Set<Any>>): Boolean? {
    if (!insn.opcode.name.startsWith("if-")) return null
    fun known(register: Int) = state[register].map { it as? Int ?: return@map null }
    val left = known((insn as OneRegisterInstruction).registerA)
    val right = if (insn is TwoRegisterInstruction) known(insn.registerB) else listOf(0)
    if (null in left || null in right) return null
    val outcomes = left.flatMap { a -> right.map { b -> compare(insn.opcode, a!!, b!!) } }.toSet()
    return outcomes.singleOrNull()
}

private fun compare(op: Opcode, a: Int, b: Int): Boolean? = when (op) {
    Opcode.IF_EQ, Opcode.IF_EQZ -> a == b
    Opcode.IF_NE, Opcode.IF_NEZ -> a != b
    Opcode.IF_LT, Opcode.IF_LTZ -> a < b
    Opcode.IF_GE, Opcode.IF_GEZ -> a >= b
    Opcode.IF_GT, Opcode.IF_GTZ -> a > b
    Opcode.IF_LE, Opcode.IF_LEZ -> a <= b
    else -> null
}

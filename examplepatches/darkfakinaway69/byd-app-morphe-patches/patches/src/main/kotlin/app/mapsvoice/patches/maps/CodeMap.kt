package app.mapsvoice.patches.maps

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.BitSet

/**
 * Where a method's code can go. Patches ask it two things, so that they recognize a place by what Maps does there and
 * not by the order its compiler wrote it in:
 * - [decisions]: which branches decide whether an instruction runs, and [wayAround] it;
 * - [runs]: what the method does from a place on, when a register holds a given number there.
 * Exceptions are not followed.
 */
internal class CodeMap(val owner: ClassDef, val method: Method) {
    val code: List<Instruction> = method.implementation?.instructions?.toList().orEmpty()
    private val address = code.runningFold(0) { at, instruction -> at + instruction.codeUnits }

    /** The instruction a branch goes to when it is taken. */
    private fun jump(index: Int): Int =
        address.binarySearch(address[index] + (code[index] as OffsetInstruction).codeOffset)

    private fun isJump(index: Int) = code[index].opcode in JUMPS

    private fun isBranch(index: Int) = code[index].opcode in BRANCHES

    /** The instructions that can come after this one. */
    private fun next(index: Int): List<Int> = when {
        isJump(index) -> listOf(jump(index))
        isBranch(index) -> listOf(index + 1, jump(index))
        !code[index].opcode.canContinue() -> emptyList()
        else -> listOf(index + 1)
    }.filter { it in code.indices }

    private val reachable = HashMap<Int, BitSet>()

    /** Everything that can run once [start] does, itself included. */
    private fun reach(start: Int): BitSet = reachable.getOrPut(start) {
        val seen = BitSet(code.size)
        val open = ArrayDeque(listOf(start))
        while (open.isNotEmpty()) {
            val at = open.removeLast()
            if (seen[at]) continue
            seen.set(at)
            open += next(at)
        }
        seen
    }

    /** The branches that decide whether [index] runs (one way leads to it, the other doesn't), the closest first. */
    fun decisions(index: Int): List<Int> = code.indices.filter { at ->
        isBranch(at) && next(at).let { ways -> ways.size == 2 && reach(ways[0])[index] != reach(ways[1])[index] }
    }.sortedDescending()

    /** Where the branch at [decision] goes when [index] is not to run. */
    fun wayAround(decision: Int, index: Int): Int = next(decision).single { !reach(it)[index] }

    /** The call whose result [register] still holds at [index], if a call gave it. */
    fun callBehind(register: Int, index: Int): MethodReference? {
        val writer = (index - 1 downTo 1).firstOrNull { code[it].written == register } ?: return null
        return if (code[writer].opcode in RESULTS) code[writer - 1].methodRef() else null
    }

    /** The call whose result the branch at [index] tests. */
    fun testedCall(index: Int): MethodReference? = callBehind((code[index] as OneRegisterInstruction).registerA, index)

    /**
     * Every way through the code from [start] to an end, with [register] holding [value] at the start: the instructions
     * that run, in order. Numbers are followed through constants, moves and additions, so a branch on a known one goes
     * one way; on anything else it goes both. A loop is left once it comes round. Null when there are too many ways.
     */
    fun runs(start: Int, register: Int, value: Int): List<List<Int>>? {
        val finished = mutableListOf<List<Int>>()
        val open = ArrayDeque(listOf(Run(start, emptyList(), mapOf(register to value))))
        while (open.isNotEmpty()) {
            val run = open.removeLast()
            if (run.at !in code.indices || run.at in run.done) {
                finished += run.done
            } else {
                val done = run.done + run.at
                val ways = decided(run.at, run.known)?.let(::listOf) ?: next(run.at)
                if (ways.isEmpty()) finished += done
                val known = learn(run.at, run.known)
                ways.forEach { open += Run(it, done, known) }
            }
            if (finished.size + open.size > MOST_RUNS) return null
        }
        return finished
    }

    private class Run(val at: Int, val done: List<Int>, val known: Map<Int, Int>)

    private fun learn(index: Int, known: Map<Int, Int>): Map<Int, Int> {
        val instruction = code[index]
        val target = instruction.written ?: return known
        val source = (instruction as? TwoRegisterInstruction)?.registerB
        val number = when (instruction.opcode) {
            Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST -> (instruction as NarrowLiteralInstruction).narrowLiteral
            Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16 -> known[source]
            Opcode.ADD_INT_LIT8, Opcode.ADD_INT_LIT16 -> known[source]?.plus((instruction as NarrowLiteralInstruction).narrowLiteral)
            else -> null
        }
        val rest = known - target - (if (instruction.opcode.setsWideRegister()) target + 1 else target)
        return if (number == null) rest else rest + (target to number)
    }

    /** The one way a branch on known numbers goes; null for anything else. */
    private fun decided(index: Int, known: Map<Int, Int>): Int? {
        if (!isBranch(index)) return null
        val instruction = code[index]
        val left = known[(instruction as OneRegisterInstruction).registerA] ?: return null
        val right = if (instruction is TwoRegisterInstruction) known[instruction.registerB] ?: return null else 0
        val taken = when (instruction.opcode) {
            Opcode.IF_EQ, Opcode.IF_EQZ -> left == right
            Opcode.IF_NE, Opcode.IF_NEZ -> left != right
            Opcode.IF_LT, Opcode.IF_LTZ -> left < right
            Opcode.IF_GE, Opcode.IF_GEZ -> left >= right
            Opcode.IF_GT, Opcode.IF_GTZ -> left > right
            Opcode.IF_LE, Opcode.IF_LEZ -> left <= right
            else -> return null
        }
        return if (taken) jump(index) else index + 1
    }

    companion object {
        private const val MOST_RUNS = 2000
        private val RESULTS = setOf(Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_RESULT_WIDE)
        val JUMPS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
        val BRANCHES = setOf(
            Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE,
            Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ,
        )
    }
}

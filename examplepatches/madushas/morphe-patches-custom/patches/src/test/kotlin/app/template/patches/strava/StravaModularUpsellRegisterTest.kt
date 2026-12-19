package app.template.patches.strava

import org.junit.Assert.assertTrue
import org.junit.Test
import app.template.patches.strava.upsell.*

/**
 * Register-definition analysis for the generated modular upsell gate.
 *
 * The ART verifier rejects a method when it reads a register that is not
 * defined on *every* path reaching the read: the register type merges to
 * "Undefined" and the method fails to verify with
 * `type Undefined unexpected as arg to if-eqz/if-nez`. That failure only
 * happens at runtime, when the class is loaded, so it has to be caught here.
 *
 * This is a forward must-defined analysis over the gate's control flow graph:
 * a register is "defined" at an instruction only when every path to that
 * instruction assigns it first.
 */
internal class GateRegisterAnalysis(
    smali: String,
    /**
     * The registers that are parameters of the patched method.
     *
     * The modular dispatcher is an instance method with a single argument
     * (`this` plus the module), so it has exactly p0 and p1. Treating p2-p5
     * as parameters would let a stray read of a non-existent parameter pass
     * this analysis unnoticed.
     */
    private val parameters: Set<String> = setOf("p0", "p1"),
) {

    private val flow = GateControlFlowAnalysis(smali)

    private val instructions: List<GateControlFlowAnalysis.Instruction> = flow.instructions

    /** Registers this instruction assigns. */
    private fun written(instruction: GateControlFlowAnalysis.Instruction): Set<String> {
        val opcode = instruction.opcode
        val writesDestination = opcode.startsWith("const") ||
            opcode.startsWith("move") ||
            opcode == "new-instance" ||
            opcode.startsWith("iget") ||
            opcode.startsWith("iput") ||
            opcode.startsWith("sget") ||
            opcode.startsWith("sput")

        if (!writesDestination) return emptySet()

        val destination = instruction.operands.firstOrNull() ?: return emptySet()
        return setOf(destination)
    }

    /**
     * Registers this instruction reads.
     *
     * Only register operands count. A label (`:morphe_v2`) and a method
     * reference (`Lcom/strava/...;->getElement()...`) can contain something
     * that looks like a register name, and treating those as reads would
     * report phantom undefined registers.
     */
    private fun read(instruction: GateControlFlowAnalysis.Instruction): Set<String> =
        instruction.operands
            .filterNot { it.startsWith(":") }
            .filterNot { "->" in it }
            .flatMap { operand -> REGEX.findAll(operand).map { it.value }.toList() }
            .toSet() - written(instruction)

    /**
     * Registers that are read without being defined on every path.
     */
    fun undefinedReads(): List<String> {
        val definedAt = mutableMapOf<Int, Set<String>>()
        val queued = mutableSetOf<Int>()
        val pending = ArrayDeque<Int>()

        // Parameters are always defined; the gate reads the module from p1.
        fun enqueue(index: Int, defined: Set<String>) {
            val merged = definedAt.getOrElse(index) { defined }
            if (merged == defined && index in definedAt) return
            definedAt[index] = defined
            if (queued.add(index)) pending.addLast(index)
        }

        instructions.firstOrNull()?.let { first ->
            enqueue(first.index, parameters)
        }

        while (pending.isNotEmpty()) {
            val index = pending.removeFirst()
            queued.remove(index)
            val instruction = instructions[index]
            val defined = definedAt[index] ?: continue

            val after = defined + written(instruction)
            flow.successors(instruction).forEach { successor ->
                val successorDefined = when {
                    // A back edge to the entry has to be INTERSECTED with the
                    // entry's incoming state, not replace it: the entry is
                    // only defined by the parameters if every path back into
                    // it still carries them.
                    successor == 0 -> definedAt[successor]
                        ?.let { it intersect after }
                        ?: parameters
                    else -> definedAt[successor]
                }
                if (successorDefined == null) {
                    enqueue(successor, after)
                } else {
                    enqueue(successor, successorDefined intersect after)
                }
            }
        }

        return instructions.flatMap { instruction ->
            val defined = definedAt[instruction.index] ?: return@flatMap emptyList()
            val undefined = read(instruction).filter { it !in defined && it !in parameters }
            undefined.map { "$it in '${instruction.text}'" }
        }
    }

    private companion object {
        val REGEX = Regex("[vp]\\d+")
    }
}

/**
 * The generated gate must never read a register that is undefined on some
 * path: the ART verifier rejects the whole class at load time, which is what
 * made the patched app crash as soon as the modular framework rendered a
 * module.
 */
class StravaModularUpsellRegisterTest {

    @Test
    fun `gate never reads an undefined register`() {
        val smali = buildModularUpsellGateSmali()
        val undefined = GateRegisterAnalysis(smali).undefinedReads()

        assertTrue(
            "gate reads registers that are not defined on every path:\n" +
                undefined.joinToString("\n") { "  $it" },
            undefined.isEmpty(),
        )
    }

    /**
     * The dispatcher only has p0 and p1, so a read of p2 or beyond is a
     * register-reference defect even though the register names look like
     * parameters.
     */
    @Test
    fun `gate never reads a register outside the dispatcher frame`() {
        val smali = buildModularUpsellGateSmali()
        val undefined = GateRegisterAnalysis(smali, parameters = setOf("p0", "p1"))
            .undefinedReads()

        assertTrue(
            "gate reads registers that are not defined on every path:\n" +
                undefined.joinToString("\n") { "  $it" },
            undefined.isEmpty(),
        )
    }

    /**
     * The analysis itself has to notice a parameter that does not exist:
     * without this, a gate that read `p2` would pass because the analysis
     * used to treat p0-p5 as parameters.
     */
    @Test
    fun `the register analysis rejects a read of a non-existent parameter`() {
        // The probe has to be reachable, so it goes in front of the gate:
        // the gate ends with a `return-object`, and code after a return is
        // never executed and therefore never analysed.
        val smali = "if-eqz p2, :morphe_show\n" + buildModularUpsellGateSmali()

        val undefined = GateRegisterAnalysis(smali, parameters = setOf("p0", "p1"))
            .undefinedReads()

        assertTrue(
            "a read of p2 must be reported as undefined, got: $undefined",
            undefined.any { it.startsWith("p2 ") },
        )
    }
}

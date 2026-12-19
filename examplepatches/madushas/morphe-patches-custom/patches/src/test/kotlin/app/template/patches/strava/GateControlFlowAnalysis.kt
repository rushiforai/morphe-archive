package app.template.patches.strava

/**
 * Control-flow analysis for the generated modular upsell gate.
 *
 * The gate is emitted as smali, so its safety properties are properties of the
 * emitted instruction graph, not of its text: a register must be defined on
 * every path that reads it, and a guard must dominate the code it protects.
 * Text assertions cannot see either — moving a `getBoolean()` above its
 * guard leaves every needle in the file intact, and that is exactly the kind
 * of edit that shipped a broken gate twice.
 *
 * This file holds the shared machinery only. The assertions live in the two
 * gate regression files:
 *   - `StravaModularUpsellRegisterTest.kt` — register must-defined analysis
 *   - `StravaModularUpsellRulesTest.kt`    — rule, accessor and veto scoping
 */
internal class GateControlFlowAnalysis(
    private val smali: String,
    /**
     * Labels the gate branches to but does not define itself.
     *
     * `:morphe_show` is supplied by `addInstructionsWithLabels()`. Any OTHER
     * unresolved target is a typo in the emitted smali, and silently treating
     * it as an exit would drop the branch edge from the control-flow graph —
     * under-approximating the CFG and hiding exactly the defects the
     * dominance and register analyses exist to catch.
     */
    private val externalLabels: Set<String> = setOf("morphe_show"),
) {

    internal data class Instruction(
        val index: Int,
        val text: String,
        val opcode: String,
        val operands: List<String>,
        /**
         * The labels that immediately precede this instruction.
         *
         * Several labels can point at the same instruction: the gate emits
         * `:morphe_element5` and `:morphe_no_element` back to back, and both
         * mean "the next instruction". Keeping only the last one silently
         * dropped branch edges from the control-flow graph.
         */
        val labels: List<String>,
    )

    internal val instructions: List<Instruction> = parse()

    private fun parse(): List<Instruction> {
        val parsed = mutableListOf<Instruction>()
        val pendingLabels = mutableListOf<String>()

        smali.lineSequence().forEach { raw ->
            val line = raw.trim()
            if (line.isEmpty() || line.startsWith("#") || line.startsWith(".")) return@forEach

            if (line.startsWith(":")) {
                pendingLabels += line.removePrefix(":").substringBefore(":")
                return@forEach
            }

            val parts = line.split(Regex("\\s+"))
            parsed += Instruction(
                index = parsed.size,
                text = line,
                opcode = parts.first(),
                operands = parts.drop(1).map { it.trimEnd(',') },
                labels = pendingLabels.toList(),
            )
            pendingLabels.clear()
        }

        return parsed
    }

    /** Index of the first instruction carrying [label], or null. */
    internal fun labelIndex(label: String?): Int? {
        if (label == null) return null
        val target = label.removePrefix(":")
        return instructions.indexOfFirst { target in it.labels }.takeIf { it >= 0 }
    }

    /**
     * Successors of an instruction.
     *
     * A branch to a label the gate does not define (`:morphe_show` is supplied
     * by `addInstructionsWithLabels()`) leaves the gate, so it has no
     * successor here.
     */
    internal fun successors(instruction: Instruction): List<Int> = when {
        instruction.opcode == "goto" ->
            listOfNotNull(resolveTarget(instruction.operands.lastOrNull()))
        instruction.opcode.startsWith("if-") -> listOfNotNull(
            resolveTarget(instruction.operands.lastOrNull()),
            (instruction.index + 1).takeIf { it < instructions.size },
        )
        instruction.opcode.startsWith("return") -> emptyList()
        else -> listOfNotNull((instruction.index + 1).takeIf { it < instructions.size })
    }

    /**
     * The instruction a branch points at.
     *
     * `null` means the branch leaves the gate — it targets a known external
     * label. An unknown target is an error, not an exit: a mistyped label
     * would otherwise delete a branch edge from the graph and make the
     * dominance and register analyses report a clean bill of health for a
     * gate that is broken.
     */
    private fun resolveTarget(label: String?): Int? {
        if (label == null) return null
        val target = label.removePrefix(":")
        labelIndex(target)?.let { return it }
        if (target in externalLabels) return null
        throw IllegalStateException("the gate branches to an undefined label: $label")
    }

    internal fun predecessors(instruction: Instruction): List<Int> =
        instructions.filter { instruction.index in successors(it) }.map { it.index }

    /** Instructions reachable from [start], [start] included. */
    internal fun reachableFrom(start: Int): Set<Int> {
        val seen = mutableSetOf(start)
        val queue = ArrayDeque<Int>()
        queue.addLast(start)
        while (queue.isNotEmpty()) {
            val index = queue.removeFirst()
            successors(instructions[index]).forEach { successor ->
                if (seen.add(successor)) queue.addLast(successor)
            }
        }
        return seen
    }

    /**
     * Dominator sets: for every reachable instruction, the instructions that
     * every path to it must pass through.
     */
    internal fun dominators(): Map<Int, Set<Int>> {
        if (instructions.isEmpty()) return emptyMap()
        val entry = instructions.first().index
        val reachable = reachableFrom(entry)
        val dom = mutableMapOf<Int, Set<Int>>()
        dom[entry] = setOf(entry)
        reachable.filter { it != entry }.forEach { dom[it] = reachable }

        var changed = true
        while (changed) {
            changed = false
            reachable.filter { it != entry }.forEach { index ->
                val preds = predecessors(instructions[index]).filter { it in reachable }
                val inherited = if (preds.isEmpty()) {
                    emptySet()
                } else {
                    preds.map { dom.getValue(it) }.reduce { a, b -> a intersect b }
                }
                val updated = inherited + index
                if (dom[index] != updated) {
                    dom[index] = updated
                    changed = true
                }
            }
        }
        return dom
    }

    /** True when every path to [target] passes through [candidate]. */
    internal fun dominates(candidate: Int, target: Int): Boolean =
        dominators()[target]?.contains(candidate) == true
}

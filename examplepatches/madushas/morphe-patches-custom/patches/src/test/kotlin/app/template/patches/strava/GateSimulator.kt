package app.template.patches.strava

/**
 * Interprets the generated modular upsell gate.
 *
 * The gate is emitted as smali, and the properties that matter are behavioural:
 * which preference lookups happen for which module, and whether the module is
 * hidden or shown. Substring assertions cannot see that — moving a
 * `getBoolean()` above its match guard keeps every needle in the file intact,
 * and that edit shipped a gate that hid every module in the app.
 *
 * This simulator executes the emitted instruction stream over a fake module
 * and fake preferences, so the tests can assert:
 *   - a module that matches no rule is shown WITHOUT any preference lookup,
 *   - a type-matched module only consults the per-type veto,
 *   - a name-matched module only consults the global veto,
 *   - a module matching both consults both.
 *
 * The fake module mirrors the real API contract: `getElement()` and
 * `getPage()` walk up to the parent entry and throw when there is none, so
 * the simulator throws too — a gate that reaches a name getter without a
 * parent entry fails the scenario instead of passing silently.
 */
internal class GateSimulator(
    private val smali: String,
) {

    /** Outcome of running the gate. */
    enum class Outcome {
        /** The module is hidden: the gate returned null. */
        HIDDEN,

        /** The module is shown: the gate fell through to the show label. */
        SHOWN,
    }

    /** A fake module with the public accessors the gate calls. */
    class Module(
        val moduleType: String,
        val parentPresent: Boolean = true,
        val elementName: String? = null,
        val pageName: String? = null,
    ) {
        fun getType(): String = moduleType

        fun getParentEntry(): Any? = if (parentPresent) Any() else null

        fun getElement(): String? {
            if (!parentPresent) {
                throw IllegalStateException("getElement() without a parent entry")
            }
            return elementName
        }

        fun getPage(): String? {
            if (!parentPresent) {
                throw IllegalStateException("getPage() without a parent entry")
            }
            return pageName
        }
    }

    /** Fake preferences: a key -> value map, with defaults for missing keys. */
    class Prefs(private val values: Map<String, Boolean> = emptyMap()) {
        /** Every key that was read, in order. */
        val reads: MutableList<String> = mutableListOf()

        fun getBoolean(key: String, defaultValue: Boolean): Boolean {
            reads += key
            return values[key] ?: defaultValue
        }
    }

    private class FakeApplication(val prefs: Prefs) {
        fun getSharedPreferences(name: String, mode: Int): Prefs = prefs
    }

    private class StringBuilderHolder(var value: String = "") {
        fun append(text: String): StringBuilderHolder {
            value += text
            return this
        }

        fun buildString(): String = value
    }

    private val flow = GateControlFlowAnalysis(smali)
    private val registers = mutableMapOf<String, Any?>()
    private var lastResult: Any? = null
    private val prefReads = mutableListOf<String>()

    /** Runs the gate over [module] with [prefs] and returns the outcome. */
    fun run(
        module: Module,
        prefs: Prefs,
        applicationPresent: Boolean = true,
    ): Outcome {
        registers.clear()
        prefReads.clear()
        val app = FakeApplication(prefs)
        registers["p0"] = app
        registers["p1"] = module

        var index = 0
        var steps = 0
        while (index < flow.instructions.size) {
            if (steps++ > 10_000) {
                throw IllegalStateException("the gate did not terminate")
            }
            val instruction = flow.instructions[index]

            when (instruction.opcode) {
                "invoke-static" -> lastResult = if (applicationPresent) app else null
                "invoke-virtual", "invoke-interface", "invoke-direct" ->
                    lastResult = invoke(instruction, module, prefs, app)
                "move-result", "move-result-object" ->
                    registers[instruction.operands[0]] = lastResult
                "move" -> registers[instruction.operands[0]] =
                    registers[instruction.operands[1]]
                "const-string" -> registers[instruction.operands[0]] =
                    instruction.operands[1].removeSurrounding("\"")
                "const/4" -> registers[instruction.operands[0]] =
                    parseInt(instruction.operands[1])
                "new-instance" -> registers[instruction.operands[0]] =
                    StringBuilderHolder()
                "if-eqz" -> {
                    if (isZero(registers[instruction.operands[0]])) {
                        val branch = branchTarget(instruction)
                        if (branch == null) return Outcome.SHOWN
                        index = branch
                        continue
                    }
                }
                // The gate hides a module by returning null and shows it by
                // falling through to the show label. Reporting every
                // `return-object` as HIDDEN would make the simulator agree
                // with a gate that returned a NON-NULL object — which shows
                // the module — so the outcome has to come from the value
                // that is actually returned.
                "return-object" -> {
                    val returned = registers[instruction.operands[0]]
                    return if (isNullReference(returned)) {
                        Outcome.HIDDEN
                    } else {
                        Outcome.SHOWN
                    }
                }
                "goto" -> {
                    val branch = branchTarget(instruction) ?: return Outcome.SHOWN
                    index = branch
                    continue
                }
                else -> throw IllegalStateException(
                    "the gate uses an opcode the simulator does not know: ${instruction.text}",
                )
            }
            index++
        }
        return Outcome.SHOWN
    }

    /** Preference keys read during the last [run]. */
    fun preferenceReads(): List<String> = prefReads.toList()

    /**
     * `if-eqz` treats a null reference and zero as "zero".
     */
    private fun isZero(value: Any?): Boolean = when (value) {
        null -> true
        is Int -> value == 0
        is Boolean -> !value
        else -> false
    }

    /**
     * A reference register holds null when it holds the zero value.
     *
     * The gate hides a module with `const/4 v0, 0x0` followed by
     * `return-object v0`: in dex the integer zero is the null reference.
     */
    private fun isNullReference(value: Any?): Boolean = when (value) {
        null -> true
        is Int -> value == 0
        else -> false
    }

    private fun parseInt(operand: String): Int = when {
        operand.startsWith("0x") -> operand.substring(2).toInt(16)
        else -> operand.toInt()
    }

    /**
     * The target of a branch instruction.
     *
     * `:morphe_show` is not defined inside the gate — `addInstructionsWithLabels()`
     * supplies it — so branching to it leaves the gate, which means "show".
     */
    private fun branchTarget(instruction: GateControlFlowAnalysis.Instruction): Int? {
        val label = instruction.operands.last()
        if (label == ":morphe_show") return null
        val target = flow.labelIndex(label)
            ?: throw IllegalStateException("the gate branches to an unknown label: $label")
        return target
    }

    private fun invoke(
        instruction: GateControlFlowAnalysis.Instruction,
        module: Module,
        prefs: Prefs,
        app: FakeApplication,
    ): Any? {
        val methodRef = instruction.operands.last()
        val args = parseArguments(instruction).map { registers[it] }

        return when {
            methodRef.contains("ActivityThread;->currentApplication") -> app
            methodRef.contains("Application;->getSharedPreferences") -> prefs
            methodRef.contains("GenericLayoutModule;->getType") -> module.getType()
            methodRef.contains("getParentEntry\$modular_framework") ->
                module.getParentEntry()
            methodRef.contains("GenericLayoutModule;->getElement") -> module.getElement()
            methodRef.contains("GenericLayoutModule;->getPage") -> module.getPage()
            methodRef.contains("String;->contains") ->
                (args[0] as String).contains(args[1] as String)
            methodRef.contains("String;->equals") -> args[0] == args[1]
            methodRef.contains("StringBuilder;-><init>") -> {
                val holder = args[0] as StringBuilderHolder
                holder.value = args[1] as String
                null
            }
            methodRef.contains("StringBuilder;->append") ->
                (args[0] as StringBuilderHolder).append(args[1] as String)
            methodRef.contains("StringBuilder;->toString") ->
                (args[0] as StringBuilderHolder).buildString()
            methodRef.contains("SharedPreferences;->getBoolean") -> {
                val key = args[1] as String
                prefReads += key
                prefs.getBoolean(key, asBoolean(args[2]))
            }
            else -> throw IllegalStateException(
                "the gate calls a method the simulator does not know: $methodRef",
            )
        }
    }

    /**
     * Smali passes booleans as int constants (0x0 / 0x1), and the dex
     * verifier accepts an int where a boolean is expected.
     */
    private fun asBoolean(value: Any?): Boolean = when (value) {
        null -> false
        is Boolean -> value
        is Int -> value != 0
        else -> throw IllegalStateException("not a boolean: $value")
    }

    /**
     * The register names an invoke instruction passes.
     *
     * The parser splits on whitespace, so `{v0, v1, v2},` arrives as three
     * separate operands and has to be stitched back together.
     */
    private fun parseArguments(
        instruction: GateControlFlowAnalysis.Instruction,
    ): List<String> {
        val joined = instruction.operands.dropLast(1).joinToString(" ")
            .replace("{", "")
            .replace("}", "")
            .replace(",", " ")
        return joined.split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
    }
}

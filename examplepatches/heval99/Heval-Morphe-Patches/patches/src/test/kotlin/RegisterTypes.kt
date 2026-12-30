import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * The register checks of Android's verifier, for the methods a patch changed: every register an instruction reads holds a
 * value of the right kind (number, wide pair, object) on every path, and an object fits the parameter, field or return
 * type it is used for; a field or array is asked with the instruction for its type, and an object is not used before its
 * constructor ran. A method that breaks them is refused at run time (VerifyError) or, when only the object's class is
 * wrong, does the wrong thing; the build, the patcher and "the call is there" assertions accept it. Typical causes: a hook
 * that overwrites a register the app still needs, or that takes the wrong one.
 *
 * What it cannot name it accepts, so it reports too little, never too much:
 * RegisterTypesTest runs it over whole stock apps, where every report would be a mistake of this class.
 */
internal class RegisterTypes(private val byType: Map<String, ClassDef>) {
    private val THIS = -1

    private sealed interface Value
    /** Never set, or different kinds of value depending on the path. */
    private data object Unusable : Value
    /** The constant 0: a number or null. */
    private data object Zero : Value
    private data object Number : Value
    private data object WideLow : Value
    private data object WideHigh : Value
    /** An object; [type] is null when it is not known. */
    private data class Object(val type: String?) : Value
    /** What new-instance number [at] made, before its constructor ran; [THIS] for the object a constructor is about. */
    private data class Fresh(val type: String, val at: Int) : Value

    /** What is wrong in [method], one line per instruction; empty when Android accepts its registers. */
    fun problems(method: Method): List<String> = Flow(method).run()

    private fun merge(a: Value, b: Value): Value = when {
        a == b -> a
        a is Zero && (b is Number || b is Object) -> b
        b is Zero && (a is Number || a is Object) -> a
        a is Object && b is Object -> Object(commonType(a.type, b.type))
        else -> Unusable
    }

    private fun supers(type: String) = generateSequence(type) { byType[it]?.superclass }

    /** The nearest class of the APK both extend, else null (not known). */
    private fun commonType(a: String?, b: String?): String? {
        if (a == null || b == null || a !in byType || b !in byType) return null
        val ofB = supers(b).toSet()
        return supers(a).firstOrNull { it in ofB && it in byType && !byType.getValue(it).isInterface() }
    }

    private fun ClassDef.isInterface() = AccessFlags.INTERFACE.isSet(accessFlags)

    /** False only when an object of class [actual] certainly cannot be used as [wanted]. */
    private fun fits(actual: String?, wanted: String): Boolean {
        if (actual == null || actual == wanted || wanted == OBJECT) return true
        if (wanted.startsWith("[") || actual.startsWith("[")) {
            if (!actual.startsWith("[")) return false
            if (!wanted.startsWith("[")) return wanted !in byType && Platform.find(wanted)?.isInterface != false
            val (from, to) = actual.drop(1) to wanted.drop(1)
            return from == to || (from[0] in "L[" && to[0] in "L[" && fits(from, to))
        }
        byType[wanted]?.let { return it.isInterface() || wanted in supers(actual) }
        val outside = supers(actual).firstOrNull { it !in byType } ?: return true
        val from = Platform.find(outside) ?: return true
        // A class of the platform never extends one Android does not have; what is not there at all is reported by References.
        val to = Platform.find(wanted) ?: return true
        return to.isInterface || to.isAssignableFrom(from)
    }

    private inner class Flow(private val method: Method) {
        private val insns = method.instructions()
        private val offsets = insns.runningFold(0) { at, insn -> at + insn.codeUnits }
        private val indexOf = insns.indices.associateBy { offsets[it] }
        private val handlers = List(insns.size) { i ->
            method.implementation!!.tryBlocks
                .filter { offsets[i] in it.startCodeAddress until it.startCodeAddress + it.codeUnitCount }
                .flatMap { block -> block.exceptionHandlers.mapNotNull { indexOf[it.handlerCodeAddress] } }
        }
        private val states = HashMap<Int, Array<Value>>()
        private val work = java.util.TreeSet<Int>()
        private val found = sortedMapOf<Int, String>()
        private var at = 0
        private lateinit var state: Array<Value>

        fun run(): List<String> {
            if (insns.isEmpty()) return emptyList()
            flow(0, parameters())
            while (work.isNotEmpty()) {
                at = work.pollFirst()!!
                val before = states.getValue(at)
                if (insns[at].opcode.canThrow()) handlers[at].forEach {
                    if (insns[it].opcode.name.startsWith("move-result")) report("has a handler that starts with a move-result")
                    flow(it, before)
                }
                state = before.copyOf()
                step(insns[at])
                normalSuccessors(insns, at) { from, offset -> indexOf[offsets[from] + offset] ?: error("branch to an unknown offset") }
                    .forEach {
                        if (it != at + 1 && insns[it].opcode.name.startsWith("move-result")) report("jumps onto a move-result")
                        if (insns[it].opcode == Opcode.MOVE_EXCEPTION) report("runs into a move-exception, which only a handler may start with")
                        flow(it, state)
                    }
                if (at == insns.lastIndex && insns[at].opcode.canContinue()) report("runs off the end of the method")
            }
            return found.map { (i, what) -> "${method.definingClass}->${method.name} #$i ${insns[i].opcode.name}: $what" }
        }

        private fun parameters(): Array<Value> {
            val count = method.implementation!!.registerCount
            val values = Array<Value>(count) { Unusable }
            val types = listOfNotNull(method.definingClass.takeUnless { AccessFlags.STATIC.isSet(method.accessFlags) }) +
                method.parameterTypes.map(CharSequence::toString)
            var register = count - types.sumOf(::width)
            if (method.name == "<init>") values[register] = Fresh(method.definingClass, THIS)
            for ((i, type) in types.withIndex()) {
                if (i > 0 || method.name != "<init>") write(values, register, type)
                register += width(type)
            }
            return values
        }

        private fun flow(to: Int, incoming: Array<Value>) {
            val known = states[to]
            val joined = known?.let { Array(it.size) { r -> merge(it[r], incoming[r]) } } ?: incoming.copyOf()
            if (known == null || !known.contentEquals(joined)) {
                states[to] = joined
                work += to
            }
        }

        private fun report(what: String) {
            found.putIfAbsent(at, what)
        }

        private fun width(type: String) = if (type == "J" || type == "D") 2 else 1

        private fun put(values: Array<Value>, register: Int, value: Value) {
            // Half a wide pair is no value.
            if (values[register] == WideHigh && register > 0) values[register - 1] = Unusable
            if (values[register] == WideLow && register + 1 < values.size) values[register + 1] = Unusable
            values[register] = value
        }

        private fun write(values: Array<Value>, register: Int, type: String) {
            when (type[0]) {
                'L', '[' -> put(values, register, Object(type))
                'J', 'D' -> {
                    put(values, register, WideLow)
                    put(values, register + 1, WideHigh)
                }
                else -> put(values, register, Number)
            }
        }

        private fun write(register: Int, type: String) = write(state, register, type)

        private fun number(register: Int) {
            if (state[register] != Zero && state[register] != Number) report("v$register is ${describe(register)}, not a number")
        }

        private fun wide(register: Int) {
            if (state[register] != WideLow || state.getOrNull(register + 1) != WideHigh) report("v$register is ${describe(register)}, not a wide value")
        }

        private fun reference(register: Int, wanted: String? = null) {
            when (val value = state[register]) {
                Zero -> Unit
                is Object -> if (wanted != null && !fits(value.type, wanted)) report("v$register is a ${value.type}, not a $wanted")
                else -> report("v$register is ${describe(register)}, not an object")
            }
        }

        private fun describe(register: Int) = when (val value = state[register]) {
            Unusable -> "not set on every path, or to different kinds of value"
            Zero, Number -> "a number"
            WideLow, WideHigh -> "part of a wide value"
            is Object -> "a ${value.type ?: "object"}"
            is Fresh -> "a ${value.type} whose constructor has not run"
        }

        private fun read(register: Int, type: String) = when (type[0]) {
            'L', '[' -> reference(register, type)
            'J', 'D' -> wide(register)
            else -> number(register)
        }

        private fun arguments(insn: Instruction): List<Int> = when (insn) {
            is RegisterRangeInstruction -> (insn.startRegister until insn.startRegister + insn.registerCount).toList()
            is FiveRegisterInstruction ->
                listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount)
            else -> emptyList()
        }

        private fun invoke(insn: Instruction) {
            val registers = arguments(insn)
            val target = (insn as ReferenceInstruction).reference as? MethodReference
            if (target == null || insn.opcode.name.startsWith("invoke-polymorphic") || insn.opcode.name.startsWith("invoke-custom")) {
                registers.forEach { if (state[it] == Unusable) report("v$it is ${describe(it)}") }
                return
            }
            val types = listOfNotNull(target.definingClass.takeUnless { insn.opcode.name.startsWith("invoke-static") }) +
                target.parameterTypes.map(CharSequence::toString)
            if (types.sumOf(::width) != registers.size) return report("passes ${registers.size} registers to $target")
            var next = 0
            val made = registers.firstOrNull()?.let { state[it] as? Fresh }?.takeIf { insn.opcode.name.startsWith("invoke-direct") && target.name == "<init>" }
            if (made != null) {
                // From here on every register that holds it holds a finished object.
                for (r in state.indices) if (state[r] == made) state[r] = Object(made.type)
            }
            for (type in types) {
                read(registers[next], type)
                next += width(type)
            }
        }

        private fun moveResult(insn: Instruction) {
            val call = insns.getOrNull(at - 1)
            val reference = (call as? ReferenceInstruction)?.reference
            val type = when {
                call == null || !call.opcode.setsResult() -> return report("does not follow a call")
                reference is MethodReference && !call.opcode.name.startsWith("invoke-polymorphic") -> reference.returnType
                reference is TypeReference -> reference.type
                else -> null
            }
            val kind = when (insn.opcode) {
                Opcode.MOVE_RESULT_OBJECT -> "L["
                Opcode.MOVE_RESULT_WIDE -> "JD"
                else -> "ZBSCIF"
            }
            if (type != null && type[0] !in kind) report("takes a $type")
            val register = (insn as OneRegisterInstruction).registerA
            when {
                type != null && type[0] in kind -> write(register, type)
                kind == "L[" -> put(state, register, Object(null))
                else -> write(register, kind.take(1))
            }
        }

        private fun step(insn: Instruction) {
            val op = insn.opcode
            val name = op.name
            val a = (insn as? OneRegisterInstruction)?.registerA ?: -1
            val b = (insn as? TwoRegisterInstruction)?.registerB ?: -1
            val c = (insn as? ThreeRegisterInstruction)?.registerC ?: -1
            val reference = (insn as? ReferenceInstruction)?.reference
            when {
                name.startsWith("invoke") -> invoke(insn)
                name.startsWith("filled-new-array") -> {
                    val element = (reference as TypeReference).type.drop(1)
                    arguments(insn).forEach { read(it, element) }
                }
                name.startsWith("move-result") -> moveResult(insn)
                op == Opcode.MOVE_EXCEPTION -> put(state, a, Object(null))
                name.startsWith("move-object") -> { if (state[b] !is Fresh) reference(b); put(state, a, state[b]) }
                name.startsWith("move-wide") -> { wide(b); write(a, "J") }
                name.startsWith("move") -> { number(b); put(state, a, if (state[b] == Zero) Zero else Number) }
                op == Opcode.RETURN_VOID -> when {
                    method.returnType != "V" -> report("in a method that returns ${method.returnType}")
                    state.any { it == Fresh(method.definingClass, THIS) } -> report("leaves a constructor before super()")
                }
                name.startsWith("return") -> {
                    val kind = when (op) { Opcode.RETURN_OBJECT -> "L["; Opcode.RETURN_WIDE -> "JD"; else -> "ZBSCIF" }
                    if (method.returnType[0] !in kind) report("in a method that returns ${method.returnType}") else read(a, method.returnType)
                }
                name.startsWith("const-wide") -> write(a, "J")
                name.startsWith("const-string") -> write(a, "Ljava/lang/String;")
                op == Opcode.CONST_CLASS -> write(a, "Ljava/lang/Class;")
                name.startsWith("const-method") -> put(state, a, Object(null))
                name.startsWith("const") -> put(state, a, if ((insn as WideLiteralInstruction).wideLiteral == 0L) Zero else Number)
                op == Opcode.CHECK_CAST -> { reference(a); if (state[a] != Zero) write(a, (reference as TypeReference).type) }
                op == Opcode.INSTANCE_OF || op == Opcode.ARRAY_LENGTH -> { reference(b); write(a, "I") }
                op == Opcode.NEW_INSTANCE -> {
                    // What the same instruction made in an earlier round of a loop can no longer be told from the new one.
                    val made = Fresh((reference as TypeReference).type, at)
                    for (r in state.indices) if (state[r] == made) state[r] = Unusable
                    put(state, a, made)
                }
                op == Opcode.NEW_ARRAY -> { number(b); write(a, (reference as TypeReference).type) }
                op == Opcode.FILL_ARRAY_DATA || op == Opcode.THROW || name.startsWith("monitor") -> reference(a)
                op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH -> number(a)
                op == Opcode.IF_EQ || op == Opcode.IF_NE -> if (state[a] is Object || state[b] is Object || state[a] is Fresh || state[b] is Fresh) { reference(a); reference(b) } else { number(a); number(b) }
                op == Opcode.IF_EQZ || op == Opcode.IF_NEZ -> if (state[a] !is Object && state[a] !is Fresh) number(a)
                name.startsWith("if-") -> { number(a); if (b >= 0) number(b) }
                name.startsWith("iget") || name.startsWith("iput") || name.startsWith("sget") || name.startsWith("sput") -> {
                    val field = reference as FieldReference
                    if (field.type[0] !in kindOf(name)) report("asks a ${field.type} field")
                    // A constructor may fill its own class's fields before it calls super().
                    val early = name.startsWith("iput") && state[b] == Fresh(method.definingClass, THIS) && field.definingClass == method.definingClass
                    if (name[0] == 'i' && !early) reference(b, field.definingClass)
                    if (name.startsWith("get", 1)) write(a, field.type) else read(a, field.type)
                }
                name.startsWith("aget") || name.startsWith("aput") -> array(name, a, b, c)
                insn is OffsetInstruction || name == "nop" || name.endsWith("payload") -> Unit
                else -> arithmetic(name, a, b, c)
            }
        }

        private fun array(name: String, a: Int, b: Int, c: Int) {
            reference(b)
            number(c)
            val array = (state[b] as? Object)?.type
            if (array != null && !array.startsWith("[")) report("v$b is a $array, not an array")
            val element = array?.takeIf { it.startsWith("[") }?.drop(1)
            if (element != null && element[0] !in kindOf(name)) report("asks a $array")
            when {
                name.startsWith("aget-object") -> put(state, a, Object(element))
                name.startsWith("aput-object") -> reference(a) // the element's class is checked at run time
                name.startsWith("aget") -> write(a, if (name == "aget-wide") "J" else "I")
                else -> read(a, if (name == "aput-wide") "J" else "I")
            }
        }

        /** The types a field or array instruction is for, by the end of its name. */
        private fun kindOf(name: String) = when (name.substringAfter('-', "")) {
            "wide" -> "JD"
            "object" -> "L["
            "boolean" -> "Z"
            "byte" -> "B"
            "char" -> "C"
            "short" -> "S"
            else -> "IF"
        }

        private fun arithmetic(name: String, a: Int, b: Int, c: Int) {
            fun kind(text: String) = if ("long" in text || "double" in text) "J" else "I"
            val base = name.substringBefore('/')
            when {
                "-to-" in base -> { read(b, kind(base.substringBefore("-to-"))); write(a, kind(base.substringAfter("-to-"))) }
                base.startsWith("neg-") || base.startsWith("not-") -> { read(b, kind(base)); write(a, kind(base)) }
                base.startsWith("cmp") -> { read(b, kind(base)); read(c, kind(base)); write(a, "I") }
                else -> {
                    val shift = base.startsWith("shl-") || base.startsWith("shr-") || base.startsWith("ushr-")
                    val second = if (shift) "I" else kind(base)
                    val twoAddress = name.endsWith("/2addr")
                    read(if (twoAddress) a else b, kind(base))
                    if (twoAddress) read(b, second) else if (c >= 0) read(c, second)
                    write(a, kind(base))
                }
            }
        }
    }

    private companion object {
        const val OBJECT = "Ljava/lang/Object;"
    }
}

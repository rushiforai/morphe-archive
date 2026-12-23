package io.github.jordanwoodson.patches.twitch.shared

/**
 * A small interpreter for the Hermes v99 bytecode the Home probes execute (HomeLiveTabProbe, InterfaceClipNavigationProbe):
 * it runs a function of a bundle's (edited) bytes from its entry, or a slice of one, on JavaScript values reduced to
 * what React Native Home's tab code needs. Whatever the probes don't model is [Opaque]: reading a property of it gives
 * more of it, calling it gives an [Element]. Imports resolve by name ([names]), whichever module they are read from,
 * so a probe never names a Metro module number, a dependency index or an environment slot.
 *
 * A register that was never written fails when it is read, and so does Unreachable (the edits' padding), an opcode
 * the machine doesn't know and a branch on a value it can't decide.
 */
internal object Undefined { override fun toString() = "undefined" }
internal object Hole { override fun toString() = "<hole>" }
internal class JsObject(val props: LinkedHashMap<String, Any?> = linkedMapOf()) {
    constructor(vararg entries: Pair<String, Any?>) : this(linkedMapOf(*entries))
    operator fun get(key: String): Any? = if (props.containsKey(key)) props[key] else Undefined
    override fun toString() = "$props"
}
internal class JsArray(val items: MutableList<Any?>) {
    constructor(vararg items: Any?) : this(items.toMutableList())
    override fun toString() = "$items"
}
/** A function: a double, or a closure of bundle function [id] over [env]. */
internal class Fn(val name: String, val id: Int = -1, val env: Env? = null, val call: (self: Any?, args: List<Any?>) -> Any?) {
    override fun toString() = "fn $name"
}
/** An environment. One with a [label] is a module's, which the probes don't fill: its unset slots read as [Opaque]. */
internal class Env(val parent: Env? = null, val label: String? = null) {
    val slots = mutableMapOf<Int, Any?>()
}
/** A value the probe doesn't model (a module, a hook's result, a style). */
internal class Opaque(val name: String) { override fun toString() = name }
/** What calling an unmodelled function gives: `jsx(type, props)` above all. */
internal class Element(val type: Any?, val props: Any?) { override fun toString() = "<$type>" }

internal class HermesMachine(val bundle: HermesBundle, val bytes: ByteArray) {
    /** Exports by name: a read of `name` from anything unmodelled gives this value. */
    val names = mutableMapOf<String, Any?>()
    /** The function whose instruction is executing, for doubles that keep state per component (the memo cache). */
    var current = -1
        private set
    /** Where the last [run] ended: the stop it reached, or -1 after a Ret. */
    var stopped = -1
        private set
    private val symbols = mutableMapOf<String, Any>()
    private val memo = mutableMapOf<Int, JsArray>()
    val global = JsObject(
        "Object" to JsObject(
            "keys" to Fn("Object.keys") { _, a -> JsArray((a[0] as JsObject).props.keys.toMutableList<Any?>()) },
            "defineProperty" to Fn("Object.defineProperty") { _, a ->
                (a[0] as JsObject).props[a[1].toString()] = (a[2] as JsObject)["value"]; a[0]
            },
        ),
        "Math" to JsObject("max" to Fn("Math.max") { _, a -> a.maxOf { number(it) }.let { if (it == it.toInt().toDouble()) it.toInt() else it } }),
        "Symbol" to JsObject("for" to Fn("Symbol.for") { _, a -> symbol(a[0].toString()) }),
        "Boolean" to Fn("Boolean") { _, a -> truth(a.getOrElse(0) { Undefined }) },
    )

    init {
        check(LENGTHS.size == 220)
        // React Compiler's memo cache: `c(size)`, one array per component, kept between renders.
        names["c"] = Fn("c") { _, a ->
            val component = current
            memo.getOrPut(component) { JsArray(MutableList(number(a[0]).toInt()) { sentinel }) }
        }
    }

    val sentinel: Any get() = symbol("react.memo_cache_sentinel")
    fun symbol(name: String): Any = symbols.getOrPut(name) { Opaque("Symbol($name)") }
    /** Forgets every component's memo cache, as a fresh mount does. */
    fun unmount() = memo.clear()
    fun memoCache(function: HermesFunction): JsArray? = memo[function.id]

    fun truth(v: Any?) = !(v == null || v === Undefined || v == false || v == "" || (v is Number && v.toDouble() == 0.0))
    fun same(a: Any?, b: Any?): Boolean = when {
        a is Number && b is Number -> a.toDouble() == b.toDouble()
        a is String || b is String || a is Boolean || b is Boolean -> a == b
        else -> a === b
    }
    private fun nullish(v: Any?) = v == null || v === Undefined
    /** `==` for the values here: null and undefined equal each other only. */
    fun loose(a: Any?, b: Any?) = if (nullish(a) || nullish(b)) nullish(a) && nullish(b) else same(a, b)
    fun number(v: Any?): Double = when (v) {
        is Number -> v.toDouble()
        false, null -> 0.0
        true -> 1.0
        else -> error("not a number: $v")
    }

    fun property(target: Any?, key: Any?): Any? = when (target) {
        is JsObject -> target[key.toString()]
        is JsArray -> when (key) {
            "length" -> target.items.size
            "findIndex" -> Fn("findIndex") { _, a -> target.items.indexOfFirst { truth(call(a[0], Undefined, listOf(it))) } }
            "indexOf" -> Fn("indexOf") { _, a -> target.items.indexOfFirst { same(it, a[0]) } }
            "map" -> Fn("map") { _, a -> JsArray(target.items.map { call(a[0], Undefined, listOf(it)) }.toMutableList()) }
            "filter" -> Fn("filter") { _, a -> JsArray(target.items.filter { truth(call(a[0], Undefined, listOf(it))) }.toMutableList()) }
            "includes" -> Fn("includes") { _, a -> target.items.any { same(it, a[0]) } }
            "slice" -> Fn("slice") { _, a ->
                JsArray(target.items.drop(number(a[0]).toInt()).take(maxOf(0, number(a[1]).toInt() - number(a[0]).toInt())).toMutableList())
            }
            "join" -> Fn("join") { _, a -> target.items.joinToString(a[0].toString()) }
            "sort" -> Fn("sort") { _, a ->
                target.items.sortWith { x, y -> number(call(a[0], Undefined, listOf(x, y))).compareTo(0.0) }
                target
            }
            is Number -> target.items.getOrElse(key.toInt()) { Undefined }.let { if (it === Hole) Undefined else it }
            else -> error("unmodelled array property $key")
        }
        is Opaque, is Element -> names.getOrElse(key.toString()) { Opaque("$target.$key") }
        else -> error("property $key of $target")
    }

    fun setProperty(target: Any?, key: Any?, value: Any?) {
        when (target) {
            is JsObject -> target.props[key.toString()] = value
            is JsArray -> if (key == "length") {
                val length = number(value).toInt()
                while (target.items.size > length) target.items.removeAt(target.items.size - 1)
                while (target.items.size < length) target.items += Hole
            } else {
                val index = number(key).toInt()
                while (target.items.size <= index) target.items += Hole
                target.items[index] = value
            }
            is Opaque, is Element -> Unit
            else -> error("set $key on $target")
        }
    }

    fun call(f: Any?, self: Any?, a: List<Any?>): Any? = when (f) {
        is Fn -> f.call(self, a)
        // Babel's slicedToArray(array, count) is the one unmodelled call that takes an array and a number.
        is Opaque, is Element -> if (a.size == 2 && a[0] is JsArray && a[1] is Number) a[0] else Element(a.getOrNull(0) ?: f, a.getOrNull(1))
        else -> error("call of $f")
    }

    /** A closure of [function] over [env], as CreateClosure makes it. */
    fun closure(function: HermesFunction, env: Env?): Fn =
        Fn("#${function.id} ${function.name}".trim(), function.id, env) { self, a -> run(function, 0, -1, mutableMapOf(), env, a, self) }

    /** Calls [function] from its entry with [env] as the environment it was created in. */
    fun invoke(function: HermesFunction, env: Env?, vararg params: Any?): Any? = closure(function, env).call(Undefined, params.toList())

    /** Every register of [function] as an [Opaque] of its own, for running a slice whose inputs don't matter. */
    fun opaqueRegisters(function: HermesFunction): MutableMap<Int, Any?> =
        (0 until function.frameSize).associateWithTo(mutableMapOf()) { Opaque("r$it") }

    /** [function]'s instructions (from the file as the bundle read it): offset, opcode and operands. */
    fun instructions(function: HermesFunction): List<Instruction> {
        val starts = bundle.controlFlow(function).map { it.first }
        val body = function.body
        return starts.map { at ->
            val opcode = body[at].toInt() and 255
            Instruction(at, opcode, operands(body, at))
        }.also { decoded ->
            // The machine's operand table and the patcher's length table must agree on every instruction.
            decoded.zipWithNext { a, b -> check(a.offset + LENGTHS[a.opcode] == b.offset) { "length of opcode ${a.opcode.toString(16)}" } }
        }
    }

    class Instruction(val offset: Int, val opcode: Int, val operands: IntArray) {
        /** The register this instruction writes, if it writes one: the first operand of everything but jumps and stores. */
        val written: Int? get() = if (opcode in STORES || opcode in 175..219 || SIGNATURES[opcode].firstOrNull() != 'R') null else operands[0]
        /** The registers this instruction names, written or read. */
        val registers: List<Int> get() = SIGNATURES[opcode].indices.filter { SIGNATURES[opcode][it] == 'R' }.map { operands[it] }
    }

    /**
     * Runs [function] from [start] until [stop] (returning undefined) or its Ret, on registers [r], with [env] the
     * environment the function was created in. [params] are its arguments; LoadParam 0 is [self].
     */
    fun run(function: HermesFunction, start: Int, stop: Int, r: MutableMap<Int, Any?>, env: Env?,
            params: List<Any?> = emptyList(), self: Any? = Undefined): Any? = run(function, start, setOf(stop), r, env, params, self)

    /** As above, until the first of [stops]; [stopped] says which. */
    fun run(function: HermesFunction, start: Int, stops: Set<Int>, r: MutableMap<Int, Any?>, env: Env?,
            params: List<Any?> = emptyList(), self: Any? = Undefined): Any? {
        val id = function.id
        val name = function.name.ifEmpty { "anonymous" }
        val b = bytes.copyOfRange(function.offset, function.offset + function.body.size)
        val caller = current
        var pc = start
        var o = IntArray(0)
        fun where() = "$name #$id at ${pc.toString(16)}"
        fun reg(n: Int): Any? {
            check(r.containsKey(o[n])) { "r${o[n]} read before written in ${where()}" }
            return r[o[n]]
        }
        fun set(v: Any?) { r[o[0]] = v }
        fun string(n: Int) = bundle.strings[o[n]]
        fun environment(n: Int) = reg(n) as? Env ?: error("no environment in r${o[n]} in ${where()}")
        fun literal(shape: Int, values: Int) = JsObject(LinkedHashMap<String, Any?>().apply {
            val keys = bundle.objectShapeKeys(shape)
            keys.zip(bundle.literalValues(values, keys.size)).forEach { (k, v) -> put(k.toString(), if (v == Unit) Undefined else v) }
        })
        fun arithmetic(a: Any?, b: Any?, f: (Double, Double) -> Double): Any? =
            if (a is Opaque || b is Opaque || a is Element || b is Element) Opaque("($a ? $b)") else f(number(a), number(b))
        fun ordered(a: Any?, b: Any?, f: (Double, Double) -> Boolean): Boolean {
            check(a !is Opaque && b !is Opaque) { "comparison of an unmodelled value in ${where()}" }
            return f(number(a), number(b))
        }
        fun invoke(callee: Any?, self: Any?, args: List<Any?>): Any? {
            current = id
            return try { call(callee, self, args) } catch (e: IllegalStateException) {
                if (e.message.orEmpty().contains(" at ")) throw e else error("${e.message} in ${where()}")
            } finally { current = id }
        }
        try {
            repeat(1_000_000) {
                if (pc in stops) { stopped = pc; return Undefined }
                check(pc in b.indices) { "ran off $name #$id" }
                val op = b[pc].toInt() and 255
                o = operands(b, pc)
                var next = pc + LENGTHS[op]
                current = id
                when (op) {
                    0x00 -> error("Unreachable executed in ${where()}")
                    0x01, 0x02 -> set(literal(o[1], o[2]))
                    0x05 -> set(JsObject())
                    0x09 -> set(JsArray(MutableList(o[1]) { Hole }))
                    0x10, 0x11 -> set(reg(1))
                    0x13 -> set(!truth(reg(1)))
                    0x16 -> set(loose(reg(1), reg(2)))
                    0x17 -> set(same(reg(1), reg(2)))
                    0x18 -> set(!loose(reg(1), reg(2)))
                    0x19 -> set(!same(reg(1), reg(2)))
                    0x1a -> set(ordered(reg(1), reg(2)) { x, y -> x < y })
                    0x1b -> set(ordered(reg(1), reg(2)) { x, y -> x <= y })
                    0x1c -> set(ordered(reg(1), reg(2)) { x, y -> x > y })
                    0x1d -> set(ordered(reg(1), reg(2)) { x, y -> x >= y })
                    0x1e, 0x1f -> set(arithmetic(reg(1), reg(2)) { x, y -> x + y })
                    0x21, 0x22 -> set(arithmetic(reg(1), reg(2)) { x, y -> x * y })
                    0x25 -> set(arithmetic(reg(1), reg(2)) { x, y -> x % y })
                    0x26, 0x27 -> set(arithmetic(reg(1), reg(2)) { x, y -> x - y })
                    0x2e -> set(number(reg(1)) + 1)
                    0x2f -> set(number(reg(1)) - 1)
                    0x34 -> { var e = env; repeat(o[1]) { e = e?.parent }; set(e ?: error("no parent environment ${o[1]} in ${where()}")) }
                    0x37, 0x39 -> environment(0).slots[o[1]] = reg(2)
                    0x3b, 0x3c -> environment(1).let { e -> set(if (e.slots.containsKey(o[2])) e.slots[o[2]] else e.label?.let { Opaque("$it[${o[2]}]") } ?: Undefined) }
                    0x3d -> set(global)
                    0x40, 0x41 -> set(Env(env))
                    0x44, 0x45, 0x46, 0x48, 0x49 -> set(property(reg(1), string(3)))
                    0x4a, 0x4b -> setProperty(reg(0), string(3), reg(1))
                    0x52 -> { val target = reg(0) as JsObject; target.props[target.props.keys.elementAt(o[2])] = reg(1) }
                    0x58 -> setProperty(reg(0) as JsArray, o[2], reg(1))
                    0x5a -> {
                        val array = reg(0) as JsArray
                        check(o[2] < array.items.size) { "DefineOwnInDenseArray past the length in ${where()}" }
                        array.items[o[2]] = reg(1)
                    }
                    0x5c -> setProperty(reg(0), reg(2), reg(1))
                    0x5d -> set(property(reg(1), reg(2).let { if (it is Number) it.toInt() else it }))
                    0x5e -> set(property(reg(1), o[2]))
                    0x60, 0x61 -> setProperty(reg(0), reg(1), reg(2))
                    0x63 -> { (reg(1) as JsObject).props.remove(reg(2).toString()); set(true) }
                    0x6a -> {
                        // Call: the arguments are the frame's last registers, `this` first.
                        val base = function.frameSize - 8
                        fun frame(n: Int) = r.getOrElse(base - n) { error("r${base - n} read before written in ${where()}") }
                        set(invoke(reg(1), frame(0), (1 until o[2]).map { frame(it) }))
                    }
                    0x6c -> set(invoke(reg(1), reg(2), emptyList()))
                    0x6e -> set(invoke(reg(1), reg(2), listOf(reg(3))))
                    0x6f -> set(invoke(reg(1), reg(2), listOf(reg(3), reg(4))))
                    0x70 -> set(invoke(reg(1), reg(2), listOf(reg(3), reg(4), reg(5))))
                    0x73 -> {
                        // CallBuiltin: arguments as for Call. Object spread is the one the probes meet.
                        check(o[1] == COPY_DATA_PROPERTIES) { "unmodelled builtin ${o[1]} in ${where()}" }
                        val base = function.frameSize - 8
                        val target = r[base - 1] as JsObject
                        target.props.putAll((r[base - 2] as JsObject).props)
                        set(target)
                    }
                    0x76 -> { stopped = -1; return reg(0) }
                    // A function that uses nothing of its scope is made without an environment.
                    0x84 -> set(closure(bundle.functions[o[2]], if (reg(1) === Undefined) null else environment(1)))
                    0x89 -> set(if (o[1] == 0) self else params.getOrElse(o[1] - 1) { Undefined })
                    0x8b, 0x8c -> set(o[1])
                    0x90, 0x91 -> set(string(1))
                    0x93 -> set(Undefined)
                    0x94 -> set(null)
                    0x95 -> set(true)
                    0x96 -> set(false)
                    0x97 -> set(0)
                    0xaf, 0xb0 -> next = pc + o[0]
                    0xb1, 0xb2 -> if (truth(reg(1))) next = pc + o[0]
                    0xb3, 0xb4 -> if (!truth(reg(1))) next = pc + o[0]
                    0xb5, 0xb6 -> if (reg(1) === Undefined) next = pc + o[0]
                    in 184..215 -> {
                        val x = reg(1); val y = reg(2)
                        val taken = when ((op - 184) / 2) {
                            0, 2 -> ordered(x, y) { p, q -> p < q }
                            1, 3 -> !ordered(x, y) { p, q -> p < q }
                            4, 6 -> ordered(x, y) { p, q -> p <= q }
                            5, 7 -> !ordered(x, y) { p, q -> p <= q }
                            8 -> ordered(x, y) { p, q -> p > q }
                            9 -> !ordered(x, y) { p, q -> p > q }
                            10 -> ordered(x, y) { p, q -> p >= q }
                            11 -> !ordered(x, y) { p, q -> p >= q }
                            12 -> loose(x, y)
                            13 -> !loose(x, y)
                            14 -> same(x, y)
                            else -> !same(x, y)
                        }
                        if (taken) next = pc + o[0]
                    }
                    else -> error("unmodelled opcode ${op.toString(16)} in ${where()}")
                }
                pc = next
            }
            error("$name #$id did not finish")
        } finally {
            current = caller
        }
    }

    companion object {
        private const val COPY_DATA_PROPERTIES = 46

        /**
         * The operands of each v99 instruction, by opcode: R a register, 1, 2 and 4 unsigned integers of that many
         * bytes (string IDs, cache indexes, counts), a and A a signed 8- and 32-bit jump offset, i a signed 32-bit
         * integer, d a double, r a 32-bit register. Generated from hermes-dec 0.1.8's hbc99 definitions
         * (BytecodeList.def at bytecode version 99).
         */
        private val SIGNATURES = ("- R22 R44 RR44 RR441 R RR R222 R224 R2 R2 RR RRR RRR RR RR RR rr RR RR RR RR RRR RRR RRR RRR RRR RRR " +
            "RRR RRR RRR RRR RRR RRR RRR RRR RRR RRR RRR RRR RRR RRR RRR RRR RRR RRR RR RR RRR RRR RRRR RR2 R1 RR1 " +
            "RR R1R R2R R1R R2R RR1 RR2 R R RR R1 R4 RR4 4 RR11 RR12 RR14 RR1R4 RR12 RR14 RR12 RR12 RR14 RR14 RR12 " +
            "RR12 RR14 RR14 RR1 RR4 RR1 RR4 RR12 RR14 RR1 RR4 RR1 RR2 RRR1 RRR RR1 RRRR RRR RRR RRRR1 RRR1 RRR RR1R " +
            "RR1R RRRR1 RRRR RRRRR RR1 RR1 RRR RRR1 RRRR RRRRR RRRRRR RRRR RR4 R11 R14 R1 R R RR1 R RR RR R - - 2 " +
            "RRR2 RRR4 RRRR2 RRRR4 RR2 RR4 RR1 RRR1 RRR R1 R4 R1 Ri Rd R2 R4 R2 R4 R R R R R R RR R RR RR RR RR RR " +
            "R4 RRR RRR RR R R RR R444 R4A44 R44A4 RR2 RR4 RR RRR R1 RR a A aR AR aR AR aR AR AR2 aRR ARR aRR ARR " +
            "aRR ARR aRR ARR aRR ARR aRR ARR aRR ARR aRR ARR aRR ARR aRR ARR aRR ARR aRR ARR aRR ARR aRR ARR aRR ARR " +
            "aRR ARR a1R A1R a1R A1R").split(" ").map { if (it == "-") "" else it }
        private fun width(kind: Char) = when (kind) { 'R', '1', 'a' -> 1; '2' -> 2; 'd' -> 8; else -> 4 }
        private val LENGTHS = SIGNATURES.map { signature -> 1 + signature.sumOf { width(it) } }
        /** Instructions whose first operand is a register they read: stores into an environment, an object or an array. */
        private val STORES = setOf(0x37, 0x38, 0x39, 0x3a, 0x4a, 0x4b, 0x4c, 0x4d, 0x4e, 0x4f, 0x50, 0x51, 0x52, 0x53, 0x56, 0x57,
            0x58, 0x59, 0x5a, 0x5b, 0x5c, 0x60, 0x61, 0x62, 0x64, 0x66, 0x67, 0x76, 0x79, 0x7b, 0x7c)

        /** Byte length of [opcode]'s instruction. */
        fun length(opcode: Int): Int = LENGTHS[opcode]

        /** [code] as instructions, which must be whole; for an edit's replacement. */
        fun decode(code: ByteArray): List<Instruction> = buildList {
            var at = 0
            while (at < code.size) {
                val opcode = code[at].toInt() and 255
                check(opcode < SIGNATURES.size && at + LENGTHS[opcode] <= code.size) { "undecodable bytes at $at" }
                add(Instruction(at, opcode, operands(code, at)))
                at += LENGTHS[opcode]
            }
        }

        fun operands(body: ByteArray, at: Int): IntArray {
            val opcode = body[at].toInt() and 255
            check(opcode < SIGNATURES.size) { "unknown opcode $opcode" }
            val signature = SIGNATURES[opcode]
            var cursor = at + 1
            return IntArray(signature.length) { i ->
                val size = width(signature[i])
                val raw = (0 until minOf(size, 4)).fold(0) { v, j -> v or ((body[cursor + j].toInt() and 255) shl (8 * j)) }
                cursor += size
                if (signature[i] == 'a') raw.toByte().toInt() else raw
            }
        }
    }
}

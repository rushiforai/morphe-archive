package io.github.jordanwoodson.patches.shared

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Format
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import io.github.jordanwoodson.patches.shared.compose.AppCode
import io.github.jordanwoodson.patches.shared.settings.requireLocals

/*
 * Register bookkeeping for code inserted into an app's methods: which registers a hook may write without
 * changing what the original code computes, whether a value is still where the hook expects it, and how to
 * reach parameters from instruction forms that only take v0..v15. Every check fails the patch with the
 * app's name (an AppCode) in front, as the apps' match helpers do. Each app's shared/Registers.kt has the
 * same functions without the app argument.
 */

internal val MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

/**
 * Parameters of a method, as registers that fit any instruction form, for code inserted at the method's
 * start. Put [prologue] first: it copies each parameter above v15 into a local.
 */
internal class LowParameters(val prologue: String, private val registers: Map<Int, Int>, private val app: AppCode) {
    /** The register that holds parameter [index] once [prologue] has run. */
    operator fun get(index: Int): Int = registers[index] ?: throw app.error("parameter $index was not asked for")
}

/**
 * [LowParameters] for parameters [indexes] (0 is this in an instance method). At the start of a method no
 * local holds a value yet, so a parameter above v15 is copied into the locals from [firstLocal] up. Fails
 * when the method has too few locals for the copies, which can't happen while every parameter is low.
 */
internal fun MutableMethod.lowParameters(app: AppCode, vararg indexes: Int, firstLocal: Int): LowParameters {
    val static = isStatic()
    var next = firstLocal
    val copies = mutableListOf<String>()
    val registers = indexes.associateWith { index ->
        val register = parameterRegister(index)
        if (register <= 15) return@associateWith register
        val type = if (!static && index == 0) definingClass else parameterTypes[index - if (static) 0 else 1].toString()
        val wide = registerWidth(type) == 2
        val target = next
        next += if (wide) 2 else 1
        copies += when {
            wide -> "move-wide/from16"
            type.startsWith("L") || type.startsWith("[") -> "move-object/from16"
            else -> "move/from16"
        } + " v$target, v$register"
        target
    }
    if (next > firstLocal) {
        requireLocals(next)
        if (next - 1 > 15) throw app.error("$definingClass->$name has no low locals for its parameters")
    }
    return LowParameters(copies.joinToString("\n"), registers, app)
}

/**
 * Fails if a branch, switch or try block jumps to [index]. Code inserted at [index] runs before the
 * instruction there, but a jump to that instruction would skip it.
 */
internal fun MutableMethod.requireNoBranchTo(app: AppCode, index: Int, what: String) {
    if (implementation!!.instructions[index].location.labels.isNotEmpty()) throw app.error("$what is a branch target")
}

/**
 * Whether [register] is dead at [index]: on every path from there (branches, switch cases and the
 * exception handlers of instructions that can throw), the first instruction that uses it only writes it,
 * or the path returns or throws without reading it. Wide uses and read-modify-write forms count as reads.
 */
internal fun MutableMethod.isFreeRegister(index: Int, register: Int): Boolean =
    everyPath(index) { instruction ->
        val used = instruction.registers()
        when {
            register !in used && !(instruction.isWide() && register - 1 in used) -> null
            else -> instruction.writesOnly(register, used)
        }
    }

/**
 * Whether no path from the method's start can [dereference] parameter [register] while it still holds the
 * argument: every path writes it first, or returns or throws without.
 */
internal fun MutableMethod.neverDereferenced(register: Int, dereference: (Instruction) -> Boolean): Boolean =
    everyPath(0) { instruction ->
        when {
            dereference(instruction) -> false
            instruction.writes(register) -> true
            else -> null
        }
    }

/**
 * Walks every path from [index] (branches, switch cases and the exception handlers of instructions that
 * can throw) until [decide] settles it: true ends the path as fine, false fails the walk, null goes on.
 * A path that returns or throws ends fine; one that runs off the code fails. An instruction that throws hasn't
 * written its register, so its handlers are followed even when it settles the path.
 */
private fun MutableMethod.everyPath(index: Int, decide: (Instruction) -> Boolean?): Boolean {
    val instructions = implementation!!.instructions
    val visited = HashSet<Int>()
    val pending = ArrayDeque(listOf(index))
    while (pending.isNotEmpty()) {
        var i = pending.removeLast()
        path@ while (visited.add(i)) {
            val instruction = instructions.getOrNull(i) ?: return false
            val settled = decide(instruction)
            if (settled == false) return false
            if (instruction.opcode.canThrow()) pending += handlers(i)
            if (settled == true) break@path
            val opcode = instruction.opcode
            when {
                opcode == Opcode.PACKED_SWITCH || opcode == Opcode.SPARSE_SWITCH -> {
                    val payload = (instruction as BuilderOffsetInstruction).target.location.instruction as? BuilderSwitchPayload
                        ?: return false
                    payload.switchElements.forEach { pending += it.target.location.index }
                    i++
                }
                instruction is BuilderOffsetInstruction -> {
                    pending += instruction.target.location.index
                    if (opcode == Opcode.GOTO || opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) break@path
                    i++
                }
                !opcode.canContinue() -> break@path
                else -> i++
            }
        }
    }
    return true
}

/** Whether [this] writes [register] without reading it: a single-register write, not wide or in place. */
private fun Instruction.writesOnly(register: Int, used: List<Int>) =
    opcode.setsRegister() && !isWide() && !isInPlace() && opcode != Opcode.CHECK_CAST &&
        (this as OneRegisterInstruction).registerA == register && used.count { it == register } == 1

/** The first instructions of the exception handlers covering the instruction at [index]. */
private fun MutableMethod.handlers(index: Int): List<Int> {
    val address = implementation!!.instructions[index].location.codeAddress
    return implementation!!.tryBlocks
        .filter { address >= it.startCodeAddress && address < it.startCodeAddress + it.codeUnitCount }
        .flatMap { block -> block.exceptionHandlers.map { it.handler.location.index } }
}

internal fun MutableMethod.requireFreeRegister(app: AppCode, index: Int, register: Int, what: String) {
    if (!isFreeRegister(index, register)) throw app.error("can't prove $what register v$register is free")
}

/** A local register below v16 that is dead at [index] and not in [exclude]. */
internal fun MutableMethod.freeRegister(app: AppCode, index: Int, exclude: Collection<Int>, what: String): Int =
    (0 until minOf(localCount(), 16)).firstOrNull { it !in exclude && isFreeRegister(index, it) }
        ?: throw app.error("no free register for $what")

/** Fails if an instruction from [from] up to (not including) [to] writes [register]. */
internal fun MutableMethod.requireUnwritten(app: AppCode, register: Int, from: Int, to: Int, what: String) {
    implementation!!.instructions.subList(from, to).forEach { instruction ->
        if (instruction.writes(register)) throw app.error("$what is overwritten")
    }
}

/**
 * Fails unless [register], set at [from], still holds that value at [to]: nothing in between writes it,
 * and nothing outside that range jumps into it. [requireUnwritten] is the first half alone, for straight
 * code that was matched as a whole.
 */
internal fun MutableMethod.requireKept(app: AppCode, from: Int, to: Int, register: Int, what: String) {
    val instructions = implementation!!.instructions
    for (i in from + 1 until to) {
        if (instructions[i].writes(register)) throw app.error("$what register v$register is overwritten")
    }
    instructions.forEachIndexed { i, instruction ->
        if (i in from..to || instruction !is BuilderOffsetInstruction) return@forEachIndexed
        // A switch points to its table; the table has the cases.
        val table = instruction.target.location.instruction as? BuilderSwitchPayload
        val targets = table?.switchElements?.map { it.target.location.index } ?: listOf(instruction.target.location.index)
        if (targets.any { it in from + 1..to }) throw app.error("$what is reachable without v$register")
    }
    implementation!!.tryBlocks.forEach { block ->
        block.exceptionHandlers.forEach { handler ->
            if (handler.handler.location.index in from + 1..to) {
                throw app.error("$what is reachable from an exception handler")
            }
        }
    }
}

/**
 * The register the instruction at [index] writes without reading it. Nothing else can be using it just before
 * that instruction, so code inserted there may use it. When the instruction can throw, its exception handlers still
 * see the old value, so they must not read it either.
 */
internal fun MutableMethod.overwrittenNext(app: AppCode, index: Int): Int {
    val instruction = implementation!!.instructions[index]
    val written = (instruction as? OneRegisterInstruction)?.registerA
    if (written == null || !instruction.opcode.setsRegister() || instruction.reads(written)) {
        throw app.error("${instruction.opcode} in $definingClass->$name doesn't free a register")
    }
    if (instruction.opcode.canThrow() && !handlers(index).all { isFreeRegister(it, written) }) {
        throw app.error("an exception handler in $definingClass->$name still reads v$written")
    }
    return written
}

/**
 * Follows [register], as it is just before the instruction at [index], back through object moves to the
 * instruction that produced it, and returns that instruction's index and the register it wrote.
 */
internal fun MutableMethod.sourceOf(app: AppCode, register: Int, index: Int): Pair<Int, Int> {
    val code = implementation!!.instructions
    var current = register
    var at = index
    while (true) {
        val wanted = current
        at = (at - 1 downTo 0).firstOrNull { code[it].opcode.setsRegister() && (code[it] as? OneRegisterInstruction)?.registerA == wanted }
            ?: throw app.error("nothing in $definingClass->$name sets v$wanted before instruction $index")
        if (code[at].opcode in MOVES) current = (code[at] as TwoRegisterInstruction).registerB else return at to current
    }
}

/**
 * A plain getter of an object field: `iget-object vX, this, field` and `return-object vX`, nothing else.
 * A hook between the two (at index 1) may replace [value].
 */
internal class FieldGetter(val value: Int, private val thisRegister: Int, private val app: AppCode, private val what: String) {
    /**
     * The register of `this`. Nothing reads it after the field, so a hook may also use it as a scratch
     * register. Fails when the getter read the field into that register, where `this` is gone.
     */
    val self: Int
        get() = if (thisRegister != value) thisRegister else throw app.error("the $what keeps its field in this's register")
}

/** This method as a [FieldGetter], or a failure naming [what] when it has any other shape. */
internal fun MutableMethod.fieldGetter(app: AppCode, what: String): FieldGetter {
    val code = implementation!!.instructions
    if (isStatic() || parameterTypes.isNotEmpty() || code.size != 2 || code[0].opcode != Opcode.IGET_OBJECT ||
        code[1].opcode != Opcode.RETURN_OBJECT
    ) {
        throw app.error("unexpected $what: not a plain field getter")
    }
    val read = code[0] as TwoRegisterInstruction
    if (read.registerB != thisRegister() || (code[1] as OneRegisterInstruction).registerA != read.registerA) {
        throw app.error("unexpected registers in the $what")
    }
    return FieldGetter(read.registerA, thisRegister(), app, what)
}

internal fun Instruction.writes(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val written = (this as? OneRegisterInstruction)?.registerA ?: return false
    return written == register || (opcode.setsWideRegister() && written + 1 == register)
}

/** Whether the instruction reads [register], for the instructions [overwrittenNext] accepts. */
private fun Instruction.reads(register: Int): Boolean = when {
    // check-cast and the 2addr arithmetic read and write vA.
    opcode == Opcode.CHECK_CAST || isInPlace() -> true
    opcode.format == Format.Format35c || opcode.format == Format.Format3rc -> true
    this is ThreeRegisterInstruction -> registerB == register || registerC == register ||
        (opcode.wideFirstSource() && registerB + 1 == register) || (opcode.wideSecondSource() && registerC + 1 == register)
    this is TwoRegisterInstruction -> registerB == register || (opcode.wideFirstSource() && registerB + 1 == register)
    else -> false
}

/** Whether vB is a register pair: moves, conversions from, and arithmetic and comparisons of a long or double. */
private fun Opcode.wideFirstSource() = WIDE_SOURCE.containsMatchIn(name)

/** Whether vC is one: as vB, but a shift takes its distance as an int. */
private fun Opcode.wideSecondSource() = wideFirstSource() && !name.startsWith("sh") && !name.startsWith("ushr")

/** The names with a wide source: not `int-to-long`, whose source is an int, nor `iget-wide` and `aget-wide`. */
private val WIDE_SOURCE = Regex("^(move-wide|(long|double)-to-|cmp[lg]?-(long|double)|[a-z]+-(long|double)(/|$))")

// Opcode.name is the smali mnemonic ("move-wide/from16", "add-int/2addr"), not the enum constant's name.

/** Whether the instruction may use a register pair: any form that mentions a wide, long or double value. */
private fun Instruction.isWide() = opcode.name.let { "wide" in it || "long" in it || "double" in it }

/** Whether the instruction reads the register it writes (the /2addr arithmetic). */
private fun Instruction.isInPlace() = opcode.name.endsWith("/2addr")

private fun Instruction.registers(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

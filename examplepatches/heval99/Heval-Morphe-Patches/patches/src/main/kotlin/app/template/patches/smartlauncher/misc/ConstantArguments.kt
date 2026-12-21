package app.template.patches.smartlauncher.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.builder.instruction.BuilderSwitchElement
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * Smart Launcher keeps its settings in one registry class: its static initializer builds every setting as
 * `new <Setting>(key, default)`, a boolean, int or string holder per key. A setting the app never shows a control for
 * keeps that default forever, so changing the constant argument changes what the app does.
 */

/** The settings registry's static initializer, found by two keys it builds. */
internal object SettingsRegistryFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("pref_calendar_look_ahead_hours", "feedRssBeakyNewsBannerDismissed"),
)

private val NARROW_CONSTS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)

private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.method() = (this as? ReferenceInstruction)?.reference as? MethodReference

/** The argument registers of an invoke (range or not), `this` first. */
internal fun Instruction.argumentRegisters(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

/**
 * The index of the `invoke-direct <init>(String, [valueType])` that builds the setting [key] in the registry: it follows
 * the key's const-string within a few instructions and takes the key's register as its String argument.
 */
internal fun MutableMethod.settingConstructor(key: String, valueType: String, what: String): Int {
    val code = instructions.toList()
    val keys = code.indices.filter { code[it].opcode == Opcode.CONST_STRING && code[it].string() == key }
    if (keys.size != 1) throw PatchException("$what: expected one \"$key\" in $definingClass->$name, found ${keys.size}")
    val at = keys.single()
    val keyRegister = (code[at] as OneRegisterInstruction).registerA
    return (at + 1..minOf(at + 6, code.size - 1)).firstOrNull { index ->
        val ref = code[index].method()
        code[index].opcode == Opcode.INVOKE_DIRECT && ref?.name == "<init>" &&
            ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", valueType) &&
            code[index].argumentRegisters().getOrNull(1) == keyRegister
    } ?: throw PatchException("$what: \"$key\" is not passed to a ($valueType) setting constructor in $definingClass->$name")
}

/**
 * The literal that argument [argument] (0 = `this`) of the invoke at [invokeIndex] holds. Either the nearest earlier
 * write of its register is a narrow const with no branch target in between, or (when a branch lands in between, as for
 * a register R8 sets once and reuses) every write of that register that can reach the call is the same narrow const.
 * Either way the value cannot come from anywhere else.
 */
internal fun MutableMethod.constantArgument(invokeIndex: Int, argument: Int, what: String): Pair<Int, Int> {
    val code = instructions.toList()
    val register = code[invokeIndex].argumentRegisters().getOrNull(argument)
        ?: throw PatchException("$what: the call at $invokeIndex in $definingClass->$name has no argument $argument")
    var index = invokeIndex - 1
    while (index >= 0) {
        val ins = code[index]
        val labels = implementation!!.instructions[index + 1].location.labels
        if (labels.isNotEmpty()) return register to sameConstantBefore(invokeIndex, register, what)
        if (ins is OneRegisterInstruction && ins.opcode.setsRegister() &&
            (ins.registerA == register || (ins.opcode.setsWideRegister() && ins.registerA == register - 1))
        ) {
            val literal = (ins as? NarrowLiteralInstruction)?.narrowLiteral
            if (literal == null || ins.opcode !in NARROW_CONSTS) {
                throw PatchException("$what: v$register is set by ${ins.opcode} before the call in $definingClass->$name, not by a constant")
            }
            return register to literal
        }
        index--
    }
    throw PatchException("$what: no constant feeds v$register of the call at $invokeIndex in $definingClass->$name")
}

/** Index of every branch, goto and switch target, paired with the index of the instruction that jumps there. */
private fun MutableMethod.jumps(): List<Pair<Int, Int>> {
    val code = implementation!!.instructions
    val result = mutableListOf<Pair<Int, Int>>()
    code.forEachIndexed { index, ins ->
        when (ins) {
            is BuilderOffsetInstruction -> result += index to ins.target.location.index
            is BuilderSwitchPayload -> {
                // A payload's targets are relative to its switch; the switch is the jump source.
                val switch = code.indexOfFirst { (it as? BuilderOffsetInstruction)?.target?.location?.index == index }
                if (switch < 0) throw PatchException("${definingClass}->$name: a switch payload has no switch")
                ins.switchElements.forEach { element ->
                    val target = (element as? BuilderSwitchElement)?.target?.location?.index
                        ?: throw PatchException("${definingClass}->$name: unreadable switch target")
                    result += switch to target
                }
            }
        }
    }
    return result
}

/**
 * The literal [register] holds at [invokeIndex] when a branch lands between its last write and the call: with no
 * jump back to the call or before it, only writes earlier in the code can reach the call, so every one of them must be
 * the same narrow const. (R8 sets a register like this once and reuses it; later writes are after the call and harmless.)
 */
private fun MutableMethod.sameConstantBefore(invokeIndex: Int, register: Int, what: String): Int {
    // Parameters arrive set by the caller, so only a local register can be proven this way.
    val parameterRegisters = parameterTypes.sumOf { type -> if (type.toString() in setOf("J", "D")) 2 else 1 } +
        (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1)
    if (register >= implementation!!.registerCount - parameterRegisters) {
        throw PatchException("$what: v$register is a parameter of $definingClass->$name, so its value at the call is not known")
    }
    // Exception handlers are jumps too; a method with none keeps this check simple.
    if (implementation!!.tryBlocks.isNotEmpty()) {
        throw PatchException("$what: $definingClass->$name has try blocks, so v$register's value at the call is not known")
    }
    // A backward jump that lands at or before the call could carry a later write back to it; one that stays after the
    // call cannot.
    val backward = jumps().filter { (from, to) -> to <= from && to <= invokeIndex }
    if (backward.isNotEmpty()) {
        throw PatchException("$what: $definingClass->$name jumps back to before the call, so v$register's value there is not known")
    }
    // A wide write sets its register and the next one.
    val writes = instructions.take(invokeIndex).filter { ins ->
        val a = (ins as? OneRegisterInstruction)?.registerA ?: return@filter false
        ins.opcode.setsRegister() && (a == register || (ins.opcode.setsWideRegister() && a == register - 1))
    }
    if (writes.isEmpty()) throw PatchException("$what: nothing sets v$register before the call in $definingClass->$name")
    val literals = writes.map { ins ->
        if (ins.opcode !in NARROW_CONSTS) {
            throw PatchException("$what: v$register is also set by ${ins.opcode} before the call in $definingClass->$name, so its value is not known")
        }
        (ins as NarrowLiteralInstruction).narrowLiteral
    }.toSet()
    return literals.singleOrNull()
        ?: throw PatchException("$what: v$register is set to ${literals.sorted()} before the call in $definingClass->$name, so its value is not known")
}

/**
 * Makes argument [argument] of the invoke at [invokeIndex] [replacement] instead of [expected]: the register is set to
 * [replacement] right before the call and back to [expected] right after it, so later code that reuses the register
 * still sees the stock constant.
 */
internal fun MutableMethod.replaceConstantArgument(invokeIndex: Int, argument: Int, expected: Int, replacement: Int, what: String) {
    val (register, literal) = constantArgument(invokeIndex, argument, what)
    if (literal != expected) throw PatchException("$what: expected $expected for v$register in $definingClass->$name, found $literal")
    // A jump onto the call would skip the inserted const, and a register passed twice would change both arguments.
    requireNoBranchTargetAt(invokeIndex, what)
    if (instructions.toList()[invokeIndex].argumentRegisters().count { it == register } != 1) {
        throw PatchException("$what: v$register is passed more than once to the call in $definingClass->$name")
    }
    addInstructionsChecked(invokeIndex, "const v$register, $replacement")
    addInstructionsChecked(invokeIndex + 2, "const v$register, $expected")
}

// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.smali.toInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.MethodLocation
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.VariableRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.util.MethodUtil

/**
 * A change to the app, checked but not yet made. The patcher keeps a failed patch's changes, so a patch looks up and
 * checks everything it needs, then [apply]s its edits.
 */
internal fun interface Edit {
    fun apply()
}

/**
 * Inserts [code] before the instruction at [index], once checked:
 * - no branch lands on that instruction, as it would skip the code;
 * - the method has the [locals] registers before p0, v0 on, that the code uses as its own;
 * - the code [assemble]s.
 *
 * The code can jump to `:original`, the instruction it goes before, and to [labels], each an instruction's index now.
 * The edit finds its instructions again when applied, so inserts elsewhere in the method can go before it. Prepare one
 * edit per instruction: another at the same one is refused when applied if it would be skipped or lost its place.
 */
internal fun MutableMethod.insert(
    index: Int,
    code: String,
    locals: Int = 0,
    vararg labels: Pair<String, Int>,
): Edit {
    checkNoBranchTo(index)
    return insertion(index, code, locals, labels.toMap()) { at, targets ->
        checkNoBranchTo(at)
        addInstructions(at, code, *targets)
    }
}

/** [insert] at an instruction branches may land on: they run the code too. */
internal fun MutableMethod.insertOnEveryPath(
    index: Int,
    code: String,
    locals: Int = 0,
): Edit = insertion(index, code, locals, emptyMap()) { at, targets -> addInstructionsAtControlFlowLabel(at, code, *targets) }

private fun MutableMethod.insertion(
    index: Int,
    code: String,
    locals: Int,
    labels: Map<String, Int>,
    add: (Int, Array<ExternalLabel>) -> Unit,
): Edit {
    val place = placeOf(index)
    val available = localRegisters()
    if (available < locals) throw PatchException("$definingClass->$name has $available local registers, $locals are needed")
    // A result or an exception can only be read right after the call or at the start of the handler.
    if (getInstruction(index).opcode in RESULT_READS) throw PatchException("Instruction $index of $definingClass->$name reads a result")
    val places = labels.mapValues { placeOf(it.value) } + ("original" to place)
    assemble(code, places.keys)
    return Edit { add(indexOf(place), places.map { (label, target) -> ExternalLabel(label, indexOf(target)) }.toTypedArray()) }
}

private val RESULT_READS = setOf(Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_EXCEPTION)

/** Puts the one instruction [code], once it [assemble]s, in place of the one at [index], branches to it included. */
internal fun MutableMethod.replace(
    index: Int,
    code: String,
): Edit {
    val place = placeOf(index)
    val replacement = assemble(code).singleOrNull() ?: throw PatchException("More than one instruction for one of $definingClass->$name")
    return Edit { replaceInstruction(indexOf(place), replacement) }
}

/** Removes [count] instructions from the one at [index] on. A branch to one lands on what follows. */
internal fun MutableMethod.remove(
    index: Int,
    count: Int = 1,
): Edit {
    val places = (index until index + count).map(::placeOf)
    return Edit { places.forEach { removeInstruction(indexOf(it)) } }
}

/**
 * Assembles [code], which can jump to [labels], for this method, or throws. Every register must fit the instruction that
 * names it, where Morphe would quietly copy it to another, and be one the method has, which smali doesn't check (nor
 * does this check the second register of a long or double the code only reads). Every extension method called must be
 * there, public and static, with the signature the code names, and get as many registers as that takes.
 */
private fun MutableMethod.assemble(
    code: String,
    labels: Set<String> = emptySet(),
): List<BuilderInstruction> {
    val assembled = try {
        (code + labels.joinToString("") { "\n:$it\nnop" }).toInstructions(this)
    } catch (error: IllegalStateException) {
        throw PatchException("The code for $definingClass->$name doesn't assemble", error)
    }
    val registers = implementation!!.registerCount
    for (instruction in assembled) {
        // A long or double takes the next register too.
        val wide = instruction.opcode.setsWideRegister() || "wide" in instruction.opcode.name
        val pair = if (wide) listOf((instruction as OneRegisterInstruction).registerA + 1) else emptyList()
        if ((instruction.registersUsed + pair).any { it >= registers }) {
            throw PatchException("The code for $definingClass->$name uses a register past its $registers: ${instruction.opcode.name}")
        }
        instruction.getReference<MethodReference>()?.takeIf { it.definingClass.startsWith("Lapp/edbfi/extension/") }?.let {
            extensionMethod(it.smali(), AccessFlags.PUBLIC, AccessFlags.STATIC)
            if (!instruction.fitsStatic(it)) throw PatchException("The code for $definingClass->$name doesn't call ${it.smali()} as it is declared")
        }
    }
    return assembled
}

/** Whether this calls the static [method] as one, with as many registers as its parameters take. */
internal fun Instruction.fitsStatic(method: MethodReference): Boolean = (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) &&
    (this as VariableRegisterInstruction).registerCount == MethodUtil.getParameterRegisterCount(method, true)

/** Where the instruction at [index] is, which stays with it while the method changes elsewhere. */
private fun MutableMethod.placeOf(index: Int): MethodLocation = instructions.getOrNull(index)?.location ?: throw PatchException("$definingClass->$name has no instruction $index")

private fun MutableMethod.indexOf(place: MethodLocation): Int = place.index.takeIf { instructions.getOrNull(it)?.location === place }
    ?: throw PatchException("Another edit of $definingClass->$name took the place of an instruction")

/** Throws if a branch lands on the instruction at [index]. */
internal fun MutableMethod.checkNoBranchTo(index: Int) {
    if (placeOf(index).labels.isNotEmpty()) throw PatchException("A branch lands on instruction $index of $definingClass->$name")
}

/**
 * Gives the method a new body, [code], which must [assemble], with [locals] registers before its parameters. Only for a
 * method no other patch changes, as their edits would go with the old body: this refuses one whose code already calls our
 * extension or changed since this edit was prepared, but can't see an earlier rewrite of a string or an early return.
 */
internal fun MutableMethod.replaceBody(
    code: String,
    locals: Int = 0,
): Edit {
    val changed = PatchException("Another patch changes $definingClass->$name")
    val stock = instructions.toList()
    if (stock.any { it.getReference<MethodReference>()?.definingClass?.startsWith("Lapp/edbfi/") == true }) throw changed
    val body = newMethod(definingClass, name, parameterTypes.map { it.toString() }, returnType, accessFlags, locals, code).implementation
    val replacement = ImmutableMethod(definingClass, name, parameters, returnType, accessFlags, annotations, hiddenApiRestrictions, body).toMutable()
    return Edit {
        val current = mutableClassDefBy(definingClass).methods.singleOrNull { it == this }?.instructions
        if (current?.size != stock.size || current.zip(stock).any { (now, before) -> now !== before }) throw changed
        replacement.putInClass()
    }
}

/** A method for the class [type], of [code], which must [assemble], with [locals] registers before its parameters. */
internal fun newMethod(
    type: String,
    name: String,
    parameters: List<String>,
    returnType: String,
    accessFlags: Int,
    locals: Int,
    code: String,
): MutableMethod {
    val registers = locals + MethodUtil.getParameterRegisterCount(parameters, AccessFlags.STATIC.isSet(accessFlags))
    val types = parameters.map { ImmutableMethodParameter(it, null, null) }
    return ImmutableMethod(type, name, types, returnType, accessFlags, null, null, MutableMethodImplementation(registers)).toMutable().apply {
        assemble(code)
        addInstructions(0, code)
    }
}

/** Adds this [newMethod] to its class, which must not have one of its name and parameters. */
internal fun MutableMethod.addToClass(): Edit {
    val owner = classDefByOrNull(definingClass) ?: throw PatchException("No class $definingClass")
    if (owner.methods.any { it.name == name && it.parameterList == parameterList }) throw PatchException("$definingClass already has $name($parameterList)")
    return Edit { putInClass() }
}

/** Puts this [newMethod] in its class, in place of the one with its signature. */
internal fun MutableMethod.putInClass() = mutableClassDefBy(definingClass).run {
    // The dex writer reads every method; change the direct or virtual set too, in case it was read apart from them.
    for (set in listOf(methods, if (MethodUtil.isDirect(this@putInClass)) directMethods else virtualMethods)) {
        set.remove(this@putInClass)
        set.add(this@putInClass)
    }
}

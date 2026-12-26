// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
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
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.VariableRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.util.MethodUtil

// Each helper here checks its edit, then makes it: a failed patch stops the whole run and no app is written, unless someone
// turned on Morphe desktop's "Continue on error". An edit moves the instructions after it, so a patch looks up all it needs
// of a method first and edits it from its end.

/**
 * Inserts [code] before the instruction at [index], once checked:
 * - no branch lands on that instruction, as it would skip the code;
 * - the method has the [locals] registers before p0, v0 on, that the code uses as its own;
 * - the code [assemble]s.
 *
 * The code can jump to `:original`, the instruction it goes before, and to [labels], each an instruction's index.
 */
internal fun MutableMethod.insert(
    index: Int,
    code: String,
    locals: Int = 0,
    vararg labels: Pair<String, Int>,
) {
    checkNoBranchTo(index)
    addInstructions(index, code, *checkInsertion(index, code, locals, labels.toMap()))
}

/** [insert] at an instruction branches may land on: they run the code too. */
internal fun MutableMethod.insertOnEveryPath(
    index: Int,
    code: String,
    locals: Int = 0,
) = addInstructionsAtControlFlowLabel(index, code, *checkInsertion(index, code, locals, emptyMap()))

/**
 * Puts a value through our code before the instruction at [index]: [call] takes [arguments], as smali lists them, and its
 * result goes in [register], which its last argument came from. A range names any register, which a plain call can't
 * above v15.
 */
internal fun MutableMethod.pass(
    index: Int,
    register: String,
    call: Method,
    arguments: String = "$register .. $register",
) = insert(index, passing(call, arguments, register))

/** [pass] at an instruction branches may land on: they run the code too. */
internal fun MutableMethod.passOnEveryPath(
    index: Int,
    register: String,
    call: Method,
    arguments: String = "$register .. $register",
) = insertOnEveryPath(index, passing(call, arguments, register))

/**
 * Returns from the method before the instruction at [index] if the last call in [code], which uses the method's first
 * [locals] registers, answers true, or an object: a method that returns something returns that answer.
 */
internal fun MutableMethod.returnIf(
    index: Int,
    locals: Int,
    code: String,
) = returnOn("if-eqz", index, locals, code, if (returnType == "V") "return-void" else returnResult(returnType, "v0"))

/** Returns from the void method before the instruction at [index] unless the last call in [code] answers true, or an object. */
internal fun MutableMethod.returnUnless(
    index: Int,
    locals: Int,
    code: String,
) {
    if (returnType != "V") throw PatchException("$definingClass->$name returns $returnType, not void")
    returnOn("if-nez", index, locals, code, "return-void")
}

/** Reads the answer of the last call in [code] into v0, and leaves the method unless [stay] holds for it. */
private fun MutableMethod.returnOn(
    stay: String,
    index: Int,
    locals: Int,
    code: String,
    leave: String,
) {
    if (locals < 1) throw PatchException("The answer needs a register of $definingClass->$name")
    val call = code.trim().substringAfterLast(", ")
    if (returnType != "V" && !call.endsWith(")$returnType")) throw PatchException("$definingClass->$name returns $returnType, unlike $call")
    val read = moveResult(call, "v0")
    if ("wide" in read) throw PatchException("A long or double can't tell whether to leave $definingClass->$name")
    insert(index, "$code\n$read\n$stay v0, :original\n$leave", locals)
}

private fun passing(
    call: Method,
    arguments: String,
    register: String,
): String {
    if (call.parameterTypes.lastOrNull()?.toString() != call.returnType) throw PatchException("${call.smali()} doesn't return the type it takes last")
    return "invoke-static${if (".." in arguments) "/range" else ""} { $arguments }, ${call.smali()}\n${moveResult(call.smali(), register)}"
}

/** Reads the result of [call], which returns something, into [register]. */
internal fun moveResult(
    call: String,
    register: String,
): String = "move-result${suffix(call.substringAfterLast(')'))} $register"

/** Returns [register], which holds a [type]. */
internal fun returnResult(
    type: String,
    register: String,
): String = "return${suffix(type)} $register"

private fun suffix(type: String) = when (type.first()) {
    'V' -> throw PatchException("A void has no result")
    'L', '[' -> "-object"
    'J', 'D' -> "-wide"
    else -> ""
}

/** Checks an insertion and returns the labels its code can jump to. */
private fun MutableMethod.checkInsertion(
    index: Int,
    code: String,
    locals: Int,
    labels: Map<String, Int>,
): Array<ExternalLabel> {
    val available = localRegisters()
    if (available < locals) throw PatchException("$definingClass->$name has $available local registers, $locals are needed")
    // A result or an exception can only be read right after the call or at the start of the handler.
    if (instructionAt(index).opcode in RESULT_READS) throw PatchException("Instruction $index of $definingClass->$name reads a result")
    val targets = labels + ("original" to index)
    assemble(code, targets.keys)
    return targets.map { (label, target) -> ExternalLabel(label, instructionAt(target)) }.toTypedArray()
}

private val RESULT_READS = setOf(Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_EXCEPTION)

/**
 * Puts the one instruction [code], once it [assemble]s, in place of the one at [index], branches to it included. A call in
 * place of a call must return the same type, as the app's code goes on with it.
 */
internal fun MutableMethod.replace(
    index: Int,
    code: String,
) {
    val old = instructionAt(index).getReference<MethodReference>()
    val instruction = assemble(code).singleOrNull() ?: throw PatchException("More than one instruction for one of $definingClass->$name")
    val new = instruction.getReference<MethodReference>()
    if (old != null && new != null && old.returnType != new.returnType) throw PatchException("${new.smali()} doesn't return what ${old.smali()} does")
    replaceInstruction(index, instruction)
}

/**
 * Assembles [code], which can jump to [labels], for this method, or throws. Every register must fit the instruction that
 * names it, where Morphe would quietly copy it to another, and be one the method has, which smali doesn't check (nor
 * does this check the second register of a long or double the code only reads). Every extension method called must be
 * there, public and static, and get as many registers as its parameters take. What the registers hold isn't checked:
 * after changing a facade's parameters, look at each patch that calls it.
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

private fun MutableMethod.instructionAt(index: Int): BuilderInstruction = instructions.getOrNull(index) ?: throw PatchException("$definingClass->$name has no instruction $index")

/** Throws if a branch lands on the instruction at [index]. */
internal fun MutableMethod.checkNoBranchTo(index: Int) {
    if (instructionAt(index).location.labels.isNotEmpty()) throw PatchException("A branch lands on instruction $index of $definingClass->$name")
}

/**
 * Gives the method a new body, [code], which must [assemble], with [locals] registers before its parameters. Only for a
 * method no other patch changes, as their edits would go with the old body: this refuses one whose code already calls our
 * extension, but can't see any other earlier edit.
 */
internal fun MutableMethod.replaceBody(
    code: String,
    locals: Int = 0,
) {
    if (instructions.any { it.getReference<MethodReference>()?.definingClass?.startsWith("Lapp/edbfi/") == true }) {
        throw PatchException("Another patch changes $definingClass->$name")
    }
    val body = newMethod(definingClass, name, parameterTypes.map { it.toString() }, returnType, accessFlags, locals, code).implementation
    ImmutableMethod(definingClass, name, parameters, returnType, accessFlags, annotations, hiddenApiRestrictions, body).toMutable().putInClass()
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
        val body = assemble(code)
        // Only the smali overload binds branch targets to the new method.
        if (body.any { it is OffsetInstruction }) addInstructions(0, code) else addInstructions(0, body)
    }
}

/** Adds this [newMethod] to its class, which must not have one of its name and parameters. */
internal fun MutableMethod.addToClass() {
    val owner = classDefByOrNull(definingClass) ?: throw PatchException("No class $definingClass")
    if (owner.methods.any { it.name == name && it.parameterList == parameterList }) throw PatchException("$definingClass already has $name($parameterList)")
    putInClass()
}

/** Puts this [newMethod] in its class, in place of the one with its signature. */
internal fun MutableMethod.putInClass() = mutableClassDefBy(definingClass).run {
    // The dex writer reads every method; change the direct or virtual set too, in case it was read apart from them.
    for (set in listOf(methods, if (MethodUtil.isDirect(this@putInClass)) directMethods else virtualMethods)) {
        set.remove(this@putInClass)
        set.add(this@putInClass)
    }
}

package io.github.sabopura.violatv.hooks

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.cloneMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** What the layer needs from Morphe. Patches use [host]; tests bring their own. */
interface Host {
    /** The extension or app class [type], or null when neither defines it. */
    fun classDef(type: String): ClassDef?

    /** Puts [replacement] in the place of [original] in its class. */
    fun replaceMethod(original: MutableMethod, replacement: MutableMethod)

    /** The class [type] to change; it must exist. */
    fun mutableClass(type: String): MutableClass
}

val BytecodePatchContext.host: Host
    get() = object : Host {
        override fun classDef(type: String) = classDefByOrNull(type)

        override fun replaceMethod(original: MutableMethod, replacement: MutableMethod) {
            mutableClassDefBy(original.definingClass).methods.apply {
                remove(original)
                add(replacement)
            }
        }

        override fun mutableClass(type: String) = mutableClassDefBy(type)
    }

/**
 * Applies [hook] to [method] and returns the method to use afterwards: hooks that need fresh
 * registers replace the method with a clone, and the old reference is then stale.
 */
fun Host.inject(method: MutableMethod, hook: Hook): MutableMethod = when (hook) {
    is Hook.SkipIf -> skipIf(method, hook)
    is Hook.ReplaceParam -> replaceParam(method, hook)
    is Hook.ReplaceReturn -> replaceReturn(method, hook)
    is Hook.ReplaceResult -> replaceResult(method, hook)
    is Hook.ReplaceCalls -> replaceCalls(method, hook)
}

/** `Lowner;->name(params)returns` taken apart. */
internal class MethodSignature(text: String) {
    val owner: String = text.substringBefore("->")
    val name: String = text.substringAfter("->").substringBefore("(")
    val params: List<String> = PARAMETER.findAll(text.substringAfter("(").substringBefore(")")).map { it.value }.toList()
    val returns: String = text.substringAfter(")")

    fun matches(reference: MethodReference) = reference.definingClass == owner && reference.name == name &&
        reference.parameterTypes.map { it.toString() } == params && reference.returnType == returns
}

private val PARAMETER = Regex("\\[*(?:[ZBCSIJFD]|L[^;]+;)")
private val CALLS = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_STATIC,
    Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_INTERFACE_RANGE, Opcode.INVOKE_STATIC_RANGE)

private fun Host.replaceCalls(method: MutableMethod, hook: Hook.ReplaceCalls): MutableMethod {
    val target = MethodSignature(hook.target)
    val sites = callSites(method, target, hook)
    val static = sites.first().value.opcode.let { it == Opcode.INVOKE_STATIC || it == Opcode.INVOKE_STATIC_RANGE }
    val argTypes = (if (static) emptyList() else listOf(target.owner)) + target.params
    val valueType = target.returns.takeIf { it != "V" }
    val call = resolve(hook.ext, (if (hook.withThis) listOf(method.typeOf(Arg.This, null)) else emptyList()) + argTypes,
        returns = target.returns, valueType = valueType)
    if (call.castBack) throw PatchException("${hook.ext.name} must return ${target.returns} exactly: a cast would need a register")
    if (hook.withThis) return replaceCallsWithThis(method, target, hook, argTypes, call)
    for ((index, instruction) in sites.asReversed()) {
        val registers = when (instruction) {
            is FiveRegisterInstruction -> "{" + instruction.registers().joinToString(", ") { "v$it" } + "}"
            is RegisterRangeInstruction -> "{v${instruction.startRegister} .. v${instruction.startRegister + instruction.registerCount - 1}}"
            else -> throw PatchException("${method.describe()}: instruction $index is not a call")
        }
        val range = if (instruction is RegisterRangeInstruction) "/range" else ""
        val replacement = compileChecked("invoke-static$range $registers, ${call.descriptor}", method).single()
        method.checkInstruction(replacement, writable = emptySet(), frame = null)
        method.replaceInstruction(index, replacement)
    }
    return method
}

private fun callSites(method: MutableMethod, target: MethodSignature, hook: Hook.ReplaceCalls): List<IndexedValue<Instruction>> {
    val sites = method.instructions.withIndex().filter { (_, instruction) ->
        instruction.opcode in CALLS && ((instruction as ReferenceInstruction).reference as? MethodReference)?.let(target::matches) == true
    }.filter { hook.at == null || it.index == hook.at }
    if (sites.isEmpty()) throw PatchException("${method.describe()} has no call of ${hook.target}${hook.at?.let { " at instruction $it" }.orEmpty()}")
    return sites
}

/**
 * [Hook.ReplaceCalls] with the method's receiver first: each call becomes moves of the pristine `this` and the call's
 * own registers into fresh scratch registers, then one range call of ext; the move-result after it stays. A jump to
 * the call lands on the first move.
 */
private fun Host.replaceCallsWithThis(
    method: MutableMethod, target: MethodSignature, hook: Hook.ReplaceCalls, argTypes: List<String>, call: Call,
): MutableMethod {
    val receiver = method.typeOf(Arg.This, null)
    val (clone, frame) = withFreshRegisters(method, receiver.width + argTypes.sumOf { it.width })
    // The clone's prologue moves every instruction down; [Hook.ReplaceCalls.at] counts in the original.
    for ((index, instruction) in callSites(clone, target, hook.copy(at = hook.at?.plus(frame.prologue))).asReversed()) {
        val registers = when (instruction) {
            is FiveRegisterInstruction -> instruction.registers()
            is RegisterRangeInstruction -> instruction.registers()
            else -> throw PatchException("${clone.describe()}: instruction $index is not a call")
        }
        var from = 0
        var to = frame.scratch.first
        val smali = buildString {
            appendLine("move-object/from16 v$to, v${frame.params.first}")
            to += receiver.width
            for (type in argTypes) {
                appendLine("move${type.suffix}/from16 v$to, v${registers[from]}")
                from += type.width
                to += type.width
            }
        }
        if (from != registers.size) throw PatchException("${clone.describe()}: instruction $index passes ${registers.size} registers, not $from")
        val replacement = compileChecked(call.invoke(frame.scratch.first), clone).single()
        clone.checkInstruction(replacement, writable = emptySet(), frame = frame)
        clone.replaceInstruction(index, replacement)
        clone.injectChecked(index, smali, frame.scratch.toSet(), frame, atControlFlowLabel = true)
    }
    return clone
}

private fun Host.skipIf(method: MutableMethod, hook: Hook.SkipIf): MutableMethod {
    // A constructor must call its superclass's before it returns, and the skip returns at entry: ART rejects the class.
    if (method.name == "<init>") throw PatchException("${method.describe()}: SkipIf cannot go into a constructor")
    requireReturn(method, hook.result)
    val argTypes = hook.args.map { method.typeOf(it, valueType = null) }
    val call = resolve(hook.ext, argTypes, returns = "Z", valueType = null)
    val scratchCount = maxOf(argTypes.sumOf { it.width }, method.returnType.width, 1)

    // At entry no local holds a value yet, so every local is free and the p registers are pristine.
    val (target, frame) = if (method.p0 >= scratchCount) {
        method to Frame(scratch = 0 until scratchCount, params = method.p0 until method.registerCount)
    } else {
        withFreshRegisters(method, scratchCount)
    }
    val s = frame.scratch.first
    val smali = buildString {
        append(frame.copyArgs(target, hook.args, argTypes, value = null))
        appendLine(call.invoke(s))
        appendLine("move-result v$s")
        appendLine("if-eqz v$s, :run")
        appendLine(returnConstant(hook.result, s))
    }
    target.injectChecked(0, smali, frame.scratch.toSet(), frame, "run" to target.getInstruction(0))
    return target
}

private fun Host.replaceParam(method: MutableMethod, hook: Hook.ReplaceParam): MutableMethod {
    val valueType = method.typeOf(Arg.Param(hook.param), valueType = null)
    val argTypes = hook.args.map { method.typeOf(it, valueType) }
    val call = resolve(hook.ext, argTypes, returns = valueType, valueType = valueType)
    val scratchCount = maxOf(argTypes.sumOf { it.width }, valueType.width, 1)
    val (target, frame) = if (method.p0 >= scratchCount) {
        method to Frame(scratch = 0 until scratchCount, params = method.p0 until method.registerCount)
    } else {
        withFreshRegisters(method, scratchCount)
    }
    val dest = (if (frame.protectedOriginal.isEmpty()) target.p0 else frame.protectedOriginal.first) + target.paramOffset(hook.param)
    val s = frame.scratch.first
    val smali = buildString {
        append(frame.copyArgs(target, hook.args, argTypes, value = null))
        appendLine(call.invoke(s))
        appendLine("move-result${valueType.suffix} v$s")
        if (call.castBack) appendLine("check-cast v$s, $valueType")
        appendLine("move${valueType.suffix}/from16 v$dest, v$s")
    }
    val writable = frame.scratch.toSet() + dest + (if (valueType.width == 2) setOf(dest + 1) else emptySet())
    target.injectChecked(frame.prologue, smali, writable, frame)
    return target
}

private fun Host.replaceReturn(method: MutableMethod, hook: Hook.ReplaceReturn): MutableMethod {
    val valueType = method.returnType
    if (valueType == "V") throw PatchException("${method.describe()}: ReplaceReturn needs a return value")
    requireValueOnce(method, hook.args)
    val argTypes = hook.args.map { method.typeOf(it, valueType) }
    val call = resolve(hook.ext, argTypes, returns = valueType, valueType = valueType)
    // A return can sit in a try block, where a local that looks dead still reaches the handler, so
    // the layer never guesses liveness here and always adds registers.
    val (target, frame) = withFreshRegisters(method, maxOf(argTypes.sumOf { it.width }, valueType.width))
    val s = frame.scratch.first
    val returns = target.instructions.withIndex()
        .filter { it.value.opcode in RETURNS_WITH_VALUE }.map { it.index }.asReversed()
    if (returns.isEmpty()) throw PatchException("${target.describe()}: no return to replace")
    for (index in returns) {
        val value = target.getInstruction<OneRegisterInstruction>(index).registerA
        val smali = buildString {
            append(frame.copyArgs(target, hook.args, argTypes, value))
            appendLine(call.invoke(s))
            appendLine("move-result${valueType.suffix} v$s")
            if (call.castBack) appendLine("check-cast v$s, $valueType")
        }
        val added = target.injectChecked(index, smali, frame.scratch.toSet(), frame, atControlFlowLabel = true)
        target.replaceInstruction(index + added, compileChecked("return${valueType.suffix} v$s", target).single())
    }
    return target
}

private fun Host.replaceResult(method: MutableMethod, hook: Hook.ReplaceResult): MutableMethod {
    val anchor = method.instructions.getOrNull(hook.anchor)
        ?: throw PatchException("${method.describe()}: no instruction ${hook.anchor}")
    if (anchor.opcode !in MOVE_RESULTS) {
        throw PatchException("${method.describe()}: instruction ${hook.anchor} is ${anchor.opcode.name}, not a move-result")
    }
    val producer = method.getInstruction(hook.anchor - 1)
    val valueType = ((producer as? ReferenceInstruction)?.reference as? MethodReference)?.returnType
        ?: throw PatchException("${method.describe()}: instruction ${hook.anchor} does not follow an invoke")
    requireValueOnce(method, hook.args)
    val argTypes = hook.args.map { method.typeOf(it, valueType) }
    val call = resolve(hook.ext, argTypes, returns = valueType, valueType = valueType)
    val (target, frame) = withFreshRegisters(method, maxOf(argTypes.sumOf { it.width }, valueType.width))
    val at = hook.anchor + frame.prologue
    val result = target.getInstruction<OneRegisterInstruction>(at).registerA
    val s = frame.scratch.first
    val smali = buildString {
        append(frame.copyArgs(target, hook.args, argTypes, result))
        appendLine(call.invoke(s))
        appendLine("move-result${valueType.suffix} v$s")
        if (call.castBack) appendLine("check-cast v$s, $valueType")
        appendLine("move${valueType.suffix}/from16 v$result, v$s")
    }
    // The anchored instruction just wrote this register with this type, so writing the same type back is safe.
    val writable = frame.scratch.toSet() + result + (if (valueType.width == 2) setOf(result + 1) else emptySet())
    target.injectChecked(at + 1, smali, writable, frame)
    return target
}

// region Registers

/**
 * Where a hook may write ([scratch]) and where the method's parameters sit for the hook ([params]).
 * After [withFreshRegisters], [protectedOriginal] are the registers the original code reads as parameters.
 */
internal class Frame(
    val scratch: IntRange,
    val params: IntRange,
    val prologue: Int = 0,
    val protectedOriginal: IntRange = IntRange.EMPTY,
) {
    fun copyArgs(method: MutableMethod, args: List<Arg>, types: List<String>, value: Int?): String = buildString {
        var to = scratch.first
        args.forEachIndexed { i, arg ->
            val from = when (arg) {
                Arg.This -> params.first
                is Arg.Param -> params.first + method.paramOffset(arg.index)
                Arg.Value -> value ?: throw PatchException("${method.describe()}: no value at this hook site")
            }
            appendLine("move${types[i].suffix}/from16 v$to, v$from")
            to += types[i].width
        }
    }
}

/**
 * Adds [count] scratch registers plus a pristine copy of every parameter register. The clone's
 * prologue copies the new p registers down to where the original code reads them, so the new
 * p registers keep `this` and the parameters for the whole method; hooks never write them.
 */
private fun Host.withFreshRegisters(method: MutableMethod, count: Int): Pair<MutableMethod, Frame> {
    val oldCount = method.registerCount
    val oldP0 = method.p0
    // Checked before the clone takes the method's place, so a method that can't take the hook stays as it was.
    val scratch = oldCount until oldCount + count
    if (scratch.last > 255) throw PatchException("${method.describe()}: scratch register v${scratch.last} exceeds v255")
    val clone = method.cloneMutable(additionalRegisters = count + (oldCount - oldP0))
    replaceMethod(method, clone)
    return clone to Frame(
        scratch = scratch,
        params = clone.p0 until clone.registerCount,
        prologue = clone.instructions.size - method.instructions.size,
        protectedOriginal = oldP0 until oldCount,
    )
}

// endregion

// region The one gate every injection passes

/**
 * Injects [smali] after checking it: it compiles with no dropped instruction, every register exists,
 * no non-range invoke uses a register above v15, and it writes only [writable] registers.
 * Returns the number of instructions added.
 */
private fun MutableMethod.injectChecked(
    index: Int,
    smali: String,
    writable: Set<Int>,
    frame: Frame?,
    vararg labels: Pair<String, Instruction>,
    atControlFlowLabel: Boolean = false,
): Int {
    val checked = smali + labels.joinToString("") { "\n:${it.first}\nnop" }
    val compiled = compileChecked(checked, this).dropLast(labels.size)
    for (instruction in compiled) checkInstruction(instruction, writable, frame)
    val external = labels.map { (name, target) -> ExternalLabel(name, target) }.toTypedArray()
    val before = instructions.size
    if (atControlFlowLabel) addInstructionsAtControlFlowLabel(index, smali, *external)
    else addInstructionsWithLabels(index, smali, *external)
    return instructions.size - before
}

// endregion

// region The extension call

internal class Call(val descriptor: String, private val width: Int, val castBack: Boolean) {
    fun invoke(first: Int) =
        if (width == 0) "invoke-static {}, $descriptor" else "invoke-static/range {v$first .. v${first + width - 1}}, $descriptor"
}

/**
 * Finds the static extension method for [ext]. Each parameter must be the argument's type, or Object
 * for a reference. The return must be [returns], or Object when [returns] is a reference (then cast back).
 */
internal fun Host.resolve(ext: Ext, argTypes: List<String>, returns: String, valueType: String?): Call {
    val owner = classDef(ext.owner) ?: throw PatchException("Extension class ${ext.owner} is missing")
    val candidates = owner.methods.filter { it.name == ext.name && AccessFlags.STATIC.isSet(it.accessFlags) }
    val match = candidates.firstOrNull { m ->
        val params = m.parameterTypes.map { it.toString() }
        params.size == argTypes.size && params.indices.all { fits(argTypes[it], params[it]) } && fits(returns, m.returnType)
    } ?: throw PatchException(
        "Extension ${ext.owner}->${ext.name} must be static (${argTypes.joinToString("")})$returns" +
            " (Object allowed for references); found: " +
            candidates.joinToString { "(${it.parameterTypes.joinToString("")})${it.returnType}" }.ifEmpty { "none" },
    )
    val descriptor = "${ext.owner}->${ext.name}(${match.parameterTypes.joinToString("")})${match.returnType}"
    return Call(descriptor, argTypes.sumOf { it.width }, castBack = valueType != null && match.returnType != returns)
}

private fun fits(actual: String, declared: String) = actual == declared || (declared == OBJECT && actual.isReference)

// endregion

// region Small facts about methods and types

private const val OBJECT = "Ljava/lang/Object;"
private val RETURNS_WITH_VALUE = setOf(Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT)
private val MOVE_RESULTS = setOf(Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT)

private val String.isReference get() = startsWith('L') || startsWith('[')
private val String.width get() = when (this) { "V" -> 0; "J", "D" -> 2; else -> 1 }
private val String.suffix get() = when { this == "J" || this == "D" -> "-wide"; isReference -> "-object"; else -> "" }

internal val MutableMethod.registerCount get() = implementation!!.registerCount
internal val MutableMethod.isStatic get() = AccessFlags.STATIC.isSet(accessFlags)
internal val MutableMethod.p0 get() = registerCount - (if (isStatic) 0 else 1) - parameterTypes.sumOf { it.toString().width }
internal fun MutableMethod.describe() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/** Register offset of declared parameter [index] from p0. */
private fun MutableMethod.paramOffset(index: Int): Int {
    if (index !in parameterTypes.indices) throw PatchException("${describe()} has no parameter $index")
    return (if (isStatic) 0 else 1) + parameterTypes.take(index).sumOf { it.toString().width }
}

private fun MutableMethod.typeOf(arg: Arg, valueType: String?): String = when (arg) {
    Arg.This -> {
        if (isStatic) throw PatchException("${describe()} is static and has no this")
        if (name == "<init>") throw PatchException("${describe()}: this is not initialized yet in a constructor")
        definingClass
    }
    is Arg.Param -> parameterTypes.getOrNull(arg.index)?.toString() ?: throw PatchException("${describe()} has no parameter ${arg.index}")
    Arg.Value -> valueType ?: throw PatchException("${describe()}: this hook has no value")
}

private fun requireValueOnce(method: MutableMethod, args: List<Arg>) {
    if (args.count { it == Arg.Value } > 1) throw PatchException("${method.describe()}: Arg.Value may appear only once")
}

private fun requireReturn(method: MutableMethod, result: Result) {
    val ok = when (result) {
        Result.Void -> method.returnType == "V"
        is Result.Bool -> method.returnType == "Z"
        is Result.Int32 -> method.returnType == "I"
        Result.Null -> method.returnType.isReference
    }
    if (!ok) throw PatchException("${method.describe()} returns ${method.returnType}, not $result")
}

private fun returnConstant(result: Result, register: Int) = when (result) {
    Result.Void -> "return-void"
    is Result.Bool -> "const v$register, ${if (result.value) 1 else 0}\nreturn v$register"
    is Result.Int32 -> "const v$register, ${result.value}\nreturn v$register"
    Result.Null -> "const/16 v$register, 0x0\nreturn-object v$register"
}

// endregion

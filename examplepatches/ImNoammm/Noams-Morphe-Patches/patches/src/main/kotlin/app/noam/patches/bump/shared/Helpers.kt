package app.noam.patches.bump.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.PackedSwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal val Instruction.methodReference get() = (this as? ReferenceInstruction)?.reference as? MethodReference
internal val Instruction.fieldReference get() = (this as? ReferenceInstruction)?.reference as? FieldReference
internal val Instruction.stringReference get() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
internal val Instruction.typeReference get() = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type
internal val Instruction.literal get() = (this as? NarrowLiteralInstruction)?.narrowLiteral

internal fun Method.code(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()

internal fun Method.key() = name + parameterTypes.joinToString("", "(", ")") + returnType

/** A method found while scanning, to be looked up again as a mutable method. */
internal data class Found(val type: String, val key: String)

/** One job of a method R8 merged from several: it runs when the instance's [field] holds [case]. */
internal data class MergedCase(val field: FieldReference, val case: Int)

/** Every method of the app whose code matches [predicate]. */
internal fun BytecodePatchContext.findMethods(predicate: (ClassDef, Method, List<Instruction>) -> Boolean): List<Found> {
    val found = mutableListOf<Found>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val code = method.code()
            if (code.isNotEmpty() && predicate(classDef, method, code)) found += Found(classDef.type, method.key())
        }
    }
    return found
}

/** Every method holding the string constant [string]. */
internal fun BytecodePatchContext.methodsWithString(string: String) =
    findMethods { _, _, code -> code.any { it.stringReference == string } }

/** The class whose toString() starts with [string], for Kotlin data classes that lost their names. */
internal fun BytecodePatchContext.typeWithString(string: String) =
    methodsWithString(string).filter { it.key.startsWith("toString()") }.map { it.type }.distinct().singleOrNull()
        ?: throw PatchException("No single class with $string")

internal fun BytecodePatchContext.mutable(found: Found): MutableMethod =
    mutableClassDefBy(found.type).methods.single { it.key() == found.key }

/** Makes a void method return at once. */
internal fun MutableMethod.returnEarly() {
    if (returnType != "V") throw PatchException("$definingClass->$name does not return void")
    addInstruction(0, "return-void")
}

/** Tells the extension's settings screen that a patch is in this build. */
internal fun BytecodePatchContext.markFeature(name: String) {
    mutableClassDefBy(Constants.FEATURES).methods.single { it.name == name }
        .replaceInstruction(0, "const/4 v0, 0x1")
}

/**
 * Since 2.141 Bump calls its Rust core through JNI: one RustNativeFunctions object per core module, with a method
 * named Type_function (BaseInternal_on_foreground_active). Whether this instruction calls [function] of [module].
 */
internal fun Instruction.callsCore(module: String, function: String) = methodReference?.let {
    it.definingClass == "Lco/amo/core/$module/RustNativeFunctions;" && it.name == function
} == true

/** The one method of the app that calls the core's [function] of [module]. */
internal fun BytecodePatchContext.coreCaller(module: String, function: String) =
    findMethods { _, _, code -> code.any { it.callsCore(module, function) } }.singleOrNull()
        ?: throw PatchException("No single caller of $module $function")

/** Every register an instruction names. */
internal fun Instruction.usedRegisters(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

/** Whether [register] is dead from [index] on: the first instruction there that names it only writes it. */
internal fun List<Instruction>.deadFrom(register: Int, index: Int): Boolean {
    for (i in index until size) {
        val instruction = this[i]
        val opcode = instruction.opcode.name // the smali name, like if-eqz
        // A long or a double also takes the register after the one it names.
        val wide = listOf("wide", "long", "double").any { it in opcode }
        if (wide && register - 1 in instruction.usedRegisters()) return false
        if (register !in instruction.usedRegisters()) {
            // Only straight-line code is followed: a jump could reach a read.
            if (opcode.startsWith("if-") || opcode.startsWith("goto") || opcode.endsWith("switch") || opcode == "throw") return false
            if (opcode.startsWith("return")) return true
            continue
        }
        if (!instruction.opcode.setsRegister() || instruction !is OneRegisterInstruction || instruction.registerA != register) return false
        // Written; dead unless the same instruction also reads it.
        return when (instruction) {
            is ThreeRegisterInstruction -> instruction.registerB != register && instruction.registerC != register
            is TwoRegisterInstruction -> instruction.registerB != register
            else -> true
        }
    }
    return true
}

/**
 * Skips the core call at [call] (a JNI call on a RustNativeFunctions object loaded just before it) when the
 * extension's static [condition] ("Lclass;->method()Z") says so. The object's register holds the answer while
 * deciding, so it must be dead after the call.
 */
internal fun MutableMethod.skipCoreCallWhen(call: Int, condition: String) {
    val code = code()
    if (code[call].methodReference?.returnType != "V") throw PatchException("$definingClass->$name: the core call returns a value")
    val target = (code[call] as FiveRegisterInstruction).registerC
    val load = call - 1
    if (code[load].opcode != Opcode.SGET_OBJECT || (code[load] as OneRegisterInstruction).registerA != target) {
        throw PatchException("$definingClass->$name: the core object isn't loaded right before the call")
    }
    if (target > 255 || !code.deadFrom(target, call + 1)) throw PatchException("$definingClass->$name: no free register for the skip")
    addInstructionsWithLabels(
        load,
        """
            invoke-static {}, $condition
            move-result v$target
            if-nez v$target, :noam_skip_core
        """,
        ExternalLabel("noam_skip_core", getInstruction(call + 1)),
    )
}

/** The switch case of [method] whose code holds the instruction at [index]. */
internal fun caseOf(code: List<Instruction>, index: Int): Int? {
    val addresses = IntArray(code.size + 1)
    code.forEachIndexed { i, instruction -> addresses[i + 1] = addresses[i] + instruction.codeUnits }
    val at = addresses[index]
    code.forEachIndexed { i, instruction ->
        if (instruction.opcode != Opcode.PACKED_SWITCH) return@forEachIndexed
        val payloadAddress = addresses[i] + (instruction as OffsetInstruction).codeOffset
        val payload = code[addresses.indexOf(payloadAddress)] as? PackedSwitchPayload ?: return@forEachIndexed
        val case = payload.switchElements
            .filter { addresses[i] + it.offset <= at }
            .maxByOrNull { addresses[i] + it.offset }
        if (case != null) return case.key
    }
    return null
}

/**
 * The job of this method of [type] that holds the instruction at [index], or null when the method does only one
 * thing. A hook at the start of a merged method must ask for its own case, or it changes every job in it.
 */
internal fun List<Instruction>.mergedCase(type: String, index: Int): MergedCase? {
    val switch = indexOfFirst { it.opcode == Opcode.PACKED_SWITCH }
    if (switch == -1) {
        if (any { it.opcode == Opcode.IGET_BYTE }) throw PatchException("$type may hold a merged method without a switch")
        return null
    }
    val register = (this[switch] as OneRegisterInstruction).registerA
    val read = (switch - 1 downTo 0).firstOrNull {
        this[it].opcode.setsRegister() && (this[it] as? OneRegisterInstruction)?.registerA == register
    }?.let { this[it] }
    val field = (read as? ReferenceInstruction)?.reference as? FieldReference
    if (read?.opcode != Opcode.IGET_BYTE || field?.definingClass != type) throw PatchException("Unknown switch in a method of $type")
    return MergedCase(field, caseOf(this, index) ?: throw PatchException("No case of the merged method of $type holds the call"))
}

/**
 * R8 merges small lambdas into one class with a switch on a byte; each case has a static instance built in the
 * class initializer as new Lambda(..., case). The static field holding [case]'s instance, or null.
 */
internal fun BytecodePatchContext.lambdaInstance(type: String, case: Int): FieldReference? {
    val code = classDefBy(type).methods.singleOrNull { it.name == "<clinit>" }?.code() ?: return null
    code.forEachIndexed { index, instruction ->
        if (instruction.opcode != Opcode.SPUT_OBJECT) return@forEachIndexed
        val field = (instruction as ReferenceInstruction).reference as FieldReference
        if (field.definingClass != type || field.type != type) return@forEachIndexed
        val init = (index - 1 downTo 0).firstOrNull { code[it].opcode == Opcode.INVOKE_DIRECT && code[it].methodReference?.definingClass == type }
            ?: return@forEachIndexed
        val call = code[init] as FiveRegisterInstruction
        val caseRegister = listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG)[call.registerCount - 1]
        val write = (init - 1 downTo 0).firstOrNull {
            code[it].opcode.setsRegister() && (code[it] as? OneRegisterInstruction)?.registerA == caseRegister
        } ?: return@forEachIndexed
        if (code[write].literal == case) return field
    }
    return null
}

/**
 * Bump reads some core answers as a stream: stream(decoder, call), where call is one case of a merged lambda that
 * makes the JNI call to [function] of [module], and decoder (a Function1) reads each answer. The decoder handed to
 * the stream goes through [wrap] ("Lclass;->method(Lkotlin/jvm/functions/Function1;)Lkotlin/jvm/functions/Function1;").
 */
internal fun BytecodePatchContext.wrapStreamDecoder(module: String, function: String, wrap: String) {
    val function1 = "Lkotlin/jvm/functions/Function1;"
    val call = coreCaller(module, function)
    val callCode = classDefBy(call.type).methods.single { it.key() == call.key }.code()
    val case = caseOf(callCode, callCode.indexOfFirst { it.callsCore(module, function) })
    val instance = (if (case == null) null else lambdaInstance(call.type, case))
        ?: throw PatchException("No instance of the $function call in ${call.type}")
    fun Instruction.loadsInstance() = opcode == Opcode.SGET_OBJECT && (this as ReferenceInstruction).reference == instance
    val user = findMethods { _, _, code -> code.any { it.loadsInstance() } }.singleOrNull()
        ?: throw PatchException("Expected one stream of $function")
    mutable(user).apply {
        val code = code()
        val load = code.indexOfFirst { it.loadsInstance() }
        val stream = (load + 1 until code.size).firstOrNull { i ->
            code[i].methodReference?.parameterTypes?.map { it.toString() } == listOf(function1, "Lkotlin/jvm/functions/Function2;")
        } ?: throw PatchException("No stream call for $function")
        val decoder = (code[stream] as FiveRegisterInstruction).registerD
        val write = (stream - 1 downTo 0).first { (code[it] as? OneRegisterInstruction)?.registerA == decoder && code[it].opcode.setsRegister() }
        if (decoder > 15) throw PatchException("High register for the $function decoder")
        addInstructions(
            write + 1,
            """
                invoke-static { v$decoder }, $wrap
                move-result-object v$decoder
            """,
        )
    }
}

/**
 * The suspend function that runs the core's [function] of [module]: the method that makes (or loads) the call
 * lambda for that function's case, then hands it to Bump's bridge with a continuation. It can be a merged method,
 * see [mergedCase]; the second value is where in it the lambda is made.
 */
internal fun BytecodePatchContext.coreCallWrapperAt(module: String, function: String): Pair<Found, Int> {
    val call = coreCaller(module, function)
    val code = classDefBy(call.type).methods.single { it.key() == call.key }.code()
    val at = code.indexOfFirst { it.callsCore(module, function) }
    val switch = code.firstOrNull { it.opcode == Opcode.PACKED_SWITCH }
    val case = caseOf(code, at)
    // Cases the switch names; code before every case label is the default, run for any other value.
    val listed = if (switch == null) emptySet() else code.filterIsInstance<PackedSwitchPayload>().flatMap { p -> p.switchElements.map { it.key } }.toSet()
    fun matches(value: Int?) = switch == null || (case != null && value == case) || (case == null && value != null && value !in listed)

    val instance = if (case != null) lambdaInstance(call.type, case) else null
    fun List<Instruction>.launch() = let { body ->
        body.indices.firstOrNull { i ->
            val instruction = body[i]
            if (instance != null) return@firstOrNull instruction.opcode == Opcode.SGET_OBJECT && (instruction as ReferenceInstruction).reference == instance
            if (instruction.opcode != Opcode.INVOKE_DIRECT) return@firstOrNull false
            val ref = instruction.methodReference ?: return@firstOrNull false
            if (ref.definingClass != call.type || ref.name != "<init>") return@firstOrNull false
            if (switch == null) return@firstOrNull true
            val five = instruction as FiveRegisterInstruction
            val caseRegister = listOf(five.registerC, five.registerD, five.registerE, five.registerF, five.registerG)[five.registerCount - 1]
            val write = (i - 1 downTo maxOf(0, i - 6)).firstOrNull {
                body[it].opcode.setsRegister() && (body[it] as? OneRegisterInstruction)?.registerA == caseRegister
            }
            matches(write?.let { body[it].literal })
        }
    }
    val wrappers = findMethods { _, _, body -> body.launch() != null }.filter { it.type != call.type }
    val wrapper = wrappers.singleOrNull() ?: throw PatchException("Found ${wrappers.size} wrappers of $module $function")
    val body = classDefBy(wrapper.type).methods.single { it.key() == wrapper.key }.code()
    return wrapper to body.launch()!!
}

internal fun BytecodePatchContext.coreCallWrapper(module: String, function: String) = coreCallWrapperAt(module, function).first

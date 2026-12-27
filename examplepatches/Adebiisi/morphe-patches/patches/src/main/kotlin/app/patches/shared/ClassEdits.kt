package app.adebisi.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.removeClasses
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal val PUBLIC = AccessFlags.PUBLIC.value
internal val PRIVATE = AccessFlags.PRIVATE.value
internal val STATIC = AccessFlags.STATIC.value
internal val CONSTRUCTOR = AccessFlags.CONSTRUCTOR.value
internal const val OBJECT_TYPE = "Ljava/lang/Object;"

/**
 * Types under [prefixes] except [keep]. Each pair is the type prefix and how many classes
 * the stock APK must still have after [keep] is taken out; a mismatch refuses the APK
 * rather than emptying or deleting a partial tree.
 */
internal fun collectSdkPrefixTypes(
    prefixes: List<Pair<String, Int>>,
    keep: Set<String> = emptySet(),
): List<String> {
    val types = ArrayList<String>()
    for ((prefix, expected) in prefixes) {
        val found = buildList {
            classDefForEach {
                if (it.type.startsWith(prefix) && it.type !in keep) add(it.type)
            }
        }
        if (found.size != expected) {
            throw PatchException("Expected $expected classes under $prefix, found ${found.size}")
        }
        types.addAll(found)
    }
    return types
}

/**
 * Empties every class under [prefixes] except [keep]. See [collectSdkPrefixTypes].
 */
internal fun emptySdkPrefixes(
    prefixes: List<Pair<String, Int>>,
    keep: Set<String> = emptySet(),
) {
    emptyClasses(collectSdkPrefixTypes(prefixes, keep).map { mutableClassDefBy(it) })
}

/**
 * Deletes every class under [prefixes] except [keep]. Remaining bytecode must not name
 * those types: [removeClasses] does not rewrite references.
 */
internal fun removeSdkPrefixes(
    prefixes: List<Pair<String, Int>>,
    keep: Set<String> = emptySet(),
): Int {
    val types = collectSdkPrefixTypes(prefixes, keep)
    val removed = removeClasses(types)
    if (removed != types.size) {
        throw PatchException("Expected to remove ${types.size} classes, removed $removed")
    }
    return removed
}

/**
 * Deletes [types] and refuses the APK if any is missing. Remaining bytecode must not name them.
 */
internal fun removeExactClasses(types: Collection<String>): Int {
    val wanted = types.toSet()
    val found = HashSet<String>()
    classDefForEach { if (it.type in wanted) found.add(it.type) }
    if (found != wanted) {
        throw PatchException(
            "Expected ${wanted.size} classes to remove, found ${found.size}; " +
                "missing ${wanted - found} extra ${found - wanted}",
        )
    }
    return removeClasses(wanted)
}

internal fun MutableClass.addStub(
    name: String,
    parameters: List<String> = emptyList(),
    returnType: String = "V",
    access: Int = PUBLIC,
    registerCount: Int,
    smali: String,
) {
    val method = ImmutableMethod(
        type,
        name,
        parameters.map { ImmutableMethodParameter(it, null, null) },
        returnType,
        access,
        null,
        null,
        MutableMethodImplementation(registerCount),
    ).toMutable()
    method.addInstructions(0, smali.trimIndent())
    methods.add(method)
    if (directMethod(name, access)) directMethods.add(method) else virtualMethods.add(method)
}

internal fun MutableClass.removeMethod(method: MutableMethod) {
    methods.remove(method)
    directMethods.remove(method)
    virtualMethods.remove(method)
}

/**
 * Replaces [method] with a new stub of the same name and prototype. `returnEarly` plus
 * deleting leftover instructions keeps the old try ranges, and ART then rejects the DEX
 * with `Invalid handler addr`. A fresh implementation has no handlers.
 */
internal fun MutableMethod.replaceBodyWithStub() {
    mutableClassDefBy(definingClass).replaceMethodWithStub(this)
}

internal fun MutableClass.replaceMethodWithStub(method: MutableMethod) {
    val name = method.name
    val parameters = method.parameterTypes.map { it.toString() }
    val returnType = method.returnType
    val access = method.accessFlags
    val (registerCount, smali) = stubPayload(method)
    removeMethod(method)
    val stub = ImmutableMethod(
        type,
        name,
        parameters.map { ImmutableMethodParameter(it, null, null) },
        returnType,
        access,
        null,
        null,
        MutableMethodImplementation(registerCount),
    ).toMutable()
    stub.addInstructions(0, smali)
    methods.add(stub)
    if (directMethod(name, access)) directMethods.add(stub) else virtualMethods.add(stub)
}

/**
 * Stubs every method named [name] that still has code. [expected] refuses an APK
 * whose overload count does not match stock.
 */
internal fun stubCodedMethods(
    type: String,
    name: String,
    expected: Int? = null,
    returnType: String? = null,
) {
    val found = mutableClassDefBy(type).methods.filter {
        it.name == name &&
            it.implementation != null &&
            (returnType == null || it.returnType == returnType)
    }
    if (found.isEmpty() || (expected != null && found.size != expected)) {
        val wanted = expected?.toString() ?: "at least 1"
        throw PatchException("$type $name: expected $wanted, found ${found.size}")
    }
    for (method in found) method.replaceBodyWithStub()
}

private fun directMethod(name: String, access: Int): Boolean =
    access and (STATIC or PRIVATE or CONSTRUCTOR) != 0 ||
        name == "<init>" ||
        name == "<clinit>"

private fun stubPayload(method: MutableMethod): Pair<Int, String> {
    val paramRegs = method.numberOfParameterRegisters
    val kind = method.returnType.first()
    val (temps, smali) = when (kind) {
        'V' -> 0 to "return-void"
        'Z', 'B', 'S', 'C', 'I', 'F' -> 1 to "const/4 v0, 0x0\nreturn v0"
        'J', 'D' -> 2 to "const-wide/16 v0, 0x0\nreturn-wide v0"
        'L', '[' -> 1 to "const/4 v0, 0x0\nreturn-object v0"
        else -> throw PatchException("${method.definingClass} ${method.name} returns ${method.returnType} ($kind)")
    }
    return maxOf(paramRegs, temps, 1) to smali
}

internal fun MutableMethod.removeStaticInvokes(wanted: Set<Pair<String, String>>): Set<Pair<String, String>> {
    val impl = implementation ?: throw PatchException("$definingClass $name has no code")
    val found = HashSet<Pair<String, String>>()
    val indexes = ArrayList<Int>()
    impl.instructions.forEachIndexed { index, ins ->
        if (ins.opcode != Opcode.INVOKE_STATIC && ins.opcode != Opcode.INVOKE_STATIC_RANGE) return@forEachIndexed
        val ref = (ins as ReferenceInstruction).reference as? MethodReference ?: return@forEachIndexed
        val key = ref.definingClass to ref.name
        if (key in wanted) {
            indexes.add(index)
            found.add(key)
        }
    }
    for (index in indexes.asReversed()) {
        removeInstruction(index)
    }
    return found
}

/**
 * Remaining bytecode must not name [types]. [removeClasses] does not rewrite references,
 * so a leftover invoke becomes `NoClassDefFoundError` at runtime. [ignore] is emptied
 * later (KEEP shells) and still names sibling SDK types until then.
 */
internal fun requireNoRefsTo(types: Set<String>, ignore: Set<String> = emptySet()) {
    val hits = ArrayList<String>()
    classDefForEach { cls ->
        if (cls.type in types || cls.type in ignore) return@classDefForEach
        for (method in mutableClassDefBy(cls.type).methods) {
            val impl = method.implementation ?: continue
            for (ins in impl.instructions) {
                val ref = (ins as? ReferenceInstruction)?.reference ?: continue
                val hit = ref.namedTypes().firstOrNull { it in types } ?: continue
                hits.add("${cls.type} ${method.name} -> $hit")
            }
        }
    }
    if (hits.isNotEmpty()) {
        throw PatchException("Remaining refs to types that will be deleted: $hits")
    }
}

internal fun MutableMethod.nopReferencesTo(types: Set<String>) {
    val impl = implementation ?: return
    impl.instructions.forEachIndexed { index, ins ->
        val ref = (ins as? ReferenceInstruction)?.reference ?: return@forEachIndexed
        if (ref.primaryHit(types)) replaceInstruction(index, "nop")
    }
}

/** Nops every remaining instruction that names [types], except the doomed classes themselves. */
internal fun nopAllReferencesTo(types: Set<String>) {
    classDefForEach { cls ->
        if (cls.type in types) return@classDefForEach
        for (method in mutableClassDefBy(cls.type).methods) {
            method.nopReferencesTo(types)
        }
    }
}

/**
 * Like [nopReferencesTo], but invokes that produce a result become a zero/empty constant
 * so the following `move-result` is not a dangling verifier error. Void calls can use
 * [nopReferencesTo]; getters that return String/boolean cannot.
 */
internal fun MutableMethod.neutralizeReferencesTo(types: Set<String>) {
    val impl = implementation ?: return
    impl.instructions.forEachIndexed { index, ins ->
        val ref = (ins as? ReferenceInstruction)?.reference ?: return@forEachIndexed
        if (!ref.primaryHit(types)) return@forEachIndexed
        when (ins.opcode) {
            Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_SUPER, Opcode.INVOKE_DIRECT,
            Opcode.INVOKE_STATIC, Opcode.INVOKE_INTERFACE,
            Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_SUPER_RANGE,
            Opcode.INVOKE_DIRECT_RANGE, Opcode.INVOKE_STATIC_RANGE,
            Opcode.INVOKE_INTERFACE_RANGE,
            -> {
                val next = impl.instructions.getOrNull(index + 1)
                when (next?.opcode) {
                    Opcode.MOVE_RESULT_OBJECT -> {
                        val dest = (next as OneRegisterInstruction).registerA
                        replaceInstruction(index, "const-string v$dest, \"\"")
                        replaceInstruction(index + 1, "nop")
                    }
                    Opcode.MOVE_RESULT -> {
                        val dest = (next as OneRegisterInstruction).registerA
                        replaceInstruction(index, "const/16 v$dest, 0x0")
                        replaceInstruction(index + 1, "nop")
                    }
                    Opcode.MOVE_RESULT_WIDE -> {
                        val dest = (next as OneRegisterInstruction).registerA
                        replaceInstruction(index, "const-wide/16 v$dest, 0x0")
                        replaceInstruction(index + 1, "nop")
                    }
                    else -> replaceInstruction(index, "nop")
                }
            }
            Opcode.SGET_OBJECT, Opcode.IGET_OBJECT -> {
                val dest = (ins as OneRegisterInstruction).registerA
                replaceInstruction(index, "const-string v$dest, \"\"")
            }
            Opcode.SGET, Opcode.IGET, Opcode.SGET_BOOLEAN, Opcode.IGET_BOOLEAN,
            Opcode.SGET_BYTE, Opcode.IGET_BYTE, Opcode.SGET_CHAR, Opcode.IGET_CHAR,
            Opcode.SGET_SHORT, Opcode.IGET_SHORT,
            -> {
                val dest = (ins as OneRegisterInstruction).registerA
                replaceInstruction(index, "const/16 v$dest, 0x0")
            }
            Opcode.SGET_WIDE, Opcode.IGET_WIDE -> {
                val dest = (ins as OneRegisterInstruction).registerA
                replaceInstruction(index, "const-wide/16 v$dest, 0x0")
            }
            else -> replaceInstruction(index, "nop")
        }
    }
}

internal fun neutralizeAllReferencesTo(types: Set<String>) {
    classDefForEach { cls ->
        if (cls.type in types) return@classDefForEach
        for (method in mutableClassDefBy(cls.type).methods) {
            method.neutralizeReferencesTo(types)
        }
    }
}

private fun Reference.namedTypes(): List<String> = when (this) {
    is MethodReference -> buildList {
        add(definingClass)
        add(returnType)
        addAll(parameterTypes.map { it.toString() })
    }
    is FieldReference -> listOf(definingClass, type)
    is TypeReference -> listOf(type)
    else -> emptyList()
}

private fun Reference.primaryHit(types: Set<String>): Boolean = when (this) {
    is MethodReference -> definingClass in types
    is FieldReference -> definingClass in types || type in types
    is TypeReference -> type in types
    else -> false
}

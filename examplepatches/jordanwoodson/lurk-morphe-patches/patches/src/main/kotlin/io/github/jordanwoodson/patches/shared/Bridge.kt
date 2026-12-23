package io.github.jordanwoodson.patches.shared

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

/**
 * Gives an empty static stub of [extensionClass] a body that calls into obfuscated app code, so the
 * extension never names R8 types. The stub's Java body must be empty (`return;`) or return null, 0 or
 * false. [smali] replaces it and may use [locals] local registers (v0 up) before the parameters.
 *
 * Every class, method and field [smali] names must be in the app with exactly that descriptor (see
 * [requireReferences]): a bridge to a member the app no longer has would only fail when it runs, with a
 * NoSuchMethodError inside the app.
 */
internal fun BytecodePatchContext.bridge(extensionClass: String, name: String, smali: String, locals: Int = 0) {
    val classDef = mutableClassDefBy(extensionClass)
    val stub = classDef.methods.singleOrNull { it.name == name }
        ?: throw PatchException("Lurk: no $name stub in $extensionClass")
    if (!AccessFlags.STATIC.isSet(stub.accessFlags)) throw PatchException("Lurk: $name stub is not static")
    val code = stub.implementation!!.instructions.toList()
    val empty = (code.size == 1 && code[0].opcode == Opcode.RETURN_VOID) ||
        (code.size == 2 && code[0].opcode == Opcode.CONST_4 && (code[0] as NarrowLiteralInstruction).narrowLiteral == 0 &&
            code[1].opcode in setOf(Opcode.RETURN, Opcode.RETURN_OBJECT))
    if (!empty) throw PatchException("Lurk: $name stub is not empty")

    val bridge = ImmutableMethod(
        stub.definingClass,
        stub.name,
        stub.parameters,
        stub.returnType,
        stub.accessFlags,
        stub.annotations,
        stub.hiddenApiRestrictions,
        MutableMethodImplementation(locals + stub.parameterRegisterCount()),
    ).toMutable().apply { addInstructions(0, smali) }
    // Without a return the code runs off the method's end, and Android rejects the extension's whole class.
    if (bridge.implementation!!.instructions.last().opcode.canContinue()) {
        throw PatchException("Lurk: the $name bridge doesn't end in a return")
    }
    requireReferences("the $name bridge of ${extensionClass.substringAfterLast('/').removeSuffix(";")}", bridge.implementation!!.instructions)
    classDef.methods.remove(stub)
    classDef.methods.add(bridge)
}

/**
 * Fails unless every class, method and field [instructions] refer to exists in the app (or the extension)
 * as referred to: the method or field with that exact name and descriptor in the named class or one it
 * inherits from, static where the instruction needs a static member and not where it doesn't, and an
 * interface where the call is an invoke-interface. [what] names the code in the error.
 *
 * Classes of the Android runtime aren't in the APK, so a member that could come from one of them (the
 * named class is one, or inherits from one) is taken on trust, except for the runtime interfaces whose
 * methods are known here (Serializable, Parcelable and the like), which nearly every data class implements.
 */
internal fun BytecodePatchContext.requireReferences(what: String, instructions: Iterable<Instruction>) {
    fun fail(reference: Any, why: String): Nothing =
        throw PatchException("Lurk: $what refers to $reference, but $why. The app's code changed: recheck the bridge.")

    for (instruction in instructions) {
        val reference = (instruction as? ReferenceInstruction)?.reference ?: continue
        // Opcode.name is the smali mnemonic ("invoke-static/range"), not the enum constant's name.
        val opcode = instruction.opcode.name
        when (reference) {
            is TypeReference -> if (isMissing(reference.type)) fail(reference.type, "the app has no such class")
            is MethodReference -> {
                val owner = reference.definingClass
                if (isMissing(owner)) fail(reference, "the app has no class $owner")
                // An array's methods are Object's; a class outside the APK can't be looked into.
                val ownerDef = (if (owner.startsWith("[")) null else classDefByOrNull(owner)) ?: continue
                val interfaceCall = opcode.startsWith("invoke-interface")
                if (interfaceCall != AccessFlags.INTERFACE.isSet(ownerDef.accessFlags) &&
                    (interfaceCall || opcode.startsWith("invoke-virtual"))
                ) {
                    fail(reference, "$owner is ${if (interfaceCall) "not an interface" else "an interface"}")
                }
                val parameters = reference.parameterTypes.map { it.toString() }
                val signature = "${reference.name}(${parameters.joinToString("")})${reference.returnType}"
                val found = member(ownerDef, inherited = reference.name != "<init>", runtimeMember = { type ->
                    RUNTIME_METHODS[type]?.contains(signature)
                }) { classDef ->
                    classDef.methods.firstOrNull {
                        it.name == reference.name && it.returnType == reference.returnType &&
                            it.parameterTypes.map(CharSequence::toString) == parameters
                    }?.let { AccessFlags.STATIC.isSet(it.accessFlags) }
                }
                when (found) {
                    Member.MISSING -> fail(reference, "$owner has no such method")
                    Member.STATIC -> if (!opcode.startsWith("invoke-static")) fail(reference, "that method is static")
                    Member.INSTANCE -> if (opcode.startsWith("invoke-static")) fail(reference, "that method is not static")
                    Member.UNKNOWN -> Unit
                }
            }
            is FieldReference -> {
                val owner = reference.definingClass
                if (isMissing(owner)) fail(reference, "the app has no class $owner")
                val ownerDef = classDefByOrNull(owner) ?: continue
                val found = member(ownerDef, inherited = true, runtimeMember = { type ->
                    if (type in RUNTIME_METHODS) false else null
                }) { classDef ->
                    classDef.fields.firstOrNull { it.name == reference.name && it.type == reference.type }
                        ?.let { AccessFlags.STATIC.isSet(it.accessFlags) }
                }
                val staticAccess = opcode.startsWith("sget") || opcode.startsWith("sput")
                when (found) {
                    Member.MISSING -> fail(reference, "$owner has no such field")
                    Member.STATIC -> if (!staticAccess) fail(reference, "that field is static")
                    Member.INSTANCE -> if (staticAccess) fail(reference, "that field is not static")
                    Member.UNKNOWN -> Unit
                }
            }
        }
    }
}

private enum class Member { STATIC, INSTANCE, MISSING, UNKNOWN }

/**
 * Looks a member up in [owner] and, with [inherited], the classes and interfaces it inherits from. [find]
 * returns whether the member it found in a class is static, or null. For a class outside the APK,
 * [runtimeMember] says whether it has the member, or null when its members aren't known here, which ends
 * that branch as unknown.
 */
private fun BytecodePatchContext.member(
    owner: ClassDef,
    inherited: Boolean,
    runtimeMember: (String) -> Boolean?,
    find: (ClassDef) -> Boolean?,
): Member {
    var unknown = false
    val seen = HashSet<String>()
    val pending = ArrayDeque(listOf(owner.type))
    while (pending.isNotEmpty()) {
        val type = pending.removeFirst()
        if (!seen.add(type)) continue
        val classDef = classDefByOrNull(type)
        if (classDef == null) {
            when (runtimeMember(type)) {
                true -> return Member.INSTANCE
                false -> Unit
                null -> unknown = true
            }
            continue
        }
        find(classDef)?.let { return if (it) Member.STATIC else Member.INSTANCE }
        if (!inherited) break
        classDef.superclass?.let { pending += it }
        pending += classDef.interfaces
        // An interface inherits Object's methods without naming it as its superclass in every dex.
        pending += OBJECT
    }
    return if (unknown) Member.UNKNOWN else Member.MISSING
}

/** Whether [type] names a class that should be in the APK and isn't. Primitives and runtime classes never are. */
private fun BytecodePatchContext.isMissing(type: String): Boolean {
    val element = type.trimStart('[')
    if (!element.startsWith("L") || RUNTIME_PACKAGES.any { element.startsWith(it) }) return false
    return classDefByOrNull(element) == null
}

private const val OBJECT = "Ljava/lang/Object;"

/**
 * The instance methods (and no fields) of runtime types that app classes inherit from all the time: Object,
 * which every class and interface has without declaring it, and the common interfaces of data classes. A
 * class that only inherits from these and the APK's own classes can be checked completely.
 */
private val RUNTIME_METHODS: Map<String, Set<String>> = mapOf(
    OBJECT to setOf(
        "equals(Ljava/lang/Object;)Z", "hashCode()I", "toString()Ljava/lang/String;", "getClass()Ljava/lang/Class;",
        "notify()V", "notifyAll()V", "wait()V", "wait(J)V", "wait(JI)V", "clone()Ljava/lang/Object;", "finalize()V",
    ),
    "Ljava/io/Serializable;" to emptySet(),
    "Ljava/lang/Cloneable;" to emptySet(),
    "Ljava/util/RandomAccess;" to emptySet(),
    "Ljava/util/EventListener;" to emptySet(),
    "Landroid/os/Parcelable;" to setOf("describeContents()I", "writeToParcel(Landroid/os/Parcel;I)V"),
    "Ljava/lang/Comparable;" to setOf("compareTo(Ljava/lang/Object;)I"),
    "Ljava/lang/Runnable;" to setOf("run()V"),
    "Ljava/io/Closeable;" to setOf("close()V"),
    "Ljava/lang/AutoCloseable;" to setOf("close()V"),
)

/**
 * Packages of the Android runtime (the boot classpath), whose classes an APK refers to without carrying
 * them. An app can carry classes under some of them too (the old support library under android/): those
 * are found in the APK and checked like the app's own.
 */
private val RUNTIME_PACKAGES = listOf(
    "Ljava/", "Ljavax/", "Landroid/", "Ldalvik/", "Lorg/json/", "Lorg/xml/", "Lorg/xmlpull/", "Lorg/w3c/",
    "Lorg/apache/http/", "Lsun/", "Llibcore/", "Lcom/android/internal/",
)

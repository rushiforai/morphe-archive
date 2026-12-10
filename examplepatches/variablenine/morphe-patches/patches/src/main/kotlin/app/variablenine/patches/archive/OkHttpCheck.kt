package app.variablenine.patches.archive

import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/*
 * The extension is compiled against a stock OkHttp and then runs against the OkHttp that
 * is inside Reddit. Reddit's build keeps OkHttp's names but strips what it does not use,
 * renames the Okio classes underneath, and moves to newer OkHttp releases as it pleases.
 * A method the extension calls and the app does not have would only show when the call
 * is made: as a crash on a phone.
 *
 * So the question is asked here, while patching: every OkHttp class, method and field
 * the extension's code mentions is looked up in the app. The list is not written down
 * anywhere. It is read from the extension itself, which by now is part of the app's
 * classes, so it cannot fall behind the code.
 */

private const val OURS = "Lapp/variablenine/archive/"
private const val OKHTTP = "Lokhttp3/"

/** Methods every object has. They are found in java.lang.Object, which is not part of the app. */
private val OBJECT_METHODS = setOf("equals", "hashCode", "toString", "getClass")

/**
 * What the extension looks up by name while it runs, because the signatures contain
 * Okio classes whose names Reddit's build changes (see Bodies.java): class, method
 * name, number of parameters.
 */
private val BY_NAME = listOf(
    Triple("Lokhttp3/ResponseBody;", "source", 0),
    Triple("Lokhttp3/RequestBody;", "writeTo", 1),
)

/** @return what the extension needs from OkHttp and this app does not have. Empty: all is there. */
internal fun missingFromTheApp(): List<String> {
    val missing = LinkedHashSet<String>()

    fun type(descriptor: String) {
        val bare = descriptor.trimStart('[')
        if (bare.startsWith(OKHTTP) && classDefByOrNull(bare) == null) missing += "class ${readable(bare)}"
    }

    var ours = 0
    classDefForEach { classDef ->
        if (!classDef.type.startsWith(OURS)) return@classDefForEach
        ours++
        classDef.superclass?.let(::type)
        classDef.interfaces.forEach(::type)
        classDef.fields.forEach { type(it.type) }
        classDef.methods.forEach { method ->
            type(method.returnType)
            method.parameterTypes.forEach { type(it.toString()) }
            method.implementation?.instructions?.forEach { instruction ->
                when (val reference = (instruction as? ReferenceInstruction)?.reference) {
                    is TypeReference -> type(reference.type)
                    is FieldReference -> if (reference.definingClass.startsWith(OKHTTP)) {
                        val owner = classDefByOrNull(reference.definingClass)
                        val found = owner?.let { findField(it, reference) }
                        if (found == null) missing += "field ${readable(reference.definingClass)}.${reference.name}"
                    }
                    is MethodReference -> if (reference.definingClass.startsWith(OKHTTP)) {
                        methodProblem(reference, instruction.opcode)?.let { missing += it }
                    }
                    else -> {}
                }
            }
        }
    }
    if (ours == 0) missing += "the patch's own classes"

    for ((owner, name, parameters) in BY_NAME) {
        val classDef = classDefByOrNull(owner)
        val found = classDef?.methods?.any { method ->
            method.name == name && method.parameterTypes.size == parameters && AccessFlags.PUBLIC.isSet(method.accessFlags)
        } ?: false
        if (!found) missing += "method ${readable(owner)}.$name with $parameters parameter(s)"
    }
    return missing.toList()
}

private fun methodProblem(reference: MethodReference, opcode: Opcode): String? {
    val text = "method ${readable(reference.definingClass)}.${reference.name}" +
        "(${reference.parameterTypes.joinToString(", ") { readable(it.toString()) }})"
    val owner = classDefByOrNull(reference.definingClass) ?: return "class ${readable(reference.definingClass)}"
    val found = findMethod(owner, reference, HashSet())
    if (found == null) {
        // Inherited from java.lang.Object: nothing of the app's to check.
        return if (reference.name in OBJECT_METHODS) null else text
    }

    // The same name with another kind of call would pass here and fail on the phone.
    val static = AccessFlags.STATIC.isSet(found.accessFlags)
    val calledStatic = opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE
    if (static != calledStatic) return "$text, which is ${if (static) "static" else "not static"} in this app"
    val isInterface = AccessFlags.INTERFACE.isSet(owner.accessFlags)
    val calledOnInterface = opcode == Opcode.INVOKE_INTERFACE || opcode == Opcode.INVOKE_INTERFACE_RANGE
    if (!static && isInterface != calledOnInterface) {
        return "$text, whose class is ${if (isInterface) "an interface" else "not an interface"} in this app"
    }
    return null
}

/** Looks in the class, then in what it extends and implements, as far as those are part of the app. */
private fun findMethod(classDef: ClassDef, reference: MethodReference, seen: MutableSet<String>): Method? {
    if (!seen.add(classDef.type)) return null
    classDef.methods.firstOrNull { method ->
        method.name == reference.name && method.returnType == reference.returnType &&
            method.parameterTypes.map { it.toString() } == reference.parameterTypes.map { it.toString() }
    }?.let { return it }
    val parents = listOfNotNull(classDef.superclass) + classDef.interfaces
    for (parent in parents) {
        val parentDef = classDefByOrNull(parent) ?: continue
        findMethod(parentDef, reference, seen)?.let { return it }
    }
    return null
}

private fun findField(classDef: ClassDef, reference: FieldReference): Any? {
    var current: ClassDef? = classDef
    val seen = HashSet<String>()
    while (current != null && seen.add(current.type)) {
        current.fields.firstOrNull { it.name == reference.name && it.type == reference.type }?.let { return it }
        current = current.superclass?.let { classDefByOrNull(it) }
    }
    return null
}

/** Lokhttp3/OkHttpClient$Builder; -> okhttp3.OkHttpClient.Builder */
private fun readable(descriptor: String): String {
    val arrays = descriptor.takeWhile { it == '[' }.length
    val bare = descriptor.drop(arrays)
    val name = if (bare.startsWith("L") && bare.endsWith(";")) {
        bare.substring(1, bare.length - 1).replace('/', '.').replace('$', '.')
    } else {
        when (bare) {
            "Z" -> "boolean"; "B" -> "byte"; "S" -> "short"; "C" -> "char"; "I" -> "int"
            "J" -> "long"; "F" -> "float"; "D" -> "double"; "V" -> "void"
            else -> bare
        }
    }
    return name + "[]".repeat(arrays)
}

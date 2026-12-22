// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.misc.requesthook

import app.edbfi.patches.rifisfun.misc.extension.EXTENSION
import app.edbfi.patches.shared.hasFlags
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ATOMIC_BOOLEAN = "Ljava/util/concurrent/atomic/AtomicBoolean;"

/**
 * The send method of the app's Reddit request engine, which every Reddit API request runs through: it moves Reddit URLs
 * to oauth.reddit.com when it adds a token, builds the OkHttp request, sends it and parses the reply. R8 renamed the
 * engine and its methods.
 */
internal object SendFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
    strings = listOf("oauth.reddit.com", "https"),
    custom = { method, _ -> method.hasFlags(AccessFlags.PRIVATE) },
)

/**
 * The engine's subclasses that send a form (POST and PUT). Each turns its form, an array of AndroidX pairs, into the
 * request body, adding `api_type=json` unless the form has it.
 */
internal object FormBodyFingerprint : Fingerprint(
    parameters = listOf("Z", "[L"),
    strings = listOf("api_type", "json"),
)

/** The extension's stand-in for whether the app cancelled the engine's task. */
internal object IsCancelledFingerprint : Fingerprint(
    definingClass = "$EXTENSION/RequestHook;",
    name = "isCancelled",
    returnType = "Z",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { method, _ -> method.hasFlags(AccessFlags.STATIC) },
)

/** A subclass of the engine that sends a form, and its abstract method that returns the form. */
internal class FormRequest(val type: String, val getter: String, val pairs: String)

/** The engine's form subclasses, sorted by type. Fails unless each extends [engine] and has one abstract form getter. */
internal fun formRequests(engine: String): List<FormRequest> {
    val bodies = FormBodyFingerprint.matchAllOrNull()?.map { it.originalMethod }
        ?: throw PatchException("Found no form body builder in the request engine's subclasses")
    return bodies.map { body ->
        val type = body.definingClass
        val pairs = body.parameterTypes[1].toString()
        val classDef = classDefByOrNull(type) ?: throw PatchException("No class $type")
        if (classDef.superclass != engine) throw PatchException("$type doesn't extend the request engine $engine")
        val getters = classDef.methods.filter { AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == pairs }
        val getter = getters.singleOrNull() ?: throw PatchException("Expected one abstract form getter in $type, found ${getters.size}")
        FormRequest(type, getter.name, pairs)
    }.sortedBy { it.type }
}

/**
 * `isCancelled()` of the app's copy of AndroidX's `ModernAsyncTask`, renamed by R8 (`x4/a.p()`), which [engine]
 * extends through other classes. It is the only public final method there that takes nothing and returns a boolean, and
 * reads the flag that `cancel(boolean)`, the only one that takes and returns a boolean, sets.
 */
internal fun isCancelledMethod(engine: String): Method {
    val task = generateSequence(classDefByOrNull(engine)) { type -> type.superclass?.let { classDefByOrNull(it) } }.lastOrNull()
    if (task?.superclass != "Ljava/lang/Object;" || !AccessFlags.PUBLIC.isSet(task.accessFlags)) {
        throw PatchException("The request engine $engine doesn't extend a public task class of the app")
    }
    val isCancelled = task.booleanMethod()
    val cancel = task.booleanMethod("Z")
    if (isCancelled.flagUsedBy("get", listOf()) != cancel.flagUsedBy("set", listOf("Z"))) {
        throw PatchException("${task.type}->${isCancelled.name} doesn't read the flag ${cancel.name} sets")
    }
    return isCancelled
}

/** The class's only public final instance method that takes [parameters] and returns a boolean. */
private fun ClassDef.booleanMethod(vararg parameters: String): Method {
    val found = methods.filter {
        it.hasFlags(AccessFlags.PUBLIC, AccessFlags.FINAL) && !it.hasFlags(AccessFlags.STATIC) && it.returnType == "Z" &&
            it.parameterTypes.map { type -> type.toString() } == parameters.toList()
    }
    return found.singleOrNull() ?: throw PatchException("Expected one public final $type->(${parameters.joinToString("")})Z, found ${found.size}")
}

/** The one AtomicBoolean field of its class the method reads, on which it calls [operation]. */
private fun Method.flagUsedBy(
    operation: String,
    parameters: List<String>,
): FieldReference {
    val code = implementation?.instructions?.toList().orEmpty()
    val flags = code.filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { it.getReference<FieldReference>() }
        .filter { it.definingClass == definingClass && it.type == ATOMIC_BOOLEAN }
    val calls = code.mapNotNull { it.getReference<MethodReference>() }.filter { it.definingClass == ATOMIC_BOOLEAN }
    val call = calls.singleOrNull()
    if (call?.name != operation || call.parameterTypes.map { it.toString() } != parameters) {
        throw PatchException("$definingClass->$name doesn't $operation one flag")
    }
    return flags.singleOrNull() ?: throw PatchException("Expected one flag in $definingClass->$name, found ${flags.size}")
}

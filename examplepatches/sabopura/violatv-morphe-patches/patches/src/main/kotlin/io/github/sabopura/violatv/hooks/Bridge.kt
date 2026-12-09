package io.github.sabopura.violatv.hooks

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.cloneMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/*
 * Two ways the extension reaches the app's renamed code without naming it in Java:
 *  - a bridge: an empty static method of the extension whose body becomes a call of the app's method
 *    (`LA;->m(I)V`, static or not; the stub takes the receiver first), a new object of the app's class
 *    (`LA;-><init>(I)V`; the stub returns it), or a read of the app's field (`LA;->f:LT;`, static or
 *    not), so extension code calls the stub and the patch decides what it reaches on this version;
 *    or a number the patch found (`=3`), for a stub that takes nothing and returns an int;
 *  - an implemented interface: an extension class that declares the interface's methods in Java gets
 *    the app's renamed interface added, so the app can call it (a click handler, say).
 */

private fun Host.stubOf(stub: Ext): MutableMethod =
    mutableClass(stub.owner).methods.filter { it.name == stub.name && AccessFlags.STATIC.isSet(it.accessFlags) }.singleOrNull()
        ?: throw PatchException("Extension ${stub.owner}->${stub.name} must be exactly one static method")

private val String.isReference get() = startsWith('L') || startsWith('[')
private val String.width get() = if (this == "J" || this == "D") 2 else 1

/** A field a bridge reads: `LA;->f:LT;`. */
private class FieldTarget(val owner: String, val name: String, val type: String, val static: Boolean)

/** The field [target] names, or null when [target] is a method. */
private fun Host.fieldTarget(target: String): FieldTarget? {
    if (target.contains('(')) return null
    val owner = target.substringBefore("->")
    val name = target.substringAfter("->").substringBefore(':')
    val type = target.substringAfter(':')
    val ownerDef = classDef(owner) ?: throw PatchException("Bridge target class $owner is missing")
    val field = ownerDef.fields.firstOrNull { it.name == name && it.type == type }
        ?: throw PatchException("Bridge target $target is not a field of $owner")
    // The extension lives in its own package, so it reaches only public members of public classes.
    if (!AccessFlags.PUBLIC.isSet(field.accessFlags) || !AccessFlags.PUBLIC.isSet(ownerDef.accessFlags)) {
        throw PatchException("Bridge target $target is not public, so the extension cannot reach it")
    }
    return FieldTarget(owner, name, type, AccessFlags.STATIC.isSet(field.accessFlags))
}

/** The number a constant target (`=3`) stands for, or null when [target] names a method or a field. */
private fun constantOf(target: String): Int? =
    if (!target.startsWith("=")) null else target.drop(1).toIntOrNull() ?: throw PatchException("Bridge target $target is not a number")

/** Refuses a bridge whose stub cannot take the target's arguments or return its value. */
internal fun Host.checkBridge(stub: Ext, target: String) {
    val method = stubOf(stub)
    if (constantOf(target) != null) {
        if (method.parameterTypes.isNotEmpty() || method.returnType != "I") {
            throw PatchException("${stub.owner}->${stub.name} must take nothing and return an int to stand for $target")
        }
        requireEmpty(stub, method)
        return
    }
    fieldTarget(target)?.let { field ->
        val params = method.parameterTypes.map { it.toString() }
        val receiver = if (field.static) emptyList() else listOf(field.owner)
        val fits = { declared: String, actual: String -> declared == actual || (declared == "Ljava/lang/Object;" && actual.isReference) }
        if (params.size != receiver.size || !params.indices.all { fits(params[it], receiver[it]) } || !fits(method.returnType, field.type)) {
            throw PatchException("${stub.owner}->${stub.name}(${params.joinToString("")})${method.returnType} cannot read $target " +
                "(it must take ${receiver.joinToString("", "(", ")")} and return ${field.type}; Object may stand for a reference)")
        }
        requireEmpty(stub, method)
        return
    }
    val call = callTarget(target)
    val params = method.parameterTypes.map { it.toString() }
    val returns = if (call.kind == CONSTRUCTOR) call.signature.owner else call.signature.returns
    val fits = params.size == call.params.size && params.indices.all {
        params[it] == call.params[it] || (params[it] == "Ljava/lang/Object;" && call.params[it].isReference)
    } && (method.returnType == returns || (method.returnType == "Ljava/lang/Object;" && returns.isReference))
    if (!fits) {
        throw PatchException("${stub.owner}->${stub.name}(${params.joinToString("")})${method.returnType} cannot bridge to $target " +
            "(each parameter and the return must be the target's type, or Object for a reference)")
    }
    requireEmpty(stub, method)
}

private fun requireEmpty(stub: Ext, method: MutableMethod) {
    // An empty stub calls nothing. The gates' coverage build adds JaCoCo's probe setup, which is allowed:
    // `$jacocoInit()`, or after D8 desugars JaCoCo's constant-dynamic, `get()` of a synthetic nested class.
    val calls = method.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
    val probeSetup = { call: MethodReference ->
        call.name == "\$jacocoInit" ||
            (call.name == "get" && call.parameterTypes.isEmpty() && call.definingClass.startsWith(stub.owner.removeSuffix(";") + "$"))
    }
    if (calls.any { !probeSetup(it) }) {
        throw PatchException("${stub.owner}->${stub.name} is not an empty stub; a bridge replaces its whole body")
    }
}

/**
 * Replaces the stub's body with `check-cast` of each Object parameter to the target's type, then a
 * call of [target] with the stub's own parameters, and its result returned.
 */
internal fun Host.fillBridge(stub: Ext, target: String) {
    checkBridge(stub, target)
    val method = stubOf(stub)
    val implementation = method.implementation!!
    constantOf(target)?.let { value ->
        replaceBody(method, compileChecked(listOf("const v0, $value", "return v0").joinToString(System.lineSeparator()), method))
        return
    }
    fieldTarget(target)?.let { field ->
        val suffix = when {
            field.type.isReference -> "-object"
            field.type.width == 2 -> "-wide"
            else -> mapOf("Z" to "-boolean", "B" to "-byte", "C" to "-char", "S" to "-short")[field.type] ?: ""
        }
        val p0 = implementation.registerCount - (if (field.static) 0 else 1)
        val smali = buildString {
            if (!field.static && method.parameterTypes.single().toString() != field.owner) appendLine("check-cast v$p0, ${field.owner}")
            appendLine(if (field.static) "sget$suffix v0, $target" else "iget$suffix v0, v$p0, $target")
            appendLine(if (field.type.isReference) "return-object v0" else if (field.type.width == 2) "return-wide v0" else "return v0")
        }
        replaceBody(method, compileChecked(smali, method))
        return
    }
    val call = callTarget(target)
    val signature = call.signature
    val width = call.params.sumOf { it.width }
    val p0 = implementation.registerCount - width
    if (call.kind == CONSTRUCTOR) {
        // The new object goes in the local right below the parameters, so one range call takes it and them.
        // D8 may leave a stub that returns null without a local; a copy of it gets one.
        val target = if (p0 >= 1) method else method.cloneMutable(additionalRegisters = 1).also { replaceMethod(method, it) }
        val first = target.implementation!!.registerCount - width
        val made = first - 1
        val smali = buildString {
            var register = first
            method.parameterTypes.map { it.toString() }.forEachIndexed { i, declared ->
                if (declared != call.params[i]) appendLine("check-cast v$register, ${call.params[i]}")
                register += declared.width
            }
            appendLine("new-instance v$made, ${signature.owner}")
            appendLine("invoke-direct/range {v$made .. v${first + width - 1}}, ${call.initOwner}->${call.signature.name}(${call.signature.params.joinToString("")})V")
            appendLine("return-object v$made")
        }
        replaceBody(target, compileChecked(smali, target))
        return
    }
    val smali = buildString {
        var register = p0
        method.parameterTypes.map { it.toString() }.forEachIndexed { i, declared ->
            if (declared != call.params[i]) appendLine("check-cast v$register, ${call.params[i]}")
            register += declared.width
        }
        appendLine(if (width == 0) "invoke-${call.kind} {}, $target" else "invoke-${call.kind}/range {v$p0 .. v${p0 + width - 1}}, $target")
        when {
            signature.returns == "V" -> appendLine("return-void")
            signature.returns.isReference -> appendLine("move-result-object v0\nreturn-object v0")
            signature.returns.width == 2 -> appendLine("move-result-wide v0\nreturn-wide v0")
            else -> appendLine("move-result v0\nreturn v0")
        }
    }
    replaceBody(method, compileChecked(smali, method))
}

private const val CONSTRUCTOR = "constructor"

/** A method a bridge calls: how to invoke it, and the stub's parameters (the receiver first unless static or a constructor). */
private class CallTarget(val signature: MethodSignature, val kind: String, val params: List<String>, val initOwner: String = signature.owner)

private fun Host.callTarget(target: String): CallTarget {
    val signature = MethodSignature(target)
    val owner = classDef(signature.owner) ?: throw PatchException("Bridge target class ${signature.owner} is missing")
    val method = owner.methods.firstOrNull {
        it.name == signature.name && it.parameterTypes.map(CharSequence::toString) == signature.params && it.returnType == signature.returns
    }
    if (method == null) {
        // R8 strips trivial subclass constructors and invokes the superclass's <init> directly on the new instance.
        val superType = owner.superclass
        if (signature.name == "<init>" && superType != null && AccessFlags.PUBLIC.isSet(owner.accessFlags) &&
            owner.methods.none { it.name == "<init>" }
        ) {
            return CallTarget(signature, CONSTRUCTOR, signature.params, initOwner = superType)
        }
        throw PatchException("Bridge target $target is not a method of ${signature.owner}")
    }
    if (signature.name == "<clinit>") throw PatchException("Bridge target $target is a class initializer")
    // The extension lives in its own package, so it reaches only public members of public classes.
    if (!AccessFlags.PUBLIC.isSet(method.accessFlags) || !AccessFlags.PUBLIC.isSet(owner.accessFlags)) {
        throw PatchException("Bridge target $target is not public, so the extension cannot reach it")
    }
    if (signature.name == "<init>") return CallTarget(signature, CONSTRUCTOR, signature.params)
    val static = AccessFlags.STATIC.isSet(method.accessFlags)
    val kind = if (static) "static" else if (AccessFlags.INTERFACE.isSet(owner.accessFlags)) "interface" else "virtual"
    return CallTarget(signature, kind, (if (static) emptyList() else listOf(signature.owner)) + signature.params)
}

private fun replaceBody(method: MutableMethod, compiled: List<com.android.tools.smali.dexlib2.builder.BuilderInstruction>) {
    val implementation = method.implementation!!
    while (implementation.instructions.iterator().hasNext()) implementation.removeInstruction(0)
    compiled.forEach(implementation::addInstruction)
}

/** Refuses to add [iface] to [type] unless [type] declares every abstract method of it. */
internal fun Host.checkImplements(type: String, iface: String) {
    val face = classDef(iface) ?: throw PatchException("Interface $iface is missing")
    if (!AccessFlags.INTERFACE.isSet(face.accessFlags)) throw PatchException("$iface is not an interface")
    val owner = mutableClass(type)
    for (required in face.methods.filter { AccessFlags.ABSTRACT.isSet(it.accessFlags) }) {
        owner.methods.firstOrNull {
            it.name == required.name && it.parameterTypes.map(CharSequence::toString) == required.parameterTypes.map(CharSequence::toString) &&
                it.returnType == required.returnType && !AccessFlags.STATIC.isSet(it.accessFlags) && AccessFlags.PUBLIC.isSet(it.accessFlags)
        } ?: throw PatchException("$type must declare public ${required.name}(${required.parameterTypes.joinToString("")})${required.returnType} to implement $iface")
    }
}

internal fun Host.implement(type: String, iface: String) {
    checkImplements(type, iface)
    val interfaces = mutableClass(type).interfaces
    if (iface !in interfaces) interfaces += iface
}

package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.*
import com.android.tools.smali.dexlib2.iface.reference.*

internal class GboardMethodTarget(
    classType: String, val name: String, parameterTypes: List<String>, val returnType: String,
) {
    private val owner = classType
    val parameterTypes: List<String> = parameterTypes.toList()
    val descriptor: String = "(${this.parameterTypes.joinToString("")})$returnType"
    val reference: String = "$owner->$name$descriptor"
    val ownerDescriptor: String get() = owner

    fun resolve(context: BytecodePatchContext): MutableMethod = resolve(context.mutableClass(owner))
    fun resolve(ownerClass: MutableClass): MutableMethod = ownerClass.methods.firstOrNull(::matches) ?: error("Could not find $reference")

    fun resolveExact(ownerClass: MutableClass, label: String, expectedAccessFlags: Int? = null): MutableMethod {
        val exact = ownerClass.methods.filter(::matches)
        check(exact.size <= 1) { "Ambiguous $label target: $reference" }
        val target = exact.singleOrNull() ?: run {
            val near = ownerClass.methods.filter { it.definingClass == owner && it.name == name }
            check(near.isEmpty()) { "$label prototype drift: expected $reference, found ${near.joinToString { "(${it.parameterTypes.joinToString("")})${it.returnType}" }}" }
            error("Could not find $reference")
        }
        check((expectedAccessFlags == null || target.accessFlags == expectedAccessFlags) && target.implementation != null) { "$label access/implementation drift: $reference" }
        return target
    }

    fun resolveOrNull(context: BytecodePatchContext): MutableMethod? = runCatching { context.mutableClassDefByOrNull(owner)?.let(::resolveOrNull) }.getOrNull()
    fun resolveOrNull(ownerClass: MutableClass): MutableMethod? = runCatching { ownerClass.methods.firstOrNull(::matches) }.getOrNull()
    fun ownerClass(context: BytecodePatchContext): MutableClass = context.mutableClass(owner)
    fun matches(method: MethodReference): Boolean = method.definingClass == owner && method.name == name && method.parameterTypes == parameterTypes && method.returnType == returnType
    fun referenceNamed(replacementName: String): String = "$owner->$replacementName$descriptor"

    fun installHelper(
        context: BytecodePatchContext, name: String, accessFlags: Int, registerCount: Int, body: String,
    ) = context.addHelperMethodIfMissing(owner, name, parameterTypes, returnType, accessFlags, registerCount, body)
}

internal class GboardFieldTarget(classType: String, val name: String, val type: String) {
    private val owner = classType
    val reference: String = "$owner->$name:$type"
    val ownerDescriptor: String get() = owner
    fun resolve(context: BytecodePatchContext): MutableField = resolve(context.mutableClass(owner))
    fun resolve(ownerClass: MutableClass): MutableField = ownerClass.fields.firstOrNull(::matches) ?: error("Could not find $reference")
    fun resolveOrNull(context: BytecodePatchContext): MutableField? = runCatching { context.mutableClassDefByOrNull(owner)?.let(::resolveOrNull) }.getOrNull()
    fun resolveOrNull(ownerClass: MutableClass): MutableField? = runCatching { ownerClass.fields.firstOrNull(::matches) }.getOrNull()
    fun matches(field: FieldReference): Boolean = field.definingClass == owner && field.name == name && field.type == type
}

@JvmInline
internal value class GboardTypeTarget(val descriptor: String)

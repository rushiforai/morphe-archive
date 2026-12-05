package dev.jason.gboardpatches.patches.gboard.features.toolbar

import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction

internal const val PACKED_INVOKE_REGISTER_LIMIT = 16

internal enum class InvokeKind(val mnemonic: String) {
    STATIC("invoke-static"),
    VIRTUAL("invoke-virtual"),
    INTERFACE("invoke-interface"),
    DIRECT("invoke-direct"),
}

internal fun BytecodePatchContext.checkInvokeKind(descriptor: String, kind: InvokeKind, what: String) {
    val owner = descriptor.substringBefore("->")
    val classDef = classDefByOrNull(owner) ?: error("$what refers to $descriptor, but $owner is not in the APK at all")
    val method = classDef.methods.singleOrNull { it.toDescriptor() == descriptor }
        ?: error("$what refers to $descriptor, which $owner does not declare")
    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    val isInterface = AccessFlags.INTERFACE.isSet(classDef.accessFlags)
    check(isStatic == (kind == InvokeKind.STATIC)) {
        "$what emits ${kind.mnemonic} for $descriptor, which is ${if (isStatic) "" else "not "}static"
    }
    if (isStatic) return
    if (isInterface && AccessFlags.PRIVATE.isSet(method.accessFlags)) {
        check(kind == InvokeKind.DIRECT) {
            "$what emits ${kind.mnemonic} for private interface method $descriptor; use invoke-direct"
        }
        return
    }
    check(isInterface == (kind == InvokeKind.INTERFACE)) {
        "$what emits ${kind.mnemonic} for $descriptor, but $owner is ${if (isInterface) "an interface" else "a class"}"
    }
    if (isStatic || isInterface) return
    val isDirect = classDef.directMethods.any { it.toDescriptor() == descriptor }
    check(isDirect == (kind == InvokeKind.DIRECT)) {
        "$what emits ${kind.mnemonic} for $descriptor, which is a ${if (isDirect) "direct (private or constructor)" else "virtual"} method"
    }
}

internal const val MAX_CONST_4_VALUE = 7
internal const val MAX_CONST_16_SAFE = 32767

internal fun requireSmaliSafe(literal: String, what: String, id: String) {
    require(
        !literal.contains('"') &&
            !literal.contains('\\') &&
            !literal.contains('\n') &&
            !literal.contains('\r'),
    ) {
        "$what on $id contains a character smali can't carry unparsed — " +
            "use the resource-id variant for that shape"
    }
}

internal fun Instruction.opcodeName(): String = opcode.name.uppercase().replace('-', '_').replace('/', '_')

internal fun Method.toDescriptor(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

internal fun Method.calledDescriptors(): List<String> =
    implementation?.instructions?.toList().orEmpty()
        .mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() }

internal inline fun <T> Collection<T>.sole(lazyMessage: (Int) -> String): T {
    check(size == 1) { lazyMessage(size) }
    return single()
}

internal fun BytecodePatchContext.methodsMatching(predicate: (Method) -> Boolean): List<Method> {
    val found = mutableListOf<Method>()
    classDefForEach { classDef -> classDef.methods.filterTo(found, predicate) }
    return found
}

internal fun MutableMethod.assertRegisterCount(expected: Int, what: String): Int {
    val actual = implementation?.registerCount ?: error("$what has no implementation")
    check(actual == expected) { "$what has $actual registers, expected $expected" }
    return actual
}

internal fun validateScratchRegisters(scratch: List<Int>, avoid: List<Int>, what: String, registerCount: Int? = null) {
    check(scratch.distinct().size == scratch.size) { "Scratch registers $scratch are not distinct in $what" }
    check(scratch.intersect(avoid.toSet()).isEmpty()) { "Scratch registers $scratch collide with $avoid in $what" }
    check(scratch.all { it < PACKED_INVOKE_REGISTER_LIMIT }) { "Scratch registers $scratch do not all fit a 35c invoke's nibbles in $what" }
    check(scratch.all { it >= 0 }) { "Scratch registers $scratch include a negative slot in $what" }
    if (registerCount != null) {
        check(scratch.all { it < registerCount }) { "Scratch registers $scratch do not all fit $what's $registerCount-register frame" }
    }
}
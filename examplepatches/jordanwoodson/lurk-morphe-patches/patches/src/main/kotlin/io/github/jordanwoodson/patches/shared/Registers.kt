package io.github.jordanwoodson.patches.shared

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

/**
 * Morphe silently drops a non-range `invoke-*` whose register is above v15: the patch applies without
 * an error and the call is simply missing from the patched dex. These helpers make that impossible to
 * write by accident. Build injected calls with [invokeStatic] (or [invoke]) from numeric registers, or
 * guard a hand-written `invoke-static { p0, p1 }` with [requireLowRegisters].
 */

internal fun Method.isStatic(): Boolean = AccessFlags.STATIC.isSet(accessFlags)

/** How many registers a value of [type] takes: two for a long or a double. */
internal fun registerWidth(type: CharSequence): Int = if (type.toString() == "J" || type.toString() == "D") 2 else 1

/** The register widths of the method's parameters in register order: `this` first for an instance method. */
private fun Method.parameterWidths(): List<Int> =
    (if (isStatic()) emptyList() else listOf(1)) + parameterTypes.map { registerWidth(it) }

/** How many registers the method's parameters take, `this` included. They are its highest registers. */
internal fun Method.parameterRegisterCount(): Int = parameterWidths().sum()

/** How many local registers the method has: v0 up to the first parameter register. */
internal fun Method.localCount(): Int = implementation!!.registerCount - parameterRegisterCount()

/**
 * The register number of parameter [index] as smali's `p` registers count them (0 is `this` for instance
 * methods), as a v register. For a parameter of the signature prefer [argumentRegister], which doesn't
 * depend on whether the method is static.
 */
internal fun Method.parameterRegister(index: Int): Int {
    val widths = parameterWidths()
    if (index !in widths.indices) throw PatchException("$definingClass->$name has no parameter $index")
    return localCount() + widths.take(index).sum()
}

/** Every register of the method's parameters, lowest first; `this` is the first one for instance methods. */
internal fun Method.parameterRegisters(): List<Int> =
    parameterWidths().runningFold(localCount()) { register, width -> register + width }.dropLast(1)

/**
 * The register of the method's declared parameter [index]: 0 is the first parameter of its signature,
 * whether the method is static or not and however wide the parameters before it are. Use it instead of a
 * literal `pN`, which names another parameter once R8 makes the method static (or the reverse) and still
 * compiles. With [type] it also fails unless the parameter has exactly that type descriptor.
 */
internal fun Method.argumentRegister(index: Int, type: String? = null): Int {
    if (index !in parameterTypes.indices) {
        throw PatchException("$definingClass->$name has no parameter $index: (${parameterTypes.joinToString("")})")
    }
    if (type != null && parameterTypes[index].toString() != type) {
        throw PatchException(
            "$definingClass->$name: parameter $index is ${parameterTypes[index]}, the patch expects $type",
        )
    }
    return localCount() + (if (isStatic()) 0 else 1) + parameterTypes.take(index).sumOf { registerWidth(it) }
}

/** The register holding `this`. Fails for a static method, where a literal `p0` would be its first parameter. */
internal fun Method.thisRegister(): Int {
    if (isStatic()) throw PatchException("$definingClass->$name is static, the patch expects an instance method")
    return localCount()
}

/**
 * Fails unless every one of [registers] fits a non-range invoke (v0..v15), so a hand-written
 * `invoke-static { p0, p1 }` can't vanish when a later app version adds locals to the method.
 * [what] names the hook in the error.
 */
internal fun Method.requireLowRegisters(what: String, vararg registers: Int) {
    val high = registers.filter { it > 15 }
    if (high.isNotEmpty()) {
        throw PatchException(
            "$what: $definingClass->$name keeps ${high.joinToString { "v$it" }} above v15; " +
                "a non-range invoke there would be dropped silently. Use invokeStatic() or /range.",
        )
    }
}

/** [requireLowRegisters] for every parameter register of the method. */
internal fun Method.requireLowParameterRegisters(what: String) =
    requireLowRegisters(what, *parameterRegisters().toIntArray())

/**
 * A static call as one smali line: the plain form when every register is v15 or below, the `/range`
 * form otherwise. The range form needs contiguous registers; when they aren't, the helper fails with a
 * message instead of emitting a call that would be dropped. Copy the values into fresh low locals
 * first in that case (`move-object/from16 v0, p1` after `requireLocals`).
 */
internal fun invokeStatic(method: String, vararg registers: Int) = invoke("invoke-static", method, *registers)

/** [invokeStatic] for any `invoke-*` [kind] (`invoke-virtual`, `invoke-interface`, ...). */
internal fun invoke(kind: String, method: String, vararg registers: Int): String {
    if (registers.isEmpty()) return "$kind {}, $method"
    if (registers.all { it <= 15 }) return "$kind { ${registers.joinToString { "v$it" }} }, $method"
    val contiguous = registers.withIndex().all { (i, register) -> register == registers[0] + i }
    if (!contiguous) {
        throw PatchException(
            "Lurk: registers ${registers.joinToString { "v$it" }} for $method are above v15 and not contiguous; " +
                "copy them into low registers before the call",
        )
    }
    return "$kind/range { v${registers.first()} .. v${registers.last()} }, $method"
}

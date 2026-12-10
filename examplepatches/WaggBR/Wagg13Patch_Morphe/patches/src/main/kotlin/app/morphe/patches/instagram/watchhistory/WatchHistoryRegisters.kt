/*
 * Copyright (C) 2026 rex <https://github.com/xboyrex/rex-ig-lite>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.patches.instagram.watchhistory

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.findFreeRegister
import com.android.tools.smali.dexlib2.AccessFlags

private fun CharSequence.registerWidth(): Int = if (this == "J" || this == "D") 2 else 1

private fun MutableMethod.declaredParameterWidth(): Int =
    parameterTypes.sumOf { type -> type.registerWidth() }

internal fun parameterRegisterStart(method: MutableMethod): Int {
    val implementation = method.implementation
        ?: throw PatchException("${method.definingClass}->${method.name} has no implementation")
    val receiverWidth = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    val start = implementation.registerCount - method.declaredParameterWidth() - receiverWidth
    if (start < 0) throw PatchException("Invalid register count for ${method.definingClass}->${method.name}")
    return start
}

internal fun declaredParameterRegister(method: MutableMethod, parameterIndex: Int): Int {
    if (parameterIndex !in method.parameterTypes.indices) {
        throw PatchException("Invalid parameter index $parameterIndex for ${method.definingClass}->${method.name}")
    }
    val receiverWidth = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    return parameterRegisterStart(method) + receiverWidth +
        method.parameterTypes.take(parameterIndex).sumOf { type -> type.registerWidth() }
}

internal fun MutableMethod.parameterRegister(descriptor: String): Int {
    val index = parameterTypes.indexOfFirst { it.toString() == descriptor }
    if (index < 0) throw PatchException("Method $this has no $descriptor parameter")
    return declaredParameterRegister(this, index)
}

internal fun MutableMethod.parameterBlock(): List<Int> =
    (parameterRegisterStart(this) until (implementation?.registerCount ?: 0)).toList()

/**
 * Reserves [count] distinct registers that are dead at [index] and no higher than [maximum]
 * (15 for 4-bit operands, 255 for 8-bit ones).
 */
internal fun MutableMethod.reserveFreeRegisters(
    index: Int,
    count: Int,
    maximum: Int,
    excluded: Collection<Int> = parameterBlock(),
): List<Int> {
    val skipped = excluded.toMutableList()
    val reserved = mutableListOf<Int>()
    while (reserved.size < count) {
        val register = try {
            findFreeRegister(index, skipped)
        } catch (_: IllegalArgumentException) {
            throw PatchException("Only ${reserved.size} of $count free registers <= v$maximum at index $index of $this")
        }
        skipped += register
        if (register <= maximum) reserved += register
    }
    return reserved
}

// `/16` forms accept any register, so values can be staged into and out of the high registers
// of a dense method.
internal fun moveObject(destination: Int, source: Int) = "move-object/16 v$destination, v$source"

internal fun <T> requireOne(
    label: String,
    candidates: Collection<T>,
    describe: (T) -> Any? = { it },
): T = candidates.singleOrNull()
    ?: throw PatchException(
        "Expected one $label, found ${candidates.size}: ${candidates.joinToString { describe(it).toString() }}",
    )

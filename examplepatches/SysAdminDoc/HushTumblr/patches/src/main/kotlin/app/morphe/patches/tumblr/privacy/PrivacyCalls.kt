/*
 * Forked from https://github.com/SysAdminDoc/HushPinterest at debdac4 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.privacy

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

/** A complete method identity, including overloads. */
internal fun MethodReference.identity(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

internal fun Instruction.callReference(): MethodReference? =
    if (opcode in INVOKES) (this as? ReferenceInstruction)?.reference as? MethodReference else null

private val INVOKES = setOf(
    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE,
    Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE,
    Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE,
)

/** Prepared outside the class pool, including parsed instructions and preserved method metadata. */
internal data class PrivacyMethodEdit(val original: String, val replacement: ImmutableMethod) {
    fun apply(context: BytecodePatchContext) {
        val owner = context.mutableClassDefBy(replacement.definingClass)
        val method = owner.methods.single { it.identity() == original }
        owner.methods.remove(method)
        owner.methods.add(replacement.toMutable())
    }
}

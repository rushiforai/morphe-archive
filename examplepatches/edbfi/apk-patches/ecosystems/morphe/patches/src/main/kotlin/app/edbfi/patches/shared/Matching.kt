// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.numberOfParameterRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The one element, else a [PatchException] with how many of [what] there are. */
internal fun <T> Collection<T>.one(what: String): T = singleOrNull() ?: throw PatchException("Expected one $what, found $size")

/**
 * Whether the method has every one of [flags], whatever others it has. A fingerprint's `accessFlags` must equal the
 * method's flags, so a fingerprint that needs only some of them checks them with this in its `custom` condition.
 */
internal fun Method.hasFlags(vararg flags: AccessFlags): Boolean = flags.all { it.isSet(accessFlags) }

/** Registers before p0. The patcher counts the receiver and both halves of long and double parameters. */
internal fun Method.localRegisters(): Int {
    val registers = implementation?.registerCount ?: throw PatchException("$definingClass->$name has no implementation")
    return registers - numberOfParameterRegisters
}

/** The method's parameter types as smali writes them: `Landroid/content/Context;I`. */
internal val MethodReference.parameterList: String
    get() = parameterTypes.joinToString("")

/** The method's parameter types and return type as smali writes them: `(Landroid/content/Context;I)Z`. */
internal val MethodReference.prototype: String
    get() = "($parameterList)$returnType"

/** The method as smali names it in a call. */
internal fun MethodReference.smali() = "$definingClass->$name$prototype"

/** The field as smali names it in a read or write. */
internal fun FieldReference.smali() = "$definingClass->$name:$type"

/** The one method this one calls with [opcode] that [accepts] takes, however often, else a [PatchException] naming [what]. */
internal fun Method.callee(
    what: String,
    opcode: Opcode,
    accepts: (MethodReference) -> Boolean,
): MethodReference = implementation?.instructions?.toList().orEmpty().filter { it.opcode == opcode }.mapNotNull { it.getReference<MethodReference>() }
    .filter(accepts).distinct().one("$what in $definingClass->$name")

/** Whether [reference] names [method]: same class, name, parameter types and return type. */
internal fun isCallTo(
    reference: MethodReference?,
    method: MethodReference,
) = reference != null && reference.definingClass == method.definingClass && reference.name == method.name && reference.prototype == method.prototype

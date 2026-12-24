// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Injected code names the extension's methods in smali, which no compiler checks: a method since renamed or given
// another signature would only fail in the app. The helpers in Hooks.kt look each one up as they assemble the code.

/** The extension's method that smali names [reference], with [flags]. */
internal fun extensionMethod(
    reference: String,
    vararg flags: AccessFlags,
): Method {
    val owner = classDefByOrNull(reference.substringBefore("->"))?.takeIf { AccessFlags.PUBLIC.isSet(it.accessFlags) }
        ?: throw PatchException("The extension added no public class for $reference")
    return owner.methods.named(reference, *flags)
}

internal fun Iterable<Method>.named(
    reference: String,
    vararg flags: AccessFlags,
): Method = singleOrNull { it.smali() == reference && it.hasFlags(*flags) }
    ?: throw PatchException("The extension has no ${flags.joinToString(" ")} $reference")

/**
 * Fills a stand-in, the extension's static `native` method that smali names [reference], through which it calls the app:
 * the method becomes [code], with [locals] registers before its parameters.
 */
internal fun fillStandIn(
    reference: String,
    locals: Int,
    code: String,
): Edit = filled(reference, locals, code).let { Edit { it.putInClass() } }

/** Fills a stand-in that returns an option's [value], which goes in as a literal, not as smali source. */
internal fun fillStandIn(
    reference: String,
    value: String,
): Edit {
    if (!reference.endsWith("()Ljava/lang/String;")) throw PatchException("$reference doesn't return an option")
    val filled = filled(reference, locals = 1, "const-string v0, \"\"\nreturn-object v0")
    filled.rewriteStrings { value }.apply()
    return Edit { filled.putInClass() }
}

private fun filled(
    reference: String,
    locals: Int,
    code: String,
): MutableMethod {
    val standIn = extensionMethod(reference, AccessFlags.STATIC, AccessFlags.NATIVE)
    val flags = standIn.accessFlags and AccessFlags.NATIVE.value.inv()
    val method = newMethod(standIn.definingClass, standIn.name, standIn.parameterTypes.map { it.toString() }, standIn.returnType, flags, locals, code)
    method.instructions.mapNotNull { it.getReference<MethodReference>() }.forEach(::checkPublic)
    return method
}

/** Throws unless [reference], if to one of the app's methods, can be called from the extension's package. */
private fun checkPublic(reference: MethodReference) {
    val owner = classDefByOrNull(reference.definingClass) ?: return
    // A method no app class declares is Android's, inherited by the owner.
    val method = generateSequence(owner) { type -> type.superclass?.let { classDefByOrNull(it) } }
        .firstNotNullOfOrNull { type -> type.methods.singleOrNull { it.name == reference.name && it.prototype == reference.prototype } }
    if (!AccessFlags.PUBLIC.isSet(owner.accessFlags) || (method != null && !AccessFlags.PUBLIC.isSet(method.accessFlags))) {
        throw PatchException("The extension can't call ${reference.smali()}, which isn't public")
    }
}

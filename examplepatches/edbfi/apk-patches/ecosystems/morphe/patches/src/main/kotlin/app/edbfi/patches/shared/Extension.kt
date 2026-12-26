// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.shared

import app.edbfi.behaviour.app.AppMethod
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** One of the extension's classes, by its smali [type]. A patch names a method of it, and the class says the rest. */
internal class Facade(val type: String) {
    /** The one method of this name. */
    fun method(name: String): Method {
        val owner = classDefByOrNull(type) ?: throw PatchException("The extension added no $type")
        return owner.methods.filter { it.name == name }.one("$name in $type")
    }

    /** The one method of this name as smali names it in a call. The helpers in Hooks.kt check how the code calls it. */
    operator fun get(name: String): String = method(name).smali()
}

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
): Method = singleOrNull { it.smali() == reference && flags.all { flag -> flag.isSet(it.accessFlags) } }
    ?: throw PatchException("The extension has no ${flags.joinToString(" ")} $reference")

/**
 * Fills [standIn], a static `native` method of the extension through which it calls the app: the method becomes [code],
 * with [locals] registers before its parameters.
 */
internal fun fillStandIn(
    standIn: Method,
    locals: Int,
    code: String,
) = filled(standIn, locals, code).putInClass()

/** Fills a stand-in with a call of the app's [method] and its own parameters, the first the object it is called on, if any. */
internal fun fillStandIn(
    standIn: Method,
    method: AppMethod,
) {
    val target = method.find()
    if ((target.parameterTypes + target.returnType).any { it.toString() in listOf("J", "D") }) throw PatchException("$method takes or returns a long or double")
    val returns = standIn.returnType != "V"
    if (returns && standIn.returnType != target.returnType) throw PatchException("${standIn.smali()} doesn't return what $method does")
    val static = AccessFlags.STATIC.isSet(target.accessFlags)
    val takes = (if (static) "" else "Ljava/lang/Object;") + target.parameterList
    if (standIn.parameterList != takes) throw PatchException("${standIn.smali()} doesn't take what $method does")
    val kind = when {
        static -> "static"
        AccessFlags.INTERFACE.isSet(classDefByOrNull(target.definingClass)!!.accessFlags) -> "interface"
        else -> "virtual"
    }
    val count = target.parameterTypes.size + if (static) 0 else 1
    val cast = if (static) "" else "check-cast p0, ${target.definingClass}\n"
    val call = "invoke-$kind { ${(0 until count).joinToString { "p$it" }} }, ${target.smali()}"
    // The result can take a parameter's register, if there is one.
    val result = if (count == 0) "v0" else "p0"
    val leave = if (returns) "${moveResult(target.smali(), result)}\n${returnResult(target.returnType, result)}" else "return-void"
    fillStandIn(standIn, if (count == 0) 1 else 0, "$cast$call\n$leave")
}

/** Fills a stand-in that returns an option's [value], which goes in as a literal, not as smali source. */
internal fun fillStandIn(
    standIn: Method,
    value: String,
) {
    if (standIn.prototype != "()Ljava/lang/String;") throw PatchException("${standIn.smali()} doesn't return an option")
    val filled = filled(standIn, locals = 1, "const-string v0, \"\"\nreturn-object v0")
    filled.rewriteStrings(1, "option value") { value }
    filled.putInClass()
}

private fun filled(
    standIn: Method,
    locals: Int,
    code: String,
): MutableMethod {
    if (!AccessFlags.STATIC.isSet(standIn.accessFlags) || !AccessFlags.NATIVE.isSet(standIn.accessFlags)) throw PatchException("${standIn.smali()} is no stand-in")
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

// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.shared

import app.edbfi.behaviour.app.AppField
import app.edbfi.behaviour.app.AppMethod
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.Method

/** The app's method, checked to be the one meant. */
internal fun AppMethod.find(): Method {
    val type = classDefByOrNull(owner)
    val method = type?.methods?.singleOrNull { it.smali() == toString() } ?: throw PatchException("The app has no $this")
    val problem = problem(
        object : AppMethod.Code {
            override fun sourceFile() = type.sourceFile

            override fun literals() = method.literals()

            override fun classLiterals() = type.methods.flatMap { it.literals() }
        },
    )
    if (problem != null) throw PatchException(problem)
    return method
}

private fun Method.literals() = implementation?.instructions?.mapNotNull { it.string }.orEmpty()

/** The app's method to change, checked to be the one meant. */
internal fun AppMethod.mutable(): MutableMethod = find().getMutableMethod()

/** The method as smali names it in a call, once checked to be the one meant. */
internal fun AppMethod.smali() = find().smali()

/** Matches a call of the app's method, once checked to be the one meant. */
internal fun callOf(method: AppMethod): InstructionFilter = methodCall(method.smali())

/** The field as smali names it in a read or write, once checked to be there. */
internal fun AppField.smali(): String {
    if (classDefByOrNull(owner)?.fields?.any { it.smali() == toString() } != true) throw PatchException("The app has no $this")
    return toString()
}

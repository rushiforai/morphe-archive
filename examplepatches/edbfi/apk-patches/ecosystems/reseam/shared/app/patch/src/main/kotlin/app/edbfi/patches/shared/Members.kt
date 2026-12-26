// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.shared

import app.edbfi.behaviour.app.AppField
import app.edbfi.behaviour.app.AppMethod
import app.reseam.patch.FieldTarget
import app.reseam.patch.MethodTarget
import app.reseam.patch.dex.Method
import app.reseam.patch.dex.stringValue
import app.reseam.patch.fieldTarget
import app.reseam.patch.methodTarget

/** The app's method, checked to be the one meant when a patch first uses it. */
fun AppMethod.target(): MethodTarget = methodTarget(toString()) {
    val method = checkNotNull(bytecode.findClass(owner)?.method(name, prototype)) { "The app has no ${this@target}" }
    val problem = problem(object : AppMethod.Code {
        override fun sourceFile() = method.classDef.sourceFile

        override fun literals(inClass: Boolean) = (if (inClass) method.classDef.methods.asSequence() else sequenceOf(method))
            .flatMap { it.literals() }.asIterable()
    })
    check(problem == null) { "$problem" }
    method
}

private fun Method.literals() = instructions.asSequence().mapNotNull { it.stringValue }

/** The app's field, checked to be there when a patch first uses it. */
fun AppField.target(): FieldTarget = fieldTarget(toString()) {
    val field = bytecode.findClass(owner)?.field(name)
    checkNotNull(field?.takeIf { it.fieldType == type }) { "The app has no ${this@target}" }
}

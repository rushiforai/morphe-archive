package io.github.wunderwungiel.patches.stepsapp

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal fun MutableClass.exactMethod(name: String, parameters: List<String>, result: String): MutableMethod =
    methods.singleOrNull {
        it.name == name && it.returnType == result && it.parameterTypes.map(CharSequence::toString) == parameters
    } ?: throw PatchException("Missing or ambiguous StepsApp method: $type->$name.")

internal fun MutableClass.replaceBody(method: Method, body: MutableMethodImplementation) {
    val replacement = ImmutableMethod(type, method.name, method.parameters, method.returnType,
        method.accessFlags, method.annotations, method.hiddenApiRestrictions, body).toMutable()
    if (!methods.remove(method)) throw PatchException("StepsApp method to replace is missing.")
    methods.add(replacement)
}

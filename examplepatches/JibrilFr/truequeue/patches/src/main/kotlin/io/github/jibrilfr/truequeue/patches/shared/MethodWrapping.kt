package io.github.jibrilfr.truequeue.patches.shared

import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The instruction that calls this method on an object of its class. */
internal val MethodReference.invoke: String
    get() = when {
        this is Method && AccessFlags.PRIVATE.isSet(accessFlags) -> "invoke-direct"
        AccessFlags.INTERFACE.isSet(classDefBy(definingClass).accessFlags) -> "invoke-interface"
        else -> "invoke-virtual"
    }

/**
 * Renames a method, and adds another one that runs in its place. The original can still be changed or wrapped by other
 * patches, whether they run before or after this one.
 *
 * @param newName The new name of the original method.
 * @param smali The code that runs instead, made from the instruction that calls the original method with its parameters.
 */
internal fun MethodReference.wrap(newName: String, smali: (callOriginal: String) -> String) {
    val original: MutableMethod = getMutableMethod()
    val replacedName = original.name
    original.setName(newName)

    val parameters = original.parameterTypes.map { it.toString() }
    require(parameters.none { it == "J" || it == "D" }) { "Wide parameters are not supported: $original" }
    val registers = (0..parameters.size).joinToString { "p$it" }

    mutableClassDefBy(original.definingClass).addMethod(
        name = replacedName,
        // The original keeps its lock. The added code does not need it.
        accessFlags = AccessFlags.getAccessFlagsForMethod(original.accessFlags)
            .filter { it != AccessFlags.DECLARED_SYNCHRONIZED && it != AccessFlags.SYNCHRONIZED },
        returnType = original.returnType,
        parameters = parameters,
        smali = smali("${original.invoke} { $registers }, $original"),
    )
}

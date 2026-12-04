package app.axandel.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

// Small bytecode helpers shared by the Amazon and Discord patches.

internal val MutableMethod.isStatic: Boolean
    get() = (accessFlags and AccessFlags.STATIC.value) != 0

/** The void method of this class with exactly these parameter types, or null. */
internal fun MutableClass.findMethod(name: String, parameters: List<String>): MutableMethod? =
    methods.firstOrNull { method ->
        method.name == name &&
            method.returnType == "V" &&
            method.parameterTypes.map { it.toString() } == parameters
    }

/**
 * Adds a void method with the given smali body. The method has no local registers: the body
 * may only use the parameter registers (p0 is `this`).
 */
internal fun MutableClass.addVoidMethod(
    name: String,
    parameters: List<String>,
    smali: String,
    isProtected: Boolean = false,
) {
    val access = if (isProtected) AccessFlags.PROTECTED.value else AccessFlags.PUBLIC.value
    val registers = 1 + parameters.sumOf { if (it == "J" || it == "D") 2 else 1 }
    val method = ImmutableMethod(
        type,
        name,
        parameters.map { ImmutableMethodParameter(it, null, null) },
        "V",
        access,
        null,
        null,
        MutableMethodImplementation(registers),
    ).toMutable()
    method.addInstructions(0, smali)
    methods.add(method)
}

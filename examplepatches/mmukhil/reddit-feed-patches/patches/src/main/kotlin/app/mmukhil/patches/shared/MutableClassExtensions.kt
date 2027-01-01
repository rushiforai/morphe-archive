package app.mmukhil.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/**
 * @return Smali reference of the added field.
 */
internal fun MutableClass.addField(name: String, type: String, extraAccessFlags: Int = 0): String {
    val accessFlags = AccessFlags.PUBLIC.value or extraAccessFlags
    val field = ImmutableField(this.type, name, type, accessFlags, null, null, null).toMutable()
    if (AccessFlags.STATIC.isSet(accessFlags)) staticFields.add(field) else instanceFields.add(field)
    return "${this.type}->$name:$type"
}

/**
 * @param localRegisters Number of registers besides the parameters.
 * @return Smali reference of the added method.
 */
internal fun MutableClass.addStaticMethod(
    name: String,
    parameterTypes: List<String>,
    returnType: String,
    localRegisters: Int,
    smali: String,
    extraAccessFlags: Int = 0
): String {
    methods.add(
        ImmutableMethod(
            type,
            name,
            parameterTypes.map { ImmutableMethodParameter(it, null, null) },
            returnType,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or extraAccessFlags,
            null,
            null,
            MutableMethodImplementation(localRegisters + parameterTypes.size)
        ).toMutable().apply { addInstructions(0, smali) }
    )
    return "$type->$name(${parameterTypes.joinToString("")})$returnType"
}

package me.toidicakhia.patches.util

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableField

/** Returns the number of register words occupied by `this` (if non-static) and all parameters. */
internal fun Method.parameterRegisterCount(): Int {
    val receiverWords = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val paramWords = parameterTypes.sumOf { type ->
        val desc = type.toString()
        if (desc == "J" || desc == "D") 2 else 1
    }
    return receiverWords + paramWords
}

/** Returns the number of local registers in this method, or `null` if it has no implementation. */
internal fun Method.localRegisterCountOrNull(): Int? =
    implementation?.let { it.registerCount - parameterRegisterCount() }

/** Returns the number of local registers in this method, throwing if it has no implementation. */
internal fun Method.localRegisterCount(): Int =
    localRegisterCountOrNull()
        ?: throw PatchException("$definingClass->$name has no implementation")

/** Ensures this method exposes at least [minLocals] local registers and returns that count. */
internal fun Method.requireLocalRegisters(minLocals: Int, label: String): Int {
    val locals = implementation?.let { it.registerCount - parameterRegisterCount() }
        ?: throw PatchException("$label: $definingClass->$name has no implementation")
    if (locals < minLocals) {
        throw PatchException(
            "$label: $definingClass->$name needs $minLocals local register(s), found $locals",
        )
    }
    return locals
}

/** Adds a public instance field named [name] with descriptor [type] if not already present. */
internal fun MutableClass.addPublicInstanceField(
    name: String,
    type: String,
    extraAccessFlags: Int = 0,
) {
    if (fields.any { it.name == name }) return
    val field = MutableField(
        ImmutableField(
            this.type,
            name,
            type,
            AccessFlags.PUBLIC.value or extraAccessFlags,
            null,
            emptySet(),
            emptySet(),
        ),
    )
    fields.add(field)
    if (instanceFields.none { it.name == name }) {
        instanceFields.add(field)
    }
}

/** Returns the string form of the reference on instruction [index], or `null` if absent. */
internal fun List<Instruction>.referenceStringAt(index: Int): String? =
    (getOrNull(index) as? ReferenceInstruction)?.reference?.toString()

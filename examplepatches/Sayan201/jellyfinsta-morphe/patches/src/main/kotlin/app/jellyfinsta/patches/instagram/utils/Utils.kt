/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.utils

import app.jellyfinsta.patches.instagram.misc.settings.SettingsStatusLoadFingerprint
import app.jellyfinsta.patches.instagram.utils.Constants.SSTS_DESCRIPTOR
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

fun enableSettings(functionName: String) {
    SettingsStatusLoadFingerprint.method.addInstruction(
        0,
        SSTS_DESCRIPTOR.format(functionName),
    )
}

fun classNameToExtension(descriptor: String): String =
    descriptor.removePrefix("L").removeSuffix(";").replace('/', '.')

fun Fingerprint.changeFirstString(newValue: String) {
    method.apply {
        val index = indexOfFirstInstructionOrThrow(Opcode.CONST_STRING)
        val register = getInstruction<OneRegisterInstruction>(index).registerA
        replaceInstruction(
            index,
            BuilderInstruction21c(
                Opcode.CONST_STRING,
                register,
                ImmutableStringReference(newValue),
            ),
        )
    }
}

fun parameterRegisterStart(method: MutableMethod): Int {
    val totalRegisters = method.implementation!!.registerCount
    val paramRegisters = method.parameterTypes.sumOf { type ->
        if (type.toString() == "J" || type.toString() == "D") 2 else 1
    } + if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    return totalRegisters - paramRegisters
}

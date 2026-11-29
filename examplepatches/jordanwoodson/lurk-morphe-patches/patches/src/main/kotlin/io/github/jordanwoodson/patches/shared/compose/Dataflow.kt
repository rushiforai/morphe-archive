package io.github.jordanwoodson.patches.shared.compose

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import io.github.jordanwoodson.patches.shared.MOVES
import io.github.jordanwoodson.patches.shared.argumentRegister
import io.github.jordanwoodson.patches.shared.writes

// The register checks that used to be here (requireUnwritten, overwrittenNext, requireNoBranchTo, sourceOf)
// are in patches/shared/RegisterFlow.kt, with the ones Twitch's patches use.

/**
 * The type of the constructor parameter Kotlin checks against [name] ("saveQueryUseCase"), found through the
 * register its checkNotNullParameter call passes.
 */
internal fun MutableMethod.constructorParameterType(app: AppCode, name: String): String {
    val code = implementation!!.instructions.toList()
    val nameIndex = code.indexOfFirst { it.constString() == name }
    if (nameIndex < 0) throw app.error("$definingClass doesn't check $name")
    val nameRegister = (code[nameIndex] as OneRegisterInstruction).registerA
    val check = code.drop(nameIndex + 1).firstOrNull {
        it is FiveRegisterInstruction && it.registerCount == 2 && it.registerD == nameRegister &&
            (it as ReferenceInstruction).reference.toString()
                .endsWith("->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V")
    } as? FiveRegisterInstruction ?: throw app.error("no null check of $name in $definingClass")
    // The checked register, or the parameter it was copied from.
    var register = check.registerC
    val checkIndex = code.indexOf(check as Instruction)
    val write = (checkIndex - 1 downTo 0).firstOrNull { code[it].writes(register) }
    if (write != null) {
        val copy = code[write]
        if (copy.opcode !in MOVES) throw app.error("$name in $definingClass isn't a parameter")
        register = (copy as TwoRegisterInstruction).registerB
    }
    val index = parameterTypes.indices.firstOrNull { argumentRegister(it) == register }
        ?: throw app.error("$name in $definingClass isn't a parameter")
    return parameterTypes[index].toString()
}

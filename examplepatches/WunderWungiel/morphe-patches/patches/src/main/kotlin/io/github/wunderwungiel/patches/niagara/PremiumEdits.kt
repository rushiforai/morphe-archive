package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Niagara's Pro entitlement is a three-boolean account state built by the account JWT parser.
 * The first flag is the Pro switch, the second is the account access switch and the third is the
 * trial/no-claim value. Forcing the first two constructor parameters to true makes every account
 * Pro while leaving the JWT parse, stored data and billing untouched.
 */
internal object PremiumEdits {
    const val flagsType = "Lb/As6mB6CxoT;"

    fun apply(lookup: (String) -> MutableClass) {
        val flags = lookup(flagsType)
        if (flags.type != flagsType) throw failure()
        val fields = flags.fields.toList()
        val methods = flags.methods.toList()
        val hasEquals = methods.any {
            it.name == "equals" && it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
        }
        val constructors = methods.filter {
            it.name == "<init>" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z", "Z") &&
                it.implementation != null
        }
        if (fields.size != 3 || fields.any { it.type != "Z" } || !hasEquals || constructors.size != 1) {
            throw failure()
        }
        val body = constructors.single().implementation ?: throw failure()
        // p1 and p2 are the first two flags of the (Z,Z,Z) constructor's parameters.
        val firstParameter = body.registerCount - 3
        val secondParameter = body.registerCount - 2
        if (firstParameter !in 0..15 || secondParameter !in 0..15) throw failure()
        val instructions = body.instructions.toList()
        val alreadyPatched = instructions.size >= 2 &&
            instructions[0].isTrueConstInto(firstParameter) &&
            instructions[1].isTrueConstInto(secondParameter)
        if (alreadyPatched) {
            throw PatchException("Niagara is already patched; the input is not the analyzed original.")
        }
        body.addInstruction(0, BuilderInstruction11n(Opcode.CONST_4, firstParameter, 1))
        body.addInstruction(1, BuilderInstruction11n(Opcode.CONST_4, secondParameter, 1))
    }

    private fun Instruction.isTrueConstInto(register: Int): Boolean =
        opcode == Opcode.CONST_4 && this is OneRegisterInstruction && this is NarrowLiteralInstruction &&
            registerA == register && narrowLiteral == 1

    private fun failure() =
        PatchException("Unexpected Niagara account flags class; the input is not the analyzed original.")
}

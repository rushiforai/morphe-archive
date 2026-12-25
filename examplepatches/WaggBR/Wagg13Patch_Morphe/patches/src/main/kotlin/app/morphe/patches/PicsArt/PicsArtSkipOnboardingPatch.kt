package app.morphe.patches.picsart

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val picsartSkipOnboardingPatch = bytecodePatch(
    name = "Skip onboarding and login",
    description = "Skips the login screen and the first-run onboarding quiz on cold start, opening straight on Home as a guest. You can still log in any time from the Profile tab. Note: after some time using the app as a guest, PicsArt may require you to log in to continue using it.",
    default = true,
) {
    dependsOn(picsartBypassSignatureCheckPatch)
    compatibleWith(COMPATIBILITY_PICSART)

    execute {
        // pref_disable_launch_order is the stock kill-switch: when true, the
        // launch-order decision (dI/d.a) returns false and LaunchOrderActivity
        // (login + onboarding quiz) is skipped entirely. Force that pref read
        // to Boolean.TRUE regardless of the stored value, leaving all other
        // decision checks intact.
        val method = DisableLaunchOrderPrefFingerprint.method
        val code = method.implementation?.instructions?.toList()
            ?: throw PatchException("PicsArt: launch-order pref reader has no implementation")

        val constStringIndices = code.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.CONST_STRING &&
                instruction.getReference<StringReference>()?.string == "pref_disable_launch_order"
        }.map { it.index }
        check(constStringIndices.size == 1) {
            "PicsArt: expected exactly one pref_disable_launch_order literal, found ${constStringIndices.size}"
        }
        val constStringIndex = constStringIndices.single()

        val invokeIndex = (constStringIndex + 1 until code.size).firstOrNull { index ->
            val instruction = code[index]
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                instruction.getReference<MethodReference>()?.let { reference ->
                    reference.definingClass == "Lmyobfuscated/eW/a;" &&
                        reference.name == "d" &&
                        reference.parameterTypes.map { it.toString() } ==
                            listOf("Ljava/lang/String;", "Ljava/io/Serializable;") &&
                        reference.returnType == "Ljava/lang/Object;"
                } == true
        }
        check(invokeIndex != null) {
            "PicsArt: eW/a.d pref read after pref_disable_launch_order not found"
        }
        val moveResultIndex = invokeIndex + 1
        check(code.getOrNull(moveResultIndex)?.opcode == Opcode.MOVE_RESULT_OBJECT) {
            "PicsArt: pref read move-result-object not found"
        }
        val register = code[moveResultIndex].registersUsed.single()
        val returnIndex = moveResultIndex + 1
        val returnInstruction = code.getOrNull(returnIndex)
        check(
            returnInstruction?.opcode == Opcode.RETURN_OBJECT &&
                returnInstruction.registersUsed.singleOrNull() == register,
        ) { "PicsArt: pref read return-object register changed" }

        val previous = code[returnIndex - 1]
        val alreadyPatched = previous.opcode == Opcode.SGET_OBJECT &&
            previous.registersUsed.firstOrNull() == register &&
            previous.getReference<FieldReference>()?.let { reference ->
                reference.definingClass == "Ljava/lang/Boolean;" &&
                    reference.name == "TRUE" &&
                    reference.type == "Ljava/lang/Boolean;"
            } == true
        if (!alreadyPatched) {
            method.addInstructions(
                returnIndex,
                "sget-object v$register, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;",
            )
        }
    }
}

package app.agcclean.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val SETTINGS = "Llyr;"
private const val QUICK_ACCESS = "aU"
private const val FEATURES = "Lhmu;"
private const val HDRNET = "ar"

private fun Instruction.reads(type: String, field: String) =
    getReference<FieldReference>()?.let { it.definingClass == type && it.name == field } == true

@Suppress("unused")
val quickAccessControlsPatch = patch(
    name = "Quick access controls",
    description = "Shows brightness and shadow sliders after a tap on the viewfinder. Google built this into 9.6 but kept it hidden.",
    default = true,
) {
    compatibleWith(AGC)

    execute {
        // This method lists the settings to hide. The setting's key is loaded and added to that list in three instructions.
        method("Lkpg;", "a", "Landroid/content/Context;").apply {
            val hide = instructions.withIndex().single { it.value.reads(SETTINGS, QUICK_ACCESS) }.index
            removeInstructions(hide, 3)
        }

        // On by default. This is the last use of the register that holds "false".
        method(SETTINGS, "<clinit>").apply {
            val key = instructions.withIndex().single { (_, it) ->
                it.getReference<StringReference>()?.string == "pref_quick_access_controls_key"
            }.index
            addInstructions(key + 1, "sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;")
        }

        // Google only shows the shadow slider with HDRnet, its live HDR viewfinder, which most AGC configs turn off. The photo doesn't need it.
        listOf("Limd;", "Llbc;").forEach { type ->
            method(type, "apply", "Ljava/lang/Object;").apply {
                val flag = instructions.withIndex().single { it.value.reads(FEATURES, HDRNET) }.index
                val answer = instructions.withIndex().first { (index, it) -> index > flag && it.opcode == Opcode.MOVE_RESULT }
                addInstructions(answer.index + 1, "const/4 v${(answer.value as OneRegisterInstruction).registerA}, 0x1")
            }
        }

        // The app divides the phone's exposure step, 1/6, as whole numbers. That gives 0, and brightness does nothing next to the shadow slider.
        method("Lpnt;", "a").apply {
            addInstructions(
                indexOfCall("Landroid/util/Rational;", "getNumerator"),
                """
                    invoke-virtual { v0 }, Landroid/util/Rational;->floatValue()F
                    move-result v0
                    return v0
                """,
            )
        }
    }
}

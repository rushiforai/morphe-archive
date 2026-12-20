package app.patches.crex

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private fun disableDynamicSplash() {
    val loader = SplashLoader.match().method
    val background = SplashBackground.match().method
    val timer = SplashTimer.match()
    val readIndex = timer.instructionMatches.last().index
    val store = timer.method.instructions
        .withIndex()
        .firstOrNull { (index, instruction) ->
            index > readIndex && instruction.opcode == Opcode.IPUT
        }
        ?: throw PatchException("CREX: splash timer store was not found.")
    val field = (store.value as ReferenceInstruction).reference as FieldReference
    if (field.definingClass != loader.definingClass || field.type != "I") {
        throw PatchException("CREX: splash timer stores an unexpected field: $field")
    }
    val register = (store.value as TwoRegisterInstruction).registerA
    timer.method.addInstructions(store.index, "const/4 v$register, 0x0")

    loader.addInstructions(
        0,
        """
            invoke-virtual {p0}, ${background.definingClass}->${background.name}()V
            return-void
        """.trimIndent(),
    )
}

@Suppress("unused")
val disableDynamicSplashPatch = patch(
    name = "Disable Dynamic Splash",
    description = "Disables the dynamic splash and removes its delay, keeping the CREX logo while the app loads.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY)
    execute { disableDynamicSplash() }
}

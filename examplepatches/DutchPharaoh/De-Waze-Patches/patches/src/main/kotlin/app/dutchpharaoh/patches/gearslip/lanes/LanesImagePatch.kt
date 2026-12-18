package app.dutchpharaoh.patches.gearslip.lanes

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/dutchpharaoh/extension/gearslip/LanesImagePatch;"
private const val STEP = "Landroidx/car/app/navigation/model/Step;"

/**
 * The turn card: draws the step's lane list as a lane band, and the app's lanes image only when
 * the list is empty.
 */
internal object TurnCardFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = STEP, name = "getLanes"),
        methodCall(definingClass = STEP, name = "getLanesImage"),
        methodCall(name = "LaneBand"),
    ),
)

@Suppress("unused")
val lanesImagePatch = patch(
    name = "Lanes image",
    description = "Shows the lanes image a navigation app sends, as Android Auto does, instead of Gearslip's own " +
        "drawing of the lane list. Waze sends a single placeholder lane (a right arrow) in that list, " +
        "and the real lanes only in the image.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    extendWith("extensions/extension.mpe")

    execute {
        val method = TurnCardFingerprint.method
        method.instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                ((instruction as ReferenceInstruction).reference as? MethodReference)?.let {
                    it.definingClass == STEP && it.name == "getLanes"
                } == true
        }.forEach { (index, instruction) ->
            val step = (instruction as FiveRegisterInstruction).registerC
            method.replaceInstruction(
                index,
                "invoke-static { v$step }, $EXTENSION_CLASS->lanes(Ljava/lang/Object;)Ljava/util/List;",
            )
        }
    }
}

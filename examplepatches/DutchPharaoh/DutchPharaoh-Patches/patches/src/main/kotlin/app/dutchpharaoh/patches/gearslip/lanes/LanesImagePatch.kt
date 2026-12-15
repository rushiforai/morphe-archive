package app.dutchpharaoh.patches.gearslip.lanes

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/dutchpharaoh/extension/gearslip/LanesImagePatch;"
private const val STEP = "Landroidx/car/app/navigation/model/Step;"
private const val MANEUVER = "Landroidx/car/app/navigation/model/Maneuver;"
private const val CAR_ICON = "Landroidx/car/app/model/CarIcon;"

/** The maneuver header: draws the lanes itself, and the app's lanes image only without lanes. */
internal object ManeuverHeaderFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = "Landroidx/car/app/navigation/model/Maneuver;", name = "getIcon"),
        methodCall(definingClass = STEP, name = "getLanes"),
        methodCall(definingClass = STEP, name = "getLanesImage"),
    ),
)

/** The lane band under the maneuver header on the map. */
internal object LaneBandFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = STEP, name = "getLanes"),
        methodCall(definingClass = "Lapp/seb3thehacker/gearslip/car/WebAppKt;", name = "LaneBand"),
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
        listOf(ManeuverHeaderFingerprint, LaneBandFingerprint).forEach { fingerprint ->
            val method = fingerprint.method
            val calls = method.instructions.withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((instruction as ReferenceInstruction).reference as? MethodReference)?.let {
                        it.definingClass == STEP && it.name == "getLanes"
                    } == true
            }
            calls.forEach { (index, instruction) ->
                val step = (instruction as FiveRegisterInstruction).registerC
                method.replaceInstruction(
                    index,
                    "invoke-static { v$step }, $EXTENSION_CLASS->lanes(Ljava/lang/Object;)Ljava/util/List;",
                )
            }
        }

        // Waze drops the maneuver icon once its lanes image starts: keep the arrow of that maneuver.
        ManeuverHeaderFingerprint.method.let { method ->
            val (index, instruction) = method.instructions.withIndex().first { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((instruction as ReferenceInstruction).reference as? MethodReference)?.let {
                        it.definingClass == MANEUVER && it.name == "getIcon"
                    } == true
            }
            val maneuver = (instruction as FiveRegisterInstruction).registerC
            val result = (method.instructions.elementAt(index + 1) as OneRegisterInstruction).registerA
            method.replaceInstruction(
                index,
                "invoke-static { v$maneuver }, $EXTENSION_CLASS->maneuverIcon(Ljava/lang/Object;)Ljava/lang/Object;",
            )
            method.addInstruction(index + 2, "check-cast v$result, $CAR_ICON")
        }
    }
}

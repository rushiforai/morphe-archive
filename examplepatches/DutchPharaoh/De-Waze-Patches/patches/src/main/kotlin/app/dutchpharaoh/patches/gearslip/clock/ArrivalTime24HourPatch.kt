package app.dutchpharaoh.patches.gearslip.clock

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * `CarModelsKt.clockTime(DateTimeWithZone)`: formats the arrival time of navigation apps
 * with a fixed "h:mm a" pattern, whatever the phone's clock setting.
 */
internal object ClockTimeFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroidx/car/app/model/DateTimeWithZone;"),
    filters = listOf(
        string("h:mm a"),
    ),
)

@Suppress("unused")
val arrivalTime24HourPatch = patch(
    name = "24-hour arrival time",
    description = "Shows the arrival time of navigation apps as a 24-hour clock (21:03) instead of 9:03 p.m.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    execute {
        ClockTimeFingerprint.let { fingerprint ->
            val match = fingerprint.instructionMatches.first()
            val register = match.getInstruction<OneRegisterInstruction>().registerA

            fingerprint.method.replaceInstruction(match.index, "const-string v$register, \"HH:mm\"")
        }
    }
}

package app.dutchpharaoh.patches.gearslip.wireless

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val RUNNER = "Lapp/seb3thehacker/gearslip/GearslipRunner;"

/** `videoFrameRate = (config.frameRate != 60fps || wireless) ? 30 : 60` */
internal object VideoFrameRateFingerprint : Fingerprint(
    definingClass = RUNNER,
    filters = listOf(
        fieldAccess(definingClass = RUNNER, name = "wireless", type = "Z"),
        literal(0x3c, location = MatchAfterWithin(4)),
        fieldAccess(definingClass = RUNNER, name = "videoFrameRate", type = "I", location = MatchAfterWithin(6)),
    ),
)

/** Wireless: `bitRate * 0.35`, at most 8 Mbit/s. */
internal object WirelessBitRateFingerprint : Fingerprint(
    definingClass = "Lapp/seb3thehacker/gearslip/VideoSource;",
    name = "start",
    filters = listOf(
        literal(0x3fd6666666666666L),
        literal(8_000_000L, location = MatchAfterWithin(4)),
    ),
)

@Suppress("unused")
val wirelessVideoQualityPatch = patch(
    name = "Wireless video quality",
    description = "Over a wireless connection, Gearslip sends 30 frames per second at about a third of the cable's " +
        "bitrate (at most 8 Mbit/s). This sends 60 frames per second when the car offers it, and 60% of the " +
        "cable's bitrate, at most 15 Mbit/s. Turn on Adaptive video quality, in case the car's Wi-Fi can't keep up.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    execute {
        VideoFrameRateFingerprint.let {
            val index = it.instructionMatches.first().index
            val register = it.method.getInstruction<OneRegisterInstruction>(index).registerA
            it.method.replaceInstruction(index, "const/4 v$register, 0x0")
        }

        WirelessBitRateFingerprint.let {
            val (factor, cap) = it.instructionMatches
            val factorRegister = it.method.getInstruction<OneRegisterInstruction>(factor.index).registerA
            val capRegister = it.method.getInstruction<OneRegisterInstruction>(cap.index).registerA
            it.method.replaceInstruction(factor.index, "const-wide v$factorRegister, 0x3fe3333333333333L") // 0.6
            it.method.replaceInstruction(cap.index, "const v$capRegister, 0xe4e1c0") // 15 Mbit/s
        }
    }
}

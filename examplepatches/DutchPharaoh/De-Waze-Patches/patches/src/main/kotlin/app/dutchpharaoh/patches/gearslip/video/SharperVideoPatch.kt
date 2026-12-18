package app.dutchpharaoh.patches.gearslip.video

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val VIDEO_SOURCE = "Lapp/seb3thehacker/gearslip/VideoSource;"

/** 0.12 as a double: Gearslip's bits per pixel per frame. */
private const val BITS_PER_PIXEL = 0x3fbeb851eb851eb8L

/** 0.2 bits per pixel per frame: 1080p60 comes out near 25 Mbit/s, as Gearslip 0.4 sent. */
private const val SHARP_BITS_PER_PIXEL = 0x3fc999999999999aL

private const val CAP = 8_000_000
private const val CABLE_CAP = 25_000_000
private const val WIRELESS_CAP = 15_000_000

/**
 * `VideoSource.start()`: bitrate = width x height x fps x 0.12, at most 4, 6 or 8 Mbit/s by the
 * screen's short side (480, 720, more), and at most 8 Mbit/s over Wi-Fi. Both 8 Mbit/s caps share
 * one register, set by `const vX, 8000000`.
 */
internal object VideoBitRateFingerprint : Fingerprint(
    definingClass = VIDEO_SOURCE,
    name = "start",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        literal(BITS_PER_PIXEL),
        literal(CAP.toLong()),
        literal(6_000_000L),
        fieldAccess(definingClass = VIDEO_SOURCE, name = "wireless", type = "Z"),
    ),
)

@Suppress("unused")
val sharperVideoPatch = patch(
    name = "Sharper video",
    description = "Sends the car a sharper picture, as Gearslip 0.4 did: up to 25 Mbit/s over a cable and " +
        "15 Mbit/s over Wi-Fi, instead of 8. The phone gets warmer; Gearslip still lowers it when the phone is hot.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    execute {
        VideoBitRateFingerprint.let { fingerprint ->
            val (bitsPerPixel, cap, sixMbit) = fingerprint.instructionMatches
            fingerprint.method.apply {
                val bppRegister = getInstruction<OneRegisterInstruction>(bitsPerPixel.index).registerA
                replaceInstruction(bitsPerPixel.index, "const-wide v$bppRegister, ${SHARP_BITS_PER_PIXEL}L")

                // The cable cap for a screen over 720 pixels high: `move vA, vCap` after the 6 Mbit/s case.
                val capRegister = getInstruction<OneRegisterInstruction>(cap.index).registerA
                val cableCapIndex = (sixMbit.index + 1 until instructions.size).firstOrNull { index ->
                    val instruction = getInstruction(index)
                    instruction.opcode == Opcode.MOVE && (instruction as TwoRegisterInstruction).registerB == capRegister
                } ?: throw PatchException("Cable bitrate cap not found")
                val cableRegister = getInstruction<TwoRegisterInstruction>(cableCapIndex).registerA
                replaceInstruction(cableCapIndex, "const v$cableRegister, $CABLE_CAP")

                // What stays in the shared register is the Wi-Fi cap.
                replaceInstruction(cap.index, "const v$capRegister, $WIRELESS_CAP")
            }
        }
    }
}

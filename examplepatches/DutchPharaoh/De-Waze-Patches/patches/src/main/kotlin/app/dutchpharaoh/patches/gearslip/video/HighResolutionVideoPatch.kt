package app.dutchpharaoh.patches.gearslip.video

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/dutchpharaoh/extension/gearslip/HighResolutionPatch;"

/**
 * On a car whose touchscreen reports 800x480, such as the 2025 Hyundai Kona, Gearslip 0.4.0-alpha
 * picks the 800x480 video format although the car also offers 1920x1080, and the car upscales
 * the small picture.
 *
 * This patch picks the largest offered format up to 1920x1080. The Kona sends touches in the
 * coordinates of the chosen format, so Gearslip's own touch handling stays as it is.
 * A resolution set for the car in vehicles.json still wins.
 */
@Suppress("unused")
val highResolutionVideoPatch = patch(
    name = "High resolution video",
    description = "Uses the car's sharpest video format, up to 1920x1080, on cars whose touchscreen " +
        "reports a smaller size.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Remember the touchscreen size the car reports.
        InputServiceFingerprint.let { fingerprint ->
            val (readMatch, storeMatch) = fingerprint.instructionMatches
            val inputServiceRegister = readMatch.getInstruction<TwoRegisterInstruction>().registerB

            fingerprint.method.addInstruction(
                storeMatch.index + 1,
                "invoke-static { v$inputServiceRegister }, " +
                    "$EXTENSION_CLASS->setInputService(Ljava/lang/Object;)V",
            )
        }

        // 2. Pick the largest video format.
        SelectVideoConfigFingerprint.let { fingerprint ->
            val storeMatch = fingerprint.instructionMatches.first()
            val store = storeMatch.getInstruction<TwoRegisterInstruction>()
            val indexRegister = store.registerA
            val runnerRegister = store.registerB

            fingerprint.method.apply {
                // Insert after the store: branches jump straight to the store instruction,
                // so code placed before it would be skipped. Store the new choice again, and
                // keep it in the index register so the log line shows it.
                val insertIndex = storeMatch.index + 1
                val registers = getFreeRegisterProvider(insertIndex, 2, indexRegister, runnerRegister)
                val configsRegister = registers.getFreeRegister4Bit()
                val profileRegister = registers.getFreeRegister4Bit()

                addInstructions(
                    insertIndex,
                    """
                        iget-object v$configsRegister, v$runnerRegister, $GEARSLIP_RUNNER->videoConfigs:Ljava/util/List;
                        iget-object v$profileRegister, v$runnerRegister, $GEARSLIP_RUNNER->vehicleProfile:Lapp/seb3thehacker/gearslip/VehicleProfile;
                        invoke-static { v$indexRegister, v$configsRegister, v$profileRegister }, $EXTENSION_CLASS->chooseConfig(Ljava/lang/Integer;Ljava/util/List;Ljava/lang/Object;)Ljava/lang/Integer;
                        move-result-object v$indexRegister
                        iput-object v$indexRegister, v$runnerRegister, $GEARSLIP_RUNNER->selectedConfigIndex:Ljava/lang/Integer;
                    """,
                )
            }
        }
    }
}

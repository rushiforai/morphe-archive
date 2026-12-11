package app.morphe.patches.oraimohealth.launch

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.oraimohealth.shared.COMPATIBILITY_ORAIMO_HEALTH
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Fingerprint matching run() in LaunchActivity.
 */
object LaunchActivityRunFingerprint : Fingerprint(
    definingClass = "Lcom/transsion/oraimohealth/module/launch/LaunchActivity;",
    name = "run",
    returnType = "V",
    parameters = emptyList()
)

/**
 * Bytecode patch that removes the splash screen countdown timer (0 sec wait)
 * for instant application startup.
 */
@Suppress("unused")
val instantLaunchPatch = bytecodePatch(
    name = "Instant Launch",
    description = "Removes the splash screen countdown timer (0 sec wait) for instant application startup.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ORAIMO_HEALTH)

    execute {
        val runMethod = LaunchActivityRunFingerprint.method
        val finishSplashMethod = runMethod.instructions
            .filterIsInstance<ReferenceInstruction>()
            .mapNotNull { it.reference as? MethodReference }
            .firstOrNull {
                it.definingClass == "Lcom/transsion/oraimohealth/module/launch/LaunchActivity;" &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "V"
            }
            ?: error("Could not find splash finish method in LaunchActivity.run()")

        val launchImmediately = """
            invoke-virtual {p0}, ${finishSplashMethod.definingClass}->${finishSplashMethod.name}()V
            return-void
        """

        runMethod.addInstructions(0, launchImmediately)
    }
}

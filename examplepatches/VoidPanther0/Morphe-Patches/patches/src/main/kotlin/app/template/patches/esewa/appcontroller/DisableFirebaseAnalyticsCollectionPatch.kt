package app.template.patches.esewa.appcontroller

import app.morphe.patcher.patch.patch
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.template.patches.shared.Constants.COMPATIBILITY_ESEWA
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableFirebaseAnalyticsCollectionPatch = patch(
    name = "Disable Firebase Analytics collection at app start",
    description = "Passes false to FirebaseAnalytics.setAnalyticsCollectionEnabled in " +
        "AppController.onCreate so Firebase stops collecting analytics.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ESEWA)

    execute {
        AppControllerOnCreateFingerprint.let { fingerprint ->
            val match = fingerprint.instructionMatches.first()
            val register = match.getInstruction<OneRegisterInstruction>().registerA
            // The register holding the literal is overwritten right after the
            // call, so nothing reads the changed value.
            fingerprint.method.replaceInstruction(match.index, "const/4 v$register, 0x0")
        }
    }
}

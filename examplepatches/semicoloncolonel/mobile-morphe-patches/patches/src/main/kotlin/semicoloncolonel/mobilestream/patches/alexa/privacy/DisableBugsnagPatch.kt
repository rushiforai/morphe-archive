package semicoloncolonel.mobilestream.patches.alexa.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.alexa.shared.Constants
import semicoloncolonel.mobilestream.patches.primevideo.misc.renameSharedPermissionsPatch

// Alexa 2.2.739222.0 sends crash reports, ANRs, and non-fatal errors to its own
// Bugsnag endpoints (*.prod.bugsnag.alexa-mobile.amazon.dev).
// BugsnagIntegration.registerDefaultUncaughtExceptionHandler() builds the
// Bugsnag configuration and is the only place that calls Bugsnag.start. It now
// returns at once, so Bugsnag never starts. Every other BugsnagIntegration
// method (reportNonFatal, putMetadata, setUser, clearTab) checks
// isInitialized() first and skips or queues when Bugsnag is off, so nothing
// else needs changing. The system's default crash handler stays in place.
private object RegisterBugsnagFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/alexa/crashreporting/BugsnagIntegration;",
    name = "registerDefaultUncaughtExceptionHandler",
    returnType = "V",
    parameters = listOf(),
)

@Suppress("unused")
val disableBugsnagPatch = bytecodePatch(
    name = "Disable Bugsnag",
    description = "Stops Alexa's Bugsnag crash and error reports.",
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    // See the Block analytics & tracking patch.
    dependsOn(Constants.REQUIRE_NATIVE_LIBS, renameSharedPermissionsPatch)

    execute {
        RegisterBugsnagFingerprint.method.addInstructions(0, "return-void")
    }
}

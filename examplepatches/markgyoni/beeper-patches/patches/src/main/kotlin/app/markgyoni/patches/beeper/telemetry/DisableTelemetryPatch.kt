package app.markgyoni.patches.beeper.telemetry

import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off the Sentry crash reports and the RudderStack usage analytics.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    execute {
        // region Sentry

        // The provider and the app's own crash logging start Sentry with the same method:
        // init(Context, ILogger, OptionsConfiguration). Without it, Sentry calls do nothing.
        val sentryInit = SentryInitProviderFingerprint.method.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .singleOrNull { reference ->
                val parameters = reference.parameterTypes.map { it.toString() }
                reference.returnType == "V" &&
                    parameters.size == 3 &&
                    parameters[0] == "Landroid/content/Context;" &&
                    parameters.drop(1).all { it.startsWith("Lio/sentry/") }
            } ?: throw PatchException("Could not find the Sentry init method")

        mutableClassDefBy(sentryInit.definingClass).methods.first {
            it.name == sentryInit.name && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == sentryInit.parameterTypes.map(CharSequence::toString)
        }.addInstructions(0, "return-void")

        // endregion

        // region RudderStack

        // The app keeps a null client while the user is opted out, so it handles null.
        AnalyticsClientBuilderFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        // Also drop the events, in case the app gets a client in another way.
        AnalyticsSendEventFingerprint.method.addInstructions(0, "return-void")

        // endregion
    }
}

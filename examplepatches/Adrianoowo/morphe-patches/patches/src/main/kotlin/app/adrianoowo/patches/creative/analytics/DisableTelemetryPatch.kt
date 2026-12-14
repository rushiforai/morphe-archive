package app.adrianoowo.patches.creative.analytics

import app.adrianoowo.patches.creative.shared.Constants.COMPATIBILITY_CREATIVE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry and analytics",
    description = "Disables Creative event tracking, screen view logging, and background analytics network uploads.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CREATIVE)

    execute {
        AnalyticsLogEventFingerprint.method.addInstruction(0, "return-void")
        AnalyticsLogScreenViewFingerprint.method.addInstruction(0, "return-void")

        InternalAnalyticsPrefFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        fun returnUnitEarly(fingerprint: Fingerprint) {
            val unitField = fingerprint.instructionMatches.last().fieldReference
            fingerprint.method.addInstructions(
                0,
                """
                    sget-object v0, $unitField
                    return-object v0
                """,
            )
        }

        returnUnitEarly(AnalyticsInstanceIdQueryFingerprint)
        returnUnitEarly(AnalyticsHashSerialFingerprint)
        returnUnitEarly(AnalyticsRealtimeLogFingerprint)
    }
}

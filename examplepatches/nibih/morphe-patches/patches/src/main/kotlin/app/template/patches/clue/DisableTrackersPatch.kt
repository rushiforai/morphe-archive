package app.template.patches.clue

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.CLUE_COMPATIBILITY
import com.android.tools.smali.dexlib2.AccessFlags

private val AdjustInitSdkFingerprint = Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "initSdk",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustConfig;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

private val AdjustTrackEventFingerprint = Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "trackEvent",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustEvent;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

private val AdjustTrackAdRevenueFingerprint = Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "trackAdRevenue",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustAdRevenue;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

private val AdjustOnResumeFingerprint = Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

private val BrazeCompanionIsDisabledFingerprint = Fingerprint(
    definingClass = "Lcom/braze/Braze\$Companion;",
    name = "isDisabled",
    returnType = "Z",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

private val BrazeCompanionOfflineFingerprint = Fingerprint(
    definingClass = "Lcom/braze/Braze\$Companion;",
    name = "getOutboundNetworkRequestsOffline",
    returnType = "Z",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

private val BrazeFlushFingerprint = Fingerprint(
    definingClass = "Lcom/braze/Braze;",
    name = "requestImmediateDataFlush",
    returnType = "V",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

/**
 * Disables third-party ad attribution and marketing telemetry SDKs bundled in Clue
 * (Adjust and Braze). Verified against Clue 275.0 (3195) and 281.0 (3201).
 */
@Suppress("unused")
val clueDisableTrackersPatch = bytecodePatch(
    name = "Disable trackers and analytics",
    description = "Disables Adjust ad attribution and Braze telemetry/outbound tracking requests.",
    default = false,
) {
    compatibleWith(CLUE_COMPATIBILITY)

    execute {
        listOf(
            AdjustInitSdkFingerprint,
            AdjustTrackEventFingerprint,
            AdjustTrackAdRevenueFingerprint,
            AdjustOnResumeFingerprint,
            BrazeFlushFingerprint,
        ).forEach { fp ->
            fp.methodOrNull?.addInstruction(0, "return-void")
        }

        // Prepend early return without removing instructions so try/catch blocks remain valid.
        listOf(
            BrazeCompanionIsDisabledFingerprint,
            BrazeCompanionOfflineFingerprint,
        ).forEach { fp ->
            fp.methodOrNull?.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
        }
    }
}

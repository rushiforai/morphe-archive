package io.gitlab.resurfacegroup.patches.ninegag

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/*
 * Didomi stores the consent. When it is ready, the app reads the stored choice and shows its own
 * "accept or pay" screen if there is none, or if the user rejected without a subscription. The patch
 * rejects everything as soon as Didomi is ready, the call the app makes for subscribers, and makes the
 * decision always return the consent state instead of the request for the screen.
 */

private object DidomiReadyFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("handleLegacyReady, activity=", "consent_set_via_paid_access"),
)

private object SubscriberConsentFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("consent_set_via_account_pro", "subscriber_account_id", "subscriber_notice_answered"),
)

/** Takes the consent state, and whether GDPR applies, the user paid, has to choose, and rejected. */
private object ConsentDecisionFingerprint : Fingerprint(
    classFingerprint = SubscriberConsentFingerprint,
    returnType = "L",
    parameters = listOf("L", "Z", "Z", "Z", "Z"),
)

@Suppress("unused")
val skipConsentScreenPatch = patch(
    name = "Skip consent screen",
    description = "Rejects all tracking purposes instead of asking to accept them or to pay for a subscription.",
) {
    compatibleWith(NINEGAG)

    execute {
        DidomiReadyFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lio/didomi/sdk/Didomi;->getInstance()Lio/didomi/sdk/Didomi;
                move-result-object v0
                invoke-virtual {v0}, Lio/didomi/sdk/Didomi;->setUserDisagreeToAll()Z
            """,
        )
        ConsentDecisionFingerprint.method.addInstruction(0, "return-object p1")
    }
}

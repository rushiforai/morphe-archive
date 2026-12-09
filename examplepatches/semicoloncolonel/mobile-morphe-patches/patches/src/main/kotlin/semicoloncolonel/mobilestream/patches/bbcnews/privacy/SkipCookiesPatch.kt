package semicoloncolonel.mobilestream.patches.bbcnews.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import semicoloncolonel.mobilestream.patches.bbcnews.shared.Constants

// BBC: World News & Stories 2026.11.0 asks for privacy choices on the first
// launch, and again after its data is cleared, through Sourcepoint's native
// SDK (com.sourcepoint.cmplibrary). The React Native layer calls loadMessage;
// the SDK fetches the messages due for the user's region (GDPR in Europe,
// U.S. National Privacy in the U.S.), queues them, and renders the first one,
// a Sourcepoint-hosted page, in a WebView that the app adds to the screen.
//
// This patch answers every queued message with Sourcepoint's own
// rejectAll(campaign), the programmatic "Reject all", instead of rendering it.
// For GDPR that rejects all purposes and vendors. For U.S. National Privacy it
// opts out of the sale and sharing of personal information and of targeted
// advertising. The SDK reports the choice to Sourcepoint, saves it, and calls
// onConsentReady and onSpFinished, so the app continues as if the user had
// answered. The privacy settings in the app load through a separate path and
// still open.

private const val CONSENT_LIB = "Lcom/sourcepoint/cmplibrary/SpConsentLibMobileCore;"
private const val CAMPAIGN_TYPE = "Lcom/sourcepoint/cmplibrary/data/network/util/CampaignType;"
private const val CAMPAIGN_TYPE_COMPANION = "Lcom/sourcepoint/cmplibrary/data/network/util/CampaignType\$Companion;"
private const val MESSAGE_TO_DISPLAY = "Lcom/sourcepoint/mobile_core/models/MessageToDisplay;"
private const val CORE_CAMPAIGN_TYPE = "Lcom/sourcepoint/mobile_core/models/SPCampaignType;"

internal object RenderNextMessageFingerprint : Fingerprint(
    definingClass = CONSENT_LIB,
    name = "renderNextMessageIfAny",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
)

@Suppress("unused")
val skipCookiesPatch = bytecodePatch(
    name = "Skip cookies",
    description = "Rejects the optional cookies and opts out of data sale and sharing, without showing the privacy screen on the first launch.",
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val method = RenderNextMessageFingerprint.method

        // The queue is a Kotlin ArrayDeque whose class name is obfuscated, so
        // take its type from the field rather than naming it.
        val queueType = RenderNextMessageFingerprint.classDef.fields
            .firstOrNull { it.name == "messagesToDisplay" }?.type
            ?: throw PatchException("Skip cookies: Sourcepoint message queue not found")

        val implementation = method.implementation!!
        if (implementation.registerCount - method.parameters.size - 1 < 3) {
            throw PatchException("Skip cookies: renderNextMessageIfAny has too few registers")
        }

        // An empty queue is the normal path: either no message was due, or the
        // last one was just answered. The original code then reports
        // onSpFinished, so leave it alone. Otherwise reject each queued
        // campaign instead of rendering its message.
        method.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, $CONSENT_LIB->messagesToDisplay:$queueType
                invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z
                move-result v1
                if-nez v1, :original
                :next
                invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z
                move-result v1
                if-nez v1, :done
                invoke-virtual {v0}, $queueType->removeFirst()Ljava/lang/Object;
                move-result-object v1
                check-cast v1, $MESSAGE_TO_DISPLAY
                invoke-virtual {v1}, $MESSAGE_TO_DISPLAY->getType()$CORE_CAMPAIGN_TYPE
                move-result-object v1
                sget-object v2, $CAMPAIGN_TYPE->Companion:$CAMPAIGN_TYPE_COMPANION
                invoke-virtual {v2, v1}, $CAMPAIGN_TYPE_COMPANION->fromCore($CORE_CAMPAIGN_TYPE)$CAMPAIGN_TYPE
                move-result-object v1
                invoke-virtual {p0, v1}, $CONSENT_LIB->rejectAll($CAMPAIGN_TYPE)V
                goto :next
                :done
                const/4 v1, 0x0
                iput v1, p0, $CONSENT_LIB->pendingActions:I
                return-void
            """,
            ExternalLabel("original", implementation.instructions.first()),
        )
    }
}

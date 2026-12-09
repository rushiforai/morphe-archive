package semicoloncolonel.mobilestream.patches.reuters.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import semicoloncolonel.mobilestream.patches.reuters.shared.Constants

// Reuters 8.1.0 starts OneTrust through OneTrust's React Native module with
// the banner set to show on its own, so on the first launch, and again after
// its data is cleared, the "Manage Your Privacy Choices" banner appears. When
// the SDK has downloaded its settings, and the banner is due, OneTrustConsent
// now saves "Reject all", so the banner is no longer due. The app then reads
// each category's consent from the SDK as rejected.
//
// shouldShowBanner and showBannerUI also answer first, for a banner asked for
// before the download. Manage Your Privacy Choices under Support & Legal still
// opens the banner, because by then it is no longer due.

private const val ONETRUST = "Lcom/onetrust/OneTrust;"
private const val SDK = "Lcom/onetrust/otpublishers/headless/Public/OTPublishersHeadlessSDK;"
private const val PROMISE = "Lcom/facebook/react/bridge/Promise;"
private const val SHOULD_SHOW =
    "Lsemicoloncolonel/mobilestream/extension/reuters/OneTrustConsent;->shouldShowBanner(Ljava/lang/Object;Ljava/lang/Object;)V"
private const val ANSWER =
    "Lsemicoloncolonel/mobilestream/extension/reuters/OneTrustConsent;->answerBanner(Ljava/lang/Object;)Z"

// The callback startSDK passes to the SDK, the only OTCallback in the module.
internal object SdkDownloadedFingerprint : Fingerprint(
    name = "onSuccess",
    parameters = listOf("Lcom/onetrust/otpublishers/headless/Public/Response/OTResponse;"),
    returnType = "V",
    custom = { method, _ -> method.definingClass.startsWith("Lcom/onetrust/OneTrust$") },
)

internal object ShouldShowBannerFingerprint : Fingerprint(
    definingClass = ONETRUST,
    name = "shouldShowBanner",
    parameters = listOf(PROMISE),
    returnType = "V",
)

internal object ShowBannerUiFingerprint : Fingerprint(
    definingClass = ONETRUST,
    name = "showBannerUI",
    returnType = "V",
)

@Suppress("unused")
val skipCookiesPatch = bytecodePatch(
    name = "Skip cookies",
    description = "Rejects the optional cookies without showing the privacy choices banner on the first launch.",
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        SdkDownloadedFingerprint.method.apply {
            addInstructions(
                0,
                """
                    iget-object v0, p0, $definingClass->this${'$'}0:$ONETRUST
                    iget-object v0, v0, $ONETRUST->ot:$SDK
                    invoke-static { v0 }, $ANSWER
                """,
            )
        }
        // shouldShowBanner has no registers of its own, so the extension
        // does all of it and resolves the promise.
        ShouldShowBannerFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $SHOULD_SHOW\nreturn-void",
        )
        ShowBannerUiFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, $ONETRUST->ot:$SDK
                    invoke-static { v0 }, $ANSWER
                    move-result v0
                    if-eqz v0, :msp_orig
                    return-void
                """,
                ExternalLabel("msp_orig", getInstruction(0)),
            )
        }
    }
}

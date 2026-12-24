package app.x70ny0.patches.tvi

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

private const val BLOCKER = "Lapp/x70ny0/extension/tvi/RequestBlocker;"

@Suppress("unused")
val removeAdsAndTrackingPatch = patch(
    name = "Remove ads and tracking",
    description = "Answers WebView requests to Google Ad Manager, Google Analytics and Tag " +
        "Manager, Consentmanager, Radiant Media Player, JW Player telemetry and Titaniclog with " +
        "an empty response, so none of them is ever contacted.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TVI_TV)

    extendWith(EXTENSION)

    execute {
        // The method has no locals, so the two parameter registers double as scratch. The
        // request (p2) is restored for the original code that follows.
        Fingerprint(
            definingClass = WEB_VIEW_CLIENT,
            name = "shouldInterceptRequest",
            returnType = WEB_RESPONSE,
            parameters = listOf(WEB_VIEW, WEB_REQUEST),
        ).method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-interface {p2}, $WEB_REQUEST->getUrl()Landroid/net/Uri;
                    move-result-object p1
                    invoke-virtual {p1}, Landroid/net/Uri;->toString()Ljava/lang/String;
                    move-result-object p1
                    invoke-static {p1}, $BLOCKER->responseFor(Ljava/lang/String;)$WEB_RESPONSE
                    move-result-object p1
                    if-eqz p1, :original
                    return-object p1
                """.trimIndent(),
                ExternalLabel("original", getInstruction(0)),
            )
        }
    }
}

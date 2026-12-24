package semicoloncolonel.mobilestream.patches.shared.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import semicoloncolonel.mobilestream.patches.shared.misc.callsExtension
import semicoloncolonel.mobilestream.patches.shared.misc.prependGate

// Rejects OneTrust consent in any app that bundles OneTrust's Android SDK
// (docs/audits/onetrust-universal.md). The "Reject cookie consent" patch
// calls it.
//
// Apps reach OneTrust in many ways: React Native (Reuters, Al Jazeera,
// NewsNation), Flutter, the app's own wrapper (CNBC, C-SPAN, NBC News,
// Gannett), or OneTrust's own UI that R8 has moved out of com.onetrust (MS
// NOW, NBC News, AP News). What they share is the SDK's public class,
// OTPublishersHeadlessSDK, whose method names are kept because it is a
// library. The hooks go inside that class, not at the app's call sites:
//
//   - startSDK(..., OTCallback): the callback is wrapped, so "Reject all" is
//     saved as soon as the settings download, before the app decides what to
//     show. This is the step the Reuters and Al Jazeera patches take in the
//     React Native module.
//   - shouldShowBanner(): a due banner is answered with "Reject all" and the
//     app is told none is needed. This also stops MS NOW's onboarding from
//     saving "Allow All" on the user's behalf, because it saves only when the
//     banner is due.
//   - showBannerUI(activity, ...): a due banner is answered instead of shown.
//     An app's later "Manage choices" link still opens it, since by then it is
//     no longer due.
//
// The SDK's other screens (the preference center) are not touched.

private const val SDK = "Lcom/onetrust/otpublishers/headless/Public/OTPublishersHeadlessSDK;"
private const val CALLBACK = "Lcom/onetrust/otpublishers/headless/Public/OTCallback;"
private const val EXTENSION = "Lsemicoloncolonel/mobilestream/extension/shared/privacy/OneTrustConsent;"

/**
 * Hooks OneTrust in the app. Returns false when the app does not bundle it,
 * and throws when its start or banner methods were not found. Does nothing
 * when another selected patch already hooked it.
 */
internal fun BytecodePatchContext.rejectOneTrustConsent(): Boolean {
    if (classDefByOrNull(SDK) == null) return false
    if (callsExtension(SDK, EXTENSION)) return true
    val sdk = mutableClassDefBy(SDK)

    // The p-register of parameter [index]; p0 is this, and long or double
    // parameters take two registers.
    fun parameterRegister(params: List<String>, index: Int) =
        "p" + (1 + params.take(index).sumOf { if (it == "J" || it == "D") 2 else 1 })

    var starts = 0
    var gates = 0
    var shows = 0
    sdk.methods.forEach { method ->
        if (method.implementation == null) return@forEach
        val params = method.parameterTypes.map { it.toString() }
        when {
            method.name == "startSDK" && params.lastOrNull() == CALLBACK -> {
                val register = parameterRegister(params, params.size - 1)
                method.addInstructions(
                    0,
                    """
                        invoke-static { p0, $register }, $EXTENSION->wrapCallback(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object $register
                        check-cast $register, $CALLBACK
                    """,
                )
                starts++
            }
            method.name == "shouldShowBanner" && params.isEmpty() && method.returnType == "Z" -> {
                method.prependGate(
                    """
                        invoke-static { p0 }, $EXTENSION->answerBanner(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :msp_orig
                        const/4 v0, 0x0
                        return v0
                    """,
                )
                gates++
            }
            method.name == "showBannerUI" && params.isNotEmpty() && method.returnType == "V" -> {
                // The activity register is reused, so no free register is needed.
                method.addInstructions(
                    0,
                    """
                        invoke-static { p0, p1 }, $EXTENSION->activityUnlessAnswered(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object p1
                        if-nez p1, :msp_show
                        return-void
                        :msp_show
                        check-cast p1, ${params[0]}
                    """,
                )
                shows++
            }
        }
    }
    if (starts == 0 || gates == 0) {
        throw PatchException("OneTrust's startSDK or shouldShowBanner was not found in $SDK.")
    }
    return true
}

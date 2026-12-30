// Based on semicoloncolonel/mobile-morphe-patches (GPL-3.0), https://github.com/semicoloncolonel/mobile-morphe-patches:
// patches/src/main/kotlin/semicoloncolonel/mobilestream/patches/wsj/misc/HideMarketingPopupsPatch.kt.
// Modified for Heval's Morphe Patches on 2026-12-20: re-anchored on 15.15.0, campaign bar and welcome tour
// added.

package app.template.patches.wsj.misc.nags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_WSJ
import app.template.patches.shared.addInstructionsChecked

private const val TOOLTIP_STRATEGY = "Lcom/dowjones/android/tooltip/WsjTooltipStrategy;"
private const val BRAZE_LISTENER = "Lcom/braze/ui/inappmessage/listeners/IInAppMessageManagerListener;"
private const val BRAZE_OPERATION = "Lcom/braze/ui/inappmessage/InAppMessageOperation;"

// Braze asks the app's own in-app message listener (an anonymous class in DJApplication.onCreate)
// whether to show each marketing message; DISCARD is Braze's own "drop it" answer, which the stock
// listener already returns for messages meant for another device.
internal object BrazeBeforeDisplayFingerprint : Fingerprint(
    name = "beforeInAppMessageDisplayed",
    returnType = BRAZE_OPERATION,
    parameters = listOf("Lcom/braze/models/inappmessage/IInAppMessage;"),
    custom = { method, classDef ->
        method.implementation != null && classDef.type.startsWith("Lcom/dowjones/") &&
            BRAZE_LISTENER in classDef.interfaces
    },
)

// The CandyBar is the app's campaign sheet over the bottom of the feed (welcome and sale offers).
// The synthetic accessor holds the whole publish step: it builds CandyBarData from the remote
// config and sets it on the UI state flow, which starts empty.
internal object ShowCandyBarFingerprint : Fingerprint(
    definingClass = "Lcom/dowjones/candybar/CandyBarManager;",
    name = "access\$showCandyBar",
    returnType = "V",
)

// The welcome pop-up ("Welcome to the WSJ App") and the feature tips that follow it. The strategy
// implements the app's tooltip interface, so these public names are kept.
private fun tooltipCheck(name: String, parameters: List<String>) = Fingerprint(
    definingClass = TOOLTIP_STRATEGY,
    name = name,
    returnType = "Z",
    parameters = parameters,
)

internal val welcomeDialogSeenFingerprint = tooltipCheck("isWelcomeDialogSeen", listOf())
internal val tooltipFlowSeenFingerprint = tooltipCheck("isTooltipFlowSeen", listOf())
internal val tooltipSeenFingerprint = tooltipCheck("isTooltipSeen", listOf("Lcom/dowjones/model/tooltips/TooltipType;"))
internal val tooltipFlowEnabledFingerprint = tooltipCheck("isTooltipFlowEnabled", listOf())
internal val needsToShowFingerprint = tooltipCheck("needsToShow", listOf("Lcom/dowjones/region/model/DJRegion;"))

/**
 * Marketing pop-ups, the campaign sheet and the welcome tour. The paywall, its roadblock, the
 * subscribe screens, Content Cards in the feeds and Airship push are not touched.
 */
@Suppress("unused")
val disableNagsPatch = bytecodePatch(
    name = "Disable nags",
    description = "Hides pop-up messages, the campaign bar and the welcome tour.",
) {
    compatibleWith(COMPATIBILITY_WSJ)

    execute {
        // 1. Every Braze in-app message is discarded.
        val brazeListeners = BrazeBeforeDisplayFingerprint.matchAllOrNull().orEmpty()
        if (brazeListeners.isEmpty()) throw PatchException("Disable nags: the app's Braze in-app message listener was not found")
        brazeListeners.forEach {
            it.method.addInstructionsChecked(
                0,
                """
                    sget-object v0, $BRAZE_OPERATION->DISCARD:$BRAZE_OPERATION
                    return-object v0
                """,
            )
        }

        // 2. The CandyBar is never published.
        ShowCandyBarFingerprint.method.returnEarly()

        // 3. The welcome pop-up and every tip count as seen, and the tour as off.
        listOf(welcomeDialogSeenFingerprint, tooltipFlowSeenFingerprint, tooltipSeenFingerprint)
            .forEach { it.method.returnEarly(true) }
        listOf(tooltipFlowEnabledFingerprint, needsToShowFingerprint)
            .forEach { it.method.returnEarly(false) }
    }
}

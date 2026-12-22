package app.template.patches.grok

import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.GROK_COMPATIBILITY
import app.template.patches.shared.conditionalReturnObjectNull

/**
 * Suppresses Grok's app-open paywall: the popup that opens on top of the chat
 * screen when Grok decides a campaign should fire. The decision point either
 * opens the campaign or skips it, and its own shown path returns null, so an
 * early null return leaves the caller on the same path it takes when no
 * paywall is shown. Chat, sign-in and generation are untouched.
 *
 * Switchable from Morphe settings at runtime; telemetry-style gates fail open,
 * so Grok's original decision runs whenever no free register can be proven.
 */
@Suppress("unused")
val grokSuppressPaywallPatch = patch(
    name = "Suppress paywall pop-ups",
    description = "Stops Grok's app-open paywall popup from opening on top of the chat " +
        "screen. Chat, sign-in, generation and account features are unaffected. " +
        "Switchable from Morphe settings at runtime.",
    default = true,
) {
    compatibleWith(GROK_COMPATIBILITY)
    dependsOn(grokRuntimePatch)

    execute {
        enableGrokStatus("paywall")
        grokAppOpenPaywall.method.conditionalReturnObjectNull(
            "Lapp/template/extension/phaseai/grok/GrokHooks;",
            "appOpenPaywallSuppressed",
        )
    }
}
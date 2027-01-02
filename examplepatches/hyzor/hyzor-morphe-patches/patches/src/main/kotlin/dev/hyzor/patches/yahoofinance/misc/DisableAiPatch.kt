/*
 * Ported from semicoloncolonel/mobile-enhancement-patches
 * (https://github.com/semicoloncolonel/mobile-enhancement-patches), GPL-3.0.
 */

package dev.hyzor.patches.yahoofinance.misc

import app.morphe.patcher.patch.patch
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.yahoofinance.shared.Constants.YAHOO_FINANCE
import dev.hyzor.patches.yahoofinance.shared.offFlags
import dev.hyzor.patches.yahoofinance.shared.yahoofinanceExtensionPatch

// Yahoo Finance 26.25.1 — Disable AI. The flags behind Yahoo Scout (its chat, tab, search
// entry, floating composer, onboarding, and transcript), Ask AI on selected text, Article
// Dig Deeper chat, the AI Analyst on quote pages, the AI insight cards, and the AI-written
// "Your daily brief" on Home read as off. The list is in FinanceFlags.AI.
@Suppress("unused")
val disableAiPatch = patch(
    name = "Disable AI",
    description = "Removes Yahoo Scout and its entry points, Ask AI on selected text, the AI Analyst, the AI " +
        "insight cards, and the AI-written daily brief.",
) {
    compatibleWith(YAHOO_FINANCE)
    dependsOn(yahoofinanceExtensionPatch, spoofCertificateHeaderPatch)

    execute {
        offFlags("aiOff")
    }
}

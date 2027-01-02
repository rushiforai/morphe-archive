/*
 * Ported from semicoloncolonel/mobile-enhancement-patches
 * (https://github.com/semicoloncolonel/mobile-enhancement-patches), GPL-3.0.
 */

package dev.hyzor.patches.yahoofinance.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.yahoofinance.shared.Constants.ACCOUNT_COMPOSE
import dev.hyzor.patches.yahoofinance.shared.Constants.COMPOSER
import dev.hyzor.patches.yahoofinance.shared.Constants.FUNCTION0
import dev.hyzor.patches.yahoofinance.shared.Constants.MODIFIER
import dev.hyzor.patches.yahoofinance.shared.Constants.YAHOO_FINANCE
import dev.hyzor.patches.yahoofinance.shared.methodByShape
import dev.hyzor.patches.yahoofinance.shared.offFlags
import dev.hyzor.patches.yahoofinance.shared.onArticlePageFinished
import dev.hyzor.patches.yahoofinance.shared.yahoofinanceExtensionPatch

// Yahoo Finance 26.25.1 — Hide Plus upsells. The flags behind the Yahoo Finance Plus
// (AlphaSpace) banners and sheets, Stock Picks, the sidebar, Smart Asset and Portfolio
// Analytics upsells, the Insights Edge card, and the Coinbase "Trade Now" referral button
// read as off. Paid features stay locked. The "Premium perks" row on Account reads its flag
// (premiumPerksHub) too. The list is in FinanceFlags.UPSELLS.
//
// The "Upgrade to Yahoo Finance Premium" card on Account has no flag. Its composable
// (int, int, Composer, Modifier, Function0) in account/v2/compose returns before drawing.
// R8 renames both its class and method between releases, so it is found by its signature.
//
// In articles, the "Trade on Coinbase" referral link and its trading disclosure are hidden
// by ArticleCleanup.hideReferrals.

@Suppress("unused")
val hidePlusUpsellsPatch = patch(
    name = "Hide Plus upsells",
    description = "Removes the Yahoo Finance Plus banners, sheets, and cards, and the Coinbase referral button. " +
        "Locked features still show the paywall when tapped.",
) {
    compatibleWith(YAHOO_FINANCE)
    dependsOn(yahoofinanceExtensionPatch, spoofCertificateHeaderPatch)

    execute {
        offFlags("upsellOff")
        onArticlePageFinished("hideReferrals")
        methodByShape(
            ACCOUNT_COMPOSE,
            null,
            listOf("I", "I", COMPOSER, MODIFIER, FUNCTION0),
            "V",
        ).addInstructions(0, "return-void")
    }
}

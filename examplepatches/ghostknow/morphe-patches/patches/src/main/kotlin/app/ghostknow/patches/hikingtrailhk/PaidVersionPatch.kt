package app.ghostknow.patches.hikingtrailhk

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_HIKINGTRAILHK

/**
 * Set HikingTrailHK to paid version.
 *
 * The app (tsoiyatshing.hikingtrailhk) is a hiking trail app with:
 * - Google AdMob ads (interstitial, rewarded, banner)
 * - Google Play Billing for in-app purchases
 *   ("product.one_time_purchase" and "subscription.annually.ad_free")
 * - Premium features unlocked by purchase
 *
 * The billing manager `Lqu0;` exposes two identical boolean gates that both
 * compute `return g || h` (one-time purchase OR ad-free subscription):
 * - `b()Z` gates premium features.
 * - `c()Z` gates interstitial ads / subscription prompts.
 *
 * This patch forces both gates to return `true`, which:
 * - Removes all client-side ads
 * - Unlocks premium features (full trail lists, premium options, etc.)
 * - Skips purchase prompts
 *
 * Note: Server-side features are still enforced by the account token.
 * This patch only affects client-side gating.
 */
@Suppress("unused")
val paidVersionPatch = patch(
    name = "Paid version",
    description = "Unlocks the paid version by forcing the premium check to return true. Removes ads and unlocks premium features.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HIKINGTRAILHK)
    execute {
        // Force the premium-feature gate (Lqu0;->b()Z) to return true.
        IsPremiumFingerprint.method.addInstructions(
            0,
            """
            const/4 v0, 0x1
            return v0
            """.trimIndent(),
        )

        // Force the ad-free/subscription-prompt gate (Lqu0;->c()Z) to return true.
        IsPremiumAdFreeFingerprint.method.addInstructions(
            0,
            """
            const/4 v0, 0x1
            return v0
            """.trimIndent(),
        )
    }
}

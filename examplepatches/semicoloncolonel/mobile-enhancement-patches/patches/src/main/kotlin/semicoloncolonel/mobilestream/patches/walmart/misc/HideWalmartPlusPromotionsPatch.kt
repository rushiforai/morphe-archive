package semicoloncolonel.mobilestream.patches.walmart.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.walmart.shared.Constants
import semicoloncolonel.mobilestream.patches.walmart.shared.filterWalmartTempoModules
import semicoloncolonel.mobilestream.patches.walmart.shared.forceWalmartFlagsOff

// ─────────────────────────────────────────────────────────────────────────────
// Hide Walmart+ promotions.
//
// Walmart 26.42.2 advertises Walmart+ in two ways:
//
// Server-driven modules: banners in the home carousel, search, item pages,
// and the membership pages arrive as Tempo modules (WalmartPlusBanner, the
// early-access event banners, FreeTrialModule, the acquisition banner and
// bottom sheet, MembershipUpgradeBanner, and the interstitial). They are
// dropped from the page's module list as the page is read.
//
// Flags: the sign-up banners, splashes, and free-trial offers in the cart,
// checkout, thank-you page, wallet, returns, and the auto-playing membership
// video each have a switch read through getBoolean. The keys in
// ShoppingAdsFilter.isWalmartPlusKey read as off.
//
// Benefit splash: a "repeat benefit" sheet that Walmart's server pushes to
// members when the Services tab opens (for example "5% cash back at Walmart
// as a Walmart+ member"). Its flag, feature.membership.benefitEngagementPage
// .enabled, reads as off, and because the server may send the sheet anyway,
// the sheet also closes itself as soon as its view is created.
//
// Reorder banner: the "member mission" card at the top of My Items > Reorder
// ("W+ Free Delivery from store"). Its data reaches the page through the
// Reorder module's constructor. That argument is dropped there, so Walmart
// takes its own "no member mission data" path and the card is gone with no
// space left behind.
//
// Not touched: member benefits, the activity and streaming trackers, account
// status, and managing a membership.
// ─────────────────────────────────────────────────────────────────────────────

// The base of the regular and light "repeat benefit" splash sheets.
// The Reorder page's module state; its last argument is the member mission card.
internal object ReorderModuleStateFingerprint : Fingerprint(
    definingClass = "Lcom/walmart/glass/reorder/view/v2/module/i;",
    name = "<init>",
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.size == 6 &&
            method.parameterTypes[5].toString() ==
            "Lcom/walmart/glass/membership/ui/shared/memberMissionBanner/viewState/f;"
    },
)

internal object RepeatBenefitSplashViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/walmart/glass/membership/view/fragment/intro/MembershipRepeatBenefitSplashBaseFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

@Suppress("unused")
val hideWalmartPlusPromotionsPatch = bytecodePatch(
    name = "Hide Walmart+ promotions",
    description = "Removes Walmart+ sign-up banners, free-trial offers, splashes, and the auto-playing membership video.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        forceWalmartFlagsOff("isWalmartPlusKey")
        filterWalmartTempoModules("walmartPlusModules")
        RepeatBenefitSplashViewCreatedFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, " +
                "Lsemicoloncolonel/mobilestream/extension/walmart/WalmartSheets;->close(Ljava/lang/Object;Landroid/view/View;)V",
        )
        ReorderModuleStateFingerprint.method.addInstructions(0, "const/4 p6, 0x0")
    }
}

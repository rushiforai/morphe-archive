package app.template.patches.truecaller.layout

import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.hevalcontrols.hevalReturnEarly
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls
import app.template.patches.truecaller.shared.overrideReadFeatureToggles

private const val FEATURE = "truecaller.hide_promotions"

// A Heval Controls feature: every override below applies only while it is on. The home and drawer
// promos are read when their screens are built, hence the restart.
@Suppress("unused")
val hidePromotionsPatch = truecallerControls.featurePatch(
    HevalFeature(
        id = FEATURE,
        name = "Hide promotions",
        description = "Hides promo banners, referral offers, share and invite cards and the Who viewed me banner after calls.",
        category = TruecallerControlsCategory.PROMOTIONS,
        restartRequired = true,
    ),
) {
    // 1. Toggles read through the toggle resolver, now off: "featurePersonalSafetyPromo"
    // (Guardians home promo), "featureAcsWhoViewedMeBanner" (after-call upsell banner),
    // "featureReferralNavDrawer" and "featureRedeemPromo" (one read with the key right before
    // the call, two where the const-string is hoisted further up; the read check needs one).
    // "featureGoldPremiumGift" (2026-11-09) is the Gold gift promo: its getter backs the check that
    // decides whether the "gift Gold" promo and its notification worker (GoldGiftNotificationWorker)
    // run, next to the server flag "goldGiftPromoEnabled_31409" that is not touched here.
    // "featureVerifiedBusinessAwareness" and "featureBizPriorityCallAwareness" (issue #153,
    // 2026-11-26) gate the "Introducing Verified Business Caller ID" / priority call announcement
    // bottom sheet ("BusinessAwarenessBottomSheet") and its call log promo card.
    // "featurePersonalSafetyMenuItem" and "featureTruecallerNewsMenuItem" are only in the
    // toggle catalogue (no reads), and "featureChatWithZipZipMenuItem" is the Help "Chat with
    // us" support row, so all three are left alone.
    overrideReadFeatureToggles(
        listOf(
            "featurePersonalSafetyPromo",
            "featureAcsWhoViewedMeBanner",
            "featureReferralNavDrawer",
            "featureRedeemPromo",
            "featureGoldPremiumGift",
            "featureVerifiedBusinessAwareness",
            "featureBizPriorityCallAwareness",
        ),
        false,
        FEATURE,
    )

    // The experiment "DisableWVMNotifications_65487" is left alone since 2026-12-26: read as on, it stopped every
    // "someone viewed your profile" notification, also for a user who turned them on in Privacy Center. That is the job
    // of "No profile view notifications" (Privacy defaults), which only changes the start value.

    // 2. Two Firebase experiments read as off (2026-12-14): "ShowSocialProofBanner_60490"
    // (default on) is the "a friend upgraded" social proof banner and the "N people searched for
    // you" teaser on the home screen (three readers, each skips the banner when off; Who searched
    // for me itself, "featureWhoSearchedForMe", is left alone), and "EnableACSPremiumPromo_45105"
    // (default off) is the Premium promo on the after-call screen.
    overrideReadFeatureToggles(listOf("ShowSocialProofBanner_60490", "EnableACSPremiumPromo_45105"), false, FEATURE)

    // 3. The per-context referral gate answers false, so no referral entry point shows (bottom
    // bar, promo popup, search screen promo, deep link and the rest). Most of its keys are read
    // from server-written SharedPreferences, not from the toggle resolver, so step 1 cannot reach
    // them. The gate is the only (String)Z method holding these keys; anything else fails the patch.
    val referralGates = ReferralContextGateFingerprint.matchAllOrNull().orEmpty()
    if (referralGates.size != 1) {
        throw PatchException(
            "Hide promotions: expected one referral context gate (String)Z with \"featureReferralNavigationDrawer\" " +
                "and \"featureGoPro\", found ${referralGates.size}",
        )
    }
    referralGates.single().method.hevalReturnEarly(FEATURE, false)

    // 4. The "Share Truecaller with your friends and enjoy Premium" and invite cards above the Search
    // history (issue #163, 2026-11-16) are picked by FeedbackItemView.DisplaySource, not by the
    // referral gate: both checks read SharedPreferences. They answer false; the "rate us" card
    // (shouldShowFeedback) is left stock.
    FeedbackShareCardFingerprint.method.hevalReturnEarly(FEATURE, false)
    FeedbackInviteCardFingerprint.method.hevalReturnEarly(FEATURE, false)
}

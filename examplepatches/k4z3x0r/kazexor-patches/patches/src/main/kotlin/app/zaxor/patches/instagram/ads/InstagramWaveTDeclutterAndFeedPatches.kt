// patches/src/main/kotlin/app/zaxor/patches/instagram/ads/InstagramWaveTDeclutterAndFeedPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 11 Dedicated Instagram 457 Surface Blockers & Declutter patches
// Zero hardcoded obfuscated class names and zero hardcoded resource hex IDs.

package app.zaxor.patches.instagram.ads

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_ADS_AI
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_TRACKING
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureFeedItemJsonFilterHook
import app.zaxor.patches.instagram.shared.ensureInboxSectionsFilterHooked
import app.zaxor.patches.instagram.shared.ensureInstagramLifecycleHooked
import app.zaxor.patches.instagram.shared.ensureQuickPromotionFilterHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.ensureWaveTIgdsBannerHook
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

// ── 1. Hide Friend Map & Location Map Prompts ────────────────────────────────

@Suppress("unused")
val hideFriendMapPatch = bytecodePatch(
    name = "Hide Friend Map and location map prompts",
    description = "Blocks Instagram Friend Map endpoints, tray cards, QuickPromotions, and live location-sharing map banners across Direct and Feed. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureFeedItemJsonFilterHook()
        ensureQuickPromotionFilterHook()
        ensureInboxSectionsFilterHooked()
        ensureWaveTIgdsBannerHook()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_FRIEND_MAP)
    }
}

// ── 2. Hide Schools & Campus Prompts ─────────────────────────────────────────

@Suppress("unused")
val hideSchoolsPromptsPatch = bytecodePatch(
    name = "Hide Schools and campus prompts",
    description = "Blocks Schools verification endpoints, IgdsBanner nag cards, QuickPromotions, and campus directory upsells. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureFeedItemJsonFilterHook()
        ensureQuickPromotionFilterHook()
        ensureWaveTIgdsBannerHook()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_SCHOOLS_PROMPTS)
    }
}

// ── 3. Block AI Studio & AI Character Chats ──────────────────────────────────

@Suppress("unused")
val blockAiStudioCharactersPatch = bytecodePatch(
    name = "Block AI Studio and AI character chats",
    description = "Blocks Meta AI Studio character bots, AI agent endpoints, and Create-an-AI discovery cards in Direct Messages and Feed. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureFeedItemJsonFilterHook()
        ensureQuickPromotionFilterHook()
        ensureInboxSectionsFilterHooked()
        markInstagramFeatureApplied(InstagramFeatureId.BLOCK_AI_STUDIO_CHARACTERS)
    }
}

// ── 4. Block GenAI Stickers, Imagine & Rewrite Prompts ───────────────────────

@Suppress("unused")
val blockGenAiPromptsPatch = bytecodePatch(
    name = "Block GenAI stickers and Imagine prompts",
    description = "Blocks GenAI sticker generation, Imagine with AI feed units, and AI comment-rewrite prompts across composers. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureFeedItemJsonFilterHook()
        ensureQuickPromotionFilterHook()
        ensureWaveTIgdsBannerHook()
        markInstagramFeatureApplied(InstagramFeatureId.BLOCK_GENAI_PROMPTS)
    }
}

// ── 5. Hide Threads Cross-Posts & Barcelona Cards ────────────────────────────

@Suppress("unused")
val hideThreadsCrosspostsPatch = bytecodePatch(
    name = "Hide Threads cross-posts and Barcelona cards",
    description = "Filters Threads (Barcelona) teaser carousels and cross-promo units injected into your Instagram Home feed. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureFeedItemJsonFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_THREADS_CROSSPOSTS)
    }
}

// ── 6. Hide Boost Post & Ad Promote Upsells ──────────────────────────────────

@Suppress("unused")
val hideBoostPromoteUpsellsPatch = bytecodePatch(
    name = "Hide Boost Post and Ad Promote upsells",
    description = "Suppresses paid Boost Post and Promote Reel upsell endpoints, IgdsBanners, and feed netego prompts for Creator/Business accounts. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureFeedItemJsonFilterHook()
        ensureQuickPromotionFilterHook()
        ensureWaveTIgdsBannerHook()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_BOOST_PROMOTE_UPSELLS)
    }
}

// ── 7. Block Lead-Gen & Instant Ad Forms ─────────────────────────────────────

@Suppress("unused")
val blockLeadGenAdFormsPatch = bytecodePatch(
    name = "Block Lead-Gen and instant ad forms",
    description = "Blocks Lead-Gen instant form ad endpoints and strips lead-capture advertisement units from feed parsing. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureFeedItemJsonFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.BLOCK_LEAD_GEN_AD_FORMS)
    }
}

// ── 8. Hide Creator Fan Club & Subscription Upsells ──────────────────────────

@Suppress("unused")
val hideFanclubSubscriptionUpsellsPatch = bytecodePatch(
    name = "Hide Creator Fan Club and subscription upsells",
    description = "Hides paid Creator Subscription and Fan Club promotional banners without affecting content you already subscribe to. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureFeedItemJsonFilterHook()
        ensureQuickPromotionFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_FANCLUB_SUBSCRIPTION_UPSELLS)
    }
}

// ── 9. Hide Carrier Free-Mode & Zero-Rating Banners ──────────────────────────

@Suppress("unused")
val hideCarrierZeroRatingBannersPatch = bytecodePatch(
    name = "Hide carrier Free-Mode and Zero-Rating banners",
    description = "Blocks carrier Zero-Rating nag endpoints, IgdsBanner headers, and Free-Mode prompts across Instagram. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureQuickPromotionFilterHook()
        ensureWaveTIgdsBannerHook()
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_CARRIER_ZERO_RATING_BANNERS)
    }
}

// ── 10. Hide 3D Avatar Prompts & Sticker Nudges ──────────────────────────────

@Suppress("unused")
val hideAvatarPromptsPatch = bytecodePatch(
    name = "Hide 3D Avatar prompts and sticker nudges",
    description = "Suppresses Meta 3D Avatar creation banners, profile flip cards, and Avatar sticker pack nudges. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureFeedItemJsonFilterHook()
        ensureQuickPromotionFilterHook()
        ensureWaveTIgdsBannerHook()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_AVATAR_PROMPTS)
    }
}

// ── 11. Disable Discover People & Account Chaining (Piko GPL-3.0) ────────────

@Suppress("unused")
val disableDiscoverPeoplePatch = bytecodePatch(
    name = "Disable Discover People and account chaining",
    description = "Blocks Discover People (AYML) and account-chaining endpoints and strips suggested user cards across Feed and Activity (Piko GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureFeedItemJsonFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_DISCOVER_PEOPLE)
    }
}

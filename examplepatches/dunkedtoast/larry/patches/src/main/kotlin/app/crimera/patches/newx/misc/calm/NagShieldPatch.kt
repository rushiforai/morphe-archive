package app.crimera.patches.newx.misc.calm

import app.crimera.patches.newx.misc.featureflags.featureFlagPatch
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.setNewXFeatureFlag
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.morphe.patcher.patch.patch

/**
 * X can turn each of these on from its servers at any time. The first request for permission to send notifications
 * is not here, because Android needs it once.
 */
private val NAGS =
    listOf(
        // Paywalls when the app opens
        "premium_paywall_on_app_load_free_experience_enabled",
        "premium_paywall_on_app_load_journey_enabled",
        "premium_paywall_on_app_load_paid_users_enabled",
        "complat_app_open_paywall_bf_channel_enabled",
        "complat_app_open_paywall_legacy_subscribers_enabled",
        "complat_webview_direct_paywall_prewarm_enabled",
        // Offers in the top bar, the sidebar, the composer and on profiles
        "android_grok_bot_offer_home_nav_enabled",
        "grok_bot_black_friday_offer_enabled",
        "subscriptions_play_in_app_retention_messaging_enabled",
        "subscriptions_upsells_articles_post_composer_promo_variant_enabled",
        "subscriptions_upsells_drawer_offer_pill_enabled",
        "subscriptions_upsells_first_period_price_composer_enabled",
        "subscriptions_upsells_first_period_price_drawer_enabled",
        "subscriptions_upsells_first_period_price_home_nav_enabled",
        "subscriptions_upsells_get_verified_drawer_card_enabled",
        "subscriptions_upsells_get_verified_drawer_discount_enabled",
        "subscriptions_upsells_get_verified_drawer_pill_enabled",
        "subscriptions_upsells_get_verified_profile",
        "subscriptions_upsells_get_verified_profile_card",
        "subscriptions_upsells_get_verified_profile_discount_own_enabled",
        "subscriptions_upsells_get_verified_profile_discount_visitor_enabled",
        "subscriptions_upsells_get_verified_profile_rotation_enabled",
        "subscriptions_upsells_grok_offer_waterfall_enabled",
        "subscriptions_upsells_home_nav_upgrade_cadence_enabled",
        "subscriptions_upsells_offer_aware_drawer_enabled",
        "subscriptions_upsells_offer_aware_grok_tab_enabled",
        "subscriptions_upsells_premium_home_nav_enabled",
        "subscriptions_upsells_premium_home_nav_offer_enabled",
        "subscriptions_upsell_visitor_verified_profile",
        "subscriptions_upsells_verified_profile_visitor_upsell_enabled",
        "subscriptions_upsells_verified_profile_visitor_upsell_redesign_enabled",
        "x_lite_dismiss_ad_premium_upsell_enabled",
        // Buttons to pay for more views
        "android_tweet_promote_button_boost_cta_creation_enabled",
        "android_tweet_promote_button_boost_cta_render_enabled",
        "android_tweet_promote_button_in_tweet_composer_enabled",
        "x_lite_quick_promote_boost_side_menu_enabled",
        "x_lite_quick_promote_boost_side_menu_verified_enabled",
        "x_lite_quick_promote_enabled",
        "x_lite_quick_promote_nux_enabled",
        // Repeated requests to turn on notifications, and notifications that pull you back in
        "android_composer_return_push_enabled",
        "x_lite_notifications_permission_banner_enabled",
        "x_lite_notifications_permission_conversation_card_enabled",
        "x_lite_notifications_permission_immersive_page_enabled",
        "x_lite_notifications_post_send_permission_prompt_enabled",
        "x_lite_notifications_push_repermission_prompt_enabled",
        "x_lite_notifications_signup_reminders_enabled",
        "xchat_inbox_notifications_nudge_enabled",
        // Other things that ask for attention
        "x_lite_infra_after_crash_report_prompt_enabled",
        "x_lite_livestream_pill_enabled",
        "x_lite_profile_connect_you_may_know_enabled",
        // Ads from Google
        "android_x_lite_ssp_ads_enabled",
    )

@Suppress("unused")
val nagShieldPatch =
    patch(
        name = "NewX: Nag shield",
        description = "Stops X from turning on paywalls when the app opens, Premium offers, boost buttons and repeated " +
            "notification prompts from its servers.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(featureFlagPatch)

        execute {
            NAGS.forEach { setNewXFeatureFlag(it, enabled = false) }
        }
    }

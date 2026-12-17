/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/tinder/shared/TinderConstants.kt

package app.zaxor.patches.tinder.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object TinderConstants {
    const val PACKAGE_NAME = "com.tinder"
    const val CLONE_PACKAGE_NAME = "com.tinder.x0r"
    const val EXTENSION_FILE = "extensions/tinder.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/tinder/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}TinderHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.tinder.TinderSettingsActivity"
    const val APP_CLASS = "Lcom/tinder/application/ReleaseTinderApplication;"

    const val CERT_1 = "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d"
    const val CERT_2 = "8ab14fd750b820574d20c35441ea14a9b5d1959a31040cec12b46bb290f4da1b"

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_DECLUTTER = "01 · Ad-Free & Declutter"
    const val CATEGORY_PRIVACY = "02 · Privacy & Stealth"
    const val CATEGORY_UX = "03 · Appearance & Hardware UX"
    const val CATEGORY_SETUP = "04 · Setup & Coexistence"

    val COMPATIBILITY = Compatibility(
        name = "Tinder",
        packageName = PACKAGE_NAME,
        description = "Tinder with KazeXor 14-patch clean-room Aurora suite: Ad SDK Interstitial Blocker, Upsell Card Declutter, Tracking Link Sanitizer, OLED Pure Black, 120Hz, Biometric App Lock, and Aurora v6.0 Control Hub.",
        appIconColor = 0xFE3C72,
        signatures = setOf(CERT_1, CERT_2),
        targets = listOf(
            AppTarget(version = "17.47.0", minSdk = 32),
        ),
    )
}

internal object TinderFeatureId {
    const val SETTINGS_HUB = "td_settings_hub"
    const val AD_INTERSTITIAL_BLOCKER = "td_ad_blocker"
    const val LINK_SANITIZER = "td_link_sanitizer"
    const val ANTIPHISHING_GUARD = "td_antiphishing_guard"
    const val TELEMETRY_SHIELD = "td_telemetry_shield"
    const val BIOMETRIC_APP_LOCK = "td_biometric_lock"
    const val RECENTS_PRIVACY_VEIL = "td_recents_veil"
    const val FLIP_TO_HIDE_PANIC = "td_flip_panic"
    const val OLED_BLACK = "td_oled_black"
    const val BEDTIME_DIMMER = "td_bedtime_dimmer"
    const val REFRESH_120HZ = "td_refresh_120hz"
    const val KEEP_SCREEN_AWAKE = "td_keep_awake"
    const val DOUBLE_BACK_EXIT = "td_double_back_exit"
    const val CLONE_PACKAGE = "td_clone_package"
    const val CUSTOM_APP_NAME = "td_custom_app_name"
    const val PLAY_STORE_SHIELD = "td_play_store_shield"
    const val GOLD_PLATINUM_UPSELL_HIDER = "td_gold_upsell_hider"
    const val SUPERLIKE_ACCIDENT_GUARD = "td_superlike_guard"
    const val CHAT_SCAM_LINK_GUARD = "td_chat_scam_guard"
    const val PROMO_NOISE_FILTER = "td_promo_noise_filter"
    const val EMPTY_SPAM_PROFILE_FILTER = "td_empty_spam_profile_filter"
    const val QUICK_BIO_TRANSLATOR = "td_quick_bio_translator"
    const val DISABLE_SHAKE_AUTOPLAY = "td_disable_shake_autoplay"
    const val STEALTH_LAUNCHER_ALIAS = "td_stealth_launcher_alias"
    const val HIDE_VERIFY_SOCIAL_NAGS = "td_hide_verify_social_nags"
    const val MUTE_PROFILE_ANTHEMS = "td_mute_profile_anthems"
    const val CHAT_COPY_TIMESTAMP = "td_chat_copy_timestamp"
    const val HIDE_EXPLORE_RED_DOTS = "td_hide_explore_red_dots"
    const val HIDE_EVENT_SWIPENIGHT_BANNERS = "td_hide_event_banners"
    const val REDUCE_CONFETTI_ANIMATIONS = "td_reduce_confetti_lag"
    const val UNMATCH_CONFIRM_SAFETY = "td_unmatch_confirm_safety"
    const val BATTERY_GPS_POLLING_GUARD = "td_battery_gps_guard"
    const val HIDE_BLURRED_LIKES_TEASER = "td_hide_blurred_likes_teaser"
    const val CHAT_FLAG_SECURE_GUARD = "td_chat_flag_secure_guard"
    const val CLEAN_SWIPE_CARD_FOCUS = "td_clean_swipe_card_focus"
    const val HIDE_CHAT_STORE_CARDS = "td_hide_chat_store_cards"
    const val MUTE_PROFILE_VIDEO_AUDIO = "td_mute_profile_video_audio"
    const val APP_SWITCHER_QUICK_LOCK = "td_app_switcher_quick_lock"
    const val PAYWALL_FLOW_BLOCKER = "td_paywall_flow_blocker"
    const val DYNAMIC_PAYWALL_SHEET_BLOCKER = "td_dynamic_paywall_sheet_blocker"
    const val HEADLESS_PURCHASE_BLOCKER = "td_headless_purchase_blocker"
    const val REWARDED_VIDEO_BOUNCER_SILENCER = "td_rewarded_video_bouncer_silencer"
    const val SWIPE_STACK_ADS_REMOVER = "td_swipe_stack_ads_remover"
    const val CURATED_STACK_ADS_REMOVER = "td_curated_stack_ads_remover"
    const val BOOST_UPSELL_REMOVER = "td_boost_upsell_remover"
    const val LIKES_YOU_MYLIKES_UPSELL_REMOVER = "td_likes_you_mylikes_upsell_remover"
    const val OFFER_PILL_PLAN_BANNER_REMOVER = "td_offer_pill_plan_banner_remover"
    const val CONSENT_PROMPT_SKIPPER = "td_consent_prompt_skipper"
    const val WEBVIEW_PRECONNECT_BLOCKER = "td_webview_preconnect_blocker"
    const val DISTANCE_FIRST_PINNER = "td_distance_first_pinner"
    const val QUICK_BLOCK_USER_BUTTON = "td_quick_block_user_button"
    const val UNLIMITED_REWIND_UNLOCKER = "td_unlimited_rewind_unlocker"
}

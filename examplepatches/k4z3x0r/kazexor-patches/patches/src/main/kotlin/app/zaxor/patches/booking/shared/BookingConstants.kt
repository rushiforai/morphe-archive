/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/booking/shared/BookingConstants.kt

package app.zaxor.patches.booking.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object BookingConstants {
    const val PACKAGE_NAME = "com.booking"
    const val CLONE_PACKAGE_NAME = "com.booking.x0r"
    const val EXTENSION_FILE = "extensions/booking.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/booking/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}BookingHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.booking.BookingSettingsActivity"
    const val APP_CLASS = "Lcom/booking/BookingApplication;"

    const val CERT_1 = "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d"
    const val CERT_2 = "6ac8c8a9e6f36e14e52a0a0515a36b7066e720a1b0c8a1b059e0781750a87199"

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_DECLUTTER = "01 · Ad-Free & Declutter"
    const val CATEGORY_PRIVACY = "02 · Privacy & Stealth"
    const val CATEGORY_UX = "03 · Appearance & Hardware UX"
    const val CATEGORY_SETUP = "04 · Setup & Coexistence"

    val COMPATIBILITY = Compatibility(
        name = "Booking",
        packageName = PACKAGE_NAME,
        description = "Booking.com with KazeXor 19-patch clean-room Aurora suite: All-Inclusive & Per-Night Rate Engine, Deal Audit & Price Watch, Chronological Reviews, Persistent Sort, Stays-Only Focus, Deep Model Ad/Urgency/Insurance Filter, External Browser & System Theme Sync, Permission Sanitizers, MicroG Bridge, OLED Pure Black, 120Hz, Biometric App Lock, and Aurora v6.0 Control Hub.",
        appIconColor = 0x003580,
        signatures = setOf(CERT_1, CERT_2),
        targets = listOf(
            AppTarget(version = "71.8.1", minSdk = 32),
        ),
    )
}

internal object BookingFeatureId {
    const val SETTINGS_HUB = "bk_settings_hub"
    const val PROMO_DECLUTTER = "bk_promo_declutter"
    const val LINK_SANITIZER = "bk_link_sanitizer"
    const val ANTIPHISHING_GUARD = "bk_antiphishing_guard"
    const val TELEMETRY_SHIELD = "bk_telemetry_shield"
    const val BIOMETRIC_APP_LOCK = "bk_biometric_lock"
    const val RECENTS_PRIVACY_VEIL = "bk_recents_veil"
    const val FLIP_TO_HIDE_PANIC = "bk_flip_panic"
    const val OLED_BLACK = "bk_oled_black"
    const val BEDTIME_DIMMER = "bk_bedtime_dimmer"
    const val REFRESH_120HZ = "bk_refresh_120hz"
    const val KEEP_SCREEN_AWAKE = "bk_keep_awake"
    const val DOUBLE_BACK_EXIT = "bk_double_back_exit"
    const val CLONE_PACKAGE = "bk_clone_package"
    const val CUSTOM_APP_NAME = "bk_custom_app_name"
    const val PLAY_STORE_SHIELD = "bk_play_store_shield"
    const val SCREENSHOT_DETECTOR_SILENCER = "bk_screenshot_silencer"
    const val URGENCY_DARKPATTERN_HIDER = "bk_urgency_hider"
    const val GENIUS_CROSSSELL_DECLUTTER = "bk_genius_crosssell_declutter"
    const val PREFERRED_PARTNER_HIDER = "bk_preferred_partner_hider"
    const val RATING_NAG_SILENCER = "bk_rating_nag_silencer"
    const val TOTAL_PRICE_FIRST_HIGHLIGHT = "bk_total_price_highlight"
    const val OFFLINE_CONFIRMATION_VAULT = "bk_offline_confirmation_vault"
    const val HOME_TAB_NOISE_FILTER = "bk_home_tab_noise_filter"
    const val PRICE_DROP_PUSH_SILENCER = "bk_price_drop_push_silencer"
    const val QUICK_ADDRESS_MAPS_COPY = "bk_quick_address_maps_copy"
    const val FREE_CANCEL_FOCUS_GUARD = "bk_free_cancel_focus_guard"
    const val INAPP_SURVEY_SILENCER = "bk_inapp_survey_silencer"
    const val HIDE_TOP_SERVICE_CHIPS = "bk_hide_top_service_chips"
    const val HIDE_FILTER_PROMO_BANNERS = "bk_hide_filter_promos"
    const val DISABLE_MAP_SCROLL_LAG = "bk_disable_map_scroll_lag"
    const val CHECKOUT_ACCIDENTAL_BACK = "bk_checkout_accidental_back"
    const val HIDE_LOYALTY_PRICE_POPUPS = "bk_hide_loyalty_popups"
    const val CLEAN_HOTEL_SHARE_URL = "bk_clean_hotel_share_url"
    const val CHECKIN_AWAKE_COPY_GUARD = "bk_checkin_awake_copy_guard"
    const val HIDE_SECRET_DEALS_FOOTER = "bk_hide_secret_deals_footer"
    const val HIDE_RECENTLY_VIEWED_TRAIL = "bk_hide_recently_viewed"
    const val CHECKIN_DATE_CLARITY_FOCUS = "bk_checkin_date_clarity"
    const val INCOGNITO_CLIPBOARD = "bk_incognito_clipboard"
    const val TRAVEL_PRICE_TAXI_STUDIO = "bk_travel_price_taxi_studio"
    const val ALL_INCLUSIVE_PRICE_DISPLAY = "bk_all_inclusive_price"
    const val PER_NIGHT_PRICE_DISPLAY = "bk_per_night_price"
    const val CROSSED_OUT_PRICE_AUDIT = "bk_crossed_out_audit"
    const val MULTI_SITE_PRICE_COMPARE = "bk_multi_site_compare"
    const val LOCAL_PRICE_WATCH = "bk_local_price_watch"
    const val HOTEL_DIRECT_CONTACT = "bk_hotel_direct_contact"
    const val NEWEST_REVIEWS_FIRST = "bk_newest_reviews_first"
    const val RECENT_RATING_INSPECTOR = "bk_recent_rating_inspector"
    const val REVIEW_TRUST_AUDIT = "bk_review_trust_audit"
    const val REMEMBER_RESULT_SORT = "bk_remember_result_sort"
    const val STAYS_ONLY_MODE = "bk_stays_only_mode"
    const val HIDE_INSURANCE_OFFERS = "bk_hide_insurance_offers"
    const val LABEL_PREFERRED_PROPERTIES = "bk_label_preferred_props"
    const val DISABLE_STARTUP_PROMOTIONS = "bk_disable_startup_promos"
    const val UPDATE_PROMPT_SILENCER = "bk_update_prompt_silencer"
    const val OPEN_LINKS_EXTERNAL_BROWSER = "bk_open_links_browser"
    const val FOLLOW_SYSTEM_THEME = "bk_follow_system_theme"
    const val UNRESTRICTED_SCREENSHOTS = "bk_unrestricted_screenshots"
    const val REMOVE_MICROPHONE_ACCESS = "bk_remove_mic_permission"
    const val REMOVE_UNNEEDED_PERMISSIONS = "bk_remove_unneeded_perms"
    const val MICROG_GMSCORE_BRIDGE = "bk_microg_gmscore_bridge"
    const val GEO_PRICING_SHIELD = "bk_geo_pricing_shield"
}

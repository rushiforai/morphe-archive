/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/warp1111/shared/Warp1111Constants.kt

package app.zaxor.patches.warp1111.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Warp1111Constants {
    const val PACKAGE_NAME = "com.cloudflare.onedotonedotonedotone"
    const val CLONE_PACKAGE_NAME = "com.cloudflare.onedotonedotonedotone.x0r"
    const val EXTENSION_FILE = "extensions/warp1111.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/warp1111/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}Warp1111Hooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.warp1111.Warp1111SettingsActivity"
    const val APP_CLASS = "Lcom/cloudflare/app/App;"

    const val CERT_1 = "273a3a5e09dc720d3b3945162e724d9a69b21fc542bed7457f115966b145e8bc"
    const val CERT_2 = "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d"

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_DECLUTTER = "01 · UI & Declutter"
    const val CATEGORY_PRIVACY = "02 · Network, Privacy & Security"
    const val CATEGORY_UX = "03 · Appearance & Hardware UX"
    const val CATEGORY_SETUP = "04 · Setup & Coexistence"

    val COMPATIBILITY = Compatibility(
        name = "1.1.1.1 WARP",
        packageName = PACKAGE_NAME,
        description = "Cloudflare 1.1.1.1 WARP 6.38.12 — 5-patch consolidated suite (19 live Hub controls): Live /cdn-cgi/trace Edge & RTT Studio, Tunnel Command Deck, Accidental Disconnect & Double-Back Guards, Upsell Interstitial Declutter, Zero-Telemetry Shield, Pure OLED Black, 120Hz, Biometric Lock, and Clone.",
        appIconColor = 0xF38020,
        signatures = setOf(CERT_1, CERT_2),
        targets = listOf(
            AppTarget(version = "6.38.12", minSdk = 24),
        ),
    )
}

internal object Warp1111FeatureId {
    const val SETTINGS_HUB = "wp_settings_hub"
    const val FAST_SPLASH_BYPASS = "wp_fast_splash"
    const val EDGE_TRACE_DIAGNOSTICS = "wp_edge_trace_diagnostics"
    const val REFERRAL_UPSELL_HIDER = "wp_referral_upsell_hider"
    const val DISCONNECT_CONFIRM_GUARD = "wp_disconnect_confirm_guard"
    const val TELEMETRY_SHIELD = "wp_telemetry_shield"
    const val LINK_SANITIZER = "wp_link_sanitizer"
    const val ANTIPHISHING_GUARD = "wp_antiphishing_guard"
    const val BIOMETRIC_APP_LOCK = "wp_biometric_lock"
    const val RECENTS_PRIVACY_VEIL = "wp_recents_veil"
    const val FLIP_TO_HIDE_PANIC = "wp_flip_panic"
    const val OLED_BLACK = "wp_oled_black"
    const val BEDTIME_DIMMER = "wp_bedtime_dimmer"
    const val REFRESH_120HZ = "wp_refresh_120hz"
    const val KEEP_SCREEN_AWAKE = "wp_keep_awake"
    const val DOUBLE_BACK_EXIT = "wp_double_back_exit"
    const val CLONE_PACKAGE = "wp_clone_package"
    const val CUSTOM_APP_NAME = "wp_custom_app_name"
    const val PLAY_STORE_SHIELD = "wp_play_store_shield"
}

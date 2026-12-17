/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/tinder/TinderPatches.kt
// Kotlin / Morphe Patcher / 6 Consolidated Full-Featured Clean-Room Patches for Tinder

package app.zaxor.patches.tinder

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_PRIVACY
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_SETTINGS
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_SETUP
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_UX
import app.zaxor.patches.tinder.shared.TinderConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.tinder.shared.TinderConstants.COMPATIBILITY
import app.zaxor.patches.tinder.shared.TinderConstants.EXTENSION_FILE
import app.zaxor.patches.tinder.shared.TinderConstants.PACKAGE_NAME
import app.zaxor.patches.tinder.shared.TinderConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.tinder.shared.TinderFeatureId
import app.zaxor.patches.tinder.shared.ensureTinderAdActivityHook
import app.zaxor.patches.tinder.shared.ensureTinderAppCreateHook
import app.zaxor.patches.tinder.shared.ensureTinderConsentAndPreconnectHook
import app.zaxor.patches.tinder.shared.ensureTinderDistanceBlockAndRewindHook
import app.zaxor.patches.tinder.shared.ensureTinderPaywallAndDynamicSheetHook
import app.zaxor.patches.tinder.shared.ensureTinderRewardedVideoAndBouncerHook
import app.zaxor.patches.tinder.shared.ensureTinderSdkTelemetryAndAdShieldHook
import app.zaxor.patches.tinder.shared.ensureTinderShareAndProfileStudioHook
import app.zaxor.patches.tinder.shared.ensureTinderSwipeAndActionGuardHook
import app.zaxor.patches.tinder.shared.ensureTinderSwipeStackAdsHook
import app.zaxor.patches.tinder.shared.ensureTinderUpsellsOffersAndBannersHook
import app.zaxor.patches.tinder.shared.markTinderFeatureApplied
import org.w3c.dom.Element

private val tdSettingsManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val appNode = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val activities = appNode.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == SETTINGS_ACTIVITY_CLASS) return@use
            }
            val act = doc.createElement("activity")
            act.setAttribute("android:name", SETTINGS_ACTIVITY_CLASS)
            act.setAttribute("android:exported", "true")
            act.setAttribute("android:label", "Tinder X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-tinder")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

// ── 1 / 6 · Command Hub & Declutter Suite ────────────────────────────────────

@Suppress("unused")
val tdCommandHubSuitePatch = bytecodePatch(
    name = "Tinder Command Hub & Declutter Suite",
    description = "Adds the flush native 'k4z3x0r Setting' entry inside Tinder Settings (floating pill default OFF), launcher shortcut, and live declutter controls to hide promoted cards, upsells, and algorithmic clutter.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(tdSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureTinderAppCreateHook()
        ensureTinderAdActivityHook()
        markTinderFeatureApplied(TinderFeatureId.SETTINGS_HUB)
        markTinderFeatureApplied(TinderFeatureId.AD_INTERSTITIAL_BLOCKER)
        markTinderFeatureApplied(TinderFeatureId.GOLD_PLATINUM_UPSELL_HIDER)
        markTinderFeatureApplied(TinderFeatureId.PROMO_NOISE_FILTER)
        markTinderFeatureApplied(TinderFeatureId.EMPTY_SPAM_PROFILE_FILTER)
        markTinderFeatureApplied(TinderFeatureId.HIDE_VERIFY_SOCIAL_NAGS)
        markTinderFeatureApplied(TinderFeatureId.HIDE_EXPLORE_RED_DOTS)
        markTinderFeatureApplied(TinderFeatureId.HIDE_EVENT_SWIPENIGHT_BANNERS)
        markTinderFeatureApplied(TinderFeatureId.HIDE_BLURRED_LIKES_TEASER)
        markTinderFeatureApplied(TinderFeatureId.CLEAN_SWIPE_CARD_FOCUS)
        markTinderFeatureApplied(TinderFeatureId.HIDE_CHAT_STORE_CARDS)
    }
}

// ── 2 / 6 · Privacy, Telemetry & Ad Shield ───────────────────────────────────

@Suppress("unused")
val tdPrivacyTelemetrySuitePatch = bytecodePatch(
    name = "Tinder Privacy, Telemetry & Ad Shield",
    description = "Hooks native telemetry/ad SDKs and privacy guards, plus live switches in k4z3x0r Setting for link sanitization, anti-phishing, biometric app lock, Recents FLAG_SECURE veil, and flip-to-hide panic shield.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(tdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureTinderAdActivityHook()
        ensureTinderSdkTelemetryAndAdShieldHook()
        ensureTinderShareAndProfileStudioHook()
        ensureTinderSwipeAndActionGuardHook()
        markTinderFeatureApplied(TinderFeatureId.LINK_SANITIZER)
        markTinderFeatureApplied(TinderFeatureId.ANTIPHISHING_GUARD)
        markTinderFeatureApplied(TinderFeatureId.TELEMETRY_SHIELD)
        markTinderFeatureApplied(TinderFeatureId.BIOMETRIC_APP_LOCK)
        markTinderFeatureApplied(TinderFeatureId.RECENTS_PRIVACY_VEIL)
        markTinderFeatureApplied(TinderFeatureId.FLIP_TO_HIDE_PANIC)
        markTinderFeatureApplied(TinderFeatureId.CHAT_SCAM_LINK_GUARD)
        markTinderFeatureApplied(TinderFeatureId.STEALTH_LAUNCHER_ALIAS)
        markTinderFeatureApplied(TinderFeatureId.UNMATCH_CONFIRM_SAFETY)
        markTinderFeatureApplied(TinderFeatureId.BATTERY_GPS_POLLING_GUARD)
        markTinderFeatureApplied(TinderFeatureId.CHAT_FLAG_SECURE_GUARD)
        markTinderFeatureApplied(TinderFeatureId.APP_SWITCHER_QUICK_LOCK)
    }
}

// ── 3 / 6 · Media, Browser & Power Tools ─────────────────────────────────────

@Suppress("unused")
val tdMediaPowerToolsSuitePatch = bytecodePatch(
    name = "Tinder Media, Browser & Power Tools",
    description = "Hooks in-app browser/media helpers and unlocks live power-user workflows inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureTinderSwipeAndActionGuardHook()
        ensureTinderShareAndProfileStudioHook()
        ensureTinderSdkTelemetryAndAdShieldHook()
        markTinderFeatureApplied(TinderFeatureId.SUPERLIKE_ACCIDENT_GUARD)
        markTinderFeatureApplied(TinderFeatureId.QUICK_BIO_TRANSLATOR)
        markTinderFeatureApplied(TinderFeatureId.DISABLE_SHAKE_AUTOPLAY)
        markTinderFeatureApplied(TinderFeatureId.MUTE_PROFILE_ANTHEMS)
        markTinderFeatureApplied(TinderFeatureId.CHAT_COPY_TIMESTAMP)
        markTinderFeatureApplied(TinderFeatureId.REDUCE_CONFETTI_ANIMATIONS)
        markTinderFeatureApplied(TinderFeatureId.MUTE_PROFILE_VIDEO_AUDIO)
    }
}

// ── 4 / 6 · OLED Display & Hardware Studio ───────────────────────────────────

@Suppress("unused")
val tdOledHardwareStudioPatch = bytecodePatch(
    name = "Tinder OLED Display & Hardware Studio",
    description = "Enables live OLED Pure Black Canvas, Bedtime Warm Dimmer, 120Hz High Refresh Rate, Keep Screen Awake, and ergonomics controls inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.OLED_BLACK)
        markTinderFeatureApplied(TinderFeatureId.BEDTIME_DIMMER)
        markTinderFeatureApplied(TinderFeatureId.REFRESH_120HZ)
        markTinderFeatureApplied(TinderFeatureId.KEEP_SCREEN_AWAKE)
        markTinderFeatureApplied(TinderFeatureId.DOUBLE_BACK_EXIT)
    }
}

// ── 5 / 8 · Swipe, Super-Like & Boost Safety Guard ───────────────────────────

@Suppress("unused")
val tdSwipeAndActionSafetyGuardPatch = bytecodePatch(
    name = "Tinder Swipe, Super-Like & Boost Safety Guard",
    description = "Prevents accidental Super Like, paid Boost, Pass/Like gamepad mis-taps, and unintended Unmatch actions with non-blocking confirmation dialogs plus Sentry rage-shake silencing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureTinderSwipeAndActionGuardHook()
        ensureTinderSdkTelemetryAndAdShieldHook()
        markTinderFeatureApplied(TinderFeatureId.SUPERLIKE_ACCIDENT_GUARD)
        markTinderFeatureApplied(TinderFeatureId.UNMATCH_CONFIRM_SAFETY)
        markTinderFeatureApplied(TinderFeatureId.DISABLE_SHAKE_AUTOPLAY)
        markTinderFeatureApplied(TinderFeatureId.DOUBLE_BACK_EXIT)
    }
}

// ── 6 / 8 · Dual-Unit Distance & Full Bio Reader ─────────────────────────────

@Suppress("unused")
val tdDualDistanceAndBioReaderPatch = bytecodePatch(
    name = "Tinder Dual-Unit Distance & Full Bio Reader",
    description = "Displays inline dual-unit distances (miles <-> kilometers) on profile cards, expands truncated bios with long-press quick-copy, and strips referral tracking tokens from shared profile links.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureTinderShareAndProfileStudioHook()
        markTinderFeatureApplied(TinderFeatureId.QUICK_BIO_TRANSLATOR)
        markTinderFeatureApplied(TinderFeatureId.LINK_SANITIZER)
        markTinderFeatureApplied(TinderFeatureId.CHAT_COPY_TIMESTAMP)
    }
}

// ── 7 / 14 · Paywall Flow & Dynamic Sheet Blocker ────────────────────────────

@Suppress("unused")
val tdPaywallFlowAndDynamicSheetPatch = bytecodePatch(
    name = "Tinder Paywall Flow & Dynamic Sheet Blocker",
    description = "Blocks forced subscription paywall flows, dynamic server-driven paywall sheets, and headless purchase upsell activities.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(tdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureTinderPaywallAndDynamicSheetHook()
        markTinderFeatureApplied(TinderFeatureId.PAYWALL_FLOW_BLOCKER)
        markTinderFeatureApplied(TinderFeatureId.DYNAMIC_PAYWALL_SHEET_BLOCKER)
        markTinderFeatureApplied(TinderFeatureId.HEADLESS_PURCHASE_BLOCKER)
    }
}

// ── 8 / 14 · Rewarded Video & Ads-Bouncer Silencer ───────────────────────────

@Suppress("unused")
val tdRewardedVideoBouncerSilencerPatch = bytecodePatch(
    name = "Tinder Rewarded Video & Ads-Bouncer Silencer",
    description = "Silences Ads-Bouncer rewarded-video paywalls, Watch-an-Ad sheets, and rewarded video bottom-sheet modals.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(tdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureTinderRewardedVideoAndBouncerHook()
        markTinderFeatureApplied(TinderFeatureId.REWARDED_VIDEO_BOUNCER_SILENCER)
    }
}

// ── 9 / 14 · Swipe-Stack & Curated Ad Remover ────────────────────────────────

@Suppress("unused")
val tdSwipeStackAndCuratedAdsPatch = bytecodePatch(
    name = "Tinder Swipe-Stack & Curated Ad Remover",
    description = "Removes sponsored ad cards from both the main swipe stack and curated Explore card stacks, plus sponsored message ad activities.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(tdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureTinderSwipeStackAdsHook()
        markTinderFeatureApplied(TinderFeatureId.SWIPE_STACK_ADS_REMOVER)
        markTinderFeatureApplied(TinderFeatureId.CURATED_STACK_ADS_REMOVER)
    }
}

// ── 10 / 14 · Upsell Modals, Offer Pills & Banners Remover ───────────────────

@Suppress("unused")
val tdUpsellsOffersAndBannersPatch = bytecodePatch(
    name = "Tinder Upsell Modals, Offer Pills & Banners Remover",
    description = "Removes Boost & Primetime Boost upsells, Likes You Gold / MyLikes / Platinum Likes modals, Secret Admirer dialogs, floating offer pills, and plan banners.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(tdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureTinderUpsellsOffersAndBannersHook()
        ensureTinderAdActivityHook()
        markTinderFeatureApplied(TinderFeatureId.BOOST_UPSELL_REMOVER)
        markTinderFeatureApplied(TinderFeatureId.LIKES_YOU_MYLIKES_UPSELL_REMOVER)
        markTinderFeatureApplied(TinderFeatureId.OFFER_PILL_PLAN_BANNER_REMOVER)
    }
}

// ── 11 / 14 · Consent Prompt & WebView Preconnect Guard ──────────────────────

@Suppress("unused")
val tdConsentAndPreconnectGuardPatch = bytecodePatch(
    name = "Tinder Consent Prompt & WebView Preconnect Guard",
    description = "Automatically skips repetitive CMP/TCF consent prompts and blocks background ad-SDK WebView preconnect and CustomTabs warmup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(tdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureTinderConsentAndPreconnectHook()
        markTinderFeatureApplied(TinderFeatureId.CONSENT_PROMPT_SKIPPER)
        markTinderFeatureApplied(TinderFeatureId.WEBVIEW_PRECONNECT_BLOCKER)
    }
}

// ── 12 / 14 · Distance First, Quick Block & Rewind Studio ────────────────────

@Suppress("unused")
val tdDistanceBlockAndRewindStudioPatch = bytecodePatch(
    name = "Tinder Distance First, Quick Block & Rewind Studio",
    description = "Pins profile distance first on cards, adds a one-tap Quick Block User button on profiles, and keeps the gamepad Rewind button unlocked and active.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureTinderShareAndProfileStudioHook()
        ensureTinderDistanceBlockAndRewindHook()
        ensureTinderRewardedVideoAndBouncerHook()
        markTinderFeatureApplied(TinderFeatureId.DISTANCE_FIRST_PINNER)
        markTinderFeatureApplied(TinderFeatureId.QUICK_BLOCK_USER_BUTTON)
        markTinderFeatureApplied(TinderFeatureId.UNLIMITED_REWIND_UNLOCKER)
    }
}

// ── 5 / 6 · Side-by-Side Clone Package (default = false) ─────────────────────

private val tdCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side Tinder X0R installation.",
    )
    execute {
        val targetPkg = clonePkgOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: CLONE_PACKAGE_NAME
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            manifest.setAttribute("package", targetPkg)
            manifest.removeAttribute("android:isSplitRequired")
            manifest.removeAttribute("android:requiredSplitTypes")
            manifest.removeAttribute("android:splitTypes")
            val allNodes = doc.getElementsByTagName("*")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until allNodes.length) {
                val el = allNodes.item(i) as? Element ?: continue
                if (el.tagName == "application") {
                    el.setAttribute("android:label", "Tinder X0R")
                    el.removeAttribute("android:isSplitRequired")
                }
                if (el.tagName == "meta-data") {
                    val mName = el.getAttribute("android:name")
                    if (mName == "com.android.vending.splits.required" || mName == "com.android.vending.splits") {
                        toRemove += el
                    }
                }
                val auth = el.getAttribute("android:authorities")
                if (auth.isNotEmpty()) {
                    val rewritten = auth.split(";").joinToString(";") { seg ->
                        val s = seg.trim()
                        when {
                            s.contains(PACKAGE_NAME) -> s.replace(PACKAGE_NAME, targetPkg)
                            s.isNotEmpty() -> "$targetPkg.auth.$s"
                            else -> s
                        }
                    }
                    el.setAttribute("android:authorities", rewritten)
                }
                if (el.tagName == "permission" || el.tagName == "uses-permission") {
                    val perm = el.getAttribute("android:name")
                    if (perm.startsWith("$PACKAGE_NAME.")) {
                        el.setAttribute("android:name", perm.replaceFirst(PACKAGE_NAME, targetPkg))
                    }
                }
            }
            for (el in toRemove) el.parentNode?.removeChild(el)
        }
    }
}

@Suppress("unused")
val tdClonePackageSuitePatch = bytecodePatch(
    name = "Tinder Side-by-Side Clone Package",
    description = "Renames the package and authorities so you can install a second independent Tinder instance beside the stock app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(tdCommandHubSuitePatch, tdCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.CLONE_PACKAGE)
    }
}

// ── 6 / 6 · Custom App Label & Update Lock (default = false) ─────────────────

private val tdLabelAndShieldManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Tinder X0R",
        title = "Custom app name",
        description = "Home screen display name for Tinder.",
    )
    execute {
        val appLabel = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Tinder X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
            app?.setAttribute("android:label", appLabel)
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val tdCustomLabelUpdateLockPatch = bytecodePatch(
    name = "Tinder Custom App Label & Update Lock",
    description = "Customizes the home screen display name and locks android:versionCode to 2147483647 so Google Play Store does not overwrite your patched build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(tdCommandHubSuitePatch, tdLabelAndShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.CUSTOM_APP_NAME)
        markTinderFeatureApplied(TinderFeatureId.PLAY_STORE_SHIELD)
    }
}

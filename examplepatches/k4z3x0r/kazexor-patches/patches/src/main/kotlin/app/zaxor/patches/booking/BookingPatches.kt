/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/booking/BookingPatches.kt
// Kotlin / Morphe Patcher / 6 Consolidated Full-Featured Clean-Room Patches for Booking

package app.zaxor.patches.booking

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.booking.shared.BookingConstants.CATEGORY_PRIVACY
import app.zaxor.patches.booking.shared.BookingConstants.CATEGORY_SETTINGS
import app.zaxor.patches.booking.shared.BookingConstants.CATEGORY_SETUP
import app.zaxor.patches.booking.shared.BookingConstants.CATEGORY_UX
import app.zaxor.patches.booking.shared.BookingConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.booking.shared.BookingConstants.COMPATIBILITY
import app.zaxor.patches.booking.shared.BookingConstants.EXTENSION_FILE
import app.zaxor.patches.booking.shared.BookingConstants.PACKAGE_NAME
import app.zaxor.patches.booking.shared.BookingConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.booking.shared.BookingFeatureId
import app.zaxor.patches.booking.shared.ensureBookingAppCreateHook
import app.zaxor.patches.booking.shared.ensureBookingScreenshotShieldHook
import app.zaxor.patches.booking.shared.ensureBookingSdkTelemetryAndAdShieldHook
import app.zaxor.patches.booking.shared.ensureBookingTelemetryHook
import app.zaxor.patches.booking.shared.markBookingFeatureApplied
import org.w3c.dom.Element

private val bkSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "Booking X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-booking")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

// ── 1 / 6 · Command Hub & Declutter Suite ────────────────────────────────────

@Suppress("unused")
val bkCommandHubSuitePatch = bytecodePatch(
    name = "Booking Command Hub & Declutter Suite",
    description = "Adds the flush native 'k4z3x0r Setting' entry inside Booking Settings (floating pill default OFF), launcher shortcut, and live declutter controls to hide promoted cards, upsells, and algorithmic clutter.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(bkSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureBookingAppCreateHook()
        markBookingFeatureApplied(BookingFeatureId.SETTINGS_HUB)
        markBookingFeatureApplied(BookingFeatureId.PROMO_DECLUTTER)
        markBookingFeatureApplied(BookingFeatureId.URGENCY_DARKPATTERN_HIDER)
        markBookingFeatureApplied(BookingFeatureId.GENIUS_CROSSSELL_DECLUTTER)
        markBookingFeatureApplied(BookingFeatureId.PREFERRED_PARTNER_HIDER)
        markBookingFeatureApplied(BookingFeatureId.HOME_TAB_NOISE_FILTER)
        markBookingFeatureApplied(BookingFeatureId.PRICE_DROP_PUSH_SILENCER)
        markBookingFeatureApplied(BookingFeatureId.INAPP_SURVEY_SILENCER)
        markBookingFeatureApplied(BookingFeatureId.HIDE_TOP_SERVICE_CHIPS)
        markBookingFeatureApplied(BookingFeatureId.HIDE_FILTER_PROMO_BANNERS)
        markBookingFeatureApplied(BookingFeatureId.HIDE_LOYALTY_PRICE_POPUPS)
        markBookingFeatureApplied(BookingFeatureId.HIDE_SECRET_DEALS_FOOTER)
    }
}

// ── 2 / 6 · Privacy, Telemetry & Ad Shield ───────────────────────────────────

@Suppress("unused")
val bkPrivacyTelemetrySuitePatch = bytecodePatch(
    name = "Booking Privacy, Telemetry & Ad Shield",
    description = "Hooks native telemetry/ad SDKs and privacy guards, plus live switches in k4z3x0r Setting for link sanitization, anti-phishing, biometric app lock, Recents FLAG_SECURE veil, and flip-to-hide panic shield.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureBookingTelemetryHook()
        ensureBookingScreenshotShieldHook()
        ensureBookingSdkTelemetryAndAdShieldHook()
        markBookingFeatureApplied(BookingFeatureId.LINK_SANITIZER)
        markBookingFeatureApplied(BookingFeatureId.ANTIPHISHING_GUARD)
        markBookingFeatureApplied(BookingFeatureId.TELEMETRY_SHIELD)
        markBookingFeatureApplied(BookingFeatureId.BIOMETRIC_APP_LOCK)
        markBookingFeatureApplied(BookingFeatureId.RECENTS_PRIVACY_VEIL)
        markBookingFeatureApplied(BookingFeatureId.FLIP_TO_HIDE_PANIC)
        markBookingFeatureApplied(BookingFeatureId.SCREENSHOT_DETECTOR_SILENCER)
        markBookingFeatureApplied(BookingFeatureId.OFFLINE_CONFIRMATION_VAULT)
        markBookingFeatureApplied(BookingFeatureId.CHECKOUT_ACCIDENTAL_BACK)
        markBookingFeatureApplied(BookingFeatureId.CLEAN_HOTEL_SHARE_URL)
        markBookingFeatureApplied(BookingFeatureId.HIDE_RECENTLY_VIEWED_TRAIL)
    }
}

// ── 3 / 6 · Media, Browser & Power Tools ─────────────────────────────────────

@Suppress("unused")
val bkMediaPowerToolsSuitePatch = bytecodePatch(
    name = "Booking Media, Browser & Power Tools",
    description = "Hooks in-app browser/media helpers and unlocks live power-user workflows inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {

        markBookingFeatureApplied(BookingFeatureId.RATING_NAG_SILENCER)
        markBookingFeatureApplied(BookingFeatureId.TOTAL_PRICE_FIRST_HIGHLIGHT)
        markBookingFeatureApplied(BookingFeatureId.QUICK_ADDRESS_MAPS_COPY)
        markBookingFeatureApplied(BookingFeatureId.FREE_CANCEL_FOCUS_GUARD)
        markBookingFeatureApplied(BookingFeatureId.DISABLE_MAP_SCROLL_LAG)
        markBookingFeatureApplied(BookingFeatureId.CHECKIN_DATE_CLARITY_FOCUS)
    }
}

// ── 4 / 6 · OLED Display & Hardware Studio ───────────────────────────────────

@Suppress("unused")
val bkOledHardwareStudioPatch = bytecodePatch(
    name = "Booking OLED Display & Hardware Studio",
    description = "Enables live OLED Pure Black Canvas, Bedtime Warm Dimmer, 120Hz High Refresh Rate, Keep Screen Awake, and ergonomics controls inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.OLED_BLACK)
        markBookingFeatureApplied(BookingFeatureId.BEDTIME_DIMMER)
        markBookingFeatureApplied(BookingFeatureId.REFRESH_120HZ)
        markBookingFeatureApplied(BookingFeatureId.KEEP_SCREEN_AWAKE)
        markBookingFeatureApplied(BookingFeatureId.DOUBLE_BACK_EXIT)
        markBookingFeatureApplied(BookingFeatureId.CHECKIN_AWAKE_COPY_GUARD)
    }
}

// ── 5 / 6 · Side-by-Side Clone Package (default = false) ─────────────────────

private val bkCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side Booking X0R installation.",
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
                    el.setAttribute("android:label", "Booking X0R")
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
val bkClonePackageSuitePatch = bytecodePatch(
    name = "Booking Side-by-Side Clone Package",
    description = "Renames the package and authorities so you can install a second independent Booking instance beside the stock app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(bkCommandHubSuitePatch, bkCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.CLONE_PACKAGE)
    }
}

// ── 6 / 6 · Custom App Label & Update Lock (default = false) ─────────────────

private val bkLabelAndShieldManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Booking X0R",
        title = "Custom app name",
        description = "Home screen display name for Booking.",
    )
    execute {
        val appLabel = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Booking X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
            app?.setAttribute("android:label", appLabel)
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val bkCustomLabelUpdateLockPatch = bytecodePatch(
    name = "Booking Custom App Label & Update Lock",
    description = "Customizes the home screen display name and locks android:versionCode to 2147483647 so Google Play Store does not overwrite your patched build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(bkCommandHubSuitePatch, bkLabelAndShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.CUSTOM_APP_NAME)
        markBookingFeatureApplied(BookingFeatureId.PLAY_STORE_SHIELD)
    }
}

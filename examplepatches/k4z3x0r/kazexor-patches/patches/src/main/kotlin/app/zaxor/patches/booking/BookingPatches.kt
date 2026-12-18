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
import app.zaxor.patches.booking.shared.BookingConstants.CATEGORY_DECLUTTER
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
import app.zaxor.patches.booking.shared.ensureBookingAllInclusiveAndPerNightHook
import app.zaxor.patches.booking.shared.ensureBookingAppCreateHook
import app.zaxor.patches.booking.shared.ensureBookingBrowserAndThemeHook
import app.zaxor.patches.booking.shared.ensureBookingDeepModelFilterHook
import app.zaxor.patches.booking.shared.ensureBookingGeoPricingShieldHook
import app.zaxor.patches.booking.shared.ensureBookingPropertyIntelHook
import app.zaxor.patches.booking.shared.ensureBookingScreenshotShieldHook
import app.zaxor.patches.booking.shared.ensureBookingSdkTelemetryAndAdShieldHook
import app.zaxor.patches.booking.shared.ensureBookingSortAndStaysFocusHook
import app.zaxor.patches.booking.shared.ensureBookingStartupAndUpdateBlockerHook
import app.zaxor.patches.booking.shared.ensureBookingSurveyAndShareHook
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

// ── 4 / 8 · OLED Display & Hardware Studio ───────────────────────────────────

@Suppress("unused")
val bkOledHardwareStudioPatch = bytecodePatch(
    name = "Booking OLED Display & Hardware Studio",
    description = "Enables live OLED Pure Black Canvas, Bedtime Warm Dimmer, 120Hz High Refresh Rate, Keep Screen Awake, and Double-Back Exit controls inside k4z3x0r Setting.",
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

// ── 5 / 8 · Travel Price, Tax & Show-Taxi Studio ─────────────────────────────

@Suppress("unused")
val bkTravelPriceTaxiStudioPatch = bytecodePatch(
    name = "Booking Travel Price, Tax & Show-Taxi Studio",
    description = "Adds an offline 35-currency & VAT/city-tax/resort-fee total-stay calculator, m²/sq ft & km/mi unit converter, Check-In Reception Screen-Awake & Brightness Boost, and a Full-Screen Local-Script 'Show Taxi Driver' Address Card.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.TRAVEL_PRICE_TAXI_STUDIO)
        markBookingFeatureApplied(BookingFeatureId.TOTAL_PRICE_FIRST_HIGHLIGHT)
        markBookingFeatureApplied(BookingFeatureId.QUICK_ADDRESS_MAPS_COPY)
        markBookingFeatureApplied(BookingFeatureId.CHECKIN_AWAKE_COPY_GUARD)
    }
}

// ── 6 / 8 · Deep Share Sanitizer, Clipboard Clean & Survey Popup Shield ──────

@Suppress("unused")
val bkDeepShareAndSurveyShieldPatch = bytecodePatch(
    name = "Booking Deep Share Sanitizer & Survey Popup Shield",
    description = "Sanitizes MinimalistShareActivity links (stripping aid, label, sid, srpvid, chal_t, force_referer, and utm_*), auto-cleans tracked Booking URLs on clipboard, blocks Embrace telemetry spans, and dismisses GizmoWebViewActivity & SurveyActivity popups without touching checkout or 3DS payment screens.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureBookingSurveyAndShareHook()
        ensureBookingSdkTelemetryAndAdShieldHook()
        markBookingFeatureApplied(BookingFeatureId.CLEAN_HOTEL_SHARE_URL)
        markBookingFeatureApplied(BookingFeatureId.INCOGNITO_CLIPBOARD)
        markBookingFeatureApplied(BookingFeatureId.INAPP_SURVEY_SILENCER)
        markBookingFeatureApplied(BookingFeatureId.LINK_SANITIZER)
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

// ── 9 / 19 · All-Inclusive & Per-Night Rate Engine ───────────────────────────

@Suppress("unused")
val bkAllInclusivePerNightRatePatch = bytecodePatch(
    name = "Booking All-Inclusive & Per-Night Rate Engine",
    description = "Hooks HotelPriceDetails and BPriceBreakdownComposite so all-inclusive totals (with taxes and excluded fees) and native per-night rate breakdowns surface automatically.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureBookingAllInclusiveAndPerNightHook()
        markBookingFeatureApplied(BookingFeatureId.ALL_INCLUSIVE_PRICE_DISPLAY)
        markBookingFeatureApplied(BookingFeatureId.PER_NIGHT_PRICE_DISPLAY)
    }
}

// ── 10 / 19 · Deal Audit, Price Compare & Rate Watch ─────────────────────────

@Suppress("unused")
val bkDealAuditCompareWatchPatch = bytecodePatch(
    name = "Booking Deal Audit, Price Compare & Rate Watch",
    description = "Captures live property price models into the Aurora Property Inspector for crossed-out discount authenticity audits, local price-watch delta tracking, 1-tap Google Hotels/Agoda/Trivago comparison, and direct hotel contact lookup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureBookingPropertyIntelHook()
        markBookingFeatureApplied(BookingFeatureId.CROSSED_OUT_PRICE_AUDIT)
        markBookingFeatureApplied(BookingFeatureId.MULTI_SITE_PRICE_COMPARE)
        markBookingFeatureApplied(BookingFeatureId.LOCAL_PRICE_WATCH)
        markBookingFeatureApplied(BookingFeatureId.HOTEL_DIRECT_CONTACT)
    }
}

// ── 11 / 19 · Chronological Reviews & Trust Inspector ────────────────────────

@Suppress("unused")
val bkChronologicalReviewsTrustPatch = bytecodePatch(
    name = "Booking Chronological Reviews & Trust Inspector",
    description = "Adds Bayesian sample-size review reliability auditing, recent rating trend checks, and chronological newest-first review inspection tools inside the Property Inspector.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureBookingPropertyIntelHook()
        markBookingFeatureApplied(BookingFeatureId.NEWEST_REVIEWS_FIRST)
        markBookingFeatureApplied(BookingFeatureId.RECENT_RATING_INSPECTOR)
        markBookingFeatureApplied(BookingFeatureId.REVIEW_TRUST_AUDIT)
    }
}

// ── 12 / 19 · Persistent Search Sort & Stays Focus ───────────────────────────

@Suppress("unused")
val bkPersistentSortStaysFocusPatch = bytecodePatch(
    name = "Booking Persistent Search Sort & Stays Focus",
    description = "Automatically remembers and restores your preferred search result sort order via SortType hooks, and adds a live Stays-Only toggle that hides Flights, Cars, Taxis, and Attractions from the home vertical bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(bkCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureBookingSortAndStaysFocusHook()
        markBookingFeatureApplied(BookingFeatureId.REMEMBER_RESULT_SORT)
        markBookingFeatureApplied(BookingFeatureId.STAYS_ONLY_MODE)
    }
}

// ── 13 / 19 · Deep Model Ad, Urgency & Insurance Filter ──────────────────────

@Suppress("unused")
val bkDeepModelAdUrgencyInsurancePatch = bytecodePatch(
    name = "Booking Deep Model Ad, Urgency & Insurance Filter",
    description = "Filters sponsored listings, artificial scarcity/urgency messages, and checkout insurance upsell cards directly at the Hotel model and Compose provider layer, with an opt-in Preferred Partner Transparency tag.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(bkCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureBookingDeepModelFilterHook()
        ensureBookingPropertyIntelHook()
        markBookingFeatureApplied(BookingFeatureId.HIDE_INSURANCE_OFFERS)
        markBookingFeatureApplied(BookingFeatureId.LABEL_PREFERRED_PROPERTIES)
        markBookingFeatureApplied(BookingFeatureId.URGENCY_DARKPATTERN_HIDER)
        markBookingFeatureApplied(BookingFeatureId.PROMO_DECLUTTER)
        markBookingFeatureApplied(BookingFeatureId.PREFERRED_PARTNER_HIDER)
    }
}

// ── 14 / 19 · Cold-Start Promo & Update Nag Blocker ──────────────────────────

@Suppress("unused")
val bkColdStartPromoUpdateBlockerPatch = bytecodePatch(
    name = "Booking Cold-Start Promo & Update Nag Blocker",
    description = "Blocks full-screen startup promotional sheets, push-consent onboarding screens, and Booking's in-app / web update dialogs directly at the activity delegate and Compose sheet layer.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(bkCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureBookingStartupAndUpdateBlockerHook()
        markBookingFeatureApplied(BookingFeatureId.DISABLE_STARTUP_PROMOTIONS)
        markBookingFeatureApplied(BookingFeatureId.UPDATE_PROMPT_SILENCER)
    }
}

// ── 15 / 19 · External Browser & System Theme Sync ───────────────────────────

@Suppress("unused")
val bkExternalBrowserThemeSyncPatch = bytecodePatch(
    name = "Booking External Browser & System Theme Sync",
    description = "Routes non-payment Custom Tabs links to your default external browser after stripping trackers, and syncs Booking's Dark/Light mode directly with Android's system theme via DarkModeUtils.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureBookingBrowserAndThemeHook()
        markBookingFeatureApplied(BookingFeatureId.OPEN_LINKS_EXTERNAL_BROWSER)
        markBookingFeatureApplied(BookingFeatureId.FOLLOW_SYSTEM_THEME)
    }
}

// ── 16 / 19 · Unrestricted Screenshot Capture ────────────────────────────────

@Suppress("unused")
val bkUnrestrictedScreenshotsPatch = bytecodePatch(
    name = "Booking Unrestricted Screenshot Capture",
    description = "Silences Booking's ScreenshotDetector and clears FLAG_SECURE restrictions so you can capture hotel rates and confirmations freely (automatically yields when Privacy Veil or Biometric Lock is enabled).",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureBookingScreenshotShieldHook()
        markBookingFeatureApplied(BookingFeatureId.UNRESTRICTED_SCREENSHOTS)
        markBookingFeatureApplied(BookingFeatureId.SCREENSHOT_DETECTOR_SILENCER)
    }
}

// ── 17 / 19 · Microphone Permission Revoker (default = false) ────────────────

private val bkRemoveMicrophoneManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == "android.permission.RECORD_AUDIO") {
                    toRemove += el
                }
            }
            for (el in toRemove) el.parentNode?.removeChild(el)
        }
    }
}

@Suppress("unused")
val bkMicrophonePermissionRevokerPatch = bytecodePatch(
    name = "Booking Microphone Permission Revoker",
    description = "Strips android.permission.RECORD_AUDIO from AndroidManifest.xml so Booking cannot request or access the device microphone.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkCommandHubSuitePatch, bkRemoveMicrophoneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.REMOVE_MICROPHONE_ACCESS)
    }
}

// ── 18 / 19 · Unnecessary Permissions Sanitizer (default = false) ────────────

private val bkRemoveUnneededPermissionsManifestPatch = resourcePatch {
    val unneededPermissions = setOf(
        "android.permission.ACCESS_ADSERVICES_AD_ID",
        "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
        "android.permission.ACCESS_ADSERVICES_TOPICS",
        "android.permission.DETECT_SCREEN_RECORDING",
        "android.permission.POST_PROMOTED_NOTIFICATIONS",
        "android.permission.HIGH_SAMPLING_RATE_SENSORS",
        "android.permission.READ_PHONE_STATE",
        "android.permission.READ_CALENDAR",
        "android.permission.WRITE_CALENDAR",
        "android.permission.NFC",
        "android.permission.RECEIVE_BOOT_COMPLETED",
        "android.permission.HIDE_OVERLAY_WINDOWS",
        "android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION",
    )
    execute {
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in unneededPermissions) {
                    toRemove += el
                }
            }
            for (el in toRemove) el.parentNode?.removeChild(el)
        }
    }
}

@Suppress("unused")
val bkUnnecessaryPermissionsSanitizerPatch = bytecodePatch(
    name = "Booking Unnecessary Permissions Sanitizer",
    description = "Removes ad-services, screen-recording detection, promoted notification, phone state, calendar, NFC, and boot permissions from AndroidManifest.xml while preserving core booking functionality.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkCommandHubSuitePatch, bkRemoveUnneededPermissionsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.REMOVE_UNNEEDED_PERMISSIONS)
    }
}

// ── 19 / 19 · MicroG & GmsCore Compatibility Bridge (default = false) ────────

private val bkMicrogGmsCoreManifestPatch = resourcePatch {
    val gmsVendorOpt = stringOption(
        key = "gmsVendorPackage",
        default = "app.revanced.android.gms",
        values = mapOf(
            "MicroG-RE / ReVanced GmsCore" to "app.revanced.android.gms",
            "Morphe GmsCore" to "app.morphe.android.gms",
        ),
        title = "GmsCore provider package",
        description = "Target MicroG/GmsCore package name for de-Googled and Huawei devices.",
        required = true,
    ) { it == "app.revanced.android.gms" || it == "app.morphe.android.gms" }

    execute {
        val gmsPkg = gmsVendorOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "app.revanced.android.gms"
        val gsfPkg = gmsPkg.replace(".gms", ".gsf")
        document("AndroidManifest.xml").use { doc ->
            val allNodes = doc.getElementsByTagName("*")
            for (i in 0 until allNodes.length) {
                val el = allNodes.item(i) as? Element ?: continue
                for (attrName in listOf("android:name", "android:authorities", "android:targetPackage")) {
                    val v = el.getAttribute(attrName)
                    if (v.isEmpty()) continue
                    val updated = when {
                        v.startsWith("com.google.android.gms.") -> v.replaceFirst("com.google.android.gms", gmsPkg)
                        v == "com.google.android.gms" -> gmsPkg
                        v.startsWith("com.google.android.gsf.") -> v.replaceFirst("com.google.android.gsf", gsfPkg)
                        else -> v
                    }
                    if (updated != v) el.setAttribute(attrName, updated)
                }
            }
        }
    }
}

@Suppress("unused")
val bkMicrogGmsCoreBridgePatch = bytecodePatch(
    name = "Booking MicroG & GmsCore Compatibility Bridge",
    description = "Rewrites Google Play Services / GSF manifest references to MicroG-RE or Morphe GmsCore for de-Googled Android and Huawei devices.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(bkCommandHubSuitePatch, bkMicrogGmsCoreManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.MICROG_GMSCORE_BRIDGE)
    }
}

// ── 20 / 20 · Geo-Pricing & Country Privacy Shield ──────────────────────────

@Suppress("unused")
val bkGeoPricingShieldPatch = bytecodePatch(
    name = "Booking Geo-Pricing & Country Privacy Shield",
    description = "Hooks UserLocation.getUsersCountryCode and PriceModeUserLocationUtility.isUserFromUS so you can spoof your internal country code live inside the Aurora Control Hub to mitigate regional price markups.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureBookingGeoPricingShieldHook()
        markBookingFeatureApplied(BookingFeatureId.GEO_PRICING_SHIELD)
    }
}

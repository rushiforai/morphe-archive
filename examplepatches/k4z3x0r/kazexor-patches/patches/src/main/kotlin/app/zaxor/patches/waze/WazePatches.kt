/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/waze/WazePatches.kt
// Kotlin / Morphe Patcher / 6 Consolidated Full-Featured Clean-Room Patches for Waze

package app.zaxor.patches.waze

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.waze.shared.WazeConstants.CATEGORY_PRIVACY
import app.zaxor.patches.waze.shared.WazeConstants.CATEGORY_SETTINGS
import app.zaxor.patches.waze.shared.WazeConstants.CATEGORY_SETUP
import app.zaxor.patches.waze.shared.WazeConstants.CATEGORY_UX
import app.zaxor.patches.waze.shared.WazeConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.waze.shared.WazeConstants.COMPATIBILITY
import app.zaxor.patches.waze.shared.WazeConstants.EXTENSION_FILE
import app.zaxor.patches.waze.shared.WazeConstants.PACKAGE_NAME
import app.zaxor.patches.waze.shared.WazeConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.waze.shared.WazeFeatureId
import app.zaxor.patches.waze.shared.ensureWazeAppCreateHook
import app.zaxor.patches.waze.shared.ensureWazeBrowserHook
import app.zaxor.patches.waze.shared.ensureWazeTelemetryHook
import app.zaxor.patches.waze.shared.markWazeFeatureApplied
import org.w3c.dom.Element

private val wzSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "Waze X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-waze")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

// ── 1 / 6 · Command Hub & Declutter Suite ────────────────────────────────────

@Suppress("unused")
val wzCommandHubSuitePatch = bytecodePatch(
    name = "Waze Command Hub & Declutter Suite",
    description = "Adds the flush native 'k4z3x0r Setting' entry inside Waze Settings (floating pill default OFF), launcher shortcut, and live declutter controls to hide promoted cards, upsells, and algorithmic clutter.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(wzSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWazeAppCreateHook()
        markWazeFeatureApplied(WazeFeatureId.SETTINGS_HUB)
        markWazeFeatureApplied(WazeFeatureId.STOP_AD_PIN_HIDER)
        markWazeFeatureApplied(WazeFeatureId.DRIVING_RATING_SILENCER)
        markWazeFeatureApplied(WazeFeatureId.HIDE_PARTNER_PROMO_POPUPS)
        markWazeFeatureApplied(WazeFeatureId.REPORT_MOOD_CLUTTER_HIDER)
        markWazeFeatureApplied(WazeFeatureId.HIDE_INBOX_OFFERS_BADGE)
        markWazeFeatureApplied(WazeFeatureId.DISABLE_SUGGESTED_DEST_POPUP)
        markWazeFeatureApplied(WazeFeatureId.HIDE_CALENDAR_PLAN_NAGS)
        markWazeFeatureApplied(WazeFeatureId.HIDE_AUDIO_BANNER_OVERLAP)
    }
}

// ── 2 / 6 · Privacy, Telemetry & Ad Shield ───────────────────────────────────

@Suppress("unused")
val wzPrivacyTelemetrySuitePatch = bytecodePatch(
    name = "Waze Privacy, Telemetry & Ad Shield",
    description = "Hooks native telemetry/ad SDKs and privacy guards, plus live switches in k4z3x0r Setting for link sanitization, anti-phishing, biometric app lock, Recents FLAG_SECURE veil, and flip-to-hide panic shield.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wzCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWazeTelemetryHook()
        markWazeFeatureApplied(WazeFeatureId.EXTERNAL_BROWSER)
        markWazeFeatureApplied(WazeFeatureId.LINK_SANITIZER)
        markWazeFeatureApplied(WazeFeatureId.ANTIPHISHING_GUARD)
        markWazeFeatureApplied(WazeFeatureId.TELEMETRY_SHIELD)
        markWazeFeatureApplied(WazeFeatureId.BIOMETRIC_APP_LOCK)
        markWazeFeatureApplied(WazeFeatureId.RECENTS_PRIVACY_VEIL)
        markWazeFeatureApplied(WazeFeatureId.FLIP_TO_HIDE_PANIC)
        markWazeFeatureApplied(WazeFeatureId.CLEAN_ETA_SHARE_URL)
        markWazeFeatureApplied(WazeFeatureId.HIDE_RECENT_SEARCH_CLUTTER)
    }
}

// ── 3 / 6 · Media, Browser & Power Tools ─────────────────────────────────────

@Suppress("unused")
val wzMediaPowerToolsSuitePatch = bytecodePatch(
    name = "Waze Media, Browser & Power Tools",
    description = "Hooks in-app browser/media helpers and unlocks live power-user workflows inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWazeBrowserHook()
        markWazeFeatureApplied(WazeFeatureId.THERMAL_SAFETY_MONITOR)
        markWazeFeatureApplied(WazeFeatureId.PASSENGER_TYPING_GUARD)
        markWazeFeatureApplied(WazeFeatureId.VOICE_CLARITY_AUDIO_DUCK)
        markWazeFeatureApplied(WazeFeatureId.TUNNEL_LOW_SIGNAL_UI_GUARD)
        markWazeFeatureApplied(WazeFeatureId.LONG_TRIP_HEAT_ALERT)
    }
}

// ── 4 / 6 · OLED Display & Hardware Studio ───────────────────────────────────

@Suppress("unused")
val wzOledHardwareStudioPatch = bytecodePatch(
    name = "Waze OLED Display & Hardware Studio",
    description = "Enables live OLED Pure Black Canvas, Bedtime Warm Dimmer, 120Hz High Refresh Rate, Keep Screen Awake, and ergonomics controls inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.OLED_BLACK)
        markWazeFeatureApplied(WazeFeatureId.BEDTIME_DIMMER)
        markWazeFeatureApplied(WazeFeatureId.REFRESH_120HZ)
        markWazeFeatureApplied(WazeFeatureId.KEEP_SCREEN_AWAKE)
        markWazeFeatureApplied(WazeFeatureId.DOUBLE_BACK_EXIT)
        markWazeFeatureApplied(WazeFeatureId.HUD_NIGHT_BRIGHTNESS)
        markWazeFeatureApplied(WazeFeatureId.HUD_COCKPIT_SPEEDOMETER)
        markWazeFeatureApplied(WazeFeatureId.AUTO_BRIGHTNESS_DAY_NIGHT)
        markWazeFeatureApplied(WazeFeatureId.HIGH_VISIBILITY_NIGHT_ROUTE)
        markWazeFeatureApplied(WazeFeatureId.LOW_BATTERY_OLED_SAVER)
        markWazeFeatureApplied(WazeFeatureId.SMOOTH_120HZ_MAP_PANNING)
        markWazeFeatureApplied(WazeFeatureId.HIGHWAY_OLED_ANTIBURNIN)
    }
}

// ── 5 / 6 · Side-by-Side Clone Package (default = false) ─────────────────────

private val wzCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side Waze X0R installation.",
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
                    el.setAttribute("android:label", "Waze X0R")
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
val wzClonePackageSuitePatch = bytecodePatch(
    name = "Waze Side-by-Side Clone Package",
    description = "Renames the package and authorities so you can install a second independent Waze instance beside the stock app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(wzCommandHubSuitePatch, wzCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.CLONE_PACKAGE)
    }
}

// ── 6 / 6 · Custom App Label & Update Lock (default = false) ─────────────────

private val wzLabelAndShieldManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Waze X0R",
        title = "Custom app name",
        description = "Home screen display name for Waze.",
    )
    execute {
        val appLabel = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Waze X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
            app?.setAttribute("android:label", appLabel)
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val wzCustomLabelUpdateLockPatch = bytecodePatch(
    name = "Waze Custom App Label & Update Lock",
    description = "Customizes the home screen display name and locks android:versionCode to 2147483647 so Google Play Store does not overwrite your patched build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(wzCommandHubSuitePatch, wzLabelAndShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.CUSTOM_APP_NAME)
        markWazeFeatureApplied(WazeFeatureId.PLAY_STORE_SHIELD)
    }
}

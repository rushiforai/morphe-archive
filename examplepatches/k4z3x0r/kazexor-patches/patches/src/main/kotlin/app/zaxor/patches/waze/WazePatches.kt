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
import app.zaxor.patches.waze.shared.ensureWazeAudioDuckingHook
import app.zaxor.patches.waze.shared.ensureWazeAudioPartnerHook
import app.zaxor.patches.waze.shared.ensureWazeBrowserHook
import app.zaxor.patches.waze.shared.ensureWazeCarHostValidatorHook
import app.zaxor.patches.waze.shared.ensureWazeConfigOverrideHook
import app.zaxor.patches.waze.shared.ensureWazeMapSkinHook
import app.zaxor.patches.waze.shared.ensureWazeMoodUnlockerHook
import app.zaxor.patches.waze.shared.ensureWazeNativeAdShieldHook
import app.zaxor.patches.waze.shared.ensureWazeNavBroadcastHook
import app.zaxor.patches.waze.shared.ensureWazePipHook
import app.zaxor.patches.waze.shared.ensureWazeResumeDriveSkipperHook
import app.zaxor.patches.waze.shared.ensureWazeSystemTtsHook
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

// ── 4 / 8 · OLED Display & Hardware Studio ───────────────────────────────────

@Suppress("unused")
val wzOledHardwareStudioPatch = bytecodePatch(
    name = "Waze OLED Display & Hardware Studio",
    description = "Enables live OLED Pure Black Canvas, Bedtime Warm Dimmer, 120Hz High Refresh Rate, Keep Screen Awake, and Double-Back Exit controls inside k4z3x0r Setting.",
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

// ── 5 / 8 · Native Takeover Ad Shield & Universal Geo-URI Bridge ─────────────

@Suppress("unused")
val wzNativeTakeoverAdAndGeoBridgePatch = bytecodePatch(
    name = "Waze Native Takeover Ad Shield & Geo-URI Bridge",
    description = "Blocks zero-speed red-light takeover banners at the native JNI boundary (AdsNativeManagerBase.showAdvertisementTakeoverJNI), sanitizes SimpleWebActivity webviews post-super, and converts waze.com/ul?ll=lat,lon links into universal RFC 5870 geo: URIs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wzCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWazeNativeAdShieldHook()
        ensureWazeBrowserHook()
        markWazeFeatureApplied(WazeFeatureId.STOP_AD_PIN_HIDER)
        markWazeFeatureApplied(WazeFeatureId.HIDE_PARTNER_PROMO_POPUPS)
        markWazeFeatureApplied(WazeFeatureId.GEO_URI_SHARE_CONVERTER)
        markWazeFeatureApplied(WazeFeatureId.CLEAN_ETA_SHARE_URL)
        markWazeFeatureApplied(WazeFeatureId.LINK_SANITIZER)
    }
}

// ── 6 / 8 · Mirrored Windshield HUD, Thermal & Burn-In Guard Studio ──────────

@Suppress("unused")
val wzWindshieldHudAndThermalStudioPatch = bytecodePatch(
    name = "Waze Mirrored Windshield HUD, Thermal & Burn-In Studio",
    description = "Adds a mirrored (scaleX = -1f) #000000 OLED Night Windshield HUD projector with 4 cockpit palettes, >= 43.0°C dashboard battery overheat guard, OLED burn-in pixel-shift dimmer, and smooth voice audio-ducking clarity.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWazeAudioDuckingHook()
        markWazeFeatureApplied(WazeFeatureId.MIRRORED_WINDSHIELD_HUD)
        markWazeFeatureApplied(WazeFeatureId.HUD_COCKPIT_SPEEDOMETER)
        markWazeFeatureApplied(WazeFeatureId.THERMAL_SAFETY_MONITOR)
        markWazeFeatureApplied(WazeFeatureId.LONG_TRIP_HEAT_ALERT)
        markWazeFeatureApplied(WazeFeatureId.HIGHWAY_OLED_ANTIBURNIN)
        markWazeFeatureApplied(WazeFeatureId.VOICE_CLARITY_AUDIO_DUCK)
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

// ── 9 / 18 · Native Config, Alert Distance & Enforcement Studio ──────────────

@Suppress("unused")
val wzNativeConfigAlertStudioPatch = bytecodePatch(
    name = "Waze Native Config, Alert Distance & Enforcement Studio",
    description = "Hooks Waze's central ConfigValues engine to unlock live switches for extended police/hazard alert distances, speed camera sound below the speed limit, average speed zone bar, enforcement/Flock cameras, early lane guidance, native FPS counter, brief voice guidance, and reroute/AI silencing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWazeConfigOverrideHook()
        markWazeFeatureApplied(WazeFeatureId.ALERT_DISTANCE_BOOST)
        markWazeFeatureApplied(WazeFeatureId.SPEED_CAM_SOUND_ALWAYS)
        markWazeFeatureApplied(WazeFeatureId.AVG_SPEED_ZONE_BAR)
        markWazeFeatureApplied(WazeFeatureId.ENFORCEMENT_FLOCK_ALERTS)
        markWazeFeatureApplied(WazeFeatureId.EARLY_LANE_GUIDANCE)
        markWazeFeatureApplied(WazeFeatureId.NATIVE_MAP_FPS)
        markWazeFeatureApplied(WazeFeatureId.DISABLE_REROUTE_SUGGESTION)
        markWazeFeatureApplied(WazeFeatureId.BRIEF_VOICE_GUIDANCE)
        markWazeFeatureApplied(WazeFeatureId.DISABLE_AI_ASSISTANT)
    }
}

// ── 10 / 18 · Driver Moods & Exclusive Rank Unlocker ─────────────────────────

@Suppress("unused")
val wzDriverMoodsUnlockerPatch = bytecodePatch(
    name = "Waze Driver Moods & Exclusive Rank Unlocker",
    description = "Hooks MoodManager so all hidden, beta, newbie-locked, and exclusive driver moods and rank badges are selectable live from k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWazeMoodUnlockerHook()
        markWazeFeatureApplied(WazeFeatureId.UNLOCK_ALL_MOODS)
    }
}

// ── 11 / 18 · Universal Audio Partner Bridge ─────────────────────────────────

@Suppress("unused")
val wzUniversalAudioPartnerPatch = bytecodePatch(
    name = "Waze Universal Audio Partner Bridge",
    description = "Hooks Waze's Audio SDK partner gate so YouTube Music (including patched/Morphe builds), SoundCloud, Spotify, and any custom installed media app can connect as an authorized Waze audio partner.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWazeConfigOverrideHook()
        ensureWazeAudioPartnerHook()
        markWazeFeatureApplied(WazeFeatureId.UNIVERSAL_AUDIO_PARTNER)
    }
}

// ── 12 / 18 · Android Auto Host, Cluster & Reconnect Suite ───────────────────

@Suppress("unused")
val wzAndroidAutoHostClusterPatch = bytecodePatch(
    name = "Waze Android Auto Host, Cluster & Reconnect Suite",
    description = "Hooks WazeCarAppService.createHostValidator to allow AARE, DHU, and any Android Auto host, while unlocking Instrument Cluster telemetry, smoother car map rendering, and reconnect keep-alive.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWazeConfigOverrideHook()
        ensureWazeCarHostValidatorHook()
        markWazeFeatureApplied(WazeFeatureId.AA_ALLOW_ALL_HOSTS)
        markWazeFeatureApplied(WazeFeatureId.AA_INSTRUMENT_CLUSTER)
        markWazeFeatureApplied(WazeFeatureId.AA_RECONNECT_KEEPALIVE)
    }
}

// ── 13 / 18 · Android System TTS & Voice Studio ──────────────────────────────

@Suppress("unused")
val wzSystemTtsVoiceStudioPatch = bytecodePatch(
    name = "Waze Android System TTS & Voice Studio",
    description = "Routes turn-by-turn navigation speech through Android's native TextToSpeech engine with navigation audio-focus ducking, bypassing cloud voice download limits.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWazeSystemTtsHook()
        ensureWazeAudioDuckingHook()
        markWazeFeatureApplied(WazeFeatureId.SYSTEM_TTS_NAVIGATION)
    }
}

// ── 14 / 18 · Map Skin, Traffic Meter & Search Bar Studio ────────────────────

@Suppress("unused")
val wzMapSkinTrafficSearchPatch = bytecodePatch(
    name = "Waze Map Skin, Traffic Meter & Search Bar Studio",
    description = "Hooks MapSkinNativeManager and map view chrome to allow custom map skin overrides, minimized search bar, route balloon decluttering, and an extra live telemetry/traffic meter strip.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWazeMapSkinHook()
        markWazeFeatureApplied(WazeFeatureId.MAP_SKIN_THEME_OVERRIDE)
        markWazeFeatureApplied(WazeFeatureId.MINIMIZE_SEARCH_BAR)
    }
}

// ── 15 / 18 · Resume Drive, Sign-In & Consent Skipper ────────────────────────

@Suppress("unused")
val wzResumeSignInSkipperPatch = bytecodePatch(
    name = "Waze Resume Drive, Sign-In & Consent Skipper",
    description = "Hooks ResumeDriveNativeManager and onboarding config flags to silence repetitive Resume Drive, sign-in, and consent popups.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wzCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWazeConfigOverrideHook()
        ensureWazeResumeDriveSkipperHook()
        markWazeFeatureApplied(WazeFeatureId.SKIP_RESUME_DRIVE)
    }
}

// ── 16 / 18 · Picture-in-Picture & Background Keep-Alive ─────────────────────

@Suppress("unused")
val wzPipAndKeepAlivePatch = bytecodePatch(
    name = "Waze Picture-in-Picture & Background Keep-Alive",
    description = "Enters compact Picture-in-Picture (PiP) navigation mode when leaving Waze on Android 8+ and reinforces background keep-alive behavior.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWazeConfigOverrideHook()
        ensureWazePipHook()
        markWazeFeatureApplied(WazeFeatureId.PIP_NAVIGATION)
    }
}

// ── 17 / 18 · Navigation Data & Alert Broadcaster ────────────────────────────

@Suppress("unused")
val wzNavDataBroadcasterPatch = bytecodePatch(
    name = "Waze Navigation Data & Alert Broadcaster",
    description = "Broadcasts real-time turn guidance, street names, and speed/alert telemetry via local Android intents (app.zaxor.waze.NAVIGATION_UPDATE) for external HUDs, Tasker, and companion apps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWazeNavBroadcastHook()
        markWazeFeatureApplied(WazeFeatureId.BROADCAST_NAV_DATA)
    }
}

// ── 18 / 18 · Speedometer Pro, Alert Pins & Gearslip Guard ───────────────────

@Suppress("unused")
val wzSpeedometerPinsGearslipPatch = bytecodePatch(
    name = "Waze Speedometer Pro, Alert Pins & Gearslip Guard",
    description = "Unlocks enhanced speedometer & speed-limit controls, Gearslip passenger interaction without driving-speed lockouts, and high-visibility alert pin ergonomics.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWazeConfigOverrideHook()
        markWazeFeatureApplied(WazeFeatureId.SPEEDOMETER_PRO_GEARSLIP)
    }
}

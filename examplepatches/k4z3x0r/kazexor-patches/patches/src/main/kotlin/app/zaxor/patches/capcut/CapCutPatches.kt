/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/capcut/CapCutPatches.kt
// Kotlin / Morphe Patcher / 6 Consolidated Full-Featured Clean-Room Patches for CapCut

package app.zaxor.patches.capcut

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_PRIVACY
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_SETTINGS
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_SETUP
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_STUDIO
import app.zaxor.patches.capcut.shared.CapCutConstants.CLONE_PACKAGE_CAPCUT
import app.zaxor.patches.capcut.shared.CapCutConstants.COMPATIBILITY_CAPCUT
import app.zaxor.patches.capcut.shared.CapCutConstants.EXTENSION_FILE
import app.zaxor.patches.capcut.shared.CapCutConstants.PACKAGE_CAPCUT
import app.zaxor.patches.capcut.shared.CapCutConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.capcut.shared.CapCutFeatureId
import app.zaxor.patches.capcut.shared.ensureCapCutAppCreateHook
import app.zaxor.patches.capcut.shared.ensureCapCutSdkTelemetryAndAdShieldHook
import app.zaxor.patches.capcut.shared.ensurePainterWatermarkHook
import app.zaxor.patches.capcut.shared.ensureSplashAndAdActivityHook
import app.zaxor.patches.capcut.shared.ensureWatermarkConfigGuardHook
import app.zaxor.patches.capcut.shared.markCapCutFeatureApplied
import org.w3c.dom.Element

private val capCutSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "CapCut X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-capcut")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

// ── 1 / 6 · Command Hub & Declutter Suite ────────────────────────────────────

@Suppress("unused")
val ccCommandHubSuitePatch = bytecodePatch(
    name = "CapCut Command Hub & Declutter Suite",
    description = "Adds the flush native 'k4z3x0r Setting' entry inside CapCut Settings (floating pill default OFF), launcher shortcut, and live declutter controls to hide promoted cards, upsells, and algorithmic clutter.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_SETTINGS)
    dependsOn(capCutSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureCapCutAppCreateHook()
        markCapCutFeatureApplied(CapCutFeatureId.SETTINGS_HUB)
        markCapCutFeatureApplied(CapCutFeatureId.SPLASH_AD_SKIPPER)
        markCapCutFeatureApplied(CapCutFeatureId.CLEAN_ENDING_GUARD)
        markCapCutFeatureApplied(CapCutFeatureId.UPSELL_DECLUTTER)
        markCapCutFeatureApplied(CapCutFeatureId.TELEMETRY_FIREWALL)
        markCapCutFeatureApplied(CapCutFeatureId.LINK_PHISHING_GUARD)
        markCapCutFeatureApplied(CapCutFeatureId.STORAGE_CACHE_CLEANER)
        markCapCutFeatureApplied(CapCutFeatureId.WATERMARK_FILTER_SUPPRESSOR)
        markCapCutFeatureApplied(CapCutFeatureId.CLOUD_SYNC_NAG_SILENCER)
        markCapCutFeatureApplied(CapCutFeatureId.TUTORIAL_TOOLTIP_SILENCER)
        markCapCutFeatureApplied(CapCutFeatureId.AI_CHIP_DECLUTTER)
        markCapCutFeatureApplied(CapCutFeatureId.HIDE_COMMERCE_STORE_UPSELLS)
        markCapCutFeatureApplied(CapCutFeatureId.DISABLE_VIRAL_SOUND_SUGGEST)
        markCapCutFeatureApplied(CapCutFeatureId.HIDE_CAPTION_PAID_LABELS)
    }
}

// ── 2 / 6 · Privacy, Telemetry & Ad Shield ───────────────────────────────────

@Suppress("unused")
val ccPrivacyTelemetrySuitePatch = bytecodePatch(
    name = "CapCut Privacy, Telemetry & Ad Shield",
    description = "Hooks native telemetry/ad SDKs and privacy guards, plus live switches in k4z3x0r Setting for link sanitization, anti-phishing, biometric app lock, Recents FLAG_SECURE veil, and flip-to-hide panic shield.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_PRIVACY)
    dependsOn(ccCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureSplashAndAdActivityHook()
        ensureCapCutSdkTelemetryAndAdShieldHook()
        markCapCutFeatureApplied(CapCutFeatureId.BIOMETRIC_VAULT_LOCK)
        markCapCutFeatureApplied(CapCutFeatureId.RECENTS_CAPTURE_SHIELD)
        markCapCutFeatureApplied(CapCutFeatureId.FLIP_TO_HIDE_CURTAIN)
    }
}

// ── 3 / 6 · Media, Browser & Power Tools ─────────────────────────────────────

@Suppress("unused")
val ccMediaPowerToolsSuitePatch = bytecodePatch(
    name = "CapCut Media, Browser & Power Tools",
    description = "Hooks in-app browser/media helpers and unlocks live power-user workflows inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(ccCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWatermarkConfigGuardHook()
        ensurePainterWatermarkHook()
        markCapCutFeatureApplied(CapCutFeatureId.AUDIO_VOLUME_CEILING)
        markCapCutFeatureApplied(CapCutFeatureId.SAFE_ZONE_OVERLAY)
        markCapCutFeatureApplied(CapCutFeatureId.FOCUS_TIMER)
        markCapCutFeatureApplied(CapCutFeatureId.ENDING_CLIP_AUTO_SKIP)
        markCapCutFeatureApplied(CapCutFeatureId.TEMPLATE_PREVIEW_MUTE)
        markCapCutFeatureApplied(CapCutFeatureId.RENDER_CACHE_PRUNER)
        markCapCutFeatureApplied(CapCutFeatureId.DRAFT_LOCAL_BACKUP)
        markCapCutFeatureApplied(CapCutFeatureId.TIMELINE_LANDSCAPE_PRECISION)
        markCapCutFeatureApplied(CapCutFeatureId.CUSTOM_BRAND_LOGO_OVERLAY)
        markCapCutFeatureApplied(CapCutFeatureId.ASPECT_RATIO_MULTI_GUIDE)
        markCapCutFeatureApplied(CapCutFeatureId.AUDIO_PEAK_CLIPPING_GUARD)
        markCapCutFeatureApplied(CapCutFeatureId.EXPORT_THERMAL_GUARD)
        markCapCutFeatureApplied(CapCutFeatureId.AUTODIM_PREVIEW_CONTROLS)
        markCapCutFeatureApplied(CapCutFeatureId.EXPORT_BITRATE_REFERENCE)
        markCapCutFeatureApplied(CapCutFeatureId.EXPORT_COMPLETE_SCREEN_SAVER)
        markCapCutFeatureApplied(CapCutFeatureId.CLEAN_AUDIO_EXPORT_HELPER)
        markCapCutFeatureApplied(CapCutFeatureId.LARGE_DRAFT_THUMBNAILS)
    }
}

// ── 4 / 6 · OLED Display & Hardware Studio ───────────────────────────────────

@Suppress("unused")
val ccOledHardwareStudioPatch = bytecodePatch(
    name = "CapCut OLED Display & Hardware Studio",
    description = "Enables live OLED Pure Black Canvas, Bedtime Warm Dimmer, 120Hz High Refresh Rate, Keep Screen Awake, and ergonomics controls inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(ccCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.REFRESH_120HZ)
        markCapCutFeatureApplied(CapCutFeatureId.KEEP_AWAKE_EXPORT)
        markCapCutFeatureApplied(CapCutFeatureId.OLED_STUDIO)
        markCapCutFeatureApplied(CapCutFeatureId.NIGHT_DIMMER)
        markCapCutFeatureApplied(CapCutFeatureId.EXPORT_HAPTIC_ALERT)
        markCapCutFeatureApplied(CapCutFeatureId.DOUBLE_BACK_EXIT)
        markCapCutFeatureApplied(CapCutFeatureId.DISABLE_SCRUB_HAPTIC_SPAM)
        markCapCutFeatureApplied(CapCutFeatureId.COMPACT_PROJECT_LIST_VIEW)
    }
}

// ── 5 / 6 · Side-by-Side Clone Package (default = false) ─────────────────────

private val ccCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_CAPCUT,
        title = "Clone package name",
        description = "Package name for side-by-side CapCut X0R installation.",
    )
    execute {
        val targetPkg = clonePkgOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: CLONE_PACKAGE_CAPCUT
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
                    el.setAttribute("android:label", "CapCut X0R")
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
                            s.contains(PACKAGE_CAPCUT) -> s.replace(PACKAGE_CAPCUT, targetPkg)
                            s.isNotEmpty() -> "$targetPkg.auth.$s"
                            else -> s
                        }
                    }
                    el.setAttribute("android:authorities", rewritten)
                }
                if (el.tagName == "permission" || el.tagName == "uses-permission") {
                    val perm = el.getAttribute("android:name")
                    if (perm.startsWith("$PACKAGE_CAPCUT.")) {
                        el.setAttribute("android:name", perm.replaceFirst(PACKAGE_CAPCUT, targetPkg))
                    }
                }
            }
            for (el in toRemove) el.parentNode?.removeChild(el)
        }
    }
}

@Suppress("unused")
val ccClonePackageSuitePatch = bytecodePatch(
    name = "CapCut Side-by-Side Clone Package",
    description = "Renames the package and authorities so you can install a second independent CapCut instance beside the stock app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_SETUP)
    dependsOn(ccCommandHubSuitePatch, ccCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.CLONE_PACKAGE)
    }
}

// ── 6 / 6 · Custom App Label & Update Lock (default = false) ─────────────────

private val ccLabelAndShieldManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "CapCut X0R",
        title = "Custom app name",
        description = "Home screen display name for CapCut.",
    )
    execute {
        val appLabel = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "CapCut X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
            app?.setAttribute("android:label", appLabel)
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val ccCustomLabelUpdateLockPatch = bytecodePatch(
    name = "CapCut Custom App Label & Update Lock",
    description = "Customizes the home screen display name and locks android:versionCode to 2147483647 so Google Play Store does not overwrite your patched build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_SETUP)
    dependsOn(ccCommandHubSuitePatch, ccLabelAndShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.CUSTOM_APP_NAME)
        markCapCutFeatureApplied(CapCutFeatureId.PLAY_STORE_SHIELD)
    }
}

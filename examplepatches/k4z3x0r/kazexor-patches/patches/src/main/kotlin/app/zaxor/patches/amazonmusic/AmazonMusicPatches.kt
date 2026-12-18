/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/amazonmusic/AmazonMusicPatches.kt
// Kotlin / Morphe Patcher / 6 Consolidated Clean-Room Patches for Amazon Music (com.amazon.mp3)

package app.zaxor.patches.amazonmusic

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.amazonmusic.shared.AmazonMusicConstants.CATEGORY_PRIVACY
import app.zaxor.patches.amazonmusic.shared.AmazonMusicConstants.CATEGORY_SETTINGS
import app.zaxor.patches.amazonmusic.shared.AmazonMusicConstants.CATEGORY_SETUP
import app.zaxor.patches.amazonmusic.shared.AmazonMusicConstants.CATEGORY_UX
import app.zaxor.patches.amazonmusic.shared.AmazonMusicConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.amazonmusic.shared.AmazonMusicConstants.COMPATIBILITY
import app.zaxor.patches.amazonmusic.shared.AmazonMusicConstants.EXTENSION_FILE
import app.zaxor.patches.amazonmusic.shared.AmazonMusicConstants.PACKAGE_NAME
import app.zaxor.patches.amazonmusic.shared.AmazonMusicConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.amazonmusic.shared.AmazonMusicFeatureId
import app.zaxor.patches.amazonmusic.shared.ensureAmazonMusicAdAndTelemetryHooks
import app.zaxor.patches.amazonmusic.shared.ensureAmazonMusicAppCreateHook
import app.zaxor.patches.amazonmusic.shared.markAmazonMusicFeatureApplied
import org.w3c.dom.Element

private val amSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "Amazon Music X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            act.setAttribute("android:configChanges", "orientation|screenSize|uiMode")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val catBrowsable = doc.createElement("category")
            catBrowsable.setAttribute("android:name", "android.intent.category.BROWSABLE")
            filter.appendChild(catBrowsable)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-amazonmusic")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

// ── 1 / 6 · Command Hub & Declutter Suite ────────────────────────────────────

@Suppress("unused")
val amCommandHubSuitePatch = bytecodePatch(
    name = "Amazon Music Command Hub & Declutter Suite",
    description = "Installs the flush native 'k4z3x0r Setting' entry inside Amazon Music Settings (floating pill default OFF), Android 16 safe launcher shortcut, and live declutter controls.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(amSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureAmazonMusicAppCreateHook()
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.SETTINGS_HUB)
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.AD_INTERSTITIAL_BLOCKER)
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.UPSELL_DECLUTTER)
    }
}

// ── 2 / 6 · Privacy, Telemetry & Ad Shield ───────────────────────────────────

@Suppress("unused")
val amPrivacyTelemetrySuitePatch = bytecodePatch(
    name = "Amazon Music Privacy, Telemetry & Ad Shield",
    description = "Hooks native ad/telemetry SDKs and enables live toggles in k4z3x0r Setting for Clean Amazon Share URLs, offline anti-phishing guard, and Recents FLAG_SECURE veil.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(amCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureAmazonMusicAdAndTelemetryHooks()
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.LINK_SANITIZER)
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.ANTIPHISHING_GUARD)
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.TELEMETRY_SHIELD)
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.RECENTS_PRIVACY_VEIL)
    }
}

// ── 3 / 6 · Audio DSP & Power Tools ──────────────────────────────────────────

@Suppress("unused")
val amAudioDspStudioPatch = bytecodePatch(
    name = "Amazon Music Audio DSP & Power Tools",
    description = "Unlocks non-root 5-band Equalizer, BassBoost, LoudnessEnhancer, Ear Health Volume Ceiling, and Logarithmic Sleep Fade-Out Timer inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(amCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.AUDIO_DSP_STUDIO)
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.EAR_HEALTH_CEILING)
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.SLEEP_FADEOUT_TIMER)
    }
}

// ── 4 / 6 · OLED Display & Hardware Studio ───────────────────────────────────

@Suppress("unused")
val amOledHardwareStudioPatch = bytecodePatch(
    name = "Amazon Music OLED Display & Hardware Studio",
    description = "Enables live OLED Pure Black Canvas, Bedtime Warm Dimmer, 120Hz High Refresh Rate lock, Keep Screen Awake, and Double-Back Exit guard inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(amCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.OLED_BLACK)
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.BEDTIME_DIMMER)
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.REFRESH_120HZ)
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.KEEP_SCREEN_AWAKE)
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.DOUBLE_BACK_EXIT)
    }
}

// ── 5 / 6 · Side-by-Side Clone Package (default = false) ─────────────────────

private val amCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side Amazon Music X0R installation.",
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
                    el.setAttribute("android:label", "Amazon Music X0R")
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
val amClonePackageSuitePatch = bytecodePatch(
    name = "Amazon Music Side-by-Side Clone Package",
    description = "Renames the package and authorities so you can install a second independent Amazon Music X0R instance beside the stock Play Store app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(amCommandHubSuitePatch, amCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.CLONE_PACKAGE)
    }
}

// ── 6 / 6 · Custom App Label & Update Lock (default = false) ─────────────────

private val amLabelAndShieldManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Amazon Music X0R",
        title = "Custom app name",
        description = "Home screen display name for Amazon Music.",
    )
    execute {
        val appLabel = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Amazon Music X0R"
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            manifest.setAttribute("android:versionCode", "2147483000")
            val appNode = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            appNode.setAttribute("android:label", appLabel)
        }
    }
}

@Suppress("unused")
val amCustomLabelUpdateLockPatch = bytecodePatch(
    name = "Amazon Music Custom App Label & Update Lock",
    description = "Sets a custom launcher name and bumps versionCode to block accidental Play Store auto-updates over your patched Amazon Music build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(amCommandHubSuitePatch, amLabelAndShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markAmazonMusicFeatureApplied(AmazonMusicFeatureId.SETTINGS_HUB)
    }
}

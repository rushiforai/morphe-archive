/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/warp1111/Warp1111Patches.kt
// Kotlin / Morphe Patcher / 5 Consolidated Full-Featured Clean-Room Patches for 1.1.1.1 WARP 6.38.12

package app.zaxor.patches.warp1111

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.warp1111.shared.Warp1111Constants.CATEGORY_DECLUTTER
import app.zaxor.patches.warp1111.shared.Warp1111Constants.CATEGORY_PRIVACY
import app.zaxor.patches.warp1111.shared.Warp1111Constants.CATEGORY_SETTINGS
import app.zaxor.patches.warp1111.shared.Warp1111Constants.CATEGORY_SETUP
import app.zaxor.patches.warp1111.shared.Warp1111Constants.CATEGORY_UX
import app.zaxor.patches.warp1111.shared.Warp1111Constants.CLONE_PACKAGE_NAME
import app.zaxor.patches.warp1111.shared.Warp1111Constants.COMPATIBILITY
import app.zaxor.patches.warp1111.shared.Warp1111Constants.EXTENSION_FILE
import app.zaxor.patches.warp1111.shared.Warp1111Constants.PACKAGE_NAME
import app.zaxor.patches.warp1111.shared.Warp1111Constants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.warp1111.shared.Warp1111FeatureId
import app.zaxor.patches.warp1111.shared.ensureWarp1111AppCreateHook
import app.zaxor.patches.warp1111.shared.ensureWarp1111MainControlGuardHook
import app.zaxor.patches.warp1111.shared.ensureWarp1111SplashHook
import app.zaxor.patches.warp1111.shared.ensureWarp1111TelemetryHook
import app.zaxor.patches.warp1111.shared.ensureWarp1111UpsellDeclutterHook
import app.zaxor.patches.warp1111.shared.markWarp1111FeatureApplied
import org.w3c.dom.Element

private val wpSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "1.1.1.1 X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-warp1111")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

// ── 1 / 5 · Aurora Control Hub, Fast Splash & Banner Declutter ───────────────

@Suppress("unused")
val wpSettingsHubPatch = bytecodePatch(
    name = "WARP Command Hub & Instant Launch",
    description = "Adds an in-app Command Hub (floating pill default OFF), trims SplashActivity launch animations, and cleanly dismisses unprompted WARP+ Unlimited & referral upsell interstitials.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(wpSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWarp1111AppCreateHook()
        ensureWarp1111SplashHook()
        ensureWarp1111UpsellDeclutterHook()
        markWarp1111FeatureApplied(Warp1111FeatureId.SETTINGS_HUB)
        markWarp1111FeatureApplied(Warp1111FeatureId.FAST_SPLASH_BYPASS)
        markWarp1111FeatureApplied(Warp1111FeatureId.REFERRAL_UPSELL_HIDER)
    }
}

// ── 2 / 5 · Privacy, Telemetry, Disconnect Guard & Biometric Security Suite ──

@Suppress("unused")
val wpPrivacySecuritySuitePatch = bytecodePatch(
    name = "WARP Zero-Telemetry & Privacy Shield",
    description = "Blocks FirebaseAnalytics and Crashlytics background telemetry while preserving stock TLS certificate pinning, plus Accidental VPN Disconnect Guard, Link Sanitizer, Anti-Phishing, Biometric Lock, Recents Privacy Veil, and Flip-to-Hide Panic.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWarp1111TelemetryHook()
        ensureWarp1111MainControlGuardHook()
        markWarp1111FeatureApplied(Warp1111FeatureId.TELEMETRY_SHIELD)
        markWarp1111FeatureApplied(Warp1111FeatureId.DISCONNECT_CONFIRM_GUARD)
        markWarp1111FeatureApplied(Warp1111FeatureId.LINK_SANITIZER)
        markWarp1111FeatureApplied(Warp1111FeatureId.ANTIPHISHING_GUARD)
        markWarp1111FeatureApplied(Warp1111FeatureId.BIOMETRIC_APP_LOCK)
        markWarp1111FeatureApplied(Warp1111FeatureId.RECENTS_PRIVACY_VEIL)
        markWarp1111FeatureApplied(Warp1111FeatureId.FLIP_TO_HIDE_PANIC)
    }
}

// ── 3 / 5 · Edge Trace Studio, Tunnel Command Deck & Hardware Display Studio ─

@Suppress("unused")
val wpEdgeTraceDisplaySuitePatch = bytecodePatch(
    name = "WARP Edge Trace, Tunnel Deck & Pure OLED Studio",
    description = "Adds a live https://1.1.1.1/cdn-cgi/trace Edge POP/RTT Diagnostics Studio and 1-tap Split-Tunnel, Excluded Apps, DNS Logs, Trusted Wi-Fi, Families & Private DNS Command Deck, paired with Pure Black OLED Canvas, Bedtime Dimmer, 120Hz, Keep Screen Awake, and Double-Back Exit Guard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.EDGE_TRACE_DIAGNOSTICS)
        markWarp1111FeatureApplied(Warp1111FeatureId.OLED_BLACK)
        markWarp1111FeatureApplied(Warp1111FeatureId.BEDTIME_DIMMER)
        markWarp1111FeatureApplied(Warp1111FeatureId.REFRESH_120HZ)
        markWarp1111FeatureApplied(Warp1111FeatureId.KEEP_SCREEN_AWAKE)
        markWarp1111FeatureApplied(Warp1111FeatureId.DOUBLE_BACK_EXIT)
    }
}

// ── 4 / 5 · Side-by-Side Clone Package (default = false) ─────────────────────

private val wpCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side 1.1.1.1 X0R installation.",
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
                    el.setAttribute("android:label", "1.1.1.1 X0R")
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
val wpClonePackagePatch = bytecodePatch(
    name = "WARP Side-by-Side Clone Package",
    description = "Renames the package and authorities so you can install a second independent 1.1.1.1 WARP instance beside the stock app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(wpSettingsHubPatch, wpCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markWarp1111FeatureApplied(Warp1111FeatureId.CLONE_PACKAGE) }
}

// ── 5 / 5 · Custom Launcher Label & Play Store Update Shield (default = false)

private val wpLabelAndShieldManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "1.1.1.1 X0R",
        title = "Custom app name",
        description = "Launcher display name for 1.1.1.1 WARP.",
    )
    execute {
        val label = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "1.1.1.1 X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
            app?.setAttribute("android:label", label)
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val wpLabelAndPlayShieldPatch = bytecodePatch(
    name = "WARP Custom App Label & Update Lock",
    description = "Customizes the home screen display name and locks android:versionCode to 2147483647 so Google Play Store does not overwrite your patched build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(wpSettingsHubPatch, wpLabelAndShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.CUSTOM_APP_NAME)
        markWarp1111FeatureApplied(Warp1111FeatureId.PLAY_STORE_SHIELD)
    }
}

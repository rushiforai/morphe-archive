/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/threads/ThreadsExpansionPatches.kt
// Kotlin / Morphe Patcher / 11 Clean-Room Expansion Patches for Threads 459.0.0.50.69

package app.zaxor.patches.threads

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.threads.shared.ThreadsConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.threads.shared.ThreadsConstants.CATEGORY_PRIVACY
import app.zaxor.patches.threads.shared.ThreadsConstants.CATEGORY_SETUP
import app.zaxor.patches.threads.shared.ThreadsConstants.CATEGORY_UX
import app.zaxor.patches.threads.shared.ThreadsConstants.COMPATIBILITY
import app.zaxor.patches.threads.shared.ThreadsConstants.EXTENSION_FILE
import app.zaxor.patches.threads.shared.ThreadsFeatureId
import app.zaxor.patches.threads.shared.ensureThreadsAdIdHook
import app.zaxor.patches.threads.shared.ensureThreadsRecentSearchHook
import app.zaxor.patches.threads.shared.ensureThreadsResignedIntegrityHook
import app.zaxor.patches.threads.shared.ensureThreadsScreenshotHook
import app.zaxor.patches.threads.shared.ensureThreadsShareChooserHook
import app.zaxor.patches.threads.shared.ensureThreadsSimRegionHook
import app.zaxor.patches.threads.shared.ensureThreadsTigonFilterHook
import app.zaxor.patches.threads.shared.ensureThreadsVideoPlaybackHook
import app.zaxor.patches.threads.shared.markThreadsFeatureApplied
import org.w3c.dom.Element

private val THREADS_STRIPPABLE_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

// ── 9 / 19 · Strip Ad-ID Permission & Advertising Telemetry ──────────────────

private val thStripAdIdManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in THREADS_STRIPPABLE_PERMISSIONS) {
                    toRemove += el
                }
            }
            for (el in toRemove) {
                el.parentNode?.removeChild(el)
            }
        }
    }
}

@Suppress("unused")
val thStripAdIdTelemetryPatch = bytecodePatch(
    name = "Threads Strip Ad-ID & Advertising Telemetry",
    description = "Removes AD_ID and AdServices permissions from AndroidManifest.xml and neutralizes AdvertisingIdClient lookups at runtime.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thCommandHubSuitePatch, thStripAdIdManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureThreadsAdIdHook()
        markThreadsFeatureApplied(ThreadsFeatureId.ZERO_AD_ID)
    }
}

// ── 10 / 19 · Re-Signed Integrity & Notification Guard ───────────────────────

@Suppress("unused")
val thResignedIntegrityGuardPatch = bytecodePatch(
    name = "Threads Re-Signed Integrity & Notification Guard",
    description = "Restores original Meta certificate identity on PackageManager.getPackageInfo lookups so screens, login flows, and notification setup work cleanly on re-signed builds.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(thCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureThreadsResignedIntegrityHook()
        markThreadsFeatureApplied(ThreadsFeatureId.RESIGNED_INTEGRITY_GUARD)
    }
}

// ── 11 / 19 · Anti-Screenshot Detection Shield ───────────────────────────────

@Suppress("unused")
val thAntiScreenshotDetectionPatch = bytecodePatch(
    name = "Threads Anti-Screenshot Detection Shield",
    description = "Neutralizes ScreenshotSkipScreenshotInvoker and Activity.registerScreenCaptureCallback listeners and blocks screenshot telemetry pings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureThreadsScreenshotHook()
        ensureThreadsTigonFilterHook()
        markThreadsFeatureApplied(ThreadsFeatureId.DISABLE_SCREENSHOT_DETECTION)
    }
}

// ── 12 / 19 · Incognito Search History Guard ─────────────────────────────────

@Suppress("unused")
val thIncognitoSearchHistoryPatch = bytecodePatch(
    name = "Threads Incognito Search History Guard",
    description = "Prevents RecentSearchDataSource and Tigon search-history endpoints from saving or syncing your recent searches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureThreadsRecentSearchHook()
        ensureThreadsTigonFilterHook()
        markThreadsFeatureApplied(ThreadsFeatureId.INCOGNITO_SEARCH_HISTORY)
    }
}

// ── 13 / 19 · SIM Region & Carrier Spoofer ───────────────────────────────────

@Suppress("unused")
val thSimRegionSpooferPatch = bytecodePatch(
    name = "Threads SIM Region & Carrier Spoofer",
    description = "Redirects TelephonyManager SIM and network country ISO queries so you can spoof your region live inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureThreadsSimRegionHook()
        markThreadsFeatureApplied(ThreadsFeatureId.SPOOF_SIM_REGION)
    }
}

// ── 14 / 19 · Background Feed Refresh Blocker ────────────────────────────────

@Suppress("unused")
val thBackgroundFeedRefreshBlockerPatch = bytecodePatch(
    name = "Threads Background Feed Refresh Blocker",
    description = "Suppresses automatic timeline refresh requests right after returning from background so you never lose your reading position.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureThreadsTigonFilterHook()
        markThreadsFeatureApplied(ThreadsFeatureId.BLOCK_BG_FEED_REFRESH)
    }
}

// ── 15 / 19 · Video Playback & HD Quality Studio ─────────────────────────────

@Suppress("unused")
val thVideoPlaybackHdQualityPatch = bytecodePatch(
    name = "Threads Video Playback & HD Quality Studio",
    description = "Adds live controls for disabling video autoplay, stopping endless video looping, and forcing maximum CDN image quality.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureThreadsVideoPlaybackHook()
        ensureThreadsTigonFilterHook()
        markThreadsFeatureApplied(ThreadsFeatureId.DISABLE_VIDEO_AUTOPLAY)
        markThreadsFeatureApplied(ThreadsFeatureId.DISABLE_VIDEO_LOOPING)
        markThreadsFeatureApplied(ThreadsFeatureId.MAX_IMAGE_QUALITY)
    }
}

// ── 16 / 19 · Repost Hold Guard & Post Declutter ─────────────────────────────

@Suppress("unused")
val thRepostHoldPostDeclutterPatch = bytecodePatch(
    name = "Threads Repost Hold Guard & Post Declutter",
    description = "Adds Hold-to-Repost confirmation, keyword comment filtering, and granular toggles to hide ghost post bubbles, interest/notification prompts, post buttons, Create Group, and Instagram buttons.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(thCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureThreadsTigonFilterHook()
        markThreadsFeatureApplied(ThreadsFeatureId.HOLD_TO_REPOST)
        markThreadsFeatureApplied(ThreadsFeatureId.HIDE_POST_BUTTONS)
        markThreadsFeatureApplied(ThreadsFeatureId.FILTER_COMMENTS)
        markThreadsFeatureApplied(ThreadsFeatureId.HIDE_GHOST_POST_BUBBLES)
        markThreadsFeatureApplied(ThreadsFeatureId.HIDE_INTEREST_PROMPTS)
        markThreadsFeatureApplied(ThreadsFeatureId.HIDE_NOTIFICATION_PROMPTS)
        markThreadsFeatureApplied(ThreadsFeatureId.HIDE_CREATE_GROUP_BTN)
        markThreadsFeatureApplied(ThreadsFeatureId.HIDE_INSTAGRAM_BTN)
    }
}

// ── 17 / 19 · Share Sheet & Profile Avatar Studio ────────────────────────────

@Suppress("unused")
val thShareSheetAvatarStudioPatch = bytecodePatch(
    name = "Threads Share Sheet & Profile Avatar Studio",
    description = "Strips direct-share targets and tracking params from Intent.createChooser, enables floating pill tab bar styling, and unlocks full-size HD profile picture viewing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureThreadsShareChooserHook()
        markThreadsFeatureApplied(ThreadsFeatureId.FLOATING_TAB_BAR)
        markThreadsFeatureApplied(ThreadsFeatureId.FULL_SIZE_PROFILE_PICS)
        markThreadsFeatureApplied(ThreadsFeatureId.REMOVE_SHARE_TARGETS)
    }
}

// ── 18 / 19 · Trust User CA Certificates (default = false) ───────────────────

private val thTrustUserCertsResourcePatch = resourcePatch {
    execute {
        val nsc = runCatching { get("res/xml/fb_network_security_config.xml") }.getOrNull()
        if (nsc != null && nsc.exists()) {
            document("res/xml/fb_network_security_config.xml").use { doc ->
                val root = doc.documentElement ?: return@use
                val baseConfigs = root.getElementsByTagName("base-config")
                if (baseConfigs.length > 0) {
                    val base = baseConfigs.item(0) as Element
                    val anchors = base.getElementsByTagName("trust-anchors")
                    val anchorEl = if (anchors.length > 0) {
                        anchors.item(0) as Element
                    } else {
                        doc.createElement("trust-anchors").also { base.appendChild(it) }
                    }
                    var hasUser = false
                    val certs = anchorEl.getElementsByTagName("certificates")
                    for (i in 0 until certs.length) {
                        val c = certs.item(i) as? Element ?: continue
                        if (c.getAttribute("src") == "user") hasUser = true
                    }
                    if (!hasUser) {
                        val userCert = doc.createElement("certificates")
                        userCert.setAttribute("src", "user")
                        userCert.setAttribute("overridePins", "true")
                        anchorEl.appendChild(userCert)
                    }
                }
                val pinSets = root.getElementsByTagName("pin-set")
                val toRemove = mutableListOf<Element>()
                for (i in 0 until pinSets.length) {
                    (pinSets.item(i) as? Element)?.let { toRemove += it }
                }
                for (el in toRemove) {
                    el.parentNode?.removeChild(el)
                }
            }
        }
    }
}

@Suppress("unused")
val thTrustUserCertsPatch = bytecodePatch(
    name = "Threads Trust User CA Certificates",
    description = "Updates fb_network_security_config.xml to trust user-installed CA certificates and bypass static pinning for local HTTPS inspection.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(thCommandHubSuitePatch, thTrustUserCertsResourcePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.TRUST_USER_CERTS)
    }
}

// ── 19 / 19 · Custom Typography & Launcher Icon (default = false) ────────────

private val thCustomIconResourcePatch = resourcePatch {
    val iconTintOpt = stringOption(
        key = "launcherIconBgHex",
        default = "#0B0F19",
        title = "Custom launcher icon background hex",
        description = "Hex color for the adaptive launcher icon background (e.g. #0B0F19, #1E1B4B, #000000).",
    )
    execute {
        val hex = iconTintOpt.value?.trim()?.takeIf { it.matches(Regex("^#[0-9A-Fa-f]{6,8}$")) } ?: "#0B0F19"
        val monochrome = runCatching { get("res/drawable-anydpi/ig_launcher_monochrome.xml") }.getOrNull()
        if (monochrome != null && monochrome.exists()) {
            document("res/drawable-anydpi/ig_launcher_monochrome.xml").use { doc ->
                val paths = doc.getElementsByTagName("path")
                if (paths.length > 0) {
                    (paths.item(0) as? Element)?.setAttribute("android:fillColor", hex)
                }
            }
        }
    }
}

@Suppress("unused")
val thCustomTypographyIconPatch = bytecodePatch(
    name = "Threads Custom Typography & Launcher Icon",
    description = "Unlocks live system typography overrides (Serif, Monospace, Sans Condensed) inside k4z3x0r Setting and customizes launcher icon styling.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(thCommandHubSuitePatch, thCustomIconResourcePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.CUSTOM_TYPOGRAPHY)
        markThreadsFeatureApplied(ThreadsFeatureId.CUSTOM_LAUNCHER_ICON)
    }
}

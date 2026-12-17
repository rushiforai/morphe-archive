/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/facebook/FacebookPatches.kt
// Kotlin / Morphe Patcher / 6 Consolidated Full-Featured Clean-Room Patches for Facebook

package app.zaxor.patches.facebook

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_FEED
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_MEDIA_UX
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_PRIVACY
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_SETTINGS
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_SETUP
import app.zaxor.patches.facebook.shared.FacebookConstants.CLONE_PACKAGE_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.EXTENSION_FILE
import app.zaxor.patches.facebook.shared.FacebookConstants.PACKAGE_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.ensureBrowserLiteHook
import app.zaxor.patches.facebook.shared.ensureFacebookAppCreateHook
import app.zaxor.patches.facebook.shared.ensureFacebookBadgeSyncHook
import app.zaxor.patches.facebook.shared.ensureFacebookScreenshotShieldHook
import app.zaxor.patches.facebook.shared.ensureFacebookTelemetryHook
import app.zaxor.patches.facebook.shared.ensureFacebookTigonFilterHook
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import org.w3c.dom.Element

private val facebookSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "Facebook X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-facebook")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

// ── 1 / 6 · Command Hub & Declutter Suite ────────────────────────────────────

@Suppress("unused")
val fbCommandHubSuitePatch = bytecodePatch(
    name = "Facebook Command Hub & Declutter Suite",
    description = "Adds the flush native 'k4z3x0r Setting' entry inside Facebook Settings (floating pill default OFF), launcher shortcut, and live declutter controls to hide promoted cards, upsells, and algorithmic clutter.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_SETTINGS)
    dependsOn(facebookSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureFacebookAppCreateHook()
        ensureFacebookBadgeSyncHook()
        markFacebookFeatureApplied(FacebookFeatureId.SETTINGS_HUB)
        markFacebookFeatureApplied(FacebookFeatureId.SPONSORED_FILTER)
        markFacebookFeatureApplied(FacebookFeatureId.META_AI_PURGE)
        markFacebookFeatureApplied(FacebookFeatureId.PYMK_HIDER)
        markFacebookFeatureApplied(FacebookFeatureId.REELS_STORIES_HIDER)
        markFacebookFeatureApplied(FacebookFeatureId.KEYWORD_FILTER)
        markFacebookFeatureApplied(FacebookFeatureId.BADGE_PROMO_SILENCER)
        markFacebookFeatureApplied(FacebookFeatureId.SUGGESTED_GROUPS_DECLUTTER)
        markFacebookFeatureApplied(FacebookFeatureId.COMMENT_SORT_NEWEST)
        markFacebookFeatureApplied(FacebookFeatureId.SEARCH_SUGGEST_CLEANER)
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_BOOST_SELLER_NAGS)
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_MEMORIES_EVENTS_CARDS)
        markFacebookFeatureApplied(FacebookFeatureId.COMPACT_COMPOSER_BAR)
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_REELS_SPONSORED_OVERLAY)
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_CREATOR_FOLLOW_CARDS)
    }
}

// ── 2 / 6 · Privacy, Telemetry & Ad Shield ───────────────────────────────────

@Suppress("unused")
val fbPrivacyTelemetrySuitePatch = bytecodePatch(
    name = "Facebook Privacy, Telemetry & Ad Shield",
    description = "Hooks native telemetry/ad SDKs and privacy guards, plus live switches in k4z3x0r Setting for link sanitization, anti-phishing, biometric app lock, Recents FLAG_SECURE veil, and flip-to-hide panic shield.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_PRIVACY)
    dependsOn(fbCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureFacebookTelemetryHook()
        ensureFacebookScreenshotShieldHook()
        ensureFacebookTigonFilterHook()
        markFacebookFeatureApplied(FacebookFeatureId.EXTERNAL_BROWSER)
        markFacebookFeatureApplied(FacebookFeatureId.LINK_TRACKING_STRIPPER)
        markFacebookFeatureApplied(FacebookFeatureId.ANTIPHISHING_GUARD)
        markFacebookFeatureApplied(FacebookFeatureId.TELEMETRY_SHIELD)
        markFacebookFeatureApplied(FacebookFeatureId.BIOMETRIC_APP_LOCK)
        markFacebookFeatureApplied(FacebookFeatureId.RECENTS_PRIVACY_VEIL)
        markFacebookFeatureApplied(FacebookFeatureId.FLIP_TO_HIDE_PANIC)
        markFacebookFeatureApplied(FacebookFeatureId.SCREENSHOT_DETECTOR_SHIELD)
        markFacebookFeatureApplied(FacebookFeatureId.STEALTH_TYPING_STORY_SEEN)
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_ACTIVE_ONLINE_BAR)
        markFacebookFeatureApplied(FacebookFeatureId.DOMAIN_PREVIEW_TOAST)
        markFacebookFeatureApplied(FacebookFeatureId.LOW_DATA_CELLULAR_SAVER)
        markFacebookFeatureApplied(FacebookFeatureId.CLIPBOARD_LINK_CLEANER)
        markFacebookFeatureApplied(FacebookFeatureId.COMMENT_PHISHING_LINK_GUARD)
    }
}

// ── 3 / 6 · Media, Browser & Power Tools ─────────────────────────────────────

@Suppress("unused")
val fbMediaPowerToolsSuitePatch = bytecodePatch(
    name = "Facebook Media, Browser & Power Tools",
    description = "Hooks in-app browser/media helpers and unlocks live power-user workflows inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(fbCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureBrowserLiteHook()
        ensureFacebookTigonFilterHook()
        markFacebookFeatureApplied(FacebookFeatureId.VIDEO_AUDIO_GUARD)
        markFacebookFeatureApplied(FacebookFeatureId.DOOMSCROLL_GUARD)
        markFacebookFeatureApplied(FacebookFeatureId.QUICK_TEXT_COPY)
        markFacebookFeatureApplied(FacebookFeatureId.REELS_AUTO_MUTE)
        markFacebookFeatureApplied(FacebookFeatureId.FORCE_HD_PHOTO)
        markFacebookFeatureApplied(FacebookFeatureId.DISABLE_SWIPE_CAMERA_REELS)
        markFacebookFeatureApplied(FacebookFeatureId.DISABLE_FULLSCREEN_WATCH_JUMP)
        markFacebookFeatureApplied(FacebookFeatureId.DISABLE_INAPP_NOTIFY_SOUND)
        markFacebookFeatureApplied(FacebookFeatureId.DISABLE_LIVE_SCROLL_AUDIO)
        markFacebookFeatureApplied(FacebookFeatureId.DISABLE_SEARCH_VIDEO_AUTOPLAY)
    }
}

// ── 4 / 6 · OLED Display & Hardware Studio ───────────────────────────────────

@Suppress("unused")
val fbOledHardwareStudioPatch = bytecodePatch(
    name = "Facebook OLED Display & Hardware Studio",
    description = "Enables live OLED Pure Black Canvas, Bedtime Warm Dimmer, 120Hz High Refresh Rate, Keep Screen Awake, and ergonomics controls inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(fbCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.OLED_BLACK)
        markFacebookFeatureApplied(FacebookFeatureId.BEDTIME_DIMMER)
        markFacebookFeatureApplied(FacebookFeatureId.REFRESH_120HZ)
        markFacebookFeatureApplied(FacebookFeatureId.KEEP_SCREEN_AWAKE)
        markFacebookFeatureApplied(FacebookFeatureId.DOUBLE_BACK_EXIT)
        markFacebookFeatureApplied(FacebookFeatureId.AUTO_REFRESH_GUARD)
    }
}

// ── 5 / 6 · Side-by-Side Clone Package (default = false) ─────────────────────

private val fbCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_FACEBOOK,
        title = "Clone package name",
        description = "Package name for side-by-side Facebook X0R installation.",
    )
    execute {
        val targetPkg = clonePkgOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: CLONE_PACKAGE_FACEBOOK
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
                    el.setAttribute("android:label", "Facebook X0R")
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
                            s.contains(PACKAGE_FACEBOOK) -> s.replace(PACKAGE_FACEBOOK, targetPkg)
                            s.isNotEmpty() -> "$targetPkg.auth.$s"
                            else -> s
                        }
                    }
                    el.setAttribute("android:authorities", rewritten)
                }
                if (el.tagName == "permission" || el.tagName == "uses-permission") {
                    val perm = el.getAttribute("android:name")
                    if (perm.startsWith("$PACKAGE_FACEBOOK.")) {
                        el.setAttribute("android:name", perm.replaceFirst(PACKAGE_FACEBOOK, targetPkg))
                    }
                }
            }
            for (el in toRemove) el.parentNode?.removeChild(el)
        }
    }
}

@Suppress("unused")
val fbClonePackageSuitePatch = bytecodePatch(
    name = "Facebook Side-by-Side Clone Package",
    description = "Renames the package and authorities so you can install a second independent Facebook instance beside the stock app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_SETUP)
    dependsOn(fbCommandHubSuitePatch, fbCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.CLONE_PACKAGE)
    }
}

// ── 6 / 6 · Custom App Label & Update Lock (default = false) ─────────────────

private val fbLabelAndShieldManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Facebook X0R",
        title = "Custom app name",
        description = "Home screen display name for Facebook.",
    )
    execute {
        val appLabel = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Facebook X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
            app?.setAttribute("android:label", appLabel)
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val fbCustomLabelUpdateLockPatch = bytecodePatch(
    name = "Facebook Custom App Label & Update Lock",
    description = "Customizes the home screen display name and locks android:versionCode to 2147483647 so Google Play Store does not overwrite your patched build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_SETUP)
    dependsOn(fbCommandHubSuitePatch, fbLabelAndShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.CUSTOM_APP_NAME)
        markFacebookFeatureApplied(FacebookFeatureId.PLAY_STORE_SHIELD)
    }
}

// ── 7 / 10 · Meta Family Coexistence (default = false) ───────────────────────

private val SHARED_META_PERMISSION_PREFIXES = listOf(
    "com.facebook.permission.prod.",
    "com.facebook.receiver.permission.",
    "com.facebook.katana.provider.ACCESS",
    "com.facebook.katana.permission.CROSS_PROCESS_BROADCAST_MANAGER",
    "com.facebook.pages.app.permission.",
    "com.facebook.services.permission.",
)

private fun shouldRewriteSharedMetaPermission(perm: String): Boolean =
    perm.isNotEmpty() && !perm.endsWith(".kazexor.fb") &&
        SHARED_META_PERMISSION_PREFIXES.any { perm == it || perm.startsWith(it) }

private val fbMetaCoexistenceManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val allNodes = doc.getElementsByTagName("*")
            val permAttrs = listOf("android:permission", "android:readPermission", "android:writePermission")
            for (i in 0 until allNodes.length) {
                val el = allNodes.item(i) as? Element ?: continue
                if (el.tagName == "permission" || el.tagName == "uses-permission" || el.tagName == "uses-permission-sdk-23") {
                    val perm = el.getAttribute("android:name")
                    if (shouldRewriteSharedMetaPermission(perm)) {
                        el.setAttribute("android:name", "$perm.kazexor.fb")
                    }
                }
                for (attr in permAttrs) {
                    val boundPerm = el.getAttribute(attr)
                    if (shouldRewriteSharedMetaPermission(boundPerm)) {
                        el.setAttribute(attr, "$boundPerm.kazexor.fb")
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val fbMetaFamilyCoexistencePatch = bytecodePatch(
    name = "Facebook Meta Family Coexistence",
    description = "Namespaces shared Meta signature permissions (FB_APP_COMMUNICATION and receiver.permission.ACCESS) so re-signed Facebook installs beside Meta Business Suite, Messenger, Instagram, Threads, and Facebook Lite without changing package name.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_SETUP)
    dependsOn(fbCommandHubSuitePatch, fbMetaCoexistenceManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.META_FAMILY_COEXISTENCE)
    }
}

// ── 8 / 10 · Vivo & OEM Launcher Badge Sync (Fixes Issue #248) ───────────────

@Suppress("unused")
val fbVivoLauncherBadgeSyncPatch = bytecodePatch(
    name = "Facebook Vivo & OEM Launcher Badge Sync",
    description = "Synchronizes and clears stale Vivo OriginOS, iQOO, and OEM launcher icon notification counts without dismissing active Android status-bar notifications.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_FEED)
    dependsOn(fbCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureFacebookBadgeSyncHook()
        markFacebookFeatureApplied(FacebookFeatureId.VIVO_LAUNCHER_BADGE_SYNC)
    }
}

// ── 9 / 10 · Tigon Network & HD Media Vault ──────────────────────────────────

@Suppress("unused")
val fbTigonMediaVaultPatch = bytecodePatch(
    name = "Facebook Tigon Network & HD Media Vault",
    description = "Hooks TigonRequestBuilder to capture progressive HD video, Reels, Story, and full-resolution photo streams for one-tap gallery downloads inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(fbCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureFacebookTigonFilterHook()
        markFacebookFeatureApplied(FacebookFeatureId.HD_MEDIA_REELS_SAVER)
    }
}

// ── 10 / 10 · Built-In Icon & Native Labs Studio ─────────────────────────────

@Suppress("unused")
val fbLiveIconAndNativeLabsPatch = bytecodePatch(
    name = "Facebook Built-In Icon & Native Labs Studio",
    description = "Unlocks live switching across Facebook's 10 built-in LoginActivity launcher icon themes, Force SDR anti-HDR eye protection, and one-tap dormant MobileConfig & Tab Customization labs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(fbCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.LIVE_ICON_NATIVE_LABS)
    }
}

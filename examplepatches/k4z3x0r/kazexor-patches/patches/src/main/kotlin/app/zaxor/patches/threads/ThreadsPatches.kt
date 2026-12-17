/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/threads/ThreadsPatches.kt
// Kotlin / Morphe Patcher / 6 Consolidated Full-Featured Clean-Room Patches for Threads

package app.zaxor.patches.threads

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.threads.shared.ThreadsConstants.CATEGORY_PRIVACY
import app.zaxor.patches.threads.shared.ThreadsConstants.CATEGORY_SETTINGS
import app.zaxor.patches.threads.shared.ThreadsConstants.CATEGORY_SETUP
import app.zaxor.patches.threads.shared.ThreadsConstants.CATEGORY_UX
import app.zaxor.patches.threads.shared.ThreadsConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.threads.shared.ThreadsConstants.COMPATIBILITY
import app.zaxor.patches.threads.shared.ThreadsConstants.EXTENSION_FILE
import app.zaxor.patches.threads.shared.ThreadsConstants.PACKAGE_NAME
import app.zaxor.patches.threads.shared.ThreadsConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.threads.shared.ThreadsFeatureId
import app.zaxor.patches.threads.shared.ensureThreadsAppCreateHook
import app.zaxor.patches.threads.shared.ensureThreadsBrowserHook
import app.zaxor.patches.threads.shared.ensureThreadsCrossAppPromoHook
import app.zaxor.patches.threads.shared.ensureThreadsLocationPrivacyHook
import app.zaxor.patches.threads.shared.ensureThreadsTelemetryHook
import app.zaxor.patches.threads.shared.ensureThreadsTigonFilterHook
import app.zaxor.patches.threads.shared.markThreadsFeatureApplied
import org.w3c.dom.Element

private val thSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "Threads X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-threads")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

// ── 1 / 6 · Command Hub & Declutter Suite ────────────────────────────────────

@Suppress("unused")
val thCommandHubSuitePatch = bytecodePatch(
    name = "Threads Command Hub & Declutter Suite",
    description = "Adds the flush native 'k4z3x0r Setting' entry inside Threads Settings (floating pill default OFF), launcher shortcut, and live declutter controls to hide promoted cards, upsells, and algorithmic clutter.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(thSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureThreadsAppCreateHook()
        markThreadsFeatureApplied(ThreadsFeatureId.SETTINGS_HUB)
        markThreadsFeatureApplied(ThreadsFeatureId.META_AI_DECLUTTER)
        markThreadsFeatureApplied(ThreadsFeatureId.CROSS_APP_PROMO_HIDER)
        markThreadsFeatureApplied(ThreadsFeatureId.SUGGESTED_FEED_FILTER)
        markThreadsFeatureApplied(ThreadsFeatureId.SPOILER_MUTE_SHIELD)
        markThreadsFeatureApplied(ThreadsFeatureId.REPOST_SPAM_DECLUTTER)
        markThreadsFeatureApplied(ThreadsFeatureId.SIMILAR_ACCOUNTS_HIDER)
        markThreadsFeatureApplied(ThreadsFeatureId.HIDE_VANITY_COUNTERS)
        markThreadsFeatureApplied(ThreadsFeatureId.HIDE_FEDIVERSE_BANNERS)
        markThreadsFeatureApplied(ThreadsFeatureId.HIDE_THREAD_STARTER_PROMPTS)
        markThreadsFeatureApplied(ThreadsFeatureId.QUIET_QUOTE_NOTIFICATIONS)
        markThreadsFeatureApplied(ThreadsFeatureId.HIDE_RECOMMENDED_REPLIES)
        markThreadsFeatureApplied(ThreadsFeatureId.HIDE_IG_CROSSPOST_PROMPT)
    }
}

// ── 2 / 6 · Privacy, Telemetry & Ad Shield ───────────────────────────────────

@Suppress("unused")
val thPrivacyTelemetrySuitePatch = bytecodePatch(
    name = "Threads Privacy, Telemetry & Ad Shield",
    description = "Hooks native telemetry/ad SDKs and privacy guards, plus live switches in k4z3x0r Setting for link sanitization, anti-phishing, biometric app lock, Recents FLAG_SECURE veil, and flip-to-hide panic shield.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureThreadsCrossAppPromoHook()
        ensureThreadsBrowserHook()
        ensureThreadsTelemetryHook()
        ensureThreadsTigonFilterHook()
        markThreadsFeatureApplied(ThreadsFeatureId.EXTERNAL_BROWSER)
        markThreadsFeatureApplied(ThreadsFeatureId.LINK_SANITIZER)
        markThreadsFeatureApplied(ThreadsFeatureId.ANTIPHISHING_GUARD)
        markThreadsFeatureApplied(ThreadsFeatureId.TELEMETRY_SHIELD)
        markThreadsFeatureApplied(ThreadsFeatureId.BIOMETRIC_APP_LOCK)
        markThreadsFeatureApplied(ThreadsFeatureId.RECENTS_PRIVACY_VEIL)
        markThreadsFeatureApplied(ThreadsFeatureId.FLIP_TO_HIDE_PANIC)
        markThreadsFeatureApplied(ThreadsFeatureId.LINK_SHIM_UNWRAPPER)
        markThreadsFeatureApplied(ThreadsFeatureId.CLEAN_XMT_SHARE_URL)
        markThreadsFeatureApplied(ThreadsFeatureId.DISABLE_IG_APP_REDIRECT)
        markThreadsFeatureApplied(ThreadsFeatureId.CLEAN_PROFILE_BIO_LINKS)
    }
}

// ── 3 / 6 · Media, Browser & Power Tools ─────────────────────────────────────

@Suppress("unused")
val thMediaPowerToolsSuitePatch = bytecodePatch(
    name = "Threads Media, Browser & Power Tools",
    description = "Hooks in-app browser/media helpers and unlocks live power-user workflows inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureThreadsBrowserHook()
        ensureThreadsTigonFilterHook()
        markThreadsFeatureApplied(ThreadsFeatureId.THREAD_UNROLL_COPY)
        markThreadsFeatureApplied(ThreadsFeatureId.MEDIA_CAROUSEL_VOICE_SAVER)
        markThreadsFeatureApplied(ThreadsFeatureId.DISABLE_PROFILE_SWIPE)
        markThreadsFeatureApplied(ThreadsFeatureId.DISABLE_SWIPE_TO_SEARCH)
        markThreadsFeatureApplied(ThreadsFeatureId.EXACT_TIMESTAMP_CLARITY)
        markThreadsFeatureApplied(ThreadsFeatureId.DISABLE_AUTOPLAY_CLIPS)
        markThreadsFeatureApplied(ThreadsFeatureId.DISABLE_DOUBLETAP_LIKE)
    }
}

// ── 4 / 6 · OLED Display & Hardware Studio ───────────────────────────────────

@Suppress("unused")
val thOledHardwareStudioPatch = bytecodePatch(
    name = "Threads OLED Display & Hardware Studio",
    description = "Enables live OLED Pure Black Canvas, Bedtime Warm Dimmer, 120Hz High Refresh Rate, Keep Screen Awake, and ergonomics controls inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.OLED_BLACK)
        markThreadsFeatureApplied(ThreadsFeatureId.BEDTIME_DIMMER)
        markThreadsFeatureApplied(ThreadsFeatureId.REFRESH_120HZ)
        markThreadsFeatureApplied(ThreadsFeatureId.KEEP_SCREEN_AWAKE)
        markThreadsFeatureApplied(ThreadsFeatureId.DOUBLE_BACK_EXIT)
        markThreadsFeatureApplied(ThreadsFeatureId.DISABLE_TAB_RETAP_REFRESH)
    }
}

// ── 5 / 6 · Side-by-Side Clone Package (default = false) ─────────────────────

private val thCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side Threads X0R installation.",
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
                    el.setAttribute("android:label", "Threads X0R")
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
val thClonePackageSuitePatch = bytecodePatch(
    name = "Threads Side-by-Side Clone Package",
    description = "Renames the package and authorities so you can install a second independent Threads instance beside the stock app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(thCommandHubSuitePatch, thCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.CLONE_PACKAGE)
    }
}

// ── 6 / 6 · Custom App Label & Update Lock (default = false) ─────────────────

private val thLabelAndShieldManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Threads X0R",
        title = "Custom app name",
        description = "Home screen display name for Threads.",
    )
    val versionCodeOpt = stringOption(
        key = "versionCode",
        default = "2147483647",
        title = "Custom version code",
        description = "Numeric android:versionCode written to AndroidManifest.xml.",
    )
    execute {
        val appLabel = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Threads X0R"
        val verCode = versionCodeOpt.value?.trim()?.filter { it.isDigit() }.takeUnless { it.isNullOrEmpty() } ?: "2147483647"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
            app?.setAttribute("android:label", appLabel)
            doc.documentElement.setAttribute("android:versionCode", verCode)
        }
    }
}

@Suppress("unused")
val thCustomLabelUpdateLockPatch = bytecodePatch(
    name = "Threads Custom App Label & Update Lock",
    description = "Customizes the home screen display name and locks android:versionCode to 2147483647 so Google Play Store does not overwrite your patched build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(thCommandHubSuitePatch, thLabelAndShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.CUSTOM_APP_NAME)
        markThreadsFeatureApplied(ThreadsFeatureId.PLAY_STORE_SHIELD)
    }
}

// ── 7 / 8 · Precise Location & Clipboard Privacy Guard ───────────────────────

@Suppress("unused")
val thLocationAndClipboardGuardPatch = bytecodePatch(
    name = "Threads Precise Location & Clipboard Privacy Guard",
    description = "Hooks LocationPluginImpl to block background precise GPS reads and automatically strips xmt, igshid, and fbclid trackers from copied Threads URLs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureThreadsLocationPrivacyHook()
        ensureThreadsTelemetryHook()
        markThreadsFeatureApplied(ThreadsFeatureId.DISABLE_PRECISE_LOCATION)
        markThreadsFeatureApplied(ThreadsFeatureId.INCOGNITO_CLIPBOARD)
    }
}

// ── 8 / 8 · EXIF Scrubber & High-Res Media Vault ─────────────────────────────

@Suppress("unused")
val thExifScrubberMediaVaultPatch = bytecodePatch(
    name = "Threads EXIF Scrubber & High-Res Media Vault",
    description = "Adds lossless JPEG APP1 EXIF/GPS metadata scrubbing before sharing photos and captures original Tigon photo, video, carousel, and voice streams for one-tap saving.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureThreadsTigonFilterHook()
        markThreadsFeatureApplied(ThreadsFeatureId.EXIF_METADATA_SCRUBBER)
    }
}

/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/reddit/RedditPatches.kt
// Kotlin / Morphe Patcher / 6 Consolidated Full-Featured Clean-Room Patches for Reddit

package app.zaxor.patches.reddit

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_PRIVACY
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_SETTINGS
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_SETUP
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_UX
import app.zaxor.patches.reddit.shared.RedditConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.reddit.shared.RedditConstants.COMPATIBILITY
import app.zaxor.patches.reddit.shared.RedditConstants.EXTENSION_FILE
import app.zaxor.patches.reddit.shared.RedditConstants.PACKAGE_NAME
import app.zaxor.patches.reddit.shared.RedditConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.reddit.shared.RedditFeatureId
import app.zaxor.patches.reddit.shared.ensureRedditAppCreateHook
import app.zaxor.patches.reddit.shared.ensureRedditBrowserHook
import app.zaxor.patches.reddit.shared.ensureRedditSdkTelemetryAndAdShieldHook
import app.zaxor.patches.reddit.shared.markRedditFeatureApplied
import org.w3c.dom.Element

private val rdSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "Reddit X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-reddit")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

// ── 1 / 6 · Command Hub & Declutter Suite ────────────────────────────────────

@Suppress("unused")
val rdCommandHubSuitePatch = bytecodePatch(
    name = "Reddit Command Hub & Declutter Suite",
    description = "Adds the flush native 'k4z3x0r Setting' entry inside Reddit Settings (floating pill default OFF), launcher shortcut, and live declutter controls to hide promoted cards, upsells, and algorithmic clutter.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(rdSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureRedditAppCreateHook()
        markRedditFeatureApplied(RedditFeatureId.SETTINGS_HUB)
        markRedditFeatureApplied(RedditFeatureId.PROMOTED_FILTER)
        markRedditFeatureApplied(RedditFeatureId.AUTOMOD_COLLAPSER)
        markRedditFeatureApplied(RedditFeatureId.RECOMMENDED_AI_HIDER)
        markRedditFeatureApplied(RedditFeatureId.SPOILER_KEYWORD_SHIELD)
        markRedditFeatureApplied(RedditFeatureId.HIDE_NFT_AVATAR_FRAMES)
        markRedditFeatureApplied(RedditFeatureId.JOIN_COMMUNITY_NAG_HIDER)
        markRedditFeatureApplied(RedditFeatureId.HIDE_AWARDS_GOLD_BUTTONS)
        markRedditFeatureApplied(RedditFeatureId.HIDE_TRENDING_SEARCH_BANNER)
        markRedditFeatureApplied(RedditFeatureId.HIDE_RELATED_POSTS_FOOTER)
        markRedditFeatureApplied(RedditFeatureId.QUIET_GIF_STICKER_REPLIES)
    }
}

// ── 2 / 6 · Privacy, Telemetry & Ad Shield ───────────────────────────────────

@Suppress("unused")
val rdPrivacyTelemetrySuitePatch = bytecodePatch(
    name = "Reddit Privacy, Telemetry & Ad Shield",
    description = "Hooks native telemetry/ad SDKs and privacy guards, plus live switches in k4z3x0r Setting for link sanitization, anti-phishing, biometric app lock, Recents FLAG_SECURE veil, and flip-to-hide panic shield.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureRedditSdkTelemetryAndAdShieldHook()
        markRedditFeatureApplied(RedditFeatureId.EXTERNAL_BROWSER)
        markRedditFeatureApplied(RedditFeatureId.LINK_SANITIZER)
        markRedditFeatureApplied(RedditFeatureId.ANTIPHISHING_GUARD)
        markRedditFeatureApplied(RedditFeatureId.TELEMETRY_SHIELD)
        markRedditFeatureApplied(RedditFeatureId.BIOMETRIC_APP_LOCK)
        markRedditFeatureApplied(RedditFeatureId.RECENTS_PRIVACY_VEIL)
        markRedditFeatureApplied(RedditFeatureId.FLIP_TO_HIDE_PANIC)
        markRedditFeatureApplied(RedditFeatureId.ANONYMOUS_BROWSING_TOGGLE)
        markRedditFeatureApplied(RedditFeatureId.CLEAN_SHARE_URL_SANITIZER)
        markRedditFeatureApplied(RedditFeatureId.HIDE_RECENTLY_VISITED_SIDEBAR)
    }
}

// ── 3 / 6 · Media, Browser & Power Tools ─────────────────────────────────────

@Suppress("unused")
val rdMediaPowerToolsSuitePatch = bytecodePatch(
    name = "Reddit Media, Browser & Power Tools",
    description = "Hooks in-app browser/media helpers and unlocks live power-user workflows inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureRedditBrowserHook()
        markRedditFeatureApplied(RedditFeatureId.IMAGE_WATERMARK_REMOVER)
        markRedditFeatureApplied(RedditFeatureId.SHAKE_REPORT_SILENCER)
        markRedditFeatureApplied(RedditFeatureId.MEDIA_AUDIO_DOWNLOADER)
        markRedditFeatureApplied(RedditFeatureId.AUTO_EXPAND_JUMP_PARENT)
        markRedditFeatureApplied(RedditFeatureId.DISABLE_VIDEO_AUTONEXT)
        markRedditFeatureApplied(RedditFeatureId.SCROLL_TOP_DOUBLETAP)
        markRedditFeatureApplied(RedditFeatureId.LONGFORM_READING_COMFORT)
        markRedditFeatureApplied(RedditFeatureId.CELLULAR_GIF_VIDEO_MUTE)
    }
}

// ── 4 / 6 · OLED Display & Hardware Studio ───────────────────────────────────

@Suppress("unused")
val rdOledHardwareStudioPatch = bytecodePatch(
    name = "Reddit OLED Display & Hardware Studio",
    description = "Enables live OLED Pure Black Canvas, Bedtime Warm Dimmer, 120Hz High Refresh Rate, Keep Screen Awake, and ergonomics controls inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.OLED_BLACK)
        markRedditFeatureApplied(RedditFeatureId.BEDTIME_DIMMER)
        markRedditFeatureApplied(RedditFeatureId.REFRESH_120HZ)
        markRedditFeatureApplied(RedditFeatureId.KEEP_SCREEN_AWAKE)
        markRedditFeatureApplied(RedditFeatureId.DOUBLE_BACK_EXIT)
        markRedditFeatureApplied(RedditFeatureId.COMPACT_MONOSPACE_READER)
        markRedditFeatureApplied(RedditFeatureId.HIGH_CONTRAST_LINKS_QUOTES)
        markRedditFeatureApplied(RedditFeatureId.DISABLE_VOTE_HAPTICS)
        markRedditFeatureApplied(RedditFeatureId.DISABLE_MIDSCROLL_REFRESH)
    }
}

// ── 5 / 6 · Side-by-Side Clone Package (default = false) ─────────────────────

private val rdCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side Reddit X0R installation.",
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
                    el.setAttribute("android:label", "Reddit X0R")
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
val rdClonePackageSuitePatch = bytecodePatch(
    name = "Reddit Side-by-Side Clone Package",
    description = "Renames the package and authorities so you can install a second independent Reddit instance beside the stock app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(rdCommandHubSuitePatch, rdCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.CLONE_PACKAGE)
    }
}

// ── 6 / 6 · Custom App Label & Update Lock (default = false) ─────────────────

private val rdLabelAndShieldManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Reddit X0R",
        title = "Custom app name",
        description = "Home screen display name for Reddit.",
    )
    execute {
        val appLabel = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Reddit X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
            app?.setAttribute("android:label", appLabel)
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val rdCustomLabelUpdateLockPatch = bytecodePatch(
    name = "Reddit Custom App Label & Update Lock",
    description = "Customizes the home screen display name and locks android:versionCode to 2147483647 so Google Play Store does not overwrite your patched build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(rdCommandHubSuitePatch, rdLabelAndShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.CUSTOM_APP_NAME)
        markRedditFeatureApplied(RedditFeatureId.PLAY_STORE_SHIELD)
    }
}

/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/soundcloud/SoundCloudPatches.kt
// Kotlin / Morphe Patcher / 6 Consolidated Full-Featured Clean-Room Patches for SoundCloud

package app.zaxor.patches.soundcloud

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PRIVACY
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SETTINGS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SETUP
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_UX
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.EXTENSION_FILE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.PACKAGE_NAME
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudAdActivityHook
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudAppCreateHook
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudSdkTelemetryAndAdShieldHook
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudUpsellBannerHook
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import org.w3c.dom.Element

private val scSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "SoundCloud X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-soundcloud")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

// ── 1 / 6 · Command Hub & Declutter Suite ────────────────────────────────────

@Suppress("unused")
val scCommandHubSuitePatch = bytecodePatch(
    name = "SoundCloud Command Hub & Declutter Suite",
    description = "Adds the flush native 'k4z3x0r Setting' entry inside SoundCloud Settings (floating pill default OFF), launcher shortcut, and live declutter controls to hide promoted cards, upsells, and algorithmic clutter.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(scSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureSoundCloudAppCreateHook()
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SETTINGS_HUB)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.AD_INTERSTITIAL_BLOCKER)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.GO_UPSELL_BLOCKER)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.STREAM_REPOST_DECLUTTER)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.AUTO_SKIP_SHORT_PREVIEWS)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_FAN_SUPPORT_PROMOS)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.DUPLICATE_REPOST_DEDUP)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_MERCH_TICKET_LINKS)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_WHO_TO_FOLLOW_HOME)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_QUEUE_UPSELL_BANNER)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_RELATED_UPSELL_ROWS)
    }
}

// ── 2 / 6 · Privacy, Telemetry & Ad Shield ───────────────────────────────────

@Suppress("unused")
val scPrivacyTelemetrySuitePatch = bytecodePatch(
    name = "SoundCloud Privacy, Telemetry & Ad Shield",
    description = "Hooks native telemetry/ad SDKs and privacy guards, plus live switches in k4z3x0r Setting for link sanitization, anti-phishing, biometric app lock, Recents FLAG_SECURE veil, and flip-to-hide panic shield.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(scCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureSoundCloudAdActivityHook()
        ensureSoundCloudUpsellBannerHook()
        ensureSoundCloudSdkTelemetryAndAdShieldHook()
        markSoundCloudFeatureApplied(SoundCloudFeatureId.LINK_SANITIZER)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.ANTIPHISHING_GUARD)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.TELEMETRY_SHIELD)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.BIOMETRIC_APP_LOCK)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.RECENTS_PRIVACY_VEIL)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.FLIP_TO_HIDE_PANIC)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.MOBILE_DATA_CACHE_GUARD)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.CLEAN_TRACK_SHARE_URL)
    }
}

// ── 3 / 6 · Media, Browser & Power Tools ─────────────────────────────────────

@Suppress("unused")
val scMediaPowerToolsSuitePatch = bytecodePatch(
    name = "SoundCloud Media, Browser & Power Tools",
    description = "Hooks in-app browser/media helpers and unlocks live power-user workflows inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {

        markSoundCloudFeatureApplied(SoundCloudFeatureId.WAVEFORM_COMMENT_HIDER)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SLEEP_FADEOUT_TIMER)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.AUDIO_VOLUME_CEILING)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.COVER_ART_METADATA_SAVER)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.DISABLE_STATION_AUTOPLAY)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.DISABLE_CANVAS_VIDEO_LOOPS)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HEADPHONE_DISCONNECT_GUARD)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.BLUETOOTH_CAR_VOLUME_GUARD)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.QUEUE_END_SLEEP_STOP)
    }
}

// ── 4 / 6 · OLED Display & Hardware Studio ───────────────────────────────────

@Suppress("unused")
val scOledHardwareStudioPatch = bytecodePatch(
    name = "SoundCloud OLED Display & Hardware Studio",
    description = "Enables live OLED Pure Black Canvas, Bedtime Warm Dimmer, 120Hz High Refresh Rate, Keep Screen Awake, and ergonomics controls inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.OLED_BLACK)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.BEDTIME_DIMMER)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.REFRESH_120HZ)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.KEEP_SCREEN_AWAKE)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.DOUBLE_BACK_EXIT)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.BASS_NIGHT_NORMALIZER)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.COMPACT_OLED_MINIPLAYER)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.LOW_BRIGHTNESS_OLED_PLAYER)
    }
}

// ── 5 / 6 · Side-by-Side Clone Package (default = false) ─────────────────────

private val scCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side SoundCloud X0R installation.",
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
                    el.setAttribute("android:label", "SoundCloud X0R")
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
val scClonePackageSuitePatch = bytecodePatch(
    name = "SoundCloud Side-by-Side Clone Package",
    description = "Renames the package and authorities so you can install a second independent SoundCloud instance beside the stock app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(scCommandHubSuitePatch, scCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.CLONE_PACKAGE)
    }
}

// ── 6 / 6 · Custom App Label & Update Lock (default = false) ─────────────────

private val scLabelAndShieldManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "SoundCloud X0R",
        title = "Custom app name",
        description = "Home screen display name for SoundCloud.",
    )
    execute {
        val appLabel = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "SoundCloud X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
            app?.setAttribute("android:label", appLabel)
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val scCustomLabelUpdateLockPatch = bytecodePatch(
    name = "SoundCloud Custom App Label & Update Lock",
    description = "Customizes the home screen display name and locks android:versionCode to 2147483647 so Google Play Store does not overwrite your patched build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(scCommandHubSuitePatch, scLabelAndShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.CUSTOM_APP_NAME)
        markSoundCloudFeatureApplied(SoundCloudFeatureId.PLAY_STORE_SHIELD)
    }
}

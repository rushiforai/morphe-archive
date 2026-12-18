/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/duolingo/DuolingoPatches.kt
// Kotlin / Morphe Patcher / 6 Consolidated Full-Featured Clean-Room Patches for Duolingo

package app.zaxor.patches.duolingo

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CATEGORY_PRIVACY
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CATEGORY_SETTINGS
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CATEGORY_SETUP
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CATEGORY_UX
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.duolingo.shared.DuolingoConstants.COMPATIBILITY
import app.zaxor.patches.duolingo.shared.DuolingoConstants.EXTENSION_FILE
import app.zaxor.patches.duolingo.shared.DuolingoConstants.PACKAGE_NAME
import app.zaxor.patches.duolingo.shared.DuolingoConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.duolingo.shared.DuolingoFeatureId
import app.zaxor.patches.duolingo.shared.ensureDuolingoAdActivityHook
import app.zaxor.patches.duolingo.shared.ensureDuolingoAppCreateHook
import app.zaxor.patches.duolingo.shared.ensureDuolingoHiddenFeatureSwitchesHook
import app.zaxor.patches.duolingo.shared.ensureDuolingoLeagueAndVideoCallHook
import app.zaxor.patches.duolingo.shared.ensureDuolingoLearnerErgonomicsHook
import app.zaxor.patches.duolingo.shared.ensureDuolingoLoginIntegrityHook
import app.zaxor.patches.duolingo.shared.ensureDuolingoProgressBarHook
import app.zaxor.patches.duolingo.shared.ensureDuolingoRampUpAndSessionEndHook
import app.zaxor.patches.duolingo.shared.ensureDuolingoSdkTelemetryAndAdShieldHook
import app.zaxor.patches.duolingo.shared.ensureDuolingoStaticIconAndScreenshotShieldHook
import app.zaxor.patches.duolingo.shared.ensureDuolingoSuperMaxUnlockHook
import app.zaxor.patches.duolingo.shared.markDuolingoFeatureApplied
import org.w3c.dom.Element

private val dlSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "Duolingo X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-duolingo")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

// ── 1 / 6 · Command Hub & Declutter Suite ────────────────────────────────────

@Suppress("unused")
val dlCommandHubSuitePatch = bytecodePatch(
    name = "Duolingo Command Hub & Declutter Suite",
    description = "Adds the flush native 'k4z3x0r Setting' entry inside Duolingo Settings (floating pill default OFF), launcher shortcut, and live declutter controls to hide promoted cards, upsells, and algorithmic clutter.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(dlSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureDuolingoAppCreateHook()
        markDuolingoFeatureApplied(DuolingoFeatureId.SETTINGS_HUB)
        markDuolingoFeatureApplied(DuolingoFeatureId.PANGLE_AD_BLOCKER)
        markDuolingoFeatureApplied(DuolingoFeatureId.FOCUS_ZEN_STUDY_MODE)
        markDuolingoFeatureApplied(DuolingoFeatureId.POST_LESSON_NAG_HIDER)
        markDuolingoFeatureApplied(DuolingoFeatureId.HIDE_STREAK_GEMS_SHOP)
        markDuolingoFeatureApplied(DuolingoFeatureId.SKIP_MISTAKES_UPSELL)
        markDuolingoFeatureApplied(DuolingoFeatureId.DAILY_GOAL_QUIET_MODE)
        markDuolingoFeatureApplied(DuolingoFeatureId.HIDE_XP_CHEST_POPUPS)
        markDuolingoFeatureApplied(DuolingoFeatureId.HIDE_STREAK_WAGER_CARDS)
        markDuolingoFeatureApplied(DuolingoFeatureId.HIDE_FEED_QUEST_TABS)
        markDuolingoFeatureApplied(DuolingoFeatureId.HIDE_FAMILY_PLAN_BANNERS)
    }
}

// ── 2 / 6 · Privacy, Telemetry & Ad Shield ───────────────────────────────────

@Suppress("unused")
val dlPrivacyTelemetrySuitePatch = bytecodePatch(
    name = "Duolingo Privacy, Telemetry & Ad Shield",
    description = "Hooks native telemetry/ad SDKs and privacy guards, plus live switches in k4z3x0r Setting for link sanitization, anti-phishing, biometric app lock, Recents FLAG_SECURE veil, flip-to-hide panic shield, and Play Integrity login guard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(dlCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureDuolingoAdActivityHook()
        ensureDuolingoSdkTelemetryAndAdShieldHook()
        ensureDuolingoLoginIntegrityHook()
        markDuolingoFeatureApplied(DuolingoFeatureId.LINK_SANITIZER)
        markDuolingoFeatureApplied(DuolingoFeatureId.ANTIPHISHING_GUARD)
        markDuolingoFeatureApplied(DuolingoFeatureId.TELEMETRY_SHIELD)
        markDuolingoFeatureApplied(DuolingoFeatureId.BIOMETRIC_APP_LOCK)
        markDuolingoFeatureApplied(DuolingoFeatureId.RECENTS_PRIVACY_VEIL)
        markDuolingoFeatureApplied(DuolingoFeatureId.FLIP_TO_HIDE_PANIC)
        markDuolingoFeatureApplied(DuolingoFeatureId.ADJUST_TELEMETRY_BLOCKER)
        markDuolingoFeatureApplied(DuolingoFeatureId.DISABLE_LOGIN_INTEGRITY)
    }
}

// ── 3 / 6 · Media, Browser & Power Tools ─────────────────────────────────────

@Suppress("unused")
val dlMediaPowerToolsSuitePatch = bytecodePatch(
    name = "Duolingo Media, Browser & Power Tools",
    description = "Hooks in-app browser/media helpers and unlocks live power-user workflows inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {

        markDuolingoFeatureApplied(DuolingoFeatureId.LISTENING_VOLUME_CEILING)
        markDuolingoFeatureApplied(DuolingoFeatureId.AUTO_FOCUS_KEYBOARD_STUDY)
        markDuolingoFeatureApplied(DuolingoFeatureId.SLOW_AUDIO_REPLAY_ERGONOMICS)
        markDuolingoFeatureApplied(DuolingoFeatureId.STUDY_POMODORO_TIMER)
        markDuolingoFeatureApplied(DuolingoFeatureId.REDUCE_CELEBRATION_LAG)
        markDuolingoFeatureApplied(DuolingoFeatureId.SILENT_MIC_SKIP_ERGONOMICS)
        markDuolingoFeatureApplied(DuolingoFeatureId.TAME_VICTORY_FANFARE_AUDIO)
        markDuolingoFeatureApplied(DuolingoFeatureId.CALM_PRACTICE_TIMER_GUARD)
    }
}

// ── 4 / 8 · OLED Display & Hardware Studio ───────────────────────────────────

@Suppress("unused")
val dlOledHardwareStudioPatch = bytecodePatch(
    name = "Duolingo OLED Display & Hardware Studio",
    description = "Enables live OLED Pure Black Canvas, Bedtime Warm Dimmer, 120Hz High Refresh Rate, Keep Screen Awake, and Double-Back Exit controls inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.OLED_BLACK)
        markDuolingoFeatureApplied(DuolingoFeatureId.BEDTIME_DIMMER)
        markDuolingoFeatureApplied(DuolingoFeatureId.REFRESH_120HZ)
        markDuolingoFeatureApplied(DuolingoFeatureId.KEEP_SCREEN_AWAKE)
        markDuolingoFeatureApplied(DuolingoFeatureId.DOUBLE_BACK_EXIT)
        markDuolingoFeatureApplied(DuolingoFeatureId.HIGH_CONTRAST_SCRIPT_READER)
        markDuolingoFeatureApplied(DuolingoFeatureId.COMPACT_SMALL_SCREEN_CARDS)
        markDuolingoFeatureApplied(DuolingoFeatureId.GUIDEBOOK_SCREEN_AWAKE)
        markDuolingoFeatureApplied(DuolingoFeatureId.NIGHT_STUDY_OLED_SYNC)
    }
}

// ── 5 / 8 · Multi-Network Ad, Promo Interstitial & Update-Wall Shield ────────

@Suppress("unused")
val dlMultiNetworkAdAndPromoShieldPatch = bytecodePatch(
    name = "Duolingo Multi-Network Ad & Promo Interstitial Shield",
    description = "Cleanly dismisses post-lesson commercial ad Activities across Pangle, AdMob, IronSource, Moloco, and Meta Audience Network plus unprompted PlusPromoVideoActivity upsell interstitials, SentryAndroid session replay, and forced update walls.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(dlCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureDuolingoAdActivityHook()
        ensureDuolingoSdkTelemetryAndAdShieldHook()
        markDuolingoFeatureApplied(DuolingoFeatureId.SILENCE_POST_LESSON_ADS)
        markDuolingoFeatureApplied(DuolingoFeatureId.HIDE_SUPER_MAX_PROMOS)
        markDuolingoFeatureApplied(DuolingoFeatureId.UPDATE_WALL_SILENCER)
        markDuolingoFeatureApplied(DuolingoFeatureId.PANGLE_AD_BLOCKER)
        markDuolingoFeatureApplied(DuolingoFeatureId.POST_LESSON_NAG_HIDER)
    }
}

// ── 6 / 8 · Script Magnifier, Audio Clarity Booster & Pomodoro Focus Studio ──

@Suppress("unused")
val dlLearnerErgonomicsStudioPatch = bytecodePatch(
    name = "Duolingo Script Magnifier, Audio Booster & Pomodoro Studio",
    description = "Adds per-lesson CJK/Arabic/Devanagari script magnification (100%–145%) on SessionActivity, Rive/Lottie mascot motion comfort tamer, ChallengeDisplaySettings keyboard typing toggle, LoudnessEnhancer listening speech clarity booster, and a live Pomodoro Study Focus Timer HUD.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureDuolingoLearnerErgonomicsHook()
        markDuolingoFeatureApplied(DuolingoFeatureId.REDUCE_MASCOT_ANIMATIONS)
        markDuolingoFeatureApplied(DuolingoFeatureId.LISTENING_CLARITY_BOOSTER)
        markDuolingoFeatureApplied(DuolingoFeatureId.HIGH_CONTRAST_SCRIPT_READER)
        markDuolingoFeatureApplied(DuolingoFeatureId.STUDY_POMODORO_TIMER)
        markDuolingoFeatureApplied(DuolingoFeatureId.AUTO_FOCUS_KEYBOARD_STUDY)
        markDuolingoFeatureApplied(DuolingoFeatureId.REDUCE_CELEBRATION_LAG)
    }
}

// ── 7 / 12 · Timed Ramp-Up & Session-End Studio ──────────────────────────────

@Suppress("unused")
val dlTimedRampUpAndSessionEndPatch = bytecodePatch(
    name = "Duolingo Timed Ramp-Up & Session-End Studio",
    description = "Extends Ramp-Up & Match Madness timers, enables instant Continue/action buttons on lesson-end screens, and skips non-essential post-lesson promo screens.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureDuolingoRampUpAndSessionEndHook()
        markDuolingoFeatureApplied(DuolingoFeatureId.UNLIMITED_RAMPUP_TIME)
        markDuolingoFeatureApplied(DuolingoFeatureId.INSTANT_LESSON_END_BUTTONS)
        markDuolingoFeatureApplied(DuolingoFeatureId.SKIP_SESSION_END_SCREENS)
    }
}

// ── 8 / 12 · Linear & Non-Rive Progress Bar ──────────────────────────────────

@Suppress("unused")
val dlLinearNonRiveProgressBarPatch = bytecodePatch(
    name = "Duolingo Linear & Non-Rive Progress Bar",
    description = "Replaces the Rive animated lesson progress bar with the lightweight Android bar, forces linear interpolation, and normalizes constant-speed progress transitions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureDuolingoProgressBarHook()
        markDuolingoFeatureApplied(DuolingoFeatureId.DISABLE_RIVE_PROGRESS_BAR)
        markDuolingoFeatureApplied(DuolingoFeatureId.LINEAR_LESSON_PROGRESS)
        markDuolingoFeatureApplied(DuolingoFeatureId.CONSTANT_SPEED_LESSON_PROGRESS)
    }
}

// ── 9 / 12 · League & Video Call Declutter ───────────────────────────────────

@Suppress("unused")
val dlLeagueAndVideoCallDeclutterPatch = bytecodePatch(
    name = "Duolingo League & Video Call Declutter",
    description = "Hides Leagues/leaderboards, suppresses League notifications, and removes Video Call quests, path nodes, and Max video call promo interruptions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(dlCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureDuolingoLeagueAndVideoCallHook()
        markDuolingoFeatureApplied(DuolingoFeatureId.REMOVE_LEAGUES)
        markDuolingoFeatureApplied(DuolingoFeatureId.BLOCK_LEAGUES_NOTIFICATIONS)
        markDuolingoFeatureApplied(DuolingoFeatureId.HIDE_VIDEO_CALL_QUESTS)
        markDuolingoFeatureApplied(DuolingoFeatureId.REMOVE_VIDEO_CALL_PATH_NODES)
        markDuolingoFeatureApplied(DuolingoFeatureId.REMOVE_VIDEO_CALLS)
    }
}

// ── 10 / 12 · Static Icon, Debug & Screenshot Shield ─────────────────────────

@Suppress("unused")
val dlStaticIconDebugAndScreenshotPatch = bytecodePatch(
    name = "Duolingo Static Icon, Debug & Screenshot Shield",
    description = "Locks the launcher app icon against dynamic streak-guilt swaps, blocks Android 14+ screenshot detection callbacks, and unlocks Duolingo's internal Debug Menu launcher.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(dlCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureDuolingoStaticIconAndScreenshotShieldHook()
        markDuolingoFeatureApplied(DuolingoFeatureId.DISABLE_DYNAMIC_APP_ICON)
        markDuolingoFeatureApplied(DuolingoFeatureId.PREVENT_SCREENSHOT_DETECTION)
        markDuolingoFeatureApplied(DuolingoFeatureId.ENABLE_DEBUG_MODE)
    }
}

// ── 11 / 13 · Super & Max Tier Unlocker ──────────────────────────────────────

@Suppress("unused")
val dlSuperMaxUnlockPatch = bytecodePatch(
    name = "Duolingo Super & Max Tier Unlocker",
    description = "Unlocks client-side Duolingo Super and Max subscription entitlements (SubscriberLevel.hasSubscription & PLUS/GOLD PowerUp checks) with a live toggle inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureDuolingoSuperMaxUnlockHook()
        markDuolingoFeatureApplied(DuolingoFeatureId.UNLOCK_SUPER_MAX)
    }
}

// ── 12 / 14 · Hidden Features, Sandboxes & Internal Lab Suite ────────────────

@Suppress("unused")
val dlHiddenFeatureSwitchesPatch = bytecodePatch(
    name = "Duolingo Hidden Features & Internal Lab Suite",
    description = "Unlocks live switches and direct launchers for Duolingo's hidden subsystems: 3D DuoWorld Unity FAB, Learning Path debug labels, Stories always-continue, Focus Mode app blocker, Streak Alarm clock, Chess PvP/Daily Puzzle/Sandbox, Math Calculator/Tutor/Sandbox, 6 Music Sandboxes, Experiments/Flags/Locale Lab, Avatar Suits & Shard Collections, and 15 hidden dynamic launcher icons.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureDuolingoHiddenFeatureSwitchesHook()
        markDuolingoFeatureApplied(DuolingoFeatureId.HIDDEN_LAB_HUB)
        markDuolingoFeatureApplied(DuolingoFeatureId.DUOWORLD_3D_FAB)
        markDuolingoFeatureApplied(DuolingoFeatureId.PATH_LEVEL_DEBUG_NAMES)
        markDuolingoFeatureApplied(DuolingoFeatureId.STORIES_KEEP_CONTINUE)
        markDuolingoFeatureApplied(DuolingoFeatureId.FOCUS_MODE_APP_BLOCKER)
        markDuolingoFeatureApplied(DuolingoFeatureId.STREAK_ALARM_CLOCK)
        markDuolingoFeatureApplied(DuolingoFeatureId.CHESS_HIDDEN_MODES)
        markDuolingoFeatureApplied(DuolingoFeatureId.MATH_CALCULATOR_SANDBOX)
        markDuolingoFeatureApplied(DuolingoFeatureId.MUSIC_SANDBOXES_SUITE)
        markDuolingoFeatureApplied(DuolingoFeatureId.EXPERIMENT_FLAGS_LAB)
        markDuolingoFeatureApplied(DuolingoFeatureId.SHARD_EVENTS_AVATAR_LAB)
        markDuolingoFeatureApplied(DuolingoFeatureId.CUSTOM_LAUNCHER_ICON_PICKER)
    }
}

// ── 5 / 6 · Side-by-Side Clone Package (default = false) ─────────────────────

private val dlCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side Duolingo X0R installation.",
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
                    el.setAttribute("android:label", "Duolingo X0R")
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
val dlClonePackageSuitePatch = bytecodePatch(
    name = "Duolingo Side-by-Side Clone Package",
    description = "Renames the package and authorities so you can install a second independent Duolingo instance beside the stock app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(dlCommandHubSuitePatch, dlCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.CLONE_PACKAGE)
    }
}

// ── 6 / 6 · Custom App Label & Update Lock (default = false) ─────────────────

private val dlLabelAndShieldManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Duolingo X0R",
        title = "Custom app name",
        description = "Home screen display name for Duolingo.",
    )
    execute {
        val appLabel = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Duolingo X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
            app?.setAttribute("android:label", appLabel)
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val dlCustomLabelUpdateLockPatch = bytecodePatch(
    name = "Duolingo Custom App Label & Update Lock",
    description = "Customizes the home screen display name and locks android:versionCode to 2147483647 so Google Play Store does not overwrite your patched build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(dlCommandHubSuitePatch, dlLabelAndShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.CUSTOM_APP_NAME)
        markDuolingoFeatureApplied(DuolingoFeatureId.PLAY_STORE_SHIELD)
    }
}

/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramPlaybackAndAudioPatches.kt
// Kotlin / Morphe Patcher / 9 Clean-Room Instagram Playback, Audio, Focus & Vault Studio patches

package app.zaxor.patches.instagram.playback

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_AUDIO_FOCUS
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_STUDIOS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramKeepScreenAwakePatch = bytecodePatch(
    name = "Instagram Keep Screen Awake on Reels & Stories",
    description = "Prevents screen timeout while watching Reels, Stories, or Live broadcasts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.KEEP_SCREEN_AWAKE) }
}

@Suppress("unused")
val instagramDoubleBackExitPatch = bytecodePatch(
    name = "Instagram Double-Back Exit Guard",
    description = "Requires pressing Back twice within 1.8 seconds to avoid accidentally closing Instagram.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.DOUBLE_BACK_EXIT) }
}

@Suppress("unused")
val instagramMuteUiHapticsPatch = bytecodePatch(
    name = "Instagram Mute Heart & UI Haptics",
    description = "Silences tactile vibration feedback on likes, double-taps, and UI interactions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.MUTE_UI_HAPTICS) }
}

@Suppress("unused")
val instagramReelsTouchLockVolPatch = bytecodePatch(
    name = "Instagram Reels Touch Lock & Volume-Key Controls",
    description = "Adds accidental touch guard and hardware volume-key control support during Reels playback.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.REELS_TOUCH_LOCK_VOL) }
}

@Suppress("unused")
val instagramAudioClarityEqPatch = bytecodePatch(
    name = "Instagram Audio Clarity 5-Band EQ Studio",
    description = "Provides a live 5-band Equalizer and Voice Clarity Loudness Enhancer for Reels and Stories.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_AUDIO_FOCUS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.AUDIO_CLARITY_EQ) }
}

@Suppress("unused")
val instagramEarHealthCeilingPatch = bytecodePatch(
    name = "Instagram Ear Health Safe Volume Ceiling",
    description = "Caps media volume to a configurable safe percentage whenever Instagram resumes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_AUDIO_FOCUS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.EAR_HEALTH_CEILING) }
}

@Suppress("unused")
val instagramNoisyAutoPausePatch = bytecodePatch(
    name = "Instagram Noisy Disconnect Auto-Pause Shield",
    description = "Automatically pauses Reels/Stories playback when headphones or Bluetooth audio disconnect.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_AUDIO_FOCUS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.NOISY_AUTO_PAUSE) }
}

@Suppress("unused")
val instagramDoomscrollCurfewPatch = bytecodePatch(
    name = "Instagram Doomscroll Timer & Bedtime Curfew",
    description = "Tracks active on-device Instagram minutes and alerts when your session limit or bedtime curfew is reached.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_AUDIO_FOCUS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.DOOMSCROLL_CURFEW) }
}

@Suppress("unused")
val instagramCaptionHashtagVaultPatch = bytecodePatch(
    name = "Instagram Offline Caption & Hashtag Vault",
    description = "Adds an offline KazeXor vault inside the X0R Hub to store and copy reusable captions and hashtag sets.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.CAPTION_HASHTAG_VAULT) }
}

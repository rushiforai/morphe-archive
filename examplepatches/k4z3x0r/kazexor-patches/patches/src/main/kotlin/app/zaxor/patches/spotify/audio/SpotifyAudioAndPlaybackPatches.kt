/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/audio/SpotifyAudioAndPlaybackPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room KazeXor Audio Ergonomics, Ear Health, Sleep Timer Pro, EQ & Capture Policy

package app.zaxor.patches.spotify.audio

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_AUDIO
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.HOOKS_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val AUDIO_ATTR_BUILDER = "Landroid/media/AudioAttributes\$Builder;"

/** Static `(AudioAttributes$Builder, int)V` helper invoking `setAllowedCapturePolicy(I)`. */
internal fun isCapturePolicyHelper(m: Method): Boolean {
    if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V") return false
    if (m.parameterTypes.map(CharSequence::toString) != listOf(AUDIO_ATTR_BUILDER, "I")) return false
    val insns = m.implementation?.instructions ?: return false
    return insns.any { i ->
        i is ReferenceInstruction && (i.reference as? MethodReference)?.let {
            it.definingClass == AUDIO_ATTR_BUILDER && it.name == "setAllowedCapturePolicy"
        } == true
    }
}

@Suppress("unused")
val smartSleepTimerProPatch = patch(
    name = "Smart Sleep Timer Pro & Fade-In Morning Alarm",
    description = "Combines countdown Sleep Timer Pro (20s fade-out + shake extend) with a Gentle Fade-In Morning Wake Alarm — each toggleable inside Aurora Hub.",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.SMART_SLEEP_TIMER_PRO)
        markSpotifyFeatureApplied(SpotifyFeatureId.FADE_IN_MORNING_ALARM)
    }
}

@Suppress("unused")
val perDeviceAudioProfilesPatch = patch(
    name = "Per-Device Audio & Day/Night Profile Scheduler",
    description = "Saves per-device Bluetooth/wired volume profiles and runs automatic Day/Night audio & bedtime veil scheduling (22:00–06:00).",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.PER_DEVICE_AUDIO_PROFILES)
        markSpotifyFeatureApplied(SpotifyFeatureId.DAY_NIGHT_AUDIO_SCHEDULER)
    }
}

@Suppress("unused")
val earHealthGuardPatch = patch(
    name = "Ear Health Guard & Low-Battery Eco Mode",
    description = "Enforces a configurable safe headphone volume ceiling and activates Low-Battery Eco playback mode below 15% battery.",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.EAR_HEALTH_GUARD)
        markSpotifyFeatureApplied(SpotifyFeatureId.LOW_BATTERY_ECO_GUARD)
    }
}

@Suppress("unused")
val audioClarityEqPatch = patch(
    name = "Audio Clarity EQ, Sub-Bass Boost & Stereo Balance",
    description = "Combines 5-Band Audio Clarity EQ, dedicated Sub-Bass Boost DSP (0–100%), and Stereo Balance / Single-Ear Mono downmix inside Aurora Hub.",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.AUDIO_CLARITY_EQ)
        markSpotifyFeatureApplied(SpotifyFeatureId.DEDICATED_BASS_BOOST_DSP)
        markSpotifyFeatureApplied(SpotifyFeatureId.STEREO_BALANCE_MONO_STUDIO)
    }
}

@Suppress("unused")
val noisyAutoPauseShieldPatch = patch(
    name = "Auto-Pause Shield, Multipoint Guard & Focus Recovery",
    description = "Pauses on headphone disconnect, suppresses Bluetooth Multipoint pause/resume loops, and recovers playback after transient audio-focus interruptions.",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.NOISY_AUTO_PAUSE_SHIELD)
        markSpotifyFeatureApplied(SpotifyFeatureId.BT_MULTIPOINT_LOOP_GUARD)
        markSpotifyFeatureApplied(SpotifyFeatureId.AUDIO_FOCUS_AUTO_RESUME)
    }
}

@Suppress("unused")
val forceInternalAudioCapturePatch = patch(
    name = "Force internal audio capture policy (DSP / EQ)",
    description = "Clamps Spotify's AudioAttributes capture policy to ALLOW_CAPTURE_BY_ALL so RootlessJamesDSP and external EQ apps can process playback non-root.",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.FORCE_AUDIO_CAPTURE)
        var patched = 0
        classDefForEach { cd ->
            val target = cd.methods.firstOrNull(::isCapturePolicyHelper) ?: return@classDefForEach
            val mut = mutableClassDefBy(cd).methods.first { it == target }
            mut.addInstructions(
                0,
                """
                    invoke-static {p1}, $HOOKS_CLASS->resolveCapturePolicy(I)I
                    move-result p1
                """.trimIndent(),
            )
            patched++
        }
        if (patched == 0) throw PatchException("Spotify setAllowedCapturePolicy helper not found")
    }
}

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
    name = "Smart Sleep Timer Pro with fade-out & shake extend",
    description = "Adds a countdown sleep timer with smooth 20s volume fade-out, automatic volume restoration and accelerometer shake-to-extend (+5 min).",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.SMART_SLEEP_TIMER_PRO)
    }
}

@Suppress("unused")
val perDeviceAudioProfilesPatch = patch(
    name = "Per-device Bluetooth & wired audio volume profiles",
    description = "Automatically saves and restores your preferred volume level for each connected Bluetooth device, wired headset or speaker.",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.PER_DEVICE_AUDIO_PROFILES)
    }
}

@Suppress("unused")
val earHealthGuardPatch = patch(
    name = "Ear Health safe volume ceiling & session guard",
    description = "Enforces a configurable maximum headphone volume ceiling and notifies you after extended continuous headphone listening.",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.EAR_HEALTH_GUARD)
    }
}

@Suppress("unused")
val audioClarityEqPatch = patch(
    name = "Audio Clarity EQ & Loudness Studio",
    description = "Provides non-root 5-band Android AudioEffect presets (Bass Boost, Vocal Clarity, Late Night, Acoustic Hi-Fi) and loudness enhancement.",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.AUDIO_CLARITY_EQ)
    }
}

@Suppress("unused")
val touchLockAndVolSkipPatch = patch(
    name = "Now Playing touch lock & volume-key track skip",
    description = "Adds a 1-tap screen touch lock overlay to prevent pocket taps plus long-press Volume Up/Down to skip Next/Previous tracks.",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.TOUCH_LOCK_VOL_SKIP)
    }
}

@Suppress("unused")
val noisyAutoPauseShieldPatch = patch(
    name = "Auto-pause on disconnect & car auto-play shield",
    description = "Instantly pauses playback on headphone/Bluetooth disconnect and suppresses unwanted auto-resume immediately after reconnecting.",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.NOISY_AUTO_PAUSE_SHIELD)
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

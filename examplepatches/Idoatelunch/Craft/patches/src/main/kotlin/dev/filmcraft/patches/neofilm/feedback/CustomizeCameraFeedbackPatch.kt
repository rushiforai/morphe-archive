package dev.filmcraft.patches.neofilm.feedback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import dev.filmcraft.patches.neofilm.shared.neofilmExtensionPatch
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigBoolean
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigInt
import dev.filmcraft.patches.neofilm.shared.featureCompatibility
import dev.filmcraft.patches.neofilm.shared.featureDependencies

private const val FEEDBACK_HOOK_CLASS = "Ldev/filmcraft/extension/neofilm/CameraFeedbackHook;"

@Suppress("unused")
val customizeCameraFeedbackPatch = patch(
    name = "Customize camera feedback",
    description = "Personalize shutter volume (0–100%), pitch (50–150%), film-roll reload sounds and mechanical haptics (Default, Light, Heavy or Off). Changes take effect on the next camera action. Adjust them in NeoFilm Settings → FilmCraft → Camera feedback without repatching.",
    default = true
) {
    compatibleWith(featureCompatibility)
    dependsOn(*featureDependencies(neofilmExtensionPatch))

    val shutterVolumePercent by intOption(
        key = "shutterVolumePercent",
        default = 75,
        values = mapOf(
            "Full (100%)" to 100,
            "Balanced (75%)" to 75,
            "Subtle (45%)" to 45,
            "Quiet (20%)" to 20,
            "Muted (0%)" to 0
        ),
        title = "Shutter volume (%)",
        description = "Initial default playback volume percentage for shutter sounds (0 to 100).",
        validator = { it != null && it in 0..100 }
    )

    val shutterPitchPercent by intOption(
        key = "shutterPitchPercent",
        default = 100,
        values = mapOf(
            "Deep mechanical (85%)" to 85,
            "Default (100%)" to 100,
            "Crisp fast (115%)" to 115
        ),
        title = "Shutter playback pitch (%)",
        description = "Initial default SoundPool playback speed/pitch percentage for shutter audio (50 to 150).",
        validator = { it != null && it in 50..150 }
    )

    val disableReloadSound by booleanOption(
        key = "disableReloadSound",
        default = false,
        title = "Mute film-roll reload sound",
        description = "Initial default for silencing the reload sound when switching film rolls while preserving shutter sounds."
    )

    val hapticStyle by stringOption(
        key = "hapticStyle",
        default = "default",
        values = mapOf(
            "Default (NeoFilm mechanical)" to "default",
            "Light (Clock tick)" to "light",
            "Heavy (Firm mechanical)" to "heavy",
            "Off (Disable custom shutter haptics)" to "off"
        ),
        title = "Mechanical haptic profile",
        description = "Initial default haptic vibration style triggered by shutter and mechanical controls.",
        validator = { it in setOf("default", "light", "heavy", "off") }
    )

    execute {
        val volPct = (shutterVolumePercent ?: 75).coerceIn(0, 100)
        val pitchPct = (shutterPitchPercent ?: 100).coerceIn(50, 150)
        val muteReload = disableReloadSound == true
        val hapticCode = when (hapticStyle) {
            "light" -> 1
            "heavy" -> 2
            "off" -> 3
            else -> 0
        }

        // 1. Register patch installation & patch-time initial defaults in FilmCraftConfig
        setFilmCraftConfigBoolean("isFeedbackPatchInstalled", true)
        setFilmCraftConfigInt("defaultShutterVolumePercent", volPct)
        setFilmCraftConfigInt("defaultShutterPitchPercent", pitchPct)
        setFilmCraftConfigBoolean("defaultDisableReloadSound", muteReload)
        setFilmCraftConfigInt("defaultHapticStyle", hapticCode)

        // 2. Hook shutter & preview playback to read live volume & pitch from NeoFilmPrefs
        fun applyLiveSoundPoolTuning(fingerprint: Fingerprint, applyPitch: Boolean) {
            val playMatch = fingerprint.instructionMatches.first()
            val regs = playMatch.instruction.registersUsed
            // invoke-virtual/range { soundPool, soundId, leftVol, rightVol, priority, loop, rate }
            val leftVolReg = regs[2]
            val rightVolReg = regs[3]
            val rateReg = regs[6]

            val smali = buildString {
                appendLine("invoke-static {}, $FEEDBACK_HOOK_CLASS->getShutterVolume()F")
                appendLine("move-result v$leftVolReg")
                appendLine("move/from16 v$rightVolReg, v$leftVolReg")
                if (applyPitch) {
                    appendLine("invoke-static {}, $FEEDBACK_HOOK_CLASS->getShutterPitch()F")
                    appendLine("move-result v$rateReg")
                }
            }
            fingerprint.method.addInstructions(playMatch.index, smali)
        }

        applyLiveSoundPoolTuning(PlayShutterSoundFingerprint, applyPitch = true)
        applyLiveSoundPoolTuning(PreviewShutterSoundFingerprint, applyPitch = true)

        // 3. Hook playReloadSound: apply live volume bottom-up, then live mute guard at index 0
        applyLiveSoundPoolTuning(PlayReloadSoundFingerprint, applyPitch = false)
        PlayReloadSoundFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $FEEDBACK_HOOK_CLASS->isReloadSoundMuted()Z
                move-result v0
                if-eqz v0, :filmcraft_play_reload
                return-void
                :filmcraft_play_reload
                nop
            """
        )

        // 4. Replace mechanical haptic helper body so obsolete try/catch regions do not survive the return.
        val haptic = MechanicalHapticHelperFingerprint.method
        val liveHaptic = MutableMethod(
            ImmutableMethod(
                haptic.definingClass,
                haptic.name,
                haptic.parameters,
                haptic.returnType,
                haptic.accessFlags,
                haptic.annotations,
                haptic.hiddenApiRestrictions,
                MutableMethodImplementation(1)
            )
        )
        liveHaptic.addInstructions(
            0,
            """
                invoke-static { p0 }, $FEEDBACK_HOOK_CLASS->performLiveHaptic(Landroid/view/View;)V
                return-void
            """
        )
        val methods = mutableClassDefBy(haptic.definingClass).methods
        methods.remove(haptic)
        methods.add(liveHaptic)
    }
}

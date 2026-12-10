/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/AudioVolumeBoostPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / LoudnessEnhancer audio volume boost (+3..+15 dB)

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val audioVolumeBoostPatch = bytecodePatch(
    name = "Audio volume boost (Loudness Enhancer)",
    description = "Attaches Android's LoudnessEnhancer (+3 dB to +15 dB) and API 28+ DynamicsProcessing Cinema DSP (Night Mode DRC, Dialogue Clarity, Cinema Bass) to ExoPlayer's AudioTrack, live-adjustable without restart. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val defaultGainDb by intOption(
        key = "defaultAudioBoostDb",
        default = 6,
        values = mapOf(
            "0 dB (DSP only)" to 0,
            "+3 dB" to 3,
            "+6 dB" to 6,
            "+9 dB" to 9,
            "+12 dB" to 12,
            "+15 dB" to 15,
        ),
        title = "Default volume boost gain (dB)",
        description = "Initial LoudnessEnhancer boost level when enabled in Settings.",
        required = true,
    ) { it in 0..15 }

    val defaultDspPreset by stringOption(
        key = "defaultAudioDspPreset",
        default = "off",
        values = mapOf(
            "Off (Loudness boost only)" to "off",
            "Night Mode (DRC — boost whispers, tame explosions)" to "night",
            "Dialogue Clarity (Vocal boost)" to "dialogue",
            "Cinema Bass" to "bass",
        ),
        title = "Default Cinema Audio DSP preset",
        description = "Initial DynamicsProcessing compressor/EQ preset (Android 9+).",
        required = true,
    ) { it in setOf("off", "night", "dialogue", "bass") }

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.AUDIO_VOLUME_BOOST)
        applyNetflixDefault("nf_audio_boost_db", (defaultGainDb ?: 6).toString())
        applyNetflixDefault("nf_audio_dsp_preset", defaultDspPreset ?: "off")

        var hooked = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType != "Landroid/media/AudioTrack;") continue
                val impl = m.implementation ?: continue
                var hasSetSessionId = false
                var hasBuilderBuild = false
                for (ins in impl.instructions) {
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass == "Landroid/media/AudioTrack\$Builder;") {
                        if (ref.name == "setSessionId") hasSetSessionId = true
                        if (ref.name == "build" && ref.returnType == "Landroid/media/AudioTrack;") hasBuilderBuild = true
                    }
                }
                if (!hasSetSessionId || !hasBuilderBuild) continue

                val mutMethod = mutableClassDefBy(cls.type).methods.first {
                    it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType
                }
                val insns = mutMethod.implementation!!.instructions.toList()
                for (i in insns.indices.reversed()) {
                    if (insns[i].opcode != Opcode.RETURN_OBJECT) continue
                    val reg = (insns[i] as OneRegisterInstruction).registerA
                    mutMethod.addInstructions(
                        i,
                        """
                            invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->onAudioTrackBuilt(Landroid/media/AudioTrack;)Landroid/media/AudioTrack;
                            move-result-object v$reg
                        """.trimIndent(),
                    )
                    hooked++
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Netflix AudioTrack.Builder factory method not found")
        }
    }
}

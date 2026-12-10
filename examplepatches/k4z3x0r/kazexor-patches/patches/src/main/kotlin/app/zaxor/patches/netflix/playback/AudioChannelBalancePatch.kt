/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/AudioChannelBalancePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Live Left-Right stereo channel balance on ExoPlayer AudioTrack

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.intOption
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
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val audioChannelBalancePatch = bytecodePatch(
    name = "Stereo audio balance (Left / Right)",
    description = "Adjusts Left/Right stereo channel balance (-100% Left to +100% Right) live on ExoPlayer's AudioTrack for single-earbud listening or hearing comfort without touching Widevine DRM. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch, audioVolumeBoostPatch)
    extendWith(EXTENSION_FILE)

    val defaultBalancePct by intOption(
        key = "defaultAudioBalancePct",
        default = 0,
        values = mapOf(
            "100% Left" to -100,
            "50% Left" to -50,
            "Center (0%)" to 0,
            "50% Right" to 50,
            "100% Right" to 100,
        ),
        title = "Default stereo balance (%)",
        description = "Initial Left/Right channel bias (-100 = full left, 0 = balanced, +100 = full right).",
        required = true,
    ) { it in -100..100 }

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.AUDIO_CHANNEL_BALANCE)
        applyNetflixDefault("nf_audio_balance_pct", (defaultBalancePct ?: 0).toString())

        // Intercept ExoPlayer's AudioTrack.setVolume(float) calls so stereo L/R balance is preserved
        // across playback starts, audio focus changes, and ducking instead of being reset to scalar volume.
        var hooked = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                val insns = impl.instructions.toList()
                val hitIndices = insns.indices.filter { i ->
                    val ins = insns[i]
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@filter false
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
                    ref.definingClass == "Landroid/media/AudioTrack;" &&
                        ref.name == "setVolume" &&
                        ref.returnType == "I" &&
                        ref.parameterTypes.map(Any::toString) == listOf("F")
                }
                if (hitIndices.isEmpty()) continue
                val mutMethod = mutableClassDefBy(cls.type).methods.first {
                    it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType
                }
                val mutInsns = mutMethod.implementation!!.instructions.toList()
                for (idx in hitIndices.reversed()) {
                    val ins = mutInsns[idx]
                    val target = "$RUNTIME_CLASS->setAudioTrackVolume(Landroid/media/AudioTrack;F)I"
                    when (ins) {
                        is FiveRegisterInstruction -> mutMethod.replaceInstruction(
                            idx,
                            "invoke-static { v${ins.registerC}, v${ins.registerD} }, $target",
                        )
                        is RegisterRangeInstruction -> mutMethod.replaceInstruction(
                            idx,
                            "invoke-static/range { v${ins.startRegister} .. v${ins.startRegister + ins.registerCount - 1} }, $target",
                        )
                        else -> continue
                    }
                    hooked++
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("Netflix AudioTrack.setVolume(F)I call site not found")
        }
    }
}

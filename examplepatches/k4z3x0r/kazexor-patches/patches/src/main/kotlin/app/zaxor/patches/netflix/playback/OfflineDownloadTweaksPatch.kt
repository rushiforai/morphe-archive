/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/OfflineDownloadTweaksPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Multi-channel offline audio & keep offline feature enabled

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.wrapBooleanReturn
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val offlineDownloadTweaksPatch = patch(
    name = "Offline download & surround tweaks",
    description = "Enables multi-channel surround audio for offline downloads and prevents server config from disabling the offline feature flag. [Toggle in Settings: Restart]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val multiChannelAudio by booleanOption(
        key = "multiChannelAudio",
        default = true,
        title = "Enable multi-channel offline audio",
        description = "Force DeviceConfigData.multiChannelOffline to true.",
        required = true,
    )
    val forceEnableOffline by booleanOption(
        key = "forceEnableOffline",
        default = true,
        title = "Ignore server offline-disabled flag",
        description = "Override OfflineConfig.isOfflineFeatureDisabled to false.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.OFFLINE_DOWNLOAD_TWEAKS)
        applyNetflixDefault("nf_offline_multichannel", (multiChannelAudio == true).toString())
        applyNetflixDefault("nf_offline_force_enable", (forceEnableOffline == true).toString())

        var deviceConfigType: String? = null
        var offlineConfigType: String? = null
        classDefForEach { cls ->
            if (cls.fields.any { it.name == "multiChannelOffline" && it.type == "Z" }) {
                deviceConfigType = cls.type
            }
            if (cls.fields.any { it.name == "isOfflineFeatureDisabled" && it.type == "Z" }) {
                offlineConfigType = cls.type
            }
        }

        var patchedCount = 0

        val targetDeviceConfig = deviceConfigType
        if (targetDeviceConfig != null) {
            classDefForEach { cls ->
                if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                val matching = cls.methods.filter { m ->
                    m.returnType == "Z" &&
                        m.parameterTypes.isEmpty() &&
                        m.implementation?.instructions?.any { ins ->
                            ins.opcode == Opcode.IGET_BOOLEAN &&
                                ((ins as ReferenceInstruction).reference as? FieldReference)?.let { f ->
                                    f.definingClass == targetDeviceConfig && f.name == "multiChannelOffline"
                                } == true
                        } == true
                }
                if (matching.isEmpty()) return@classDefForEach
                val mutableCls = mutableClassDefBy(cls)
                for (orig in matching) {
                    mutableCls.methods.firstOrNull {
                        it.name == orig.name && it.parameterTypes.isEmpty() && it.returnType == "Z" && it.implementation != null
                    }?.let { target ->
                        target.wrapBooleanReturn("shouldEnableMultiChannelOffline")
                        patchedCount++
                    }
                }
            }
        }

        val targetOfflineConfig = offlineConfigType
        if (targetOfflineConfig != null) {
            val mutableOffline = mutableClassDefBy(targetOfflineConfig)
            mutableOffline.methods.filter { it.name == "<init>" && it.implementation != null }.forEach { ctor ->
                val insns = ctor.implementation!!.instructions.toList()
                for (i in insns.indices.reversed()) {
                    val ins = insns[i]
                    if (ins.opcode != Opcode.IPUT_BOOLEAN) continue
                    val fieldRef = (ins as ReferenceInstruction).reference as? FieldReference ?: continue
                    if (fieldRef.name != "isOfflineFeatureDisabled") continue
                    val reg = (ins as TwoRegisterInstruction).registerA
                    ctor.addInstructions(
                        i,
                        """
                            invoke-static/range {v$reg .. v$reg}, $RUNTIME_CLASS->shouldDisableOfflineFeature(Z)Z
                            move-result v$reg
                        """.trimIndent(),
                    )
                    patchedCount++
                }
            }
        }

        if (patchedCount == 0) {
            throw PatchException("Netflix offline download config targets not found")
        }
    }
}

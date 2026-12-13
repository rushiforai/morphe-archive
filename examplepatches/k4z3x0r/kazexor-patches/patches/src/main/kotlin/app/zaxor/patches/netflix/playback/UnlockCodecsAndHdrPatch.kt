/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/UnlockCodecsAndHdrPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Force-enable AV1, HDR10, Dolby Vision & AV1 HDR10+

package app.zaxor.patches.netflix.playback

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
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.wrapBooleanReturn
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val unlockCodecsAndHdrPatch = patch(
    name = "AV1, HDR10 & Dolby Vision Unlocker",
    description = "Unlocks hardware AV1, HDR10, Dolby Vision, and AV1 HDR10+ profiles, plus 1-tap Force SDR and Cinema Stats HUD.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val forceAv1 by booleanOption(
        key = "forceAv1",
        default = true,
        title = "Enable AV1 codec",
        description = "Force DeviceConfigData.isAV1Enabled to true.",
        required = true,
    )
    val forceHdr10 by booleanOption(
        key = "forceHdr10",
        default = true,
        title = "Enable HDR10",
        description = "Force DeviceConfigData.isHdr10Enabled to true.",
        required = true,
    )
    val forceDolbyVision by booleanOption(
        key = "forceDolbyVision",
        default = true,
        title = "Enable Dolby Vision",
        description = "Force DeviceConfigData.isDolbyVisionEnabled to true.",
        required = true,
    )
    val forceAv1Hdr10Plus by booleanOption(
        key = "forceAv1Hdr10Plus",
        default = false,
        title = "Enable AV1 HDR10+",
        description = "Force DeviceConfigData.isAV1Hdr10PlusEnabled to true.",
        required = true,
    )
    val forceSdr by booleanOption(
        key = "forceSdr",
        default = false,
        title = "Force SDR (Disable HDR)",
        description = "Disable HDR10, Dolby Vision, and AV1 HDR10+ for brighter SDR playback on dim displays.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.UNLOCK_CODECS_HDR)
        applyNetflixDefault("nf_force_av1", (forceAv1 == true).toString())
        applyNetflixDefault("nf_force_hdr10", (forceHdr10 == true).toString())
        applyNetflixDefault("nf_force_dolby_vision", (forceDolbyVision == true).toString())
        applyNetflixDefault("nf_force_av1_hdr10plus", (forceAv1Hdr10Plus == true).toString())
        applyNetflixDefault("nf_force_sdr", (forceSdr == true).toString())

        var configType: String? = null
        classDefForEach { cls ->
            if (cls.fields.any { it.name == "isAV1Enabled" && it.type == "Z" } &&
                cls.fields.any { it.name == "isHdr10Enabled" && it.type == "Z" }
            ) {
                configType = cls.type
            }
        }
        val targetConfigType = configType
            ?: throw PatchException("Netflix DeviceConfigData (isAV1Enabled/isHdr10Enabled) not found")

        val runtimeByField = mapOf(
            "isAV1Enabled" to "shouldEnableAv1",
            "isHdr10Enabled" to "shouldEnableHdr10",
            "isDolbyVisionEnabled" to "shouldEnableDolbyVision",
            "isAV1Hdr10PlusEnabled" to "shouldEnableAv1Hdr10Plus",
            "shouldDisablePip" to "shouldDisablePip",
        )

        var patchedCount = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach

            val hits = mutableListOf<Pair<String, String>>() // methodKey -> runtimeMethod
            for (m in cls.methods) {
                if (m.returnType != "Z" || m.parameterTypes.isNotEmpty()) continue
                val impl = m.implementation ?: continue
                val matchedField = impl.instructions.firstNotNullOfOrNull { ins ->
                    if (ins.opcode != Opcode.IGET_BOOLEAN) return@firstNotNullOfOrNull null
                    val f = (ins as ReferenceInstruction).reference as? FieldReference ?: return@firstNotNullOfOrNull null
                    if (f.definingClass == targetConfigType && f.name in runtimeByField) f.name else null
                } ?: continue
                hits += (m.name to runtimeByField.getValue(matchedField))
            }
            if (hits.isEmpty()) return@classDefForEach

            val mutableCls = mutableClassDefBy(cls)
            for ((methodName, runtimeMethod) in hits) {
                mutableCls.methods.firstOrNull {
                    it.name == methodName && it.parameterTypes.isEmpty() && it.returnType == "Z" && it.implementation != null
                }?.let { target ->
                    target.wrapBooleanReturn(runtimeMethod)
                    patchedCount++
                }
            }
        }

        if (patchedCount == 0) {
            throw PatchException("Netflix AV1/HDR10/Dolby Vision reader methods not found")
        }
    }
}

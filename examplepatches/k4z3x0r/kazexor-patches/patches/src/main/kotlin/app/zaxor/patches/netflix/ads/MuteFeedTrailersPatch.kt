/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/ads/MuteFeedTrailersPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Keep browse & Home preview trailers muted

package app.zaxor.patches.netflix.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_ADS
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.stringConstantOrNull
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val muteFeedTrailersPatch = bytecodePatch(
    name = "Mute browse & feed trailers",
    description = "Forces Home, Billboard, and Coming Soon mini-player preview trailers to stay muted even when preview autoplay is enabled. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.MUTE_FEED_TRAILERS)

        var hooked = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || hooked > 0) return@classDefForEach

            // Fingerprint PlayerSessionConfig (o.oLV) structurally via toString() labels
            val toStringMethod = cls.methods.firstOrNull { m ->
                m.name == "toString" &&
                    m.parameterTypes.isEmpty() &&
                    m.stringConstants().let { s ->
                        "PlayerSessionConfig(playbackExperience=" in s && ", isMuted=" in s
                    }
            } ?: return@classDefForEach

            // Resolve the exact isMuted boolean field from toString() (2nd IGET_BOOLEAN around ", autoPlay=" / ", isMuted=")
            val toStrInsns = toStringMethod.implementation?.instructions?.toList() ?: return@classDefForEach
            val autoPlayLabelIdx = toStrInsns.indexOfFirst { it.stringConstantOrNull() == ", autoPlay=" }
            val mutedLabelIdx = toStrInsns.indexOfFirst { it.stringConstantOrNull() == ", isMuted=" }
            val searchStart = if (autoPlayLabelIdx >= 0) autoPlayLabelIdx else maxOf(0, mutedLabelIdx - 6)
            val boolFieldsNearMuted = toStrInsns.drop(searchStart).take(24).mapNotNull { ins ->
                if (ins.opcode == Opcode.IGET_BOOLEAN) {
                    ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                        it.definingClass == cls.type && it.type == "Z"
                    }?.name
                } else {
                    null
                }
            }
            val isMutedField = when {
                boolFieldsNearMuted.size >= 2 -> boolFieldsNearMuted[1]
                boolFieldsNearMuted.size == 1 -> boolFieldsNearMuted[0]
                else -> return@classDefForEach
            }

            // Hook every constructor that writes this.<isMutedField>
            val mutCls = mutableClassDefBy(cls.type)
            for (ctor in mutCls.methods) {
                if (ctor.name != "<init>" || ctor.implementation == null) continue
                val insns = ctor.implementation!!.instructions.toList()
                for (i in insns.indices.reversed()) {
                    val ins = insns[i]
                    if (ins.opcode != Opcode.IPUT_BOOLEAN) continue
                    val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                    if (ref.definingClass == cls.type && ref.name == isMutedField) {
                        val reg = (ins as OneRegisterInstruction).registerA
                        ctor.addInstructions(
                            i,
                            """
                                invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->shouldMuteFeedTrailers(Z)Z
                                move-result v$reg
                            """.trimIndent(),
                        )
                        hooked++
                    }
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Netflix PlayerSessionConfig isMuted constructor hook not found")
        }
    }
}

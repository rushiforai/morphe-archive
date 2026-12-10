/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/ads/SkipAdsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Strip pre-roll, mid-roll & post-roll ad breaks

package app.zaxor.patches.netflix.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_ADS
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip video ads",
    description = "Filters out pre-roll, mid-roll, and post-roll ad breaks from playback manifest models. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.SKIP_ADS)

        var patchedCount = 0
        classDefForEach { classDef ->
            val hasAdBreaks = classDef.fields.any { it.name == "adBreaks" && it.type == "Ljava/util/List;" }
            val hasDefaultAdBreaks = classDef.fields.any { it.name == "defaultAdBreaks" && it.type == "Ljava/util/List;" }
            if (!hasAdBreaks || !hasDefaultAdBreaks) return@classDefForEach

            val mutableCls = mutableClassDefBy(classDef)
            mutableCls.methods.filter { it.name == "<init>" && it.implementation != null }.forEach { ctor ->
                val insns = ctor.implementation!!.instructions.toList()
                for (i in insns.indices.reversed()) {
                    val ins = insns[i]
                    if (ins.opcode != Opcode.IPUT_OBJECT) continue
                    val fieldRef = (ins as ReferenceInstruction).reference as? FieldReference ?: continue
                    if (fieldRef.name != "adBreaks" && fieldRef.name != "defaultAdBreaks") continue
                    val reg = (ins as TwoRegisterInstruction).registerA
                    ctor.addInstructions(
                        i,
                        """
                            invoke-static/range {v$reg .. v$reg}, $RUNTIME_CLASS->filterAdBreaks(Ljava/util/List;)Ljava/util/List;
                            move-result-object v$reg
                        """.trimIndent(),
                    )
                    patchedCount++
                }
            }
        }

        if (patchedCount == 0) {
            throw PatchException("Netflix adBreaks model constructors not found")
        }
    }
}

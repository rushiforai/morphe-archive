/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/ads/HideRatingPromptPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Suppress Google Play In-App Review rating dialogs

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
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideRatingPromptPatch = bytecodePatch(
    name = "Hide Play Store rating prompts",
    description = "Suppresses Netflix's Google Play In-App Review flow so 5-star rating popups never interrupt browsing. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.HIDE_RATING_PROMPT)

        var hooked = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || hooked > 0) return@classDefForEach

            // Fingerprint Netflix Play Store Review wrapper (o.jQx: "playstorereviewrequest" + "reviewResponse")
            val targetMethod = cls.methods.firstOrNull { m ->
                m.implementation != null &&
                    m.stringConstants().let { s -> "playstorereviewrequest" in s && "reviewResponse" in s }
            } ?: return@classDefForEach

            val mutMethod = mutableClassDefBy(cls.type).methods.first {
                it.name == targetMethod.name && it.parameterTypes == targetMethod.parameterTypes && it.returnType == targetMethod.returnType
            }
            val insns = mutMethod.implementation!!.instructions.toList()
            for (i in insns.indices.reversed()) {
                val ins = insns[i]
                if ((ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    i + 1 < insns.size &&
                    insns[i + 1].opcode == Opcode.MOVE_RESULT
                ) {
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass == "Ljava/lang/Boolean;" && ref.name == "booleanValue" && ref.returnType == "Z") {
                        val reg = (insns[i + 1] as OneRegisterInstruction).registerA
                        mutMethod.addInstructions(
                            i + 2,
                            """
                                invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->shouldAllowRatingPrompt(Z)Z
                                move-result v$reg
                            """.trimIndent(),
                        )
                        hooked++
                    }
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Netflix Play Store In-App Review launcher (playstorereviewrequest) not found")
        }
    }
}

/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/HideContentAdvisoryPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Hide age rating & content advisory overlays

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PLAYER_EXTRAS_TYPE = "Lcom/netflix/mediaclient/ui/player/PlayerExtras;"

@Suppress("unused")
val hideContentAdvisoryPatch = bytecodePatch(
    name = "Hide content advisory & rating badge",
    description = "Hides the age-rating and content advisory overlay (e.g. 16+, 18+, violence/language warning) shown in the corner when playback starts. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.HIDE_CONTENT_ADVISORY)

        var readHooked = 0
        var stateHolderField: Pair<String, String>? = null

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                val origInsns = impl.instructions.toList()
                val matchingIndices = origInsns.indices.filter { i ->
                    val ins = origInsns[i]
                    ins.opcode == Opcode.IGET_BOOLEAN &&
                        ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.let { ref ->
                            ref.definingClass == PLAYER_EXTRAS_TYPE && ref.name == "isAdvisoryDisabled"
                        } == true
                }
                if (matchingIndices.isEmpty()) continue

                // Also discover the advisory state holder class (o.ovk.d) written from isAdvisoryDisabled
                if (stateHolderField == null) {
                    for (idx in matchingIndices) {
                        val destReg = (origInsns[idx] as TwoRegisterInstruction).registerA
                        for (j in (idx + 1) until minOf(origInsns.size, idx + 5)) {
                            val next = origInsns[j]
                            if (next.opcode == Opcode.IPUT_BOOLEAN && (next as TwoRegisterInstruction).registerA == destReg) {
                                val fref = (next as ReferenceInstruction).reference as FieldReference
                                if (fref.definingClass != PLAYER_EXTRAS_TYPE) {
                                    stateHolderField = fref.definingClass to fref.name
                                    break
                                }
                            }
                        }
                        if (stateHolderField != null) break
                    }
                }

                val mutMethod = mutableClassDefBy(cls.type).methods.first {
                    it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType
                }
                for (i in matchingIndices.reversed()) {
                    val destReg = (origInsns[i] as TwoRegisterInstruction).registerA
                    mutMethod.addInstructions(
                        i + 1,
                        """
                            invoke-static/range { v$destReg .. v$destReg }, $RUNTIME_CLASS->shouldDisableContentAdvisory(Z)Z
                            move-result v$destReg
                        """.trimIndent(),
                    )
                    readHooked++
                }
            }
        }

        // Also default the state holder field (o.ovk.d) in <init> so playbacks with null PlayerExtras are covered too
        stateHolderField?.let { (holderType, fieldName) ->
            val mutHolder = mutableClassDefBy(holderType)
            val ctor = mutHolder.methods.firstOrNull {
                it.name == "<init>" && it.parameterTypes.isEmpty() && it.implementation != null
            }
            if (ctor != null && ctor.implementation!!.registerCount >= 2) {
                val insns = ctor.implementation!!.instructions.toList()
                val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
                if (retIdx > 0) {
                    ctor.addInstructions(
                        retIdx,
                        """
                            const/4 v0, 0x0
                            invoke-static {v0}, $RUNTIME_CLASS->shouldDisableContentAdvisory(Z)Z
                            move-result v0
                            iput-boolean v0, p0, $holderType->$fieldName:Z
                        """.trimIndent(),
                    )
                }
            }
        }

        if (readHooked == 0) {
            throw PatchException("Netflix PlayerExtras.isAdvisoryDisabled references not found")
        }
    }
}

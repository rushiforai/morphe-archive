/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/DisablePostPlayShrinkPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Keep end credits full-screen (auto Watch Credits)

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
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
import app.zaxor.patches.netflix.shared.stringConstantOrNull
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val disablePostPlayShrinkPatch = bytecodePatch(
    name = "Disable Post-Play credit shrink",
    description = "Automatically expands end credits back to full screen when Netflix shrinks the video into a Post-Play promo box. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.DISABLE_POST_PLAY_SHRINK)

        var hooked = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                val strings = m.stringConstants()
                if ("NextEpisodeButtonTestTag" !in strings || "WatchCreditsButtonTestTag" !in strings) {
                    continue
                }
                val mutMethod = mutableClassDefBy(cls.type).methods.first {
                    it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType
                }
                val insns = mutMethod.implementation!!.instructions.toList()
                val tagIdx = insns.indexOfFirst { it.stringConstantOrNull() == "WatchCreditsButtonTestTag" }
                if (tagIdx < 0) continue

                // Locate the Compose Post-Play CTA bar call right after WatchCreditsButtonTestTag (oEH.a)
                // Signature: (str, onClick1, num, onClick2, onClick3, onClick4, strC, watchCreditsOnClick, agdA, "NextEpisodeButtonTestTag", "WatchCreditsButtonTestTag", ...)
                for (i in (tagIdx + 1) until minOf(insns.size, tagIdx + 18)) {
                    val ins = insns[i]
                    if (ins.opcode != Opcode.INVOKE_STATIC_RANGE) continue
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.parameterTypes.size < 12) continue
                    val range = ins as RegisterRangeInstruction
                    // Param 7 is watchCreditsOnClick (nullable InterfaceC37987qsP)
                    val watchCreditsReg = range.startRegister + 7
                    mutMethod.addInstruction(
                        i,
                        "invoke-static/range { v$watchCreditsReg .. v$watchCreditsReg }, $RUNTIME_CLASS->onWatchCreditsCta(Ljava/lang/Object;)V",
                    )
                    hooked++
                    break
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Netflix Post-Play WatchCreditsButtonTestTag CTA call not found")
        }
    }
}

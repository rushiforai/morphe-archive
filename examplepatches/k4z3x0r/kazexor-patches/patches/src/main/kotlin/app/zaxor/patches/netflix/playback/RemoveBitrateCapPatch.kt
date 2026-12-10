/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/RemoveBitrateCapPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Lift client-side cellular data-saver bitrate cap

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
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.stringConstants
import app.zaxor.patches.netflix.shared.wrapBooleanReturn
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val removeBitrateCapPatch = bytecodePatch(
    name = "Remove cellular bitrate cap",
    description = "Lifts Netflix's client-side cellular bandwidth-saver cap (BwCap 600 kbps default and auto bandwidth throttling) for maximum quality on unlimited 4G/5G plans. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.REMOVE_BITRATE_CAP)

        var bwCapHooked = 0
        var bwSavingHooked = 0

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach

            // 1. Lift BwCap.auto / BwCap.low defaults in constructors (o.laj)
            val hasAutoInt = cls.fields.any { it.name == "auto" && it.type == "I" }
            val hasLowInt = cls.fields.any { it.name == "low" && it.type == "I" }
            if (hasAutoInt && hasLowInt && cls.methods.any { "BwCap(auto=" in it.stringConstants() }) {
                val mutCls = mutableClassDefBy(cls.type)
                for (ctor in mutCls.methods) {
                    if (ctor.name != "<init>") continue
                    val impl = ctor.implementation ?: continue
                    val paramRegs = 1 + ctor.parameterTypes.sumOf {
                        val t = it.toString()
                        if (t == "J" || t == "D") 2 else 1
                    }
                    if (impl.registerCount <= paramRegs) continue
                    val insns = impl.instructions.toList()
                    for (i in insns.indices.reversed()) {
                        if (insns[i].opcode != Opcode.RETURN_VOID) continue
                        ctor.addInstructions(
                            i,
                            """
                                iget v0, p0, ${cls.type}->auto:I
                                invoke-static {v0}, $RUNTIME_CLASS->filterCellularBitrateCap(I)I
                                move-result v0
                                iput v0, p0, ${cls.type}->auto:I
                                iget v0, p0, ${cls.type}->low:I
                                invoke-static {v0}, $RUNTIME_CLASS->filterCellularBitrateCap(I)I
                                move-result v0
                                iput v0, p0, ${cls.type}->low:I
                            """.trimIndent(),
                        )
                        bwCapHooked++
                    }
                }
            }

            // 2. Disable cellular bandwidth-saving flags in nf_bw_saving manager (o.jXS)
            val allStrings = cls.methods.flatMap { it.stringConstants() }.toSet()
            if ("nf_bw_saving" in allStrings && "bw_user_control_auto" in allStrings && "bw_user_manual_setting" in allStrings) {
                val mutCls = mutableClassDefBy(cls.type)
                for (m in mutCls.methods) {
                    if (!AccessFlags.STATIC.isSet(m.accessFlags)) continue
                    if (m.returnType != "Z" || m.paramTypeStrings() != listOf("Landroid/content/Context;")) continue
                    if (m.implementation == null) continue
                    m.wrapBooleanReturn("shouldThrottleCellularBandwidth")
                    bwSavingHooked++
                }
            }
        }

        if (bwCapHooked == 0 || bwSavingHooked == 0) {
            throw PatchException("Netflix cellular bitrate cap hooks incomplete (bwCap=$bwCapHooked, bwSaving=$bwSavingHooked)")
        }
    }
}

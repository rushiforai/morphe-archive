/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/CustomSeekStepPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Customizable double-tap seek duration (5s–30s)

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private val seekStepOption = intOption(
    key = "defaultSeekStepSeconds",
    default = 15,
    values = mapOf(
        "5 seconds" to 5,
        "10 seconds (Stock)" to 10,
        "15 seconds" to 15,
        "20 seconds" to 20,
        "30 seconds" to 30,
    ),
    title = "Default double-tap seek step",
    description = "Initial double-tap skip duration in seconds (changeable live in Settings).",
    required = true,
) { it in 3..60 }

@Suppress("unused")
val customSeekStepPatch = patch(
    name = "Custom Double-Tap Seek Duration",
    description = "Sets exact double-tap forward and backward seek intervals (5s–30s).",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    seekStepOption()

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.CUSTOM_SEEK_STEP)
        applyNetflixDefault("nf_seek_step_seconds", (seekStepOption.value ?: 15).toString())

        var patchedCount = 0
        classDefForEach { cls ->
            val isPlayerPresenter = cls.methods.any { "PlayerPresenter" in it.stringConstants() }
            if (!isPlayerPresenter) return@classDefForEach

            val targetMethods = cls.methods.filter { m ->
                m.returnType == "J" &&
                    m.parameterTypes.size == 3 &&
                    m.parameterTypes[1].toString() == "Z" &&
                    m.parameterTypes[2].toString() == "I" &&
                    m.implementation?.instructions?.any { ins ->
                        ins is WideLiteralInstruction && ins.wideLiteral == 10L
                    } == true &&
                    m.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.SGET_OBJECT &&
                            ((ins as ReferenceInstruction).reference as? FieldReference)?.let { f ->
                                f.type == f.definingClass
                            } == true
                    } == true
            }
            if (targetMethods.isEmpty()) return@classDefForEach

            val mutableCls = mutableClassDefBy(cls)
            for (orig in targetMethods) {
                val method = mutableCls.methods.first {
                    it.name == orig.name && it.parameterTypes == orig.parameterTypes && it.returnType == orig.returnType
                }
                val insns = method.implementation!!.instructions.toList()
                val tenIdx = insns.indexOfFirst {
                    (it.opcode == Opcode.CONST_4 || it.opcode == Opcode.CONST_16 || it.opcode == Opcode.CONST) &&
                        (it as WideLiteralInstruction).wideLiteral == 10L &&
                        (it as? OneRegisterInstruction) != null
                }
                if (tenIdx < 0) continue
                val reg = (insns[tenIdx] as OneRegisterInstruction).registerA
                method.addInstructions(
                    tenIdx + 1,
                    """
                        invoke-static/range {v$reg .. v$reg}, $RUNTIME_CLASS->getSeekStepSeconds(I)I
                        move-result v$reg
                    """.trimIndent(),
                )
                patchedCount++
            }
        }
        if (patchedCount == 0) {
            throw PatchException("Netflix double-tap seek step method not found")
        }
    }
}

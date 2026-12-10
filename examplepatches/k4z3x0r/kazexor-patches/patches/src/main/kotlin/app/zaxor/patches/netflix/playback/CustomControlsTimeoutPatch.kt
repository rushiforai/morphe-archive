/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/CustomControlsTimeoutPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Customizable player HUD auto-hide timeout

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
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
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val customControlsTimeoutPatch = bytecodePatch(
    name = "Custom player controls auto-hide timeout",
    description = "Lets you customize how quickly the player controls overlay fades out (1.5s, 3s, 5s, 10s, or Never auto-hide). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val defaultTimeoutMs by intOption(
        key = "defaultControlsTimeoutMs",
        default = 3000,
        values = mapOf(
            "1.5 seconds (Fast)" to 1500,
            "3 seconds (Default)" to 3000,
            "5 seconds" to 5000,
            "10 seconds" to 10000,
            "Never auto-hide" to 0,
        ),
        title = "Default controls auto-hide timeout",
        description = "Initial player controls auto-hide duration when enabled in Settings.",
        required = true,
    ) { it in setOf(0, 1500, 3000, 5000, 10000) }

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.CUSTOM_CONTROLS_TIMEOUT)
        applyNetflixDefault("nf_controls_timeout_ms", (defaultTimeoutMs ?: 3000).toString())

        var hooked = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || hooked > 0) return@classDefForEach
            val isPlayerFragment = cls.methods.any {
                "_seekToTimestampOfCurrentPlayable: Playback session is null. Cannot seek to timestamp." in it.stringConstants()
            }
            if (!isPlayerFragment) return@classDefForEach

            val mutCls = mutableClassDefBy(cls.type)
            for (m in mutCls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.parameterTypes.isNotEmpty() || m.returnType != "Z") continue
                val insns = m.implementation?.instructions?.toList() ?: continue

                val callsElapsed = insns.any { ins ->
                    (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                            ref.definingClass == "Landroid/os/SystemClock;" && ref.name == "elapsedRealtime"
                        } == true
                }
                if (!callsElapsed) continue

                val timeoutCallIdx = insns.indexOfFirst { ins ->
                    (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                            ref.returnType == "I" &&
                                ref.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;", "I", "Z")
                        } == true
                }
                if (timeoutCallIdx >= 0 && timeoutCallIdx + 1 < insns.size && insns[timeoutCallIdx + 1].opcode == Opcode.MOVE_RESULT) {
                    val reg = (insns[timeoutCallIdx + 1] as OneRegisterInstruction).registerA
                    m.addInstructions(
                        timeoutCallIdx + 2,
                        """
                            invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->overridePlayerControlsTimeoutMs(I)I
                            move-result v$reg
                        """.trimIndent(),
                    )
                    hooked++
                    break
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Netflix PlayerFragment controls auto-hide timeout check not found")
        }
    }
}

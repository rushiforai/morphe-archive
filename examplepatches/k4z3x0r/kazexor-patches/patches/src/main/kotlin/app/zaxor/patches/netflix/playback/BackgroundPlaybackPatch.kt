/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/BackgroundPlaybackPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Background playback (live-toggleable)
// Portions derived from semicoloncolonel/mobile-morphe-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val MARKER = ", allowBackgroundPlayback="

internal object BackgroundPlaybackConfigFingerprint : Fingerprint(
    strings = listOf(MARKER),
    custom = { method, _ ->
        method.implementation?.instructions?.any { it.opcode == Opcode.IGET_BOOLEAN } == true
    },
)

@Suppress("unused")
val backgroundPlaybackPatch = bytecodePatch(
    name = "Keep playing in background",
    description = "Keeps Netflix playing when you leave the app or turn off the screen. [Toggle in Settings: Restart]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.BACKGROUND_PLAYBACK)

        val matches = BackgroundPlaybackConfigFingerprint.matchAll().toList()
        if (matches.isEmpty()) {
            throw PatchException("Netflix background-playback config not found")
        }

        var patchedCount = 0
        for (match in matches) {
            val toString = match.method
            val configType = toString.definingClass
            val instructions = toString.implementation!!.instructions.toList()
            val markerIndex = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    ((it as ReferenceInstruction).reference as StringReference).string == MARKER
            }
            if (markerIndex < 0) continue

            // In EntrypointConfiguration(isOverlay=..., allowBackgroundPlayback=...), `allowBackgroundPlayback`
            // is the last boolean field read in toString() (D8 may schedule iget-boolean before const-string).
            val flagField = instructions.mapNotNull { ins ->
                if (ins.opcode == Opcode.IGET_BOOLEAN) {
                    (ins as ReferenceInstruction).reference as FieldReference
                } else {
                    null
                }
            }.lastOrNull() ?: continue

            val constructors = mutableClassDefBy(configType).methods.filter { method ->
                method.name == "<init>" &&
                    method.implementation?.instructions?.any {
                        it.opcode == Opcode.IPUT_BOOLEAN &&
                            ((it as ReferenceInstruction).reference as? FieldReference)?.let { ref ->
                                ref.definingClass == flagField.definingClass && ref.name == flagField.name
                            } == true
                    } == true
            }
            for (constructor in constructors) {
                val insns = constructor.implementation!!.instructions.toList()
                for (storeIndex in insns.indices.reversed()) {
                    val ins = insns[storeIndex]
                    if (ins.opcode == Opcode.IPUT_BOOLEAN &&
                        ((ins as ReferenceInstruction).reference as? FieldReference)?.let { ref ->
                            ref.definingClass == flagField.definingClass && ref.name == flagField.name
                        } == true
                    ) {
                        val valueReg = (ins as TwoRegisterInstruction).registerA
                        constructor.addInstructions(
                            storeIndex,
                            """
                                invoke-static/range {v$valueReg .. v$valueReg}, $RUNTIME_CLASS->shouldAllowBackgroundPlayback(Z)Z
                                move-result v$valueReg
                            """.trimIndent(),
                        )
                        patchedCount++
                    }
                }
            }
        }
        if (patchedCount == 0) {
            throw PatchException("Netflix allowBackgroundPlayback constructor not found")
        }
    }
}

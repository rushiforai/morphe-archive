/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/SkipStillWatchingPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Auto-confirm "Are you still watching?" interrupter

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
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
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object InterrupterContinueFingerprint : Fingerprint(
    strings = listOf("interrupterContinueWatchingButtonTestTag"),
)

@Suppress("unused")
val skipStillWatchingPatch = bytecodePatch(
    name = "Skip \"Are you still watching?\" prompt",
    description = "Automatically confirms Continue Watching when Netflix's binge-watching interrupter prompt appears. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.SKIP_STILL_WATCHING)

        val method = InterrupterContinueFingerprint.methodOrNull
            ?: throw PatchException("Netflix interrupter Continue Watching method not found")
        val insns = method.implementation!!.instructions.toList()

        val initIndex = insns.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_DIRECT &&
                ((ins as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                    ref.name == "<init>" && ref.parameterTypes.size == 2 && ref.parameterTypes[1].toString() == "B"
                } == true
        }
        if (initIndex < 0) {
            throw PatchException("Netflix interrupter onClick lambda not found")
        }
        val onClickReg = (insns[initIndex] as FiveRegisterInstruction).registerC
        method.addInstruction(
            initIndex + 1,
            "invoke-static/range { v$onClickReg .. v$onClickReg }, $RUNTIME_CLASS->onInterrupterCta(Ljava/lang/Object;)V",
        )
    }
}

/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/home/HomePullToRefreshPatch.kt
// Kotlin / Morphe Patcher / Enables Home pull-to-refresh (live-toggleable via SpotifyHooks).

package app.zaxor.patches.spotify.home

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_HOME
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.HOOKS_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SWIPE = "Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;"

private fun isFlagCall(op: Opcode) = op == Opcode.INVOKE_INTERFACE || op == Opcode.INVOKE_VIRTUAL

@Suppress("unused")
val homePullToRefreshPatch = patch(
    name = "Native Home feed pull-to-refresh",
    description = "Turns on Spotify's built-in pull-to-refresh on the Home feed (live-toggleable in Aurora Hub).",
    default = true,
) {
    category(CATEGORY_HOME)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HOME_PULL_TO_REFRESH)
        var patched = 0
        classDefForEach { classDef ->
            if (classDef.type == SWIPE) return@classDefForEach
            val candidates = classDef.methods.filter { m ->
                m.name == "<init>" && m.implementation?.instructions?.any { i ->
                    i is ReferenceInstruction && (i.reference as? MethodReference)
                        ?.let { it.definingClass == SWIPE && it.name == "setEnabled" } == true
                } == true
            }
            for (method in candidates) {
                val m = mutableClassDefBy(classDef).methods.first { it == method }
                val insns = m.implementation!!.instructions.toList()
                val setIdx = insns.indexOfFirst {
                    it is ReferenceInstruction && (it.reference as? MethodReference)
                        ?.let { r -> r.definingClass == SWIPE && r.name == "setEnabled" } == true
                }
                val getterIdx = (setIdx - 1 downTo 0).firstOrNull { idx ->
                    val i = insns[idx]
                    isFlagCall(i.opcode) && i is ReferenceInstruction &&
                        (i.reference as? MethodReference)?.let { r ->
                            r.returnType == "Z" && r.parameterTypes.isEmpty()
                        } == true && insns.getOrNull(idx + 1)?.opcode == Opcode.MOVE_RESULT
                } ?: throw PatchException("Pull-to-refresh flag getter not found before setEnabled")
                val flagRef = (insns[getterIdx] as ReferenceInstruction).reference as MethodReference
                val sites = insns.indices.filter { idx ->
                    val i = insns[idx]
                    isFlagCall(i.opcode) && i is ReferenceInstruction &&
                        (i.reference as? MethodReference)?.let { r ->
                            r.definingClass == flagRef.definingClass && r.name == flagRef.name
                        } == true && insns.getOrNull(idx + 1)?.opcode == Opcode.MOVE_RESULT
                }.sortedDescending()
                for ((siteNum, idx) in sites.withIndex()) {
                    val reg = (insns[idx + 1] as OneRegisterInstruction).registerA
                    val afterMove = m.getInstruction(idx + 2)
                    val lbl = "zx_ptr_${patched}_$siteNum"
                    m.addInstructionsWithLabels(
                        idx + 2,
                        """
                            if-nez v$reg, :$lbl
                            invoke-static {}, $HOOKS_CLASS->isHomePullToRefreshEnabled()Z
                            move-result v$reg
                        """.trimIndent(),
                        ExternalLabel(lbl, afterMove),
                    )
                }
                patched++
            }
        }
        if (patched == 0) throw PatchException("Home SwipeRefreshLayout constructor not found")
    }
}

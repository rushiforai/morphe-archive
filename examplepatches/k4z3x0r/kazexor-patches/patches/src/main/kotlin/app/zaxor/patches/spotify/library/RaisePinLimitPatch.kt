/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/library/RaisePinLimitPatch.kt
// Kotlin / Morphe Patcher / Raises the client-side "Your Library" pin limit.
// Own RE of 9.2.8.2987: interface `p.eih0` (library page state) declares `h()I` = maxPinnedItems
// (appended after ", maxPinnedItems=" in `p.vqu1.s`); concrete `p.lih0.h()` returns a server-supplied field.
// The interface is found via the toString helper, implementers via `implements`, each `return vX` of h()I
// is routed through SpotifyPinLimit.raise(int). The server may still reject pins above its own cap.

package app.zaxor.patches.spotify.library

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_HOME
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_PREFIX
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val MAX_PINNED_MARKER = ", maxPinnedItems="

/** Index of the `h()I` interface call whose result is appended after [MAX_PINNED_MARKER], or -1. */
internal fun maxPinnedGetterIndex(insns: List<Instruction>): Int {
    val marker = insns.indexOfFirst {
        it is ReferenceInstruction && (it.reference as? StringReference)?.string == MAX_PINNED_MARKER
    }
    if (marker < 0) return -1
    return (marker - 1 downTo 0).firstOrNull { idx ->
        val i = insns[idx]
        i.opcode == Opcode.INVOKE_INTERFACE &&
            (i as ReferenceInstruction).reference.let { it is MethodReference && it.returnType == "I" && it.parameterTypes.isEmpty() } &&
            insns.getOrNull(idx + 1)?.opcode == Opcode.MOVE_RESULT
    } ?: -1
}

@Suppress("unused")
val raisePinLimitPatch = patch(
    name = "Unlock Library 20-pin capacity",
    description = "Lets Your Library show and accept more pinned items than Spotify's default limit.",
    default = true,
) {
    category(CATEGORY_HOME)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.RAISE_PIN_LIMIT)
        var iface: String? = null
        var getter: String? = null
        classDefForEach { cd ->
            for (m in cd.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val idx = maxPinnedGetterIndex(insns)
                if (idx >= 0) {
                    val ref = (insns[idx] as ReferenceInstruction).reference as MethodReference
                    iface = ref.definingClass
                    getter = ref.name
                }
            }
        }
        val ifaceType = iface ?: throw PatchException("maxPinnedItems interface not found")
        val getterName = getter!!

        var patched = 0
        classDefForEach { cd ->
            if (AccessFlags.INTERFACE.isSet(cd.accessFlags) || AccessFlags.ABSTRACT.isSet(cd.accessFlags)) return@classDefForEach
            if (ifaceType !in cd.interfaces) return@classDefForEach
            val target: Method = cd.methods.firstOrNull {
                it.name == getterName && it.returnType == "I" && it.parameterTypes.isEmpty() && it.implementation != null
            } ?: return@classDefForEach
            val m = mutableClassDefBy(cd).methods.first { it == target }
            val insns = m.implementation!!.instructions.toList()
            for (idx in insns.indices.reversed()) {
                val i = insns[idx]
                if (i.opcode != Opcode.RETURN) continue
                val reg = (i as OneRegisterInstruction).registerA
                m.addInstructions(
                    idx,
                    "invoke-static {v$reg}, ${EXTENSION_PREFIX}SpotifyPinLimit;->raise(I)I\nmove-result v$reg",
                )
            }
            patched++
        }
        if (patched == 0) throw PatchException("No maxPinnedItems implementation found")
    }
}
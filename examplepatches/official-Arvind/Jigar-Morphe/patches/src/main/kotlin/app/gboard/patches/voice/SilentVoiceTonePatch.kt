/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gboard.patches.voice

import app.jigar.patches.universal.menuFlagPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * The trace label Gboard's voice sound class writes around the AudioTrack it plays the voice tones with. It is the
 * one stable thing in that class: the class name, the raw resources it plays and the method names are all renamed
 * on every Gboard build, and the resource ids change with them.
 */
private const val AUDIO_TRACK_LABEL = "createAndWriteAudioTrack"

/**
 * Gboard: no start or stop tone when voice typing (or Rambler) begins.
 *
 * Gboard's voice sound class has two public no-argument methods, one per tone, and both hand work to one private
 * method taking the raw resource to play. That method is wrapped here: Jigar is asked first, and when the answer is
 * "silent" it returns before an AudioTrack is built. The switch on the Jigar Morphe screen decides, so it applies
 * to the next thing you dictate without repatching.
 */
internal val silentVoiceTone = bytecodePatch {
    dependsOn(menuFlagPatch("app.jigar.menu.gboardsilent"))

    execute {
        var target: Pair<String, String>? = null
        var matches = 0
        classDefForEach { def ->
            if (def.type.startsWith("Lapp/")) return@classDefForEach
            for (method in def.methods) {
                if (method.parameterTypes != listOf("I") || method.returnType != "V") continue
                val strings = method.implementation?.instructions?.mapNotNull {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                } ?: continue
                if (AUDIO_TRACK_LABEL !in strings) continue
                target = def.type to method.name
                matches++
            }
        }
        val (type, name) = target ?: throw PatchException("Gboard: voice sound player not found")
        if (matches != 1) throw PatchException("Gboard: voice sound player matched $matches times")

        // p1 is the raw resource id; the method is not static, so p0 is the instance. v0 is free at the first
        // instruction (the original body writes it before reading it), so it holds the answer.
        mutableClassDefBy(type).methods.first {
            it.name == name && it.parameterTypes == listOf("I") && it.returnType == "V"
        }.addInstructions(
            0,
            """
                invoke-static {}, Lapp/jigar/extension/GboardVoiceSound;->silent()Z
                move-result v0
                if-eqz v0, :jigar_voice_tone
                return-void
                :jigar_voice_tone
            """,
        )
    }
}

/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.gboard.patches.voice

import app.gboard.patches.flags.gboardFlagHook
import app.gboard.patches.flags.gboardMenuEntryPatch
import app.gboard.patches.shared.Constants
import app.loki.patches.universal.menuFlagPatch
import app.loki.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Gboard's voice time-out: ends a voice session after a pause. Its log tag survives R8. */
private const val TIME_OUT = "com/google/android/apps/inputmethod/libs/voiceime/base/TimeOutTaskRunner"

private fun Method.loads(text: String) = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == text
} == true

private fun Method.isUpdate() = parameterTypes.size == 1 && returnType == "V" && loads("onTranscriptionUpdate")

private fun Method.isLevel() = parameterTypes == listOf("I") && returnType == "V" && loads("onSpeechLevelUpdate")

private fun Method.isStart() = parameterTypes.isEmpty() && returnType == "V" && loads("onStartSuccess")

private fun FieldReference.smali() = "$definingClass->$name:$type"

/**
 * The voice manager's listener gets every piece of text the recogniser hears ("onTranscriptionUpdate") and the
 * start of every session ("onStartSuccess"). The listener holds the voice manager, which holds Gboard's time-out
 * and knows whether this session is Rambler. Loki is told about each piece of text and restarts a countdown; when
 * it runs out, Gboard's own time-out ends the session, as it does for standard voice typing after a pause.
 */
@Suppress("unused")
val gboardRamblerAutoStopPatch = bytecodePatch(
    name = "Rambler auto-stop (Gboard)",
    description = "Rambler stops by itself after 3, 5, 10 or 20 seconds of silence. Off until you pick a time.",
) {
    category("Feature")
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(gboardFlagHook, menuPatch, gboardMenuEntryPatch, menuFlagPatch("app.loki.menu.gboardramblerstop"))
    execute {
        var listener: ClassDef? = null
        var timeOut: String? = null
        classDefForEach { def ->
            if (def.methods.any { it.name == "<clinit>" && it.loads(TIME_OUT) }) timeOut = def.type
            if (def.methods.any { it.isUpdate() } && def.methods.any { it.isStart() }) {
                if (listener != null) throw PatchException("Gboard: two voice listeners found")
                listener = def
            }
        }
        val found = listener ?: throw PatchException("Gboard: voice listener not found")
        val timer = timeOut ?: throw PatchException("Gboard: voice time-out not found")
        val mutable = mutableClassDefBy(found)
        val update = mutable.methods.first { it.isUpdate() }
        val start = mutable.methods.first { it.isStart() }

        val code = update.implementation!!.instructions.toList()
        // The listener's field holding the voice manager, then the first boolean the update reads from it: whether
        // this is a Rambler session (Gboard restarts its own time-out on new text only when it is not).
        val manager = code.firstNotNullOfOrNull { ins ->
            if (ins.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
            ((ins as ReferenceInstruction).reference as FieldReference).takeIf { it.definingClass == found.type }
        } ?: throw PatchException("Gboard: voice manager field not found")
        val rambler = code.firstNotNullOfOrNull { ins ->
            if (ins.opcode != Opcode.IGET_BOOLEAN) return@firstNotNullOfOrNull null
            ((ins as ReferenceInstruction).reference as FieldReference).takeIf { it.definingClass == manager.type }
        } ?: throw PatchException("Gboard: Rambler session field not found")
        // The time-out field the listener itself reads (the manager keeps a second, private one it cannot reach).
        val timerRef = code.firstNotNullOfOrNull { ins ->
            if (ins.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
            ((ins as ReferenceInstruction).reference as FieldReference)
                .takeIf { it.definingClass == manager.type && it.type == timer }
        }?.smali() ?: throw PatchException("Gboard: voice time-out field not found")

        if (update.implementation!!.registerCount - update.parameterTypes.size - 1 < 2) {
            throw PatchException("Gboard: no free registers in the voice listener")
        }
        update.addInstructions(
            0,
            """
                iget-object v0, p0, ${manager.smali()}
                iget-boolean v1, v0, ${rambler.smali()}
                iget-object v0, v0, $timerRef
                invoke-static {v0, v1}, Lapp/loki/extension/GboardRambler;->heard(Ljava/lang/Object;Z)V
            """.trimIndent(),
        )
        start.addInstructions(0, "invoke-static {}, Lapp/loki/extension/GboardRambler;->started()V")

        // Rambler sends no text until it stops, but its voice level arrives many times a second: that is what
        // tells talking from silence.
        val level = mutable.methods.firstOrNull { it.isLevel() } ?: throw PatchException("Gboard: voice level not found")
        val levelRegs = level.implementation!!.registerCount
        if (levelRegs - 2 < 2 || levelRegs - 1 > 15) throw PatchException("Gboard: voice level registers out of range")
        level.addInstructions(
            0,
            """
                iget-object v0, p0, ${manager.smali()}
                iget-boolean v1, v0, ${rambler.smali()}
                iget-object v0, v0, $timerRef
                invoke-static {v0, v1, p1}, Lapp/loki/extension/GboardRambler;->level(Ljava/lang/Object;ZI)V
            """.trimIndent(),
        )
    }
}

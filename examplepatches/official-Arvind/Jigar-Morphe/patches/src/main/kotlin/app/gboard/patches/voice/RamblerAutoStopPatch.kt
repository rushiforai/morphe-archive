/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gboard.patches.voice

import app.gboard.patches.flags.gboardFlagHook
import app.gboard.patches.flags.gboardMenuEntryPatch
import app.gboard.patches.shared.Constants
import app.jigar.patches.universal.menuFlagPatch
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Gboard's voice time-out: ends a voice session after a pause. Its log tag survives R8. */
private const val TIME_OUT = "com/google/android/apps/inputmethod/libs/voiceime/base/TimeOutTaskRunner"

private fun Method.loads(text: String) = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == text
} == true

private fun Method.isUpdate() = parameterTypes.size == 1 && returnType == "V" && loads("onTranscriptionUpdate")

private fun Method.isLevel() = parameterTypes == listOf("I") && returnType == "V" && loads("onSpeechLevelUpdate")

private fun Method.isStart() = parameterTypes.isEmpty() && returnType == "V" && loads("onStartSuccess")

private fun Method.isRecognizing() = parameterTypes.isEmpty() && returnType == "V" && loads("onRecognizing")

private fun Method.isPaused() = parameterTypes.isEmpty() && returnType == "V" && loads("onRecognitionPaused")

private const val AUDIO_RECORD = "Landroid/media/AudioRecord;"

private fun MethodReference.isMicRead() = definingClass == AUDIO_RECORD && name == "read"

private fun FieldReference.smali() = "$definingClass->$name:$type"

/**
 * Every engine Rambler can run on (Google's server, on-device SODA, Rambler Lite) reads the microphone through
 * AudioRecord.read, and none of them tells the keyboard when the user stops talking. Each of those reads in the app
 * is sent through Jigar (same arguments, same result), so Jigar hears the sound and decides "talking" itself.
 *
 * The voice manager's listener gets every piece of text the recogniser hears ("onTranscriptionUpdate") and the
 * start of every session ("onStartSuccess"). The listener holds the voice manager, which holds Gboard's time-out
 * and knows whether this session is Rambler. Jigar is told about each piece of text and restarts a countdown; when
 * it runs out, Gboard's own time-out ends the session, as it does for standard voice typing after a pause.
 */
@Suppress("unused")
val gboardRamblerAutoStopPatch = bytecodePatch(
    name = "Rambler auto-stop (Gboard)",
    description = "Rambler stops by itself after 3, 5, 10 or 20 seconds of silence. Off until you pick a time.",
) {
    category("Feature")
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(gboardFlagHook, menuPatch, gboardMenuEntryPatch, menuFlagPatch("app.jigar.menu.gboardramblerstop"))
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
                invoke-static {v0, v1}, Lapp/jigar/extension/GboardRambler;->heard(Ljava/lang/Object;Z)V
            """.trimIndent(),
        )
        start.addInstructions(0, "invoke-static {}, Lapp/jigar/extension/GboardRambler;->started()V")

        // Rambler sends no text until it stops, but its voice level arrives many times a second: that is what
        // tells talking from silence.
        // Every engine reports "speech started": it restarts the countdown.
        val recognizing = mutable.methods.firstOrNull { it.isRecognizing() }
            ?: throw PatchException("Gboard: speech start not found")
        if (recognizing.implementation!!.registerCount - 1 < 2) throw PatchException("Gboard: no free registers in speech start")
        recognizing.addInstructions(
            0,
            """
                iget-object v0, p0, ${manager.smali()}
                iget-boolean v1, v0, ${rambler.smali()}
                iget-object v0, v0, $timerRef
                invoke-static {v0, v1}, Lapp/jigar/extension/GboardRambler;->recognizing(Ljava/lang/Object;Z)V
            """.trimIndent(),
        )
        // The server engine's end of speech arrives as a pause; logged only (the method has no spare register).
        val paused = mutable.methods.firstOrNull { it.isPaused() } ?: throw PatchException("Gboard: speech pause not found")
        paused.addInstructions(0, "invoke-static {}, Lapp/jigar/extension/GboardRambler;->paused()V")

        // The microphone: send every AudioRecord.read in the app through Jigar (same registers, same result).
        val readers = mutableListOf<Pair<String, String>>()
        classDefForEach { def ->
            if (def.type.startsWith("Lapp/jigar/")) return@classDefForEach
            def.methods.forEach { m ->
                if (m.implementation?.instructions?.any { ins ->
                        (ins as? ReferenceInstruction)?.reference.let { it is MethodReference && it.isMicRead() }
                    } == true) readers += def.type to "${m.name}${m.parameterTypes.joinToString("")}${m.returnType}"
            }
        }
        if (readers.isEmpty()) throw PatchException("Gboard: no microphone reads found")
        var swapped = 0
        readers.distinct().forEach { (type, key) ->
            val method = mutableClassDefBy(type).methods.first {
                "${it.name}${it.parameterTypes.joinToString("")}${it.returnType}" == key
            }
            method.implementation!!.instructions.toList().forEachIndexed { index, ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                if (!ref.isMicRead()) return@forEachIndexed
                val proto = "($AUDIO_RECORD${ref.parameterTypes.joinToString("")})${ref.returnType}"
                val target = "Lapp/jigar/extension/GboardRambler;->read$proto"
                val smali = when (ins) {
                    is Instruction35c -> {
                        val regs = listOf(ins.registerC, ins.registerD, ins.registerE, ins.registerF, ins.registerG)
                            .take(ins.registerCount).joinToString(", ") { "v$it" }
                        "invoke-static {$regs}, $target"
                    }
                    is Instruction3rc -> {
                        val last = ins.startRegister + ins.registerCount - 1
                        "invoke-static/range {v${ins.startRegister} .. v$last}, $target"
                    }
                    else -> throw PatchException("Gboard: unexpected microphone read in $type")
                }
                method.replaceInstruction(index, smali)
                swapped++
            }
        }
        if (swapped == 0) throw PatchException("Gboard: microphone reads not rerouted")

        // 5. The end of a dictation session, so a rotation can be read back: which call finished it.
        for (marker in listOf("onStopListening", "onEndOfSpeech")) {
            val ended = mutable.methods.firstOrNull {
                it.parameterTypes.isEmpty() && it.returnType == "V" && it.loads(marker) &&
                    (it.implementation?.instructions?.count() ?: 0) > 0
            } ?: continue
            if (ended.implementation!!.registerCount < 1) continue
            ended.addInstructions(
                0,
                """
                    const-string v0, "$marker"
                    invoke-static {v0}, Lapp/jigar/extension/GboardRambler;->ended(Ljava/lang/String;)V
                """.trimIndent(),
            )
        }

        val level = mutable.methods.firstOrNull { it.isLevel() } ?: throw PatchException("Gboard: voice level not found")
        val levelRegs = level.implementation!!.registerCount
        val levelLocals = levelRegs - 2
        // The level arrives in p1, which can sit above v15 in a larger build and cannot be encoded in a 35c invoke.
        // A local copy is used when the method has room for one; otherwise the argument is passed as it is.
        val levelCall = when {
            levelLocals >= 3 -> """
                move-object/from16 v0, p0
                iget-object v0, v0, ${manager.smali()}
                move/from16 v1, p1
                iget-boolean v2, v0, ${rambler.smali()}
                iget-object v0, v0, $timerRef
                invoke-static {v0, v2, v1}, Lapp/jigar/extension/GboardRambler;->level(Ljava/lang/Object;ZI)V
            """.trimIndent()
            levelLocals == 2 && levelRegs - 1 <= 15 -> """
                iget-object v0, p0, ${manager.smali()}
                iget-boolean v1, v0, ${rambler.smali()}
                iget-object v0, v0, $timerRef
                invoke-static {v0, v1, p1}, Lapp/jigar/extension/GboardRambler;->level(Ljava/lang/Object;ZI)V
            """.trimIndent()
            else -> throw PatchException("Gboard: voice level registers out of range (locals=$levelLocals, registers=$levelRegs)")
        }
        level.addInstructions(0, levelCall)
    }
}

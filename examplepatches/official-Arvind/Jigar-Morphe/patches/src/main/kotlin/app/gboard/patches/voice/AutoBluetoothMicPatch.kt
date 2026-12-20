/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gboard.patches.voice

import app.jigar.patches.universal.menuFlagPatch
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** The type Gboard keeps its "use the Bluetooth microphone" setting in. */
private const val SUPPLIER = "Ljava/util/function/Supplier;"
private const val BLUETOOTH_LABEL = "findValidatedBluetoothAudioDevice"
private const val OUR_CALL = "Lapp/jigar/extension/GboardBluetooth;->use(Ljava/util/function/Supplier;)Ljava/lang/Object;"

/**
 * Gboard: dictation uses a connected Bluetooth headset's microphone, automatically.
 *
 * Gboard's dictation audio class reads its "use Bluetooth" setting through a {@code Supplier} in the places that
 * decide which microphone feeds the recogniser. Every one of those reads is routed through Jigar, which answers "yes"
 * while a headset with a microphone is connected and the switch on the Jigar Morphe screen is on. Gboard's own
 * setting is left untouched underneath, so turning the switch off restores it exactly.
 */
internal val autoBluetoothMic = bytecodePatch {
    dependsOn(menuFlagPatch("app.jigar.menu.gboardbtmic"))

    execute {
        var patched = 0
        var classes = 0
        val candidates = mutableListOf<Int>()
        classDefForEach { def ->
            if (def.type.startsWith("Lapp/")) return@classDefForEach
            // Gboard's dictation audio class names its own helpers in the trace labels it writes.
            val isDictationAudio = def.methods.any { method ->
                method.implementation?.instructions?.any { instruction ->
                    (instruction as? ReferenceInstruction)?.reference.let {
                        (it as? StringReference)?.string == BLUETOOTH_LABEL
                    }
                } == true
            }
            if (!isDictationAudio) return@classDefForEach
            classes++

            for (method in def.methods) {
                val implementation = method.implementation ?: continue
                val targets = mutableListOf<Pair<Int, Int>>()
                var seen = 0
                implementation.instructions.forEachIndexed { index, instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@forEachIndexed
                    if (!reference.definingClass.contains("ExternalSyntheticApiModelOutline")) return@forEachIndexed
                    if (reference.parameterTypes.size != 1) return@forEachIndexed
                    if (!reference.parameterTypes[0].toString().equals(SUPPLIER)) return@forEachIndexed
                    seen++
                    val register = (instruction as FiveRegisterInstruction).registerC
                    targets += index to register
                }
                candidates += seen
                if (targets.isEmpty()) continue
                val mutable = mutableClassDefBy(def.type).methods.first {
                    it.name == method.name && it.parameterTypes == method.parameterTypes
                }
                for ((index, register) in targets) {
                    mutable.replaceInstruction(index, "invoke-static {v$register}, $OUR_CALL")
                    patched++
                }
            }
        }
        if (classes == 0) throw PatchException("Gboard: dictation audio class not found")
        if (patched == 0) throw PatchException("Gboard: Bluetooth microphone setting not found in $classes class(es), candidates=$candidates")
    }
}

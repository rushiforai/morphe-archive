/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches),
 * GPLv3, and re-resolved for IMDb 9.3.8.109380300.
 */

package dev.hyzor.patches.imdb.shared

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private fun Instruction.constString(): String? {
    if (opcode != Opcode.CONST_STRING && opcode != Opcode.CONST_STRING_JUMBO) return null
    return ((this as ReferenceInstruction).reference as StringReference).string
}

/**
 * Replaces every `const-string` whose value [transform] maps to a new value.
 * [transform] returns null to keep a string.
 *
 * Scans immutable class definitions first and makes mutable only the classes that hold a
 * match, so the remaining classes are not recompiled into new DEX files.
 *
 * @return how many instructions were changed.
 */
internal fun replaceStrings(transform: (String) -> String?): Int {
    val targets = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        val hit = classDef.methods.any { method ->
            method.implementation?.instructions?.any { instruction ->
                instruction.constString()?.let(transform) != null
            } == true
        }
        if (hit) targets += classDef
    }

    var changed = 0
    targets.forEach { classDef ->
        mutableClassDefBy(classDef).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.forEachIndexed { index, instruction ->
                val value = instruction.constString() ?: return@forEachIndexed
                val replacement = transform(value) ?: return@forEachIndexed
                val register = (instruction as OneRegisterInstruction).registerA
                val reference = ImmutableStringReference(replacement)
                method.replaceInstruction(
                    index,
                    if (instruction.opcode == Opcode.CONST_STRING) {
                        BuilderInstruction21c(Opcode.CONST_STRING, register, reference)
                    } else {
                        BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, register, reference)
                    },
                )
                changed++
            }
        }
    }
    return changed
}

/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Computes the Dalvik register numbers backing the given zero-based parameter indices
 * (where index 0 is `this` for instance methods, or the first explicit parameter for static methods).
 * Wide parameters (`J` / `D`) occupy two consecutive registers.
 */
internal fun parameterRegistersFor(method: Method, vararg paramIndices: Int): Set<Int> {
    val impl = method.implementation ?: return emptySet()
    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    val paramTypes = buildList {
        if (!isStatic) add(method.definingClass)
        method.parameterTypes.forEach { add(it.toString()) }
    }
    val totalParamRegs = paramTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
    val firstParamReg = impl.registerCount - totalParamRegs
    if (firstParamReg < 0) return emptySet()

    val offsets = IntArray(paramTypes.size)
    var cursor = firstParamReg
    for (i in paramTypes.indices) {
        offsets[i] = cursor
        cursor += if (paramTypes[i] == "J" || paramTypes[i] == "D") 2 else 1
    }

    val regs = linkedSetOf<Int>()
    for (idx in paramIndices) {
        if (idx !in paramTypes.indices) return emptySet()
        regs += offsets[idx]
        if (paramTypes[idx] == "J" || paramTypes[idx] == "D") {
            regs += offsets[idx] + 1
        }
    }
    return regs
}

/**
 * Returns `true` if any instruction in [method] overwrites any Dalvik register belonging to
 * [paramIndices] (including wide register pairs whose upper half overlaps a parameter register).
 *
 * D8/R8 frequently reuses parameter registers (`p0`, `p1`, ...) for unrelated local variables later
 * in a method body, causing ART `VerifyError` when bytecode hooks reference `pN` right before
 * `return-void` (Issue #22 root cause).
 */
internal fun isParamRegisterClobbered(method: Method, vararg paramIndices: Int): Boolean {
    val impl = method.implementation ?: return true
    val watched = parameterRegistersFor(method, *paramIndices)
    if (watched.isEmpty()) return true
    for (ins in impl.instructions) {
        if (ins !is OneRegisterInstruction) continue
        if (ins.opcode.setsRegister() && ins.registerA in watched) return true
        if (ins.opcode.setsWideRegister() &&
            (ins.registerA in watched || (ins.registerA + 1) in watched)
        ) {
            return true
        }
    }
    return false
}

/**
 * Safely inserts a single smali [invokeInstruction] immediately before every `return-void`
 * in [method] using `replaceInstruction` + `addInstruction("return-void")` so all branch labels
 * targeting `return-void` execute the hook, after verifying that none of [referencedParamIndices]
 * are clobbered anywhere in the method body.
 */
internal fun insertSafeReturnVoidHook(
    method: MutableMethod,
    invokeInstruction: String,
    patchLabel: String,
    vararg referencedParamIndices: Int,
): Int {
    if (referencedParamIndices.isNotEmpty() && isParamRegisterClobbered(method, *referencedParamIndices)) {
        throw PatchException(
            "$patchLabel: parameter register(s) ${referencedParamIndices.toList()} clobbered by D8 in " +
                "${method.definingClass}->${method.name}; use entry-point capture + 0-arg exit hook instead.",
        )
    }
    val insns = method.implementation?.instructions?.toList() ?: return 0
    val returnIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }.reversed()
    for (retIdx in returnIndices) {
        method.replaceInstruction(retIdx, invokeInstruction)
        method.addInstruction(retIdx + 1, "return-void")
    }
    return returnIndices.size
}

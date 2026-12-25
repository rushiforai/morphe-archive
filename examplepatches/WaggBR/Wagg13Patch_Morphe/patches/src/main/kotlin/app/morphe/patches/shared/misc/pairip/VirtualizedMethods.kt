/*
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * reduzido aos membros usados pelo patch do DevCheck e adaptado ao
 * morphe-patcher 1.14.1 (app.morphe.util.getReference). Ver
 * RemovePairipVirtualizationPatch.kt no mesmo pacote.
 */
package app.morphe.patches.shared.misc.pairip

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val VM_RUNNER = "Lcom/pairip/VMRunner;"
private const val PAIRIP_PACKAGE = "Lcom/pairip/"

private fun Method.callsVmRunner() = implementation?.instructions?.any {
    it.getReference<MethodReference>()?.definingClass == VM_RUNNER
} == true

internal fun ClassDef.virtualizedMethods() =
    if (type.startsWith(PAIRIP_PACKAGE)) emptyList() else methods.filter { it.callsVmRunner() }

private fun Method.requireVirtualized() = check(callsVmRunner()) {
    "${descriptor(this)} is not a PairIP stub in this build"
}

internal fun MutableMethod.replaceVirtualizedBody(smali: String) {
    requireVirtualized()
    removeInstructions(0, instructions.size)
    addInstructions(0, smali)
}

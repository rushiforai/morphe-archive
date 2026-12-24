/*
 * Original work Copyright © 2026 hxreborn (GPL-3.0-only)
 * https://github.com/hxreborn/morphe-patches
 * Modified for DarkBytePatches structure.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.darkbyte.patches.shared.misc.pairip

import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.darkbyte.patches.shared.misc.smali.descriptor
import app.darkbyte.patches.shared.misc.smali.replaceMethod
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

internal fun MutableClass.replaceVirtualizedMethod(name: String, registers: Int, smali: String) {
    methods.single { it.name == name }.requireVirtualized()
    replaceMethod(name, registers, smali)
}
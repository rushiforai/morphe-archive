package app.mapsvoice.patches.settings

import app.mapsvoice.patches.addSettingsRow
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction

// "Morphe BYD Settings": one row in Maps' Settings (before About & help) for all of this bundle's Maps patches, instead
// of a row each. Each patch with settings calls addToBydSettings with its settings class: that turns the class's
// patched() on, so the page lists it, and the first one adds the row.

private const val HUB = "Lapp/mapsvoice/extension/settings/BydSettings;"

internal fun addToBydSettings(settingsClass: String) {
    turnOn(settingsClass)
    if (turnOn(HUB)) addSettingsRow(HUB, "Morphe BYD Settings")
}

/** Makes [type]'s patched() return true; false if it already did. */
private fun turnOn(type: String): Boolean {
    val method = mutableClassDefBy(type).methods.firstOrNull {
        it.name == "patched" && it.parameterTypes.isEmpty() && it.returnType == "Z"
    } ?: throw PatchException("$type has no patched()")
    val first = method.implementation!!.instructions.first()
    if (first.opcode == Opcode.CONST_4 && (first as NarrowLiteralInstruction).narrowLiteral == 1) return false
    method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    return true
}

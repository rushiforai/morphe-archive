package app.template.patches.castbox.player

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val LET_SCREEN_TURN_OFF = "Let the screen turn off in the player"
internal const val KEEP_SCREEN_ON_KEY = "player_keep_screen_on"

/**
 * Castbox and Podcast Republic (one code base) read the remote value player_keep_screen_on when the player opens, keep
 * its "enable" in a field (on by default, also when the value is unreadable) and then test that field: on adds the keep
 * screen on flag and registers a battery receiver. The field is set to false right before the test, on every way there.
 * Nothing is skipped: onDestroy unregisters the receiver only while the same field is true.
 */
internal fun MutableMethod.turnOffKeepScreenOn() {
    val where = "$LET_SCREEN_TURN_OFF: $definingClass->$name"
    val code = implementation!!.instructions.toList()
    fun reference(index: Int) = (code[index] as? ReferenceInstruction)?.reference
    fun next(after: Int, what: String, test: (Int) -> Boolean) = (after + 1 until code.size).firstOrNull(test)
        ?: throw PatchException("$where: $what was not found")

    val key = next(-1, KEEP_SCREEN_ON_KEY) { (reference(it) as? StringReference)?.string == KEEP_SCREEN_ON_KEY }
    val enable = next(key, "its enable value") { (reference(it) as? StringReference)?.string == "enable" }
    val store = next(enable, "the field of its enable value") { code[it].opcode == Opcode.IPUT_BOOLEAN }
    val field = reference(store) as FieldReference
    val read = next(store, "the test of ${field.name}") { code[it].opcode == Opcode.IGET_BOOLEAN && reference(it) == field }
    if (code.getOrNull(read + 1)?.opcode != Opcode.IF_EQZ) throw PatchException("$where: ${field.name} is not tested right after it is read")

    // The read overwrites its own target, so that register is free here.
    val (value, self) = (code[read] as TwoRegisterInstruction).let { it.registerA to it.registerB }
    if (value == self) throw PatchException("$where: ${field.name} is read into the register of its object")
    addInstructionsAtControlFlowLabelChecked(
        read,
        """
            const/4 v$value, 0x0
            iput-boolean v$value, v$self, ${field.definingClass}->${field.name}:Z
        """,
    )
}

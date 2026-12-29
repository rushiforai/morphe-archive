package dev.mozkey.panta.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

internal fun MutableMethod.addInstruction(index: Int, smali: String) {
    addInstructions(index, smali)
}

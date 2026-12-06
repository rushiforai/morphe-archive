package app.morphe.util

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction as patcherAddInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions as patcherAddInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels as patcherAddInstructionsWithLabels
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel as patcherAddInstructionsAtControlFlowLabel
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode

fun MutableMethod.addInstruction(index: Int, smali: String) =
    keepsEvery(smali) { patcherAddInstruction(index, smali) }

fun MutableMethod.addInstruction(smali: String) =
    keepsEvery(smali) { patcherAddInstruction(smali) }

fun MutableMethod.addInstructions(index: Int, smali: String) =
    keepsEvery(smali) { patcherAddInstructions(index, smali) }

fun MutableMethod.addInstructions(smali: String) =
    keepsEvery(smali) { patcherAddInstructions(0, smali) }

fun MutableMethod.addInstructionsWithLabels(
    index: Int,
    smali: String,
    vararg externalLabels: ExternalLabel,
) = keepsEvery(smali) { patcherAddInstructionsWithLabels(index, smali, *externalLabels) }

/**
 * Adds code before the instruction at [index] so that branches to that instruction also run it.
 * [addInstructions] adds the code after the label of the instruction, which branches then skip.
 */
fun MutableMethod.addInstructionsAtControlFlowLabel(
    index: Int,
    smali: String,
    vararg externalLabels: ExternalLabel,
) = keepsEvery(smali) { patcherAddInstructionsAtControlFlowLabel(index, smali, *externalLabels) }

/**
 * Registers a catch-all try block over `[startIndex, endExclusive)` targeting the first `move-exception`.
 */
fun MutableMethod.addCatchAllToMoveException(startIndex: Int = 0) {
    val impl = implementation
        ?: throw PatchException("$definingClass->$name has no method implementation")
    val insns = impl.instructions
    val handlerIdx = insns.indexOfFirst { it.opcode == Opcode.MOVE_EXCEPTION }
    if (handlerIdx <= startIndex) {
        throw PatchException("$definingClass->$name missing move-exception after try start $startIndex")
    }
    val prevOp = insns[handlerIdx - 1].opcode
    val endExclusive = if (prevOp == Opcode.GOTO || prevOp == Opcode.GOTO_16 || prevOp == Opcode.GOTO_32) {
        handlerIdx - 1
    } else {
        handlerIdx
    }
    impl.addCatch(
        impl.newLabelForIndex(startIndex),
        impl.newLabelForIndex(endExclusive),
        impl.newLabelForIndex(handlerIdx),
    )
}

private inline fun MutableMethod.keepsEvery(smali: String, add: () -> Unit) {
    val written = smaliInstructionCount(smali)
    val before = countedInstructions()
    val kept = try {
        add()
        countedInstructions() - before
    } catch (_: NoSuchElementException) {
        0
    }
    if (kept != written) {
        throw PatchException(
            "$definingClass->$name: inline smali compiler kept $kept of $written instructions " +
                "(registerCount=${implementation?.registerCount}): ${smali.trim().lines().joinToString(" | ") { it.trim() }}",
        )
    }
}

private fun MutableMethod.countedInstructions() =
    implementation!!.instructions.count { it.opcode != Opcode.NOP }

private fun smaliInstructionCount(smali: String): Int {
    var count = 0
    for (raw in smali.lines()) {
        val line = raw.trim()
        if (line.isEmpty() || line.startsWith("#") || line.startsWith(":")) continue
        if (line == "nop" || line.startsWith("nop ") || line.startsWith("nop#")) continue
        if (line.startsWith(".")) continue
        count++
    }
    return count
}

/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.settings.EXTENSION_ROOT
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val SILENT_SAVES = "$EXTENSION_PACKAGE/ui/SilentSaves;"

internal const val SAVE_BUTTON_TAP_HOOK = "$SILENT_SAVES->saveButton(Landroid/view/View;)V"

internal const val SILENT_SHEET_HOOK = "$SILENT_SAVES->sheet(Landroid/view/View;)V"

internal const val BOARD_TAB_SAVE_HOOK = "$UI_HOOKS->boardTabSaveSound(I)V"

/** What a pin on a board tab is handed its Save button's tap with, a name Pinterest keeps. */
internal const val SAVE_BUTTON_LISTENER = "setOneTapButtonClickListener"

/** What Pinterest logs a board tab save's toggle under, right after reading whether the pin is saved. */
internal const val BOARD_TAB_TOGGLE = "is_undo"

private const val CLICK_LISTENER = "Landroid/view/View\$OnClickListener;"

/** Everything a silent save touches, found before any of it changes. Each of [sheets] is an onCreateView. */
internal class SilentSaveTargets(val buttons: List<SaveButtonTap>, val save: BoardTabSave, val sheets: List<Method>)

/** Where in [method] a board tab pin's Save button, in register [button], gets its tap listener. */
internal data class SaveButtonTap(val method: Method, val index: Int, val button: Int)

/**
 * Where a tap on a board tab pin's Save button starts saving it: the first instruction, at [index],
 * on the way Pinterest takes when [saved], its answer to whether the pin is in the board, is no.
 */
internal data class BoardTabSave(val method: Method, val index: Int, val saved: Int)

/**
 * The Save buttons on a board tab, the save they start, and the sheets a board or its section is
 * picked on (#67). Android clicks for a tapped view before its listener runs, so a button is handed
 * over as it gets its listener, and a sheet as its onCreateView answers it. The section picker only
 * inherits its onViewCreated, from a base many of Pinterest's lists share.
 */
internal fun silentSaveTargets(what: String) = SilentSaveTargets(
    boardTabSaveButtons(what),
    boardTabSave(what),
    listOf(legacyBoardSheetView(what), sectionPickerView(what)),
)

/** Hooks every one of [targets], with [setting] as Pinterest's own sound setting. */
internal fun installSilentSaves(what: String, targets: SilentSaveTargets, setting: MethodReference) {
    handOverAnswers(what, targets.sheets, SILENT_SHEET_HOOK)
    targets.buttons.groupBy { it.method }.forEach { (method, taps) ->
        val target = mutable(method)
        // Later calls first, so the earlier indexes still point where they were found.
        taps.sortedByDescending { it.index }.forEach { tap ->
            target.addInstructionsAtControlFlowLabel(tap.index, "invoke-static/range { v${tap.button} .. v${tap.button} }, $SAVE_BUTTON_TAP_HOOK")
        }
    }
    // The register holds no on this way, so a zero puts back what the hook's question wrote over.
    val saved = targets.save.saved
    mutable(targets.save.method).addInstructionsAtControlFlowLabel(targets.save.index, """
        invoke-static {}, $setting
        move-result v$saved
        invoke-static { v$saved }, $BOARD_TAB_SAVE_HOOK
        const/4 v$saved, 0x0
    """)
}

/** Hands the view [created], a sheet's onViewCreated, gets to the extension, before Pinterest does anything with it. */
internal fun silenceSheet(created: Method) {
    mutable(created).addInstructions(0, "invoke-static/range { p1 .. p1 }, $SILENT_SHEET_HOOK")
}

/**
 * Every call that gives a board tab pin's Save button its tap: in each of Pinterest's own
 * [SAVE_BUTTON_LISTENER] methods, the calls on a view that take a click listener alone and answer
 * nothing. Some pin views leave theirs empty.
 */
internal fun boardTabSaveButtons(what: String): List<SaveButtonTap> {
    val found = mutableListOf<SaveButtonTap>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        classDef.methods.filter { it.name == SAVE_BUTTON_LISTENER && it.returnType == "V" }.forEach { method ->
            method.instructions().forEachIndexed { index, instruction ->
                if (instruction.opcode != Opcode.INVOKE_VIRTUAL || instruction !is FiveRegisterInstruction) return@forEachIndexed
                val call = (instruction as ReferenceInstruction).reference as? MethodReference ?: return@forEachIndexed
                if (call.returnType == "V" && call.parameters() == listOf(CLICK_LISTENER) && isView(call.definingClass)) {
                    found += SaveButtonTap(method, index, instruction.registerC)
                }
            }
        }
    }
    if (found.isEmpty()) throw PatchException("$what: no Save button on a board tab gets a tap")
    return found
}

/** The one method that logs [BOARD_TAB_TOGGLE], which saves a pin into a board tab's board or takes it back out. */
internal fun boardTabSave(what: String): BoardTabSave =
    methodsWithString(BOARD_TAB_TOGGLE).filterNot { it.definingClass.startsWith(EXTENSION_ROOT) }
        .one("$what: the save on a board tab").boardTabSave(what)

/**
 * Reads where this method starts a save. It logs [BOARD_TAB_TOGGLE] with whether the pin is saved
 * turned into text, then branches on that answer. The way taken on a no has to be reached from that
 * branch alone, so the answer's register holds zero there.
 */
internal fun Method.boardTabSave(what: String): BoardTabSave {
    val body = instructions()
    val named = body.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == BOARD_TAB_TOGGLE }
    val text = (named + 1..minOf(named + 3, body.lastIndex)).firstOrNull { at ->
        body[at].opcode == Opcode.INVOKE_STATIC &&
            (body[at] as ReferenceInstruction).reference.toString() == "Ljava/lang/String;->valueOf(Z)Ljava/lang/String;"
    } ?: throw PatchException("$what: a board tab save doesn't say whether the pin is saved")
    val saved = (body[text] as FiveRegisterInstruction).registerC
    val test = (text + 1..body.lastIndex).firstOrNull { at ->
        body[at].opcode == Opcode.IF_EQZ && (body[at] as OneRegisterInstruction).registerA == saved
    } ?: throw PatchException("$what: a board tab save doesn't ask whether the pin is saved")
    if ((text + 1 until test).any { body[it].writes(saved) }) {
        throw PatchException("$what: a board tab save loses whether the pin is saved")
    }
    val addresses = body.runningFold(0) { address, instruction -> address + instruction.codeUnits }
    fun landing(at: Int) = addresses.indexOf(addresses[at] + (body[at] as OffsetInstruction).codeOffset)
    val start = landing(test)
    val others = body.indices.any { it != test && body[it] is OffsetInstruction && landing(it) == start }
    if (start !in 1..body.lastIndex || body[start - 1].opcode.canContinue() || others) {
        throw PatchException("$what: a board tab save starts where something else leads too")
    }
    if (saved > 15) throw PatchException("$what: a board tab save's register doesn't fit a short call")
    return BoardTabSave(this, start, saved)
}

private fun Instruction.writes(register: Int): Boolean {
    val first = (this as? OneRegisterInstruction)?.registerA ?: return false
    return opcode.setsRegister() && first == register || opcode.setsWideRegister() && first + 1 == register
}

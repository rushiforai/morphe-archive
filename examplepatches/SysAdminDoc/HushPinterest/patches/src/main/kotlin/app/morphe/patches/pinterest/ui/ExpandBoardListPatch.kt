/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PATCH = "Expand board list"

internal const val SAVE_SHEET_HEIGHT_HOOK = "$UI_HOOKS->saveSheetHeight(I)I"
internal const val SAVE_SHEET_VIEW_HOOK = "$UI_HOOKS->saveSheetView(Landroid/view/View;)V"
internal const val BOARD_SHEET_STATE_HOOK = "$UI_HOOKS->boardSheetState(Ljava/lang/Object;I)I"
internal const val BOARD_SAVE_PAUSE_HOOK = "$UI_HOOKS->boardSavePause(J)J"

/**
 * The grid Save to sheet's height answers its percentage through the extension, right before its
 * only return and on every way into it. The extension answers 100 for Full screen, which opens the
 * sheet all the way, and the height it was given otherwise. The sheet's view goes to the extension
 * first thing in its onViewCreated too, where Fit your boards sizes the sheet to its boards.
 *
 * The list Save to sheet (#33), the one people with more than three boards get, is a bottom sheet
 * Pinterest opens half way up once the fragment shows. The state it's about to get goes through
 * the extension with the fragment, which opens it all the way: as tall as your boards and Profile
 * need, up to the screen, or stretched to the whole screen for Full screen.
 *
 * Save right away (#48): the list sheet opened from a pin waits a fixed pause after a board tap
 * before it sends the save. The pause goes through the extension, which answers none while the
 * switch is on.
 *
 * Board search box: the list sheet has a search field Pinterest shows only to accounts in one
 * experiment, so the switch answers that experiment and hooks nothing in the sheet itself.
 */
@Suppress("unused")
val expandBoardListPatch = patch(
    name = PATCH,
    description = "Opens the Save to sheet all the way up when you save a pin, so more of your boards show " +
        "without dragging it. Board list height picks full screen, just tall enough for your boards or Pinterest's " +
        "own height. The Save " +
        "right away switch skips the short pause Pinterest takes after you tap a board. Board search box brings out " +
        "Pinterest's own search box once you have more than 10 boards. All three switches start off. " +
        "Turn them on in HushPinterest settings > Interface.",
) {
    category("Interface")
    dependsOn(settingsPatch, pinterestExtensionPatch)
    compatibleWith(*AppCompatibilities.pinterest())

    execute {
        requireStatusMethod("expandBoardList")
        requireStatusMethod("boardListHeight")
        requireStatusMethod("boardSavePause")
        requireStatusMethod("boardSearch")
        val height = mutable(boardPickerHeight(PATCH))
        val (index, answer) = height.instructions().withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.RETURN
        }.one("$PATCH: Save to sheet height return")
        val state = legacySheetState(PATCH)
        val created = mutable(boardPickerViewCreated(PATCH))
        val percent = (answer as OneRegisterInstruction).registerA
        height.addInstructionsAtControlFlowLabel(index, """
            invoke-static/range { v$percent .. v$percent }, $SAVE_SHEET_HEIGHT_HOOK
            move-result v$percent
        """)
        // Other patches hand the same view over here too, each a range call on it ahead of Pinterest's code.
        created.addInstructions(0, "invoke-static/range { p1 .. p1 }, $SAVE_SHEET_VIEW_HOOK")
        mutable(state.method).addInstructionsAtControlFlowLabel(state.index, """
            invoke-static { v${state.fragment}, v${state.state} }, $BOARD_SHEET_STATE_HOOK
            move-result v${state.state}
        """)
        enableCapability("boardListHeight")
        optionalTarget(PATCH, "Save right away") {
            val pause = legacySavePause(PATCH)
            val low = pause.register
            mutable(pause.method).addInstructionsAtControlFlowLabel(pause.index + 1, """
                invoke-static/range { v$low .. v${low + 1} }, $BOARD_SAVE_PAUSE_HOOK
                move-result-wide v$low
            """)
            enableCapability("boardSavePause")
        }
        optionalTarget(PATCH, "Board search box") {
            requireExperiment(PATCH, BOARD_SEARCH_EXPERIMENT)
            askExtensionFirstForExperiments()
            enableCapability("boardSearch")
        }
        enableStatus("expandBoardList")
    }
}

/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsAtControlFlowLabel

private const val PATCH = "Hide suggested boards"

internal const val SUGGESTED_BOARD_HOOK = "$UI_HOOKS->suggestedBoard(Ljava/util/Collection;Ljava/lang/Object;)V"
internal const val SUGGESTED_BOARD_NAMES_HOOK = "$UI_HOOKS->suggestedBoardNames(Ljava/util/List;)V"
internal const val SUGGESTED_BOARD_NAME_COUNT_HOOK = "$UI_HOOKS->suggestedBoardNameCount(I)I"

/**
 * The grid Save to sheet's cells are put in a list in one place, and the suggested board's add
 * there goes to the extension instead, on the same list and cell. It adds the cell unless the
 * switch is on, so off or paused the sheet is as it was. Nothing reads what add answers.
 *
 * The list Save to sheet, the one people with more than three boards get (#32), adds the board
 * names it suggests after your boards in one go and then notes how many there are. The extension
 * empties those rows and answers none for the count while the switch is on, so the list ends with
 * Profile and your boards.
 */
@Suppress("unused")
val hideSuggestedBoardsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the board Pinterest suggests under your own boards when you save a pin, such as one it " +
        "offers to make for you. Your boards and Profile stay. Starts off. Turn it on in HushPinterest " +
        "settings > Interface.",
) {
    category("Interface")
    dependsOn(settingsPatch, pinterestExtensionPatch)
    compatibleWith(*AppCompatibilities.pinterest())

    execute {
        requireStatusMethod("hideSuggestedBoards")
        requireStatusMethod("suggestedBoards")
        val add = suggestedBoardAdd(PATCH)
        val names = legacySuggestions(PATCH)
        mutable(add.method).replaceInstruction(add.index, "invoke-static { v${add.list}, v${add.board} }, $SUGGESTED_BOARD_HOOK")
        val loader = mutable(names.method)
        loader.addInstructionsAtControlFlowLabel(names.store, """
            invoke-static/range { v${names.count} .. v${names.count} }, $SUGGESTED_BOARD_NAME_COUNT_HOOK
            move-result v${names.count}
        """)
        loader.addInstructionsAtControlFlowLabel(names.append,
            "invoke-static/range { v${names.list} .. v${names.list} }, $SUGGESTED_BOARD_NAMES_HOOK")
        enableCapability("suggestedBoards")
        enableStatus("hideSuggestedBoards")
    }
}

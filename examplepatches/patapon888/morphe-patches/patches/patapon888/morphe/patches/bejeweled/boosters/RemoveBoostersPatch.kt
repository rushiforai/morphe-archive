package patapon888.morphe.patches.bejeweled.boosters

import app.morphe.patcher.patch.resourcePatch
import patapon888.morphe.patches.bejeweled.BEJEWELED_3
import patapon888.morphe.patches.bejeweled.native.InstructionEdit
import patapon888.morphe.patches.bejeweled.native.arm64OnlyPatch
import patapon888.morphe.patches.bejeweled.native.patchGameLibrary

private const val NOP = 0xd503201f.toInt()

/**
 * The boost (Tool) and super boost (SuperTool) buttons are invisible widgets that Board::DrawButtons
 * draws itself and that reach Board::ButtonDepress as ids 1 and 2. Every mode goes through both,
 * so skipping them hides the boosts everywhere. The hint button is drawn and handled separately.
 */
@Suppress("unused")
val removeBoostersPatch = resourcePatch(
    name = "Remove boosters",
    description = "Removes the paid boosts from every mode, the Diamond Mine \"use a time boost and continue\" offer " +
        "and the \"no more moves, use a mixer\" offer. The hint stays, centered in the tray. " +
        "Only the arm64-v8a library is kept."
) {
    compatibleWith(BEJEWELED_3)

    dependsOn(arm64OnlyPatch)

    execute {
        patchGameLibrary(
            listOf(
                // Board::DrawButtons: always skip the boost and super boost buttons.
                InstructionEdit(0xfd2724, 0x36000320, 0x14000019), // tbz w0, #0 -> b
                InstructionEdit(0xfd27b4, 0x36000320, 0x14000019),
                // Board::ButtonDepress: ids 1 and 2 do nothing.
                InstructionEdit(0xfd79f4, 0x540003e0, NOP),
                InstructionEdit(0xfd7a04, 0x540043a0, NOP),
                // Board::CheckCountdownBar: Diamond Mine time up always ends the game, as when out of boosts.
                InstructionEdit(0xfbca9c, 0x5400102b, 0x14000081), // b.lt -> b
                // Board::UpdateGame: no more moves always ends the game instead of offering a mixer, as when out of boosts.
                InstructionEdit(0xfc0c44, 0x5400102b, 0x14000081), // b.lt -> b
                // BOARD_UI_HINT_BTN_X (.data): the hint moves from the right of the three slots (20, 120, 220)
                // to the middle one, centered in the tray above the menu button. scaleConstants scales it as before.
                // The invisible boost button, which is in front of it and would take its taps, gets the right slot.
                InstructionEdit(0x1ff1eec, 220, 120),
                InstructionEdit(0x1ff2d38, 120, 220), // BOARD_UI_TOOL_BTN_X
                // Butterflies has its own constants: same swap as above.
                InstructionEdit(0x1ff2d78, 220, 120), // BUTTERFLYBOARD_UI_HINT_BTN_X
                InstructionEdit(0x1ff2d70, 120, 220), // BUTTERFLYBOARD_UI_TOOL_BTN_X
                // Diamond Mine has its own constants and a taller tray: the hint goes down into the well,
                // and the invisible boost and super boost buttons, which would cover it, go below the screen.
                InstructionEdit(0x1ff2d64, 485, 565), // DIGBOARD_UI_HINT_BTN_Y
                InstructionEdit(0x1ff2d5c, 560, 2000), // DIGBOARD_UI_TOOL_BTN_Y
                InstructionEdit(0x1ff2d6c, 560, 2000), // DIGBOARD_UI_SUPERTOOL_BTN_Y
                // Poker's tray sits lower and a little to the right. PokerBoard::RefreshUI places the hint at
                // (BOARD_UI_HINT_BTN_X, BOARD_UI_HINT_BTN_Y + BOARD_UI_BTN_OFFSET); it now reads the unused
                // super boost X and boost Y constants instead, which hold the Poker position. Being scaled
                // like the others, they keep it right on every screen. The super boost goes below the screen.
                InstructionEdit(0x111c050, 0xf9432908.toInt(), 0xf9435908.toInt()), // ldr x8, [x8, #1616] -> #1712
                InstructionEdit(0x111c05c, 0xf9432d08.toInt(), 0xf9434108.toInt()), // ldr x8, [x8, #1624] -> #1664
                InstructionEdit(0x1ff2d40, 20, 124), // BOARD_UI_SUPERTOOL_BTN_X: Poker hint X
                InstructionEdit(0x1ff2d44, 520, 2000), // BOARD_UI_SUPERTOOL_BTN_Y
                InstructionEdit(0x1ff2d3c, 520, 529), // BOARD_UI_TOOL_BTN_Y: Poker hint Y
            )
        )
    }
}

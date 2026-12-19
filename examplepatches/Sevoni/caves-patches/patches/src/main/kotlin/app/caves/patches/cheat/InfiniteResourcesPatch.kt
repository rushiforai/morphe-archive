package app.caves.patches.cheat

import app.caves.patches.shared.Constants
import app.caves.patches.shared.RecipeIngredientFingerprint
import app.caves.patches.shared.StorageCountFingerprint
import app.caves.patches.util.Bytecode.addToEveryIntReturn
import app.caves.patches.util.Bytecode.forceInt
import app.morphe.patcher.patch.patch

private const val STOCK_BONUS = 1000

/**
 * Every crafting material is always available.
 *
 * Two edits, because the game answers "do I have enough" in two places:
 *
 * 1. `units.Q0.n(type, subtype, flag)` - the Shelter storage lookup. Both of its returns get
 *    `+1000`, so anything that asks the storage how much of a material is there (`e1.d()`, the
 *    storage screens, the shop and building checks that compare against materials) is told the
 *    shelf is stocked. The real stacks are untouched - this only changes the answer.
 *
 * 2. `items.e1.c()` - the required count of one recipe ingredient. It now returns 0, so a recipe
 *    needs nothing and, just as importantly, the craft consumes nothing: the requirement and the
 *    consumption are the same number, which is why zeroing it is safe where inflating only the
 *    count would not be.
 *
 * Together: every recipe is craftable and the storage reads as full.
 */
@Suppress("unused")
val infiniteResourcesPatch = patch(
    name = "Infinite resources",
    description = "The Shelter storage always reports at least $STOCK_BONUS of every material " +
        "and recipes require no materials, so everything is craftable.",
) {
    compatibleWith(Constants.COMPATIBILITY_CAVES)

    execute {
        StorageCountFingerprint.method.addToEveryIntReturn(STOCK_BONUS)
        RecipeIngredientFingerprint.method.forceInt(0)
    }
}

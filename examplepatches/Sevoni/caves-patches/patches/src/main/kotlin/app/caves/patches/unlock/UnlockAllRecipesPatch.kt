package app.caves.patches.unlock

import app.caves.patches.shared.Constants
import app.caves.patches.shared.RecipeUnlockedFingerprint
import app.caves.patches.util.Bytecode.forceBoolean
import app.morphe.patcher.patch.patch

/**
 * Unlocks every crafting recipe at the workbench.
 *
 * `game.items.I1` is one recipe: an ingredient list (`i`), the item it produces (`h`), a
 * difficulty level and `private boolean b` - "this recipe is known".
 *
 * `public boolean r() { return this.b; }` is the only reader:
 *   - `game.hud.C0429m` (the crafting station) lists a recipe only `if (i1.r())`;
 *   - the recipe tooltip prints "Find a blueprint to unlock this crafting recipe" when it is false;
 *   - `I1.q()` (can-craft) and `I1.i()/j()` (crafted stats) gate on the same flag.
 *
 * Forcing it to `true` exposes the whole recipe book. Only the recipe *knowledge* is patched -
 * the ingredient cost is still enforced, so crafting still consumes resources.
 *
 * The stock writer is `I1.v(boolean)`, so a blueprint found later is still recorded.
 */
@Suppress("unused")
val unlockAllRecipesPatch = patch(
    name = "Unlock all crafting recipes",
    description = "Marks every workbench recipe as known by forcing the single recipe-unlocked " +
        "check the crafting station reads. Ingredient costs are untouched.",
) {
    compatibleWith(Constants.COMPATIBILITY_CAVES)

    execute {
        RecipeUnlockedFingerprint.method.forceBoolean(true)
    }
}

package app.caves.patches.unlock

import app.caves.patches.shared.Constants
import app.caves.patches.shared.DiscoveredPartFingerprint
import app.caves.patches.shared.DiscoveredVendingExtraFingerprint
import app.caves.patches.shared.DiscoveredVendingFingerprint
import app.caves.patches.shared.DiscoveredWeaponFingerprint
import app.caves.patches.shared.KnownRecipeFingerprint
import app.caves.patches.util.Bytecode.forceBoolean
import app.morphe.patcher.patch.patch

/**
 * Puts every product on both shelter shop shelves: Оружейная and Торговый автомат.
 *
 * `game.hud.c0` builds each page by walking a catalogue and keeping only the entries the player
 * has already discovered:
 *
 *   page 0 (weapons)  `if (w.P(i))`  then a few extra rows behind `w.O(4)`, `w.O(5)`, `w.O(6)`,
 *                     plus every `w.I(i)` resource row;
 *   page 1..n        `if (w.K(3))`, `if (w.K(i))`, `if (w.M(i))`.
 *
 * A rejected entry does not become a greyed row - the slot stays `null`, and `c0.A4()` renders the
 * padlock with "Найди чертёж для разблокировки предмета". So the fix is to answer "discovered" for
 * everything, in the five predicates the two pages read.
 *
 * All five are pure readers over the save arrays (`f1672K0`, `L0`, `N0`, `M0`) or, for `O(int)`,
 * over the recipe list. The writers keep working; they just no longer gate anything.
 *
 * Side effect worth knowing: the same flags feed dungeon loot and map variety, so the game starts
 * acting as if the whole catalogue were known - more weapon and enemy variety, no padlocks.
 */
@Suppress("unused")
val unlockAllShopItemsPatch = patch(
    name = "Unlock all shop items",
    description = "Removes the padlocks from both shelter shops (Оружейная and Торговый " +
        "автомат) by answering \"already discovered\" for every catalogue entry.",
) {
    compatibleWith(Constants.COMPATIBILITY_CAVES)

    execute {
        DiscoveredWeaponFingerprint.method.forceBoolean(true)
        DiscoveredPartFingerprint.method.forceBoolean(true)
        DiscoveredVendingFingerprint.method.forceBoolean(true)
        DiscoveredVendingExtraFingerprint.method.forceBoolean(true)
        KnownRecipeFingerprint.method.forceBoolean(true)
    }
}

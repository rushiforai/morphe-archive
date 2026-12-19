package app.caves.patches.unlock

import app.caves.patches.shared.ArmorUnlockedFingerprint
import app.caves.patches.shared.ArmorVariantUnlockedFingerprint
import app.caves.patches.shared.Constants
import app.caves.patches.util.Bytecode.forceBoolean
import app.morphe.patcher.patch.patch

/**
 * Unlocks all 47 armor types ("characters").
 *
 * `game.units.D` owns `private boolean[] a`, one unlock flag per armor id, and exposes two
 * boolean readers. **Both** are patched - the first version of this patch forced only `Y` and
 * nothing happened on device:
 *
 *   `Y(int id)`  is the gate at the top of the armor screen's selection handler;
 *   `Z(int slot)` is the second gate a few lines below (`W.y4`, `W.C4`) and the one that
 *                 actually decides whether the click is accepted.
 *
 * `Z` computes `a[i[slot]]` - it reads the same array directly, so forcing `Y` alone left every
 * entry behaving as locked.
 *
 * The stock writer is `D.e0(int)`, called when a blueprint is found; it keeps working, it just no
 * longer gates anything. Side effect: the game stops dropping armor blueprints, since nothing is
 * left locked for them to unlock.
 */
@Suppress("unused")
val unlockAllArmorPatch = patch(
    name = "Unlock all characters",
    description = "Unlocks every armor type (character) by forcing both armor-unlocked checks " +
        "the selection screen reads.",
) {
    compatibleWith(Constants.COMPATIBILITY_CAVES)

    execute {
        ArmorUnlockedFingerprint.method.forceBoolean(true)
        ArmorVariantUnlockedFingerprint.method.forceBoolean(true)
    }
}

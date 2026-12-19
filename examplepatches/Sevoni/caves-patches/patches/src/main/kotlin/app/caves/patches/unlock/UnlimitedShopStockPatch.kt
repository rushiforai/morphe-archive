package app.caves.patches.unlock

import app.caves.patches.shared.Constants
import app.caves.patches.shared.ShopStockFingerprint
import app.caves.patches.util.Bytecode.forceBoolean
import app.morphe.patcher.patch.patch

/**
 * Keeps the Vending Machine's shelves stocked forever.
 *
 * `game.hud.c0` is the Vending Machine screen. Its inner class `b` is one stock row:
 * `int e` = units already bought, `int f` = units the row started with, and
 *
 *   `public boolean a() { return this.e < this.f; }`
 *
 * is "this row can still be bought from". When `e` reaches `f` the row greys out and the game
 * refuses the purchase; the counter is persisted in the shop's save string, so the shelf stays
 * empty across sessions.
 *
 * Forcing `a()` to `true` removes the limit. `e` is still incremented on every purchase (the
 * save string keeps counting), it just no longer blocks anything.
 *
 * Off by default: it is a convenience, not a fix, and it changes what the shelter economy feels
 * like on a long save.
 */
@Suppress("unused")
val unlimitedShopStockPatch = patch(
    name = "Unlimited shop stock",
    description = "The Vending Machine never runs out: its per-row \"still in stock\" check is " +
        "forced to true.",
) {
    compatibleWith(Constants.COMPATIBILITY_CAVES)

    execute {
        ShopStockFingerprint.method.forceBoolean(true)
    }
}

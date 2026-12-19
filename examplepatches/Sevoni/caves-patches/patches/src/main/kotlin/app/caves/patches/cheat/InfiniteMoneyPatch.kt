package app.caves.patches.cheat

import app.caves.patches.shared.Constants
import app.caves.patches.shared.WalletEmeraldGetFingerprint
import app.caves.patches.shared.WalletGoldGetFingerprint
import app.caves.patches.shared.WalletSpendEmeraldsFingerprint
import app.caves.patches.shared.WalletSpendGoldFingerprint
import app.caves.patches.util.Bytecode.addToEveryIntReturn
import app.caves.patches.util.Bytecode.forceVoid
import app.morphe.patcher.patch.patch

private const val FLOOR = 0x3e8 // 1000

/**
 * Gold and emeralds never go down and always read +1000.
 *
 * `game.units.R0` is the wallet. Both currencies are packed into one `long x` with the game's own
 * offset encoding:
 *
 *   gold      `f1(int)` set / `W()` read / `c(int)` add / `P0(int)` spend
 *   emeralds  `e1(int)` set / `V()` read / `b(int)` add / `O0(int)` spend
 *
 * Two edits:
 *
 * 1. `W()` and `V()` each return the real balance **+1000**. That is what puts a 1000 on screen
 *    for a save whose real balance is 0, without inventing a value the game would then have to
 *    keep consistent: the packed `long`, the cached int and the getter stay in agreement, and
 *    only the reported number is shifted.
 *
 *    The constructor is deliberately *not* seeded too - that would show 2000 (1000 real + 1000
 *    from the getters). One source for the number.
 *
 * 2. `O0(int)` and `P0(int)` return immediately. Spending is not a negative `f1`/`e1` call -
 *    these two are the only place a balance goes down - so every purchase is free.
 */
@Suppress("unused")
val infiniteMoneyPatch = patch(
    name = "Free purchases (gold and emeralds)",
    description = "Gold and emeralds are never deducted and always read +1000, so a fresh save " +
        "shows 1000 of each. Higher balances keep working.",
) {
    compatibleWith(Constants.COMPATIBILITY_CAVES)

    execute {
        // 1. Report the balance plus a floor of 1000.
        WalletGoldGetFingerprint.method.addToEveryIntReturn(FLOOR)
        WalletEmeraldGetFingerprint.method.addToEveryIntReturn(FLOOR)

        // 2. Make both spend paths no-ops.
        WalletSpendGoldFingerprint.method.forceVoid()
        WalletSpendEmeraldsFingerprint.method.forceVoid()
    }
}

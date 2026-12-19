package app.caves.patches.ads

import app.caves.patches.shared.AppodealShowFingerprint
import app.caves.patches.shared.Constants
import app.caves.patches.util.Bytecode.forceBoolean
import app.morphe.patcher.patch.patch

/**
 * Removes every ad the game can put on screen.
 *
 * The game drives Appodeal directly from `GameActivity`:
 *   - `r0()` initialises the SDK with ad types `11`;
 *   - `H0(boolean)` / `K0()` call `Appodeal.show(this, 8)` for the HUD banner;
 *   - the `GameActivity$d` runnable calls `Appodeal.isLoaded(3)` then
 *     `Appodeal.show(activity, 3)` for the full-screen interstitial;
 *   - buying the in-game "no ads" SKU only flips an Appodeal custom filter and some flags.
 *
 * Rather than patching every call site (and hoping the next update adds no new one), this
 * neutralises the one method they all funnel into: `Appodeal.show(Activity, int)`.
 *
 * The patched method answers `false` - "not shown" - so a caller that checks the result takes
 * its failure path instead of believing an ad is on screen.
 *
 * Scope note: this stops ads being *shown*. The SDK still initialises and may still preload one
 * ad at start-up, exactly as the stock build does; the container simply never appears.
 */
@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Blocks Appodeal banners and interstitials by neutralising the single " +
        "Appodeal.show(Activity, int) method every ad call in the game goes through.",
) {
    compatibleWith(Constants.COMPATIBILITY_CAVES)

    execute {
        AppodealShowFingerprint.method.forceBoolean(false)
    }
}

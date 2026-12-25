package app.vectorbotmenu.patches.currency

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.vectorbotmenu.patches.shared.Constants.COMPATIBILITY_VECTOR

private const val LEVEL_JS = "assets/www/level.js"

/**
 * Unlimited coins and hero coins.
 *
 * Vector 3.2.0 keeps two spendable wallets in its progress state
 * (bundled into `level.js`, the `createWebProgress` factory):
 *
 *  - global coins — `state.credits`, awarded by the run/reward code
 *    (`award(...)`) and spent on the character box (two spend sites,
 *    both gated by a `credits < price` → "poor" check);
 *  - per-hero coins (`hero_coin`) — `state.heroTrails[hero].credits`,
 *    awarded per hero and spent on hero cases; the per-hero entry is
 *    created lazily with a `{credits:0, shards:0}` default.
 *
 * This patch makes both effectively infinite without touching any
 * prices or drop tables:
 *
 *  1. The balance is seeded to 999,999,999 wherever state is created
 *     or sanitized on load (fresh state, loaded global credits, loaded
 *     per-hero credits, and the lazy per-hero default entry), so every
 *     `balance >= price` check passes from the first launch — no need
 *     to earn a first coin before shops/cases open.
 *  2. The three deduction sites (two global-coin spends, one hero-case
 *     spend) no longer subtract, so the seeded balance never drains.
 *     The spend observers (`onCoinSpent` callbacks) still fire exactly
 *     as before, so achievements/statistics tied to spending behave
 *     the same; awards still add on top as shipped.
 *
 * Everything else about the economy is untouched: cases still roll
 * their normal drops (shards/prints/heroes), trail purchases still
 * cost trail shards, and server/admin orders behave as shipped.
 * The bot-menu patch plays legitimately and is unaffected; this patch
 * only changes the wallet the player spends from.
 *
 * Every replacement is anchor-checked: the anchor must occur exactly
 * once in the 3.2.0 bundle, otherwise the patch throws instead of
 * half-patching the game.
 */
@Suppress("unused")
val unlimitedCurrenciesPatch = patch(
    name = "Unlimited coins & hero coins",
    description = "Makes both of Vector's currencies unlimited: the global coin wallet (character boxes, " +
        "Starr cases) and every hero's hero-coin wallet (hero cases) start at 999,999,999 and are never " +
        "deducted, so every price check passes. Drop tables, shard costs and everything else stay as shipped.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VECTOR)

    execute {
        fun replaceOnce(source: String, anchor: String, replacement: String, what: String): String {
            val first = source.indexOf(anchor)
            if (first < 0) {
                throw PatchException(
                    "Vector unlimited currencies patch: anchor for $what not found. " +
                        "This patch is verified against Vector 3.2.0; the game file layout has changed."
                )
            }
            if (source.indexOf(anchor, first + 1) >= 0) {
                throw PatchException(
                    "Vector unlimited currencies patch: anchor for $what is not unique. " +
                        "This patch is verified against Vector 3.2.0."
                )
            }
            return source.substring(0, first) + replacement + source.substring(first + anchor.length)
        }

        // copy=true (the default) extracts the existing file from the APK
        // before we read it (see VectorBotMenuPatch for why copy=false
        // would fail here under on-request decoding).
        val levelFile = resourceFile(LEVEL_JS)
        if (!levelFile.exists()) {
            throw PatchException(
                "Vector unlimited currencies patch: $LEVEL_JS not found in the input APK. " +
                    "Apply this patch to the Vector 3.2.0 .apks bundle (base.apk), not a split APK."
            )
        }
        var level = levelFile.readText()

        // 1a. Fresh state: seed the global wallet.
        level = replaceOnce(
            level,
            "dW=()=>({credits:0,heroes:[]",
            "dW=()=>({credits:999999999,heroes:[]",
            "fresh-state global credits seed"
        )
        // 1b. Loaded save: seed the global wallet during sanitization.
        level = replaceOnce(
            level,
            "credits:Number.isFinite(B.credits)&&B.credits>0?Math.floor(B.credits):0",
            "credits:999999999",
            "loaded-save global credits seed"
        )
        // 1c. Loaded save: seed every per-hero wallet during sanitization.
        level = replaceOnce(
            level,
            "{credits:Number.isSafeInteger(He.credits)&&He.credits>0?He.credits:0,shards:",
            "{credits:999999999,shards:",
            "loaded-save hero credits seed"
        )
        // 1d. Lazy per-hero default entry: seed new hero wallets.
        level = replaceOnce(
            level,
            "ye=B=>X.heroTrails[B]||{credits:0,shards:0}",
            "ye=B=>X.heroTrails[B]||{credits:999999999,shards:0}",
            "lazy hero wallet default"
        )
        // 2a. Global spend site 1 (character box): do not deduct.
        level = replaceOnce(
            level,
            "X.credits-=fe;let ht=He===1?1:Fn(tt)+1",
            "let ht=He===1?1:Fn(tt)+1",
            "global spend site 1 (no deduction)"
        )
        // 2b. Global spend site 2 (coin box / prizes): do not deduct.
        level = replaceOnce(
            level,
            "X.credits-=ht,Q(),be(\"currency_changed\"",
            "Q(),be(\"currency_changed\"",
            "global spend site 2 (no deduction)"
        )
        // 2c. Hero-case spend: do not deduct hero coins.
        level = replaceOnce(
            level,
            "let Xt={credits:lt.credits-tt.boxPrice,shards:lt.shards+bt}",
            "let Xt={credits:lt.credits,shards:lt.shards+bt}",
            "hero case spend (no deduction)"
        )
        levelFile.writeText(level)
    }
}

package app.caves.patches.shared

import app.morphe.patcher.Fingerprint

/**
 * Every fingerprint here is pinned to Caves 0.95.3.93.
 *
 * The game's own classes are renamed to single letters (`a`, `c0`, `R0`, `Y`, ...) but the
 * package tree is intact, so a fingerprint is (definingClass + name + parameters + returnType).
 * These methods are one-line getters - they hold no strings of their own - so there is nothing
 * better to anchor on than the exact signature.
 *
 * Consequence, on purpose: a game update that renames a class makes the patch fail loudly
 * instead of editing an unrelated method. Re-anchor against the new build's smali then.
 *
 * Watch out for jadx's synthetic names: `game/items/e1` is shown as `C0460e1` because a
 * case-insensitive file name clash made jadx rename it. The dex descriptor is the short one.
 */

/**
 * `com.appodeal.ads.Appodeal` - `public static boolean show(Activity, int)`.
 *
 * The single method every visible ad in the game goes through:
 *   - banner       `GameActivity.H0(boolean)` / `K0()` -> Appodeal.show(this, 8)
 *   - interstitial `GameActivity$d.run()`              -> Appodeal.show(activity, 3)
 */
object AppodealShowFingerprint : Fingerprint(
    definingClass = "Lcom/appodeal/ads/Appodeal;",
    name = "show",
    returnType = "Z",
    parameters = listOf("Landroid/app/Activity;", "I"),
)

/**
 * `thirty.six.dev.underworld.game.units.D` - the armor (character) catalogue.
 *
 * 47 armor types (ids 0..46) plus `private boolean[] a` holding the unlock flag per id.
 * Two readers matter, and **both** have to be forced - this is what the first attempt got wrong:
 *
 *   `Y(int id)`  -> `this.a[id]`         - the "is this armor unlocked" gate at the top of the
 *                                          armor screen's selection handler (`game.hud.W.y4`).
 *   `Z(int slot)`-> `this.a[this.i[slot]]` - the per-slot gate a few lines further down
 *                                          (`W.y4`, `W.C4`, the drag/equip checks), and the one
 *                                          that actually decides whether the click is accepted.
 *
 * Forcing only `Y` lets the handler start, but `Z` still answers `false`, so the entry behaves
 * exactly like a locked one. The writer is `D.e0(int)` (`this.a[i] = true`, on blueprint pickup).
 */
object ArmorUnlockedFingerprint : Fingerprint(
    definingClass = "Lthirty/six/dev/underworld/game/units/D;",
    name = "Y",
    returnType = "Z",
    parameters = listOf("I"),
)

object ArmorVariantUnlockedFingerprint : Fingerprint(
    definingClass = "Lthirty/six/dev/underworld/game/units/D;",
    name = "Z",
    returnType = "Z",
    parameters = listOf("I"),
)

/**
 * `thirty.six.dev.underworld.game.items.I1` - one crafting recipe.
 *
 * `public boolean r()` returns `private boolean b`, the "this recipe is known" flag. The crafting
 * station (`game.hud.C0429m`) lists a recipe only `if (i1.r())` and refuses to select it
 * otherwise; `I1.k()`/`I1.l()` print "Find a blueprint to unlock this crafting recipe" while it is
 * false. The subclass `J1` overrides `r()` but every branch it can take ends in `super.r()`.
 */
object RecipeUnlockedFingerprint : Fingerprint(
    definingClass = "Lthirty/six/dev/underworld/game/items/I1;",
    name = "r",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * `thirty.six.dev.underworld.game.items.e1` - one recipe ingredient (jadx calls it `C0460e1`).
 *
 * Fields: `a` = item type, `b` = subtype, `c` = required count.
 *   `c()`  -> the required count
 *   `d()`  -> `units.Q0.m(type, subtype)`, how many the player actually has
 *   `e()`  -> `a() <= d()`, "enough materials"
 *   `a()`  -> `c()`, scaled up for higher-tier recipes
 *
 * Returning 0 from `c()` makes `a()` 0, so `e()` is true and a craft consumes nothing.
 */
object RecipeIngredientFingerprint : Fingerprint(
    definingClass = "Lthirty/six/dev/underworld/game/items/e1;",
    name = "c",
    returnType = "I",
    parameters = emptyList(),
)

/**
 * `thirty.six.dev.underworld.game.units.Q0` - `public int m(int type, int subtype)`.
 *
 * The Shelter storage: `Q0.a` is the list of stored stacks, `n(type, subtype, flag)` sums the
 * stacks matching the pair and returns 0 when nothing is stored, and `m()` is that call with the
 * game's own flag. `items.e1.d()` (the recipe ingredient) reads `m()` to answer "do I have
 * enough".
 *
 * `m()` rather than `n()` on purpose: `n()`'s two returns are branch targets, so code added in
 * front of them would be skipped - `m()` has a single, unlabelled return.
 */
object StorageCountFingerprint : Fingerprint(
    definingClass = "Lthirty/six/dev/underworld/game/units/Q0;",
    name = "m",
    returnType = "I",
    parameters = listOf("I", "I"),
)

/**
 * `thirty.six.dev.underworld.game.w` - the "what the player has discovered" predicates.
 *
 * Both shelter shops (`game.hud.c0`, page 0 = Оружейная, page 1..n = Торговый автомат) build their
 * rows by filtering catalogues through these five flags. An entry that fails is not greyed out -
 * the slot is left `null`, and `c0.A4()` then draws the padlock with "Найди чертёж для
 * разблокировки предмета" (`l.q.gE`). That is what the device screenshots show.
 *
 *   `P(int)` -> `f1672K0[i]`  weapon discovered        page 0 weapon list
 *   `O(int)` -> recipe known  (`A1` list, `I1.r()`)    page 0 extra consumables
 *   `I(int)` -> `L0[i]`       resource/part discovered page 0 resource rows
 *   `K(int)` -> `N0[i]`       vending machine stock    vending page rows
 *   `M(int)` -> `M0[i]`       vending machine extras   vending page rows
 *
 * All five are pure "has been found" readers over the save, so forcing them true fills every slot
 * with something to buy. The writers (`w.e0`, `w.a0`, `w.b0`, …) keep working - they just no
 * longer gate anything.
 */
object DiscoveredWeaponFingerprint : Fingerprint(
    definingClass = "Lthirty/six/dev/underworld/game/w;",
    name = "P",
    returnType = "Z",
    parameters = listOf("I"),
)

object KnownRecipeFingerprint : Fingerprint(
    definingClass = "Lthirty/six/dev/underworld/game/w;",
    name = "O",
    returnType = "Z",
    parameters = listOf("I"),
)

object DiscoveredPartFingerprint : Fingerprint(
    definingClass = "Lthirty/six/dev/underworld/game/w;",
    name = "I",
    returnType = "Z",
    parameters = listOf("I"),
)

object DiscoveredVendingFingerprint : Fingerprint(
    definingClass = "Lthirty/six/dev/underworld/game/w;",
    name = "K",
    returnType = "Z",
    parameters = listOf("I"),
)

object DiscoveredVendingExtraFingerprint : Fingerprint(
    definingClass = "Lthirty/six/dev/underworld/game/w;",
    name = "M",
    returnType = "Z",
    parameters = listOf("I"),
)

/**
 * `thirty.six.dev.underworld.game.hud.c0$b` - `public boolean a()` (one shop stock row).
 *
 * `c0` is the shelter's vendor screen; its inner class `b` is one row with `int e` (units bought)
 * and `int f` (units in stock). `a()` is `e < f`.
 */
object ShopStockFingerprint : Fingerprint(
    // The '$' is a Kotlin template marker in source, not part of the descriptor: escape it.
    definingClass = "Lthirty/six/dev/underworld/game/hud/c0${'$'}b;",
    name = "a",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * `thirty.six.dev.underworld.game.units.R0` - the player wallet.
 *
 * `R0 extends O0` (the inventory) and packs two numbers into one `long x`:
 *   gold      `f1(int)` set / `W()` read / `c(int)` add / `P0(int)` spend
 *   emeralds  `e1(int)` set / `V()` read / `b(int)` add / `O0(int)` spend
 *
 * `J0(long)` restores the pair from the save; `r0()` writes it back.
 */
object WalletSpendEmeraldsFingerprint : Fingerprint(
    definingClass = "Lthirty/six/dev/underworld/game/units/R0;",
    name = "O0",
    returnType = "V",
    parameters = listOf("I"),
)

object WalletSpendGoldFingerprint : Fingerprint(
    definingClass = "Lthirty/six/dev/underworld/game/units/R0;",
    name = "P0",
    returnType = "V",
    parameters = listOf("I"),
)

/**
 * `R0.W()` and `R0.V()` - the gold and emerald getters.
 *
 * Adding 1000 to the value each returns is the whole "starting balance" fix: the game keeps its
 * real (possibly zero) numbers, and everything that reads the wallet - the HUD counters, the shop
 * price checks, perk levels - sees the balance plus 1000. No branch, no label, one instruction
 * per currency.
 */
object WalletGoldGetFingerprint : Fingerprint(
    definingClass = "Lthirty/six/dev/underworld/game/units/R0;",
    name = "W",
    returnType = "I",
    parameters = emptyList(),
)

object WalletEmeraldGetFingerprint : Fingerprint(
    definingClass = "Lthirty/six/dev/underworld/game/units/R0;",
    name = "V",
    returnType = "I",
    parameters = emptyList(),
)

/** `R0.<init>()` - `super(0)` only; used to seed a brand new wallet. */
object WalletConstructorFingerprint : Fingerprint(
    definingClass = "Lthirty/six/dev/underworld/game/units/R0;",
    name = "<init>",
    returnType = "V",
    parameters = emptyList(),
)

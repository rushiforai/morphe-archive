
/**
 * In-game grant helpers invoked from bytecode that Morphe patches insert.
 *
 * These methods are called from raw smali (see RedconPatches.kt), so they must stay
 * public and their signatures must not change without updating the patch call sites.
 * The extension module is built with -dontobfuscate + keep-all (extensions/proguard-rules.pro),
 * so class and member names survive exactly as written here.
 */
public final class GameGrants {

    private GameGrants() {
    }

    /**
     * Marks every perk in the game's catalog as owned, saturating the perk
     * customization menu so the player can equip any of them (still 4 per fort).
     *
     * Perk ownership uses the same 6-bit arena bitfield as equipment ownership:
     * the catalog is {@code ae.d}; each {@code de} entry inherits its slot from
     * {@code be.e}. Ownership is read with {@code ra.J(je.m, 6, slot)} and
     * written with {@code ra.a0(je.m, 6, slot, value)}; owned means value > 0.
     * This mirrors the game's own ownership writes and owned-list reads.
     *
     * Called every frame from the GameLoop.nextFrame pin, idempotently: the
     * value written is constant (1), so after the first successful pass the
     * arena stops changing and there is no save-dirty churn (same pattern as the
     * frozen-credits R pin). The per-frame retry also self-heals any state
     * reset. Safe to call before the game is ready — every guard below makes the
     * call a no-op until the state is initialized.
     *
     * In-memory only; the arena change persists through the game's own save
     * mechanism like any legitimately earned perk.
     */
    public static void grantAllPerks(je player) {
        try {
            if (player == null) {
                return;
            }
            me data = player.a;
            if (data == null) {
                return;
            }
            // me.f (the ie catalog) is assigned by the data loader immediately
            // AFTER the perk slot-allocation loop completes. While it is null,
            // be.e values are still their default 0 — and bitfield slot 0
            // belongs to the first weapon's ownership count — so granting then
            // would corrupt weapon ownership. This gate makes that impossible.
            if (data.f == null) {
                return;
            }
            ae catalog = data.e;
            if (catalog == null) {
                return;
            }
            de[] perks = catalog.d;
            if (perks == null) {
                return;
            }
            int base = player.m;
            for (int i = 0; i < perks.length; i++) {
                de perk = perks[i];
                // be.e.e > 0: a positive slot proves me assigned it (perks are
                // allocated after all other item types, so slot 0 is never a
                // perk). Unassigned entries still carry the default 0.
                if (perk != null && perk.e > 0) {
                    ra.a0(base, 6, perk.e, 1);
                }
            }
        } catch (Throwable ignored) {
            // State not ready (or unexpected shape) — the caller retries next frame.
        }
    }

    // --------------------------------------------------------------------
    // KRANZ CANNON proof-of-concept — experimental item-pool injection.
    //
    // The boss-only KRANZ CANNON (room#master_x, GID 0x01E3 = graphics
    // object 483) exists ONLY in the fort-layout layer; it was never loaded
    // as a catalog item, so no ownership patch can grant it. This PoC
    // synthesizes an item record at the END of o3/q1's catalog assembly —
    // after every real slot has been allocated — so it takes the NEXT free
    // slot (204) without shifting a single existing slot (shifting would
    // corrupt every save's ownership counts).
    //
    // Arena budget (verified from m3/b region sizing): the ownership region
    // is ceil(g.length*6/32) ints; 204 items -> 39 ints = 1248 bits, slots
    // 0-203 use 1224, leaving 24 spare bits = 4 slots (204-207). The region
    // stays 39 ints up to 208 items; the 5th new item (209 total) would
    // overflow the 64-int arena, so injection refuses past 207.
    //
    // The item clones OMEGA (b=280, found via h[280]) for cost/cap behavior,
    // then overrides: b=283 (free base id; h[] has 410 entries, max in use
    // 402), g=483 (KRANZ graphics -> name + boss stats resolve from the
    // graphics object), c=0/d=0 (NO level/premium requirements — instantly
    // available), o=true (offensive-weapons list ae.b), f=slot.
    // --------------------------------------------------------------------

    private static int sKranzSlot = -1;

    /** Base id reserved for the injected Kranz item; retained for 2.3.2 pending device confirmation. */
    private static final int KRANZ_B = 283;

    /** Graphics object of room#master_x (GID 0x01E3 = 483) — name + stats source. */
    private static final int KRANZ_G = 483;

    /** OMEGA Capital Destroyer's base id — the clone template. */
    private static final int OMEGA_B = 280;

    /**
     * Conservative ceiling for the 2.3.2 arena: ra.C has 64 ints and dc.p
     * makes 18 scalar allocations before ownership. Ownership uses
     * ceil(g.length * 6 / 32) ints; 204 and 205 both need 39, 208 also needs
     * 39, and 209 needs 40. The guard refuses an initial length > 207, so
     * the maximum injected total is 208. The second region still needs
     * full-layout/device validation.
     */
    private static final int MAX_SAFE_LENGTH = 207;

    /**
     * Injects the synthetic KRANZ CANNON item into the catalog. Called at the
     * end of me.readDatum after slot allocation and the ae.h registry fill,
     * before dc.p sizes the ownership region from ae.g.length. Idempotent via
     * the ae.h[KRANZ_B] registry check. Never throws; failure only skips Kranz.
     */
    public static void injectItem(me data) {
        try {
            if (data == null) {
                return;
            }
            ae catalog = data.e;
            if (catalog == null) {
                return;
            }
            be[] g = catalog.g;
            if (g == null) {
                return;
            }
            // Registry-first idempotency: if this catalog instance already has
            // the item (double load, or a rebuilt catalog), just re-sync the
            // slot static — never duplicate, never skip a fresh catalog.
            be existing = catalog.h[KRANZ_B];
            if (existing != null) {
                sKranzSlot = existing.e;
                // Re-assert ae.f = g.length: on a second readDatum pass the game
                // resets ae.f to the ee-region count (q1:542) before this hook
                // runs, and z0.i sizes its scratch buffer by ae.f (see below).
                catalog.f = catalog.g.length;
                return;
            }
            if (g.length > MAX_SAFE_LENGTH) {
                return;
            }

            // Clone template: OMEGA (cost/cap/premium-key behavior).
            ee template = null;
            be omega = catalog.h[OMEGA_B];
            if (omega instanceof ee) {
                template = (ee) omega;
            }

            ee item = new ee();
            item.a = KRANZ_B;
            item.f = (short) KRANZ_G;
            item.g = 0;
            item.d = KRANZ_G; // g | (h << 16), as ae.a() would set it
            item.b = 0;       // no level requirement
            item.c = 0;       // no premium requirement
            item.j = 0;       // no upgrade variants
            item.k = item;    // chain root = self
            item.l = null;
            item.m = null;
            item.n = true;    // offensive-weapons list (ae.b)
            if (template != null) {
                item.h = template.h; // cost behavior follows OMEGA
                item.i = template.i; // cap key
                item.p = template.p; // cap value (cap = q ^ j)
                item.o = template.o;
            } else {
                item.h = 0;
                item.i = 0;
                item.p = 1; // cap 1 fallback
                item.o = false;
            }

            int slot = g.length; // next free slot; existing slots are not shifted
            item.e = slot;

            // Append one entry without shifting existing slots.
            be[] newG = new be[g.length + 1];
            System.arraycopy(g, 0, newG, 0, g.length);
            newG[slot] = item;
            catalog.g = newG;

            // Join the offensive-weapons list ae.b (what R0/p1.g iterate).
            ee[] b = catalog.b;
            if (b != null) {
                ee[] newB = new ee[b.length + 1];
                System.arraycopy(b, 0, newB, 0, b.length);
                newB[b.length] = item;
                catalog.b = newB;
            }

            // Base-index registry + total slot count.
            catalog.h[KRANZ_B] = item;
            // ae.f must equal g.length so the fort scratch buffer covers every
            // slot. The injected item is appended without shifting existing slots.
            // Ownership is sized separately from ae.g.length by dc.p/je.
            catalog.f = catalog.g.length;

            sKranzSlot = slot;
        } catch (Throwable ignored) {
            // State not ready; the next frame retries.
        }
    }

    /**
     * Grants ownership of the injected Kranz item — GRANT-IF-ABSENT, every
     * frame: reads the live count via c1/a.t and writes 1 ONLY when it is 0.
     *
     * Why not the constant-write pin used for perks: nothing in the game ever
     * writes a perk count after the grant, so a constant write is invisible
     * there. Purchasable items are different — the buy flow increments the
     * count (o3/p1.a: count = d(item)+1, where d() = c1/a.t(p1.m,6,slot)) and
     * the upgrade flow (o3/b.r1) consumes one. A constant write would stomp
     * those every frame: the player pays credits, the count snaps back to 1,
     * and the purchase is silently stolen (device-verified: buy 2 → UI shows
     * 2 → next frame the pin forces 1 → any UI refresh reveals the theft).
     * Grant-if-absent keeps the initial grant, the self-heal, and the
     * save-reload behavior, and never fights a non-zero game-written count.
     *
     * Gated on the same ready signal (q1.g != null) so it can never write
     * before slot allocation completed. No-op until injectItem succeeded.
     */
    public static void grantKranz(je player) {
        try {
            if (sKranzSlot < 0) {
                return;
            }
            if (player == null) {
                return;
            }
            me data = player.a;
            if (data == null || data.f == null) {
                return;
            }
            int current = ra.J(player.m, 6, sKranzSlot);
            if (current == 0) {
                ra.a0(player.m, 6, sKranzSlot, 1);
            }
        } catch (Throwable ignored) {
        }
    }
}

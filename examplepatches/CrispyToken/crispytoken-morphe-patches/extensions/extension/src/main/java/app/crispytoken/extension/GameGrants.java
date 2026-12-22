package app.crispytoken.extension;

import o3.i1;
import o3.l1;
import o3.p1;
import o3.q1;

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
     * the perk catalog {@code o3/i1.d} holds one {@code o3/l1} entry per perk;
     * each entry gets a sequential slot index in {@code l1.f} during the data
     * load (o3/q1's final slot-allocation loop, after weapons/utilities/defenses/
     * forts); ownership is read with {@code c1/a.t(p1.m, 6, l1.f)} and written
     * with {@code c1/a.S(p1.m, 6, l1.f, value)} — owned means value > 0. This
     * mirrors exactly what the game itself does when a perk is earned (o3/b.r1
     * writes counts the same way) and what the owned-list UI reads (o3/b.R0
     * includes items whose count is > 0).
     *
     * Called every frame from the GameLoop.nextFrame pin, idempotently: the
     * value written is constant (1), so after the first successful pass the
     * arena stops changing and there is no save-dirty churn (same pattern as
     * the frozen-credits R pin). The per-frame retry also self-heals any state
     * reset. Safe to call before the game is ready — every guard below makes
     * the call a no-op until the state is initialized.
     *
     * In-memory only; the arena change persists through the game's own save
     * mechanism like any legitimately earned perk.
     */
    public static void grantAllPerks(o3.p1 player) {
        try {
            if (player == null) {
                return;
            }
            o3.q1 data = player.a;
            if (data == null) {
                return;
            }
            // q1.g (the o1 catalog) is assigned by the data loader immediately
            // AFTER the perk slot-allocation loop completes. While it is null,
            // l1.f values are still their default 0 — and bitfield slot 0
            // belongs to the first weapon's ownership count — so granting then
            // would corrupt weapon ownership. This gate makes that impossible.
            if (data.g == null) {
                return;
            }
            i1 catalog = data.f;
            if (catalog == null) {
                return;
            }
            l1[] perks = catalog.d;
            if (perks == null) {
                return;
            }
            int base = player.m;
            for (int i = 0; i < perks.length; i++) {
                l1 perk = perks[i];
                // perk.f > 0: a positive slot proves q1 assigned it (perks are
                // allocated after all other item types, so slot 0 is never a
                // perk). Unassigned entries still carry the default 0.
                if (perk != null && perk.f > 0) {
                    c1.a.S(base, 6, perk.f, 1);
                }
            }
        } catch (Throwable ignored) {
            // State not ready (or unexpected shape) — the caller retries next frame.
        }
    }
}
package arpit.morphe.patches.zombiesrun.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import arpit.morphe.patches.zombiesrun.shared.Constants.COMPATIBILITY_ZOMBIES_RUN
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Unlocks the Zombies, Run! membership state.
 *
 * ZombieLink (the backend) is the source of truth for entitlements, but it does not gate
 * anything itself: on every profile sync the app stores the server's entitlement map in a
 * Room record (`Ltg3;`) and `Lgo0;->i(Ltg3;)Lwo6;` derives a `Memberships` object
 * (`Lwo6;`) from it — one Zombies, Run! tier (`Lc1c;`: `Free` / `Legacy` / `Subscriber` /
 * `Vip`) and one Marvel Move tier (`Lfe6;`: `Free` / `Subscriber` / `Founder`). Every
 * "is this user a member?" decision in the app then reads those two derived values
 * through `Ld1c;->i()` / `Lge6;->i()`:
 *
 * - `Lwo6;->c(Ljava/util/Set;)Z` — content authorisation for episodes *and* virtual races;
 * - `Lu8b;` (UnlocksInteractor) and the run-queue builder — whether queued content unlocks;
 * - `Lu36;->b(...)` — whether the next run gets a pre-roll advert (members get none);
 * - `Lqs6;` — supply-drop rarity (`>= Subscriber` gets the better odds);
 * - `Lzk3;`, `Lkb;`, `Lzm6;`, `Ld6a;`, `Lv17;`, `Lhca;` — upsell state, paywall visibility,
 *   rewards and telemetry.
 *
 * Because the gate is local, rewriting the two accessors is enough to make the client see a
 * full member. The patch therefore:
 *
 * 1. resolves both tier enums from their `<clinit>` constants, then rewrites **every**
 *    concrete accessor of each enum to return the top constant (`Vip` / `Founder`);
 * 2. forces `Lwo6;->c(Ljava/util/Set;)Z` to `true`, so a mission or race is unlocked even
 *    if a future build adds a tier comparison that bypasses the accessors.
 *
 * Point 1 has to cover the paywall's own implementations (`Ll40;` / `Lk40;`), not just the
 * synced ones (`Lgw6;` / `Lhe6;`): `Lkb;` (the membership paywall view model) builds a
 * fresh `Lwo6;` from its private tier resolver and writes it into the live `StateFlow` of
 * the membership repository (`Lkl6;->j0`) unconditionally, so patching only the synced
 * accessors lets simply opening the paywall restore the `Free` tier. `Lbl6;` (the
 * hard-coded `Free` Marvel default) is covered by the same rule.
 *
 * Deliberately not patched:
 * - the Play Billing purchase/restore flow — purchases cannot succeed on a re-signed
 *   build, and faking them would desync the local purchase state;
 * - `Ltg3;` / `Lkl8;` (the entitlement *setter*) — the server rewrites it on every sync,
 *   so only the consumers are worth patching;
 * - `Lql6;->a(...)` (the paywall's offer resolver) — it only decides what the sales screen
 *   shows, never what the user owns.
 *
 * Limitations: server-side entitlements are unchanged, so VIP-only server features (for
 * example virtual-race registration) can still be refused, and the published dates of the
 * 5K Training / The Walk legacy ids remain hard-coded `false` inside `Lwo6;->c`.
 */
@Suppress("unused")
val unlockMembershipPatch = bytecodePatch(
    name = "Unlock Membership",
    description = "Reports the top Zombies, Run! membership tier (Vip) and the top Marvel Move " +
        "tier (Founder) to every tier check in the app, and grants the memberships content " +
        "check unconditionally. Episodes, virtual races, supply-drop rarity, the upsell state " +
        "and the pre-roll advert gate then behave as for a full member. The Play purchase " +
        "flow is left untouched (purchases and restore still fail on a re-signed build) and " +
        "the server keeps its own entitlement data.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZOMBIES_RUN)

    execute {
        // Zombies, Run! tier (`Lc1c;`): every concrete `i()` must answer `Vip`.
        val zombiesRunTier = ZrTierEnumFingerprint.originalClassDefOrNull
            ?: throw PatchException(
                "Could not find the Zombies, Run! membership tier enum: no class has a " +
                    "<clinit> that defines the Free, Legacy, Subscriber and Vip constants.",
            )
        val zombiesRunTopTier = resolveEnumConstantField(
            clinit = ZrTierEnumFingerprint.originalMethod,
            enumType = zombiesRunTier.type,
            constant = ZOMBIES_RUN_TOP_TIER,
        )
        val zombiesRunAccessors = tierAccessorFingerprint(zombiesRunTier.type).matchAllOrNull()
            ?: throw PatchException(
                "Could not find any accessor of the Zombies, Run! tier enum " +
                    "(${zombiesRunTier.type}); the membership tier model changed.",
            )
        check(zombiesRunAccessors.size in 1..MAX_TIER_ACCESSORS) {
            "Expected 1..$MAX_TIER_ACCESSORS Zombies, Run! tier accessors, found " +
                "${zombiesRunAccessors.size}. The membership tier model changed."
        }
        zombiesRunAccessors.forEach { match ->
            match.method.returnTierConstant(zombiesRunTier.type, zombiesRunTopTier)
        }

        // Marvel Move tier (`Lfe6;`): every concrete `i()` must answer `Founder`.
        val marvelTier = MarvelTierEnumFingerprint.originalClassDefOrNull
            ?: throw PatchException(
                "Could not find the Marvel Move membership tier enum: no class has a " +
                    "<clinit> that defines the Free, Subscriber and Founder constants.",
            )
        val marvelTopTier = resolveEnumConstantField(
            clinit = MarvelTierEnumFingerprint.originalMethod,
            enumType = marvelTier.type,
            constant = MARVEL_TOP_TIER,
        )
        val marvelAccessors = tierAccessorFingerprint(marvelTier.type).matchAllOrNull()
            ?: throw PatchException(
                "Could not find any accessor of the Marvel Move tier enum " +
                    "(${marvelTier.type}); the membership tier model changed.",
            )
        check(marvelAccessors.size in 1..MAX_TIER_ACCESSORS) {
            "Expected 1..$MAX_TIER_ACCESSORS Marvel Move tier accessors, found " +
                "${marvelAccessors.size}. The membership tier model changed."
        }
        marvelAccessors.forEach { match ->
            match.method.returnTierConstant(marvelTier.type, marvelTopTier)
        }

        // Belt and braces: the single content-authorisation function. `Lwo6;` is pinned by
        // its `toString()` literal `"Memberships(zr="` (unique in the APK), and inside it
        // the only `(Ljava/util/Set;)Z` method is the unlock check used by episodes,
        // virtual races and the run-queue builder. Forcing it `true` keeps queued content
        // playable even if a future build stops asking the accessors.
        val contentUnlock = ContentUnlockFingerprint.method
        check((contentUnlock.implementation?.registerCount ?: 0) >= 1) {
            "The ${contentUnlock.definingClass} content check has no registers; cannot be " +
                "forced to return true."
        }
        contentUnlock.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}

/**
 * Replaces the beginning of a tier accessor with a constant `return` of [field].
 *
 * The original body is left in place as unreachable code: the accessors are tiny getters,
 * so prepending the return avoids removing instructions (and with them any label or
 * try-block a future build might attach to the body).
 *
 * Register use: the release build gives `gw6.i()`, `l40.i()`, `he6.i()` and `k40.i()` two
 * registers (`v0` plus `p0`), and `bl6.i()` one (`.registers 1`). `v0` is the first
 * register in all of them — a spare local in the two-register bodies, and an alias of `p0`
 * in `bl6.i()`, where writing the enum constant is legal because the incoming `this` is
 * dead from the injected `return` onwards.
 */
private fun MutableMethod.returnTierConstant(tierType: String, field: FieldReference) {
    require(field.definingClass == tierType && field.type == tierType) {
        "$field is not a static $tierType field of $tierType."
    }
    check((implementation?.registerCount ?: 0) >= 1) {
        "${definingClass}->$name() has no registers; cannot be forced to return $field."
    }

    addInstructions(
        0,
        """
            sget-object v0, $tierType->${field.name}:$tierType
            return-object v0
        """,
    )
}

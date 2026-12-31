package app.crispytoken.patches.redcon

import app.crispytoken.patches.shared.Constants.COMPATIBILITY_REDCON
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Sets the three REDCON premium-tier bits (REDCON 1 + 2 + 3) in the player state.
 *
 * The premium word is `o3/p1.d`, an offset into the state arena (`c1/a.s`). The low three bits
 * encode owned premium tiers; `q3/b.E()` derives the current tier from `arena[d] & 7`, and every
 * content gate checks `(arena[d] & requiredMask) == requiredMask`. OR-ing `0b111` into `d` via the
 * checksum-safe `c1/a.K(II)V` therefore unlocks the whole campaign, alternative fortress layouts,
 * and all premium weapons/defenses — the same end state the original Luckypatcher save produced,
 * but achieved with an in-memory code hook. Save I/O is redirected to an isolated save file by
 * the shared `applySaveIsolation()` helper, so the vanilla save stays pristine.
 *
 * Two hooks so the bits are set regardless of which path runs first:
 *  - `q3/b.E()`  — the tier getter, invoked during campaign/scene setup.
 *  - `o3/m1.e()` — the item availability gate, invoked when weapons/defenses/upgrades are checked.
 *
 * `c1/a.K` keeps the runtime state checksum (`c1/a.f446q`) consistent, and the game performs no
 * independent integrity verification, so the change is not detectable through normal play.
 */
val maxPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks the maximum premium tier with all corresponding benefits. Creates a copy of your unpatched save which is used while any patches are active. Remove all patches to restore your old save.",
    default = false,
) {
    extendWith("extensions/extension.mpe")
    compatibleWith(COMPATIBILITY_REDCON)

    execute {
        applyInstallGateBypass()
        applySaveIsolation()

        // Hook 1: q3/b.E() — premium-tier getter, called during scene/campaign setup.
        // p0 = this (q3/b). Set arena[this.c0.d] |= 0b111 before the original body runs.
        PremiumTierFingerprint.method.addInstructions(
            0,
            """
                iget-object t0, p0, Lo4;->e0:Lje;
                iget t1, t0, Lje;->d:I
                const/16 t2, 0x7
                invoke-static { t1, t2 }, Lra;->R(II)V
            """.trimIndent(),
        )

        // Hook 2: o3/m1.e(Lje;)Z — item availability gate.
        // p1 = the o3/p1 player state. Set arena[p1.d] |= 0b111 so the premium requirement passes.
        ItemAvailabilityFingerprint.method.addInstructions(
            0,
            """
                iget t0, p1, Lje;->d:I
                const/16 t1, 0x7
                invoke-static { t0, t1 }, Lra;->R(II)V
            """.trimIndent(),
        )
    }
}

/**
 * Silently applies REDCON's anti-tamper install-gate bypass.
 *
 * Every patch in this repo calls this at the start of its `execute`, so a re-signed (sideloaded)
 * build always launches no matter which patches are selected — the bypass is no longer a
 * standalone option. (When several patches are enabled together the stub is inserted more than
 * once; that is harmless because its `return-void` makes every later copy unreachable.)
 *
 * `mojo/Toolkit.startDeferred()` enforces two checks before the game starts, both fed by the
 * collector `c1/a.l`:
 *  1. Signature: unless `c1/a.y` (hex MD5 of the APK signing cert) equals HEXAGE's
 *     `719ed6613f886cd052eb298dac3d80be`, it calls `Activity.finish()` — a silent instant close.
 *     Every Morphe build is re-signed, so this alone kills the app before any splash screen.
 *  2. Installer: unless `c1/a.w` is true or `c1/a.x` (installer package) starts with
 *     `com.android`/`com.google`, it shows "This app requires installation from Google Play."
 *     and force-closes on dismiss. This is what the APKMirror sideload hit.
 *
 * Stubbing `c1/a.l` to set `w = true` and `y = <HEXAGE md5>` then `return-void` makes the whole
 * collector unreachable, so both checks pass. On a legitimate Play Store install the effect is
 * identical (the real checks would pass anyway), so this is harmless there too.
 */
private fun applyInstallGateBypass() {
    // c1/a.w = true  -> installer check is skipped entirely.
    // c1/a.y = HEXAGE cert MD5 -> signature check passes.
    InstallerGateFingerprint.method.addInstructions(
        0,
        """
            const/4 t0, 0x1
            sput-boolean t0, Llr;->j:Z
            const-string t0, "719ed6613f886cd052eb298dac3d80be"
            sput-object t0, Llr;->l:Ljava/lang/String;
            return-void
        """.trimIndent(),
    )
}

/**
 * Silently applies save isolation — the guarantee that the player's vanilla
 * save is left completely alone whenever ANY patch from this repo is active.
 *
 * The vanilla game keeps ONE save (internal storage file "1", legacy fallback
 * "0"). With any patch enabled, the whole session is redirected to a separate
 * file "1_modded", seeded once with a raw copy of the vanilla save (the
 * on-disk cipher is slot-independent, so a raw copy is valid):
 *
 *   a. `m3/b.l` (game-data load) — at the very top, calls
 *      `RedconModLoader.migrateSaveIfAbsent()`: the one-time vanilla→modded
 *      copy. The `.modded-v2` marker (internal storage) keeps it from
 *      re-firing over legitimate modded progress. Runs before any redirected
 *      read.
 *   b. `Platform.g0` (save reader) — overwrites the computed filename with
 *      `RedconModLoader.moddedSaveName()`.
 *   c. `m3/b.q` (save writer) — same overwrite; the ".tmp" name and the
 *      rename target both derive from the overwritten register.
 *
 * The Platform.S cache keys stay on the original slot int on both sides.
 * Removing ALL patches then leaves vanilla reading the pristine "1" — the
 * original game, loading the original save that never saw any interference
 * from any patch.
 *
 * Every patch calls this at the start of its `execute` (plus
 * `extendWith("extensions/extension.mpe")` for the two helper methods).
 * Each hook is guarded against double-insertion: when several patches are
 * enabled together, the first one installs them and the rest skip.
 */
private fun applySaveIsolation() {
    val loader = "LRedconModLoader;"

    // a) One-time vanilla→modded seed, at the very top of the game-data load,
    //    before any redirected read.
    if (!hasLoaderCall(GameDataStoredFingerprint, "migrateSaveIfAbsent")) {
        GameDataStoredFingerprint.method.addInstruction(
            0,
            "invoke-static { }, $loader->migrateSaveIfAbsent()V",
        )
    }

    // b) Reader redirect — overwrite the filename computed in Platform.g0.
    val saveReader = PlatformSaveReadFingerprint
    if (!hasLoaderCall(saveReader, "moddedSaveName")) {
        val reader = saveReader.method
        val readNameIdx = reader.instructions.indexOfFirst { instr ->
            instr.opcode == Opcode.INVOKE_STATIC &&
                instr is ReferenceInstruction &&
                (instr.reference as? MethodReference)?.let {
                    it.definingClass == "Ljava/lang/String;" && it.name == "valueOf" &&
                        it.returnType == "Ljava/lang/String;" &&
                        it.parameterTypes == listOf("I")
                } == true
        }
        require(readNameIdx >= 0) {
            "REDCON: save-reader filename computation (String.valueOf(I)) not found in Platform.g0"
        }
        require(reader.instructions[readNameIdx + 1].opcode == Opcode.MOVE_RESULT_OBJECT) {
            "REDCON: expected move-result-object after valueOf in Platform.g0"
        }
        // NOTE: addInstructions (plural) — the singular form silently drops
        // everything after the first instruction.
        reader.addInstructions(
            readNameIdx + 2,
            """
                invoke-static { }, $loader->moddedSaveName()Ljava/lang/String;
                move-result-object v0
            """.trimIndent(),
        )
    }

    // c) Writer redirect — same overwrite in m3/b.q.
    val saveWriter = GameSaveWriterFingerprint
    if (!hasLoaderCall(saveWriter, "moddedSaveName")) {
        val writer = saveWriter.method
        val writeNameIdx = writer.instructions.indexOfFirst { instr ->
            instr.opcode == Opcode.INVOKE_STATIC &&
                instr is ReferenceInstruction &&
                (instr.reference as? MethodReference)?.let {
                    it.definingClass == "Ljava/lang/String;" && it.name == "valueOf" &&
                        it.returnType == "Ljava/lang/String;" &&
                        it.parameterTypes == listOf("I")
                } == true
        }
        require(writeNameIdx >= 0) {
            "REDCON: save-writer filename computation (String.valueOf(I)) not found in m3/b.q"
        }
        require(writer.instructions[writeNameIdx + 1].opcode == Opcode.MOVE_RESULT_OBJECT) {
            "REDCON: expected move-result-object after valueOf in m3/b.q"
        }
        writer.addInstructions(
            writeNameIdx + 2,
            """
                invoke-static { }, $loader->moddedSaveName()Ljava/lang/String;
                move-result-object v2
            """.trimIndent(),
        )
    }
}

/**
 * True when [fingerprint]'s method already contains a call to
 * `RedconModLoader.[name]` — the double-insertion guard for
 * [applySaveIsolation] when several patches are applied together.
 */
private fun hasLoaderCall(fingerprint: Fingerprint, name: String): Boolean = fingerprint.method.instructions.any { instr ->
    instr is ReferenceInstruction &&
        (instr.reference as? MethodReference)?.let {
            it.definingClass == "LRedconModLoader;" && it.name == name
        } == true
}

/**
 * Freezes the player's credits — REDCON's actual "money" currency — at a configurable amount.
 *
 * Credits are stored in the state arena at the offset held in `o3/p1.f` (the value is
 * `c1/a.s(f)`, XOR-encrypted with `c1/a.p`). The game spends/earns credits through
 * `c1/a.b(f, ±delta)` and writes them with `c1/a.R(f, value)`, the checksum-consistent setter.
 *
 * The patch injects a pin at the top of the engine's per-frame driver `mojo/GameLoop.nextFrame(J)V`:
 * every frame it re-writes `arena[f] = <amount>` via the game's own state singleton `q3/b.j0.c0`,
 * so the balance can never fall. The pin is null-guarded — skipped until the campaign state exists
 * — so boot/menu frames are untouched. In-memory only; save I/O is redirected to the isolated
 * `1_modded` save file by `applySaveIsolation()`, so the vanilla save stays pristine.
 */
val frozenCreditsPatch = patch(
    name = "Infinite credits",
    description = "Pins your credit balance at the chosen number. Creates a copy of your unpatched save which is used while any patches are active. Remove all patches to restore your old save.",
    default = false,
) {
    extendWith("extensions/extension.mpe")
    compatibleWith(COMPATIBILITY_REDCON)

    val frozenAmount by intOption(
        key = "frozenCreditsAmount",
        default = 999999,
        title = "Frozen credit amount",
        description = "The credit balance to pin. It is re-written every frame, so your balance " +
            "stays at this value even after spending.",
    )

    execute {
        applyInstallGateBypass()
        applySaveIsolation()

        val amount = (frozenAmount ?: 999999).coerceIn(0, Int.MAX_VALUE)
        GameLoopNextFrameFingerprint.method.addInstructions(
            0,
            """
                sget-object t0, Lo4;->k0:Lo4;
                if-eqz t0, :crispyFreezeCreditsSkip
                iget-object t0, t0, Lo4;->e0:Lje;
                if-eqz t0, :crispyFreezeCreditsSkip
                iget t0, t0, Lje;->f:I
                const t1, 0x${amount.toString(16)}
                invoke-static { t0, t1 }, Lra;->Z(II)V
                :crispyFreezeCreditsSkip
            """.trimIndent(),
        )
    }
}

/**
 * Pins the player's level to the game's maximum (60), unlocking every level-gated item and showing
 * level 60 in the HUD.
 *
 * REDCON tracks level in two places that must agree:
 *
 *  1. **Stored level** — `arena[o3/p1.h]`, written by the level-up routine `o3/p1.b(I)Z`. The
 *     equipment availability gate `o3/m1.e(Lje;)Z` reads this (`arena[level] >= requiredLevel`,
 *     plus the premium mask the Max premium patch covers), so pinning it unlocks every level-gated
 *     weapon/defense/upgrade.
 *  2. **Displayed level** — the HUD widgets `o3/m` and `q3/g` do *not* read `arena[h]`. Each keeps
 *     a local XP counter and derives the shown level with `o3/p1.f(I)I` — a scan of the threshold
 *     array `o3/q1.e` (an `int[61]`, levels 0–60) that caps at 60 — caching the result in its field
 *     `A`. Pinning `arena[h]` alone therefore left the on-screen level stuck at the real value (the
 *     original bug: the HUD kept showing 52 even though the gate was already satisfied).
 *
 * This patch therefore does four things:
 *  - stubs `o3/p1.f(I)I` to `return 60`, so every XP→level derivation — and thus both HUD widgets —
 *    reports the maximum;
 *  - re-writes `arena[h] = 60` every frame at the top of `mojo/GameLoop.nextFrame(J)V` through the
 *    state singleton `q3/b.j0.c0` (null-guarded), pinning the stored level the equipment gate reads;
 *    and
 *  - stubs the availability gate `o3/m1.e(Lje;)Z` to `return true`, so every weapon/defense/
 *    utility is offered in the equipment menus unconditionally. This removes the last timing
 *    dependency: the menus no longer wait on their own initialization catching the pinned state, nor
 *    on the one-time campaign-load grant (`q3/b.T`) having run;
 *  - injects the boss-only KRANZ CANNON (`room#master_x`, GID 483 — a layout-only room never loaded
 *    as a catalog item) as a synthetic item at the `q1.g` ready-gate store inside `o3/q1.readDatum`,
 *    taking the next free slot (204) without shifting existing slots (save-safe), and grants its
 *    ownership every frame via a grant-if-absent pin merged into the level pin above. The PoC that
 *    proved item-pool injection works; see redcon_docs/04-item-system.md.
 *
 * 60 is the hard maximum, so this is a fixed pin with no option. In-memory only; save I/O is
 * redirected to the isolated `1_modded` save file by `applySaveIsolation()`.
 */
val maxLevelPatch = patch(
    name = "Unlock all equipment",
    description = "Unlocks every weapon, utility and defense equipment and upgrades by pinning your player level to the maximum 60. Also adds the boss-only KRANZ CANNON to your weapons list as a new item. (If the menus appear empty, relaunching the game once should fix it) Apply together with \"Unlock premium\" to include premium-gated content. Creates a copy of your unpatched save which is used while any patches are active. Remove all patches to restore your old save.",
    default = false,
) {
    extendWith("extensions/extension.mpe")
    compatibleWith(COMPATIBILITY_REDCON)

    execute {
        applyInstallGateBypass()
        applySaveIsolation()

        // 1) Stub the XP→level derivation. f(I)I is a threshold-array scan capped at 60; forcing it
        //    to return 60 makes every derived level — including the cached display field A in the
        //    o3/m and q3/g HUD widgets — report the maximum. v0 is a declared local (.locals 3), so
        //    the early return is valid and the original body simply becomes unreachable.
        LevelFromXpFingerprint.method.addInstructions(
            0,
            """
                const/16 v0, 0x3c
                return v0
            """.trimIndent(),
        )

        // 2) Per-frame state pin (merged): grant the injected KRANZ CANNON ownership
        //    (grant-if-absent — never stomps a game-written count) AND pin the stored
        //    level arena[h] = 60 (what the equipment gate o3/m1.e actually reads).
        //    One shared null-guard via q3/b.j0.c0 so boot/menu frames are skipped.
        //    Register flow: t0 = player for the grantKranz call, then t0 is reloaded
        //    with p1.h for the level pin — no extra temp register needed.
        GameLoopNextFrameFingerprint.method.addInstructions(
            0,
            """
                sget-object t0, Lo4;->k0:Lo4;
                if-eqz t0, :crispyPinSkip
                iget-object t0, t0, Lo4;->e0:Lje;
                if-eqz t0, :crispyPinSkip
                invoke-static { t0 }, LGameGrants;->grantKranz(Lje;)V
                iget t0, t0, Lje;->h:I
                const/16 t1, 0x3c
                invoke-static { t0, t1 }, Lra;->Z(II)V
                :crispyPinSkip
            """.trimIndent(),
        )

        // 3) Stub the equipment availability gate o3/m1.e(Lje;)Z to `return true`. This is the
        //    canonical "is this item available" check (arena[level] >= required && the premium mask
        //    matches). Forcing it true makes every weapon/defense/utility appear in the menus
        //    immediately, no matter when the menu initializes or whether the one-time campaign-load
        //    grant (q3/b.T) has run. v0 is a declared local (.locals 2).
        ItemAvailabilityFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // 4) Inject the KRANZ CANNON item — right after the `q1.g` ready-gate store
        //    (the `this.g = new o1[...]` iput). At that point: all slots allocated,
        //    h[] registry filled, ready gate set — and the o1 loop + return-void
        //    follow by PURE fall-through, so no jump can skip the insert (inserting
        //    before the final return-void does NOT work: the o1 loop's exit `if-ge`
        //    jumps to the label attached to return-void — the documented label trap).
        //    The call takes p0 (this) and needs no temp registers. Injection precedes
        //    the save-load arena sizing in m3/b (which runs after readDatum returns),
        //    so i1.g.length = 205 is what the arena math sees.
        //
        //    Matching note: reference-only match (the hasLoaderCall shape) — Morphe's
        //    instruction opcode stringifies differently from dexlib2's Opcode enum, so
        //    an `opcode ==` guard silently never matches. The first FieldReference to
        //    q1.g in the method IS the store (verified: index 319, ahead of the two
        //    q1.g loads at 320/326).
        val readDatum = ItemDataLoaderFingerprint.method
        val gStore = readDatum.instructions.indexOfFirst { instr ->
            instr is ReferenceInstruction &&
                (instr.reference as? FieldReference)?.let {
                    it.definingClass == "Lme;" && it.name == "f"
                } == true
        }
        require(gStore >= 0) { "REDCON: q1.g ready-gate store not found in q1.readDatum" }
        readDatum.addInstruction(
            gStore + 1,
            "invoke-static { p0 }, LGameGrants;->injectItem(Lme;)V",
        )
    }
}

/**
 * Removes the per-item ownership cap so every weapon, defense and utility can be stocked far beyond
 * the game's normal limit.
 *
 * Each item's owned-count is a 6-bit field in the state arena (`arena[p1.m]`, bit position
 * `item.f * 6`, via `c1/a.t`/`c1/a.S`), so the absolute storage ceiling is 63 per item.
 *
 * Weapons/utilities (`o3/m1`) enforce their lower normal cap through the method
 * `o3/m1.c(p1)` = `min((level - requiredLevel) + 1, itemCap)`; the buy gate (`o3/n.D`) refuses
 * once total-owned (`o3/m1.d`) reaches it. Stubbing `o3/m1.c` to `return 63` lifts that ceiling
 * to the storage maximum.
 *
 * Defence turrets (`o3/n1`) are a separate class with no methods at all: their cap is computed
 * inline — the same formula — in the buy gate (`o3/q.D`) and the detail panel (`o3/s`) from the
 * item's data cap `n1.i ^ n1.j`. `o3/q1.readDatum` decodes that cap from the game data (4 for
 * every turret type) and stores it obfuscated with a random per-item key, so there is no method
 * to stub; instead the patch overwrites the decoded cap at its source — in `readDatum`, right
 * where the value is obfuscated — forcing `n1.i ^ n1.j = 63` for every turret. The purchase cost
 * (`n1.h ^ n1.j`) is a separate write and stays untouched.
 *
 * The buy gates then allow purchases until the 6-bit counter fills — and stops exactly there, so
 * the counter can never overflow/wrap. The item-detail panels and the campaign-load grant read the
 * same values, so the UI stays consistent (your real owned count vs. the raised max).
 *
 * In-memory only; save I/O is redirected to the isolated `1_modded` save file by
 * `applySaveIsolation()`.
 */
val uncapEquipmentPatch = patch(
    name = "Unlimited equipment",
    description = "Raises the per-item ownership cap on every weapon, utility and defense turret up to maximum 63 per item. Creates a copy of your unpatched save which is used while any patches are active. Remove all patches to restore your old save.",
    default = false,
) {
    extendWith("extensions/extension.mpe")
    compatibleWith(COMPATIBILITY_REDCON)

    execute {
        applyInstallGateBypass()
        applySaveIsolation()

        // 1) Weapons/utilities (o3/m1): stub the max-count method to 63 (the 6-bit storage
        //    maximum). v0 is the only declared local (.locals 1), so the early return is valid;
        //    the original min() body simply becomes unreachable.
        EquipmentMaxCountFingerprint.method.addInstructions(
            0,
            """
                const/16 v0, 0x3f
                return v0
            """.trimIndent(),
        )

        // 2) Defences (o3/n1) never pass through o3/m1.c: the buy gate (o3/q.D) and the detail
        //    panel (o3/s) compute the cap inline as
        //        min((level - requiredLevel) + 1, n1.i ^ n1.j)
        //    and o3/n1 has no methods to stub. readDatum decodes the data cap from the game data
        //    and stores it obfuscated with a random per-item key (n1.i = data ^ n1.j, where
        //    n1.j = c1/a.F()), so every consumer reads it back as the raw data value — 4 for all
        //    turret types. Overwrite the decoded value with 63 right where it lands in v7, between
        //    the `move-result` and the XOR with the key: n1.i becomes 63 ^ n1.j and every consumer
        //    computes a cap of 63. The cost (n1.h ^ n1.j) is a separate write, left untouched.
        val readDatum = ItemDataLoaderFingerprint.method
        val dataCapWrite = fieldAccess(
            definingClass = "Lfe;",
            name = "h",
            type = "I",
            opcode = Opcode.IPUT,
        )
        // The write sequence is contiguous:
        //   invoke e0.e() / move-result v7 / iget v8, n1.j / xor v7, v8 / iput n1.i, v7
        // so the value register (v7) is fed two slots before the iput.
        val writeIndex = readDatum.instructions.indexOfFirst { dataCapWrite.matches(readDatum, it) }
        require(writeIndex >= 2) {
            "REDCON: data-cap write (iput Lfe;->h:I) not found in me.readDatum"
        }
        readDatum.addInstruction(writeIndex - 2, "const/16 v7, 0x3f")
    }
}

/**
 * Fort mod loader — loads JSON fortress mods into the base game.
 *
 * Ports the Android side of [mavanha/Redcon-modloader](https://github.com/mavanha/Redcon-modloader)
 * (MIT) into a pure Morphe patch. The upstream `RedconModLoader` + `RedconGids`
 * sources are vendored verbatim into the `:extensions:extension` module (compiled
 * against `:redcon-stubs`; one adaptation: the last-resort mods-dir fallback
 * points at `net.hexage.redcon` instead of `net.hexage.redmod`), and this patch
 * wires them into the game with the same three code hooks upstream's
 * `patch_apk.py` applies, plus the five 64-cell engine constants and
 * save-file isolation (details below):
 *
 *  1. `o3/z0.readDatum` — capture the fort id (the FIRST `mojo/e0.q()` result,
 *     which the game discards) between the two back-to-back id reads and hand it
 *     to `RedconModLoader.onFortId`.
 *  2. `m3/b.l` — after the global object table (`mojo/f.c`) is stored, call
 *     `onGameDataLoaded()`: the loader's one-shot scan/parse/apply pipeline
 *     (one-shot guard + catch-all live inside the loader).
 *  3. `q3/b.O` — replace the saved-fort loop: the first pass consumes the fort
 *     section via `loadSavedForts` (discarding every entry — the object table
 *     isn't built yet at this point, smali 2890) while capturing the stream,
 *     position, and catalog; a replay at the end of `onGameDataLoaded` re-reads
 *     the section once the table and mod additions exist, so saved forts —
 *     vanilla AND modded — actually load. Orphans are still discarded safely
 *     and mod-shrunk forts are sanitized.
 *  4. Five `const/16 0x20` → `0x40` grid-cell array caps (32 → 64 cells).
 *  5. Save isolation — shared helper `applySaveIsolation()`, now applied by
 *     EVERY patch in this repo: filename redirects in `Platform.g0` /
 *     `m3/b.q` plus a one-time vanilla-save copy at the very top of `m3/b.l`.
 *
 * The loader dex travels inside the patch via
 * `extendWith("extensions/extension.mpe")` and is injected into the APK
 * whenever any patch in this repo is enabled (every patch shares the same
 * extension — the mod loader plus the save-isolation and perk-grant helpers).
 *
 * **Mods directory** (created on first launch; app-specific external storage, so
 * no runtime permissions are needed):
 * `/storage/emulated/0/Android/media/net.hexage.redcon/mods/`: each pack is a
 * folder with a `mod.json` manifest plus its fort JSON files under `forts/`;
 * `mods/modloader.log` records every load. The mod format and the
 * example pack are documented in the upstream README — the same JSON files work
 * on every platform.
 *
 * **Save compatibility**: this patch isolates the modded session in its own
 * save file (`1_modded` in internal storage, seeded once with a raw copy of
 * the vanilla save — the on-disk cipher is slot-independent, so a raw copy is
 * valid). Your original save file is NEVER touched while any patch is enabled
 * (save isolation is shared by every patch — see `applySaveIsolation`),
 * so removing the patches is always safe: vanilla loads the pristine original.
 * This matters because the vanilla failure mode is destructive — its save
 * parser swallows the orphan-fort NPE (m3/b.l's catch), resets the campaign,
 * and the periodic autosave then overwrites the original file.
 *
 * With the patch enabled, removing or disabling a mod is also safe —
 * orphaned fort entries are skipped and sanitized at load.
 *
 * Trade-off: progress made while modding lives only in the modded file; the
 * vanilla side resumes from the state at first modded launch. A sanitized
 * parity mirror is a possible follow-up. Re-adding the patch after vanilla
 * play resumes the modded timeline (the two timelines never merge).
 */
val fortModsPatch = patch(
    name = "Fort mod loader",
    description = "Injects a loader mechanism for JSON fortress mods from `Android/media/net.hexage.redcon/mods/`. Edit any vanilla fort or add new playable ones to the Layouts menu. Uses the same mod files as Mavanha's `Redcon-modloader` project on GitHub. Creates a copy of your unpatched save which is used while any patches are active. Remove all patches to restore your old save.",
    default = false,
) {
    extendWith("extensions/extension.mpe")
    compatibleWith(COMPATIBILITY_REDCON)

    execute {
        applyInstallGateBypass()

        val loader = "LRedconModLoader;"

        // 1) Fort-id registration — o3/z0.readDatum reads two strings through
        //    mojo/e0.q(); the game discards the first result, which is the fort
        //    id. Capture it between the two invokes. v0 is dead here: the
        //    original code's next write is its own `move-result-object v0`, two
        //    instructions later, after our call has consumed the id.
        val readDatum = FortIdReadFingerprint.method
        val firstIdRead = readDatum.instructions.indexOfFirst { instr ->
            instr.opcode == Opcode.INVOKE_VIRTUAL &&
                instr is ReferenceInstruction &&
                (instr.reference as? MethodReference)?.let {
                    it.definingClass == "Log;" && it.name == "s" &&
                        it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty()
                } == true
        }
        require(firstIdRead >= 0) {
            "REDCON: fort-id read (mojo/e0.q) not found in o3/z0.readDatum"
        }
        readDatum.addInstruction(firstIdRead + 1, "move-result-object v0")
        readDatum.addInstruction(
            firstIdRead + 2,
            "invoke-static { p0, v0 }, $loader->onFortId(Ly8;Ljava/lang/String;)V",
        )

        // 2) Game-data-loaded trigger — immediately after the global object
        //    table store, run the loader's one-shot pipeline. By then every fort
        //    id has been registered through hook 1.
        val gameDataStore = GameDataStoredFingerprint.method
        val tableStore = gameDataStore.instructions.indexOfFirst { instr ->
            instr.opcode == Opcode.SPUT_OBJECT &&
                instr is ReferenceInstruction &&
                (instr.reference as? FieldReference)?.let {
                    it.definingClass == "Ll6;" && it.name == "b"
                } == true
        }
        require(tableStore >= 0) {
            "REDCON: game-data table store (mojo/f.c) not found in m3/b.l"
        }
        gameDataStore.addInstruction(
            tableStore + 1,
            "invoke-static { }, $loader->onGameDataLoaded()V",
        )

        // 2b) Save isolation — shared helper, now applied by every patch in
        //     this repo (see applySaveIsolation): the vanilla save stays
        //     pristine while any patch is active.
        applySaveIsolation()

        // 3) Safe saved-fort loading — replace q3/b.O's fort loop. Strategy
        //    (no label surgery needed):
        //      a. capture stream (v10 <- p1), position (j3/b.a), and catalog
        //         (v9 = o3/i1.h — the SAME array the loader mutates in-place
        //         for modded forts) into RedconModLoader statics;
        //      b. call loadSavedForts(v9, v10) — the first pass consumes the
        //         section (discarding entries: the object table isn't stored
        //         until smali 2890, i.e. AFTER this hook runs);
        //      c. replace the bound read (`invoke j3/b.c()I` + `move-result v10`)
        //         with `const/4 v10, 0x0` and `move v11, v2` with `const/4 v11,
        //         0x0` so the header test `if-ge v11, v10` exits immediately.
        //    RedconModLoader.replaySavedForts() (end of onGameDataLoaded, after
        //    mods are registered) rewinds the stream to the captured position
        //    and re-runs loadSavedForts — table + modded forts now resolvable —
        //    so saved builds actually load.
        val savedForts = SavedFortLoadFingerprint.method
        val savedInstrs = savedForts.instructions
        val loopHeader = savedInstrs.indices.first { i ->
            val instr = savedInstrs[i]
            instr.opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
                instr is ReferenceInstruction &&
                (instr.reference as? MethodReference)?.let {
                    it.definingClass == "Lm4;" && it.name == "b" &&
                        it.returnType == "I" && it.parameterTypes.isEmpty()
                } == true &&
                i > 0 && savedInstrs[i - 1].opcode == Opcode.GOTO &&
                i + 1 < savedInstrs.size && savedInstrs[i + 1].opcode == Opcode.MOVE_RESULT
        }
        require(loopHeader >= 0) {
            "REDCON: saved-fort loop header not found in q3/b.O"
        }
        // Order matters — hard-won lesson (the v1.4.0/v1.4.1 bug): the loop-entry
        // label (vanilla smali :cond_7) is attached to the ORIGINAL bound-read
        // instruction. Inserting BEFORE it leaves the ownership loop's exit gate
        // (if-ge -> label) jumping clean over the insert and into the neutralized
        // region, making the capture + loadSavedForts unreachable — the fort
        // section was never parsed. So neutralize the loop 1:1 FIRST (label stays
        // put), THEN insert the capture after the labeled instructions, before the
        // exit test. Registers: v10/v11 are the neutralized bound/counter (the
        // exit test needs 0/0) — the capture uses v12/v13 and keeps v9 (the
        // catalog array) intact for the loadSavedForts call.
        savedForts.replaceInstruction(loopHeader, "const/4 v10, 0x0")
        savedForts.replaceInstruction(loopHeader + 2, "const/4 v11, 0x0")
        savedForts.removeInstruction(loopHeader + 1)
        savedForts.addInstructions(
            loopHeader + 2,
            """
                move-object/from16 v12, p1
                iget v13, v12, Lm4;->b:I
                sput v13, $loader->sSavedPos:I
                sput-object v12, $loader->sSavedStream:Lm4;
                sput-object v9, $loader->sSavedCatalog:[Lbe;
                invoke-static { v9, v12 }, $loader->loadSavedForts([Lbe;Lm4;)V
            """.trimIndent(),
        )

        // 4) 64-cell engine cap — five 0x20 → 0x40 array-size constants feeding
        //    the grid-cell arrays (verified 2.2.0 smali sites).
        patchGridCap(GridCapS0StaticFingerprint, "Lr8;->r1:[Ltg;", "const/16 v0, 0x40")
        patchGridCap(GridCapS0CtorFingerprint, "Lr8;->K:[Ltg;", "const/16 v0, 0x40")
        patchGridCap(GridCapU0CtorFingerprint, "Lt8;->x:[Ltg;", "const/16 v0, 0x40")
        patchGridCap(GridCapN3AStaticFingerprint, "La;->m:[I", "const/16 v0, 0x40")
        patchGridCap(GridCapN3CQFingerprint, "Lc;->p:[Ltg;", "const/16 v2, 0x40")
    }
}

/**
 * Rewrites the `const/16 vX, 0x20` (32-cell) that feeds the `new-array` stored
 * into [fieldRef] (smali `class->field:type`) to [replacement] (`0x40` = 64
 * cells). The store must be preceded directly by its `new-array`, which must be
 * preceded directly by the const — the shape verified for all five 2.2.0 sites.
 */
private fun patchGridCap(fingerprint: Fingerprint, fieldRef: String, replacement: String) {
    val method = fingerprint.method
    val storeIndex = method.instructions.indexOfFirst { instr ->
        (instr.opcode == Opcode.IPUT_OBJECT || instr.opcode == Opcode.SPUT_OBJECT) &&
            instr is ReferenceInstruction &&
            (instr.reference as? FieldReference)?.let {
                "${it.definingClass}->${it.name}:${it.type}" == fieldRef
            } == true
    }
    require(storeIndex >= 2) { "REDCON: grid-cap store ($fieldRef) not found" }
    require(method.instructions[storeIndex - 1].opcode == Opcode.NEW_ARRAY) {
        "REDCON: expected new-array before grid-cap store ($fieldRef)"
    }
    require(method.instructions[storeIndex - 2].opcode == Opcode.CONST_16) {
        "REDCON: expected const/16 before grid-cap new-array ($fieldRef)"
    }
    method.replaceInstruction(storeIndex - 2, replacement)
}

/**
 * Unlocks every perk in the game — the perk customization menu lists the full
 * catalog for equipping (still up to 4 per fort, as the game intends).
 *
 * Perk ownership is the same 6-bit arena bitfield the game uses for equipment
 * ownership: the perk catalog `o3/i1.d` holds one `o3/l1` entry per perk, each
 * assigned a sequential slot in `l1.f` during the data load (o3/q1's final
 * slot-allocation loop). The owned-list UI includes an item when its bitfield
 * count is > 0 (`o3/b.R0` for equipment, the perk menu the same way), and the
 * game writes counts with `c1/a.S(base, 6, slot, value)` (`o3/b.r1`). This
 * patch therefore just marks every catalog entry owned — no effects are
 * force-activated (unequipped perks stay inert; the Fort mod loader is the
 * tool for active-everything), and the 4-slot equip design is untouched.
 *
 * Implementation: a pin at the top of `mojo/GameLoop.nextFrame(J)V` — the same
 * proven pattern as the frozen-credits patch — calls
 * `GameGrants.grantAllPerks(p1)` (extension dex) every frame. The call is
 * null-guarded, idempotent (constant value, so the arena stops changing after
 * the first successful pass), and self-healing; `GameGrants` additionally
 * gates on `q1.g != null` so it can never write before the data loader has
 * assigned perk slots (slot 0 belongs to the first weapon — writing the
 * default 0 there would corrupt weapon ownership).
 *
 * The arena change persists through the game's own save mechanism like any
 * legitimately earned perk, so owned perks survive restarts. (Save isolation
 * is active — every patch in this repo isolates saves — so that means perks
 * persist in the modded save; removing ALL patches returns to the vanilla
 * timeline.) In-memory hook; the vanilla save is never modified.
 */
val allPerksPatch = patch(
    name = "Unlock all perks",
    description = "Instantly marks every perk in the game catalog as owned, even normally unobtainable ones. Creates a copy of your unpatched save which is used while any patches are active. Remove all patches to restore your old save.",
    default = false,
) {
    extendWith("extensions/extension.mpe")
    compatibleWith(COMPATIBILITY_REDCON)

    execute {
        applyInstallGateBypass()
        applySaveIsolation()

        GameLoopNextFrameFingerprint.method.addInstructions(
            0,
            """
                sget-object t0, Lo4;->k0:Lo4;
                if-eqz t0, :crispyGrantPerksSkip
                iget-object t0, t0, Lo4;->e0:Lje;
                if-eqz t0, :crispyGrantPerksSkip
                invoke-static { t0 }, LGameGrants;->grantAllPerks(Lje;)V
                :crispyGrantPerksSkip
            """.trimIndent(),
        )
    }
}

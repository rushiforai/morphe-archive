package app.crispytoken.patches.redcon

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Fingerprints for REDCON (net.hexage.redcon) v2.2.0.
 *
 * NOTE: REDCON is heavily obfuscated (single-letter classes/methods/fields). Because the game is
 * stable and these patches are version-pinned to 2.2.0, the fingerprints target the exact dex
 * names verified against the smali of that build:
 *
 *  - `o3/p1`  : player/campaign state. Its `int` fields are offsets into the global state arena
 *               (`c1/a.s`). Field `d` is the premium/flags word, `e`/`f` are currencies,
 *               `h` is the level, `k`/`m` are bitfields.
 *  - `c1/a`   : state-arena accessor. `s(I)I` reads, `K(II)V` ORs bits in (checksum-safe).
 *  - `q3/b`   : campaign/save manager. `c0` holds the `o3/p1`; `E()I` is the premium-tier getter.
 *  - `o3/m1`  : an item/upgrade definition. `e(Lo3/p1;)Z` is the availability gate.
 *
 * The premium tiers (REDCON 1/2/3, IAP products "tier1"/"tier2"/"tier3") are stored as the low
 * three bits of `o3/p1.d`. Every content gate checks `(arena[d] & requiredMask) == requiredMask`,
 * so OR-ing `0b111` into `d` unlocks all premium content.
 */

/**
 * `o3/m1.e(Lo3/p1;)Z` — item/upgrade availability gate.
 *
 * Smali (verified):
 *  iget v0, p1, Lo3/p1;->h:I      ; level offset
 *  invoke-static {v0}, Lc1/a;->s(I)I
 *  iget p1, p1, Lo3/p1;->d:I      ; premium offset
 *  invoke-static {p1}, Lc1/a;->s(I)I
 *  ... (arena[flags] & required) == required ...
 *
 * Matches the single `e` method of `o3/m1` (the only one returning Z with an `o3/p1` param).
 */
object ItemAvailabilityFingerprint : Fingerprint(
    definingClass = "Lo3/m1;",
    name = "e",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Lo3/p1;"),
    filters = listOf(
        // Reads the level and the premium word through the arena accessor.
        methodCall(definingClass = "Lc1/a;", name = "s"),
        // Reads int fields (o3/p1->h level and o3/p1->d premium) via plain `iget`.
        fieldAccess(opcode = Opcode.IGET, type = "I"),
    ),
)

/**
 * `q3/b.E()I` — premium-tier getter: `32 - numberOfLeadingZeros(arena[c0.d] & 7)`.
 *
 * Called during campaign/scene setup (e.g. the UI builder checks `E() == 0`), so hooking it sets
 * the premium bits before the campaign UI evaluates its lock states.
 *
 * Smali (verified): reads `this.c0` (o3/p1), then `c0.d`, calls `c1/a.s`, masks `& 7`,
 * calls `Integer.numberOfLeadingZeros`, `rsub-int 0x20`.
 */
object PremiumTierFingerprint : Fingerprint(
    definingClass = "Lq3/b;",
    name = "E",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = emptyList(),
    filters = listOf(
        // iget-object of the o3/p1 player-state field declared in this class (c0).
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", type = "Lo3/p1;"),
        methodCall(definingClass = "Lc1/a;", name = "s"),
        methodCall(definingClass = "Ljava/lang/Integer;", name = "numberOfLeadingZeros"),
    ),
)

/**
 * `c1/a.l(MainActivity, PackageManager, PackageInfo)V` — the installer/signature collector.
 *
 * Called exactly once, from `mojo/Toolkit.startDeferred()` (smali line ~935), *before* the
 * anti-tamper gate in the same method reads the fields it writes (~line 1204). It records:
 *  - `c1/a.w` (Z)      : a time-window flag (`now < epoch+3/5 days`, long expired),
 *  - `c1/a.x` (String) : `PackageManager.getInstallerPackageName(...)`,
 *  - `c1/a.y` (String) : hex MD5 of the APK signing certificate (`mojo.Platform.Y`).
 *
 * The gate then (1) silently `Activity.finish()`es unless `c1/a.y` equals HEXAGE's cert MD5
 * `719ed6613f886cd052eb298dac3d80be`, and (2) shows "This app requires installation from Google
 * Play." unless `c1/a.w` is true or the installer starts with `com.android`/`com.google`.
 * These three fields are written ONLY here and read ONLY by that gate, so stubbing this method
 * to force `w = true` and `y = <HEXAGE md5>` neutralizes both checks for re-signed builds.
 *
 * Filter: the unique `PackageManager.getInstallerPackageName` call inside the method.
 */
object InstallerGateFingerprint : Fingerprint(
    definingClass = "Lc1/a;",
    name = "l",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(
        "Lnet/hexage/redcon/MainActivity;",
        "Landroid/content/pm/PackageManager;",
        "Landroid/content/pm/PackageInfo;",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/pm/PackageManager;",
            name = "getInstallerPackageName",
        ),
    ),
)

/**
 * `mojo/GameLoop.nextFrame(J)V` — the mojo engine's per-frame driver.
 *
 * Invoked once per rendered frame; it advances `appStage` (PRE → INPUT → UPDATE → POST) and
 * dispatches the frame's events, which makes it a reliable every-frame injection point.
 *
 * REDCON's campaign state is reachable from here through the game-activity singleton `q3/b.j0`
 * (`q3/b.j0.c0` is the `o3/p1` player state), so a guarded pin injected here can re-write a
 * resource every frame. The guard skips the pin until `j0`/`c0` exist (boot / menus), avoiding
 * an NPE before the campaign state is constructed.
 */
object GameLoopNextFrameFingerprint : Fingerprint(
    definingClass = "Lmojo/GameLoop;",
    name = "nextFrame",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("J"),
)

/**
 * `o3/p1.f(I)I` — derives the player level index from total accumulated experience.
 *
 * Smali (verified): a linear scan of the threshold array `o3/q1.e` (an `int[61]`, one entry per
 * level 0–60). It returns the highest level whose threshold is <= the XP argument, hard-capping at
 * 60 once the XP exceeds every threshold:
 *
 *  iget-object p0, p0, Lo3/p1;->a:Lo3/q1;
 *  iget-object p0, p0, Lo3/q1;->e:[I
 *  ... loop: while (i < e.length && xp >= e[i]) i++ ...
 *  sub-int/2addr v1, v0
 *  return v1
 *
 * This is the single source of truth for "level from XP". It is called by the level-up routine
 * `o3/p1.b(I)Z` and by both HUD widgets (`o3/m.x(I)V` and `q3/g.x(I)V`), which cache the result in
 * their field `A` — the level actually drawn on screen. Stubbing it to `return 60` therefore pins
 * every derived level, including the displayed one, at the maximum. It is the only method named `f`
 * in `o3/p1`, so this fingerprint is unambiguous (no extra filter needed).
 */
object LevelFromXpFingerprint : Fingerprint(
    definingClass = "Lo3/p1;",
    name = "f",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("I"),
)

/**
 * `o3/m1.c(Lo3/p1;)I` — the per-item maximum ownership / purchasable count.
 *
 * Smali (verified): `min((arena[level] - root.requiredLevel) + 1, root.q ^ root.j)`, where `root`
 * is `this.l` and `root.q ^ root.j` decodes the item's data-defined cap. The buy gate (`o3/n.D`)
 * refuses a purchase once `o3/m1.d(p1)` — total owned across the upgrade chain — reaches this
 * value; the item-detail panel (`o3/p`) and the campaign-load grant (`o3/p1.c`) read it too. It is
 * the only method named `c` taking `(Lo3/p1;)` in `o3/m1`, so the fingerprint is unambiguous.
 */
object EquipmentMaxCountFingerprint : Fingerprint(
    definingClass = "Lo3/m1;",
    name = "c",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Lo3/p1;"),
)

/**
 * `o3/q1.readDatum(Lmojo/e0;)V` — the item-definition loader.
 *
 * Smali (verified, defence branch — one `o3/n1` turret):
 *
 *  n1.j = c1/a.F()        ; a random per-item XOR key
 *  n1.i = e0.e() ^ n1.j   ; the decoded "data cap", obfuscated with the key
 *  n1.h = e0.n() ^ n1.j   ; the decoded purchase cost, obfuscated with the key
 *
 * Consumers (the buy gate `o3/q.D`, the detail panel `o3/s`) read the cap back
 * as `n1.i ^ n1.j`, so the random key cancels out and the true data-defined
 * value — 4 for all three turret types — becomes the effective ownership cap:
 * `max = min((level - requiredLevel) + 1, n1.i ^ n1.j)`.
 *
 * Unlike weapons/utilities (`o3/m1`, whose cap is the stubbable method `m1.c`),
 * the defence cap formula is inlined at both consumer sites and `o3/n1` declares
 * no methods at all — so the only place to raise it is here, at the source where
 * the data cap is decoded.
 *
 * `readDatum` is the only method in `o3/q1`; the filter additionally pins the
 * fingerprint to the defence data-cap write (`iput Lo3/n1;->i:I`, unique within
 * the method).
 */
object ItemDataLoaderFingerprint : Fingerprint(
    definingClass = "Lo3/q1;",
    name = "readDatum",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lmojo/e0;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Lo3/n1;",
            name = "i",
            type = "I",
            opcode = Opcode.IPUT,
        ),
    ),
)

/**
 * `o3/z0.readDatum(Lmojo/e0;)V` — the fort-setup data reader.
 *
 * At the very top of the method the game reads TWO strings back-to-back through
 * `mojo/e0.q()` (smali lines 391/393 of the 2.2.0 build): the first result is
 * discarded outright and the second is run through `mojo/Base.NLS`. The first
 * string is the fort's id (`player#raptor_a`, `fort_setup#s1`, …). The fort-mod
 * loader captures it between the two invokes (see `fortModsPatch`), so this
 * fingerprint pins the reader; the filter anchors on the `e0.q()` call.
 */
object FortIdReadFingerprint : Fingerprint(
    definingClass = "Lo3/z0;",
    name = "readDatum",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lmojo/e0;"),
    filters = listOf(
        methodCall(definingClass = "Lmojo/e0;", name = "q"),
    ),
)

/**
 * `m3/b.l()Z` — the game-data loader stage that finishes by storing the whole
 * global object table: `sput-object v4, Lmojo/f;->c:[Lmojo/f;` (smali line 2890
 * of the 2.2.0 build). By that point every fort id has been registered through
 * [FortIdReadFingerprint], making the store the correct one-shot trigger for the
 * mod loader's scan/parse/apply pipeline.
 */
object GameDataStoredFingerprint : Fingerprint(
    definingClass = "Lm3/b;",
    name = "l",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = "Lmojo/f;",
            name = "c",
            type = "[Lmojo/f;",
            opcode = Opcode.SPUT_OBJECT,
        ),
    ),
)

/**
 * `q3/b.O(Lj3/b;I)V` — the campaign manager's saved-fort loader. Its fort loop
 * (header at smali line 4204: `invoke-virtual/range {p1..p1}, Lj3/b;->c()I`
 * preceded by an unconditional `goto`, followed by `move-result v10` +
 * `move v11, v2` + `if-ge`) reads each saved fort keyed by shop id and an 8-bit
 * variant mask. The mod loader replaces that loop with its own implementation,
 * which additionally discards orphaned mod-fort entries and sanitizes
 * out-of-bounds rooms/turrets. The `goto`-predecessor + `move-result` shape is
 * unique to the loop header among the five `j3/b.c()` calls in this class.
 */
object SavedFortLoadFingerprint : Fingerprint(
    definingClass = "Lq3/b;",
    name = "O",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lj3/b;", "I"),
    filters = listOf(
        methodCall(definingClass = "Lj3/b;", name = "c"),
    ),
)

/**
 * The five grid-cap sites: `const/16 vX, 0x20` (32 cells) feeding a
 * `new-array` whose result is stored into the field named in each KDoc below.
 * `fortModsPatch` rewrites every one of them to `0x40` (64 cells), matching the
 * upstream Redcon-modloader engine patches. Each site was verified against the
 * 2.2.0 smali (line numbers in the comments).
 */

/** `o3/s0.<clinit>` — static `s1:[Lo3/v1;` cell array (smali 222–226). */
object GridCapS0StaticFingerprint : Fingerprint(
    definingClass = "Lo3/s0;",
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
)

/** `o3/s0.<init>` — fort constructor's `L:[Lo3/v1;` cell array (smali 258–262). */
object GridCapS0CtorFingerprint : Fingerprint(
    definingClass = "Lo3/s0;",
    name = "<init>",
    returnType = "V",
    parameters = emptyList(),
)

/** `o3/u0.<init>` — FortHelper constructor's `y:[Lo3/v1;` cell array (smali 34–38). */
object GridCapU0CtorFingerprint : Fingerprint(
    definingClass = "Lo3/u0;",
    name = "<init>",
    returnType = "V",
    parameters = emptyList(),
)

/** `n3/a.<clinit>` — static `n:[I` cell array (smali 36–40). */
object GridCapN3AStaticFingerprint : Fingerprint(
    definingClass = "Ln3/a;",
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
)

/** `n3/q.t(Lo3/s0;)V` — static `n3/c;->q:[Lo3/v1;` cell array (smali 3102–3106). */
object GridCapN3CQFingerprint : Fingerprint(
    definingClass = "Ln3/q;",
    name = "t",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lo3/s0;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Ln3/c;",
            name = "q",
            type = "[Lo3/v1;",
            opcode = Opcode.SPUT_OBJECT,
        ),
    ),
)

/** `mojo/Platform.g0(I)[B` — the save-slot reader; filename = `String.valueOf(I)`. */
object PlatformSaveReadFingerprint : Fingerprint(
    definingClass = "Lmojo/Platform;",
    name = "g0",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "[B",
    parameters = listOf("I"),
)

/** `m3/b.q()V` — the single save-writer chokepoint (slot hardcoded to 1). */
object GameSaveWriterFingerprint : Fingerprint(
    definingClass = "Lm3/b;",
    name = "q",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
)

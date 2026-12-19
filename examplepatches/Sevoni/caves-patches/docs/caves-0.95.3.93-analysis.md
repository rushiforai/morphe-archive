# Caves (Roguelike) 0.95.3.93 — patch analysis

Target: `thirty.six.dev.underworld`, versionName `0.95.3.93`, versionCode `52565`, a **single
self-contained APK** (not a Play split set). minSdk 23, targetSdk 36.

The game has no native engine: `lib/` only holds AppLovin's crash reporter. Everything is
Java/Kotlin — `classes8.dex` (11.7 MB, 10 233 classes) is the game, `classes.dex`…`classes7.dex`
are the ad SDKs and libraries. Game classes are renamed to one letter (`a`, `c0`, `R0`, `Y`) but
the **package tree survived obfuscation**, which is what makes these patches possible.

The save is an AES-encrypted `SharedPreferences` wrapper (`cavengine.util.preferences.b`: hashed
keys, encrypted values), so state is patched in code, never by writing prefs.

---

## What each patch edits

### Remove ads

Appodeal mediation. The game drives it from `GameActivity`:

| format | call site |
|---|---|
| banner | `H0(boolean)` / `K0()` → `Appodeal.show(this, 8)` |
| interstitial | `GameActivity$d.run()` → `Appodeal.isLoaded(3)`, `Appodeal.show(activity, 3)` |
| init | `r0()` → `Appodeal.initialize(this, "b066caf4dfdb…", 11, cb)` |

`com.appodeal.ads.Appodeal.show(Landroid/app/Activity;I)Z` (classes3.dex) is the single callee
every visible ad funnels through. The patch prepends `const/4 v0, 0x0; return v0`.

Only *showing* is blocked: the SDK still initialises exactly as the stock build does.

### Unlock all characters (v2 — the first attempt did nothing)

`game.units.D` is the armor catalogue: 47 types and `private boolean[] a` with the unlock flag
per id. It has **two** boolean readers and forcing one is not enough:

| reader | expression | where |
|---|---|---|
| `Y(int id)` | `this.a[id]` | first gate of the armor screen's selection handler (`game.hud.W.y4`) |
| `Z(int slot)` | `this.a[this.i[slot]]` | second gate a few lines later (`W.y4`, `W.C4`), and the one that decides whether a click is accepted |

The v1 patch forced only `Y`. The handler then got past its first gate, hit `Z`, answered `false`
and behaved exactly like a locked entry — which is what the device test showed. Both are patched
now. Writer: `D.e0(int)`.

### Unlock all crafting recipes

`game.items.I1` is one recipe; `public boolean r()` returns `private boolean b` ("known").
The crafting station (`game.hud.C0429m`) lists a recipe only `if (i1.r())` and refuses to select it
otherwise. The subclass `J1` overrides `r()` but every branch ends in `super.r()`, so patching the
base class covers both.

Note: "unlocked" was probably never the visible problem here — see *Infinite resources*.

### Free purchases (gold and emeralds) (v2 — the balance stayed at 0)

`game.units.R0` packs both currencies into one `long x`:

| | set | read | add | spend |
|---|---|---|---|---|
| gold | `f1(int)` | `W()` | `c(int)` | `P0(int)` |
| emeralds | `e1(int)` | `V()` | `b(int)` | `O0(int)` |

- `O0(int)` / `P0(int)` are replaced with `return-void` — the only two places a balance goes
  down. All 16 call sites are shop UIs.
- `W()` / `V()` return the real balance **+1000**. v1 seeded the constructor instead, and `J0(long)`
  immediately overwrote it from the save, so an existing save kept its zero. Shifting the getter
  is what actually puts 1000 on screen, and it keeps the packed `long`, the cached int and the
  getter consistent — writing the fields directly would be zeroed by `W()`'s own consistency check.

### Infinite resources

Two edits, because the game answers "do I have enough" in two places:

- `units.Q0.m(type, subtype)` — the Shelter storage lookup (`Q0.a` is the stack list,
  `n()` sums it). `+1000` on its single unlabelled `return`, so every "do I have it" answer is
  true and the storage reads as stocked. `m()` and not `n()`: `n()`'s returns are branch targets,
  and code inserted in front of a labelled instruction is skipped (see *Failure catalogue*).
- `items.e1.c()` — one recipe ingredient's required count, forced to 0. The requirement and the
  consumption are the same number, so this also makes crafting consume nothing.

### Unlimited shop stock

`game.hud.c0$b` is one vendor stock row: `int e` bought, `int f` in stock,
`public boolean a() { return this.e < this.f; }` → `true`.

### Unlock all shop items

Both shelter shops are `game.hud.c0` — page 0 is Оружейная, pages 1..n the Торговый автомат.
Each page is built by walking a catalogue and keeping only entries the player has discovered:

```java
page 0   if (w.P(i)) ...            // weapon list
         z = w.O(4) || w.O(5)       // extra consumables
         zO = w.O(6)
         if (w.I(i)) ...            // resource rows
page 1+  if (w.K(3)) if (w.K(i)) if (w.M(i)) ...
```

A rejected entry is **not** greyed out: the slot stays `null`, and `c0.A4()` draws the padlock
with `l.q.gE` = "Найди чертёж для разблокировки предмета" — exactly what the screenshots show
(`Закрыто` rows with a lock icon, "2 из 3" / "2 из 9" pages).

Five readers are forced to `true`:

| method | reads | used for |
|---|---|---|
| `w.P(int)` | `f1672K0[i]` | weapon rows, page 0 |
| `w.O(int)` | recipe list `A1`, `I1.r()` | extra consumables on page 0 |
| `w.I(int)` | `L0[i]` | resource rows |
| `w.K(int)` | `N0[i]` | vending machine rows |
| `w.M(int)` | `M0[i]` | vending machine extras |

The writers (`w.e0`, `w.a0`, `w.b0`, …) keep working; they just stop gating. Side effect: the same
flags feed dungeon loot and map variety, so the game behaves as if the whole catalogue were known.

---

## Failure catalogue (this app)

| mistake | symptom | fix |
|---|---|---|
| Patched only `D.Y(int)`, not `D.Z(int)` | armor screen behaved as fully locked on device | both readers forced |
| Seeded the wallet in the constructor | balance stayed 0 on an existing save | seed via the getters instead |
| Inserted an instruction in front of a **labelled** `return` | the insert is skipped by every jump to the label, so the patch applied and changed nothing | assert the return has no label; otherwise target a different method |
| `if-ge a, b, :l` read as "<=" | branch was inverted, top-up unreachable | `if-ge` is `a >= b` |
| Trusted jadx names as dex descriptors | `C0460e1` is really `items/e1` (case-insensitive rename) | always confirm the descriptor in smali |

---

## Verification

**static** — every target read out of the decompiled dex and confirmed against smali: signature,
`.locals`, label positions, and the call sites listed above. Fingerprints are class + name +
parameters + return type and must match exactly once.

**packaging** — `patches-1.0.0.mpp` built with `:patches:buildAndroid`, applied by Morphe desktop
CLI **2.7.0** to `base.apk`:

```
INFO: Applying 7 patches...
INFO: Applied: Free purchases / Infinite resources / Remove ads / Unlock all characters / Unlock all crafting recipes / Unlock all shop items / Unlimited shop stock
INFO: Changed 8 of 61285 classes to mutable
```

The eight modified classes are re-emitted into `classes9.dex` and read back changed:

```java
Appodeal.show(Activity,int) -> return false;
D.Y(int)      -> return true;            D.Z(int)    -> return true;
I1.r()        -> return true;            e1.c()      -> return 0;
Q0.m(a,b)     -> n(a, b, y()) + 1000;    c0$b.a()    -> return true;
R0.O0(int)    -> {}                      R0.P0(int)  -> {};
R0.W()        -> ((i + 1527) / 7) + 1000;  R0.V() -> ((i + 1279) / 3) + 1000;
w.O/P/I/K/M(int) -> return true;
```

Manifest unchanged, zip CRCs OK, signed with APK Signature Scheme **v2** (no v1, so Android 7.0+).

**runtime** — two device passes.

Pass 1 (v1 build): ads gone, money not deducted, armor still locked, shops unchanged, balance not
raised. That pass is what produced the fixes above — `Z(int)`, the getter floor, the labelled
return and the inverted `if-ge` all came out of it.

Pass 2 (v2 build, screenshots): armor unlocked, recipes craftable, storage reads full, balance
1080/1045 from a save of 80/45. The only remaining symptom was the lock icons in the two shops,
which is what *Unlock all shop items* addresses. That patch has **not** been on a device yet.

---

## Resilience

Fingerprints are name-based on purpose: these methods are one-line getters and hold no strings to
anchor on. A game update that renames `units.D`, `items.I1`, `items.e1`, `units.Q0`, `units.R0` or
`hud.c0$b` makes the patch **fail loudly** at locate time. To re-anchor: decompile the new build's
`classes8.dex`, find the same behaviour, update `shared/Fingerprints.kt` and
`Constants.COMPATIBILITY_CAVES`.

`Appodeal.show` lives in a third-party SDK — it disappears if Appodeal is upgraded or the game
stops using Appodeal.

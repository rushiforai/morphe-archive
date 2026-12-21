# AGENTS.md

Instructions for AI agents (and humans in a hurry) working in **this** repository.

This repo is a set of [Morphe](https://morphe.software) patches for one Android game,
**Caves (Roguelike)** (`thirty.six.dev.underworld`). Read this file first; the per-version
reverse-engineering notes are in [`docs/`](docs/).

---

## 1. The one thing that matters most

> **A patch that applies is not a patch that works.**

Two releases of this repo shipped behaviour that looked patched and changed nothing on the device:

- the armor patch forced one of the two unlock readers, so the screen still behaved as locked;
- the wallet patch seeded the constructor, which the save loader overwrote a moment later.

Neither was visible in the build log, the bundle, or the dex readback. Only the device was.

Label what you actually verified, using exactly these words:

| label | means |
|---|---|
| **static** | the source compiles, every fingerprint resolves once, the target method reads as expected in the decompiled dex |
| **packaging** | the real patcher applied the bundle to the APK; the classes read back changed out of `classes9.dex` |
| **runtime** | observed on a device: A/B with markers, screenshots, or save state |

"Verified" alone is banned. Use "verified statically", "verified through the real patcher",
"verified on device (screenshots of the armor screen showing 47/47)".

**A failed attempt is a finding, not a setback.** If a patch applied and the symptom did not
change, the target is wrong — prove the patch applied (read the class back), then re-aim. Do not
"fix" a patch that was never the problem.

---

## 2. Layout

| path | what |
|---|---|
| `patches/src/main/kotlin/app/caves/patches/shared/Constants.kt` | compatibility + tested app version |
| `patches/src/main/kotlin/app/caves/patches/shared/Fingerprints.kt` | every fingerprint, with the reasoning for its target |
| `patches/src/main/kotlin/app/caves/patches/{ads,unlock,cheat}/` | one file per patch |
| `patches/src/main/kotlin/app/caves/patches/util/Bytecode.kt` | the three edit shapes used here, with the traps documented |
| `docs/caves-<version>-analysis.md` | which class owns what, which method was patched and why |
| `patches-list.json`, `README.md`, `PATCHES.md` | **generated** — never hand-edit the patch table |

There is no extension module and no Android SDK dependency: every patch is a pure dex edit.

---

## 3. The target app

- **Single self-contained APK**, not a Play split set. `lib/` holds only AppLovin's crash reporter —
  there is no native game code, so **everything is a dex patch** in `classes8.dex`.
- Game classes are renamed to one letter (`a`, `c0`, `R0`, `Y`) but the **package tree survived**.
  Fingerprints therefore rely on package + obfuscated name, which is stable within a version and
  breaks loudly across a rename.
- The save is an AES-encrypted `SharedPreferences` wrapper (`cavengine.util.preferences.b`:
  hashed keys, encrypted values) with structured JSON/string blobs inside. **Never** patch state by
  writing prefs — patch the code that reads it.

### jadx renames are not dex names

jadx prefixes a synthetic `C` when two classes collide on a case-insensitive file system. The dex
descriptor is the short one:

| jadx shows | dex descriptor |
|---|---|
| `C0460e1` | `game/items/e1` |
| `C0429m` | `game/hud/m` (check before use) |

Always confirm a descriptor against `smali_classes8/...` before writing a fingerprint.

---

## 4. What each patch targets

| patch | target | gate it closes |
|---|---|---|
| Remove ads | `com.appodeal.ads.Appodeal.show(Activity,I)Z` | the single callee banner + interstitial call sites funnel into |
| Unlock all characters | `game.units.D.Y(I)Z` **and** `Z(I)Z` | two readers of `private boolean[] a`; forcing one is not enough |
| Unlock all crafting recipes | `game.items.I1.r()Z` | "this recipe is known"; subclass `J1` delegates to it |
| Unlock all shop items | `game.w.O/P/I/K/M(I)Z` | the five discovery flags both shelter shops filter their catalogues with |
| Unlimited shop stock | `game.hud.c0$b.a()Z` | `e < f`, the per-row stock check |
| Infinite resources | `game.units.Q0.m(II)I`, `game.items.e1.c()I` | storage count, and a recipe ingredient's required amount |
| Free purchases | `game.units.R0.W()/V()`, `O0(I)V`, `P0(I)V` | the gold/emerald getters, and the only two spend paths |

Writers (`D.e0`, `I1.v`, `w.e0`, …) are left working. They stop gating, which is the point.

---

## 5. Hard rules

1. **Assert before you write.** Anything offset-like must assert its expected bytes and fail with
   the observed ones. A stale target must throw, never rewrite an unrelated instruction.
2. **Exactly-once fingerprints.** `0` means the target drifted, `>1` means the fingerprint is not
   specific enough. Both are bugs, not warnings.
3. **Patch the writer or the single reader, never a list of call sites.** The armor patch failed
   because the screen had *two* gates; enumerate readers before choosing.
4. **Check the class hierarchy.** A base-class patch is useless if the game instantiates a subclass
   that overrides the method (`J1 extends I1`). Confirm what is actually constructed.
5. **Prepending a `return` is safe. Inserting in front of a *labelled* instruction is not.** A label
   stays attached to its instruction, so code inserted before `:cond_0 return v0` is skipped by
   every jump to `:cond_0`. `Bytecode.addToEveryIntReturn` asserts the return has no label.
6. **`if-ge a, b, :l` branches when `a >= b`.** Reading it as `<=` silently inverts the logic.
7. **Never write the wallet fields directly.** `W()`/`V()` cross-check the packed `long` against the
   cached int and zero the balance on a mismatch. Go through `f1`/`e1`.
8. **Build order is load-bearing**: `:patches:generatePatchesList` **before**
   `:patches:buildAndroid`. Reversed, the bundle comes out without its dex entries.
9. **`gradlew` must be mode 100755 in the git index.** Committing from Windows stores 100644 and
   CI fails with `spawn ./gradlew EACCES`; fix with `git update-index --chmod=+x gradlew`.
10. **No `versions = [...]` inside the matcher.** Compatibility is package-name based; the
    `AppTarget` list records what was tested, the locators decide whether a build can be patched.

---

## 6. Build, apply, read back

```bash
./gradlew :patches:generatePatchesList :patches:buildAndroid --console=plain
# -> patches/build/libs/patches-<version>.mpp

java -jar morphe-desktop-2.7.0-all.jar patch base.apk --patches=patches-<version>.mpp -o patched.apk
```

Morphe desktop CLI **2.7.0** is the version this bundle is built against. The older 1.18.1 pin used
by other repos in this workspace cannot load it (`NoClassDefFoundError: PatchDefinition`).

Reading the patch back is the only packaging evidence that exists. The modified classes are emitted
into a **new** `classes9.dex` and stripped from the originals, so check that dex — and note that on a
case-insensitive file system `R0`/`r0`, `D`/`d`, `I1`/`i1` collide when baksmali'd, which makes
apktool output unreliable for this check. Use jadx on the extracted `classes9.dex`.

---

## 7. Re-anchoring for a new app version

A new game build is the normal case, not an incident. The patches are pinned to
`0.95.3.93`; on anything else a fingerprint fails loudly rather than mis-patching.

1. Decompile the new `classes8.dex` (`jadx`, or `apktool d` for smali).
2. Re-locate each target by behaviour, not by name — the names are obfuscated and rotate.
   Start from the UI string or the data structure, then work back to the method:
   - armor: `boolean[]` of 47 + two readers (`Y`, `Z`);
   - recipes: `boolean b` + `r()`, and the ingredient class with `c()`/`d()`/`e()`;
   - shops: the five `game.w` predicates filtering `f1672K0`/`L0`/`N0`/`M0`;
   - wallet: the class packing two numbers into a `long` with offset encoding;
   - storage: the class summing stacks, returning 0 when empty.
3. Update `shared/Fingerprints.kt` **and** `Constants.COMPATIBILITY_CAVES.targets` together.
4. Run the build, apply with the CLI, read the classes back.
5. Commit with `fix:` so the release workflow publishes a new bundle.

---

## 8. Signing

Two independent keys; do not confuse them.

| key | signs | where it lives | if lost |
|---|---|---|---|
| `morphe-signing.key` | the **patch bundle** release | repository secret `MORPHE_SIGNING_KEY`; public half is `morphe-signing.pub` in the repo | Manager asks users once to confirm the new key |
| APK signing keystore | the **patched APK** published by the author | **not in this repo** — kept locally, backed up | every user must reinstall and loses their save |

The APK keystore and its password are deliberately absent from this repository: whoever holds them
can publish an "update" that installs over the existing mod. For the same reason, never commit
`*.mpp`, `*.apk`, or a keystore.

Users who patch through Morphe Manager sign with their **own** manager-generated key; their builds
and the published APK are not interchangeable and switching between them needs one reinstall.

---

## 9. Before you commit

- [ ] every changed fingerprint resolves to exactly one method
- [ ] `docs/` updated with what was patched and what was only verified statically
- [ ] `:patches:generatePatchesList` then `:patches:buildAndroid` both green
- [ ] the bundle applied to the real APK and the modified classes read back
- [ ] generated files (`README.md`, `PATCHES.md`, `patches-list.json`) regenerated, not hand-edited
- [ ] conventional commit message (`feat:` / `fix:` / `chore:`); `chore:` does not cut a release
- [ ] no build output, no keystore, no `.mpp` in the commit

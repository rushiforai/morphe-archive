# Binding audits

Historical inputs for `tools/bindings/BindingAudit.java`, kept so a later port does not have to
rediscover the same obfuscated members. Nothing in this directory is compiled or shipped: the audit
tool parses the `val` declarations that build a `Gboard…Target(…)` out of a file and resolves each one
against an APK, and `tools/bindings/MethodDump.java` prints the members those declarations came from.

## Apply evidence

`morphe-cli` reports success for a patch it never ran. If the APK in front of it is not in the
patch's declared targets, the run prints

```
INFO: Skipping "English QWERTY Flick Case": incompatible with com.google.android.inputmethod.latin 18.8.0.1022711984-arm64-v8a
INFO: Applying 0 patches...
INFO: Saved to …/out.apk
```

and **exits 0**, with a rebuilt APK at the output path. A port whose release gate was never added
therefore looks exactly like a port that applied: same exit status, same output file. Checking the
output APK's existence, or running `morphe-cli … && echo verified`, proves nothing.

Only this line shows the patch executed:

```
INFO: Applied: <patch name>
```

So an apply is checked, never assumed:

```bash
JAVA="/c/Program Files/Eclipse Adoptium/jdk-25.0.4.101-hotspot/bin/java" \
    ./tools/apply-patch.sh <input.apk> <output.apk> "English QWERTY Flick Case"
```

`tools/apply-patch.sh` runs morphe-cli, keeps the log next to the output, and fails unless
`INFO: Applied:` names every patch it was handed — through `tools/check-apply-evidence.sh`, which
names the reason when it does not (incompatible, failed, or never ran). Matching is exact on purpose:
`Swipe Down` must not be satisfied by `Applied: Swipe Down to Dismiss Keyboard`, and several patch
names in this bundle are prefixes of others.

A patch can also apply and still not finish the run: an unrelated patch failing afterwards aborts
it, and the output APK is then incomplete. `apply-patch.sh` reports that case separately — "applied"
for the named patches, then a non-zero exit for the run. `EXTRA_MORPHE_ARGS=--continue-on-error`
lets a run survive such a failure when only the applied patch is being inspected, but the exit status
still has to be read.

## `frosted-and-flag-store-18.8.0.kt`

The thirteen targets Frosted Glass and the shared flag family need on
**18.8.0.1022711984-arm64-v8a**, sha256
`d1406caa270011aaea2a58bf828a3ffd94a58927a53688dc7bcd26e537c4d34b`.

Ten of them are the values used by `GboardFrostedGlassTargets.kt`. The three `flag*` entries are recorded
here because no 18.8 bindings projection exists yet: the flag composer reasons about the store by
shape, and its 18.8 contract lives in `GboardFlagFamilyComposer.kt`.

### How the values were derived

1. Ran the audit with the committed 18.6.3 values against the 18.8 APK: **0 of 12 resolved**. The
   classes still exist but nothing on them matches — `Lpbk;` is a `Runnable` on 18.8 and `Lodo;` is a
   function wrapper — so every member was re-located by shape instead of by name.
2. Method shapes, with `DexQuery <apk> sig V '<params>'` and `DexQuery <apk> paramsig '<params>'`:
   - `onConfigureWindow(Window;ZZ)V`, `onWindowShown()V` and `onWindowHidden()V` all sit on the one
     `InputMethodService` subclass → `Lafae;`.
   - `(I I Lj$/util/OptionalInt; Lj$/util/OptionalInt; Z)V` had a single hit → `Lajle;-><init>`.
   - `(Window;Lajle;)V` had a single hit → `Lajlf;->g`.
   - the five model fields were read straight off `Lajle;`: `a:I`, `b:I`, `c:OptionalInt`,
     `d:OptionalInt`, `e:Z`, the same names, types and order as the 18.6.3 projection, all
     `public final` (`0x11`) and none static.
3. Flag store: indexed the APK (`DexQuery <apk> index`) for the class carrying the flag triangle —
   `String` name, `Object` value behind a holder, `[Object` keys, `[Z` defaults, `Map` parameters —
   which is `Ladfs;`, whose `f` field has type `Ladgf;`. A `MethodDump` run on `Ladfs;->g()Ljava/lang/Object;`
   confirmed the shape the composer's predicate requires: `iget-object v0, v2, Ladfs;->f:Ladgf;`, then
   `iget-object v2, v0, Ladgf;->a:Object`, then `return-object v2` — the holder lands in `v0` (register 0
   = `FLAG_NAME_SCRATCH_REGISTER`), the result in `p0` (register 1 = `RECEIVER_SCRATCH_REGISTER`). Those
   three names are exactly the `18.8.0` row of `GBOARD_FLAG_STOCK_CONTRACTS`.
4. Re-ran the audit against the file in this directory: **13 of 13 resolved** (6 methods, 7 fields).

### Re-checking

```bash
JAVA="/c/Program Files/Eclipse Adoptium/jdk-25.0.4.101-hotspot/bin/java"
"$JAVA" -cp libs/morphe-cli.jar tools/bindings/BindingAudit.java \
    tools/bindings/audits/frosted-and-flag-store-18.8.0.kt \
    "dist/com.google.android.inputmethod.latin_18.8.0.1022711984-arm64-v8a-176124766_minAPI26(arm64-v8a)(nodpi)_apkmirror.com.apk"
```

Expect `resolved: 13` and `unresolved: 0`. The APK itself is not in the repo, so match it by version
and, when you have the same download, by the sha256 above.

### Looking at a shape

Everything above can be re-derived with the two tools in `tools/bindings/`, without a scratch script.
`MethodDump` lists a class's fields and methods with their descriptors and access flags, or one
method's instructions and register count:

```bash
# The audited flag getter: registers=3, holder into v0, value into v2, a single return-object.
"$JAVA" -cp libs/morphe-cli.jar tools/bindings/MethodDump.java <apk> 'Ladfs;' g

# The navigation model: five fields, all access=0x11 (public final, non-static), plus the constructor
# and the (Window, model) applier that takes it.
"$JAVA" -cp libs/morphe-cli.jar tools/bindings/MethodDump.java <apk> 'Lajle;'
"$JAVA" -cp libs/morphe-cli.jar tools/bindings/MethodDump.java <apk> 'Lajlf;'
```

Dropping the method name is how a member is found again after a rename: list the class, compare
parameter descriptors and register counts, then dump the candidate.

### Status and limits

- **Frosted Glass** was not only resolved: it was applied to this APK for real, and the patch's own
  assertions held — `onConfigureWindow` expanded from 11 to 17 registers, exactly one
  `Window.setLayout` survived, all five model fields are final and non-static, and the nav-bar
  entry/exit and lifecycle delegates landed. Nothing has run on a device, so blur and nav-bar styling
  are still unverified, which is why 18.8 is offered as an experimental target only.
- **Flag store** is resolved and shape-checked only. It was exercised once through a temporary 18.8
  projection that is not in the tree.
- If a later 18.8 build changes these shapes the audit fails loudly: re-derive rather than guess.

## `pointer-owner-18.8.0.kt`

The seven members the pointer-owner family rewrites on **18.8.0.1022711984-arm64-v8a** (the same
APK, and the same sha256, as the section above). They are the `18.8` row of
`GboardPointerTargets.kt`.

### How the values were derived

1. The 18.6.3 owner, `Lqck;->B(SoftKeyView;FFJI)V`, has no counterpart by name: `Lqck;` is not in the
   18.8 APK at all. The owner was found by shape instead — `(SoftKeyView;FFJI)V` has a single hit,
   `Lagyw;->D`, with `access=0x10` (final) and 21 registers, the register contract
   `GboardPointerOwnerRegisterContract` states for stock.
2. `MethodDump <apk> 'Lagyw;' D` shows the finish → pre-reset adjacency the stock gate requires:
   instruction 6 is `t(JI)V`, instruction 7 is `ad()V`, each appearing exactly once, with one
   `return-void` in the method.
3. The four anchors follow from their uses:
   - `t(JI)V`, `access=0x11`, 18 registers, exactly one `invoke-interface/range {v0 .. v13}` to
     `Lagyx;->f` → finish.
   - `u(J)V`, `access=0x11`, 4 registers, with the same iget / if-eqz / `a(J)V` / `Z()` / const /
     iput / iput / return sequence the 18.6.3 cancel has → cancel.
   - `E()V`, `access=0x11`, 3 registers, calls `u(0L)` then `ad()` then returns → reset.
   - `ad()V`, `access=0x12` (private final), 8 registers → pre-reset.
4. The dispatcher the finish calls is `Lagyx;` (`flags=0x601`, an interface), and the update-target
   method is `Lagyw;->H(MotionEvent;I)V` with 11 registers. `Lagyw;` also declares an `H` *field*, so
   the two are told apart by the method descriptor, not by the name alone.
5. Re-ran the audit against the file in this directory: **7 of 7 resolved**.

### Re-checking

```bash
JAVA="/c/Program Files/Eclipse Adoptium/jdk-25.0.4.101-hotspot/bin/java"
"$JAVA" -cp libs/morphe-cli.jar tools/bindings/BindingAudit.java \
    tools/bindings/audits/pointer-owner-18.8.0.kt \
    "<the 18.8 APK>"
```

Expect `resolved: 7` and `unresolved: 0`.

### Status and limits

- **Resolved and applied** through Swipe Left to Delete, the one pointer feature whose public patch
  is a single unit; see that patch's commit for the run.
- The other pointer features still resolve 18.6.3 descriptors for their own units, so this table is
  what they will use when their units are ported — it does not admit them on its own.

## `symbol-footer-18.8.0.kt`

The two members the Emojis, stickers & GIFs tab-order port needs on
**18.8.0.1022711984-arm64-v8a**, sha256
`d1406caa270011aaea2a58bf828a3ffd94a58927a53688dc7bcd26e537c4d34b`. They are the `18.8.0` row of
`GboardSymbolFooterTargets.kt`.

### How the values were derived

1. Not by name, and not from the 18.6.3 descriptor: `Lgva;->a(EditorInfo;Z)Lwhe;` is not in the 18.8
   APK. The method was found from the structure the patch asserts, scanned over every class:
   - exactly one `RETURN_OBJECT`, and it is the tail of `collect` -> `move-result-object` ->
     `check-cast` -> `return-object` in one register;
   - exactly two `Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;` calls;
   - exactly one `invoke-direct` to an `<init>` whose first parameter is the method's own class - the
     receiver wrapper the method constructs with `(self, EditorInfo, boolean)`.

   Two methods matched that predicate. The `(EditorInfo;Z)` prototype picks out
   `Lnxt;->a(Landroid/view/inputmethod/EditorInfo;Z)Lauaz;`, with 14 registers - the same stock
   register count as 18.6.3 - and `return-object v11`, the register the delegate edits.
2. `MethodDump` on it shows the same body with every reference renamed: `iget-object v0, v11,
   Lnxt;->c:Landroid/content/Context;`, the corpus list cast to `Lauaz;` after the second collect, and
   `new-instance v1  Lnxp;` / `invoke-direct {v1, v11, v12, v13}  Lnxp;-><init>(Lnxt;EditorInfo;Z)V`
   before the final `map`.
3. The stock body's structural fingerprint is
   `1489b9465696f3e789c5628ec24a93fd113b7ab177f77ac7b947f497d95fd445`, the `stock` entry of
   `GBOARD_EXPRESSION_CORPUS_FINGERPRINTS_18_8`. It was computed with the algorithm in
   `GboardStructuralFingerprint.kt`; the same tool reproduces the committed 18.6.3 `composed`
   fingerprint `4f9029e9b07e...` from a patched 18.6.3 APK, which is what makes the 18.8 value
   trustworthy rather than a guess.
4. Re-ran the audit against the file in this directory: **2 of 2 resolved**.

### Re-checking

```bash
JAVA="/c/Program Files/Eclipse Adoptium/jdk-25.0.4.101-hotspot/bin/java"
"$JAVA" -cp libs/morphe-cli.jar tools/bindings/BindingAudit.java     tools/bindings/audits/symbol-footer-18.8.0.kt     "<the 18.8 APK>"
```

Expect `resolved: 2` and `unresolved: 0`. `MethodDump <apk> 'Lnxt;' a` reprints the body the
fingerprint covers.

### Status and limits

- **Resolved and applied** through the public Emojis, stickers & GIFs Tab Order patch; see that
  commit for the run.
- Custom Symbols is not offered on 18.8, so only the `stock` and `tabOnly` states exist for this
  release; the classifier has no `customOnly` or `composed` fingerprint to match there and fails
  loudly instead of guessing.
- The footer reorder itself has not been checked on a device: the claim is that the patch applies
  and its own gates hold, not that the tab order looks right.

## `settings-homepage-18.8.0.kt`

The one member the settings homepage override hooks on **18.8.0.1022711984-arm64-v8a** (same
APK and sha256 as the sections above). It is the `18.8.0` row of `GboardSettingsHomepageTargets.kt`.

### How the value was derived

`SettingsActivity` is a manifest class, so it keeps its name across releases and the 18.6.3
descriptor resolves unchanged. Running `BindingAudit` over the 18.8 APK resolves the method itself,
and `MethodDump <apk> 'Lcom/google/android/apps/inputmethod/latin/preference/SettingsActivity;'
onCreate` shows the same body the patch's stock gate asserts:

- seven registers, the receiver at v5;
- `invoke-virtual {v5} ...->getIntent()Landroid/content/Intent;` as instruction 0;
- exactly one `invoke-super {v5, v6} ...->onCreate(Landroid/os/Bundle;)V`;
- exactly one `return-void`, and it is the last instruction.

The one difference is the declaration: 18.6.3 compiles it `protected final` (`0x14`) and 18.8.0
compiles it `public final` (`0x11`). `BindingAudit` does not compare access flags, so the patch's own
gate is what pins it: `SettingsHomepageTargets` carries the expected flags per release and selects
the table whose flags the APK actually declares.

### Re-checking

```bash
JAVA="/c/Program Files/Eclipse Adoptium/jdk-25.0.4.101-hotspot/bin/java"
"$JAVA" -cp libs/morphe-cli.jar tools/bindings/BindingAudit.java     tools/bindings/audits/settings-homepage-18.8.0.kt     "<the 18.8 APK>"
"$JAVA" -cp libs/morphe-cli.jar tools/bindings/MethodDump.java "<the 18.8 APK>"     'Lcom/google/android/apps/inputmethod/latin/preference/SettingsActivity;' onCreate | head -3
```

Expect `resolved: 1`, `unresolved: 0`, and `registers=7 access=0x11` on the dump.

### Status and limits

- **Resolved and applied** through the public Settings Homepage Override patch; see that commit for
  the run.
- Nothing was run on a device, so switching between the new and legacy settings pages is unverified.

## `long-press-gesture-18.8.0.kt`

The gesture dispatch boundary and the input-event entry the Long-Press Editing Shortcuts port needs
on **18.8.0.1022711984-arm64-v8a** (same APK and sha256 as the sections above). The first three
are the `18.8.0` row of `GboardGestureTargets.kt`; the input-event method is the row that patch
already carried.

### How the values were derived

1. 18.6.3's boundary is `Lqch;->f(...)V`, a three-instruction forward that reads its own stock
   delegate (`Lqch;->n:Lqcf;`) and calls `Lqcf;->h(...)`. On 18.8.0 that shape is gone from the old
   names: `Lqch;` does not exist, and the dispatcher became an interface — `Lagyx;` (`0x601`) with
   `f(Lagyw;Lagkl;Lagmb;SoftKeyDef;JZZIZJI)V`, which the view holds in `Lagyw;->s:Lagyx;`.
2. The boundary moved to the interface's sole implementor: `Lagyn;` is the only class listing
   `Lagyx;` in its interfaces, and its `f` is still exactly three instructions (14 registers):
   `iget-object v0, v0, Lagyn;->n:Lagyl;`, `invoke-interface/range {v0 .. v13}, Lagyl;->h(...)`,
   `return-void`. The stock dispatch is the `Lagyl;` interface's `h` with the same prototype.
3. The prototype renamed its first three parameters (`Lqck;` -> `Lagyw;`, `Lpuc;` -> `Lagkl;`,
   `Lpva;` -> `Lagmb;`) but still costs thirteen parameter words, so the composer's register layout
   and helper bodies carry over unchanged.
4. `Lafae;->ay(Ladan;)Z` is the input-event dispatcher, 28 registers - receiver at v26, event at v27 -
   which is what the input-event patch's register layout derives from its one-parameter prototype.
5. Re-ran the audit against the file in this directory: **4 of 4 resolved**.

### Re-checking

```bash
JAVA="/c/Program Files/Eclipse Adoptium/jdk-25.0.4.101-hotspot/bin/java"
"$JAVA" -cp libs/morphe-cli.jar tools/bindings/BindingAudit.java     tools/bindings/audits/long-press-gesture-18.8.0.kt     "<the 18.8 APK>"
"$JAVA" -cp libs/morphe-cli.jar tools/bindings/MethodDump.java "<the 18.8 APK>" 'Lagyn;' f
"$JAVA" -cp libs/morphe-cli.jar tools/bindings/MethodDump.java "<the 18.8 APK>" 'Lafae;' ay | head -2
```

Expect `resolved: 4`, `unresolved: 0`, the three-instruction forward on `Lagyn;->f`, and
`registers=28` on `Lafae;->ay`.

### Status and limits

- **Resolved and applied** through the public Long-Press Editing Shortcuts patch, together with its
  soft-key, pointer and input-event units; see that commit for the run.
- Top Row Swipe and the Zhuyin toggle share this composer and now read the same table, but their
  other units have no 18.8 bindings yet, so their public patches stay 18.6.3-only.
- Nothing was run on a device: the globe-drag shortcut itself is unverified.

## Proposing replacements

`tools/bindings/ProposeRetarget.java` turns this audit's reasons into ranked candidates for the next
release, so a port starts from a shortlist instead of a fresh search. It re-derives every
unresolved target by shape, reports the class hypotheses and successor classes it relied on, and
`--emit-audit` writes the accepted proposals back in the format above so `BindingAudit` can re-check them.

## Four 18.6.3-only patches on 18.8.0

AMOLED dark keyboard, Web Clipboard, Custom Theme and the Zhuyin toggle worked on 18.6.3 and failed
on 18.8.1. Each was re-derived against
**18.8.1.1022711984-arm64-v8a**, sha256
`cfcfda213cc2d8b4ed88e6a13e2aa6f3bf78cf33771b90a217aa783f80c67f6e` (the 18.8.0 upload,
`d1406caa270011aaea2a58bf828a3ffd94a58927a53688dc7bcd26e537c4d34b`, differs only in
`classes.dex`), and each is proven by its own `INFO: Applied:` line.

### AMOLED dark keyboard — `Lajeb;`

18.6.3 built the Material palette in `Lrgr;`; 18.8 renamed it to `Lajeb;` and every shape survived:
`<init>(Context;Z)` with fourteen registers, the is-light flag as `a:Z`, and one `int` field per
`color_gm3_*` token. The four surfaces the patch blacks out are named by the tokens in
`Lajeb;->a()Lajmv;`:

```
iget v1, v3, Lajeb;->P:I   const-string "color_gm3_surface_dim"
iget v1, v3, Lajeb;->Q:I   const-string "color_gm3_surface_container"
iget v1, v3, Lajeb;->R:I   const-string "color_gm3_surface_container_low"
iget v1, v3, Lajeb;->S:I   const-string "color_gm3_surface_container_lowest"
```

The letters match 18.6.3 because the constructor feeds the same token table in the same order; the
tokens, not the letters, are the evidence. Recorded in `GboardAmoledDarkTargets.kt`.

### Web Clipboard — `Lafae;`

Only the IME service class moved (`Lpbk;` → `Lafae;`); the rest of the stock contract holds on its
`onCreate()V`: twelve registers, receiver in v11, and three catchall THROWs across six try blocks
with three shared handlers. The proven-dead local moved from v9 to v10 — 18.8 reuses v9 for the
tracing array length up to the monitor notification, so v10, whose last use is the
`aput-object v1, v2, v10` that closes the tracing arguments, is the dead register the receiver save
anchors to.

`MethodDump` used to print only two registers of a three-register instruction, which hides exactly
that anchor; it now prints all three.

### Custom Theme — `Lvmj;`, `Lvmb;`, `Lvku;`, `Lajgb;`

18.8 renames the theme-listing cluster while keeping the shapes:

- plus handler `Lkbl;->f(Lkbf;Lkbo;I)V` → `Lvmj;->c(Lvmh;Lvmn;I)V`: `public final`, six registers,
  and it is the enum method that builds the `ThemeBuilderActivity` intent and calls the presenter's
  launcher with request code 101/102;
- presenter `Lkbf;` → `Lvmb;`: `b:Landroid/content/Context;`, `t:Lvku;` (the launcher) and
  `j(Landroid/content/Intent;)V` all resolve on it;
- launcher `Lquw;->E(Intent;I;Bundle)V` → `Lvku;->b(Landroid/content/Intent;ILandroid/os/Bundle;)V`;
- activity result `ThemeListingFragment;->W(II,Intent)V` → the same class's `X(II,Intent)V`;
- validator `Lrhw;->h(File)Z` → `Lajgb;->h(Ljava/io/File;)Z`, on the archive reader that turns a
  file into a theme (`e(Context,File)` → `Lajgb;`, `f(File,List)` → a colour map).

Both register counts (6 and 5) carry over unchanged. The stock fingerprints are new:

```
Lvmj;->c(Lvmh;Lvmn;I)V                      4a43629ebfda38c5d74e14116833f177c261c890b3231a4f56192f87eb557739
ThemeListingFragment;->X(II,Intent;)V       113d1137ff039d25b4e1a925a3513a8ef8fe7d588f45243c9a6317884e3b9324
```

They were reproduced independently with
`StructuralFingerprint.java <apk> 'Lvmj;' c 'Lvmh;Lvmn;I' V`, which agrees with the value the patch
reports when it is handed a wrong expected hash.

### Zhuyin toggle — `Lagmb;`

`BasicPopupView;->b(SoftKeyboardView;View;FF;ActionDef;[I;Z)` keeps its class, name and every
parameter, and only renames the key-data type it returns: `Lpva;` → `Lagmb;`, the same class the 18.8
SoftKey metadata table already calls a key data. The stock body also changes, so the accepted set
gains `8de88d6378242fbcafbf522264798fceda0f9d64a95bbc6802da99d72bbe6f5f`.

### Re-checking

```bash
JAVA="/c/Users/…/tools/jdk-21.0.13+9/bin/java"
./tools/apply-patch.sh "<the 18.8.1 APK>" /tmp/out.apk "AMOLED dark keyboard"
./tools/apply-patch.sh "<the 18.8.1 APK>" /tmp/out.apk "Web Clipboard"
./tools/apply-patch.sh "<the 18.8.1 APK>" /tmp/out.apk "Custom Theme"
./tools/apply-patch.sh "<the 18.8.1 APK>" /tmp/out.apk "Zhuyin Quick Traditional/Simplified Toggle"
```

Each prints `applied: <name>`; nothing was run on a device, so only resolution and smali placement
are proven.

## Toolbar Round Chips — imported from GboardSamsung

`Toolbar Round Chips` comes from
[`vortexnode/GboardSamsung`](https://github.com/vortexnode/GboardSamsung), a downstream fork of this
repository that still targets 18.5.4. It needed no new binding for 18.8.1: its runtime touches only
`android.*` and its bytecode side rides the shared SoftKey family path that the six other softkey
patches already prove on this build.

What came over verbatim:

- `extensions/…/toolbarroundchips/` — `GboardToolbarRoundChipsRuntime` (walks the bound
  `SoftKeyView` for access-point icons and draws the chips), `GboardToolbarRoundChipsSettings`
  (two booleans behind a one-second cache) and `GboardToolbarRoundChipsSettingsFeature` (the
  settings screen);
- `GboardSoftKeyFamilyComposer` gained `TOOLBAR_ROUND_CHIPS` with `afterOrder = 910`, so its
  `afterSoftKeyBind(View)` call is inserted before every normal return of
  `Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->s(SoftKeyDef;J)Z` next to the
  existing after-chain features (spacebar logo 900, Zhuyin bottom row 300);
- `RuntimeAbi.TOOLBAR_ROUND_CHIPS_RUNTIME_AFTER_SOFT_KEY_BIND` names
  `Ldev/jason/gboardpatches/extension/toolbarroundchips/GboardToolbarRoundChipsRuntime;->afterSoftKeyBind(Landroid/view/View;)V`.

Two deliberate deviations:

- `readActiveThemeSpec` called `GboardPatchesSettings.readGboardPreferenceString`, which this tree
  does not have. It now reads the `additional_keyboard_theme` preference through
  `readRuntimeSetting`, the same Direct-Boot-safe path every other runtime feature uses.
- Only the resource names were taken from the fork; the English wording is ours, because the
  settings authority here is the single `settings-text/values/gboard_settings_strings.xml` rather
  than the fork's per-locale `gboard_settings_text.xml`. The build generates
  `GboardSettingsTextCatalog` and `R` from that file, so the seven new strings ship in the dex
  without touching Gboard's obfuscated resource table.

### Apply evidence

```bash
./tools/apply-patch.sh "<18.8.1 APK>" /tmp/out.apk "Toolbar Round Chips"
```

prints `INFO: Applied: Toolbar Round Chips` on
`18.8.1.1022711984-arm64-v8a` (bundle 1.0.60, report `failedPatches: []`), and the patched APK
then carries

- `dev.jason.gboardpatches.feature.toolbar_round_chips` meta-data in its manifest, which is what
  makes the settings entry visible, and
- the `GboardToolbarRoundChipsRuntime` class plus its `afterSoftKeyBind` reference in the dex,
  i.e. the softkey after-chain call site itself.

Both toggles default to off, so the keyboard stays stock until they are enabled; no device run was
made, so only resolution, call placement and settings availability are proven, not the rendered
chips.

## Upstream features registered for 18.8.1

Long-Press Editing Shortcuts was already proven to apply independently on 18.8.1; its registry entry
now publishes the existing implementation instead of hiding it.

Hide Long-Press Accents reuses the audited `SoftKeyView.s(SoftKeyDef;J)Z` binding already used by
Long-Press Editing Shortcuts. Its metadata transformation runs before the existing editing-shortcut
transformation; no new obfuscated target is introduced.

Simple Calculator now keeps the generated 18.6.3 targets and selects an audited 18.8 target set when
those targets do not resolve. On 18.8.1, the IME is `Lafae;`, its `k` field is the
`InputView`, and `InputView` extends `FrameLayout`. The `onStartInputView`,
`onUpdateSelection(IIIIII)V`, and `onWindowHidden` callbacks are also declared on `Lafae;`.
The renamed IME's `i` field is a `Laenz;` lifecycle coordinator, not the input view. APK application
was not verified in this checkout because the Morphe patcher dependency is unavailable to the build.
The four checked-in declarations are in [`calculator-18.8.1.kt`](calculator-18.8.1.kt); re-check
them against the audited APK with:

```bash
java -cp "libs/morphe-cli.jar" tools/bindings/BindingAudit.java \
    tools/bindings/audits/calculator-18.8.1.kt "<the 18.8.1 APK>"
```

## Upstream feature status on Gboard 18.8.1

The source registry only names features with verified target mappings. The checked-in
`patches-list.json` still reflects the last built bundle because this environment has no Android SDK
or Morphe CLI jar; these source registrations are not yet reflected in that published manifest.
Results below come from static inspection of the supplied 18.8.1 APK and do not prove runtime
behavior.

| Feature | Status and remaining evidence |
| --- | --- |
| Long-Press Editing Shortcuts | Registered. The dispatcher, input-event method, and related bindings were statically audited; patch application was independently verified, but keyboard behavior remains unverified. |
| Hide Long-Press Accents | Registered for 18.8.1. Reuses the statically verified `SoftKeyView.s(SoftKeyDef;J)Z` hook; patch application and keyboard behavior remain unverified. |
| Simple Calculator | Registered with a release-selected 18.8 target set. The `Lafae;` input-view field and lifecycle methods were verified; patch application and keyboard behavior remain unverified. |
| Add Gboard Signature Bypass | Blocked. The old owner is a synthetic `apply(Object)Object` class in 18.8.1, and the existing binding is stale. The actual signature-check call site and its body shape remain unidentified. |
| Clipboard Enhancements | Partial. Retention and several clipboard anchors have candidates, but the 18.8.1 `ClipboardKeyboard->b()I` method is not proven to be the grid-column getter, and the loader has three rather than six expected cap sites. The character-limit hook duplicates the separately enabled Clipboard Custom Character Limit patch. |
| Cursor trackpad mode | Blocked. The old preference-read owners are synthetic `Callable`/`Runnable` wrappers in 18.8.1. The feature flags persist, but unique replacements for the preference reads are not established. |
| Custom Symbols | Partial. `Lnxt;->a(EditorInfo,Z)Lauaz;` is a candidate corpus method, but the remaining custom-symbol hooks and their 18.8.1 call-site shapes are not verified. |
| Dictionaries & Predictions | Existing implementation; do not add a duplicate. Of 28 catalog bindings, only `Decoder->dump(Printer,Z)V` is confirmed against 18.8.1. The remaining 27, including the baked-language-model getter, must be rebound before it can be exposed. |
| Incognito Mode Toggle | Partial. The three lifecycle callbacks on `Lafae;`, clipboard gate `Lljp;->onPrimaryClipChanged()V`, and access-point targets `Laagb;`/`Laajh;` have matching evidence. The stock predicate and dictation targets remain unresolved, and the voice-hook descriptor has four candidates. Avoid overlapping existing Force Incognito and Voice Typing Incognito hooks. |
| Rounded Keyboard Panel | Partial. `Lajeo;->b(String,List)List` is a resolver candidate, but the radius/style-array owner, fields, wrapper constructors, and admission gate remain unresolved. |
| Parakeet personal dictionary | Partial. The `MUSE_STATS` read path and three word-list fields map to 18.8.1 candidates, but import constructs `AddWords(Set)` rather than the resolver's expected `AddWords(Object,int)`. The import/store/update contract needs an adapter and revalidation. |
| Parakeet voice typing | Partial. Lite recognizer and callback candidates are present, but inherited `m()[B` and `n(Lakrs;)[B` methods read the Lite template state that the resolver explicitly rejects. Result-builder and other runtime assumptions also need validation. |
| Rambler contact names | Already provided by the vendored Rambler patch. This upstream entry is a duplicate and should not be added again. |

Re-check any of them with:

```bash
./tools/apply-patch.sh "<the 18.8.1 APK>" /tmp/out.apk "<name>"
```

The command fails unless the log shows `applied: <name>`, so a clean exit here means the patch
resolved and placed its edits on 18.8.1. Nothing below the APK level was checked.
## The eight features still in progress, measured against 18.8.1

`ProposeRetarget` run over the generated 18.6.3 table
(`shared/generated/GboardVersionBindings.kt`) with the 18.8.1 APK:

```
targets:  252, unresolved 233
bands:    probable 7 (>=0.85), review 51 (0.60-0.85), weak 11 (<0.60), no candidate 164
```

That is the input the eight ports need: most of their members are in the "no candidate" band, so
each feature is a re-derivation rather than a rename. The per-feature tables already exist
(`GboardOcrPatchTargets`, `GboardSplitKeyboardTargets`, `GboardEditingAccessPointsTargets`,
`GboardLanguageModelTargets`, `GboardAccessPointContributionsTargets`, …); what is missing is their
18.8 values, not the wiring.

### Class names that survived into a different class

The tool lists the descriptors that still exist but declare none of the members the bindings expect,
which is what makes several bindings fail at once:

```
Lwim;  Lmmm;  Lmpb;  Lpbk;  Lfob;  Lfof;  Lfnz;  Lfnb;
Lfnc;  Lfna;  Lju;   Lqpn;  Lcei;  Ljci;   Lgve;  Lgle;
Lgoc;  Lpjp;
```

`Lpbk;` is the one to watch: it was the 18.6.3 IME service and carried 19 of the bindings, and in
18.8.1 the name belongs to an unrelated class. Every lifecycle target written against it fails
together.

### Where each of the eight stops

| Feature | First failure, with the tool's hint |
| --- | --- |
| AI Writing Tools | Ported: gate `Lohu;->a(Loig;)Logs;`, route intent `Loig;->f()Lbatv;`, `Lbatv;->c` = INTENT_AUTO_FIX, `Logs;->e` = COMMAND_AMBIGUITY_TYPE_UNAMBIGUOUS. |
| Advanced Voice Typing | **Ported.** `Lsmi;->a()Z` was not a prototype change: 18.8.1's `Lsmi;` is a different class, and the chain moved to `Lalyi;` / `Lalzk;` / `Lalhf;` / `Lakzk;` / `Lbffa;` / `Lakzj;` / `Liee;` + `Lidr;`. See the derivation below. |
| Enable OCR / Scan Text | Ported and applying. It reached the access point lifecycle through Toolbar Editing, so it failed only as that dependency. |
| Enable split keyboard | **Ported and applying.** `Lsze;`/`Lmpb;`/`Lpks;`/`Lpmm;` are `Laadv;`/`Laaia;`/`Lafri;`/`Lafvk;`; see the derivation below. |
| Floating Web Search | **Ported.** The shared Access Point chain it injects into was retargeted (see below); its own contribution code was unchanged. |
| Toolbar Editing Buttons | **Ported and applying.** Descriptor pair `Laadr;`/`Laadm;`, factory `Laadr;->m()Laadm;` (the keyboard path), concrete builder `Laaej;` with the label stored in `Laaej;->q:Ljava/lang/String;`. The factory choice is now traced rather than inferred; see below. |
| iOS QWERTY layout | **Ported and applying.** Two blockers stood in the way: the cache-key fingerprint, and a resource-id table that 18.8.1 did not have. Both are resolved below. |
| iOS flick layout | **Ported and applying.** Same two blockers, same fixes. |

### Remove Google components: the two names that missed

The ported list is Noam's, read on 18.5.4, and on 18.8.1 it first logged "Removed 14 of 16".
Neither missing entry is absent from the build; both were spelled differently:

| reviewed name | what 18.8.1 declares |
| --- | --- |
| `...replaycache.sanitycheckeval.nwpp13n.examplestoreservice.NWPSanityCheckEvalExampleStoreService` | `...NwpSanityCheckEvalExampleStoreService`: the acronym is lower-case in both the 18.6.3 and the 18.8.1 manifest, so the reviewed list had a typo rather than a stale name. |
| `com.google.gms.learning.internal.training.InAppTrainingService` | `com.google.android.gms.learning.internal.training.InAppTrainingService`: the package moved to `com.google.android.gms`; the same move left `InAppJobService`, which is not on the list. |

The list keeps all 16 and now removes 16 of 16 from a stock 18.8.1 manifest. In a whole-suite run
it removes 5, because "Block App Hijacking" (on by default) takes the other 11 first - both
patches remove Phenotype, training-cache and Play-adjacent components. The log therefore names
what was removed and what was already absent, so a future rename shows up as a name instead of
only lowering a count, and the fail-closed check keeps its meaning: after both patches run, no
reviewed component may still be declared.

### The OCR runtime is still 18.6.3-only

`Enable OCR / Scan Text` now applies on 18.8.1, but only its bytecode and resource halves. The
runtime the injections call, `dev.jason.gboardpatches.extension.ocr.GboardOcrRuntime`, resolves its
collaborators by hardcoded obfuscated names and those names were already one release stale before
the port: on 18.6.3 the AIDL stubs it calls `aaic`/`aaib` are `Laabe;`/`Laabd;`, and on 18.8.1
`Laaic;`, `Laaib;`, `Laaih;`, `Lemv;`, `Llpv;`, `Llpu;`, `Llpi;`, `Llfy;` and `Lzlw;` all name
unrelated classes. The verified 18.8.1 equivalents are `Lbajh;`/`Lbajg;` (stubs), `Lhrf;` (parcel
helpers), `Lyak;` (`IObjectWrapper`), `Lyaz;`/`Lyay;` (module loader and version policy), `Lbajq;`
(payload), `Lxli;` (module request), `Lazjo;` (ML Kit context) and `Lbajx;` with the release method
renamed `b()`→`c()`. Until those are rewritten, the config overrides still land but the bundled
recogniser path cannot run.

`GboardOcrBundledBridge`, the class the bundled-recogniser injection calls, does not exist in the
extension dex at all. `unresolved` on the patched APK reports it:

```
UNRESOLVED class Ldev/jason/gboardpatches/extension/ocr/GboardOcrBundledBridge;
  for Ldev/jason/gboardpatches/extension/ocr/GboardOcrBundledBridge;->createOptional()Ljava/lang/Object;
  <- Ltxa;->a()Lj$/util/Optional;
```

So the 21 copied `mlkit-google-ocr-models` files and both `libmlkit_google_ocr_pipeline.so` copies
are inert: nothing loads them, and scan text still needs the Play Services module the patch claims
to strip. That gap predates the 18.8.1 port.

### The split keyboard port, and the descriptor factory the keyboard path takes

Both patches print their own line: `INFO: Applied: Enable split keyboard` and
`INFO: Applied: Toolbar Editing Buttons`, and the full 18.8.1 run leaves `failedPatches` empty.

The descriptor factory was resolved by following the registration entry instead of counting
callers. `Laajh;->g(Laadr;Z)V` is what the controller does with a finished descriptor: it stores it
in its own map under `Laadr;->A()Ljava/lang/String;`, adds that name to the `Laaia;->e` set, calls
`Laagb;->e(Ljava/lang/String;)V` to insert it into the order, and marks the descriptor with
`Laadr;->B(Z)V`. Its only caller is `Laajx;->b()V`, which hands it a descriptor read back out of
that same map through `Laajc;->a:Laadr;`, so the entry re-registers something that already exists
and cannot be the construction site.

Construction happens one level up. `Lkej;` is the text-editing action factory (it implements
`Laaev;` and builds its descriptors in `f()` and `g(Ljava/lang/String;Z)`), and both start with
`Laadr;->m()Laadm;`, set the label with `Laadm;->q(Ljava/lang/String;)V`, attach the action with
`Laadm;->v(Ljava/lang/Runnable;)V` and finish with `Laadm;->b()Laadr;`. The other keyboard-side
builders read the same way (`Labfe;->k/l`, `Lafqq;->d/e/f`, `Laihz;->g`, `Llhq;->t`, `Lkvv;->G`,
`Lpsq;->b`, `Lstz;->t`, …), so `m()` is the factory the keyboard path takes. Of the instance
factories, `n()` copies an existing descriptor into a fresh builder - its only callers are the
update paths `Lppx;->e/i`, `Lnbq;->a` and `Lvuk;->a` - and it calls the abstract `l()`, whose only
caller is `n()`.

`m()` is also the only static factory of the three, which is why its target carries
`isStatic = true` and `q`/`v`/`b`/`a` carry `false`.

The label is no longer a field on the concrete builder class either: `Laadm;->q(String)` is
abstract and `Laaej;->q(String)` is its only implementation, null-checking the argument and storing
it in `Laaej;->q:Ljava/lang/String;`. That field is validated too, together with the `iput-object`
that writes it, so a build that moves the label leaves the patch failing instead of silently
targeting a dead slot.

| binding | 18.6.3 | 18.8.1 | shape that identified it |
| --- | --- | --- | --- |
| splitEligibility | `Lpks;->av()Z` (37) | `Lafri;->aJ()Z` (30) | private final `()Z` whose two gates and guard order are identical: `iget-boolean G`, device gate, `iget-object w:Lcka; const/4 4` on the mode map, `Rect.width()` plus `iget-boolean q` for the width gate |
| splitDeviceEligibility | `Lpmm;->w()Z` (23) | `Lafvk;->w()Z` (23) | the helper class moved as a block: every method letter and size survives, `q(Context,IZ)Z` included |
| splitWidthEligibility | `Lpmm;->q(Context,IZ)Z` (22) | `Lafvk;->q(Context,IZ)Z` (22) | same 22 instructions, static, same signature |
| splitModeAttach | `Lpks;->F(Lpjq;Loyq;Lpdr;Z)V` (125) | `Lafri;->T(Lafoo;Laeuj;Lafdi;Z)V` (132) | the first 23 instructions line up one for one, down to the `i/j/k/l` snapshot on the mode-holder field |
| splitModeEnvironmentReload | `Lpks;->R()V` (18) | `Lafri;->ai()V` (17) | `iget-object i:Lnru; sget-object Lnru;->i`, `f:Lpjp;` interface call, `H()` twice around `Q()` |
| splitAction | `Lpks;->X()V` (7) | `Lafri;->aa()V` (7) | `iput-object m:Lpao;` null store, then `ah(1,0,4)` - mode 4 is still the split constant; `Lafri;->X()` is the same body with mode 3, one-handed |
| accessPointName | `Lsze;->d:Ljava/lang/Object;` | `Laadv;->c:Ljava/lang/String;` | the name field of the access point slot, now typed `String`; `Laadv;` has the identical four fields and `a(Z)V`/`b(I)V` bodies |
| accessPointState | `Lsze;->e(I)V` | `Laadv;->b(I)V` | monitor-guarded state setter, same body |
| accessPointOrder | `Lmpb;->c()Lwhe;` | `Laaia;->c()Lauaz;` | `Lmpb;` moved as a block to `Laaia;` (same nine fields in the same order) and its order accessor returns the new list type |

`ORDER_RETURN_TYPE` moved with it, from `Lwhe;` to `Lauaz;`, so the `check-cast` the access point
patch appends still names the returning type.

### The split runtime is inert on 18.8.1, and already was on 18.6.3

Three of the six entry points in `GboardSplitKeyboardRuntime` are pure Java -
`applyDeviceEligibility`, `applyWidthEligibility` and `applyAccessPointState` only read preferences
and the injected name string - and they work on any build. The other three resolve their
collaborators reflectively, and those names were stale before the port:

| entry point | looks for | 18.6.3 actually declares | 18.8.1 actually declares |
| --- | --- | --- | --- |
| `includeAccessPointInOrder` | `Lwns;` as the immutable list, `o(Collection)` | `Lwns;` is an `AbstractMap` | `Lwns;` is an unrelated `Lbecf;` subclass |
| `afterModeEnvironmentChanged` | `au()`, `G()` | `au(Z)Z`, `G(Lpdr;)V` | `aJ()Z`, `ad()I` |
| `interceptSplitAction` | `ag(IZZ)`, `O()` | `ag()Z`, `O(Loak;)V` | `aG(IZZ)Z`, `A()V` |

Every one of those lookups throws `NoSuchMethodException` and is swallowed, so on both builds the
preference still forces the access point state and both eligibility gates, while the order append
and the automatic mode switch/restore never run. The native order builder already lists `split`
among its candidates (`Laagw;->u` emits `…;split;floating_keyboard;…`), so the state forcing is what
makes the entry usable; the runtime append is a safeguard that does nothing.

Fixing that needs the extension dex rebuilt, and its gradle path is blocked, so this port leaves
the runtime untouched and says so rather than claiming the automatic switch works.
### What this does not establish

Nothing below the APK was checked: the patches apply and the rebuilt resources were read back, but
no device ran them. Every feature in the table above now prints `INFO: Applied:` on 18.8.1, and the
whole suite is 77 of 77.
### The iOS layout resource-id table

`tools/map_resource_ids.py` is the mapper that `gboard-ios-layouts/ids/*.txt` names. It reads each
build's `resources.arsc` and pivots through the 18.6.3 table, so no 18.5.4 APK is needed and the
table can be regenerated for any build:

```
18.5.4 id --(table)--> 18.6.3 id --(arsc)--> key --(arsc)--> id in the target build
```

It is checked against the table already in the tree: generating for the 18.6.3 build reproduces all
88 lines exactly, and `--check` re-verifies a checked-in table against a build. An incomplete run
writes nothing, because the lookup accepts every line it is given.

Three keys are used, in this order, because no single one survives a release:

| Key | Works for | Why |
| --- | --- | --- |
| entry name | nothing across releases | 18.6.3 names entries `id_0x7f0b0412` (the name *is* the id) and 18.8.1 names them `0_resource_name_obfuscated`; only 464 of 10,652 ids keep a real name, and none of the 88 is among them. |
| `res/...` path value | layout, xml, drawable, raw, … | a file-backed entry's value is its path, and 8,832 of 8,876 such paths are identical in both builds. |
| reference graph | `id`, `style`, `attr` | these have no value to read, but the layouts that use them have the same paths in both builds, so their references can be aligned. |

Against 18.8.1 the first two keys resolve **21 of 88** lines. The other **67** are 40 `id`, 24
`style` and 3 `attr` entries, which is what the reference graph is for.

### The reference graph

`alignment_counts` reads the compiled XML of every file both builds share (8,626 files here), pairs
the elements of the two versions position by position, and pairs their attributes. A reference to
one id in 18.6.3 standing next to a reference to another id in 18.8.1 is one observation that the
first became the second; attribute names are paired the same way, which is how the three custom
`attr` entries resolve at all.

Two versions of one file stop lining up when a release adds an element or an attribute, and such a
file contributes a few wrong observations. A real correspondence is seen wherever the resource is
used, so a candidate is accepted only when it leads the runner-up by `ALIGNMENT_DOMINANCE` (10x).
That is how the four softkey ids with a stray come out: `0x7f0b22e8` was observed as `0x7f0b22ed`
409 times and as two other ids once each.

A style can also stay where it was, which a graph of moves alone cannot show, so unchanged
observations are counted separately: an id seen in place at least five times, and never seen to
move, is accepted as itself. The body style `0x7f1501d8` that both builds' `res/jra.xml` still
names is kept that way.

The result is `gboard-ios-layouts/ids/18.8.1.1022711984.txt`, 88 of 88 lines, and `--check`
re-verifies it by the same three keys. `GboardLayoutResourceIds.ref()` needed no change after all:
it builds `@type/name` from the *decoded* `public.xml`, where the decoder has already replaced the
sentinel with a real per-entry name, so the patch never emits `@resource_name_obfuscated`.
### Whole-dex shape scans versus our own extension code

Per-app profiles broke when it ran next to a patch that pulls the extension carrier: its incognito
scan walks every class and fails closed on a second match, and the merged helpers
`AtMentionSafety.isSensitiveOrIncognitoField` and `GboardManualIncognitoPolicy.stockRequested` both
test `imeOptions` for the flag. The scan was right to refuse; the candidates were ours.

That is not one patch's problem. Every resolution that walks the whole dex, keys on a shape or a
string instead of a known class, and refuses when it finds more than one has the same failure mode:
it can only fail, never pass, once an extension is merged in. All of them were re-read. Those whose
predicate our own code can satisfy now skip `Ldev/jason/gboardpatches/`,
`Ldev/custom/gboardpatches/` and `Ldev/srwi/gintype/` (`dev/jason/…/shared/PatchOwnedTypes.kt`, and
the per-app helper in `dev/custom`):

| Patch | Scan | Fail-closed |
| --- | --- | --- |
| Per-app profiles | any `(EditorInfo)Z` / `()Z` method testing `imeOptions` against the incognito flag | yes (already fixed) |
| At-mention suggestions | any class holding an `InputView` field under an InputMethodService; any class with a `textCandidatesUpdated(Z)V`-shaped method | two uniqueness checks |
| Field adaptation | any class extending `InputMethodService` with both input callbacks | `check` |
| Advanced Voice Typing | classes containing a Gboard log literal, then the method holding it | `singleOrNull` |
| Rambler voice typing | classes containing the agentic-extension class literal | `singleOrNull` |
| Rambler personal dictionary | dex-wide search for the loader calling the list helper and reading `MUSE_STATS` | `singleOrNull` |
| Rambler stop after silence | classes containing the recognizer-callback literal, then `onTranscriptionUpdate` | `singleOrNull` |

Left alone, because a shape inside a method they have already identified cannot be ours: Web
Clipboard, Symbol Footer, Settings Homepage, AMOLED dark, rounded keyboard, split keyboard, access
points. Also left alone: the carrier's own certificate scan, which loops over every match instead
of failing closed, so an extra hit costs nothing.

Checked with `Frosted Glass` in front (it merges the carrier) followed by At-mention suggestions,
Per-app profiles, Field adaptation and the four Rambler patches: every one prints
`INFO: Applied:`. The whole suite is unchanged at 68 of 76.

### Advanced Voice Typing: the 18.8.1 chain

`ProposeRetarget` cannot supply this table. It matches by name, and every class in the chain was
renamed, so the best it can offer is the same name inside a class that is no longer the same class:
for `Lsmi;->a()Z` it proposed `Lsmi;->a(Ljava/lang/Object;)Lavvx;` at 0.45, and 18.8.1's `Lsmi;`
holds a `Locale` at `b` instead of a flag. Taking that candidate would have produced an injected
call into an unrelated class.

So each member was located by shape instead, with the 18.6.3 build as the control: a probe had to
match exactly one class in the 18.6.3 APK (where the answer is known) and one in 18.8.1.

| binding | 18.6.3 | 18.8.1 | shape that identified it |
| --- | --- | --- | --- |
| voiceNativeReadiness | `Lsmi;->a()Z` | `Lalyi;->a()Z` | the only `()Z` that reads a static holder, `get()`s it, unboxes `Boolean` and also consults a config gate |
| voiceFlagHolderField | `Lsmi;->b:Lwbb;` | `Lalyi;->b:Latta;` | static field of that holder type on the same class |
| voiceFlagGetter | `Lwbb;->get()Ljava/lang/Object;` | `Latta;->get()Ljava/lang/Object;` | the holder's single `get()` |
| voiceEligibilityConstructor | `Lsmz;<init>(Context, .., Set)V` | `Lalzk;<init>(Context, .., Set)V` | 23 parameters, `Context` first and `Set` last |
| voiceFormatterConstructor | `Lsgm;<init>(Locale, .., Executor)V` | `Lalhf;<init>(Locale, .., Executor)V` | `Locale` first, `Executor` last, `I` and `Z` at 3 and 4 |
| voiceMddConstructor | `Lsdx;<init>(Context, Lsdy;, Lsdr;, Lacdy;)V` | `Lakzk;<init>(Context, Lakzm;, Lakyu;, Lbete;)V` | `(Context, ..)` constructor whose three class parameters are its own fields |
| voiceMddManagerField | `Lsdx;->d:Lacdy;` | `Lakzk;->e:Lbete;` | that field, one letter later because the class gained a static field |
| voiceMddRequest | `Labue;->bJ(Lacdy;, I, Labzl;, I)Lxkb;` | `Lbffa;->e(Lbete;, I, Lbeld;, I)Lavvx;` | the only static `(object, int, object, int)` returning an object |
| voiceZhTwCallbackConstructor | `Lsdw;(Lsdx;, Locale, Labxm;)V` | `Lakzj;(Lakzk;, Locale, Lbeio;)V` | one of three `(downloader, Locale, x)` callbacks; this is the one carrying `MddDataProvider`'s request and log strings |
| voiceConfigField | `Leqn;->c:Leqh;` | `Liee;->c:Lidr;` | the settings holder keeps the identical field layout |
| voiceConfigSingleton | `Leqh;->a:Leqh;` | `Lidr;->a:Lidr;` | self-typed static |
| voiceConfigGate | `Leqh;->H:Z` | `Lidr;->H:Z` | the same boolean; its name survived |

`VOICE_CALLBACK_INTERFACE` moved with the chain, `Labzl;` -> `Lbeld;`.

The rebuild was checked in the output APK, not just in the log: `morpheNativeSplitReady` is in
`Lalyi;`, `morpheRequestZhTwMdd` in `Lakzk;`, `morpheZhTwFormatter` in `Lalhf;`, and `Lalzk;`'s
constructor opens with the runtime seed and the `check-cast Ljava/util/Set;`. The suite is 69 of 76.
Nothing was run on a device, so the flag overrides remain best-effort.

### The keyboard-def cache key on 18.8.1

`gboardKeyboardDefCacheRefreshPatch` appends a run-unique suffix to the key Gboard caches parsed
keyboard definitions under, so an updated patched app re-parses them once. Its fingerprint filtered
on the cache's key function call:

    strings = "requestKeyboardDef(): getOrCreate from cache, info=%s"
    filters = methodCall(name = "apply", returnType = "Ljava/lang/Object;")

18.8.1 keeps the log line but inlines the key function: the key is built with a `StringBuilder` over
the definition ids and then passed through a one-argument `(String)String` normaliser, and no `apply`
call is left in the method, so the filter matched nothing. The fingerprint is now anchored on the
log line alone, and the key register is derived from the instructions: after the log, the first
`apply(Object)Object` (18.6.3) or `StringBuilder.toString()` followed by a `(String)String` call
(18.8.1) leaves the key in a register, and the suffix goes in right after it.

That removed the first blocker, and the failure moved to the resource-id table described above.

### Proving the two layout patches

With the 18.8.1 table in the tree, each patch applies on its own:

    ./tools/apply-patch.sh "<18.8.1 apk>" /tmp/ios-qwerty.apk "iOS QWERTY layout"
    INFO: Applied: iOS QWERTY layout

    ./tools/apply-patch.sh "<18.8.1 apk>" /tmp/ios-flick.apk "iOS flick layout"
    INFO: Applied: iOS flick layout

The rebuilt APKs were then read back, because an applied resource patch can still be a no-op. Each
output names the same shortened paths as the build it came from, so the comparison is by path:

| what | 18.8.1 path | iOS QWERTY | iOS flick |
| --- | --- | --- | --- |
| letters bottom row | `res/ivv.xml` | replaced | untouched |
| left column | `res/kxO.xml` | untouched | replaced |
| right column | `res/EAM.xml` | untouched | replaced |
| body | `res/jra.xml` | untouched | untouched: the definitions point at the new copies |
| symbol body selection | `res/RBA.xml` | gains the English `else_if` | untouched |
| kana / alphabet / digit definitions | `res/xbg.xml`, `res/vIT.xml`, `res/M8o.xml` | untouched | repointed and given the softkeys |
| language-switch mappings | `res/cOD.xml`, `res/pJn.xml` | untouched | the globe `key_mapping` is removed |
| new ids | `resources.arsc` | - | `ios_flick_key_pos_globe` and the other six declared |

The whole suite then reports **77 applied, 0 failed**. Nothing was run on a device, so the layouts
were verified as resources, not as a keyboard that renders.

### The Access Point chain on 18.8.1

Three features inject into the same subsystem, so it is ported once, in
`shared/accesspoint/GboardAccessPointContributionsTargets.kt`. Each member was matched by shape with
the 18.6.3 build as the control, and the control had to produce exactly one class:

| member | 18.6.3 | 18.8.1 | shape |
| --- | --- | --- | --- |
| catalog | `Lwim;` | `Lauco;` | the only class with a **static** `(Collection)` copy returning itself, plus `serialVersionUID` and one field of the order type |
| order type | `Lwhe;` | `Lauaz;` | the same class without that field |
| order factory | `Lmob;->m(Context, nbt, nru, wim, wim)Lmob;` | `Laagb;->m(Context, aaiz, lackz, auco, auco)Laagb;` | the only `(Context, *, *, catalog, catalog)` method returning its own class |
| controller | `Lmpq;(Context, Lmqw;)V` | `Laajh;(Context, Laalq;)V` | same field layout (context, `Laalq;`, order, `SoftKeyboardView`) and the same `g(descriptor, Z)V` registration |

The catalog type was also hardcoded in the injected `check-cast`; it now comes from
`CATALOG_TYPE`, so the next release only touches the targets file. Floating Web Search applies with
that change alone (it was failing in the shared dependency, not in its own code), and the suite is
70 of 76.

The descriptor half of the chain is located but **not** wired, because it is not yet unambiguous on
18.8.1: the builder is `Laadm;` (setters `q(String)`, `v(Runnable)`, but no `d:String` label field
where 18.6.3 had one) and three zero-argument factories on `Laadr;` return it where 18.6.3 had two,
so `apDescriptorFactory` cannot be picked without more evidence. Split keyboard and Toolbar Editing
need that half, plus their own tables.

The Toolbar Editing lifecycle owner was `Lpbk;`, which on 18.8.1 is an unrelated class. Its
superclass walk therefore climbed out of the dex and asked the patcher for
`Ljava/lang/Object;`, which reported a missing class rather than the real fault. The owner is
now `Lafae;` - the only `InputMethodService` subclass carrying both input callbacks, the same
way field adaptation finds it - and the walk stops at `Object` so a wrong owner names itself.
The patch now fails where it actually stands: `Lmmm;->c()Lmmh;`, the descriptor factory, which
still needs the 18.8.1 builder/factory pair.

AI Writing Tools was found by shape with the 18.6.3 build as control. The enum constants
survive obfuscation as strings, so INTENT_AUTO_FIX and
COMMAND_AMBIGUITY_TYPE_UNAMBIGUOUS name the enums (`Lbatv;`, `Logs;`) and the fields the
clinit stores them in (`c`, `e`). The manager is then the class holding two same-shape
gates that return the ambiguity enum: 18.6.3 `Lgzz;->a/b(Lhai;)` with 6 and 7 registers,
18.8.1 `Lohu;->a/b(Loig;)Logs;` with the same 6 and 7 and the same three helper calls. The
one difference is that the route stopped exposing the intent as a field, so the injection
reads it through `Loig;->f()Lbatv;` where the old shim used `iget-object Lhai;->a`.

The access point descriptor pair resolved to `Laadr;` (built descriptor, holding the View)
and `Laadm;` (builder). 18.6.3 had `Lmmm;->c()Lmmh;` as the static factory with three
registers; `Laadr;->m()Laadm;` is the only static factory left and also has three, and its
callers are the construction sites (`Laakd;->d`, `Laakk;-><init>`, `Laawt;->b`, `Labcz;->a`),
each of which calls `Laadm;->q(String)` next to set the label - so `m` is the keyboard path's
factory. Of the two instance factories `n` has four registers where 18.6.3's second (`d`) had
four, so `n` is `d`; `l` with no registers is new.

`Laadm;` is abstract (flags 0x401) and `Laaej;` is its only subclass, holding the label setter
`q(String)` and the build `a()Laadr;` that 18.6.3 kept on one concrete builder. `v(Runnable)`
kept its body in the base. Nothing injects into the six `(I)V` setters, so the 18.6.3 `i(I)`
member is not guessed at and is no longer validated.

Register call: `Lmpq;->g(Lmmm;Z)V` is `Laajh;->g(Laadr;Z)V`, called from `Laajx;->b()`.


## Candidate Emoji Vibrancy (18.8.1)

Ported from smartworldarafath/Gboard_Pro (`features/emoji`). The strip's emoji are drawn by
`Lcom/google/android/libraries/inputmethod/widgets/text/AutoCenterScaleTextView;` through the same
`TextPaint` the view colours from the candidate's text style, so a secondary candidate hands the
emoji the faded colour and the bitmap glyphs read muddy. The upstream hook finds the `setColor`
call in `onDraw(Landroid/graphics/Canvas;)V`, reads the paint register out of that five-register
invoke, and calls `GboardCandidateEmojiRuntime->adjustCandidatePaint(TextView, TextPaint)` right
after it; the runtime re-asserts alpha 255 when the text carries emoji codepoints.

The 18.8.1 method was found by name and signature rather than by shape because the class is a
library widget whose name survives obfuscation. Read back from the patched APK, `onDraw` is:

```
23: INVOKE_VIRTUAL ...AutoCenterScaleTextView;->getPaint
25: INVOKE_VIRTUAL ...AutoCenterScaleTextView;->getCurrentTextColor
27: INVOKE_VIRTUAL Landroid/text/TextPaint;->setColor
28: INVOKE_STATIC Ldev/jason/gboardpatches/extension/emoji/GboardCandidateEmojiRuntime;->adjustCandidatePaint
35: INVOKE_VIRTUAL Landroid/graphics/Canvas;->drawText
```

so the opacity fix lands between the colour the view chose and the draw that consumes it. The patch
throws when the class, the method, or the `setColor` call is missing, and no-ops when the runtime
call is already present.

## Gboard Default (Gradient) Listening Bar (18.8.1)

Written here rather than imported: Rambler Bangla v32.6.5 ships a `GboardDefaultBarRenderer` but
nothing in it ever selects a second look, so the draw path is ours. The bar is an AGSL
`RuntimeShader`; the patch finds it as the only `RuntimeShader` subclass whose methods mention
`featuredRoundedRect` and `globalAlpha` (18.8.1: `Lkun;`), then finds the `Drawable` holding a
field of that shader type (`Lkul;`) and replaces every `Canvas` draw call in its
`draw(Landroid/graphics/Canvas;)V` with `GboardGradientBarRuntime->draw(Drawable, Canvas)`.

Every pass is replaced, not just the first: Gboard paints the band, its glow and its core in four
separate `drawRoundRect` calls, and leaving any of them in place lets a solid pass paint over the
gradient. Read back from the patched APK, all four call sites invoke the runtime:

```
47: INVOKE_STATIC .../GboardGradientBarRuntime;->draw
62: INVOKE_STATIC .../GboardGradientBarRuntime;->draw
79: INVOKE_STATIC .../GboardGradientBarRuntime;->draw
105: INVOKE_STATIC .../GboardGradientBarRuntime;->draw
```

Replacing instructions rather than the method body keeps every Gboard decision about geometry, fade
and visibility. Known deviation: the runtime ignores the shader's `globalAlpha` uniform, so the
bar's fade-in and fade-out are approximated rather than reproduced. Unproven: no device run, so the
painted result on screen is unverified.

## Clear Unpinned Clipboard Button (18.8.1)

Derived from `vortexnode/GboardSamsung`'s clipboard header runtime (same `dev.jason.gboardpatches`
namespace); this tree did not have it. The upstream integration rode the clipboard grid patch,
which is 18.5.3-only here, so the 18.8.1 entry is new work.

- 18.8.1 binding: `Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;` still
  owns `j : Landroid/support/v7/widget/RecyclerView;` (verified with a field dump of the stock dex).
- Hooks: `at()V` (refresh) and `l(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V`
  (view build). Both receive `p0`, so the wide form is required:
  `INVOKE_STATIC_RANGE Ldev/jason/gboardpatches/extension/clipboard/GboardClipboardClearAllEntry;->syncFromKeyboard`.
- CLI proof: `INFO: Applied: Clear Unpinned Clipboard Button` (exclusive run, 18.8.1 stock APK).
- Dex read-back of `build/clear-test.apk` (`classes5.dex`):
  - `at()V` index 157: `INVOKE_STATIC_RANGE ...ClearAllEntry;->syncFromKeyboard`
  - `l(KeyboardViewDef)V` index 6: same call
  - `GboardClipboardClearAllEntry` and `GboardClipboardClearAllButton` present in `classes5.dex`.

Deviations, stated plainly:
- Upstream gates the button behind `pref_clipboard_clear_all_button` defaulting to `false`; here the
  default is `true` and no settings-UI row was ported (the clipboard settings sections upstream carry
  no such toggle either).
- Deletion is strictly `item_type = 0`; pinned rows (`item_type = 1`) are untouched by construction.
- No device run: the button's placement in the header and the delete tap path are unverified on-screen;
  the runtime swallows failures, so a mis-timed sync degrades to no button rather than a crash.
## Spell Checker Chips (18.8.1)

Ported from `smartworldarafath/Gboard_Pro` (`GboardSpellCheckerChipsPatch`). Two gates hide the
inline suggestion chips: a platform build check and a wrapper that repeats it. Both are opened.

- Class resolution: `classDefByOrNull { ClassDef }` (full method info) matching
  `(Landroid/content/Context;Landroid/view/textservice/TextServicesManager;)Z`.
- Hook 1: `sget SDK_INT / const/16 0x1f / if-lt :jasondev_spell_supported / const/4 v0,1 / return v0`,
  label anchored on the original first instruction; requires `registerCount >= 2`.
- Hook 2: the `(Context)Z` gate that calls a sibling `(Context)Z` is rewritten to forward to it;
  requires `registerCount >= 1`.
- CLI proof: `INFO: Applied: Spell Checker Chips` (exclusive run, stock 18.8.1).
- Unproven: on-device chip rendering and the add-to-dictionary row; the argument-order and SDK
  constants are upstream's, not re-derived here.

## Rambler Enhancements port (18.8.1)

Vendored from `abotmaker/gboard-rambler-enhancements` as `dev.abotmaker.ramblerenhancements`
(5 `.kt` files, 237 KB) plus its extension sources, with the module's own
`rambler-enhancements.rve` replacing the 2.6 MB runtime dex (now 4.1 MB, 593 source files).
Their `COMPATIBILITY_GBOARD` listed `18.5.4` (verified) and `18.8.0` (experimental), so every
patch printed `Skipping "...": incompatible with ... 18.8.1.1022711984-arm64-v8a` and the run
ended at `INFO: Applying 0 patches...`. Adding the 18.8.1 build as an experimental target is what
turned the bundle from inert to selectable here.

- CLI proof (exclusive, waveform only): `INFO: Applying 1 patches...` /
  `INFO: Applied: Rambler Waveform Animation`, report `failedPatches: []`.
- CLI proof (all Rambler patches): `INFO: Applying 13 patches...`, 13 `INFO: Applied:` lines,
  `failedPatches: []` -- App Context, Bangla Lite Script Policy, Bangla Phonetic & Multilingual
  Engine, Contact Names, Cursor-Aware Editing, Custom Instructions, Personal Dictionary,
  Productivity Tools, Toolbar & Revert Extras, plus the four lowercase NlMorphe companions.
- CLI proof (after the suite became opt-in, whole suite selected): `INFO: Applying 14 patches...`,
  14 `INFO: Applied:` lines including `Rambler Waveform Animation`, `applied=14 failed=0`.
- Dex read-back of `dist/rambler-all-18.8.1.apk`, modified-classes dex (`classes5.dex`, 130 KB),
  i.e. Gboard's own obfuscated classes, not just the runtime dex:
  - `Lkvv;->W`: `INVOKE_STATIC RamblerWaveformRuntime;->onAttach(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V`
  - `Lkvv;->o`: `INVOKE_STATIC RamblerLegacyWaveformRuntime;->onSessionStart()V`
  - `Lkvv;->r`: `INVOKE_STATIC_RANGE ...onListeningLevel(Ljava/lang/Object;I)V`
  - `Lkvv;->g`: `INVOKE_STATIC_RANGE ...onProcessing(Ljava/lang/Object;)V`
  - `Lkvv;->aj`, `Lkvv;->k`: `INVOKE_STATIC_RANGE ...onStop(Ljava/lang/Object;)V`
  - `Lkul;->draw`: `INVOKE_STATIC RamblerWaveformRuntime;->maybeDraw(Landroid/graphics/drawable/Drawable;Landroid/graphics/Canvas;)Z`
  - `Lkux;->f`: `INVOKE_STATIC RamblerWaveformRuntime;->onSpeechLevel(ILandroid/graphics/drawable/Drawable;Landroid/view/View;)V`
- The merged extension dex (`classes6.dex`) carries `HexDotScope*` and `HexAndroidWave*`
  renderers/simulations, so the styles exist inside the patched APK.

Deviations, stated plainly:
- Upstream ships no `patches/src/main/resources` tree (a recursive tree of `main` has zero
  `rambler-bangla` paths), yet `ramblerSharedSettingsResourcePatch` demands nine launcher-icon
  assets. It threw `Missing Rambler Bangla launcher icon resource:` and took the whole Rambler
  settings surface down with it. Our copy reports the missing assets and skips the icon override
  instead, so Gboard keeps its stock launcher icon and the settings screen survives.
- The imported runtimes are upstream code, not reimplementations; the only edits are the added
  compatibility target and the fail-soft icon copy.
- No device run: the bar painting, color prefs, per-app rules, contact seeding, and the dialog
  screens are unverified. The remaining vendored patches are proven to *apply*, not to *work*.
- Opt-in, and why: the module ships its fourteen patches with `default = true`, so importing it
  changed what a plain default apply selects. That run reported `applied=81 failed=1`,
  `ramblerSharedExtensionPatch` failing closed with
  ``FAIL-CLOSED: Could not find InputBundle.textCandidatesUpdated(Z)V on Laeoo;``. Turning off the
  seven `RamblerEnhancementsPatches` defaults still failed (`applied=74 failed=1`), and so did also
  turning off the two `RamblerBanglaPatches` ones (`applied=72 failed=1`); only after the five
  NlMorphe defaults were turned off as well did a default run come back green, with a report of
  `applied=67 failed=0`.
- What that does *not* prove: an explicit selection of the repo's 67 default patches plus all
  fourteen vendored ones applies cleanly (`applied=77 failed=0`), so the earlier failure is not
  simply "Rambler cannot coexist with the default set" — it lives in one of the vendored defaults
  we turned off, and was not isolated to a specific pair. Stated as an open question, not a
  diagnosed bug.
- Opt-in is therefore the safe shape regardless: a stock run is unchanged (67 patches, 0
  failures) and the suite is one selection away (`INFO: Applying 14 patches...`, 14 `INFO: Applied:`).

### 18.8.1 re-check of the published stash

Six features landed earlier in this fork were re-proven on the stock 18.8.1 APK against the
current bundle, not assumed: `INFO: Applying 6 patches...` followed by
`INFO: Applied:` for Candidate Emoji Vibrancy, Clear Unpinned Clipboard Button, Enable split
keyboard, Remove Google components, Spell Checker Chips, and Toolbar Round Chips, with
`applied=6 failed=0`. The README gained one plain-language entry per feature from that run;
nothing here is a device claim, only an apply claim.

### Queue rows closed: Clipboard Sync and the accessibility menu

- **Clipboard Sync** is already in this fork as **Web Clipboard** (`features/webclipboard/`, four
  sub-patches plus the `webclipboard` extension runtime), not a missing port. Re-proven on the
  stock 18.8.1 APK in the same run as the accessibility layout: `INFO: Applying 2 patches...`,
  `INFO: Applied: Enable accessibility layout`, `INFO: Applied: Web Clipboard`, and a report of
  `applied=2 failed=0`.
- **Accessibility Features Menu** has no upstream patch source to port. A workspace-wide content
  search for `FeaturesMenu`, `features_menu`, and `FeaturesMenuAccessibility` returns 0 hits; the
  cached upstream inventories (`tmp/nl-morphe-patches`, `tmp/upstream-dev`, `tmp/gboard-upstream`,
  `tmp/gsamsung-upstream`) contain no such patch, and Gboard_Pro publishes compiled `.mpp` bundles
  only (its `patches/` directory holds no Kotlin sources). The class-name search above was
  checking for a source file, not for the feature itself; see the 18.8.3 survey below, which maps
  the feature in the shipped APK. It stays unoffered rather than shipped inert or faked.
- What does exist is `Enable accessibility layout`, which flips Gboard's built-in accessibility
  deck and is now proven to apply (above). That is a different feature from a features-menu focus
  fix, and the README describes it as the flag flip it is.

#### Accessibility Features Menu: shipped-code survey on 18.8.3 release

Mapped statically from `rea-1883-release` (APK `gboard-1883-release.apk`, apktool smali +
JADX output). Two naming schemes must be kept apart: JADX's `defpackage` names and apktool's
top-level short names are different for the same class (verified on `aake`, `aakl`, `aakw`).

| Part | Anchor |
| --- | --- |
| Menu header entry | `Lkmf;` (JADX `aake`), `AccessPointEntry` for `R.id.key_pos_header_access_points_menu` (`0x7f0b04f8`), layouts `0x7f0e06ea` / `0x7f0e06fb` |
| Entry labels (83 locales) | `0x7f140855` "Open features menu", `0x7f1401a7` "Close features menu" - swapped by `Lkmf;->b()` |
| Action ids | `-40005` open / `-40006` close |
| Customize/confirm entry; also self-tags `accesspoint/AccessPointUtil` | `Lmug;` (JADX `aakl`), action `-40009` |
| Menu state util | `Laact;` (JADX `aact`) - shares the smali short name, but carries no self-tag |
| Accessibility facade | `Lmrb;` / `Lmgh;` (JADX `zxb`, `accessibility/AccessibilityUtils`; also referenced from `smali_classes2/lxj.smali`) |
| Soft key / label publisher | `Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;` (real name); label composer JADX `zwm` / `zxd` |

Findings so far: every access point carries `contentDescription`,
`additionalContentDescription` and `a11yClickActionLabel`, and `SoftKeyView` publishes them
through `zxb`; no TalkBack-specific gate exists on the menu path itself. The actionable gap is
announcement - `zxb` only posts events while a screen reader is detected, and the menu
open/close state change (`aake.b()`) emits no announcement. Confirming that on a device needs
TalkBack, and applying an 18.8.3 patch on this host cannot verify it.

### At-mention strip and SwiftKey re-casing on 18.8.1

Selecting **At-Mention & Email Strip Suggestions** on its own failed closed:

  ERROR: Failed: RamblerSharedPatches.ramblerSharedExtensionPatch
  PatchException: FAIL-CLOSED: Could not find InputBundle.textCandidatesUpdated(Z)V on Laeoo;

Root cause, proven from the stock dex rather than guessed: the vendored resolver finds the bundle
by the string literal `InputBundle.activate`, which on 18.8.1 lands on `Laeoo;`. That class has two
`(Z)V` methods (`c`, `f`) and neither calls a no-arg `()Z` on the wrapper, so the vendored
exact-one match found nothing. `Laeoo;` is a holder: the candidate update lives one hop away, on
the wrapper `Laeoi;` (`Laeoo;->c` reads `Laeoo;-><wrapper>` as `Laeoi;`).

Fix: `RamblerSharedPatches.kt` no longer matches on the bare signature. A new
`isInputBundleCandidate` requires the real shape -- a `Z` parameter, no return, a wrapper field
defined on the bundle, a no-arg `()Z` call on that wrapper, and a controller whose append method
takes `(List, <candidate>, Z)` -- and discovery falls back to the class that satisfies it when the
tagged class does not. That is the same shape this fork's native
`GboardAtMentionSuggestionStripPatch` resolves on, which is why the native patch always applied
while the vendored one did not.

Evidence after the fix:
- at-mention strip alone: `INFO: Applying 1 patches...` / `INFO: Applied: At-Mention & Email Strip
  Suggestions`, `failed=0`.
- suite plus strip: `INFO: Applying 15 patches...`, 15 `INFO: Applied:` lines, and a report of
  `applied=15 failed=0`.
- default run unchanged: `applied=67 failed=0`.
- greedy selection of everything (82 requested): `applied=78 failed=0` -- the earlier
  `textCandidatesUpdated` failure no longer reproduces.
- dex read-back of `dist/rambler-full-18.8.1.apk` (`classes5.dex`, Gboard's own classes):
  `Laeoi;->K` calls `RamblerAtMentionStripRuntime->onTextCandidatesUpdated(Object,Z)Z`,
  `Laeos;->ah` calls `trySupplyNativeCandidatesFromDelegate(Object,I)Z`, and
  `Lafae;->onStartInputView` / `onWindowHidden` / `ramblerBanglaAtMentionSelection` carry the IME
  hooks.
- `RamblerSwiftKeyStripRecase` / `RamblerSwiftKeyStripCase` ship in `classes9.dex` (11 methods).
  They were briefly inert: the strip gates on `RamblerSwiftKeyStripCase.currentShiftCaseMode()`
  and nothing on 18.8.1 called `setShiftCaseMode` with Title or UPPER. The missing jason side is
  now ported as the `SwiftKey Mode` patch: its entry hook sits in `Lafae;->ay(Ladan;)Z` (Gboard's
  `handleEvent`), forwards every soft-key event through `GboardShiftDeleteRuntime.remapInput` to
  `GboardSwiftKeyRuntime.onSoftKeyEvent`, and `pushCaseModeToStrip` calls
  `setShiftCaseMode(Object, int)` on the strip class by reflection.
- Still unproven: what the strip actually shows on a device. This is an apply-and-wiring claim.


# SK Tech TV 2.8 — investigation and what shipped

**Stock APK:** `app-release.apk`, 11,994,629 B, sha256 `a7999aab90edf0cda3d2175d7f4bf5eff989eed2ac1a198ef6ecf48c4110f742`
**Package:** `com.live.sktechtv` **2.8 (18)**, minSdk 23, target/compileSdk 36, UNIVERSAL (4 ABI, 16 `.so`)
**Signer:** v2 cert SHA-256 `9ff349c0c047abd68e169980484b43926b6ff2d251a430fe44e3ae3e2930e1d2` = `SK_TECH_SIGNER_SHA256`

**Shipped as** `patches-<version>.mpp` by the release workflow.

| patch (as shown in Morphe) | state | verified how |
|---|---|---|
| **Remove ads and telemetry** | **default on** — this is the one to use | applied to the real APK; injected code read back out of `classes2.dex` |
| **Keep playback controls hidden** | default off, experimental | applies; `auto_show="false"` on the main player read back from the output APK |
| **Pin favourite categories** | default off, experimental | applies (needs the bundled extension); nine hooks read back from the output dex, including the four list writes that a reload goes through |

Both experimental patches were **broken** before this round — see §2. Pin categories has since been
run on a device (that is where the reload bug came from) and the reload fix is verified in the
output dex; hide-playback-controls still has not been watched in action. Neither is default.

2.7 support is gone: `COMPATIBILITY_SK_TECH_TV` now lists only 2.8/18, and every version gate in the
sktech and tvremote sources checks 2.8/18.

---

## 1. What 2.8 actually changed

2.8 is **re-obfuscated** relative to 2.7: obfuscated class and method names are not stable between
releases, so every anchor was re-resolved by string xref + prototype, never by remembered name.

### 1.1 Fingerprints (19 objects in `Fingerprints.kt`)

Evaluated with `tools/re/eval_smali_fingerprints.py` against a baksmali dump of the 2.8
`classes.dex` — **19/19 match** after the four fixes below.

| fingerprint | 2.7 | 2.8 |
|---|---|---|
| ParseAppConfig | `sc.b.s(Context, ProApplication, JSONObject)mc.a` | **`sc.b.v`** (same prototype) |
| LaunchExternalAd | `sc.b.w(Context)V` | **`sc.b.z(Context)V`** |
| PlayerActivityExitUpdateCheck | `PlayerActivity.w()` + `if-eq` | same method, **`if-le`** |
| OpenPlayerOrSupportGate | `jc.j.T(h.j, String, String, I, Z, Z)V` | **`jc.i.V`** (same prototype) |

The opcode change is systematic, not a one-off: 2.8 compares "remote version" against "installed
version" with `if-le` (update only when the server version is strictly newer) where 2.7 used
`if-eq`. Both places matter: `SplashActivity.A()` now reads

```
iget v0, v0, Lmc/a;->r:I          # remote app_version
iget v1, p0, SplashActivity;->X:I # installed versionCode
if-le v0, v1, :cond_63            # :cond_63 = launch MainActivity/TvActivity + finish
```

so the `bypassUpdateGate` edit (`goto :cond_63`) is still correct, but the *scan* that finds the
branch had to stop looking for `if-eq` — it now accepts any two-register comparison.

### 1.2 The config sanitizer had three real breaks, not just renames

The ad patch injects code at the end of the `app.txt` parser. Three things in that injected code
did not survive 2.8:

1. **The application singleton moved `I` → `J`.** `ProApplication;->I` is now a `List`; the
   singleton is `J`. The old `sget-object v1, ProApplication;->I:Lcom/live/sktechtv/app/ProApplication;`
   is not a valid field reference at all — dexlib2 would have emitted a broken dex.
2. **`sc.b.j(Context)` changed return type.** It returns the `SharedPreferences` itself now, not its
   `Editor`, so `.edit()` has to be taken explicitly. Nothing else in the injected block changed.
3. **The mirrored message moved.** `message`/`message_url` are mirrored into `ProApplication.F`/`G`
   in 2.8; 2.7 used `E`/`F`. `mc.a.d`/`e` are still `message`/`message_url`.

The `mc.a` field map itself is unchanged (`h` banner_ad, `i` banner_ad_action, `j` start_ad,
`k` start_ad_action, `n` supportAd, `d` message, `e` message_url, `r` app_version) — verified by
reading the 2.8 parser instruction by instruction, so the sanitizer's field writes stay as they were.

The bypass constant went `0x11` → `0x12` (versionCode 17 → 18).

### 1.3 Resources are AndResGuard-obfuscated

There is **no `res/layout/`** and **no `res/values/public.xml`** any more. Layouts are flat,
renamed files under `res/`: `layout/activity_player` is `res/zQ.xml`, `layout/player_controller` is
`res/MX.xml`, `layout/player_floating_controls` is `res/CJ.xml`. The resource *keys* survive, and
inside a decoded layout an id reads `@0x7f0a0244`, not `@id/player_view`.

Consequences, all fixed:

* `HidePlaybackControlsPatch` hard-coded `res/layout/activity_player.xml` → now resolves by key.
* TvRemote's guard read `res/values/public.xml` (gone) and compared `@id/name` strings (never
  matches now) → now compares resource ids.
* A decoded reference is `@0x7f0a0244`; comparing it to `"@id/player_view"` is always false, so the
  old guard would have rejected the stock APK even if the files had still been there.

Helper: `sktech/ArscPaths.kt` (`Res.id`, `Res.idOrNull`, `Res.findLayout`, `Res.containsId`), built
on the patcher's own `context.resourceIds` table rather than a hand-rolled ARSC parser.

### 1.4 New in 2.8

* **`TvActivity`** — a new activity. `SplashActivity.A()` picks `TvActivity` when
  `ProApplication`'s `is_tv` flag is set, otherwise `MainActivity`. `SplashActivity` still declares
  `LEANBACK_LAUNCHER`, so the TV entry point is intact.
* **The category adapter was merged.** 2.7 had a dedicated category adapter `gc.c` (list in field
  `f`, bind `gc.c.d(Lo4/z0;I)V`). 2.8 has **one multi-view-type adapter `g4.m`**: view type 1 is the
  category grid (holder `gc.b`, model `mc.b`), view type 2 is a list of `mc.e`. `gc.c` no longer
  exists.
* **The player grew two calls.** `PlayerActivity.F()` (fullscreen toggle) is 74 instructions, was
  72: each branch now calls `sc.b.A(...)` / `sc.b.p(...)` for TV/phone orientation bookkeeping.

---

## 2. The two experimental patches

You were right that these are the weak ones, and the doubt turned out to be well placed — both were
**broken** in a way that only surfaced once they were actually run against the real APK. Both are
fixed and now apply, and what they inject has been verified in the output dex/XML. Neither has been
watched on a device, so both stay off by default. The investigation below is kept because the two
bugs are the kind that will come back in 2.9.

### 2.1 Hide playback controls

**It never worked — on any version.** The patch located the player layout by scanning for
`android:id == @0x7f0a0244`, but the patcher's layout decoder prints **symbolic** references
(`@id/player_view`, `@layout/player_controller`), never raw hex. The scan therefore never matched,
and because the failure only raised on a *missing* layout, releases up to this one would have failed
at patch time with "Could not locate the activity_player layout". The guard was a coin that always
came up tails.

Fixing the comparison alone was not enough: 2.8 has **two** `PlayerView`s carrying the same
`@id/player_view` — the main one in `res/zQ.xml` (controller `player_controller`) and the floating
one in `res/ad.xml` (controller `player_floating_controls`). Whichever the scan reached first won,
and it was the floating one, so the patch refused with "Unexpected main-player controller layout".
`Res.findLayout` now takes an `accept` predicate and the caller discriminates on
`controller_layout_id`.

**Verified in the output APK:** `res/zQ.xml` → `auto_show="false"`, `res/ad.xml` →
`auto_show="true"` (untouched), plus the two `PlayerView.b()` hooks at the two `return-void` sites
in `PlayerActivity.F()`.

**Still experimental:** nobody has watched a stream with it. 2.8 added `sc.b.A()` / `sc.b.p()`
orientation bookkeeping into the branches the hooks sit in, and the sink is media3's own
`PlayerView.b()`.

### 2.2 Pin favourite categories

**Static state: rewritten, but with a new risk.** The anchors were re-derived for the merged
adapter:

| role | 2.7 | 2.8 |
|---|---|---|
| payload parser | `lc.f.V(JSONArray)` | **`lc.f.W(JSONArray)`** |
| list write | `iput-object, Lgc/c;->f` (on the adapter) | **`iput-object, Llc/f;->w0`** (on the fragment) |
| row bind | `gc.c.d(Lo4/z0;I)` | **`g4.m.e(Lo4/z0;I)`**, filtered by `checkCast(Lgc/b;)` |
| adapter ctor | `gc.c.<init>(Context, Llc/e, ArrayList, Z)` | **`g4.m.<init>(Context, Llc/e, ArrayList)`** |
| extension profile list field | `f` (was the list) | **`g`** |

The last row is the dangerous one. On 2.7 the adapter's `f` *was* the list. On 2.8 `g4.m`'s `f`
holds the click listener, so a straight rename would have written a `List` into a field the bind
casts to a listener — a crash on the first reorder, not a silent mis-sort. The extension profile
(`Pins.java`, `PROFILE_SKTECH`) now names `g`, which is the authoritative list: the fragment only
stores its parse in `lc.f.w0` and hands that to the constructor, which copies it into `g`.

**Why it was failing, and the fix:** it required `extensions/playfy.mpe`, and the file has to be
*inside* the `.mpp` under `extensions/` — next to it is not enough. It is now built into both
bundles (49 stub classes + `Pins.java`, d8 `--min-api 24`). With it present the patch applies.

**The reload bug (found on a device, fixed in this build).** Pinning worked, survived a restart,
and then came apart on a reload: every pinned category snapped back to the provider's order. The
cause is that SK Tech 2.8 never calls `submitList`. Four places replace the adapter's list by
assigning a fresh `ArrayList` straight to `g4.m.g` and asking for a redraw:

| site | when it runs |
|---|---|
| `lc.f.W(JSONArray)` | first parse, cold open |
| `lc.f.U(String)` | search box **and provider refresh** - the reload path |
| `lc.f.U(String)` (2nd write) | same method, the "nothing matched" branch |
| `lc.e.d(k,String)` | the view-model handing over a new payload |
| `g4.m.<init>` | the adapter building itself (covered by `primeAdapter`) |

Only `W` was hooked, which is exactly the reported behaviour: a cold open sorted (it goes through
`W`), a reload did not (it goes through `U`). The patch now walks the whole dex for every
`iput-object …, g4.m->g` and hooks all of them - and refuses to build if that set changes from the
five audited sites, rather than sorting some reload paths and not others.

**Verified in the output APK:** `onSubmitForWrite` immediately precedes all four stores (two in
`U`, one in `W`, one in `lc.e.d`), the original `onSubmitListTyped` hook is untouched in `W`, and
the sort/`rememberBaseOrder` logic was replayed offline against reshuffled, added and unpinned
category lists - pins stay in pin order at the top, unpinned rows keep the provider's new order,
and a list with nothing pinned comes back as the app's own array.

**The whitespace bug (second device report, fixed in this build).** After the reload fix, a cold
start still showed only the pinned cards that fit the first row, while a reload showed all of them.
A logcat pinned it exactly:

```
prime: sorted before first draw, 89 items, wrote=true, base=89, first=Family Full House…
fold: pin 'ZEE FIVE' -> 'ZEE FIVE ' (category renamed)
fold: pin 'FC LIVE'  -> 'FC LIVE '  (category renamed)
onSubmit: 89 items, pinned=5, sorted=true, first=Family Full House……
```

The first item after sorting was not a pin, because two pins matched no row — and the fold that
repaired them only runs on a *submit*, which a cold open does not take. The root cause was in
`load()`: it called `.trim()` on every saved id. On these apps the identity **is the label**, and a
provider label can legitimately end in a space (`"ZEE FIVE "`), so the saved pin could never equal
its own row:

1. cold start: trimmed pin `ZEE FIVE` vs row `ZEE FIVE ` → no match → not sorted, and (cold open)
   the fold never runs;
2. reload: the fold repairs the pin and saves `ZEE FIVE `;
3. next cold start: `load()` trims it back off → back to step 1, forever.

Three changes, all in the extension:

* `load()` no longer trims identities — only `\r`/`\n` are stripped, so a file with line breaks
  still parses and a trailing space survives;
* every pin test goes through `isPinnedId`, which accepts an exact match or one whose
  letters-and-digits-only form matches (`"ZEE FIVE "` == `"ZEEFIVE"`), so a pin cannot vanish for
  a difference the user cannot see. Digits are kept, so `Star 1` and `Star 2` stay apart;
* `healPinSpelling` rewrites a saved pin to the exact label the app is showing and saves it, which
  ends the fold-on-every-launch loop instead of papering over it.

**The `JTV+` / `JTV` collision (third device report, fixed in this build).** The whitespace tolerance
above compared "letters and digits only", so it erased punctuation too: `JTV+` and `JTV` both
collapsed to `jtv`. Pinning one pinned both, and both wore the marker while only one sorted into the
pinned group. Punctuation is part of a channel name, so that tolerance is now whitespace-only:
`ZEE FIVE ` still matches `ZEE FIVE`, and `JTV+` is never `JTV`. On top of that, a pin key shared by
two rows is treated as unattributable — the marker is withheld rather than guessed, and
`healPinSpelling` refuses to rewrite a pin onto a spelling another saved pin already owns.

`settle` also stopped giving up on cold open: it previously returned "no view attached" because
the adapter is handed the activity's *context*, not a view, at construction; it now posts with
`Handler(Looper.getMainLooper())` and checks the drawn order once the screen has laid out.

**Still experimental:** the extension writes `g4.m.g` then requests a redraw. `g4.m` is
a `packed-switch` on `d` whose default branch is view type 1 (categories) and whose `:pswitch_*`
branches are other holder types, so a global notify re-binds every visible row of both view types.
Only a device can answer for that, and how the long-press menu behaves on a real remote is
untested.

### 2.3 Stock APK, and the run that used to be missing

The APK is not a problem: `https://sktech.site/` links
`https://pub-04ed6e67b51d4189a1d09ce977838f78.r2.dev/app-release.apk` directly (Firestick Downloader
code **6985536**). That fetch is 11,994,629 B,
sha256 `a7999aab90edf0cda3d2175d7f4bf5eff989eed2ac1a198ef6ecf48c4110f742` — byte-identical to the
build this investigation was measured against. Ignore the pixeldrain mirror; it is captcha-walled.

End-to-end runs against that APK, all exit 0:

| configuration | result |
|---|---|
| ad patch only (the default) | 2.7 s, output 12,107,564 B |
| all four patches + marquee | 89.9 s, output ~12.14 MB |
| hide playback controls alone | applied, `auto_show="false"` verified |
| pin categories alone | applied, five hooks verified |
| improve TV playback controls alone | applied, four hooks + five helpers verified |

The two patches that used to report `ERROR: Failed:` now report `INFO: Applied:` in the same runs.

---

## 3. The marquee

`Remove ads, telemetry & restrictions` grew two options, so the banner lives in the patch that
stays on:

* `marqueeOn` (boolean, default **false**)
* `marqueeText` (string, default `Patched with Morphe`)

With `marqueeOn` on, the sanitizer writes your text into `mc.a.d`, `mc.a.e` and
`ProApplication.G` instead of blanking them; `ProApplication.F` is still blanked. Off, behaviour is
exactly what it was — the strip shows nothing.

The text is escaped for a smali string literal (quote, backslash, `\n`, `\r`, `\t`, other control
characters), and the injected block was assembled with smali 2.5.2 to prove it is valid dex.

**Option-key gotcha, already worked around:** the desktop infers a string option's widget from its
key and title, and `banner` is one of its *image* keywords — a key named `marqueeBannerText` is
offered as a file picker. That is why the keys are `marqueeOn` / `marqueeText`. Do not put `image`,
`wallpaper`, `banner`, `logo`, `folder`, `mipmap`, `drawable`, `icon`, `path`, `file`, `png` or `jpg`
in either key or title.

---

## 4. Rebuild and re-verify

The extension must be packaged *inside* the `.mpp`; `--resources` points at a directory that
contains an `extensions/` folder.

```bash
./gradlew :patches:build     # builds patches-<version>.mpp with playfy.mpe inside
```

Apply it. **`-O` binds to the patch group *before* it**, so options go ahead of the `-e` they belong
to; the other way round they are handed to whichever patch precedes them and are silently dropped:

```bash
J=/var/tmp/mpp-toolchain/jdk/bin/java
$J -jar /var/tmp/mpp-toolchain/morphe-desktop-2.1.1-all.jar patch \
  --patches=releases/sk-tech-tv-2.8-noads.mpp \
  -O marqueeOn=true -O 'marqueeText=Your text here' \
  -e "Remove ads, telemetry & restrictions" \
  --unsigned -o out.apk app-release.apk
```

Expect `INFO: Applied: Remove ads, telemetry & restrictions` and `Patching took 2.7 seconds`.

Two verification gotchas worth keeping:

* patched classes are written to **`classes2.dex`** (the ad patch) and **`classes3.dex`** (the pin
  extension) — baksmali `classes.dex` alone and you will find nothing;
* the sandbox runs under `LC_CTYPE=POSIX`, which mangles non-ASCII option values *on input*. Run
  with `LANG=C.UTF-8 LC_ALL=C.UTF-8` when testing non-Latin marquee text.

`--app sktech,tvremote,cricz,playz,crexify` builds `releases/sk-tech-tv-bundle.mpp` (16 patches, 12
options, all four packages load). That is the only bundle that contains
`Improve Android TV playback controls`; the sktech-only one does not.

## 5. Version gates touched

| file | change |
|---|---|
| `shared/Constants.kt` | target 2.7/17 → **2.8/18**, description "build 18" |
| `sktech/PinCategoriesPatch.kt` | gate → 2.8/18 |
| `sktech/HidePlaybackControlsPatch.kt` | gate → 2.8/18 (twice) |
| `tvremote/TvRemotePatch.kt` | `Spec("com.live.sktechtv","2.8","18", …)`; ids now matched symbolically; the 72-instruction size guard for sktech is gone (2.8 is 74 stock / 76 patched, and the structural checks already pin the shape) |

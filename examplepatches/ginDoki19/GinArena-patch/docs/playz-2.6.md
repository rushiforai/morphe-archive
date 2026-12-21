# PlayZ TV 2.6 — what changed and how we patch it

**Stock APK:** `playz-2.6.apk`, 24,490,639 B, sha256 `42bcbc8d35d4590dcf2f355a333665b4787d25decba1591377bfef341b88c493`
**Package:** `com.playz.tv` **2.6 (10)**, minSdk 23, UNIVERSAL (4 ABI, `libmvprotect.so` on all four)
**Signer:** v2 cert SHA-256 `05ecca660d7656ce2c65a878c9e49a169558c2a44976f26c369393eccf9dc44b` = `PLAYZ_TV_SIGNER_SHA256`

**Shipped as** `playz-v3.0.0-261218-1343.mpp`, 75,026 B, sha256 `609fad1a853dc6d31d7a85fe2ec00180c18b5f6f50a2331e1b8b5eb2ac71da76` — a **dev release**: it is expected to be refined in future rounds, not treated as final.

> **Runtime verification status — read this first.**
> Only **`arm64-v8a`** and **`armeabi-v7a`** have been run on physical devices and observed
> working end to end. `x86` and `x86_64` carry the same native-site patch, byte-diff against
> stock exactly as intended and pass the static gate, but **no x86 device has ever run them** —
> treat those two ABIs as unverified until a device run says otherwise.

| patch (as shown in Morphe) | state | verified how |
|---|---|---|
| **Remove ads & restrictions** | **default on** — the one to use | applied to the real APK; injected helpers read back out of `classes2.dex`; native sites byte-diffed per ABI; `tools/audit_poison.py` GATE PASS (exit 0, calibration 4/4); **device runs on arm64-v8a + armeabi-v7a** |
| Remove push notifications (option on the same card) | default on | manifest permissions stripped when on; `PushService.c/d` return-void in the dex half — read back from the output APK |

Version support: **2.6 (build 10) only.** This pre-release ships exactly one PlayZ patch —
`Remove ads & restrictions`. The older PlayZ-only patches (`ClearSearchOnNavigation`,
`HidePlaybackControls`, `PinCategories`, and the tvremote hook that depended on them) were
removed from dev together with their compatibility entry; nothing else targets PlayZ.

---

## 1. What 2.6 actually changed

2.6 is not a rename-only bump. Four things matter for patching:

### 1.1 `libmvprotect.so` is now the integrity enforcer

`JNI_OnLoad` (per-ABI) verifies the install, registers ~60 nativised methods — much of the
activity lifecycle — then spawns a watchdog pthread. Every kill path funnels into one suicide
routine that ends in `exit_group(173)`. On an APK patched the naive way (or re-signed without
touching this library) the verify fails and the device shows the signature symptom:

```
Zygote ... exited cleanly (173)   — 162 restarts in 38 s, no FATAL line anywhere
```

That is the crash class this patch exists to remove. The173 rewrite also hides real startup
failures (see the crash-handler belt in §2.2).

### 1.2 The splash and config entry moved into native

Before 2.6, `SplashActivity.onCreate` and the `ed.f.v` JSON config parser were Java bytecode and
could be fingerprinted and edited directly. In 2.6 both live in `libmvprotect.so`
(`SplashActivity`/`ProApplication` are "native now"), so:

* there is no `SplashActivity.onCreate` bytecode to branch around — the Android 13+
  `POST_NOTIFICATIONS` prompt edit from older builds is simply gone (the manifest half removes the
  permission, the system auto-denies the undeclared request, no dialog appears);
* `ed.f.v` cannot be fingerprinted at all — the scrub has to hook the two remaining Java
  config-response handlers instead (§2.1).

### 1.3 Firebase stays in the manifest

The old patch stripped the Messaging components in the same pass as the Java startup code.
2.6's startup waits on a Firebase task from *native* code — cutting the components leaves the
native splash waiting forever (a blank hang, seen on device). So the manifest patch removes
only `POST_NOTIFICATIONS` and `c2dm.permission.RECEIVE` (both gated by the push option);
`PushService`, `ComponentDiscoveryService` and the RemoteConfig registrars stay, while
`PushService.c/d` are neutralised in the dex half so delivery is dead either way.

### 1.4 Everything is re-obfuscated

Old anchors do not carry over. All ten fingerprints in `Fingerprints.kt` were re-resolved
against the 2.6 `classes.dex` by string xref + prototype, not by remembered name:

| fingerprint | resolves to (2.6) | role |
|---|---|---|
| `PlayZPxClinitFingerprint` / `PlayZPxCheckFingerprint` / `PlayZPxAppFingerprint` | `Px` class | anti-tamper bridge (`System.loadLibrary("native-lib")`, signer self-test, native config decoder) |
| `PlayZNcConfigResponseFingerprint` | `nc/n.b` (PlayerActivity) | config-response parse — scrub hook #1 |
| `PlayZSplashConfigResponseFingerprint` | `ac/g.b` (SplashActivity) | config-response parse — scrub hook #2 |
| `PlayZLaunchExternalAdFingerprint` | data-helper `launchExternalAd` | external-ad launch path |
| `PlayZTelegramDialogFingerprint` | telegram dialog | promo dialog gate |
| `PlayZPushMessageFingerprint` / `PlayZPushTokenFingerprint` | `PushService` methods | push delivery / onNewToken |
| `PlayZCrashHandlerFingerprint` | `za/q` | process-wide uncaught-exception handler |

---

## 2. How the patch works

Three patch objects ship inside one Morphe option card, plus one shared boolean option:

```
playzRemoveAdsAndPopupsPatch  (bytecodePatch)   ← the card, default on
  ├─ removePushNotificationsOption              ← "Remove push notifications", default on
  ├─ dependsOn playzPushAndManifestPatch        (resourcePatch — manifest half)
  └─ dependsOn mvprotectWatchdogPatch           (rawResourcePatch — native half)
```

### 2.1 DEX — `playzRemoveAdsAndPopupsPatch`

1. **Idempotency guard.** Stock `Px.<clinit>` is `const-string "native-lib"; loadLibrary`;
   the patch replaces it with `return-void`. A one-instruction body is the positive evidence
   the APK is already cleaned, so re-running (or re-patching an output) is a no-op instead of
   a fingerprint abort.
2. **Anti-tamper neutralisation.** `Px.check` returns immediately (the fatal signer self-test
   never runs from Java); `Px.app` is ported to pure Java with the stock transform/decryption
   parameters as fixed constants, so encrypted server payloads decode exactly like stock under
   any signing certificate — empty byte array on failure, never throws.
3. **Config scrub pipeline.** `ed.f` gains two static helpers:
   * `ginScrubJson` — called *before* the JSON parse in both `nc/n.b` and `ac/g.b`, blanking
     the ad/push keys server-side before they ever land in the POJO;
   * `ginSanitize` — called *after* the store, blanking `yc.a` fields
     `h,i,j,k,p,q,w` and the `ProApplication` banner pair `J,K`, so the marquee banner is dead
     before any `PlayerActivity.onCreate` reads it.
4. **Entry injection.** Writes `tv_external_ad_enabled=false`, `external_ad_enabled=false`,
   `external_ad_url=""`, `external_ad_repeat_after=0x7fffffff` (+ apply) on the config path.
5. **Dead promo paths.** launch-external-ad, telegram dialog and push message/token bodies
   replaced with clean `return-void`.
6. **`c/o` guard + crash belt.** A null-guard on `Lc/o;`, and an unconditional `Log.e` of the
   throwable at the top of `za/q.uncaughtException` — without it the mvprotect suicide routine
   rewrites the exit code to 173 and the real startup failure never reaches logcat (this belt
   is what made the early 173 loops diagnosable at all).

### 2.2 Manifest — `playzPushAndManifestPatch`

Runs only when the push option is on: removes `POST_NOTIFICATIONS` and
`com.google.android.c2dm.permission.RECEIVE`. Firebase components deliberately stay (§1.3).

### 2.3 Native — `mvprotectWatchdogPatch`

A `rawResourcePatch` over `lib/*/libmvprotect.so` applying per-ABI byte sites
(`MVPROTECT_WATCHDOG_SITES`). Categories, identical in intent across ABIs:

| category | what it does |
|---|---|
| spawn site | the single `pthread_create` in `JNI_OnLoad` → NOP (registration runs before it; a "failed" spawn just clears a flag) |
| suicide entry | raw-syscall `exit_group(173)` routine → stubbed to `ret` (before anything is pushed) |
| thread `start_routine` | watchdog loop entry → stubbed to `ret` |
| `die_with_code` wrapper | error-exit chain entry → stubbed to `ret` (keeps the stack untouched on every now-unreachable entry) |
| verdict gates | every conditional/unconditional branch into the abort+die cold blocks → NOP, or redirected to the paired continue target when a plain NOP would merge two arms (7 sites on arm64) |
| canary compare | `__stack_chk_fail` fail-arms → made advisory (mid-fn gate NOP, tail gate rewritten to branch straight to the shared epilogue) |

Site counts as shipped:

| ABI | sites | runtime-verified |
|---|---|---|
| `armeabi-v7a` | **38** | **yes** — device runs green |
| `arm64-v8a` | **59** | **yes** — device runs green (see §4) |
| `x86` | 1 | **no** — static only |
| `x86_64` | 1 | **no** — static only |

**arm64 note (crash-46).** The first arm64 site set (48) left 11 verdict gates that branch to
`0x25AF4` — the `bl die` *call itself*, 4 bytes past the abort at `0x25AF0` — unpatched. With
the suicide stubbed to `ret`, a taken gate fell straight out of `bl die` into the next
function's prologue carrying the gate's `x0` as a garbage object pointer
(`strb [x20]` with `x20=0xdd`, pc `0x86170`, ~70 ms after process start). Those 11 gates are
NOP'd in the 59-site set; after them the whole abort+die block is unreachable. Any future
arm64 site work must scan for **both** die-block entry points with a parser that handles
`cbz/cbnz/tbz/tbnz` operand forms.

---

## 3. Version gates touched

* `shared/Constants.kt` — `COMPATIBILITY_PLAYZ_TV_26` (2.6 / versionCode 10, minSdk 23,
  `PLAYZ_TV_SIGNER_SHA256`) is the sole PlayZ compatibility; the older entry and the patches
  that used it were removed from dev.
* `patches-list.json` — the PlayZ "Remove ads & restrictions" entry now targets
  2.6 / build 10 on all four ABIs and carries the `removePushNotifications` option; the README
  table row is regenerated from it
  (`python3 .github/scripts/generate_patches_readme.py ginDoki19/GinArena-patch dev patches-list.json README.md`).
* No other version gates: the patch either resolves its 2.6 fingerprints or aborts — no other
  PlayZ version is targeted, by decision.

---

## 4. Runtime verification

| ABI | evidence |
|---|---|
| `armeabi-v7a` | device-green through the 1117 fix (dispatchKeyEvent block left byte-identical to stock) and still byte-identical in 1343 — same lib sha256 `5d4c94c77fdb9c57…` across 1117 → 1304 → 1343 |
| `arm64-v8a` | 1117 hung in the exit-173 loop → 1304 added the first 48-site set (loop gone, then crash-46, §2.3) → **1343 (59 sites) runs smooth on device** |
| `x86`, `x86_64` | never run — static verification only (gate + byte-diff) |

Static gate for every ship: `python3 tools/audit_poison.py <out.apk>` must exit 0
(1343: `sites=38`, stubs `e45c`/`e8ff0`, corpus A1=367 / A2=926, calibration 4/4).
Re-applying the mpp to its own output is a byte-identical no-op (all four libs +
`classes.dex`/`classes2.dex` unchanged).

---

## 5. Rebuild and re-verify

```bash
# build
MPP_REPO=$PWD bash tools/build_mpp.sh --app playz
# → releases/playz-v3.0.0-<YYMMDD>-<HHMM>.mpp

# apply
java -jar morphe-desktop.jar patch -p=<mpp> -o=out.apk playz-2.6.apk

# gate
python3 tools/audit_poison.py out.apk          # must exit 0

# native site audit: changed words vs stock must equal the site set exactly
#   v7a 38 / arm64 59 / x86 1 / x86_64 1  (word-diff of lib/*/libmvprotect.so)
```

Device proof is not optional: the static gate has never been sufficient on its own — every
arm64 failure in this round (exit-173 loop, crash-46) passed the gate and failed on hardware.

---

## 6. Second patch — Hide playback controls at stream open (2.6 port)

The original version of this patch edited `PlayerActivity.H()V` directly. In 2.6 the whole
PlayerActivity shell went native, so the 2.6 port splits the same feature across the two
places that survived:

* **Resource half** (`startupControllerPolicy`) — sets `app:auto_show=false` on the main
  `androidx.media3.ui.PlayerView`. 2.6 is AndResGuard-obfuscated: `res/layout/activity_player.xml`
  is a per-build name (`res/zQ.xml` in this build) and references decode as raw ids, so the
  layout is located by content via `Res.findLayout` (id `player_view` = `0x7f0a026b`,
  disambiguated by `controller_layout_id` = `layout/player_controller` = `0x7f0d00b4`).
  Already-`false` is treated as the re-patch marker, not a refusal.
* **Bytecode half** (`hidePlaybackControlsPatch`) — `PlayerActivity.H` is `native` (no dex
  body), so the hide lands on its **only Java call site**: the fullscreen button case in
  `nc/p.onClick` (`:pswitch_1ea`). After `invoke H()` it inserts
  `iget-object v0, v5, PlayerActivity;->e0:PlayerView;` + `invoke-virtual {v0}, PlayerView;->b()V`.
  Guards: `H` must be native, `PlayerView.b` must be the known 4-instruction shape
  (`D:Ll4/q;` → `g()V` — `Ll4/r` was renamed to `Ll4/q` in 2.6), exactly one `H()` call, the call is
  followed by a non-branch-targeted `return-void`, receiver not in `v0`.

`PlayerView.b()` itself stayed Java, and `PlayerActivity.e0` kept its original name and type —
those two facts are what make the call-site design possible.

Verified on the built output (`playz-…-1624.mpp`): `auto_show=false` in `res/zQ.xml`, the
two-instruction insert present exactly once after `invoke H`, loader reports 2 patches /
1 option, signature OK, gate PASS. **Device-verified after dev.4**: controls hidden on
stream open, re-hidden on fullscreen toggle, no crash on the toggle path, controls still
reachable on demand.

---

## 7. Third patch — Pin favourite categories to the top (2.6 port)

Same five hooks as the original, with one redesign: `ProApplication.onCreate` is native in
2.6, so the once-per-process init no longer has a dex body to edit. The patch now **adds** a
`protected attachBaseContext(Context)` override to `ProApplication` (adding new Java methods is
unaffected by nativization): `super.attachBaseContext` first (ContextWrapper installs the base
Context), then `Pins.init(base)` + `Pins.useProfile(2)`. The method's presence doubles as the
re-patch no-op marker.

Hooks 2–5 are unchanged from the original design and were re-verified against the 2.6
disassembly:

| # | Anchor | 2.6 state |
|---|---|---|
| 1 | `ProApplication` entry | `onCreate` **native** → added `attachBaseContext` (verified: super → init → useProfile(2) → return) |
| 2 | `oc/b.<init>(Context,String,String)` | Java; super `<init>` at index 0 → `seeAdapter(this)` inserted after it (via `addInstructionsAfterSuperInit`, the Uninitialized-This guard) |
| 3 | `oc/b.h(List)` | Java; `.registers 3`; `onSubmitList` at index 0, result replaces `p1` (no frame widening) |
| 4+5 | `oc/d.e(t4.w0,I)` | Java; `.registers 10`; category branch = `check-cast p2, Lyc/b;`@433 then `check-cast p1, Loc/c;`@453; title `setText` receiver `v0` ≤ 15; `bindRow(p1,p2)` after both casts, `decorate(view)` after the setText |

Extension: `extensions/playfy.mpe` (the shared `Pins` module) is bundled into the mpp from the
build's `--resources` dir; the PlayZ profile inside it (`"xr","a","a","d","u","v","g"`) is
unchanged. Verified on `playz-…-1652.mpp` → `out1652.apk`: loader 3 patches / 1 option, all
five hooks present in the output dex, `auto_show=false` retained, signature OK, gate PASS.
Device check pending (pin/unpin/reorder + relaunch persistence, plus no crash at cold start
from the new `attachBaseContext`).

## 8. Fourth patch — Clear search on navigation (2.6 port)

Ported from the original implementation that shipped with the earlier PlayZ line; every
anchor was re-verified against the 2.6 disassembly and turned out to be **byte-identical**
(the only earlier confusion was path-guessing: `Luc/f;` lives at `uc/f.smali`).

| # | Anchor | 2.6 state |
|---|---|---|
| 1 | `k1/a0.a()V` back dispatch | packed-switch over activities; the `MainActivity` case (`:pswitch_78`) holds the **single** `invoke-virtual {v0}, MainActivity;->w()V` (registerC == 0) → replaced with `ginIssue81Back(MainActivity)` |
| 2 | `uc/f.R()Z` category back | `invoke-virtual {v0}, Luc/i;->R()Z` @idx, `move-result v0` @+1, `const/4` @+2, `if-nez` @+3 → `ginIssue81Category(Luc/f;Z)` inserted at +2 |
| 3 | `vc/c.b(I)V` navigation | `Lk1/a;-><init>(Lk1/h0;)V` (exactly 1) followed by `const/4` → `ginIssue81Nav(Lvc/c;)` inserted after the ctor |
| 4 | fields/methods | `MainActivity.f0:SearchView`, `MainActivity.e0:MenuItem`, `ProApplication.v:Lh/i`, `uc/f.u0:ProApplication`, `vc/c.c:Lh/i`, `SearchView.p(CharSequence)`, `MainActivity.w()` (native, caller-side only) — all unchanged |

Four static helpers are added to `MainActivity`: `ginIssue81Clear(h/i)` (clear query +
collapse action view), `ginIssue81Back` (keyboard-aware Back: hide IME first, then close
search, else navigate), `ginIssue81Category`, `ginIssue81Nav`. The `ginIssue81*` marker set
doubles as the re-patch no-op guard. `w()` is native in 2.6, but only the *call site* is
replaced, so nativization does not matter.

Verified on `playz-…-261219-0222.mpp` → `fix.apk`: loader 4 patches / 1 option, all three
hook sites + 4 helpers present in the output dex, pin/hide hooks intact, invokecheck
175,485 invokes / 0 mismatches, poison gate PASS, v2 signature verified (baseline parity
with the device-tested pin build). Device check pending (Back semantics: keyboard first,
then close; query cleared on screen change; search cross still works).

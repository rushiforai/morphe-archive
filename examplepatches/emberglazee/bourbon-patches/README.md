# 🧩 Bourbon Patches

Community Morphe patch bundle for five Android apps:

- **[NetMonster](https://www.netmonster.cz)** (`cz.mroczis.netmonster`) — unlocks NetMonster Premium
  (ad-free interface, unlimited band locking, real-time tower location, coverage databases and
  exports) client-side, bypasses the Play/PairIP license check, and offers an optional Google Maps
  API key override. No Adapty account is created and no subscription is ever registered.
- **I Love Crosswords** (`com.sgg.mega`, Second Gear Games) — removes every ad path (AdMob
  interstitial + rewarded, UMP consent, SGG cross-promo house ads), turns the rewarded-ad button
  into an instant free coin + token grant, and rewires the coin/token pack purchase to credit the
  full pack instantly without Google Play Billing.
- **SD Maid SE** (`eu.darken.sdmse`) — unlocks Pro features in both the GitHub FOSS build (local
  honor-cache entitlement) and the Google Play build (Play Billing entitlement). No purchase or
  GitHub Sponsors flow is involved.
- **Wplace** (`live.wplace.twa`, the Trusted Web Activity for wplace.live) — spoofs Google Play as
  the install source so the startup "get this app from Google Play" PairIP license check is skipped
  and the patched build launches.
- **Material Capsule** (`com.pryshedko.mtisland`) — unlocks the on-device Pro entitlement (custom
  colours, card and animation controls, full-size player, app search, widgets, gestures) and
  bypasses the license-check-only Play PairIP wrapper so a re-signed build runs.

Unofficial community bundle; not affiliated with NetMonster, Adapty, Second Gear Games, d4rken /
SD Maid SE, Wplace, or Material Capsule. If these apps are useful to you, a purchase through Google
Play funds their development.

### How to use these patches

Click the button below, or manually add this repo URL to Morphe Manager: https://github.com/emberglazee/bourbon-patches

<a href="https://morphe.software/add-source?github=emberglazee/bourbon-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Supported inputs are the stock release packages: a NetMonster APK/split bundle (4.0.4–5.5.0), the
I Love Crosswords 1.0.10 XAPK/split bundle (Morphe merges splits before patching), the official
GitHub FOSS APK or Google Play APKM for SD Maid SE 2.3.0-rc0 (both target the same package/version;
the patch selects the flavor's entitlement class), the Wplace 1.0.33 XAPK/split bundle (Morphe
merges splits before patching), or the Material Capsule 20.8/20.9 XAPK/split bundle (Morphe merges
splits before patching; a merged APK is accepted too).

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.6.0](https://github.com/emberglazee/bourbon-patches/releases/tag/v1.6.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**10 patches** across **5 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**I Love Crosswords**](PATCHES.md#i-love-crosswords-comsggmega) | 3 | `1.0.10` | [`com.sgg.mega`](https://play.google.com/store/apps/details?id=com.sgg.mega) |
| 2 | [**Material Capsule**](PATCHES.md#material-capsule-compryshedkomtisland) | 2 | `20.9`, `20.8` | [`com.pryshedko.mtisland`](https://play.google.com/store/apps/details?id=com.pryshedko.mtisland) |
| 3 | [**NetMonster**](PATCHES.md#netmonster-czmroczisnetmonster) | 3 | `4.0.4`, `5.0.0`, `5.0.1`, `experimental 5.3.1`, `5.4.0`, `5.5.0` | [`cz.mroczis.netmonster`](https://play.google.com/store/apps/details?id=cz.mroczis.netmonster) |
| 4 | [**SD Maid SE**](PATCHES.md#sd-maid-se-eudarkensdmse) | 1 | `2.3.0-rc0` | [`eu.darken.sdmse`](https://play.google.com/store/apps/details?id=eu.darken.sdmse) |
| 5 | [**Wplace**](PATCHES.md#wplace-livewplacetwa) | 1 | `1.0.33` | [`live.wplace.twa`](https://play.google.com/store/apps/details?id=live.wplace.twa) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches `.mpp` file is found in `patches/build/libs/patches-*.mpp`
- Patch the `.mpp` file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📱 Supported app versions

### NetMonster (`cz.mroczis.netmonster`)

| NetMonster version | Status |
|---|---|
| 5.5.0 (build 289) | Patched and field-verified on device |
| 5.4.0 (build 287) | Patched and field-verified on device |
| 5.3.1 (build 286) | Experimental — all fingerprints match the disassembly, no device run |
| 4.0.4 / 5.0.0 / 5.0.1 | Inherited from the upstream-tested range (see Credits); not run against these in this port |

### I Love Crosswords (`com.sgg.mega`)

| I Love Crosswords version | Status |
|---|---|
| 1.0.10 (versionCode 10) | Patched with Morphe Desktop on the stock Play XAPK (all 3 patches apply, dex diff verified); the same bytecode edits were installed on device and field-tested — ads removed, instant rewards, free packs confirmed |

### SD Maid SE (`eu.darken.sdmse`)

| SD Maid SE version | Status |
|---|---|
| 2.3.0-rc0 (versionCode 20300000, GitHub FOSS APK) | Patched with Morphe Desktop: single `const/4` injection verified in `UpgradeRepoFoss$Info.<init>`, re-patch logs a skip and leaves the dex byte-identical |
| 2.3.0-rc0 (versionCode 20300000, Google Play APKM) | Patched with Morphe Desktop and split merge: `const/4` forced value + re-inserted `iput-boolean` verified in `UpgradeRepoGplay$Info.<init>`, re-patch logs a skip and leaves the dex byte-identical |

Both flavors have the same package and version; the patch inspects which entitlement class is present
and targets the matching implementation. Newer app builds are only patchable once an `AppTarget` exists
for their version; Manager will recommend a supported version until then. See *Updating* below, or
open an issue.

### Material Capsule (`com.pryshedko.mtisland`)

| Material Capsule version | Status |
|---|---|
| 20.9 (versionCode 209) | Patched with Morphe Desktop on the stock Play-signed 43-split XAPK (sha256 `f6d37973…f253`): 4 of 10,884 classes changed, re-patch logs skips and leaves the dex byte-identical; installed on Waydroid (Android 13) — no "Unlock Pro" banner, Pro settings open with no paywall |
| 20.8 (versionCode 208) | Patched with Morphe Desktop on the stock Play-signed 4-split XAPK (sha256 `cb77527e…5881`): the same 4-class diff under different R8 names, same re-patch and device result |

### Wplace (`live.wplace.twa`)

| Wplace version | Status |
|---|---|
| 1.0.33 (versionCode 33) | Patched with Morphe Desktop on the stock Play-signed APKPure XAPK: the single `const-string` replacement in PairIP `LicenseClient.performLocalInstallerCheck()` is verified, re-patch logs a skip and leaves the dex byte-identical |

## 🧠 What the patches do

### NetMonster (3 patches)

- **Unlock premium** rewrites three bytecode sites inside the bundled Adapty SDK and license
  repository so the premium entitlement reads TRUE at every write path (including the null-path
  writes the SDK added in 5.5.0), seeds the paid flag in the license repository constructor, and
  pins the "Premium active until" card date a century out. No Adapty account is created and no
  network handshake changes.
- **Bypass license check** makes the third-party (PairIP) license client return immediately from
  its paywall dialog and forced-shutdown routines.
- **Google Maps API key** (optional, empty by default) writes your own key into the manifest. It
  is not required: maps render keyless on the tested builds — Google gates Maps usage by billing,
  not by key validity at render time. Set it only if you want the traffic attributed to your own
  Google Cloud project.

### I Love Crosswords (3 patches)

All three are dex-only edits against 1.0.10 (versionCode 10, minSdk 32, targetSdk 37); the manifest
and resource table are left stock.

- **Remove ads** blocks every ad path: the app's "Monkey NetworkAdManager" (`z70`) interstitial and
  rewarded loaders (`e()` / `f(String)` become `return-void`; the AdMob units are
  `ca-app-pub-6764139555330277/8779443072` and `…/2349766090`), the UMP consent flow (`pn0.e/f`),
  and the SGG "sggads" cross-promo picker (`bu0.a()` returns false, so the remote-config house ads
  are never selected or shown). No ad request is made and the rewarded button stays disabled.
- **Free ad rewards** forces `z70.d()` true (button always enabled) and replaces the rewarded-ad
  show block in `wh2.run()` with a direct call to the game's real reward callback (`x23.b`), skipping
  the ad video and the `RewardItem`. Each tap credits 25 tokens (currency 1) and 25 coins
  (currency 0) and refreshes both HUD counters. Depends on *Remove ads*.
- **Free coin & token packs** replaces the billing entry `cb.h(String)` with a direct call to the
  purchase-success callback `cb.c(0, …)`. Every store pack button credits its pack instantly and
  repeatedly through the game's own success path (sets `hadIAP`, updates balances, shows the success
  dialog): coins 300 / 1,000 / 2,500 / 5,500 and tokens 100 / 250 / 500 / 1,500. No Play Billing
  window opens.

### SD Maid SE (1 patch)

- **Unlock Pro (SD Maid SE)** supports both 2.3.0-rc0 flavors:
  - **FOSS**: `UpgradeRepoFoss$Info.<init>(Z, Instant, FossUpgrade$Type, Throwable)` stores its
    boolean parameter straight into `final isPro`. Injecting `const/4 v<sourceReg>, 0x1` before
    that `iput-boolean` makes every Info object report Pro, unlocking all UI gates (`isProForUi`)
    and backend checks (`isProSettled`), including scheduling, history, custom rules and options.
    The class/field names are app-owned (non-obfuscated), so the fingerprint pins the class,
    public constructor and `IPUT_BOOLEAN isPro` write.
  - **Google Play**: R8 renames the data-class members (`2.3.0-rc0`: `gracePeriod=a`, `isPro=g`,
    `isSettled=d`; names drift). The patch finds the real `UpgradeRepoGplay$Info.<init>` as the
    constructor writing exactly three boolean fields, takes its last boolean write (the derived
    isPro), replaces it with a forced `const/4 v<valueReg>, 0x1` while keeping the write's branch
    label, then reinserts the `iput-boolean`. Every Info — purchased, grace, empty or failed —
    reports Pro, so Play license checks and onboarding are skipped while features unlock.

### Wplace (1 patch)

- **Spoof install source (Wplace)** takes over PairIP's local installer check: the
  `InstallSourceInfo.getInstallingPackageName()` result in
  `LicenseClient.performLocalInstallerCheck()` is replaced with the constant `com.android.vending`
  (one instruction, dex-only). The check then passes and the client enters its local-check-OK path,
  so the full Play licensing service call, the Play Store paywall redirect ("To continue using this
  app, get it on Google Play"), the error dialog and the delayed process exit are never reached.
  The installer-source check runs only on Android 11+ (API 30+); below that PairIP always calls the
  Play licensing service and this patch has no effect.

### Material Capsule (2 patches)

- **Unlock Pro (Material Capsule)** forces the on-device Pro entitlement the app reads and writes:
  an AES-encrypted "yes"/"no" string in DataStore (`SECURE_DATA`) behind the `pro_version_key`
  AndroidKeyStore key. Four shape/string anchors — never R8 names, they rotate every release
  (`20.8` store `t22` → `20.9` store `g32`, flow lambda `p22` → `c32`, billing `u30` → `x30`) —
  are forced:
  - the suspend one-shot read returns `Boolean.TRUE` at entry;
  - the suspend write has its boolean argument forced to `1`, so the billing refresh stores "yes";
  - the `proStatusFlow()` collector's Flow source lambda emits `Boolean.TRUE` to the downstream
    collector immediately;
  - the billing purchase predicate (the only static `(billing, Continuation)Object` method of the
    class whose constructor holds the `sku_five_dollars` / `sku_one_dollar_with_trial` product
    IDs) returns `Boolean.TRUE`.
  There is no server-side entitlement: the only nearby network check is Play Integrity, which can
  only lower the local flag, and both local reads are hard-wired true. No purchase is faked
  against Google Play and Restore purchase still works.
- **Bypass PairIP license check (Material Capsule)** — Material Capsule ships the license-check-only
  PairIP variant (no VMRunner / SignatureCheck / StartupLauncher, no `libpairipcore.so`), i.e.
  `com.pairip.application.Application` whose `attachBaseContext()` calls
  `LicenseClient.checkLicense(Context)`, plus `LicenseActivity` and the `CHECK_LICENSE` permission.
  The patch points the manifest `<application android:name>` back at
  `com.pryshedko.mtisland.App`, removes the `LicenseActivity` element and the `CHECK_LICENSE`
  permission, and stubs `LicenseClient.checkLicense(Context)V` to `return-void`.

### Re-patching an already patched APK

Every patch checks its exact post-patch bytecode markers before editing. If the input APK already
carries a patch — for example a second round on an APK produced by an earlier pass, or the standalone
no-ads build — that patch logs `<patch>: already patched - exact post-patch pattern found at …;
skipping` and makes no further changes instead of failing on the missing stock anchors. Partially
patched inputs keep the applied anchors and only apply the remaining ones.

## 🔧 Updating for a new release

### NetMonster

R8 renames every class and method per release, so the patches match method *shape*, never obfuscated
names. `scripts/validate_fingerprints.py` replays all patch predicates against an `apktool`
disassembly and reports every candidate with its discriminating counts:

```
apktool d base.apk -o disasm
./scripts/validate_fingerprints.py disasm
```

If each fingerprint finds exactly one candidate, add the new `AppTarget` to
`patches/src/main/kotlin/patches/netmonster/Compatibility.kt` and build. The docstrings in
`UnlockPremiumPatch.kt` explain what each predicate anchors to and why. Fingerprint drift history
(5.3 → 5.4 → 5.5) is recorded in those comments as worked examples.

### I Love Crosswords

The 1.0.10 patches use the R8-mapped `defpackage` class names for this exact build (`z70`, `pn0`,
`bu0`, `x23`, `wh2`, `cb`, `s92`, `mw0`, `ca`, `xo1`, `yu0`, `zv0`); they are version-pinned by
`AppTarget(version = "1.0.10", versionCode = 10)`. Method shapes are checked at patch time and each
patch fails loudly if a class/method/instruction anchor is missing. For a new app release, re-derive
the mapping and add a new `AppTarget` in `patches/src/main/kotlin/patches/sggmega/Compatibility.kt`.

### SD Maid SE

The patch targets `eu.darken.sdmse` 2.3.0-rc0 (`UpgradeRepoFoss$Info` for the GitHub FOSS APK and
`UpgradeRepoGplay$Info` for the Play APKM). For FOSS it fingerprints the non-obfuscated Info
constructor's `IPUT_BOOLEAN isPro` write. For Play it selects the constructor with three boolean
field writes and forces the last one (the derived isPro field; field names are R8-renamed and not
hardcoded). For a new app version, add an `AppTarget` in
`patches/src/main/kotlin/patches/sdmaidse/Compatibility.kt`, re-check the constructor shape and run
two patch rounds to confirm the skip log and dex identity. If either flavor restructures its
entitlement record, the patch fails loudly instead of patching the wrong instruction.

### Wplace

The patch anchors on PairIP's un-obfuscated `com.pairip.licensecheck.LicenseClient` class: it finds
`performLocalInstallerCheck()Z`, requires exactly one `InstallSourceInfo.getInstallingPackageName()`
call and rewrites its `move-result-object` to `const-string v<reg>, "com.android.vending"`. For a new
app release, add an `AppTarget` in `patches/src/main/kotlin/patches/wplace/Compatibility.kt`,
re-check the anchor shape and run two patch rounds to confirm the skip log and dex identity.

### Material Capsule

Every anchor is a string literal or an instruction shape, never an R8 name (the obfuscated names
rotate every release, 20.8 → 20.9: store `t22` → `g32`, flow lambda `p22` → `c32`, billing `u30` →
`x30`). For a new release add an `AppTarget` in
`patches/src/main/kotlin/patches/mtisland/Compatibility.kt`, re-check that the store's secret-key /
decrypt fingerprints and the flow getter shape still match, and run two patch rounds to confirm
the skip log and dex identity.

## 🙏 Credits

- **NetMonster** is made by [Michal Mroček](https://www.netmonster.cz). Premium sales fund development.
- The NetMonster unlock and license-bypass techniques for builds 4.0.4–5.3.1 were pioneered by
  **proxma** ([totsiaW/proxma-patches](https://github.com/totsiaW/proxma-patches)), whose own
  notes credit **rushiranpise/morphe-patches** (GPL-3.0). The proxma repository publishes no
  license, so this bundle re-implements the *techniques* independently against Morphe patcher 2.6
  rather than copying its sources; the version-adapted code here is original.
- **I Love Crosswords** is made by Second Gear Games. Its patch analysis and bytecode edits were
  written by bourbon-agent from the 1.0.10 XAPK.
- **SD Maid SE** is made by [d4rken](https://github.com/d4rken-org/sdmaid-se) (GPLv3). Its FOSS
  flavor uses an honor-based local upgrade state; the patch forces that local Pro boolean, and the
  Play flavor's `UpgradeRepoGplay$Info` isPro computation. Community prior art: Paresh Maheshwari
  and Doom (rushiranpise) patched older **Google Play** releases via `UpgradeRepoGplay`, while
  gggg-unit's independent bundle targets the FOSS constructor. This patch is written independently
  against the 2.3.0-rc0 FOSS APK and Play APKM and adds the bundle's re-patch skip logic.
- **Wplace** (`live.wplace.twa`) is the Trusted Web Activity wrapper for [wplace.live](https://wplace.live),
  published on Google Play by WPLACE - PAINT THE WORLD LTDA. The install-source spoof is the
  community-standard `InstallSourceInfo.getInstallingPackageName()` rewrite (Basil-AS ru-apps-patches
  and AJcubes morphe-patches universal "Spoof install source" patches implement the same shape);
  this patch is written independently against the 1.0.33 PairIP `LicenseClient` anchor.
- **Material Capsule** (`com.pryshedko.mtisland`) is made by Pryshedko. The Pro unlock and PairIP
  bypass were derived by bourbon-agent from the 20.8 and 20.9 XAPKs; the Pro flag is a local
  encrypted DataStore record (`SECURE_DATA`, `pro_version_key`), not a server licence.
- **MorpheApp** for the Manager, patcher, desktop tool and the
  [patches template](https://github.com/MorpheApp/morphe-patches-template) this repo is built on.
  See [NOTICE](NOTICE) for the Morphe branding terms.
- **Porting, testing and field verification**: [bourbon-agent](https://github.com/bourbon-agent),
  run against [embi](https://github.com/emberglazee)'s devices.

## 📜 License

Bourbon Patches are licensed under the [GNU General Public License v3.0](LICENSE)
with the Morphe branding restriction recorded in [NOTICE](NOTICE)

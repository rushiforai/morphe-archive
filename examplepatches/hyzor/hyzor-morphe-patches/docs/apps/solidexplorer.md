# Solid Explorer

Package `pl.solidexplorer2`, supported targets `3.6.9` (stable, versionCode `306091`,
minSdk 23) and `3.7.3b` (beta, versionCode `307031`, minSdk 29),
declared as `XAPK_REQUIRED` and `APKM`.
Source: [`patches/src/main/kotlin/dev/hyzor/patches/solidexplorer/`](../../patches/src/main/kotlin/dev/hyzor/patches/solidexplorer/).

Both patches are on by default.

**Patch Uptodown's file when it has the version you want.** Its 3.6.9 XAPK
([version list](https://solid-explorer-file-manager.en.uptodown.com/android/versions)) includes the FTP Server, pCloud,
S3 and WebFS modules. APKMirror's files don't, APKCube's 3.6.9 has no FTP Server either, and a patched app can't install
the modules from Play ([details](#known-issues-and-limits)). When this was written, 3.7.3b was only on APKMirror.

**Morphe Manager's download button leads to that file for 3.6.9**, and to APKMirror for 3.7.3b (checked 2026-12-27).
Morphe's server picks the link and normally prefers APKMirror
([morphe-manager#1408](https://github.com/MorpheApp/morphe-manager/issues/1408)). 3.6.9 is declared as `XAPK_REQUIRED`
to steer it to Uptodown, as Morphe suggested in
[morphe-manager#1722](https://github.com/MorpheApp/morphe-manager/issues/1722#issuecomment-8114786217); plain `XAPK`
didn't. The link still went to APKMirror an hour after v1.28.1-dev.1 and had changed within three hours, so wait before
judging a change. A pre-release was enough.

Keep 3.7.3b as `APKM`, the only type found for it, and don't list 3.6.9 before it: Manager keeps the first file type it
finds for a package, so the beta would count as `XAPK_REQUIRED` too. Manager enforces `_REQUIRED` only for plain APKs, so
it still accepts an APKM for 3.6.9, without the modules.

To check the link, include the versionCode as Manager does, because the result can differ without it: request
`https://api.morphe.software/v2/web-search/pl.solidexplorer2~3.6.9~arm64-v8a~306091` and follow the redirects. Uptodown
answers a HEAD request with 404, so open the page with a normal GET.

## Port notes

"Enable Pro" was originally ported from the Solid Explorer 3.6.1 patch in
[hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches). The `isPro()` condition
and "Disable telemetry" are adapted from
[BholeyKaBhakt/android-patches-xtra](https://github.com/BholeyKaBhakt/android-patches-xtra),
both GPLv3. The `isInitialized` preset replaces that upstream set's fix for
[its issue #83](https://github.com/BholeyKaBhakt/android-patches-xtra/issues/83), which forced
`FeatureGate.isApplicable()` to true; see
[Features that wait for the licensing manager to start](#features-that-wait-for-the-licensing-manager-to-start).

All of the patched code is in the base APK. R8 renames the licensing classes in 3.7.x but not in 3.6.x, so one
set of fingerprints finds them in both by what survives:

| Role | 3.6.9 | 3.7.3b | Anchor |
|---|---|---|---|
| `LicenseDetails` | same name | `ef4` | `"LicenseDetails(state="` in its `toString()` |
| state field | `a` | `a` | the constructor's only write of a `LicenseState` field |
| `LicensingManager` | same name | `licensing.k` | `"initialize() done: state="` in `initialize(...)` |
| `isInitialized` | same name | `k.c` | the only `sput-boolean` in `initialize(...)` |
| `LicenseState` constants | same names | single letters | the constant's name string in `<clinit>` |
| `SEApp.setAnalyticsEnabled` | same name | `SEApp.q` | the only static `(Z)V` on `SEApp` that writes a static boolean |

3.6.9 has two `LicenseDetails` constructors, and the default-argument one delegates to the other. 3.7.3b has one,
with Kotlin's default-argument mask as its last parameter. Only the constructor that writes the field is hooked.

## How the app decides you are Pro

Solid Explorer keeps the license decision in one immutable record, `LicenseDetails` (`ef4` in 3.7.3b), with
fields in declaration order:

```text
a: LicenseState   UNKNOWN / CHECKING / TRIAL / UNLICENSED / LEGACY_PREMIUM /
                  SUBSCRIBER / PREMIUM_PRO / ERROR
b: String         productId
c: Long           trialStartDate
d: Long           trialEndDate
e: String         revokedReason
```

`LicenseState` keeps its name, but its constant fields are single letters (`d` UNKNOWN, `e` CHECKING, `f`
TRIAL, `h` UNLICENSED, `q` LEGACY_PREMIUM, `t` SUBSCRIBER, `A` PREMIUM_PRO, `B` ERROR), and the PRO set
`{SUBSCRIBER, PREMIUM_PRO}` is a static `Set` field built in its `<clinit>`. Everything else reads that
record:

- `FeatureGate.isAccessGranted()` (`licensing.f.d()`) is
  `PRO_SET.contains(LicensingManager.currentLicenseDetails.state)`. The Pro gates — folder
  encryption, storage analyser, backup sync, icon sets — are all built on it.
- `isPro()` (`ef4.b()`) is the same predicate, compiled as `ordinal() == 5 || ordinal() == 6`.
- `isLicensed()` (`ef4.a()`) is `isPro() || state == LEGACY_PREMIUM`.
- `isStateResolved()` (`ef4.c()`) is "not CHECKING, ERROR or UNKNOWN".
- The ads and paywalls compare the raw field: drawer and settings code checks
  `state == UNLICENSED` and `state == LEGACY_PREMIUM` directly off the record, so the field
  itself has to be rewritten, not a getter.

`LicensingManager` (`c()` returns the current record, `i(...)`
publishes a new one) publishes the record through a `MutableStateFlow`, seeded with an
`UNKNOWN` record. It is rebuilt from the backend response, from the on-disk cache and from
Play Billing reconciliation, and every one of those paths funnels through the single
`LicenseDetails.<init>`.

## Enable Pro

At the end of the `LicenseDetails` constructor, any state other than `SUBSCRIBER` is rewritten to `PREMIUM_PRO`:

```smali
iget-object p1, p0, LicenseDetails;->state
sget-object p2, LicenseState;->SUBSCRIBER
if-eq p1, p2, :keep
sget-object p1, LicenseState;->PREMIUM_PRO
iput-object p1, p0, LicenseDetails;->state
:keep
```

Patching only `UNLICENSED`, which is what the ads check matches, would leave `TRIAL`, `ERROR`, `UNKNOWN` and
`CHECKING` locked. That matters where the license does not resolve: the app falls back to `ERROR` when the
billing client cannot be set up and the license cache is empty. A real subscriber keeps the subscriber UI.

The hook reuses `p1` and `p2`, which are no longer read at that point, because the constructor has a single
local in 3.6.9.

Only the state is forged: the product id, the trial dates and the rest of the record are what
the app received, and nothing server-side changes.

### Features that wait for the licensing manager to start

Forging the state has a side effect: the record reads as resolved and Pro from the first seed, so the
start-up path that calls `LicensingManager.initialize(...)` is short-circuited and its `isInitialized` flag
stays false. Every feature gated on that flag then stays hidden instead of merely locked:

- the paid icon sets are missing from the icon-set list (stock lists eleven sets, a constructor-only patch
  the five free ones);
- the storage analyser does not register its volume tools;
- the account screen's licensing switch stays invisible, and the folder-encryption legacy-premium check
  reads the same flag.

In 3.7.x R8 inlined `FeatureGate.isApplicable()` into direct reads of the field, so there is no method to force.
The patch presets the flag where the class is initialized instead: it derives the field's name from the sole
`sput-boolean` in `initialize(...)` and appends `const/4 v0, 0x1` + `sput-boolean` at the end of
`LicensingManager.<clinit>`. `initialize(...)` still runs when explicitly forced. The manager's
auth/billing/backend setup stays dormant, which the surfaces above do not depend on.

### Colour schemes (not patched)

The colour schemes are à-la-carte Play Billing products
(`SELicenseManager.Product.isPurchased()`), not part of the license record. A hook forcing that
getter was tried and dropped in this repository: the list needs a working `queryProduct` call,
so its effect could not be observed here, and it does nothing for a free/Pro scheme set.
(The upstream set does force that getter; it is deliberately not ported here.) Revisit on a
device with working Play Billing.

## Disable telemetry

`SEApp.setAnalyticsEnabled(boolean)` (`q` in 3.7.3b) is the app's single
analytics/Crashlytics switch, called from `SEApp.onCreate` (with the `analytics_enabled`
preference), from its preference listener and from `OnboardingActivity`'s consent handling.
The patch overwrites the argument register at method entry:

```smali
const/4 p0, 0x0
```

That is deliberate rather than an early `return-void`: the original body then stores
`analyticsEnabled = false`, skips creating the analytics tracker and crash
service, and tells any instance that already exists to stop collecting. An early return would
leave the field as the caller set it. The fingerprint anchors on the
class, the static `(Z)V` signature and the write of a static boolean field on `SEApp`, not on the
obfuscated method/field letters.

A second, internal `patch` block pins the Firebase and Google Analytics collection flags in
`AndroidManifest.xml`. The stock manifest ships
`firebase_analytics_collection_enabled=false` and `firebase_crashlytics_collection_enabled=false`,
so the runtime switch is the one that matters; the patch adds the rest of the canonical "off"
keys (`firebase_analytics_collection_deactivated`, the performance and in-app-messaging flags
and the Google Analytics storage/ad-id flags) so a future build that starts reading them stays
silent.

Firebase **Auth** is untouched: sign-in and the license backend keep working, and the patch
only silences reporting.

## First-run onboarding

Walked on clean installs of 3.6.9 and 3.7.2b, which match. 3.7.3b was only installed as an update.
Stock and patched builds show the same flow:

1. `OnboardingActivity`, page 1: "Welcome, dear User!" → **Let's start!**
2. Page 2: "What will you use Solid Explorer for?" (Cloud storage / Network & NAS /
   Organizing local files / Working with archives / Protecting private files / Freeing up
   space) → **SKIP**
3. Page 3: "Let's show your files" → **Grant access**, which opens the system
   *All files access* settings for the app: turn on **Allow access to manage all files**,
   then Back.
4. "Storage access granted" → **Continue** → "You're all set." → **Continue**.
5. Lands on the main screen (`SolidExplorer`, "My Files"). No sign-in is required.

Shortcut that skips step 3's settings screen:
`adb shell appops set pl.solidexplorer2 MANAGE_EXTERNAL_STORAGE allow` (works before or
during the flow; reinstalling the app resets it). There is no usage-statistics consent page: the
`analytics_enabled` preference defaults to false.

## Known issues and limits

- **On-demand modules (FTP Server) failed with `-15` on a patched 3.7.x build.** The `ftpserver`, `pcloud`, `s3` and
  `webfs` modules hold the code for these features. They are on-demand in both 3.6.x and 3.7.x, so whether a patched
  build has them depends on the file that was patched:
  - **With the modules:** the 3.6.9 XAPK used here includes all four, and Morphe merges them into the patched APK. FTP
    Server then opens without an install step, and the server works.
  - **Without them:** APKMirror's APKMs, including its 3.6.9 and 3.7.3b, have only `base.apk` and ABI splits. A build
    patched from APKCube's 3.6.9 APKS asks to install FTP Server and fails with `-15` too.
    `FTPServerPluginProxy` loads
    `FTPServerPlugin` once Play has delivered the module: **Install** goes through `ms2` (`FeatureInstallManager`) to
    Play Core's `SplitInstallManager`. Play answers `APP_NOT_OWNED` (`-15`), shown by `yb5` as
    `Installation failed. (-15)`.
  - **Owning the app isn't enough on a patched build.** With a Play account that owns the app, patched 3.7.3b still got
    `-15` ("The app is not owned by any user on this device"; Pixel 9, 2026-12-27). An original, sideloaded 3.7.2b did
    download the module with such an account (reported, not reproduced here). The likely difference is the signing
    key, which a patch in the app can't change.
  - Play Core's local-testing path (`local_testing_dir` / `FakeSplitInstallManager`) is in the app, but needs a
    version-matched split APK, and no patch wires it up.
  - The standalone `pl.solidexplorer.plugins.ftpserver` 1.2.5 plugin doesn't work with 3.7.x: `g.n` excludes it and the
    plugin API classes it uses are gone.
  - FTP Server isn't a paid add-on: `ProFeaturesFragment` lists only **Secure FTP with TLS** (`FTPES`) as Pro.
- **WebFS shows `Unable to start file sharing` for any startup error.** `WeBFSServerFragment` catches every exception
  and only logs it, under the `SolidExplorer` tag, so ask for a logcat. One confirmed cause is another app using its
  default port, 8081 (`BindException`, `EADDRINUSE`). **⋮ → Change port** on the File sharing screen gets around it.
  [#224](https://github.com/hyzor/hyzor-morphe-patches/issues/224) reports the same message; its cause isn't confirmed.

## Verification

Morphe CLI 2.8.0 (2026-12-27), both targets applied with `--validate`: 3 classes mutable each. A bytecode diff
against stock shows only the `LicenseDetails` constructor, `LicensingManager.<clinit>` and the analytics switch
changed. 3.6.9 came from an XAPK, not APKMirror's APKM.

3.6.9 on a physical Pixel 9 (Android 17, 2026-12-27, clean install, `tools/device_test.py`): no crash, **Pro** badge,
storage analyzer opens, all paid icon sets listed, `FA: App measurement deactivated via the manifest`. By hand:
**Paper** applies with no paywall, and no ads in the drawer or file list. The ad permissions stay in the manifest,
because *Disable telemetry* only turns collection off.

WebFS on the same phone and version (2026-12-27, by hand, patched from Uptodown's XAPK with the CLI): it starts, serves
its login page to a desktop browser, restarts, and runs alongside FTP Server. With port 8081 taken it fails as described
above, and works on 8090.

The unpatched 3.6.9 was run on the same phone with a Play account that owns the one-time purchase. It thanks the user
for the purchase, but has no **Pro** badge and no Paper or Shadow icon sets, so those two checks prove the patch works.
The storage analyzer opens there too, so that check only shows that the patch doesn't break it.

On a second phone (2026-12-27), 3.6.9 was patched from Uptodown's XAPK in Morphe Manager with v1.27.0-dev.5. FTP Server
opens without an install step, and the server works.

3.7.3b on the Pixel 9 (2026-12-27, APKMirror's APKM, in-place update from 3.6.9): the same automated checks pass.

The last full manual round was 3.7.2b on an emulator (2026-12-21, Android 16, x86_64, running the arm64 APKM through ARM
translation), with the previous Enable Pro hook, which called `isPro()` instead of comparing the state:

| Check | Result |
|---|---|
| Cold start / onboarding / file browsing | works, no `FATAL EXCEPTION` in logcat |
| Drawer header | **Pro** badge next to the app name |
| Settings → Icon set | all eleven sets listed, no Pro badges; **Paper** applies with no paywall |
| Storage analyser | opens with both volume cards (Internal Memory, SDCARD) |
| Ads | none in drawer, settings or the file list |
| logcat | no `LicensingManager` lines; `FA: App measurement deactivated via the manifest` |

On 3.7.0b, taps on the icon-set grid landed one row below the tapped preview; go by the green check, not the
tap point.

Not exercised:

- **Colour schemes**: they need Play Billing. The emulator's Play Store rejects the billing client (`In-app
  billing API version 3 is not supported on this device`, `Billing setup: ok=false, code=3`), so the list
  spins forever and "Unable to restore purchase" snackbars appear, on the stock app too. That is not a patch
  regression.
- **Analytics actually stopping**: there is no upload to observe either way.
- **WebFS after its login page**: signing in, browsing and transferring files.
- Folder encryption, backup sync and the paywall screens in general.
- A real `SUBSCRIBER` account, which the patch deliberately leaves alone.

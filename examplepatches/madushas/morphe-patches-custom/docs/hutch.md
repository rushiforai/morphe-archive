# Hutch App patches

**App:** Hutch App (`com.omobio.etisalatone`) · **version 5.1.0** · versionCode
`400540001` · minSdk 24 / targetSdk 36 · **split bundle** (base +
`config.<abi>` × 4 + `config.<density>` + 26 locales).

**Signer (SHA-256):** `76700e2a20bf441efba368d36e1cfc186c2ef30053e1c5ecb3fec6e32233459d`
(DN `CN=EtISaLaToMoBiO`) — identical to 4.4.1's key, so the existing signature pin
still holds (verified against `split_config.en.apk`'s `META-INF/BNDLTOOL.RSA`).

Latest target: **5.1.0** (versionCode 400540001) alongside 5.0.0 and 4.4.1; the signer and library anchors are unchanged.

Hutch is a React Native self-care app built by **Omobio** — the same vendor as
MyDialog (`net.omobio.dialogsc`). Unlike MyDialog, Hutch's app classes are
R8-shrunk, so patches anchor on **library** class names and on the device-integrity
string messages the JS gate returns.

## Patches

| Patch | Default | What it does |
|---|---|---|
| **Disable security checks** | ✅ | Force the device-integrity probes (jail-monkey + react-native-device-info) to answer "clean", so the app runs on rooted / adb-enabled / developer-options / emulator devices. |
| **Disable App Check** | ✅ | Forces Hutch's JS `constants.DISABLE_APP_CHECK` kill switch on at the startup `verifyAppCheck()` gate and the API `getAppCheckHeaders` path, so the "We couldn't verify this app" blocking screen and Play Integrity token exchange are skipped. |
| **Disable SSL pinning** | ✅ | No-ops react-native-ssl-public-key-pinning's `initializeCertificatePinner` so the RN `NetworkingModule` builder installs no `CertificatePinner`, drops the app's own `pin-set` from `network_security_config.xml`, and trusts user-installed CAs. |
| **Remove ads** | ✅ | Reroutes two ad/popup API routes in the Hermes bundle. **Audit caveat:** one replacement is itself a live promotions feed, and the separate loyalty one-time popup is not covered; see the 2026-12-08 findings below. |
| **Disable trackers** | ✅ | Turns off Google Analytics for Firebase collection (the app's only third-party analytics) and removes the advertising-ID permissions. Push (FCM/HMS) is untouched. |

## The security gate (client-side only)

Hutch's startup/login flow `await`s a Hermes function (`checkDeviceSecurityStatus`)
that runs six probes through the **jail-monkey** and **react-native-device-info**
native modules. Each failing probe returns one user-facing message:

| Probe | Message |
|---|---|
| `JailMonkey.isDebuggedMode()` | "Developer options are turned on…" |
| `JailMonkey.isDevelopmentSettingsMode()` | "Developer options are turned on…" |
| `JailMonkey.AdbEnabled` | "USB debugging is turned on…" |
| `JailMonkey.isJailBroken` | "This device has been modified (rooted/jailbroken)…" |
| `JailMonkey.hookDetected` | "Suspicious tools were detected…" |
| `DeviceInfo.isEmulator()` | "Emulators are not supported…" |

`isDebuggedMode` / `isDevelopmentSettingsMode` are **async** (`Promise`-returning)
natives — the patch rewrites them to **resolve `false`**; a plain return-early
would leave the JS `await` hanging. The other four are synchronous probes folded
into jail-monkey's `getConstants()` map, so forcing each probe to `false` makes
the constants the JS reads come back clean.

Any exception inside the gate drops through to the catch branch and the app shows
**"Unable to verify device security state."** — that message with no other cause
almost always means a patched native threw.

## Fingerprint notes (read before upgrading)

- **jadx deobfuscates the R8 survivors.** `LI4/c;` renders as `AbstractC2621c`,
  `LE4/a;` as `AbstractC2541a`, etc. The fingerprints use the **real on-disk dex
  names**, verified with apktool + grep over the decoded smali — never jadx's names.
- Anchors are jail-monkey internals (`LI4/c;`, `LE4/a;`, `LF4/a;`, `LG4/a;`,
  `LH4/a;`, `Lcom/gantix/JailMonkey/JailMonkeyModule;`), react-native-device-info
  (`Lcom/learnium/RNDeviceInfo/RNDeviceModule;`) and react-native-ssl-public-key-pinning
  (`Lcom/sslpublickeypinning/SslPublicKeyPinningModule;`). Re-verify all of them on
  every app update.
- Every anchor is plain data in `HutchFingerprints.kt` (`HUTCH_ANCHORS`, one
  `HutchAnchor` per probe), and `resolveHutchMethod()` resolves each **fail-closed**:
  zero matches or more than one match throws a `PatchException` naming the anchor
  (`e.g. "Hutch AdbEnabled probe: anchor LE4/a;->a not found in the dex — re-audit …"`).
  A silent zero-match would otherwise pat nothing and ship a no-op patch.
- **`Promise` is an interface** — resolving it needs `invoke-interface`, not
  `invoke-virtual` ("Found interface … but class was expected" otherwise).
- 4.4.1 performed **no Play Integrity / SafetyNet token request** and **no
  client-side APK-signature verification**, so there was nothing to "spoof" for
  the six device-integrity probes above. 5.0.0 added a **separate** Firebase App
  Check / Play Integrity startup gate (`verifyAppCheck`), handled by the
  **Disable App Check** patch and documented in the next section.

## SSL pinning (react-native-ssl-public-key-pinning)

5.0.0 replaced 4.4.1's `react-native-ssl-pinning` module (whose pinned OkHttp client
builder was the obfuscated `LB7/a;->e`) with **react-native-ssl-public-key-pinning**
(`com.sslpublickeypinning.SslPublicKeyPinningModule`).

Pinning is built in two steps:

1. `initializeCertificatePinner(ReadableMap)` assembles an OkHttp `CertificatePinner`
   (`okhttp3/g`) from the JS `publicKeyHashes` config and stores it in the module's
   **static `certificatePinner` field**.
2. `initializeCustomClientBuilder()` installs a `NetworkingModule` custom-client-builder
   wrapper. Its lambda applies `certificatePinner` (`OkHttpClient$Builder.f(...)`)
   **and** the pinning-failure interceptor (`OkHttpClient$Builder.a(...)`) — but only
   `if (certificatePinner != null)`.

Because both installations are guarded by that null check, **a single nulled field
turns pinning off completely**. The patch no-ops `initializeCertificatePinner`
(`returnEarly()`), so `certificatePinner` stays `null` and RN's stock unpinned client
is used. This is also exactly what the module's own `disable(Promise)` React method
does, so the patch follows the library's supported opt-out path.

Independently, 5.0.0 added a **platform-level pin-set** of its own:
`res/xml/network_security_config.xml` pins `oneapp.hutch.lk` (incl. subdomains) to
three SHA-256 keys. 4.4.1 shipped no `pin-set` at all. The patch's resource step
**replaces** that file with a `network-security-config` that has no `pin-set`, trusts
the system + user stores, and keeps `cleartextTrafficPermitted="false"`; the manifest
attribute is (re)pointed at the same `@xml/network_security_config`.

## Verification (2026-11-06, emulator)

Patched APK installed on a **rooted** emulator (`RootEmu`, Android 14, `su`
present) with **adb enabled**:

- **Before:** the original APK blocks at launch — *"USB debugging is turned on.
  Please disable it in device settings."*
- **After:** the patched APK reaches the normal **Mobile Number / Generate PIN**
  login screen, with no security dialog and no `HostFunction` exception in
  logcat.

## Independent audit (2026-12-08, on 4.4.1)

Findings on the 4.4.1 release; kept for history — they still describe the ad-route
caveat that the current patch carries.

### Remove ads needs correction

1. **`getAdvertData` is rerouted to a real promotions feed.** The replacement
   `scapp/cmsOffer/getCmsOffers` is exactly what `getPromotions` calls for
   `PromotionsScreen`. `getAds` assigns `response.data` directly to the carousel
   state. A successful, array-compatible offers response is therefore not proof of
   an empty ad state. The old "200 non-array body keeps the carousel empty"
   assumption is unsafe even though it avoided the network-error banner.
2. **The loyalty popup is a separate uncovered route.** `getPopUpBannerData` calls
   `scapp/dashboard/getLoyaltyOnetimePopup`, not `getAppPopupMessage`. The current
   patch only changes the latter, used by `getPopUpMessageData`.
3. **Forced popup rendering is broader than the two routes.** `RenderLoyaltyPopup`
   reads `popUpBannerLength`, `getForcePopUpOpen == "ok"`, and `loyaltyImagePath`
   before rendering `LoyaltyForcePopUps`. Other components include
   `FlytxtForcePopup`, `DuelActPopup`, and `SingleActPopup`.

**Recommended redesign:** replace the ad thunk's success value with a structured empty
result, or suppress the relevant render functions, rather than rerouting to unrelated
live APIs. Add a separate **Suppress forced promotional popups** patch for
`getLoyaltyOnetimePopup` and the `RenderLoyaltyPopup` gate. Keep **My Offers** and
**Promotions** available when the user opens them deliberately; do not block every
`flyTextOffers`/`cmsOffer` endpoint merely to stop unsolicited popups.

### Telemetry note

The Hermes bundle includes the React-Native Firebase Analytics and Crashlytics JS
namespaces, including `setCrashlyticsCollectionEnabled`. That does not by itself prove a
native Crashlytics sink is active. The "only Firebase Analytics" claim should be
rechecked against the native manifest/dex before adding or claiming a Crashlytics
patch. Adding `firebase_crashlytics_collection_enabled=false` is a harmless
defensive opt-out if Crashlytics is present, but it is not evidence of a newly fixed leak.

### Do not add

- No subscription/premium unlock is justified by telecom package, offer, prepaid/postpaid,
  loyalty, or promo-code fields. Those are account features, not a client-side Pro tier.
- Do not block support/complaint endpoints to silence ads. In particular,
  `loadComplainPageData` is a real support API and should not be reused as an ad-response
  substitute.

## 5.0.0 re-anchor (2026-12-18)

Fixture: `Hutch-App_5.0.0_apkcube.apks` (base + 33 splits; merged manifest carries
`versionName 5.0.0`, `versionCode 400520001`, minSdk 24, targetSdk 36).

### What drifted

| Anchor (4.4.1 → 5.0.0) | Cause |
|---|---|
| `Lj4/c;` → `LI4/c;` | R8 survivor packages were re-shrunk and re-cased; jail-monkey's probe object moved. |
| `Lh4/a;` → `LG4/a;` | Same R8 re-shrink (hookDetected). |
| `Li4/a;` → `LH4/a;` | Same R8 re-shrink (canMockLocation). |
| `Lg4/a;` → `LF4/a;` | Same R8 re-shrink (isOnExternalStorage). |
| `Lf4/a;` → `LE4/a;` | Same R8 re-shrink (AdbEnabled). |
| `LB7/a;->e` (pinned OkHttp builder) → `com.sslpublickeypinning.SslPublicKeyPinningModule.initializeCertificatePinner` | `react-native-ssl-pinning` was replaced by `react-native-ssl-public-key-pinning`. |
| universal APK → split bundle (`requiredSplitTypes="base__abi,base__density"`) | Distribution format change. |
| 4.4.1's empty `pin-set` situation → own `pin-set` for `oneapp.hutch.lk` | 5.0.0 added platform-level pinning. |
| targetSdk 35 → 36 | build change. |

Method names, descriptors and the `getConstants()` keys
(`isJailBroken`, `rootedDetectionMethods`, `hookDetected`, `canMockLocation`,
`isOnExternalStorage`, `AdbEnabled`) are **unchanged** — read directly out of the
5.0.0 `JailMonkeyModule.getConstants()` bytecode, so the probe→class mapping is
authoritative rather than guessed.

### What did **not** drift

- `Lcom/gantix/JailMonkey/JailMonkeyModule;` — same names, same descriptors.
- `Lcom/learnium/RNDeviceInfo/RNDeviceModule;->isEmulatorSync()Z` — unchanged.
- The signer certificate (`CN=EtISaLaToMoBiO`, SHA-256 `7670…459d`).
- Both Hermes ad routes (`scapp/adverts/getAdvertData`,
  `scapp/dashboard/getAppPopupMessage`) — present exactly once, unchanged length.
- The manifest's tracker anchors: 3 `com.google.android.gms.measurement.*`
  components, all 9 analytics `<meta-data>` flags, and the 3 advertising-ID
  permissions.
- Hermes bytecode version 98 (so the SHA-1 trailer logic still applies).

### How it was verified

- `./gradlew :patches:test :patches:check :patches:buildAndroid` — 13 new
  `HutchReanchorTest` tripwires green (they fail on the 4.4.1 anchors by design).
- `morphe-desktop patch -p patches-1.1.0.mpp` against the fixture:
  **4 patches applied, 0 failures**.
- Patched-output bytecode spot-checks:
  - `I4/c.c()` → `const/4 v0,0x0 / return v0`
  - `I4/c.b()` → `new-instance HashMap / return-object`
  - `E4/a.a()`, `F4/a.a()`, `G4/a.c()`, `H4/a.a()` → `const/4 v0,0x0 / return v0`
  - `JailMonkeyModule.isDebuggedMode/…isDevelopmentSettingsMode` →
    `sget Boolean.FALSE / invoke-interface Promise.resolve / return-void`
  - `RNDeviceModule.isEmulatorSync()` → `const/4 v0,0x0 / return v0`
  - `SslPublicKeyPinningModule.initializeCertificatePinner` → leading `return-void`
- Patched-resource checks: `network_security_config.xml` has no `pin-set` and
  trusts system + user; the 3 measurement components are `enabled="false"`; all 9
  analytics flags are at their opt-out values; the 3 advertising-ID permissions are
  gone; `firebase_messaging_auto_init_enabled` and the FCM components are untouched.
- Hermes bundle: both blocked routes now read `scapp/cmsOffer/getCmsOffers` /
  `scapp/support/loadComplainPageData` (2 occurrences each, because the replacement
  strings are also the live Promotions / Support endpoints), the originals occur 0
  times, the magic is intact, and the recomputed SHA-1 trailer validates.

**Device verification:** not performed for 5.0.0. The target device
(the test device) was not attached to adb during this pass, so the patched
APK was not installed or launched.

## 5.0.0 App Check blocking screen (2026-12-20)

### Symptom

After patching 5.0.0 (including the first attempt that emptied
`FirebaseAppCheckPlayIntegrityRegistrar.getComponents()`), launch is blocked by
a screen whose only text is (UI dump `/tmp/opencode/hutch_dump.xml`):

> "We couldn't verify this app, and it may not be safe to use. Please uninstall
> it and download the the latest official Hutch app."

### Root cause — JS `verifyAppCheck` gate, not the device probes

The warning is the Hermes string-table literal id **7284** at byte offset
**1,078,980** in `assets/index.android.bundle` (bytecode v98). It is passed as
`msg` to `SingleActPopup` from the root `App` component whenever a `useState`
`status` flips to `true`.

The flip is driven by the App startup `useEffect` closure (Hermes function
**#16009**, file offset `0x00515968`, 96 bytes):

```
GetById r1, r1, #1, string_id 21334   ; constants.DISABLE_APP_CHECK
JmpTrue r1, 0x5e                       ; true -> ret (skip gate)
Call appCheck.verifyAppCheck()
  .then(r => { if (!r?.verified) status(true) })
  .catch(() => status(true))
```

The `appCheck` helper is module **#1195** (`{initialize, getAppCheckToken,
verifyAppCheck}`). `verifyAppCheck`'s async generator (**function #22663**,
file offset `0x005aa138`, 760 bytes) retries token retrieval with delays
`[0, 1000, 2000]` and returns `{verified: true, tokenLength, attempts}` only for a
**non-empty** token; otherwise it returns `{verified: false, attempts, error}` or
rejects with `"Firebase App Check returned an empty token"`.

On Android, `ReactNativeFirebaseAppCheckModule.getToken(String, boolean,
Promise)` calls `FirebaseAppCheck.d(app).b(forceRefresh)` (`J6.e.b`) and either
resolves `{token: J6.c.b()}` or rejects `token-error` with the exception
message. JS initializes the provider as `android.provider = "playIntegrity"`:

1. `io.invertase.firebase.appcheck.g.c(app, "playIntegrity", null)` calls
   `P6.b.b().a(F6.e)`.
2. `P6.b.a(F6.e)` is **`eVar.j(Q6.i.class)`** — a direct component lookup for the
   Play Integrity provider `Q6.i`, whose constructor builds a Play Integrity
   token provider (`t6.b.a(context)`) and exchanges its token via
   `LM6/m` against
   `https://firebaseappcheck.googleapis.com/v1/projects/%s/apps/%s:exchangePlayIntegrityToken?key=%s`.
3. A re-signed install (different signing certificate — or any device without a
   passing Play Integrity verdict) cannot get a valid Play Integrity app token,
   so the exchange fails, `getToken` rejects, and JS falls through to the
   blocking screen.

The API client uses the same gate: module **#1194**'s initializer (Hermes
function **#1195**, file offset `0x002dd52a`, 503 bytes) reads
`constants.DISABLE_APP_CHECK` into closure slot 12, and `getAppCheckHeaders`
(generator **#25417**, file offset `0x005f28e8`) returns no headers only when
that slot is true. Otherwise it attempts `getAppCheckToken`, adds
`X-Firebase-AppCheck: <token>` for protected routes, and rejects protected API
calls when token retrieval fails.

#### Why disabling the registrar was the wrong fix

`FirebaseAppCheckPlayIntegrityRegistrar.getComponents()` (the old untracked
patch) only controls whether the `Q6.i` component is registered in the Firebase
component container. `io.invertase.firebase.appcheck.g.c()` still directly calls
`P6.b.a(F6.e)`, which does `eVar.j(Q6.i.class)`; with the registrar emptied that
lookup throws (no `Q6.i` provider) instead of returning a token. The gate remains
closed either way, and even keeping the registrar cannot make Play Integrity
succeed for a re-signed APK. That anchor was therefore **not** ported.

### Fix — force the app's own JS `DISABLE_APP_CHECK` kill switch on

Hutch already ships a production kill switch in its JS constants
(`DISABLE_APP_CHECK`, `DISABLE_SSL_PINNING`, `BYPASS_SECURE_DEVICE_CHECK`,
`DISABLE_SECURITY_ALERT_POPUP`). The new **Disable App Check** patch
(`security/DisableAppCheckPatch.kt`) uses `hermesApply`'s structural `mutate`
hook and two fail-closed Hermes anchors from `HutchFingerprints.kt`
(`HUTCH_HERMES_ANCHORS`) to replace only the two 6-byte `GetById` reads with
three 2-byte `LoadConstTrue` instructions (opcode `0x95`) each:

| Anchor | Hermes function | Function file offset | `GetById` bytecode offset | Patched file offset | Replacement |
|---|---|---|---|---|---|
| API client `constants.DISABLE_APP_CHECK` | #1195 | `0x002dd52a` | `0x141` | `0x2dd66b` | `95 0a` × 3 (`LoadConstTrue r10`) |
| App startup `constants.DISABLE_APP_CHECK` | #16009 | `0x00515968` | `0x1b` | `0x515983` | `95 01` × 3 (`LoadConstTrue r1`) |

Both patterns match exactly once on the 5.0.0 bundle (`0x2dd65d` and `0x515977`
for the whole anchor), wildcard the shifting string-id bytes, and fail closed if
zero or multiple matches remain. The 6-byte replacement preserves every byte
offset and the bundle length.

The source literals are all `false` packed into a single Hermes serialized
literal tag `0x24` (`FalseTag`, length 4) at file offset `0x1f7167`: flipping
that tag to `0x14` (`TrueTag`) would silently enable the other three flags as
well, so the target reads are patched individually instead.

Effect:

- request-handler `getAppCheckHeaders()` sees `DISABLE_APP_CHECK == true` and
  returns `null` without calling `getAppCheckToken`, so protected API requests
  are sent without trying a doomed Play Integrity exchange (and without a fake
  `X-Firebase-AppCheck` header);
- App startup `useEffect` jumps straight to `Ret`, never calling
  `verifyAppCheck()`, so the popup state stays `false` and the
  "We couldn't verify this app" screen never renders.

### Verification (static, 2026-12-20)

- Applied both anchors to a copy of the installed 5.0.0 Hermes bundle: each
  pattern matched once; replacements landed at `0x2dd66b` and `0x515983`; bundle
  size stayed `7,382,264` bytes; both original patterns were gone; SHA-1 footer
  recomputed.
- `HutchAppCheckPatchTest` pins both patterns/offsets and covers synthetic
  unique-match patching, missing/ambiguous anchors, already-patched refusal and
  same-length `LoadConstTrue` semantics.
- Device verification of the next built APK is still required: launch should
  reach the normal login screen without the warning. Compile/test commands (not
  run from this audit worktree): `./gradlew :patches:test :patches:check
  :patches:buildAndroid` and `./gradlew :patches:test --tests
  'app.template.patches.hutch.*'`.
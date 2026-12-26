# Universal Patterns

Reusable Morphe 2.9.0+ mechanism shapes for generic targets
(`com.example.app`). Check every API name in `docs/4_apis.md` before coding.
These describe mechanisms only; each app still needs its own target evidence
from `apk-analysis`. Never copy real app classes, packages or fingerprints.

## 1. Allow screenshots / screen recording (`FLAG_SECURE`)
- **Extension, live toggle**: hook a lifecycle point (`onResume`) and call
  `window.clearFlags(FLAG_SECURE)` on each resume, guarded by a settings
  switch. Re-apply on resume because apps often re-add the flag.
- **Build-time force-arg**: when an app calls an adder/setter, either
  `returnEarly` on the adder or prepend `const/16 p1, 0x1` at the call site.
  Force detection-holder booleans to `false` after their store so capture
  callbacks never register.
- **Flutter plugin**: locate the plugin bridge's add/clearFlags methods
  structurally and route to an extension controller; suppress capture-
  callback registration.
- **Universal bit-clear**: scan `Window.addFlags/setFlags` call sites via
  `classDefForEach`; backward-scan to the preceding `const` and clear the
  `0x2000` bit (and mask register for `setFlags`). Count and log patched
  sites; a zero count means the mechanism differs in this app.

## 2. Screenshot-detection bypass
Detection is separate from display blocking. If the app only observes captures
(callbacks/listeners), suppress registration itself by forcing the holder flag
`false` before registration runs. Do not clear the flag and leave observers
armed. For observer classes, scan subclasses of `ContentObserver` /
`FileObserver` and apply `returnEarly()` to `onChange`/`onEvent` behind an
option; log the matched-site count.

## 3. Install-source / installer spoofing
- Scan calls to `PackageManager.getInstallerPackageName` and
  `InstallSourceInfo` getters; replace the result with `const-string` for the
  chosen installer (default `com.android.vending`) and force relevant int
  results to `0x2`. Log rewritten sites.
- This only fools client-side checks; a server that re-validates install
  source from its own records is unaffected.
- Local license/installer checks such as `performLocalInstallerCheck` /
  `isLocalCheckPassed` (client-side only) can be stubbed with
  `returnEarly(true)` behind an option. Server-side verdicts are not
  patchable.
- Vendor signature acceptance mechanisms (for example checking installer or
  signer package) must be fingerprinted from per-app evidence; reuse the
  mechanism, not another app's targets.

## 4. Strip sensitive manifest permissions
Manifest-only patch shape; verify the API in `docs/4_apis.md`:
```kotlin
execute {
    document("AndroidManifest.xml").use { doc ->
        doc.removePermissions(setOf("android.permission.INTERNET"))
    }
}
```
- Group options by permission family (location/contacts/sms-call-log/phone/
  sensors/calendar/nearby; camera-mic/storage/notifications) so users opt into
  breaking changes.
- Reverse-iterate `uses-permission` and `uses-permission-sdk-23` nodes matching
  `android:name`, remove, count and log the number removed.
- Pitfalls: only exact names are removed; companion permissions (for example
  `ACCESS_NETWORK_STATE`) are not auto-removed; removing `INTERNET` breaks
  online features, so gate it behind an option and document the impact; cap
  legacy permissions with `maxSdk` where manifests split them.

## 5. MicroG / GmsCore signature spoofing
Support-patch shape using shared helpers. Stub client-side gates only; never
claim it can forge a server verdict.
- Client Play Integrity gate: find the method containing the failure log
  string, then prepend a success-object return using a `new-instance` of the
  success type discovered in the method's own success path.
- `isGooglePlayServicesAvailable(...)` -> `returnEarly(0)`; service-check
  throwers -> `return-void`.
- Credential provider checks on device availability can be forced to `false`
  only after verifying which credential path the app takes.
- Rewrite GMS strings/permissions/actions/authorities/credential types to the
  vendor group (`org.microg` or configured id) where the app expects them.
- Manifest `<meta-data>`: set spoofed package name and signature values
  (original cert SHA-1), vendor package, `<queries><package>`, and the fake
  package signature permission.
- Inverted availability note: under Root Mount the original installer is
  visible, so the MicroG patch is unavailable/skipped there; under a re-signed
  standard install it is required. Do not enable both at once.
- Root signals: stub every boolean provider feeding flags (library check,
  legacy system-path check, su-path detection) with `returnEarly(false)` when
  the flag reaches analytics or server parameters.
- License-SDK local checks (signature + installer): stub entry points with
  `returnEarly()`, force local-check booleans to `true`, and enforce a minimum
  matched-site count (fail the patch when the count is too low) rather than
  an unconditional pass.
- Firebase cert spoof (when the app sends `X-Android-Cert`): replace the
  hex-encoder result feeding FirebaseInstallations headers with the original
  cert SHA-1 constant. Keep MicroG cert and Firebase cert options in sync;
  without it Firebase Installations can return `403`. SHA-1 (header) and
  SHA-256 (Compatibility `signatures`) are different fields; record both.

## 6. Force display refresh rate
- **Extension**: on a lifecycle hook, pick the highest `Display.Mode` at the
  current physical resolution and set `attrs.preferredDisplayModeId` and
  `window.setAttributes(attrs)`. Save/restore the previous mode on toggle-off.
- **Inline smali**: inject a synthetic static helper called from
  `onCreate`/`onResume` with zero local registers. Set both
  `preferredDisplayModeId` and `preferredRefreshRate` (ceiling option such as
  `max`/`120`/`90`; use values slightly above nominal so the mode engages).
  Wrap in try/catch-all.
- Pitfall: `preferredDisplayModeId` alone is insufficient on some OEMs, which
  is why the inline variant also sets `preferredRefreshRate`.

## 7. Client-vs-server rule (read first)
Three mechanisms, three verdicts:
1. **Local cert/signature check** (hash compared on device) - patchable on
   re-signed builds (return the original digest or `returnEarly`).
2. **Client Play Integrity gate** (token requested, failure handled locally) -
   stubbable, but only changes the local path.
3. **Server verdict** (backend endpoint demanding `PLAY_RECOGNIZED` bound to
   the original signing cert) - **not fixable by any client patch**. Re-signed
   builds fail login. The working configuration is Morphe Root Mount (bind
   over the stock install so package/cert/data dir are original) with root
   signals spoofed. Classify which mechanism an app uses before patch work
   starts (`apk-analysis` feasibility gate).

## 8. Eight-category recipes (`com.example.app`)
Each recipe assumes targets from `workspace/<app>/targets.md`; anchor on the
emitted descriptors, not on names below. Package/class names are placeholders.

### 8.1 Ads (all SDKs + UMP)
- Gate the load/show boundary, not the view: fingerprint the SDK load/request
  method (`loadAd`, `loadRewardedVideo`, mediation init) and `returnEarly()` or
  replace the show call behind an option. Keep callbacks safe (reward listener
  must still grant if the app awaits it; prefer auto-granting locally).
- Batch third-party SDKs (`applovin`, `ironsource`, `unity3d/ads`, `mintegral`,
  `vungle`, `adcolony`, `inmobi`, `pangle`, `chartboost`, `startapp`) by
  fingerprinting their init/load boundary classes; no SDK-specific dependency.
- UMP/GDPR: stub `requestConsentInfoUpdate`/consent form launch and force local
  `canRequestAds`/status getter to granted only when no server consent verdict
  exists. Manifest ad permissions (`AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`) can
  be removed with `document("AndroidManifest.xml")` when opt-in.
- Verification: run the smoke test and check no ad load call remains in the
  patched smali; keep ad-free behavior default-on only if the user opted in.

### 8.2 Entitlements & paywalls
- Local boolean getters (`isPro`, `isPremium`, `isSubscribed`, `hasActiveSubscription`)
  and local billing/RevenueCat adapters: `returnEarly(true)` on the getter or
  force the entitlement object field; hide paywall/upsell activities with
  `document`/manifest or stub their launch intent.
- Flow adapters (billing client, RevenueCat, Adapty, Qonversion) need the local
  purchase-state method, not a network call; keep purchase/restore entry points
  safe when offline.
- **Server-validated** receipt/entitlement checks (`verifyReceipt`,
  `verifyPurchase`, server entitlement API) are `[SERVER-VALIDATED]`: do not
  write a client unlock for them. Patch only a local gate proven by smali
  evidence, or document Root Mount/server work.
- Verification: test both `isPro` true and a paywall-launch target if both exist;
  assert no server-verdict method was stubbed.

### 8.3 Telemetry & trackers
- Firebase Analytics/Crashlytics/Perf, Sentry, AppsFlyer, Adjust, Branch,
  Mixpanel, Amplitude, OneSignal, Segment, Braze: stub SDK init/start and
  event/capture/identify calls at their boundary (`returnEarly()` on boolean
  init or void no-op), keeping app startup intact.
- Use a single `<Behavior>Fingerprint` per SDK boundary; add option to disable
  only analytics while preserving crash reporting if requested.
- Strip tracking query params (`utm_*`, `fbclid`, `gclid`) with
  `replaceStrings(...)` or at URL builder methods; remove extra manifest
  tracking permissions via `document("AndroidManifest.xml")`.
- Verification: smoke test starts app; patched smali has no event call in the
  selected methods; never claim telemetry blocked if it is sent by a server.

### 8.4 UI / theme / visuals
- Dark/AMOLED palette: `resourceXml("res/values/colors.xml")` (or per-qualifier
  `values-night`) rewrite dark/surface colors to `#FF000000`; `styles.xml`
  override theme parent/colors. Keep text contrast and `values-night` parity.
- `FLAG_SECURE`: clear `0x2000` at `addFlags`/`setFlags` call sites or in a
  lifecycle extension (`window.clearFlags(FLAG_SECURE)` on resume; re-apply
  because apps re-add it). Mask the register for `setFlags`.
- Refresh-rate lock: set `preferredDisplayModeId`/`preferredRefreshRate` on
  `WindowManager.LayoutParams` at `onCreate`/`onResume`, save/restore on toggle.
- Promo/upsell clutter and watermarks: hide the container (`android:visibility`
  via `resourceXml` on layout) or replace watermark strings; keep layout IDs from
  the scan output.
- Verification: smoke test applies resources; check XML edits parse and the
  target layout/string resource still exists.

### 8.5 Nags, popups & friction
- In-app review (`ReviewManager.requestReviewFlow/launchReviewFlow`), forced
  update (`AppUpdateManager.getAppUpdateInfo/startUpdateFlow`), rate dialogs,
  onboarding/login blockers: `returnEarly()` on the deciding gate or remove the
  launch call; preserve explicit user-initiated flows if an option separates
  them.
- Splash delays: remove `postDelayed` handoff or gate the SplashActivity; keep
  app startup path valid.
- Store nag/update strings are secondary evidence; prefer the deciding method.
- Verification: smoke test startup; patched target method returns/skips as
  intended; no infinite launch loop introduced.

### 8.6 Privacy & hardening
- `allowBackup=true` / `debuggable=true`: rewrite manifest attributes with
  `document("AndroidManifest.xml")` (use `resourceXml` for compiled XML edits).
- Exported components: restrict `android:exported` only after checking callers
  from the scan; do not break launcher/intent-filter entry points.
- Root/emulator/VPN detection: `returnEarly(false)` on local detection methods
  (`isRooted`, `isEmulator`, `isVpnActive`, `isGooglePlayServicesAvailable=0`);
  keep server-sent flags in mind — local bypass may not satisfy a backend.
- Remove tracking/ads permissions when opt-in; document broken features.
- Verification: manifest parse + smoke test; assert only intended permissions
  are removed and launcher activity remains exported.

### 8.7 Re-signing & integrity
- Local cert/signature digest checks: patch the local comparison/digest gate
  (`returnEarly` or return original digest/header), but first classify whether
  the verdict is client-local or server-validated.
- `X-Android-Cert` / `X-Android-Package` headers: replace with original cert
  SHA-1 only if the backend accepts that cert; otherwise not fixable client-side.
- PairIP / Play Integrity / SafetyNet / LVL: inspect native/VM/licensing
  evidence first; these are `[SERVER-VALIDATED]` in the scan output. Document
  Root Mount/original-signature strategy instead of blind client stubs.
- Verification: smoke test; if server-validated, assert no client-stub patch is
  shipped and report the required non-client strategy.

### 8.8 Native & cross-platform
- Flutter: inspect `libapp.so`/`libflutter.so` (Blutter if installed) and patch
  AOT snapshots with length-preserving `rawResourcePatch`/`resourceFile` writes
  only after symbol mapping; `tools/auto_extract.py` emits the AOT magic offset.
- Unity IL2CPP: match `global-metadata.dat` with `libil2cpp.so`; prefer managed
  DEX hooks when available and native symbol inspection otherwise.
- React Native: hook the JS bridge/native modules or verified strings; never
  blind-patch minified `index.android.bundle`.
- Native JNI: identify the Java `native` declaration and `System.loadLibrary`
  call, then inspect the matching `.so` symbol (`JNI_OnLoad`, JNI exports) before
  any binary edit. Prefer Java-side stubs when the native method only gates UI.
- Verification: patch applies cleanly (`./gradlew test`), native file length is
  preserved, and the Java/native boundary is exercised by the smoke test or
  documented as device-only.

## Placeholder policy
Use `com.example.app` only. Never hardcode third-party app package names or
app-specific fingerprints.

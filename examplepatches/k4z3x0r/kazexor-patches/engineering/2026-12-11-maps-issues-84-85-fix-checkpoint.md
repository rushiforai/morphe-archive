# Engineering Checkpoint — Google Maps X0R Issues #84 & #85 Fix (2026-12-11)

## Verified Root Causes

1. **Issue #84 (`[Bug][Maps X0R] Map not working` on `com.google.android.apps.maps.x0r`, Android 17, `paused=true`):**
   - Re-signed and side-by-side cloned Google Maps (`com.google.android.apps.maps.x0r`) sent non-official `X-Android-Package` and `X-Android-Cert` HTTP/Cronet/URLConnection headers and re-signed APK certificate SHA-1/SHA-256 digests, causing Google's tile/Paint/Search/Directions RPC backends to reject requests even with Master Pause enabled.
   - Google Maps' bundled `GoogleSignatureVerifier` and `GooglePlayServicesUtilLight` checks were not bypassed.
   - `mapsCleanRoomClonePackagePatch` lacked `@string` authority guards, `taskAffinity`/`readPermission`/`writePermission` relocation, `content://` URI rewriting, and `finalize` ordering.

2. **Issue #85 (`bug(<app>): Map doesn't implementing microg re` on `com.google.android.apps.maps`, Android 17, `microgVariant = microg_re`):**
   - `mapsCleanRoomMicrogBridgePatch` only rewrote 8 DEX string literals and omitted `"com.google"` -> `"app.revanced"` (AccountManager Google account type), 60+ MicroG-RE `*.service.START` / location / auth / identity / phenotype actions (verified directly against `microg-re` `AndroidManifest.xml`), manifest C2DM/GSF/Auth permission & action rewriting, `PHENOTYPE_UPDATE_BROADCAST` receiver permission stripping, `SPOOFED_PACKAGE_NAME` & `SPOOFED_PACKAGE_SIGNATURE` (`38918a453d07199354f8b19af05ec6562ced5788`) metadata, `GoogleSignatureVerifier` / `GooglePlayServicesUtilLight` / Phenotype `FLAG_SYSTEM` relaxation, and `finalize` ordering.
   - Screenshot evidence from #85 also showed the default floating `X0R` pill (`topMargin = 72dp`) overlapping the top-right Google Account avatar button.

## Clean-Room Fixes Implemented (`modified_by = 0`, 23 Suites Preserved)

- Added `MapsApiIdentityBridge.java` (100% clean-room, zero reflection, API 28+ `SigningInfo` outlined for AnimalSniffer API 26, stays active under Master Pause): normalizes `X-Android-Package` & `X-Android-Cert` headers (SHA-1/SHA-256, case/colon preserved) and intercepts `MessageDigest` strictly over this APK's own signing cert DER bytes.
- Extended `MapsPatchKernel.kt` with subtype-aware `redirectVirtualCalls`, ART-verifier-safe HTTP header instrumentation, scoped `X-Android-Package` builder bridge, `GoogleSignatureVerifier` + `GooglePlayServicesUtilLight` + Phenotype `FLAG_SYSTEM` guards, and complete `MapsMicroGRouteTable` (MicroG-RE `app.revanced` + Morphe GmsCore `app.morphe`).
- Updated `MapsSettingsHubPatch.kt` and `MapsSystemAndCoexistPatches.kt` (`finalize`-ordered Clone & MicroG-RE DEX rewriting, full manifest metadata/queries/permissions).
- Shifted default floating `X0R` pill `topMargin` from `72dp` -> `132dp` (`MapsX0RRuntime.java`) and Live HUD `116dp` -> `176dp` (`MapsLiveHud.java`) so the Google Account avatar is unobstructed.
- Added unit tests in `MapsApiIdentityBridgeTest.java` and `MapsExtensionSyncTest.kt`.

## Play Protect Uncertified Device Follow-Up Fix (`#84` Screenshot Feedback on `v1.106.2`)
- **Verified Symptom (`thebahdguyy`, Samsung SM-S928B, Android 17 / API 37, `v1.106.2`):** Full-screen `Google Play Protect — This device isn't Play Protect certified` (`Go to google.com/maps` | `Close`) launched by Google's bundled `com.google.android.gms.gmscompliance` client (`UncertifiedDeviceActivity` + `Activity.finish()`).
- **3-Layer Clean-Room Fix (`MapsPatchKernel.ensureDeviceCertificationGuardInstalled` & `MapsApiIdentityBridge`):**
  1. Neutralizes Google's `GmsDeviceCompliance` status object (structurally matched via `toString()` containing `ENFORCE`/`DO_NOT_ENFORCE`/`NOT_SET`/`UNKNOWN`, forcing `(I)V` constructor to `DO_NOT_ENFORCE` and `()Z` check to non-enforcing with verified polarity).
  2. Redirects `Context.startActivity` and `Activity.finish`/`finishAffinity`/`finishAndRemoveTask` ONLY inside DEX methods referencing `UncertifiedDeviceActivity` (safe inside merged R8 lambda dispatchers), dropping `UncertifiedDeviceActivity` launches and suppressing only the immediate follow-up `finish()` on the same `Activity` within a 500ms window.
  3. Defense-in-depth short-circuit inside `UncertifiedDeviceActivity.onCreate(Bundle)` immediately after `super.onCreate(p1)` calling `finish(); return-void`.

## Verification Limitations (Rule 17)
- No stock Google Maps APK or physical Android device is present locally (`NOT_RUN` for Morphe CLI `--validate` on stock Maps APK and physical ADB testing; reporters #84 and #85 must confirm on-device after release).

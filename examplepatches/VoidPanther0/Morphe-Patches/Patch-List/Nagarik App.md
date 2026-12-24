# Nagarik App

- Package: `com.yajtech.nagarikapp` (Google Play ID is the same)
- Analyzed version: 2.0.112 (309)
- minSdk 32, targetSdk 36
- Distribution: XAPK (base + ABI/density splits)
- Type: Flutter app - security logic is AOT Dart in `libapp.so`; patches below only reach the Android shell
- High-security: yes (government identity app). Re-signing breaks Play Integrity, and the signature, SSL pinning and premium gates cannot be patched from smali.

## Patches

| Patch | Target | Hook | Status |
|---|---|---|---|
| Bypass safe_device root check | `Lie/b;->S(Landroid/content/Context;)Z` | `returnEarly(false)` | implemented |
| Bypass RootBeer root check | `Lna/e;->c()Z` | `returnEarly(false)` | implemented |
| Disable Firebase Analytics event logging | `Lcom/google/firebase/analytics/FirebaseAnalytics;->logEvent(Ljava/lang/String;Landroid/os/Bundle;)V` | `returnEarly()` | implemented |
| Allow screenshots | `Lrb/a;->onMethodCall(...)` `const/16 v1, 0x2000` | constant -> `0x0` | implemented |
| Hide developer options and USB debugging status | `Lzb/a;->onMethodCall(...)` two `move v2, v3` | `const/4 v2, 0x0` | implemented |
| Ignore mock location flag | `Lbc/a;->b(Lcom/google/android/gms/location/LocationResult;)V` | `isFromMockProvider` result -> `0` | implemented |
| Hide root detection details | `Lie/b;->N()Z`, `Q()Z`, `j()Z`, `k()Z`, `Lg9/e0;->z()Z` | `returnEarly(false)` each | implemented |
| Disable Firebase Analytics collection metadata | `AndroidManifest.xml` | add `firebase_analytics_collection_enabled=false` | implemented |
| Disable Crashlytics crash reporting | `AndroidManifest.xml` | add `firebase_crashlytics_collection_enabled=false` | implemented |
| Add InAppWebView FileProvider | `AndroidManifest.xml` | declare `InAppWebViewFileProvider` + `@xml/provider_paths` | implemented |

## Not patchable

| Candidate | Why |
|---|---|
| Signature verification | Dart guard in `libapp.so`; dex signature readers are unverified inputs |
| SSL pinning | Dart `SecurityContext` in `libapp.so`; no Java pinning, no network security config |
| Premium / feature gates | Dart-only; no billing SDK in the shell |
| Root detection in Dart | `libapp.so` (`NagarikAppRootDetectionScreen`, `_checkIsDeviceRooted`) |
| Emulator gate | Inline brand/fingerprint chain in `zb/a->onMethodCall`; no stable single gate |
| Ads | No ad SDK present |

## Notes

- The shell patches only change what the Java layer reports. The Dart layer and the server can still reject a re-signed or rooted build.
- Allow screenshots is a security-negative patch: protected screens, including citizenship documents, become capturable. Default off.
- Hide developer options, Ignore mock location and Hide root detection details only change reported flags; they do not change system state or the underlying checks.
- Bypass safe_device root check and Bypass RootBeer root check cover the two aggregate gates; Hide root detection details covers the entries behind the details map.
- Disable Firebase Analytics collection metadata blocks SDK collection at startup; Disable Firebase Analytics event logging blocks the event sink. They are independent.
- Disable Crashlytics crash reporting means crashes are no longer reported. Default off.
- Add InAppWebView FileProvider uses the manifest package for the authority; if the package changes, the authority must change too.

# Testing

Device: Moto G Play 2026 (serial ZY32M787R8), Android 16, arm64-v8a. Target: V8.1 Clone, SHA-256 `1226331F…4D97D`.

## 2026-12-05 evidence

| # | Test | Result | Evidence |
|---|---|---|---|
| T1 | Stock V8.1 installs and launches | pass | `pm path`, pid present |
| T2 | Installed base.apk matches our V8.1 | pass | pulled base.apk, SHA-256 identical |
| T3 | Debuggable rebuild installs and runs | pass | `run-as` works, pid present |
| T4 | Loader writes 24 cores to `code_cache/primemods_dex` | pass | 24 files, all `dex\n035\0` |
| T5 | Plaintext cache core is used, no cipher needed | pass | junk-file test (kept), patched marker run (see T6) |
| T6 | Patched `core_23` runs on a fresh install, first launch | pass | `PRIMEMARK` present in mapped `core_23.dex` memory (dd + grep, 1 hit); logcat `PRIMEMARK` line |
| T7 | Premium patch (`A36`, `A38`, `getLong` ×2, `IGUtils.isPrivate`, `getIgObject`) builds and loads | pass (partial) | `smali a` exit 0; app runs 60 s with no `FATAL EXCEPTION`, `UnsatisfiedLinkError`, `VerifyError` |
| T8 | Premium visible in the UI | pass (operator-confirmed) | Operator logged in on device and reports premium active until 2099. Screenshot of the login screen before login, `work/v8.1/shot1.png` |
| T9 | Premium action shows no paywall | not yet tested | Operator has not reported on a premium-gated action |
| T10 | Signature check passes on re-signed build | not tested | signature patch not implemented |
| T11 | Update dialog gone | not tested | update patch not implemented |
| T12 | Analytics tags silent | not tested | analytics patch not implemented |

| T13 | Update check disabled (`UpdateNotification.checkUpdate` → no-op) | builds, launches, no fatal | `smali a` exit 0; app running 60 s; no `FATAL EXCEPTION` |
| T14 | Analytics uploads disabled (`IGAnalytics2SimpleUploader.HqE`, `IgAnalytics2TaskBasedUploader.HqE`, `AnalyticsUploadAlarmReceiver.onReceive`, `TigonUnexpectedErrorReporter.report` → no-op) | builds, launches, no fatal; **effect unverified** | No network capture yet, so uploads not measured as stopped |
| T15 | Crash reporting disabled (`CrashHandler.sendCrashToDeveloper` → no-op) | builds, launches; **effect unverified** | Not triggered |
| T16 | Ads disabled (`InstaPrime.disableAds` → true, `SubscriptionManager.initAds` → no-op) | builds, launches; **effect unverified** | Feed not reached (login screen) |
| T17 | Login screen after all patches | pass | `work/v8.1/shot2.png` |
| T18 | Operator logged in; home feed, stories and reels load with patches | pass (operator session, screenshot) | `work/v8.1/shot3.png`, pid 28606 still running. No sponsored post seen in the first screen, which is not a proof of ad removal |
| T19 | Analytics/ads/trackers stopped? (host capture, patched build, ~2 min feed scroll) | **FAIL: trackers still active** | Method: PC logging proxy (`work/v8.1/proxylog/ProxyLog.java`, port 8888) + phone `settings put global http_proxy`. `tcpdump` can't capture as the shell user. Log: `work/v8.1/proxylog/hosts-patched.log`. 32 unique hosts. Still contacted: AppsFlyer (`z8olx2.cdn-settings.appsflyersdk.com`), CleverTap (`eu1.clevertap-prod.com`), Firebase logging (`firebaselogging.googleapis.com`), ad SDKs (Pangle `api16-*.pangle.io`, `api16-access-ttp.tiktokpangle.us`, Unity `gateway.unityads.unity3d.com`, Vungle `logs.ads.vungle.com`, Rayjump `analytics-ios.rayjump.com`, DoubleClick `googleads.g.doubleclick.net`/`pubads.g.doubleclick.net`), Meta `graph.facebook.com`, `z-m-gateway.facebook.com`. Proxy unset and stopped afterwards |

## Ad and tracker SDK search (2026-12-05)

- Searched all 24 decrypted cores (`work/v8.1/smali-core`) for package names: AppsFlyer (`com/appsflyer`), CleverTap (`com/clevertap`), Pangle (`com/bytedance/sdk/openadsdk`), Unity (`com/unity3d/ads`), Vungle (`com/vungle`), Rayjump, Taboola, Firebase Analytics, Google Ads. No matches for any of them except a few AdMob and Firebase Datatransport classes in `core_18`.
- Searched all cores for SDK domain and class-name strings (`appsflyersdk`, `clevertap`, `pangle`, `unityads`, `vungle`, `rayjump`, `doubleclick`, `FirebaseAnalytics`, `AppsFlyerLib`, `CleverTapAPI`, and similar): no hits, apart from one unrelated list string.
- Conclusion so far: these SDKs are either obfuscated with no readable names or stored in assets we haven't decrypted (`assets/lib/libs.spo`, `assets/InstaPrime.zip`, or the native libraries). Not resolved.
- Time-boxed check (option 1), result: **no readable SDK code found.**
  - `assets/InstaPrime.zip` holds only `id_name_mapping.igprime` (2.1 MB) and `mc_overrides.igprime` (110 B). Both are base64-looking encrypted blobs, not readable mappings.
  - `assets/lib/libs.spo` (26 MB) has a binary header (`00 01 c0 50 01 af ab 05 …`) with no readable structure.
  - All 18 native libraries in `lib/arm64-v8a/` searched for AppsFlyer, CleverTap, Pangle, Unity, Vungle, Rayjump, DoubleClick, Google Ads, Taboola, Firebase: no matches. Only generic `sentry` strings in libc++ and libprimemods.
  - Decision: option 1 is a dead end without decrypting `libs.spo` or the mapping blobs, which is a separate multi-session job. The SDK hosts may also be reached by server-driven code that isn't on the device.

## DNS-level blocking attempt (2026-12-05)

- Set `private_dns_mode=hostname`, `private_dns_specifier=dns.adguard-dns.com` via `adb shell settings`.
- Result: DNS resolution failed for all hosts, including `instagram.com` (`ping: unknown host`). Likely cause: this Wi-Fi network blocks encrypted DNS (TCP 853), or the bootstrap lookup for the DoT hostname failed. Not confirmed.
- Reverted with `private_dns_mode=off`. Resolution and ping recovered (`instagram.com` 72–153 ms).
- Latency impact: not measured, since the setting never worked.
- Next: plain DNS through the Wi-Fi network settings (94.140.14.14 / 94.140.15.15), set by the operator on the phone, or the router.

## Wi-Fi static DNS (2026-12-05, later)

- Operator set the Wi-Fi network to static IP with DNS `94.140.14.14` / `94.140.15.15`. The phone's Wi-Fi link properties confirm the AdGuard DNS servers are in use (`dumpsys wifi`, `dumpsys connectivity`). Gateway `10.0.0.1`, phone `10.0.0.190/24`.
- Resolution still works. Ping `instagram.com` avg 312 ms (earlier 112 ms, measurement not repeated).
- **Tracker and ad hosts still resolve to real IPs** on the phone: `googleads.g.doubleclick.net`, `pubads.g.doubleclick.net`, `logs.ads.vungle.com`, `analytics-ios.rayjump.com`.
- PC-side checks: AdGuard `94.140.14.14` and Mullvad `194.242.2.3` both return real IPs for the same hosts, and for `z8olx2.cdn-settings.appsflyersdk.com` and `eu1.clevertap-prod.com`. Public ad-blocking DNS doesn't cover these app-specific endpoints.
- Next options: (a) a local-VPN blocker app on the phone with custom host rules (no root needed), or (b) a router or Pi-hole/AdGuard Home with exact-hostname block rules for these hosts.

## Notes

- Loader behaviour: if any file in `code_cache/primemods_dex` is missing, the loader regenerates all cores, overwriting ours. Shipping all 24 cores and copying all of them in the hook avoids this.
- The hook is in `IGPrime.<clinit>` (classes2) and `InstaPrimeComponentFactory.<clinit>` (classes). It writes `stamp_2147483647`, then copies all 24 cores.
- The premium patch replaces native methods with smali bodies in `core_23`. Source: `work/v8.1/premium-c23/`.
- Test APK: `C:\Users\Ovi\apks\instaprime-v8.1-premium-test.apk` (debug-signed, not for distribution).

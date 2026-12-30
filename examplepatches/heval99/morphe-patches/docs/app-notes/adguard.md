# AdGuard

`com.adguard.android`, `COMPATIBILITY_ADGUARD`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-28 against com.adguard.android 4.16.1 (versionCode 42421001), the official
CDN APK supplied by the owner: 81 MB, all four ABIs, signer CN=Adguard, O=Adguard, cert
SHA-256 bdcc3c69c26d4627773ae6d7e7e5b2c89e94ed8dc02261525ff80ac4c9412db7. AdGuard is not
distributed on Google Play. R8 rotates the class names every release; the patch anchors on
stable strings and shapes instead:
  PlusManager        LK0/b    ("Failed to get state from backend. Remaining retry count: ")
  PaidLicense        LN0/i$n  ("PaidLicense(licenseKey=")
  LicenseDuration    LN0/i$l$a ("Lifetime")
  Backend supporter  LN0/f    ("The Backend response is null, let's provide the Unknown Plus state")
Enable Premium injects a lifetime Family PaidLicense and forces the cached/set/fetch/promo
paths to it; activateLicenseKey, when present, returns early. Verified by AdGuardSmokeTest
(helper, three returning callers, setPlusState overwrite), a CLI run without -f and a
decompile of LK0/b. Runtime NOT_RUN.
No ad SDK (it is an ad blocker) and no third-party telemetry SDK classes (the package scan
found no Firebase, AppsFlyer, Crashlytics, Braze, Segment, Adjust, Amplitude or Mixpanel
classes), so this app ships the premium patch only.

2026-12-06 (issue #221): AdGuard also publishes an Android TV build of the same version
(4.16.1, versionCode 42421002, same package, same signer, https://agrd.io/tvapk). It is a
separate R8 run - PlusManager LE0/b, PaidLicense LH0/g$n, LicenseDuration LH0/g$l$a - and the
FingerprintProbe reports every AdGuard fingerprint OK-unique on it; activateLicenseKey is
absent there, which the patch now resolves by shape instead of an optional Fingerprint.
The TV APK carries its own versionCode and the patcher refuses two AppTargets with the same
version string, so it is declared as its own Compatibility with formFactor TV (the patcher
models a second form factor of one package this way); the phone entry stays MOBILE.
Smoke-tested on both fixtures (AdGuardSmokeTest, AdGuardTvSmokeTest) plus a CLI run without
-f on the TV APK; runtime NOT_RUN (no TV device or TV AVD).

2026-12-10: both builds updated to 4.16.2 (official GitHub release v4.16.2, published
2026-12-08; phone 42422001, TV 42422002, same signer, four ABIs). FingerprintProbe 8/8
OK-unique on each build (R8 names rotated, strings/shapes unchanged). AdGuardSmokeTest and
AdGuardTvSmokeTest 1/0 each; CLI 2.1.1 without -f Applied "Enable Premium" on both;
independent bytecode verification PASS (outputs byte-identical); runtime NOT_RUN.

2026-12-13: "Disable update check" added for both builds; the TV fixture is now the agrd.io CDN
build of 4.16.2 (42422002, same signer; a rebuild with a different SHA-256 than the GitHub asset).
Smoke tests, FingerprintProbe, CLI 2.7.0 without -f, full comparison and semantic review PASS on
both builds for both patches; runtime NOT_RUN.

2026-12-17 (issue #221): opt-in "Log filter update errors" for both builds. The filter library
(com.adguard.flm, not obfuscated) sends its errors to FlmLogger, whose callback the app never
sets, and the app drops UpdateResult.filters_errors; the patch logs both under the tag
"AdGuardFLM" (FlmLogger.error$flm_release at index 0; FlmAdapterImpl.updateFilters /
updateFiltersByIds / forceUpdateFiltersByIds before each return-object). Anchors are those
library class and method names, identical in the phone and TV builds. AdGuardSmokeTest and
AdGuardTvSmokeTest pass; FingerprintProbe OK-unique for the new fingerprints on both builds; CLI
without -f applied it on both, and a whole-APK method comparison showed only those 4 methods
changed. The opcode-guard fix leaves Disable update check's output identical. Runtime NOT_RUN.

2026-12-18: both builds updated to 4.16.3 from the official developer links (phone https://agrd.io/apk
42423001, TV https://agrd.io/tvapk 42423002; same signer, four ABIs). FingerprintProbe OK-unique on the
phone build; on the TV build UpToDateToString matches two toString methods as on 4.16.2, which
Disable update check resolves by the update-info superclass (matchAllOrNull; it picked i/d$d$b).
AdGuardSmokeTest and AdGuardTvSmokeTest PASS; CLI 2.7.0 without -f applied all three patches on both
builds, and a whole-APK comparison showed only the intended methods changed (phone 10, TV 9) with
resources byte-identical; runtime NOT_RUN.

2026-12-21 (#221): "Retry failed filter downloads" (default on, both builds). The user's AdGuardFLM log
showed filter downloads breaking off ("HttpClientBodyError: error decoding response body") and the
same download working seconds later. FlmAdapterImpl.updateFiltersByIds / forceUpdateFiltersByIds
hand their arguments to FilterUpdateRetry at index 0 and their result to it before each
return-object; filters failing with an HTTP client error (or a null result) are downloaded again up
to twice (1.5 s, 3 s pauses, never on the main thread) and the results merged via
UpdateResult.copy$default. pullMetadata's null result gets the same retries. AdGuardSmokeTest and
AdGuardTvSmokeTest PASS (8 tests); FingerprintProbe OK-unique for the three fingerprints on both
builds; CLI 2.7.0 without -f applied it on the TV build. Runtime (TV build, morphe-test emulator):
with the network off it retried twice and showed the stock "Failed to update filters"; with the
network restored during the pause the first retry hit the same body-decoding error and the second
succeeded, Updates then showing "All done". Phone runtime and a full comparison NOT_RUN.

## Until 25 December 2026, from inside the entry

2026-12-19 (#221): Log filter update errors also logs FlmLogger.warn and a start line at the top of each
FlmAdapterImpl update call (with the requested filter ids for the by-ids calls), so a log without it
shows the patch is not in the app. AdGuardSmokeTest and AdGuardTvSmokeTest assert every hook; the new
warn fingerprint is OK-unique on both builds; CLI without -f applied it on both. Runtime NOT_RUN.

## Newer notes
2026-12-26: a smoke test applies all four patches together; "Retry failed filter downloads" and "Log filter update errors" hook the same two
update methods.

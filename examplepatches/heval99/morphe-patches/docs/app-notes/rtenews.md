# RTÉ News

`ie.rte.news`, `COMPATIBILITY_RTENEWS`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-27 against ie.rte.news 10.0.2 (versionCode 440, APKPure XAPK merged with
APKEditor, armeabi-v7a only; signer CN=Karina Carroll, OU=RTÉ Publishing, O=RTÉ, cert SHA-256
fe9b87e6...2117). Compose/Kotlin app, app modules R8-renamed, no PairIP and no billing. The ad
is an app widget, not an SDK slot: the article renderer builds an RteAdContainer (advertising
info + AdView), calls AdView.loadAd(request), and a Compose block draws the "ADVERTISEMENT"
heading and hosts the view ("adContainer" is its parameter name; "Ad request targeting: " is
the loader's log line). Disable ads returns from that block, so neither heading nor empty
placeholder is laid out, and removes the loadAd call so no request is made; the AdView and its
request object are still built, and the OneTrust consent stack is untouched.
RteNewsSmokeTest asserts both hooks. The CLI (no -f) applies the patch and changes the two
methods; resources.arsc and AndroidManifest.xml stay byte-identical. The APK is armeabi-v7a
only, which the x86_64 emulator refuses (INSTALL_FAILED_NO_MATCHING_ABIS), so the runtime check
used a copy with lib/ stripped and re-signed for both builds: stock shows the "ADVERTISEMENT"
heading and an empty black AdView placeholder in an article; the patched build shows the same
article with no heading and no placeholder, and no crash. That stripped copy is a test vehicle
only - the shipped APK keeps its libs.

## Until 25 December 2026, from inside the entry

2026-12-14: updated to version 10.0.5 (versionCode 442, Play merged, same signer). RteNewsSmokeTest passes, real
probe PASS, CLI 2.7.0 without -f applied Disable ads; full comparison 2/2 methods (the ad block composable and
its loadAd call), none unintended; independent semantic review PASS. Runtime NOT_RUN.

2026-12-15: added Disable telemetry for Raygun crash reporting (com.raygun.raygun4android, names kept;
no Firebase Analytics/Crashlytics in the app): every RaygunClient enableCrashReporting (2), send (4)
and enableRUM (2) overload returns at once, and CrashReporting.postCachedMessages (the stored-report
flush at the end of init) returns too; init and setVersion stay stock. XtremePush, OneTrust and
Gigya untouched. RteNewsSmokeTest asserts every hook and the stock init path; FingerprintProbe
(2 OK-unique), CLI without -f and the full stock-vs-patched comparison (9 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.

## Newer notes

2026-12-26, "Disable update prompts" (on): hides "Update RTÉ News App?" ("No Thanks"). One use case compares the versions and
answers which dialog to show, or null. It reads the server's `AppUpdateInfo(isForced=`; when that is not forced the patch treats it
as no update, a way the check already has. With isForced the check is stock, so "Update Required" still shows.
Not in stock: no settings string about updates (the four `app_update_alert_*` texts are the dialog itself), and the check reads
only the installed version and the server's answer, no stored choice.
Unit and smoke tests, CLI apply without -f (defaults and all opt-ins) and the stock comparison pass. Emulator: test copies that call
themselves 00.0.5 are below the server's minimum version; stock asks in 3 of 3 starts, patched in none of 3. An article opens.
"Update Required" NOT_RUN: the server sends no forced update.

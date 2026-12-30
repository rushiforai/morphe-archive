# Futbin

`com.futbin`, `COMPATIBILITY_FUTBIN`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-09-27 against com.futbin 27.02 (versionCode 7002, user-supplied
APKPure APK). The app code is obfuscated, but all ads run through Google Mobile
Ads (the app's own `x.cv3` ad manager only calls the GMA surface, and the Nimbus
mediation SDK renders AdMob through it), so the "Disable ads" patch hooks that
stable library surface (initialize, every load/loadAd and the app-open
preloader). Futbin+ premium is account-linked (Play purchase is linked to the
Futbin account server-side), so premium is out of reach - ads only.

2026-10-13: the "27.5" (versionCode 7005) target added 2026-10-07 was REMOVED. That APK
(Aptoide user store "superpocket") is a rebuilt repack, not a Futbin release: signed by
CN=Jx Clarynx (cert SHA-256 bd6515d3...fc6b) instead of FUTBIN (1cf7ff75...e904), with
an injected classes7.dex whose exported launcher activity fetches remote JSON, collects
device/carrier info and shows WebView overlays (adware). Genuine releases are numbered
27.05, 27.06; check the FUTBIN signer before using any Futbin APK.

2026-10-14 re-verified on genuine builds (signer O=FUTBIN, 1cf7ff75...e904): 27.02 (7002),
27.05 (7005), 27.06 (7006). The "only GMA" claim above was wrong. Nimbus also renders through
its own Moloco/Mintegral/Vungle demand: the GAM controller falls back to a Nimbus interstitial
when it has no GAM one. The squad builder shows an Anzu video panel that only premium hides.
GMA-only hooks also left in-list ad slots visible (empty). "Disable ads" now forces the app's
isAdAllowed preference ("preferences.ad.allowed.key") to false, so every placement hides
itself and the SDKs are never started. It also no-ops, by log-line prefix (R8 names rotate:
x.cv3 -> x.nk4), the FbApplication GAM/Nimbus init ("Ad Log -> int GAM"), the GAM
interstitial show, Nimbus init and its interstitial/bottom/in-feed requests. It forces the
premium branch of the Anzu init ("Ad Log -> init Anzu") and keeps the GMA hooks. Every hook is
mandatory. The app calls no MobileAds static besides initialize. Smoke test and CLI
disassembly pass on all three. Emulator 2026-10-14 (27.06, 2 GB and 4 GB AVDs): the patched
app starts and stays up with no crash; the stock app logs "Initialized AdMob" and the patched
app starts no ad SDK. Neither stock nor patched gets past the first GlobalActivity screen on
this emulator (pause timeout on stock too), so the screens with ads, the squad-builder panel
and interstitials were NOT checked at runtime. Only 27.06 is supported now (owner request).

2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).

2026-10-17: updated to version 27.08 (versionCode 7008, APKPure single universal APK; not on
APKMirror). Signer O=FUTBIN, 1cf7ff75...e904 (genuine, no injected dex or new components).
Every anchor is unchanged and unique (R8 renames only: nk4->bt4, tm7->rz7, jw8->tb9); the new
Club Import screens add no ad paths. 27.06 dropped (latest verified version only).
Smoke-tested and CLI decompile-checked on 27.08 (every hook, nothing dropped). Not runtime-
tested, same as 27.06: on the emulator the app doesn't get past its first screen.

2026-11-04: updated to version 27.10 (versionCode 7010; Play base APK with all four ABIs,
signer O=FUTBIN 1cf7ff75...e904). Disable ads applies unchanged (owner: keep the current
patches); FutbinSmokeTest green and CLI without -f applied it.

2026-11-07: updated to 27.11 (Play build via gplaydl, versionCode 7011, same O=FUTBIN signer), all patches apply unchanged; smoke + CLI without -f.
Real-device check (Android 15, arm64), patched build: cold start to the comment-rules
agreement, no crash log; the main screen (where the FUTBIN signer check sits) was not reached.

2026-11-11: updated to 27.13 (Play build via gplaydl, versionCode 7013, same O=FUTBIN signer
1cf7ff75...e904). The Nimbus in-feed wrapper (log line "GAM -> Nimbus -> In-Feed
loadInFeedBanner") is gone; the in-feed manager now calls a (view, callback)Z Nimbus request
that builds the "in_feed_300_250_banner" request, so the hook anchors on that placement string
and forces false (the caller then reports "Nimbus not initialized"). All other anchors are
unchanged. Smoke test and CLI without -f verified on 27.13.

2026-12-24 (no AppTarget change): "Themed icon" adds the monochrome layer to the app icon. smoke, matcher, CLI apply and stock comparison.

## Until 25 December 2026, from inside the entry

2026-11-18: updated to version 27.14 (versionCode 7014, same O=FUTBIN signer).

2026-11-22: updated to version 27.15 (versionCode 7015, same signer). Smoke test passed; CLI 2.1.1 without -f applied every patch; whole-APK method diff: only the intended methods changed. Runtime not run.

2026-11-25: updated to version 27.17 (versionCode 7017, Play via gplaydl, same signer). no patch code changed (only R8 names rotated, anchors are strings and shapes); smoke test passed; CLI 2.1.1 without -f applied Disable ads. Runtime not run.

2026-12-07: updated to 27.18 (7018, Play arm64-v8a, same signer). 27.18 moved the Nimbus in-feed
anchor into the request builder and replaced the Anzu premium branch with AnzuAds.isInitialized();
both fingerprints were re-anchored. FutbinSmokeTest passed; CLI without -f applied Disable ads; runtime NOT_RUN.

2026-12-10: updated to 27.19 (7019, Play arm64-v8a, same signer); no patch code changed
(anchors are strings/shapes). FutbinSmokeTest passed; CLI without -f applied Disable ads
(output 23E3308EE413A00A3247CDF41FE76709D242BA9A16D9A73458D5645000F0AA60); independent
apply byte-identical, 35 intended methods. Runtime NOT_RUN.

2026-12-15: added Disable telemetry: forceFirebaseManifestSwitches (Analytics deactivated TRUE + ad ID
FALSE, Crashlytics arbiter getter false; Sessions/Performance absent), anchored on the Firebase key
strings and the arbiter log line, plus the app's comScore starter (publisher ID "7161055" with
Analytics.getConfiguration and Analytics.start calls) returning at once. OneSignal untouched.
FutbinSmokeTest asserts the forced reads and the starter (stock body behind the return); FingerprintProbe
(8 OK-unique), CLI without -f and the full stock-vs-patched comparison (4 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.

2026-12-17 updated to 27.20 (7020): smoke test PASS; CLI 2.7.0 without -f; full comparison shows the 39 intended ad and telemetry hooks only. Runtime NOT_RUN.

## Newer notes

2026-12-26, 27.20: "Disable rating prompts": GlobalActivity's one method that uses Play's review library returns at once
(stock: after 10 starts, then every 30 days). The library is renamed, its classes still carry
"com.google.android.play:review" as source name, which the patch checks. The skipped start counter is read nowhere else.
Stock lacks it: the preferences. keys hold only the prompt's own state (key_app_starts_amount, key_last_rate_date,
key_rate_was_set), and resources.arsc has no text about rating the app. Unit and smoke tests, CLI apply without -f
(defaults and all opt-ins) and the stock comparison pass. On the emulator it starts without a crash; the prompt itself was
not made to show.

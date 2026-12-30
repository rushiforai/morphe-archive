# VesselFinder

`com.astrapaging.vff`, `COMPATIBILITY_VESSELFINDER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Added 2026-10-14 on owner request (ads only: premium is an account role from
the server's /api/mv4, so it cannot be unlocked locally). Verified against
com.astrapaging.vff 6.7.8 (versionCode 678, APKPure XAPK merged, arm64-v8a only, signer
CN=Astra Paging Ltd.). Capacitor/Angular hybrid; PairIP license check only (no VMRunner /
libpairipcore): Disable license check no-ops LicenseClient.checkLicense(Context). Disable
ads works on the kept Capacitor plugin com.izosa.advert.AdvertPlugin (its classpath is in
capacitor.plugins.json): every @PluginMethod(PluginCall) handler (show, hide, resize,
fullscreen) resolves the call and returns, so no consent form, no SDK start, no WebView
wrap and no banner; the method calling MobileAds.initialize returns at once; and every
MobileAds static void is a no-op (rule 9). The web layer reserves no banner space.
VesselFinderSmokeTest asserts every hook.

Emulator 2026-10-14 (6.7.8): stock re-signed shows the PairIP licence error; patched launches to
the map with no paywall, no consent form, no banner or bottom strip; panning, a vessel page and
the login form work; 3 cold starts, no crash.
Disable license check is a pre-rule licence bypass the owner kept (2026-10-19).

Updated to version 6.8.0 (680) 2026-11-25: Google Play arm64 build, signer matches the hash
below; the same anchors (LicenseClient.checkLicense, AdvertPlugin handlers, MobileAds statics)
are asserted by VesselFinderSmokeTest. Runtime not re-run on 6.8.0.

2026-12-16: new Disable telemetry on 6.8.0 (same signer): Firebase Analytics switches (the only
Firebase telemetry SDK bundled) plus every @PluginMethod handler of the kept Capacitor plugin
com.getcapacitor.community.firebaseanalytics.FirebaseAnalytics (the web layer sends the login
e-mail as user id, user properties and events) resolves its call and returns; load() stays
stock. VesselFinderSmokeTest asserts both steps and the stock bodies; no Fingerprint declarations
(matcher N/A); CLI without -f and the full stock-vs-patched comparison (13 methods changed: the 10
handlers, 2 analytics reads and the existing licence hook; manifest and resources unchanged)
verified; runtime NOT_RUN.

## Newer notes

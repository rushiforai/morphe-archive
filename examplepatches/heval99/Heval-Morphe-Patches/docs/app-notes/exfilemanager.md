# EX File Manager

`com.ace.ex.file.manager`, `COMPATIBILITY_EXFILEMANAGER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

2026-11-07 (#133): EX File Manager 1.6.2 (versionCode 51), Play arm64 via gplaydl. The Play
download is signed with a Google-generated app signing key (CN=Android, O=Google Inc.,
SHA-256 bb9b5045...10ef); it came straight from Play, so that is the release signer.
  - Enable Premium: the app-wide premium check (gx7.e here, 17 callers: the splash ad, the
    subscription dialog, encryption, SFTP/WebDAV, gallery, video streams, cleaner cards) is a
    static ()Z wrapper around the premium store's cached flag (a37.i, the only method reading
    "key_p_entitlement_active_v2"); it now answers true. Purchases are verified by the
    developer's server (premium_server_verify), which only writes that cache; the store and
    the billing / verification code stay stock.
  - Disable ads: the app loads AppLovin MAX and, for app-open and interstitial ads, Pangle
    directly; every MAX load/show and every Pangle loadAd returns at once and MaxAdView stays
    GONE. GMA here is only the Pangle mediation adapter and the next-gen stub (no load classes).
  - Disable telemetry: Firebase Analytics deactivated (shared read), measurement logEvent,
    Crashlytics collection off (its settings holder, the only class with the collection key),
    every static void of AppMetrica (activate, activateReporter, reportEvent, ...).
  Verified: smoke test, CLI without -f, emulator (API 35) with a stock control signed by the
  same key: both start (the signature reads do not block a re-signed build); stock shows ads on
  Cloud Drive / FTP / LAN / View on PC (a GMA test ad, a Temu native via Liftoff), patched
  shows none, and Firebase logs "App measurement deactivated via the manifest". Premium-only
  features were not opened one by one.

## Newer notes

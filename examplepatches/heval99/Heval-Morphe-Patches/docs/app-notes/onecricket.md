# OneCricket

`one.cricket.app`, `COMPATIBILITY_ONECRICKET`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-07 against one.cricket.app 26.08.01 (versionCode 90, APKPure base
split). The app ships as a split bundle: libnative-lib.so (loaded by the ad loaders'
static initializers and by MyApplication for its API URLs) lives in the ABI split,
so users must patch the full APKM/XAPK. App classes keep their names but R8 renames
their methods, so the ad wrappers (one/cricket/app/ads/*) are matched by class +
parameter shape; AppOpenManager.onStart keeps its name (@OnLifecycleEvent). The
other bundled networks (Mintegral, IronSource, Vungle, ...) are only reached via
AdMob mediation, so the AdMob loads are the backstop. No premium tier exists (no
billing code). No PairIP.

2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).

## Newer notes

2026-12-25 (26.10.01 / 91): the target moved from 26.08.01 on 2026-10-29 (arm64 Play build, same signer) without a note.
Disable ads applied unchanged: smoke test and CLI without -f. The 26.08.01 facts above were not checked again one by one.

# Minimalist Launcher

`com.qqlabs.minimalistlauncher`, `COMPATIBILITY_MINIMALIST`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-27 against com.qqlabs.minimalistlauncher 1.22.8 (versionCode 236, APKPure XAPK
merged with APKEditor; signer CN=Android, OU=Android, O=Google Inc., cert SHA-256 30ab0a6a...6a47a
- the Play app-signing key). Kotlin/Compose launcher, R8-renamed; Play Billing for the one-time
"full version", Braze/Branch for the referrer upload, no ad view in the dex (only
AdvertisingIdClient refs). The purchase flag lives in the default SharedPreferences under "full
version": a no-arg boolean getter (9.22.8: f83.u()) seeds the purchase StateFlow, and a setter
(qz.l(boolean, purchase), log line "setting full version to ") writes the pref and the flow on
every billing refresh. Enable Premium returns true from the getter and loads 1 into the setter's
boolean parameter, so both the startup seed and later refreshes report the purchase.

## Until 25 December 2026, from inside the entry

2026-11-22: updated to 1.22.10v238 (versionCode 238, same signer); MinimalistSmokeTest passes, anchors unchanged. APK from APKPure (Play only has 1.22.8v236); smoke test, CLI 2.1.1 without -f and a 2-method whole-APK diff done; not run on a device.

2026-11-27: updated to 2.0.1v242 (versionCode 242, same signer); FullVersion getter/setter anchors unchanged (bump only); smoke test + CLI without -f verified.

2026-12-15: Disable telemetry added on 2.0.1v242: Firebase Analytics, Crashlytics and Sessions (forceFirebaseManifestSwitches);
Mixpanel hasOptedOutTracking() true (the only ()Z caller of the opt-out reader found by "Cannot read opt out flag from
sharedPreferences." + "opt_out_"); Branch tracking-state field reads forced true (field from the Branch constructor's
"bnc_tracking_state" load, 6 reads in this build). Branch only carries purchase/trial attribution events. MinimalistSmokeTest,
FingerprintProbe (4 OK-unique), CLI without -f and the full comparison (11 methods changed, manifest and resources
unchanged) verified; runtime NOT_RUN.

2026-12-24: updated to 2.0.2v243 (versionCode 243, Play via goopdl, same signer). No patch code changed. Real probe
(4 OK-unique), MinimalistSmokeTest, CLI without -f and the full comparison (13 methods changed, all intended;
manifest and resources unchanged). On the emulator the app, blocking from 1h, schedules and short video blocking
open without a paywall; fresh stock opened app blocking there too, so the unlock itself is shown statically only.

## Newer notes

2026-12-26 (2.0.2v243): new patch "Disable rating prompts", on by default. Each prompt has its own Remote Config value, read
in one place: ASK_FOR_REVIEW_AT_DAY_X, ..._2ND_TIME, ASK_RECOMMEND_TO_FRIEND_AT_DAY_X and ASK_FOR_SURVEY_AT_DAY_X get a
number of days that never passes; ASK_FOR_REVIEW_AFTER_ADDING_FAVORITE and ASK_FOR_REVIEW_AFTER_BLOCKING_APP read as off, also
when no config was fetched (stock then asks). The days default to 10000, so those prompts depend on the fetched config.
The review and feedback entries in the settings stay. Unit and smoke tests, CLI apply without -f (defaults and all
opt-ins) and the stock comparison pass. On the emulator it starts without a crash; the prompts themselves were not made to
show.

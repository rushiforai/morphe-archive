# Interval Timer

`cc.dreamspark.intervaltimer`, `COMPATIBILITY_INTERVALTIMER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Added 2026-10-14 on owner request ("the ads mess with the UI"). Verified
against cc.dreamspark.intervaltimer 2.3.30 (versionCode 239030, single APK, no native code,
signer CN=Su-Au Hwang O=dreamspark.cc). The only entitlement is "ad-free" (adbuster), synced
from the server into two R8-renamed JSON models, AppInstallation and User. Disable ads forces
both ad-state ()I getters to 3 (ad-free). They are found by the models' JSON field names
("config_ads", "local_ads_time", "local_ads_off" plus "device" or "token") and the 3/2/1
returns. Every ad path reads them: the native-ad slot map and the only MobileAds.initialize
call, the workout-finished banner and the toolbar's "Remove ads" item (its dialog's only
entry point). Disable telemetry sets the Firebase Analytics, ad ID and Crashlytics manifest
switches. IntervalTimerSmokeTest asserts both getters and the manifest. Emulator 2026-10-14:
3 fresh-install cold starts with no crash, no ad row or gap and no "Remove ads" toolbar item;
a workout runs and counts down. Pause, the finish screen, sounds and an explicit config
re-sync were not checked.

2026-11-11: updated to 2.3.31 (versionCode 239031, Play, same O=dreamspark.cc signer). The User
model (id, token, config_ads, config_*) lost the rewarded-ad window fields ("local_ads_time",
"local_ads_off") and its ad-state getter lost the "2" branch (3 ad-free, 1 ads, 0 unknown), so
the User anchor is now JSON fields "config_ads" + "token" with literals 3 and 1; AppInstallation
keeps its old anchor ("device" + the three ad fields, literals 3/2/1). The old User getter name
is not referenced. Smoke test and CLI without -f verified on 2.3.31.

## Until 25 December 2026, from inside the entry

2026-12-24 (2.3.31): opt-in Bigger skip buttons, resources only: dimen/button_skip_size 40dp -> 56dp, used by the two
player layouts for nothing else. Seen on the emulator.

## Newer notes

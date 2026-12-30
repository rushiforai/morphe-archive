# FairEmail

`eu.faircode.email`, `COMPATIBILITY_FAIREMAIL`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-09-17 against eu.faircode.email 1.2337 (versionCode 2337) from APKPure.
FairEmail is FOSS and not obfuscated: the pro entitlement is a single SharedPreferences
boolean ("pro") read through ActivityBilling.isPro(Context). The billing client rewrites
the pref from Play on launch, so the patch forces the getter instead of the pref.
Note: Gmail OAuth cannot work on a re-signed build. FairEmail gets Gmail tokens through
AccountManager and Google only issues them to packages signed with the certificates
registered for the OAuth client (the Play/GitHub builds). For Gmail accounts use an app
password instead (Gmail requires 2FA for that); non-Google accounts are unaffected.

Verified 2026-10-07 against 1.2338 (versionCode 2338, APKPure): all patches apply
unchanged; FairEmailSmokeTest passes.

2026-10-19: older target 1.2337 dropped (latest version only, owner).

2026-10-25: updated to version 1.2339 (versionCode 2339, GitHub release, same signer);
FairEmailSmokeTest passes; CLI (no -f) changes only ActivityBilling.isPro. 1.2338 is kept
as the version-diff fixture.

2026-11-13: updated to version 1.2341 (versionCode 2341, same signer, cert SHA-256 unchanged);
Enable Pro anchor (ActivityBilling.isPro(Context)) re-verified by the smoke test and a CLI run without -f.

2026-11-27: updated to version 1.2342 (versionCode 2342, same signer, cert SHA-256 unchanged); smoke test and CLI without -f verified.

2026-12-03: updated to version 1.2343 (versionCode 2343, GitHub release, same signer, cert SHA-256 unchanged).
ActivityBilling.isPro(Context) is unchanged (dexindex similarity 1.0). The real matcher found it unique on the Google Play
build of this version (R8-minified, bundles the Play Billing client, same signer); the verified GitHub release build passed
the smoke test and a CLI run without -f (one changed method). The patch forces the getter, so the billing client rewriting
the "pro" pref does not matter. Runtime not run.

2026-12-13: updated to version 1.2344 (versionCode 2344, Google Play build, same signer). FairEmailSmokeTest PASS,
FingerprintProbe OK-unique, CLI 2.7.0 without -f changed only ActivityBilling.isPro (full comparison and semantic review
PASS). Runtime NOT_RUN.

2026-12-22: updated to version 1.2345 (versionCode 2345, Google Play build, same signer), no patch code
changed. FairEmailSmokeTest PASS, CLI 2.7.0 --validate without -f changed only ActivityBilling.isPro. Runtime
NOT_RUN.

## Newer notes

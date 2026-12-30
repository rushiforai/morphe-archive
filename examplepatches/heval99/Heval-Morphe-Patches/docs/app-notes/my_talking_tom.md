# My Talking Tom

`com.outfit7.mytalkingtomfree`, `COMPATIBILITY_MY_TALKING_TOM`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

2026-11-26 (GitHub #180): My Talking Tom 26.5.4.9664 (merged Play splits, arm64; signer
CN=Marko Stamcar, O=Outfit7 Ltd., checked against the original base split). Disable ads
anchors: the kept interface com.outfit7.engine.inventory.InventoryBinding (its one concrete
implementer is R8-renamed, Af.n here) for isAdsEnabled (false), loadInterstitialAd and
showInterstitialAd (return-void) and setBannerAdVisible(Z) (return-void); and the kept log
literal "Load splash ad" (splash loader coroutine; its "ads removed" billing check is forced
true so no splash is requested). Deliberately untouched: rewarded video (opt-in "watch for
coins"), promo news, dream bubble, and Outfit7's own cross-promotion (CrossPromoBindingImpl
game wall / hub) and video gallery, which are first-party features that were not
patched. Rewarded ads are untouched on the Java side, but Unity is told _OnAdsEnabled=false
(through the ads-free listener), so rewarded availability could change at runtime:
INFERRED, runtime NOT_RUN. startFetchingNativeAd is already an empty stub in both apps.
Facts: no PairIP; the LVL string belongs to the Singular attribution SDK; the
remove-ads entitlement is a Java preference (PaidUser.isAdsFreeUser) mirrored natively and is
NOT touched by Disable ads (the opt-in cheats below are native byte patches).
Telemetry: present, deferred ("Disable telemetry" is not shipped yet; ads is the primary
value, owner to accept ads-only). Present: Bugsnag (Java/NDK/ANR) started from
ErrorReportingInitProvider, whose Felis wrapper (FelisErrorReporting) calls the client from
many places, so skipping start looks unsafe; Singular; apminsight (Pangle); Tom 2 also has
an AppLovin native crash reporter. Candidate anchors exist (the Singular endpoint string
"singular.net", the Bugsnag endpoint strings "sessions.bugsnag" / "bugsnag.com"), but
redirecting or neutering them was not attempted or verified (needs a runtime run). Firebase
Analytics is already off by manifest. Ads verified by MyTalkingTomSmokeTest and a CLI run
without -f; runtime NOT_RUN (no emulator check approved).

2026-11-26 owner-requested local cheats, both OPT-IN (default off), Tom 1 only (Tom 2 is not
covered): byte patches to lib/arm64-v8a/libil2cpp.so (rawResourcePatch, 48,897,552 bytes, sha256
d783a253...afd1), found by static analysis only (capstone + REA). "Free purchases": the
non-generic CurrencyAccount.Debit (RVA 0x21ef45c, file offset 0x21eb45c) becomes `ret` and
CanDebit (RVA 0x21ef478) always answers true (`cbz x1` -> `b` to its `mov w0,#1; ret` tail), so
coin/diamond/ticket spending costs 0. Debit has two direct callers (the spend function 0x17a7c30
and the signed adjust 0x17a7cdc, which calls Debit(-amount) for a negative amount), so any
negative adjustment (e.g. a backend correction) is skipped too. "Freeze pet meters":
MainGameLogic.RecalculateMeters (RVA 0x23bccf8, offset 0x23b8cf8; calls CalculateDeltaTime
0x23bd8a0, early exits return false) returns false at once. Its callees (0x23bda30, 0x23bdcf8,
0x23bddcc, 0x23bdfac) are only called from it and also do the time-based recovery and auto-wake,
so the freeze means: no recovery over time while asleep or on the toilet, Tom never wakes by
himself, away time is ignored, must-eat/must-sleep events never fire, and a later unpatched
build applies the whole frozen gap at once (SetLastTimeCalculation is never advanced). The
meter names food/fun/sleep/toilet are INFERRED from the four meter fields 0xac/0xb0/0xb4/0xb8
(structure verified); what the player sees is INFERRED. Build pin: the library must have the
stock length, each window must hit exactly once (the meters one is a 60-byte window with the
adrp/ldr-offset/tbnz/bl fields masked, since its 16-byte prologue is shared by 135 functions) and
the hit must sit at the documented file offset, else the patch throws before writing anything;
the offset check is what makes -f safe. Local single-player values only: purchase receipts,
Play billing, BackendUserEntity.Purchase/ReceiptData, video rewards and Play Games rewards are
untouched. UNVERIFIED: runtime NOT_RUN; the backend may detect or reset cheated state
(BackendStateManager ApplyAdjustment, ForcingOverwriteAsRestored and cloud restore were not
disassembled); the analytics currency event still reports negative amounts; shop buttons that
read the balance directly may still grey out at a zero balance; offsets and codegen change
every release.

2026-12-18: updated to 26.6.2.9859 (versionCode 202606022, merged Play splits, arm64, same
signer; libil2cpp.so 50,454,168 bytes, sha256 ae209557...92a7). The three native sites have
the same instructions as 26.5.4 apart from masked address/offset fields; the old 26.5.4
patterns matched each exactly once (the windows were then widened as a margin), and the IL2CPP
metadata (global-metadata.dat v31) names the hits: CurrencyAccount.Debit file offset 0x22cecc8
(RVA 0x22d2cc8, still two direct callers), CanDebit 0x22cece4 (RVA 0x22d2ce4, directly after
Debit), MainGameLogic.RecalculateMeters 0x24ab09c (RVA 0x24af09c, same body: early exits
return false, its four tail callees still have it as their only caller). The build pin above
(library length + file offset) is replaced by search: the library length and offsets are no
longer checked; Debit and CanDebit share one fully compared 14-instruction window (both whole
bodies) and the RecalculateMeters window grew from 15 to 33 instructions (through the
elapsed-time call; one sibling shares the first 14), and every window must still match
exactly once, else the patch throws before writing anything. Disable ads anchors unchanged.
Verified by MyTalkingTomSmokeTest (stock bytes at each site, whole library equal to stock
except the three sites), the real matcher (OK-unique) and a CLI run without -f (all three
patches applied; stock vs patched: the library differs only at the three sites, and exactly
the five intended DEX methods changed, none removed); runtime NOT_RUN. Residual risk without
the offset pin: the meters window covers only the first 33 instructions, so a future build
forced with -f could change RecalculateMeters' early exits or callees and still match; the
exact-version target and the smoke test's hard-coded offsets force a review on every update.

## Newer notes

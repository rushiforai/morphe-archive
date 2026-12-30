# Alarm Clock Xtreme

`com.alarmclock.xtreme.free`, `COMPATIBILITY_ALARMCLOCK`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-10 against com.alarmclock.xtreme.free 26.06.0 (versionCode 70004221) from
APKPure. Split base (requiredSplitTypes), so the bundle is APKM. No PairIP. The ad-free
entitlement is ShopFeature AD_FREE, read through the shop data's d(ShopFeature) check
(the implementation takes the "feature" argument and returns Z). Ad SDKs: GMS ads, Vungle,
Facebook Audience Network and Unity Ads. Only the AD_FREE entitlement is forced true, so the
paid all-in-one and other shop features are not unlocked.

Re-anchored 2026-10-19 on 26.06.0 (AlarmClockSmokeTest + CLI disassembly): the entitlement
check is the concrete (ShopFeature)Z holding "feature" that is the only implementation of
its interface method (l9.d implementing in7.d, 35 call sites); the three
sd0$a.a(ShopFeature) candidates share an interface with 3 implementations and are
excluded. No method name is pinned (the d(ShopFeature) name above is the R8 name).

## Newer notes

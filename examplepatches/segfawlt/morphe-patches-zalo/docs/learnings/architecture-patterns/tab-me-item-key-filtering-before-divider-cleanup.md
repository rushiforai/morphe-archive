---
title: Filter TabMeView Static Items and Gate Dynamic Section isEmpty
category: architecture-patterns
module: patches/src/main/kotlin/io/github/segfawlt/zalo/patches/tabs/HideMeTabItemsPatch.kt
tags: [zalo, tabme, zbusiness, zcloud, zstyle, bytecode]
problem_type: design-decision
date: 2026-12-10
last_updated: 2026-12-10
---

# Filter TabMeView Static Items and Gate Dynamic Section isEmpty

## Context

Zalo builds the Me tab list inside `TabMeView.P6()ArrayList` from static keyed rows (`Lqdn;` on `26.11.01`, `Lrkn;` on `26.11.02`) and dynamic Zinstant promo sections (`features@tabme@dynamicZinstants` -> `Llow.c` / `Lxyw.c` `ArrayList`). Meanwhile `"tab_me_saved_message"` is **Cloud của tôi** (`My Documents`) and must stay visible even when **zCloud** (`"tab_me_z_cloud"`) is hidden. Core Me-tab rows (`PROFILE`, `QR_WALLET`, `SAVED_MESSAGE`, `TOOL_STORAGE`, `ACCOUNT`, `PRIVACY`) are all static rows, while `"zStyle – Nổi bật trên Zalo"` is served through the dynamic Zinstant section.

## Guidance

1. Fingerprint `TabMeView.P6` with `"tab_me_business_tools"`, `"tab_me_promote_ba"`, `"tab_me_z_cloud"`, and `"tab_me_ba_iap"`, resolving the shared `String` key field (`p`) and wiring `ZaloTweaks.extractTabMeItemKey(Object)String`.
2. Replace the unique 1-arg `ArrayList.add(Object)Z` append with `ZaloTweaks.addTabMeItemIfAllowed(ArrayList, Object)V` (never later `add(int, Object)` divider inserts), hiding only `tab_me_business_tools`/`tab_me_promote_ba`/`tab_me_ba_iap` (`hideZBusiness()`) and `tab_me_z_cloud` (`hideZCloud()`).
3. Replace the unique dynamic-section `IGET_OBJECT ArrayList` + `ArrayList.isEmpty()Z` check (`Llow.c` / `Lxyw.c`) with `ZaloTweaks.isTabMeDynamicSectionEmpty(ArrayList)Z` (`hideMeZStyle() || items == null || items.isEmpty()`).
4. Fingerprint `TabMeView.i7()Z` via `"features@tabme@fullzins@enable"` (present on both `26.11.01` and `26.11.02`) and return `false` at entry when `ZaloTweaks.shouldDisableTabMeFullZinstant()` is `true`.

## Why This Matters

- **Native fallback vs. server-template Me tab:** When `features@tabme@fullzins@enable == 1`, Zalo renders `TabMeZinstantView` and hides the native `RecyclerView` (`GONE`). Even though `P6` still supplies `Lqdn` rows (`zBusiness` and `zCloud` still hide), `"zStyle – Nổi bật trên Zalo"` is baked into the server-pushed `features@tabme@fullzins@body` template and bypasses `P6`'s `isTabMeDynamicSectionEmpty` check. Forcing `i7()Z` to `false` falls back cleanly to Zalo's native `RecyclerView` (`TabMeView.f7()`).
- **Process-lifetime latch invariant:** `TabMeView.n5()` allocates `TabMeView.a2` (`TabMeZinstantView`) only if `i7()` is `true`, whereas `J3()`, `d7()`, and `e5()` re-check `i7()` later assuming `a2` matches `n5()`. `ZaloTweaks.shouldDisableTabMeFullZinstant()` therefore latches `hideMeZStyle()` once per process lifetime, and `KEY_HIDE_ME_ZSTYLE` in `ZaloTweaksUI` sets `needsRestart = true` so mid-session toggles never trigger a null `a2` `NullPointerException`.
- **Divider safety:** Filtering static appends before `P6`'s trailing cleanup preserves balanced dividers and keeps `tab_me_saved_message` (`Cloud của tôi`) untouched (verified via Gradle build, 3-way Morphe CLI validation, and `dexlib2` inspection on `26.11.01`/`26.11.02`; on-device visual re-check pending user reinstall).

## References

0

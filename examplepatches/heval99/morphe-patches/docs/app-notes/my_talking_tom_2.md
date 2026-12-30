# My Talking Tom 2

`com.outfit7.mytalkingtom2`, `COMPATIBILITY_MY_TALKING_TOM_2`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

2026-11-26 (GitHub #180): My Talking Tom 2 26.5.2.29411 (merged Play splits, arm64; signer
O=Outfit7 Limited). Same Felis layer and the same Disable ads steps as My Talking Tom (the
InventoryBinding implementer is Jf.m here; isAdsEnabled is `ads.k != null && !billing.U()`);
see COMPATIBILITY_MY_TALKING_TOM for the anchors, what is left untouched and the telemetry
finding (Tom 2 adds an AppLovin native crash reporter; telemetry is deferred). Verified by
MyTalkingTom2SmokeTest and a CLI run without -f; runtime NOT_RUN.

2026-12-02: updated to 26.6.0.30070 (versionCode 202606000, arm64, same signer). The Google
Mobile Ads SDK was cut from 647 to 90 classes (internal/nonagon removed, only API types
left); AppLovin, ironSource, Unity, InMobi, Vungle, Fyber and Bytedance counts are unchanged.
The patch anchors on the Felis InventoryBinding interface (still one implementer) and the
"Load splash ad" string (probe OK-unique), above every ad SDK, so no step changed: same anchors
as 26.5.2; other ad entry points and the provider that serves the ads were NOT re-audited. The
InventoryBinding method list is unchanged except that getDreamBubble (DreamBubbleBinding) is gone
(the "left alone" list above still names it; the smoke helper skips it when absent) and the
implementer is now a different R8 class. MyTalkingTom2SmokeTest and MyTalkingTomSmokeTest passed
fresh, CLI without -f Applied, decompile check of the changed methods (5 methods, nothing else changed);
runtime NOT_RUN. Known uncovered surface: the video-gallery interstitial (Hi/e in 26.6.0) loads and shows
a full-screen ad behind its own paid-user check and is not touched (reachability unchecked).

2026-12-22: updated to version 26.6.10.31141 (versionCode 202606100, Play arm64, same signer), no patch code
changed. MyTalkingTom2SmokeTest PASS, CLI 2.7.0 --validate without -f, full comparison: 5 changed methods.
Runtime NOT_RUN.

## Until 25 December 2026, from inside the entry

2026-12-07: updated to 26.6.1.30742 (202606010, Play arm64-v8a, same signer). MyTalkingTom2SmokeTest and CLI without -f verified; runtime NOT_RUN.

## Newer notes

# Yahoo Sports

`com.yahoo.mobile.client.android.sportacular`, `COMPATIBILITY_YAHOO_SPORTS`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Updated 2026-10-23 to com.yahoo.mobile.client.android.sportacular 12.26.1 (versionCode
11168590): owner-supplied apkcube bundle, merged, arm64-v8a only; signer CN=Yahoo! mobile CA,
O=Yahoo! Inc., cert SHA-256
d3f1fb1b2c81e096e3f5809a503afda0cfaf56b9d39dedc656ee2660acef614c, the same as the APKMirror
12.10.3 bundle. Disable ads is unchanged (all three anchors still match once). Hide betting
promotions is re-anchored: 12.26.1 removed SportsbookPromotionHelper (and the
sponsored-moments promotion path) that the old fingerprint called for, and R8 now renames
BettingImageBannerCtrl (12.26.1: ui/card/bettingimagebanner/control/a). The same CardCtrl data
override (M2(Object)) is now found by shape: (Object)V, the "placement" key it passes to the
betting-promo data service, and a call into the kept CardCtrl base class. It returns at once,
so the server bettingPromo banner (now its only source) is never requested. Status 2026-10-23
on 12.26.1: YahooSportsSmokeTest passes, FingerprintProbe has all four fingerprints
OK-unique, and the CLI (no -f) applies both patches. A whole-APK dexindex diff shows exactly
the 6 target methods changed in 4 classes (ad card setData GONE, the 3 sponsored-moments
getters false, getAdTagUri null, M2 return-void); manifest and resources are byte-identical.
Emulator (ARM translation, stock control): no crash; the Home, Scores and game-page ad cards
are gone with no empty slot and the IMA SDK no longer loads; the game video still plays.
Not runtime-tested: the BetMGM banner (it never appears on the emulator, stock included) and
a video pre-roll (the Watch video is region-blocked, SS-202, in both builds).

Verified 2026-10-15 against 12.10.3
(versionCode 11166823, APKMirror bundle merged; signer CN=Yahoo! mobile CA, O=Yahoo! Inc.,
SHA-256 d3f1fb1b...614c, same as 12.9.2). No packer, PairIP or billing. App view/controller
and Verizon Media player class names are kept; members and helper classes are R8-renamed.
Disable ads: SportsAdCardView's typed setData (the view behind every ad card, the webview
top pencil and the video-screen ad) sets GONE and returns before it builds or loads the ad
view; the sponsored-moments config manager (found by its "stream_taboola_ad_enabled" and
"sponsored_moments_use_gam_ads" keys) answers false from every public no-arg boolean getter
(Taboola native pencil, Taboola stream ads, GAM pencils); SapiMediaItem.getAdTagUri returns
null, so no IMA pre-roll is requested. MobileAds, the SponsoredMoments initializer and the
generic config delegate are untouched. Not covered: ads inside web articles (server-side
pages), the sponsor splash and sponsored comments.
Hide betting promotions (12.10.3 anchor, replaced above): BettingImageBannerCtrl's data
method (the caller of SportsbookPromotionHelper.shouldShowBettingImageBanner) returns at
once, so the BetMGM banner view stays GONE (it hides itself in its constructor) and neither
promotion source is fetched. Odds, the Sportsbook hub and the six-pack betting prompt are untouched.
YahooSportsSmokeTest asserts all four hooks. CLI (no -f) applies both patches and a full
smali diff shows only the four target classes change. Emulator (morphe-test): stock shows
ad cards (V) on home, scores, game, team and news and 19-57 IMA log lines around video;
patched has every SportsAdCardView GONE, no ad containers, 0 IMA log lines, and videos
play. No BetMGM banner appeared on either build, so Hide betting promotions is
bytecode-verified only.

2026-11-03: target moved to 12.27.0 (versionCode 11168613, Play arm64 build via gplaydl, same
signer). R8 now renames SapiMediaItem's methods (getAdTagUri is X2()) but keeps its field
names, so the ad-tag getter is found by shape: the only no-arg String method reading the
adTagUri field. The other three anchors are unchanged. YahooSportsSmokeTest passes, a CLI
run without -f applied both patches, and X2() disassembles to const/4 0 + return-object.

2026-11-03 emulator (patched build of the release batch, stock control): two cold starts, no crash.

## Until 25 December 2026, from inside the entry

2026-11-11: updated to 12.28.1 (versionCode 11168679): all fingerprints unique on the real matcher; smoke test passed.

2026-11-20: updated to version 12.29.0 (versionCode 11168702, same signer). Smoke test + CLI without -f + whole-APK method diff; runtime not run.

2026-12-10: updated to 12.30.0 (versionCode 11168768, Play, same signer); smoke test passed;
CLI without -f applied all patches (output 904A9B9C259AB04A59DDDF3D0A1D20945824723756AF17C4658A4B3677241FA1);
independent apply byte-identical, 6 intended methods; merged split set keeps the original
signer in provenance. Runtime NOT_RUN.

2026-12-19: updated to version 12.31.0 (versionCode 11168802, Play, same signer). R8 inlined the
taboolaStreamAdEnabled getter into the Taboola stream ad view, so Disable ads now forces that inline
read false (the view then takes its own hide path); the config manager keeps two getters (Taboola
native pencil, useGamAds), both forced false. Smoke test, the matcher (CLI --validate), CLI without -f and the
stock-vs-patched comparison pass. Runtime NOT_RUN.

2026-12-23: "Disable nags" (rating prompt and survey) and the opt-in "Hide main tabs" (Watch, Games/Daily Draw, Betting:
their remote switches read off in the tab list and in the page check, so a link to one opens Home). Anchors read in the
12.31.0 dex; smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

2026-12-23: "Disable telemetry" (Yahoo's event forwarder, comScore, Embrace, Firebase Analytics). Anchors read in the
12.31.0 dex; smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

## Newer notes

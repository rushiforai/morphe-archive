# Lemur Browser

`com.lemurbrowser.exts`, `COMPATIBILITY_LEMUR_BROWSER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Added 2026-12-20 (Morphe request board) on com.lemurbrowser.exts 2.7.6.049 (versionCode 276049, Play arm64-v8a
split set merged; signer CN=Lemur Browser, O=CQ, C=CN). No PairIP, no ad SDK: the ads are Lemur's own,
configured by its bootstrap server (placement banners and the app pop-up, sponsored home tiles, "ad" cards in
the Discover feed). VIP is not patched: a purchase counts only after login, when Lemur's backend verifies the
Play purchase token. Telemetry: Umeng, Firebase Analytics/Crashlytics/Sessions and two first-party beacons.
Disable ads: the placement lookup returns an empty list (its VIP answer), "ad" Discover articles are not
renderable, no server home tile is displayable. Disable telemetry: canCollectAnalytics false, Umeng preInit/init
return, the Firebase switches are forced, the search and launch beacons return (the country lookup stays).
Smoke test, the real probe (9/9 OK-unique), CLI without -f and the method comparisons pass. Runtime NOT_RUN: the
arm64 Chromium code crashes under the emulator's ARM translation (stock control crashes identically, SIGSEGV
in libchrome); Play serves no x86_64 split.

2026-12-20 (#288): "External download manager" (opt-in), the Chromium patch shared with Brave: the same kept
names (createDownloadInfo with the same 23 parameters, onDownloadItemCreated/Updated, SplitChromeApplication).
ChromiumDownloadsSmokeTest and probe OK-unique. The manifest declares the DownloadBroadcastManager cancel service
and QUERY_ALL_PACKAGES like Brave's; runtime NOT_RUN here (see above), demonstrated on Brave.

2026-12-24: "Scroll with volume keys" (opt-in, see Brave) and "Strip tracking parameters" (opt-in): the clipboard
call of Chromium's one (ClipData)V, the text extras of the share_origin intent builder and of the selected-text
share helper go through the extension, as in Brave's patch. BrowserExtrasSmokeTest; runtime NOT_RUN
(Lemur does not run on the emulator).

## Newer notes

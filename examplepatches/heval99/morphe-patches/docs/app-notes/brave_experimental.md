# Brave Browser

`com.brave.browser`, `COMPATIBILITY_BRAVE_EXPERIMENTAL`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Same app, used by the experimental Brave patches (Disable telemetry, Disable ads, Userscripts,
Hide promotional prompts, Stop promo notifications, Turn off Brave News, Block motion sensors, Stop background
sync wakeups, Preserve last active tab, Strip tracking parameters, Force copy and paste, Force picture-in-picture,
Force max refresh rate, Strip menu and settings bloat, AMOLED black theme, Bookmark speed dial), so Morphe Manager
flags them as experimental.

2026-11-27 (Brave batch A): Stop promo notifications .. Preserve last active tab are new on 1.100.58, all opt-in. Anchors: the retention alarm scheduler by
its strings ("dormant_users_days_14", "notification_type") and shape with any-object parameters (R8 narrows Context
on some builds), the tips opt-in promo by "Chrome.TipsNotifications.OptInShowCount", the News check by
"brave.news.disabled_by_policy", the kept Chromium classes PlatformSensorProvider and
BackgroundSyncBackgroundTaskScheduler, and ChromeTabbedActivity ()Z by "brave_new_tab_page_opening_screen".
Verified: BravePortASmokeTest and the CLI without -f; NOT run on a device.
Original Brave patches: researched
2026-10-07 against 1.96.61 (versionCode 429606104): smoke-tested, CLI-applied and
decompile-checked, and runtime-checked on the emulator with the x86_64 1.96.61 build
(no crashes; P3A/usage ping off, crash consent false, no promoCode, normal NTP). Anchors
are unobfuscated (JNI/manifest-kept) class names, pref keys and method shape. Not yet
field-tested by users.

2026-11-07: updated to 1.99.55 together with the stable entry; all patches apply unchanged; smoke + CLI without -f.

2026-11-12: updated to 1.99.56 together with the stable entry; all patches apply unchanged; smoke + CLI without -f.

2026-11-23: "Userscripts" (opt-in, extensions/bravemonkey; fixed menu id 0x0b3a1001, title looked up by name at runtime) added on 1.100.58. Anchors, all matched by shape or
kept strings: SplitChromeApplication.onCreate (install); the TabWebContentsObserver primary-main-frame load
callback, (Page, L, GURL, Z, I)V with the (Tab, GURL)V observer dispatch and a TabImpl field read (page loaded,
the TabImpl register is read, not overwritten); the page menu builder ("add_to_playlist_button" +
"customizable_brave_menu_item_id_"), whose Exit row is cloned for the new row; the menu row factory
(Context, L, I, I, I, Z)PropertyModel; BraveActivity.onMenuOrKeyboardAction (TimerDialogFragment string).
Verified: BraveUserscriptsSmokeTest on 1.100.58 and the CLI without -f. NOT verified: runtime on a device or
emulator (menu row look without an icon, click, script injection, install links) - pending.

2026-11-27 (Brave batch B): six opt-in patches added on 1.100.58, all anchored on kept
names, strings or method shape (no R8 names), extension extensions/brave. "Strip tracking parameters": the
(ClipData)V that calls ClipboardManager.setPrimaryClip, the static Intent builder with the kept
"org.chromium.chrome.browser.share_origin" extra (every return-object) and the two static (Context, String)V
ACTION_SEND text helpers. "Force copy and paste" and "Force picture-in-picture": built-in page scripts run through
the Userscripts load path (the primary-main-frame load callback by shape, one shared hook; enabled from
SplitChromeApplication.onCreate). "Force max refresh rate": WindowAndroid (F)V with the "Refresh rate not
supported" string; the modes list and Window getter are read from its code. "Strip menu and settings bloat": the page
menu builder (Userscripts' anchor) calls its own static (model, int[])V row remover with ids looked up by name
(id/brave_wallet_id ...), and BraveMainPreferencesBase's update method ("features_section") removes the bloat rows
with Brave's own (String)V remover before each return. "AMOLED black theme": the (Context, TypedValue)I color
resolver (code only: color resource names are collapsed in this build, so no resource patch and rule 12 does not
apply). Verified: BravePortBSmokeTest (all six together with Userscripts), extension unit tests and the CLI without
-f. NOT verified at runtime on a device or emulator.

2026-11-30 (#201): "Bookmark speed dial" (opt-in, extensions/brave SpeedDial*) on 1.100.59: a grid of the Mobile
bookmarks folder below the Most Visited tiles; at the top level the non-empty Bookmarks bar and Other bookmarks
follow as folder tiles. Hook: BraveNewTabPageLayout.onFinishInflate, right BEFORE the Most Visited ViewStub
result is stored in the layout's ViewGroup field: SpeedDial.wrapTiles(layout, view) returns a vertical wrapper
(tiles + grid) and the field stores it, because Brave's NTP adapter moves that field's view out of the hidden
ntp_main_layout into its RecyclerView as an item (a grid added beside the tiles stayed hidden). The patch fails
unless the field is a ViewGroup/View (a narrower type would crash the NTP on the injected cast); background
handling changed later the same day (see below). Renamed members are written into
the SpeedDialHost stubs at patch time: the layout's only Profile/TabImpl fields; BookmarkModel's static
(Profile)BookmarkModel; BookmarkBridge's unique (BookmarkId)BookmarkItem, (BookmarkId)ArrayList, (BookmarkId)V,
(Runnable)V; the Mobile folder getters = the 6th/7th (Bookmarks bar = 1st, account bar 2nd as fallback, Other = 3rd) of the 7 ()BookmarkId calls in the static
(BookmarkModel, BookmarkId)I classifier next to the add-bookmark helper ("enhanced_bookmark_last_used_parent_folder"
+ "Bookmarks.AddBookmarkType"), i.e. getMobileFolderId / getAccountMobileFolderId (JNI switch order matches);
BookmarkItem title/url/isFolder fields via the kept createBookmarkItem; the GURL spec field via the kept
GURL.init; LargeIconBridge by its (GURL, I, I, LargeIconCallback)Z method and (BrowserContextHandle) ctor.
Tab load reuses TabBridge (Tab method taking LoadUrlParams, transition AUTO_BOOKMARK). Verified on arm64
1.100.59: BraveSpeedDialSmokeTest, extension unit tests, FingerprintProbe (11 new fingerprints, 1 match each),
CLI without -f and a full stock/patched method diff (only onFinishInflate changed outside the extension).
Runtime on the morphe-test emulator with the x86_64 1.100.59 build: bookmarks saved to Mobile show as tiles
(Mobile getter confirmed), tap loads in the same tab, long-press Open in new tab / Delete / Edit in bookmark
manager (opens in Mobile bookmarks) work, dark mode readable, no crash. NOT exercised at runtime: folder
navigation and the back row, the Bookmarks bar / Other bookmarks tiles, deleting a folder. Limitation at the
time: with Brave's "Show top sites" off the Most Visited item, and so the grid, was not shown (lifted below).

2026-11-30 (#201 feedback, dark bar behind the whole grid): the NTP adapter's bind (onBindViewHolder, Top Sites
item) calls setBackgroundResource(#66000000 card, 12dp corners, one config) on the item view every bind, in
every theme and wallpaper mode, and onFinishInflate calls setPadding(0,0,0,0) on it; with the wrapper as item
view both hit the wrapper. The wrapper is now SpeedDial$Wrapper, which hands setBackgroundResource,
setBackgroundDrawable (where setBackground/Color end) and setPadding to the tiles row, so the card covers the tiles as in stock
and the grid sits on the NTP background; the earlier background move in wrapTiles is gone. Grid labels, hint
and back row copy the tile titles' shadow at render (Brave sets one only with a background image). Verified: smoke test, CLI without -f
(only onFinishInflate changed outside the extension), and morphe-test with the x86_64 1.100.59 build against a
stock control: the card sits behind the tiles row only in light/dark with background image on/off, grid text
readable, no crash. Then the "Show top sites" note above was confirmed at runtime (item and grid both went);
lifted by the next note.

2026-11-30 (#201, speed dial without "Show top sites"): the NTP's two reads of the default SharedPreferences
key "show_top_sites" (the setup runnable he2.run, strings show_top_sites/show_brave_stats/recyclerview_*; and
the pref listener ne2.onSharedPreferenceChanged, strings brave_news_change_source/kNewTabPageShowToday/...;
anchor = const-string then SharedPreferences.getBoolean(String, Z) within 2 resp. 8 instructions) get
`const/16 <result>, 1` after the move-result, so the adapter always keeps the Most Visited item. The tiles
row sits in its own FrameLayout holder inside SpeedDial$Wrapper, which reads the real key (PreferenceManager
default file, same as Brave's) and listens for changes while attached. The settings switch, its read, and
Brave's "Hide widget" writer are unchanged. Verified: smoke test, FingerprintProbe (13 OK-unique), CLI without
-f (only those two methods and onFinishInflate changed outside the extension), and morphe-test x86_64 1.100.59
vs stock: OFF hides the tiles row and card and keeps the grid (settings switch and Hide widget, live on an
open NTP and on a new tab), ON brings it back, light/dark, scroll and landscape fine, no crash. Brave News
feed with top sites off not exercised (the feed did not load on the emulator). Known edges: with top sites
off and no Mobile bookmarks the item shows the grid's empty hint (stock shows nothing); if wrapTiles ever
fails (it falls back to the bare tiles view) the forced reads would leave the tiles row shown with the
setting off. Static: yh2.J returns early on an unchanged value, so the forced true on pref changes is a no-op.

2026-12-13 (issue #237): opt-in "Keep toolbar visible" on 1.101.63. TabBrowserControlsConstraintsHelper's constraints
getter (k5j.a()I, found from its update method: kept cc.input OffsetTag/BrowserControlsOffsetTagModifications plus the
J.N.VIIOOZ JNI call) maps BOTH (hide on scroll) to SHOWN before its return; HIDDEN (HTML5 video fullscreen) passes
through. Smoke test, FingerprintProbe OK-unique, CLI 2.7.0 without -f, full comparison (the only changed method) and
semantic review PASS; runtime NOT_RUN.

2026-12-20: four patches added on 1.101.67 (430106704), all smoke test + FingerprintProbe OK-unique + CLI 2.7.0
without -f + full comparison (exactly the 10 intended methods changed; manifest and resource values unchanged;
after the last incognito/wallpaper hardening the final bundle was re-applied and each target method re-compared):
  - "Auto-hide toolbar with accessibility services" (default on): the LockedByTabState method (pyj.t()I) now calls
    AccessibilityState's touch-exploration check instead of touch-or-gesture-service, so screen readers keep the
    pinned toolbar and other services no longer pin it. Runtime NOT_RUN (no gesture-capable service on the emulator).
  - "Allow incognito screenshots" (opt-in): the three window controllers that read Chromium's kept
    IncognitoScreenshot feature clear FLAG_SECURE instead of adding it; every Activity.setRecentsScreenshotEnabled
    wrapper (one in the arm64 build, two in the x86_64 build) is forced on. Sync code, wallet and password screens
    keep FLAG_SECURE. Applies together with the universal "Remove screenshot restriction" (smoke test, bundle
    order); the other order holds by code reading (the universal patch never redirects Window.clearFlags).
    Runtime PASS on morphe-test x86_64 (430106708): Private tab window has no SECURE flag, screencap shows the
    page (stock: black), recents shows its preview.
  - "Four-column new tab tiles" (opt-in): the show_background_image gate before MostVisitedTilesLayout's grid flag
    write is a nop. Runtime PASS on morphe-test x86_64: 4-column grid vs stock single row, also with Bookmark speed dial.
  - "Custom new tab wallpaper" (opt-in, build-time image as assets/heval_ntp_wallpaper): the bundled catalog image's
    BitmapFactory.decodeResource goes to the extension, the native image callbacks fall back to the catalog, the
    photo credit is cleared. Runtime PASS on x86_64: test image shown (pixel-sampled), no credit, cold start and
    rotation, Brave's "Show background images" switch still hides and restores it, no OOM in logcat.

## Until 25 December 2026, from inside the entry

Verified 2026-10-07 against 1.97.56 (versionCode 429705604, GitHub release
Bravearm64Universal.apk): the experimental patches apply unchanged; BraveSmokeTest
passes. Not runtime-tested on this version.

2026-10-19: older target 1.96.61 dropped (latest version only, owner).

2026-10-23: target moved 1.97.56 -> 1.98.60 (versionCode 429806004, GitHub release
Bravearm64Universal.apk). Disable telemetry applies unchanged. Hide promotional
prompts: the rate-dialog check now matches any one object parameter ("L"), because
in the x86_64 BraveMonox64 build R8 narrowed its Context parameter to an obfuscated
ChromeTabbedActivity superclass and the old (Context)Z fingerprint failed there (the
arm64 builds, including the Play AAB, keep Context). Do not pin Context again. The
sponsored-image factory createBrandedWallpaper was renamed
createNewTabTakeoverWallpaper (same parameters), so Disable ads now matches it by
shape: the only NTPBackgroundImagesBridge method returning Wallpaper.
Verified: BraveSmokeTest passes; all three patches Applied without -f on both the
arm64 Universal and the x86_64 Mono build; decompile-checked on arm64. Emulator
(x86_64): the Settings VPN callout card is gone and nothing crashes. The system
"Set Brave as your default browser app?" role dialog on the very first start still
shows, as in stock: it is Brave's one-off first-run request, not the recurring
default-browser dialog this patch skips (that one needs many app opens, not
reproduced). Sponsored new tab images never appeared on the emulator, so Disable ads
is verified in bytecode only.

2026-10-29: target moved 1.98.60 -> 1.98.62 (versionCode 429806204, GitHub release
Bravearm64Universal.apk). All three experimental patches apply unchanged without -f;
BraveSmokeTest passes.

2026-11-03: updated to 1.98.63 (versionCode 429806304, GitHub "Latest" release
Bravearm64Universal.apk), all three experimental patches apply unchanged; smoke +
CLI without -f.

2026-11-12: updated to 1.99.56 (versionCode 429905604); all three experimental patches apply
unchanged; smoke + CLI without -f.

2026-11-16: updated to 1.99.57 (versionCode 429905704, same signer); smoke test + CLI verified.

2026-11-22: updated to 1.100.58 (versionCode 430005804, same signer) together with the stable entry (APKMirror arm64-v8a bundle merged); BraveSmokeTest passes.

2026-11-27: updated to 1.100.59 (versionCode 430005904, same signer) together with the stable entry; all 11 new experimental
patches, Userscripts and the older ones verified by the four Brave smoke tests and the CLI without -f; not run on a device.
Combined run: all 18 Brave patches enabled at once (incl. Brave Origin) apply in one CLI run without -f, no conflicts.
Brave Origin and Turn off Brave News share BraveNewsPolicyFingerprint (News forces true in finalize); BraveNewsOriginSmokeTest.

2026-12-07: updated to 1.100.62 together with the stable entry; all six Brave
smoke tests and the combined CLI without -f verified; runtime NOT_RUN.

2026-12-13: updated to 1.101.63 together with the stable entry (see there).

2026-12-17: "Fullscreen mode" added (#237) and "Keep toolbar visible" moved onto the same shared
constraints hook; anchors: the constraints helper (kept OffsetTag types + J.N.VIIOOZ), the kept
CompositorViewHolder, SplitChromeApplication.onCreate and the page-menu fingerprints. Fullscreen,
Keep toolbar visible and Userscripts smoke tests pass on the GitHub Universal and the Play build;
FingerprintProbe OK-unique on both; runtime NOT_RUN.

2026-12-17 (#250 follow-up): Turn off Brave News applies on the Play/Mono build too (alone, with
the #263 reporter's patch set and with every Brave patch; CLI 2.7.0 without -f), so the reported
failure did not reproduce here. All Brave smoke tests now take MORPHE_BRAVE_APK and pass on both
builds; runtime NOT_RUN.

2026-12-18: updated to 1.101.66 together with the stable entry (see there).

2026-12-19: updated to 1.101.67 together with the stable entry (see there).

## Newer notes

2026-12-25 (1.101.68): updated to version 1.101.68 together with the stable entry (see brave.md).

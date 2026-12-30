# Brave Browser

`com.brave.browser`, `COMPATIBILITY_BRAVE`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-08-19 against brave.apkm v1.93.136, re-anchored 2026-09-18 against
v1.95.104 (versionCode 429510404, the current APKMirror build). All Brave Origin
anchor strings and non-obfuscated classes (BraveOriginPreferences,
BraveOriginSettingsLauncherHelper, profiles/Profile) are present. Obfuscated class
names rotate between versions, but every fingerprint is string/shape-based so it
resolves at patch time. 1.95.104 swapped the parameter order of the package/product
pref writer from (Profile, String) to (String, Profile), which broke the fingerprint
pinning v1.93.136; the patch matches the new order and is bytecode-verified in
BraveSmokeTest.

2026-11-07: updated to 1.99.55 (versionCode 429905504, GitHub "Latest" release
Bravearm64Universal.apk, same signer), all patches apply unchanged; smoke + CLI without -f.
Real-device check (Android 15, arm64), patched build: cold start, new tab page,
Settings and its search (Brave Origin listed), no crash log - the first run of the real arm64
build (the emulator only runs the x86_64 one).

2026-12-24: "Scroll with volume keys" (opt-in), one patch for Brave, Lemur and Firefox. The browser window's
dispatchKeyEvent override (manifest class, Android method) starts with a call that hands the app Page Down/Up for
a volume key, or the event as it came while sound plays, in a call, while typing and with nothing focused.
BrowserExtrasSmokeTest; seen on the emulator (x86_64 build of the same version).

## Until 25 December 2026, from inside the entry

History (1.95.104 and 1.96.61 were targets until 2026-10-19, see the last note):

Verified 2026-10-07 against com.brave.browser 1.96.61 (versionCode 429606104,
APKMirror bundle merged with APKEditor). Two Origin log messages were reworded
("getIsSubscriptionActive prefs are unavailable", "requestCredentialSummary
profile is null or destroyed"), which broke the full-string anchors; both now
match by prefix. All other anchors (pref keys, policy strings, Origin
preferences shape) were unchanged. BraveSmokeTest passes on 1.95.104 and 1.96.61.

Also 2026-10-07: the Origin "Privacy preserving analytics" and "Statistics
reporting" switches only wrote a SharedPreferences key nothing read (P3A and the
usage ping are native). The listener now also writes brave.p3a.enabled /
brave.stats.reporting_enabled through LocalStatePrefs + PrefService (real class
names, shape-matched methods). CLI-applied and decompile-checked on 1.95.104 and
1.96.61; runtime-checked on 1.96.61 (switch flips the native pref).

Also 2026-10-19 (issue list; smoke test + jadx/dexdump review of all three stock
builds, not runtime-tested): the Origin "Web discovery project" switch only wrote
a SharedPreferences key nothing read too (no Java gatekeeper). Its native pref is
profile-scoped ("brave.web_discovery_enabled" - the same pref the Search engines
screen's "send_web_discovery" switch writes, through owl.a(ChromeBaseSettingsFragment.H0)
in 1.97.56, sdl.a / ffl.a in 1.95.104 / 1.96.61), so the listener's branch now writes
it through the fragment's Profile field and that (BrowserContextHandle)PrefService
helper, resolved from the Search engines writer by its two strings and the call
shape; the Profile field is resolved by its type on the Origin preferences class.

Verified 2026-10-07 against 1.97.56 (versionCode 429705604, GitHub release
Bravearm64Universal.apk): all patches apply unchanged; BraveSmokeTest passes.

Rule 12 (2026-10-19 audit): the Brave Origin resource patch (XML defaults) re-encodes
the resource table, which strips the literal surrounding quotes of the Arabic
(values-ar) 0_resource_name_obfuscated value "%1$s" و"%2$s" (it comes back as
%1$s" و"%2$s). Cosmetic: a quote mark in one Arabic string.

2026-10-19: older targets 1.95.104, 1.96.61 dropped (latest version only, owner);
BraveSmokeTest runs against 1.97.56. No versionCode: Brave's arm64 and x86_64
builds of one version carry different versionCodes.

2026-10-23: target moved 1.97.56 -> 1.98.60 (versionCode 429806004, GitHub release
Bravearm64Universal.apk). The Origin restart snackbar the policy-write callback
calls is now (II)V (title and message string ids, p5()V before): the listener
rewrite reads both ids from the `const` loads before that one call site (anchor:
"Failed to set policy value for " plus the single BraveOriginPreferences void call)
and loads them into two free locals found by a liveness check. All policy keys,
pref keys and the other Origin anchors are unchanged. The new 1.98 activation flow
(the "Ready to activate" snackbar and the Skus activation limit) is untested; on a
fresh install it is not reached, because step 6 forces the token check that sets
the O0 lock flag false. BraveSmokeTest passes on 1.98.60; CLI-applied without -f
and decompile-checked on the arm64 build (25 methods + 1 helper, all 9 Origin
defaults true, no string value changed). Emulator (x86_64 BraveMonox64 1.98.60,
stock control): Origin opens without the paywall, all switches ON, toggling shows
the "Changing Brave features" restart snackbar, brave_origin_off_* prefs are written,
the activation flow does not appear, no crash.

2026-10-29: 1.98.62 (versionCode 429806204, GitHub Bravearm64Universal.apk). The
update-scout row said 1.100.36, but that tag is a Nightly build
(com.brave.browser_nightly); the stable "Latest" release is 1.98.62, so that is the
target. Brave Origin applies unchanged.

2026-11-03: updated to 1.98.63 (versionCode 429806304, GitHub "Latest" release
Bravearm64Universal.apk, same signer); Brave Origin applies unchanged; smoke + CLI
without -f.

2026-11-03 (#121): "DNS filter" (opt-in; options dohUrl, default CleanBrowsing
Family, and dohMode strict|fallback). Chromium's PolicyProvider.notifySettingsAvailable
(Bundle) (R8-merged, 1.98.63: bbf.a; found by the "#notifySettingsAvailable()" log
prefix + (Bundle)V shape) puts the enterprise policies DnsOverHttpsMode
("secure", or "automatic" for fallback) and DnsOverHttpsTemplates (the URL) into
every non-null policy bundle before Chromium reads it, so the Secure DNS screen is
managed and locked and Brave says it is managed by an organisation. The app
restriction getters are untouched (no managed first run). Strict means nothing
resolves while the resolver is unreachable. Verified on 1.98.63 by BraveSmokeTest
(default and fallback options); not runtime-tested.

2026-11-12: updated to 1.99.56 (versionCode 429905604, Google Play arm64 merged, same signer). Probe:
every Origin, DNS filter, Disable ads and Disable telemetry fingerprint OK-unique, all patches apply
unchanged; smoke + CLI without -f; not run on a device.

2026-11-16: updated to 1.99.57 (versionCode 429905704, same signer); smoke test + CLI verified.

2026-11-22: updated to 1.100.58 (versionCode 430005804, APKMirror arm64-v8a bundle merged, same signer); BraveSmokeTest passes.

2026-11-27: updated to 1.100.59 (versionCode 430005904, same signer, Play split merge base + chrome + on_demand + config.en).
Brave/BravePortA/BravePortB/Userscripts smoke tests and the CLI without -f verified; not run on a device.

2026-12-07: updated to 1.100.62 (Play arm64 split merge, same signer). BraveSmokeTest,
the five focused Brave smoke tests and the CLI without -f verified; runtime NOT_RUN.

2026-12-13: updated to 1.101.63 (versionCode 430106304, GitHub release Bravearm64Universal.apk, sha256
6732b972, same signer). The NTP and promo code now read prefs through SharedPreferencesManager
readInt/readBoolean instead of SharedPreferences getInt/getBoolean, which broke "Hide promotional
prompts" and "Bookmark speed dial"; both now hook the new reads. The page menu copies its model into
the factory range (move-object/from16), which the Userscripts row clone now mirrors. Verified: all six
Brave smoke tests, FingerprintProbe, CLI without -f for all 18 Brave patches with a full stock-vs-
patched comparison. Runtime on morphe-test with the x86_64 build of the same version (stock control):
no VPN callout in Settings, no rate dialog with qa_force_rate_dialog set, speed dial kept with Show
top sites off. Userscripts runtime NOT_RUN: the x86_64 build lays out its Exit row differently, so
the clone refuses it there (the arm64 build is verified at bytecode level).

2026-12-17 (#263): the Origin switch binder skipped Brave's native read, so a switch turned off
showed on again (XML default) when the page reopened while the feature stayed off. The binder now
sets the switch from the listener's brave_origin_off_<policy> key before returning; setChecked is
TwoStatePreference's (Z)V found by shape above ChromeSwitchPreference (reads, then stores its
argument into, the same own boolean field). All eight Brave smoke tests and the CLI without -f
(Origin + News, and all 21 Brave patches) pass on the GitHub Universal and the Play/Mono build of
1.101.63. FingerprintProbe is OK-unique except the known double PlainTextShareFingerprint match; it
does not cover the binder or the setChecked lookup, which BraveSmokeTest asserts. Stock-vs-patched
comparison on the GitHub build (only the binder changes); on Mono only the binder was compared.
Runtime NOT_RUN.

2026-12-18: updated to 1.101.66 (versionCode 430106604, GitHub release Bravearm64Universal.apk, sha256
9a07414d, same signer). No code changes: all eight Brave smoke tests pass, FingerprintProbe OK-unique except
the known double PlainTextShareFingerprint match (both sites patched), the CLI without -f applies all 20
Brave patches, and the stock-vs-patched comparison changes the same 49 methods as on 1.101.63 (same
stock bodies after R8 renames). Runtime NOT_RUN.

2026-12-19: updated to version 1.101.67 (versionCode 430106704, GitHub release Bravearm64Universal.apk,
same signer). No code changes: all eight Brave smoke tests pass, FingerprintProbe OK-unique except the
known double PlainTextShareFingerprint match (both sites patched), and the CLI without -f applied all
21 Brave patches together. Runtime NOT_RUN.

2026-12-20 (#288): "External download manager" (opt-in, shared with Lemur Browser). Chromium starts the
transfer before Java hears of it, so the extension (chromiumdownloads.mpe) captures every
DownloadInfo.createDownloadInfo, waits in onDownloadItemCreated/onDownloadItemUpdated until the new
http(s) item has a target path (after Brave's own location or "Download file again?" prompt), then
lists Brave and the non-browser apps that open the link; another app gets ACTION_VIEW (Referer header)
and Brave's download is cancelled through its notification's DOWNLOAD_CANCEL intent. Incognito is left
alone; a download that finishes first closes the chooser. ChromiumDownloadsSmokeTest, probe OK-unique.
Runtime PASS on the x86_64 GitHub build with 1DM: chooser after Brave's prompt, "Brave" keeps the file,
1DM opens its add-download dialog with the link and Brave's copy is cancelled.

2026-12-22 (#289): the Userscripts screens open on a Root Mount install too. Mount keeps the stock
manifest, so they start as a stock activity that is not exported and the AppComponentFactory creates
ours for our private actions only (same as Patch settings). They also keep clear of the system bars.

## Newer notes

2026-12-25 (1.101.68, #314): updated to version 1.101.68 (versionCode 430106804, GitHub release
Bravearm64Universal.apk, sha256 622c5d62, same signer). Compared with the 1.101.67 file, every zip entry is the same
except the version in the manifest, the signature files, one .pak, libchrome.so and the dex files, and the dex files
differ only in their checksums, the version strings and the versionCode constant. So the class names and numbers in the
notes for 1.101.67 still hold, and no patch code changed. The maintenance dashboard called this version a REGRESSION:
its run switches every Brave patch on without options, and "Custom new tab wallpaper" (the only Brave patch with a
required option) stops when no image is chosen. The run ended there with six patches applied, so it says nothing about
the patches after it. Smoke tests, FingerprintProbe, CLI and runtime on 1.101.68: not run when this was written.

2026-12-25 (1.101.68, #315): Brave already has edge to edge, so no patch was made. Read in the dex and in Chromium's
source at 159.0.8154.113; not tried on a device. EdgeToEdgeBottomChin, EdgeToEdgeEverywhere and EdgeToEdgeTablet are on
by default. The bottom part (EdgeToEdgeUtils, qo6 here) needs Android 11 (Oppo and Xiaomi: 14; EdgeToEdgeEverywhere on
Realme: 15), gesture navigation and, on tablets, a wide enough screen. A web page is drawn under the gesture bar when it
asks for it (viewport-fit=cover). The top part (under the status bar) is EdgeToEdgeTopInset, off by default:
brave://flags/#edge-to-edge-top-inset, "Refactor and new top inset" (param enable_top_edge_to_edge), again only for
pages that opt in. A patch would only switch that flag on for everybody. Chromium calls it a prototype, and the same
insets are used by the bottom toolbar, the keyboard and web fullscreen, next to our toolbar and Fullscreen patches.

2026-12-25 (1.101.68, #288): asking for the download manager before Brave starts was looked into and not built.
There is one earlier point: native calls WebContentsDelegateAndroid.canDownload(GURL, String method)Z (JNI name kept)
before a download item exists. It gives only the link and the method: no file name, type, referrer or cookies. The
answer is a plain boolean on the UI thread, so it cannot wait for the user. Asking first means answering false, which
drops the server's reply, and asking the server again when the user picks Brave. That breaks downloads made by a form
(POST), links that work once, blob: links and the name from <a download>. It also runs for PDFs that Brave opens itself,
and the type is not known there. Today's hook keeps all of these working in Brave, so it stays.
Smaller idea, not built: hold Brave's "Downloading" message only while our chooser is pending. The message controller
has one (OfflineItem, Z, Z, Z)V method with "Download.Progress.InfoBar.Shown" (de6.d here, one match in Lemur too).
Open: whether the item's id is the guid we already keep, whether onDownloadItemCreated comes before the message, and
how to show the message again when Brave is picked. The transfer would still run meanwhile.

2026-12-26 (1.101.68, #316): in Fullscreen mode a focused text box brought the toolbars and system bars back. Stock pins
the toolbars while a text box has the focus: one of the reasons in TabStateBrowserControlsVisibilityDelegate (pyj.t here,
the method Auto-hide toolbar with accessibility services also changes), and our mapping never changes a pinned state. That one
reason is now ignored in Fullscreen mode; a dangerous page, an error page and loading still pin them.
The system bars: our listener asked isVisible(systemBars()), which is only true when every type is, the caption bar too. It
now asks for the status and navigation bar, and leaves them alone while the on-screen keyboard is open: Android shows the
navigation bar with it (from memory of Android's code, not checked). Known limit: switched on while a text box already has
the focus, the toolbars go once the focus changes. Built from the dex; smoke test and emulator not run when this was written.

2026-12-26 (1.101.68 x86_64, seen on the emulator, Android 15): in Fullscreen mode the toolbars and system bars stay hidden
while typing and scrolling (#316), after a rotation and a restart, and "Exit fullscreen mode" brings them back; AMOLED black
is black. The two-finger swipe down did nothing in the middle of a page. On Android 15 and later Chromium hands a page's
touches to its graphics process (InputTransferHandler.maybeTransferInputToViz), so the view gets one touch and a cancel; it
does not while a text box has the focus, and there the swipe worked. In Fullscreen mode both transfer methods now answer
that nothing was handed over.
The fix on the emulator (same build and day): the swipe works mid page, 5 of 5 (injected touches, not a finger); scrolling, pinch,
links, selecting text, typing and leaving Fullscreen mode still work.

**Patch interactions (2026-12-26, 1.101.68).** The Brave Origin page reads the real native pref for analytics, statistics and Web
discovery and refuses a tap that did not take. Disable telemetry filters PrefService.setBoolean: the two report prefs can only be
written as false, whoever writes them. Brave has its own settings for private tab screenshots ("Allow screenshots in private
tabs") and for the opening screen ("Last open tab"), which two of our patches repeat. In Brave's own Privacy page a tap on
the two report switches looks on until the page is opened again; the pref stays false. Smoke tests PASS.
Runtime (2026-12-27, emulator, x86-64 build 1.101.68): the released dev.9 showed analytics, statistics and Web discovery as on when the page
opened; now they show as off, and a tap on analytics or statistics leaves them off.

2026-12-27 (owner): Disable ads, Disable telemetry, Hide promotional prompts and Stop promo notifications are selected in Manager.
Checked on 1.101.68: the retention publisher and its scheduler (`fdg`) only post Brave's own reminders, and `qqk.onResult` only shows the
"tips notifications" opt-in. Site notifications go through NotificationPlatformBridge, which is not touched.

2026-12-27 (1.101.68): "Choose long-press menu entries" (opt-in) added. A row "Long-press menu" in the page menu opens a list with ticks;
unticked entries are left out from the next long press on. Nothing is hidden until the user picks something. Unit and
smoke tests pass and both new fingerprints are unique. Emulator (the x86-64 build, the arm64 one does not start there): unticked entries are gone
from the menu of links and pictures, also after a restart; with nothing ticked the full menu comes back.

- Place: `ContextMenuHelper.showContextMenu` asks its populator for a List of groups. The list goes through `LongPressMenu.filter` before
  Brave checks whether it is empty, so both populators are covered.
- An entry is known by the resource name of its menu id (`contextmenu_copy_image`), read at runtime. String names are obfuscated in this
  app, id names are not. An entry we do not know stays, and so do entries that another patch might add.
- If every entry of a menu would go, the whole stock menu is shown: Brave opens nothing for an empty list.
- A group that ends up empty is taken out too. Brave draws the line before a group first and only then looks whether it is empty.
- Without a choice (always shown): Load image, Copy (phone and email), Show details, Open in Brave browser and the shared highlight entries.
- The smoke test compares the app's whole table of menu ids, so a new entry in an update fails there and can be offered.
- The page entries (back, reload, print) only appear where Brave shows a menu for an empty spot, mostly with a mouse.

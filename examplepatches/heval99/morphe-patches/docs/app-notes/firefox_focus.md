# Firefox Focus

`org.mozilla.focus`, `COMPATIBILITY_FIREFOX_FOCUS`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Written 2026-10-18 against org.mozilla.focus 158.0 (versionCode 402802337 for both the
x86_64 and arm64-v8a builds, APKMirror bundles), signer CN=Release Engineering, O=Mozilla
Corporation (cert SHA-256 6203a473...4ffc). Focus is built with -dontobfuscate and GeckoView
keeps its whole API, so class and method names are stable anchors.
  - Add-on support (extensions/firefoxfocus): WebExtensionController.setPromptDelegate wraps
    the delegate (stock Focus never answers install prompts, so installs hung); installs the
    manager starts are allowed with private browsing, anything else asks. FocusApplication
    .onCreate tracks the foreground Activity. WebExtensionBrowserMenuBuilder's constructor
    forces showAddonsInMenu and swaps onAddonsManagerTapped for the manager (install
    uBlock Origin / Violentmonkey / Tampermonkey / Dark Reader from AMO, settings, enable,
    update, remove).
    WebExtension$Action.openPopup shows popups in a GeckoView dialog. Installed add-ons are
    checked for updates on addons.mozilla.org at most once a day.
  - Enable about:config: GeckoRuntime.create(Context, GeckoRuntimeSettings) sets it first.
  - Disable telemetry: Glean is already off in Focus; the usage-reporting service and ping
    never start or send, the Daily usage ping setting defaults to off, Nimbus.fetchExperiments
    returns at once. Crash reports are untouched (Focus asks before each one).
  - Disable rating prompts: the inlined review step in MainActivity.onCreate ("Pending" /
    "ReviewNeeded" / "Reviewed") always reads "Pending".
  - Hide promotional prompts: Onboarding isCfrEnabled / isPromoteSearchWidgetDialogEnabled
    delegate reads are false (tips and the search-widget promo after erase).
FirefoxFocusSmokeTest and FirefoxFocusAddonsSmokeTest pass; CLI applies all five without -f
and the disassembly shows each change. Emulator (morphe-play, API 35, x86_64) 2026-10-18,
re-signed stock vs patched: no crash; uBlock Origin 1.75.0 and Violentmonkey 2.49.0
install from the manager, uBO blocks on canyoublockit.com and its popup renders, a Greasy
Fork userscript installs through Violentmonkey's confirm tab and runs, add-ons and scripts
survive Erase and two relaunches, about:config opens, Daily usage ping shows off. uBO's
"More" pane is empty, the same as in Firefox itself. Rating/promo patches bytecode-only.

2026-10-25: updated to version 158.0.2 (versionCode 402940253, the Play build: APKPure
XAPK merged, armeabi-v7a, same Mozilla signer; Mozilla's archive builds use other per-ABI
codes). FirefoxFocusSmokeTest passes; CLI (no -f) applies all 5 patches, 14 methods change
plus the extension classes. Emulator not re-run for this bump.

2026-10-26 (#86): the manager also offers Dark Reader (addon@darkreader.org); it has no
options_ui, so Open settings falls back to its popup page. FirefoxFocus smoke tests pass.
Emulator (morphe-test, arm64 158.0.2 merged from APKMirror, same signer, all 5 patches):
Dark Reader 4.9.133 installs from the manager, darkens example.com, its popup and Open
settings render, On/Off works, and it survives Erase and a relaunch; no crash.

2026-11-03 (#121): "DNS filter" (opt-in; options dohUrl, default CleanBrowsing Family, and
dohMode strict|fallback), shared with Firefox (shared/misc/dns): GeckoRuntimeSettings
setTrustedRecursiveResolverMode / Uri / ExcludedDomains overwrite their argument at entry (3
TRR only, or 2 TRR first for fallback; the URL; an empty list), and GeckoRuntime.create
(Context, GeckoRuntimeSettings) calls the mode and URI setters first (Focus never sets them).
Focus has no Secure DNS setting to hide. GeckoView sets these as default prefs and resets
their user values on every start, so with Enable about:config a network.trr.* edit lasts
until the next restart. Strict means nothing resolves while the resolver is unreachable.
FirefoxFocusSmokeTest (default and fallback options) passes on 158.0.2; not runtime-tested.

2026-11-04: updated to version 159.0.1 (versionCode 403061757, Play arm64 via gplaydl, same
Mozilla signer). 159 replaced the browser menu with Android Components' Compose menu, so
WebExtensionBrowserMenuBuilder (Add-on support step 3 up to 158) is gone. Add-on support now
hooks BrowserMenu.menuGroupsFor(BrowserState, Drawable) at its return-object: addMenuItems
adds a row before the "settings" row with each enabled add-on's browser action (title,
GeckoView icon, the selected tab's override) and "Extensions" (the manager). Taps are Focus
MenuItemTapped events with a ToolbarMenu$FocusMenuItem proxy; MenuMiddleware.invoke (only the
erased (Object, Object, Object) bridge is left, matched by name + arity) passes the action to
onMenuAction first, Focus dismisses the menu and the extension runs the entry. The Compose
menu classes are reached by reflection (R8 narrows StandardMenuItem's constructor per release).
The other patches apply unchanged. Both FirefoxFocus smoke tests pass; not runtime-tested.

2026-11-05 (#130): "Move address bar to the bottom" (resource patch). fragment_browser.xml
pins the BrowserToolbar (id browserToolbar) in a CoordinatorLayout with
android:layout_gravity=top; the patch sets that attribute to bottom. Verified:
FirefoxFocusSmokeTest asserts the attribute in the decoded layout, the CLI without -f applies
it (aapt2 shows 0x50), and the emulator shows the bar above the navigation bar on a loaded
page. Height, elevation, id and behaviour are untouched.

2026-11-07 (audit fix): Focus lays the page out for a top toolbar in code, so the bar slid up
over the page while scrolling (EngineViewScrollingGesturesBehavior with DependencyGravity.Top;
R8 kept no Bottom variant) and the fixed mode left a gap at the top (showAsFixed sets the
engine view's topMargin). A code half now makes enableDynamicBehavior call showAsFixed, and
showAsFixed and the fullscreen handler (FullScreenIntegration.fullScreenChanged; 162.0 moved
it out of the feature lambda) write bottomMargin instead. Hide on scroll is off while the bar
is at the bottom.

2026-11-13: updated to version 160.0 (versionCode 403082131, Play arm64, same Mozilla signer).
160 wraps the Compose menu item title: StandardMenuItem now takes MenuItemTitle(Text) instead
of the Text, so the Add-on support extension (AddonsMenu) wraps the title when MenuItemTitle
exists and still passes the bare Text on 159 and older. The other patches apply unchanged.
Both FirefoxFocus smoke tests and the CLI without -f pass; not runtime-tested.

## Until 25 December 2026, from inside the entry

2026-11-18: updated to version 160.0.1 (versionCode 403201659, same signer).

2026-11-27: updated to version 161.0 (arm64 versionCode 403222205, same signer); smoke tests and CLI without -f verified.

2026-12-10: updated to 162.0 (arm64 versionCode 403381903, same signer). 2026-12-11:
re-anchored the Nimbus fetch through the AC subclass superclass and the fullscreen margin
to FullScreenIntegration.fullScreenChanged. FirefoxFocusSmokeTest 1/0; CLI 2.1.1 without
-f applied the six patches it was given (output A473910AE54CE16F7083B8FA3CBF96ECE9468239C49E00DD26B57FE407AE8EF9);
independent apply byte-identical (15 changed methods in 10 classes). Runtime NOT_RUN.
That run left out Add-on support, which did not match 162.0: R8 now renames the Android
Components classes it used (BrowserState is Ljg0;). 2026-12-12 (#241): menuGroupsFor is
matched by name and shape, and the patch resolves the renamed classes and members from
menuGroupsFor and Kotlin toString labels into FocusSymbols.table(); the extension no longer
names them or kotlin.* (Function0/Unit are gone in 162.0). Against the 162.0 Play split set
(merged, SHA-256 1D22DEA3...5DD3): FingerprintProbe 10/10 OK-unique, FirefoxFocusAddonsSmokeTest
and FirefoxFocusSmokeTest PASS, extension FocusSymbolsTest 4/4, CLI 2.1.1 without -f applied
Add-on support (output 9F0F1BAC0CA5ECC164F4D4B3EC7183B6BDE67FD5C61172E020331F064E4FAEDD).

Runtime PASS (2026-12-12, owner-approved local emulator, x86_64 image with arm64 translation,
stock re-signed control vs patched): the Extensions entry before Settings, the manager dialog,
installing Cookie-Editor, its menu entry and its popup all work; no crash, no reflection errors.
Not exercised: opening a tab from an add-on (AddonsManager's AddTab default method and
AppStore.dispatch lookups). Not observed: the install permission prompt (setPromptDelegate wrap).

2026-12-17: updated to version 162.0.1 (Play arm64 build, versionCode 403481955, same signer). R8 renamed
the Android Components classes again (BrowserState is now Lgg0;); Add-on support resolves them unchanged.
FirefoxFocusSmokeTest and FirefoxFocusAddonsSmokeTest (names updated) PASS; CLI 2.7.0 without -f applied
all seven; full comparison: 20 changed methods in 15 classes plus the extension classes. Runtime NOT_RUN.

2026-12-20 (#288): "External download manager" (opt-in). Focus carries Android Components' downloads chooser
(Fenix's External download manager setting) with its lambda hard-wired false; the patch sets the unboxed
result to true in the download processor (Lm82;->c on 162.0.1), so a download offers Focus and the apps
that open its link. FirefoxFocusDownloadsSmokeTest, probe OK-unique. Runtime PASS on the emulator: the
"Complete action using" chooser lists 1DM and Focus, 1DM opens with the link; stock shows its usual prompt.

2026-12-24: "Strip tracking parameters" (opt-in), the same patch as Firefox. BrowserExtrasSmokeTest; seen on
the emulator. Text selected and copied inside the address bar keeps the full link.

2026-12-24: updated to version 162.0.2 (versionCode 403521649, same signer). Smoke test and real matcher
pass; CLI without -f applied the default patches and, in a second run, the opt-in ones too. Stock comparison
of the defaults: 302 methods in 90 classes (285 of them added extension code), manifest unchanged. Opened on the emulator without a crash; the
patched features were not tried there.

## Newer notes

2026-12-27 (owner): "Move address bar to the bottom" is no longer selected in Manager; it moved the bar for everyone.

2026-12-28 (162.0.2): "Bypass paywalls" (opt-in) added for issue #310, shared with Firefox.
The bundled Bypass Paywalls Clean 4.5.1.5 WebExtension by magnolia1234 (MIT, see NOTICE; release
mirror nikolqyy/bypass-paywalls-firefox of 2026-12-15) is unpacked under
`assets/extensions/bypasspaywalls/` from `patches/src/main/resources/paywalls/`. GeckoRuntime.create
calls `PaywallBypass.install(v0)` before its success return; the helper reflects to
`WebExtensionController.ensureBuiltIn("resource://android/assets/extensions/bypasspaywalls/", "magnolia@12.34")`
and logs any failure without stopping Focus. Focus's add-on support skips built-ins for the
private-browsing grant, so the built-in runs in Focus's private tabs. The manifest update_url is
removed and the update check defaults off; language content scripts (en, fr, de, it, nl, es/pt,
fi/se, pl) stay bundled. Smoke/bytecode checks only; runtime NOT_RUN.

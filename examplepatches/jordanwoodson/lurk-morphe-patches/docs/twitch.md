# Twitch patch work

## Objective and current state

Apply the same workflow used for Rumble and Kick: inspect the original app, implement
the viable equivalents of the existing patches, verify the resulting APK and runtime
settings, and publish a tested stable Lurk release through the repository workflow.

The supported target is `tv.twitch.android.app` **32.2.0**, version code **3202006**.
The patches were written against 31.6.0 (3106006), moved to 31.7.0 (3107006) on 2026-10-21, to
31.8.0 (3108006) on 2026-10-29, to 31.9.0 on 2026-11-04 (rolled back the next day: APKMirror only had
`31.9.0_BETA`, a different build, so Morphe Manager couldn't download it), to 32.1.0 on 2026-11-18 and to 32.2.0 on
2026-11-28, the
first release after 31.8.0 that APKMirror lists as stable and `bin/manager-link` passes for. The stored input
is APKMirror's universal bundle (arm64-v8a, armeabi-v7a, x86 and x86_64; ldpi to xxhdpi; Android 12L+) in
`apks/twitch/32.1.0/`; `bin/apk-add` verified its signature. Its x86_64 code lets the emulator run it without
ARM translation, and the arm64 code is what phones get.

Allowed sources are APKMirror, Google Play and Uptodown (see [CONTRIBUTING.md](../CONTRIBUTING.md)).
The variants used are listed here:

- [Google Play](https://play.google.com/store/apps/details?id=tv.twitch.android.app)
- [Uptodown versions](https://twitch.en.uptodown.com/android/versions)

What changed from 31.6.0 to 31.7.0 for the patches: the React Native bundle (still Hermes v98)
renumbered its strings, functions, literals and registers, and the React Native player moved its
player, metadata, stream URL and release handling from `TwitchIVSPlayerView` into a new
`PlaybackSession`. Patterns that carry string IDs now resolve them from the bundle
(`HermesBundle.id8`/`id16`).

What changed from 31.7.0 to 31.8.0: the bundle (still Hermes v98) has a new SHA-256 and renumbered
again. `PlaybackSession` became `PlaybackSlot`, which a registry keeps per playback key and attaches
to a `PlaybackEdge` (the player view, a `PlaybackDisplay`) instead of owning a final display; Mute
stitched ads now finds the session by the two player interfaces it implements rather than by name.
`PreloadHolder.preload` gained an owner parameter after the URL (Playlist proxy). The edits whose
registers, offsets or memo-cache slots are the compiler's (Hide Clips in `DiscoveryFeedContent`,
the player's Share button) were re-derived from 31.8.0's disassembly. Of the other 61 functions with
Hermes edits, 48 are the same as in 31.7.0 apart from string, literal and jump encodings, 6 changed but
are edited by name (a component returning null, a prop read as false), and 7 anonymous ones are found
by byte anchors and size checks (Hide Clips' three clip callbacks, compared by hand, are unchanged).
The version-pinned tests that name R8-renamed classes, string or resource IDs or Metro module numbers
were moved to 31.8.0's, and the stock bundle's SHA-256 they pin with it.

What changed from 31.8.0 to 31.9.0: the bundle (still Hermes v98) has a new SHA-256, renumbered again, and its
string table passed 65,535 entries, so some property reads now use the 32-bit `GetByIdLong`; `falseProperty`
handles both forms. `SkylineLeaderboardTrophy` no longer takes a `hasBoards` prop but calls
`useChannelLeaderboard()` and returns null without `hasLeaderboard`, which Hide chat highlights now reads as
false. `SubscribeButton` gained a third render path (a primary-variant button) next to the text and icon
buttons, so Hide subscription upsells guards three returns. The compiler-pinned edits (Hide Clips in
`DiscoveryFeedContent`, whose pager array is now r96 with the jump past the third child at 0x6f61, and the
player's Share button) were re-derived from 31.9.0's disassembly; an old Hide Clips pattern matched a different
three-element array in 31.9.0, which the offset check caught. Natively, the Ultralight player's eligibility now
reads `R.bool.isTablet` and leaves tablets on the native player; Tablet layout hooks that read too. The
version-pinned tests (Hermes offsets and registers, Metro module numbers) were moved to 31.9.0's; the stock
bundle's SHA-256 is now read from `Hermes.kt` by every test that checks it.

What changed from 31.9.0 to 32.1.0: the bundle (still Hermes v98) has a new SHA-256 and renumbered again. The
compiler-pinned Hermes edits were re-derived from 32.1.0's disassembly: Hide Clips in `DiscoveryFeedContent`
(pager array r97, built from r98; the jump past the third child goes to 0x711b; its hook props gained
`onSubfeedRequested` and `onEntrySurfaceRequested`, so `openClipDeepLink` is slot 7 in r86 with memo slot 220,
and the free register for the native clip callback is r163), the player's Share button (onShare r35, props
r85), Hide subscription upsells' primary-button cache jump (its object literal got shorter), and Block display
ads' FeedAd branch, which `isEdgeVisible` now reads as `context.removedAdIds.has(node.id)`. `wireEvents` keeps
each event's name in an environment of its own before it creates the handler closure, so Show deleted messages
finds the clearchat subscriber with that store in between. Natively, R8 now merges far more classes: the drops
notification presenter shares a class with eight other presenters (its view-event handler is the one whose
lambda tests for the Claim event, and that lambda's constructor takes the merged presenter type), the IRC event
parser shares one too, and getters such as `DropPresentation`'s drop were inlined into field reads. The chat
image loader moved its height-constraint check into the constructor of its Glide target and reads box sizes
through getters on the placeholder drawable, so Chat image size hooks that constructor and Chat appearance
reads the size class from the placeholder at each return of the box size. The player presenters add themselves
to the Guest Star pause registry's set inline, so Sleep timer hands the set over from the registry's
constructor. `isTablet` gained a third read, the same Ultralight check inlined in the main screen's second
splash, which Tablet layout hooks as well. The chat notice mapper lost its "TestModerator has been a moderator
for 2 years!" string to a class of its own; its fingerprint uses `msg-param-gift-months` and `qa_partner`
instead. The version-pinned tests were moved to 32.1.0's names, offsets and module numbers; several now find
fields by type or pick a merged class's constructor by what it does instead of by name.

APKMirror reports the signing certificate SHA-256 as
`1338f9b049893cc70b78432a177582f90bd4bc6296ea4ed35bcc7df59687ac53`.
The supplied APK's verified signature matches this certificate, which is now pinned
in `twitch/shared/Constants.kt`. Decompiled Java, smali and resources are under
`$MORPHE_WORK/twitch/32.2.0/` (`bin/decompile twitch`). Twitch also embeds a Hermes v98 React Native bundle
and web-view JavaScript; native screens alone do not cover every feature.

**32.2.0.** Every patch applies to 32.2.0 (`bin/bump twitch 32.2.0`, 60 of 60), `bin/verify-hooks` passes and
`bin/manager-link twitch 32.2.0` reaches APKMirror's release page. The emulator here has no Twitch account, so the
signed-in screens (the React Native Home above all) were not looked at on 32.2.0. What changed from 32.1.0, and how
the patches follow it:

- *Watch without signing in*: the intent router and the main screen's navigation controller no longer ask the
  logged-out experiment. Signed out, each opens the Log In screen (origins `intent_router` and
  `navigation_controller`) for every destination but the Family Center. Their signed-in tests now pass through
  `TwitchPrivacy.opensMainScreen`, which answers yes while the switch is on; the experiment getter is still hooked
  for the settings list and the feed. Seen on the emulator: signed out, launch reaches `ViewerLandingActivity`,
  Home plays a stream and a channel opens with chat; before the two hooks it stopped at `LoginActivity`.
- *Default video quality*: R8 inlined the per-type reader (`video_quality` + `_live`, `_vod`, `_clip`) into its
  callers, each `"video_quality".concat(suffix)` followed by the preference base class's string getter with
  Twitch's fallback. The patch finds that getter through those call sites (they must agree on one) and hooks its
  start with `TwitchPlayback.qualityPreferenceFallback(key, fallback)`, which replaces the fallback of those three
  keys only. The getter serves every preference file, so the helper compares whole keys.
- *Player gestures*: the classic VOD overlay's forward amount is a field now, 30 or 10 (`ic_forward_10`), set by
  a method Twitch calls after the constructor and when the player's mode changes. The touch hook wraps the field
  read, and that method binds Lurk's icon and talkback again after Twitch's. The media session's -10000 and 30000
  were inlined into its command handler, so their fingerprints no longer name a signature.
- *Default startup tab*: `DiscoveryFeedRNInitialPropsBuilder.build` became `buildFeedMountProps` (11 parameters,
  `subfeedTab` still the fourth), which `buildFeedMount` and both `$default` bridges end in.
- *Navigation bar position*: R8 merged the main screen's insets lambda with another, so its owner is an `Object`
  field cast per case; the fingerprint asks for the activity's binding read between the padding and the margin.
- *Tablet layout*: a fourth `isTablet` read, in the signed-out welcome screen, sizes its scrolling text for a
  tablet's screen (40 sp, each line doubled). It is skipped and counted on its own.
- *Hide subscription upsells*: the stream info row loads the Upgrade button before it tests its flag; both orders
  are accepted.
- *Disable analytics*: Spade's `enqueue` and `flush` anchors stop before the environment slot their last
  instruction reads (10 to 11 and 33 to 36 here).
- *Hide Clips*, *Hide Home sections* (Hide Live tab): `DiscoveryFeedContent` was recompiled, with every register
  seven higher in the pager code, activeIndex in environment slot 6 and the pager's children in props slot 9. The
  edits now read registers, slots and offsets from the instructions they find (`findWild`, `pagerChildren`)
  instead of naming the compiler's. 32.2.0 also adds subfeed chips, whose hooks tell Live (1) from Clips (2)
  themselves, so Hide Live tab gained edits: a second `flag && activeIndex === 1` in the component;
  `useFeedData`'s `activeTab === 2` (which picks the Clips feed) becomes `activeTab > false`; `useHeldSubfeeds`
  takes `isLive` as false and compares its two Clips tests with 1; `useRealignLiveOnChipsToggle`'s effect always
  returns. The move had dropped one edit, which is back: the loading placeholder (`FeedCoverPlaceholder`) marks
  `FEED_TAB_INDEX[initialTab ?? "live"]` in its tab row, no tab at all once Live is gone, so with Hide Live tab it
  marks Following.

  **Verified on the stock bundle**, by `bin/test-twitch-interface-hermes` (no device): `HomeLiveTabProbe` and
  `InterfaceClipNavigationProbe` run the edited bytecode in a small interpreter (`tests/twitch/HermesMachine.kt`) for
  Hide Clips and Hide Live tab in all four combinations. The tabs module, `useFeedTabs`, `useFeedData`,
  `useHeldSubfeeds`, `useClipDeepLinkSurface` and the loading placeholder run from their entry with React doubled and
  imports resolved by name; `DiscoveryFeedContent` runs from its entry to where it keeps activeIndex (each initial
  tab), and in slices for the pager's children, the index comparisons and the clip props, which are compared with
  what the stock code builds. Every site is found by the finder the patch itself uses, so the probes name no offset,
  register, environment slot or module number. With any single edit of either switch left out, a check fails (34
  edits). Two things the probes establish that patching can't: r1 holds 1 at the two comparisons that now read it
  (nothing jumps into the code between its load and them), and the constants the closures compare with are loaded
  for that comparison only.

  `useStoriesShelf`'s callback that tests its first argument against 1 (the closure made at 0x3f7) needs no edit:
  the argument is the shelf's target, 1 expanded and 0 collapsed, not a tab. The callback keeps `argument === 1` in
  its "expanded" ref and hands the argument to the closure that calls `Animated.timing(shelfProgress, {toValue:
  argument, ...})`; its completion compares the same argument with 0; and its two callers, the expand and collapse
  handlers, pass the constants 1 and 0. `HomeLiveTabProbe` checks all of that: the callback forwards 0 and 1
  unchanged to the timing closure, and every caller in the hook's closures passes a constant 0 or 1.

  **Still not verified**: the React Native Home itself, on a device. It needs a signed-in account, which the
  emulator here doesn't have, so nothing on 32.2.0 has shown the tab row, the pager or a clip link with either
  switch on. The probes run the bundle's bytecode, not Hermes, React or the native side; and an index that the
  component hands to code the edits don't know (a hook added in a later version that compares it with 1 or 2
  itself, as 32.2.0's subfeed hooks did) is only found by reading the new bundle.

## Coverage

The table below covers the 13 Twitch patches that match the Rumble set. The ones added after
comparing Lurk with other Twitch bundles are in [Patches beyond the Rumble set](#patches-beyond-the-rumble-set). These are original patches
based on this APK; the Rumble and Kick fingerprints do not apply directly.

| Rumble patch area | Twitch equivalent and boundary |
| --- | --- |
| Change app name | Opt-in launcher label, default `Twitch Lurk`. |
| Lurk icon | Purple Lurk artwork, adaptive/round/monochrome launcher resources. Twitch's own icon stays, and Lurk settings › Interface › App icon (`app_icon`) switches the launcher to it: the launcher entry (`LandingActivity`'s MAIN/LAUNCHER filter) moves to two aliases, one per icon, and the choice enables one ([how it works](rumble.md#app-icon)). Verified with a Clone app build too, which switches on its own. |
| Remove tracking permissions | Removes the two present advertising-ID and Play install-referrer permissions. This alone does not stop other identifiers or telemetry. |
| Clone app | Opt-in package `tv.twitch.android.app.lurk`; renames all provider authorities (ten in 31.8.0), including Amazon's suffix, and the app's signature permission. Amazon sign-in and verified app links are unverified after re-signing. |
| Disable analytics | Native/RN Spade, local vendor consent decisions, ComScore permission, Branch events/tracking mode, Sentry and Crashlytics collection controls, and the in-app web pages' Sentry, Sprig, comScore and Nielsen requests. Details below. |
| Clean share links | Native/RN share intents and clipboard paths; removes known tracking parameters only on Twitch-owned hosts. Keeps timestamps, unknown parameters, fragments and unrelated URLs. |
| Disable autoplay | Separate switches for fresh feed-preview defaults and automatic next-video/clip advancement. Manual playback stays available. |
| Default video quality | Opt-in default rendition, Source initially. Saved choices including Auto win; unavailable renditions use Twitch's fallback. |
| Hide Shorts | `Hide Clips`: Home discovery and native channel-profile Clips tabs (*Keep Clips on channel pages* leaves the latter). Clip routes remain present. |
| Hide tipping and Rants | `Hide Bits tipping`: purchase/cheering controls, including native and RN chat buttons and the chat header's Get Bits. Received chat messages stay untouched. |
| Hide Premium upsells | `Hide subscription upsells`: Subscribe/Gift prompts (the chat header's, the stream title row's and channel pages' too) and Turbo promotions, including Try Ad-Free. Existing subscriber status and native member-management rows remain. |
| Block cookie notice | Hides the automatic notice only. Does not accept consent, change saved consent or disable manual privacy settings. |
| Block ads | `Block client ads`: takes the existing native client ad-decline path and completes its result. Does not remove ads stitched into streams or cover every RN ad path. |
| Unlock Premium | No patch. Local Turbo state exists, but no useful equivalent entitlement change was established. Signed playback/account benefits are server controlled. |

## Patches beyond the Rumble set

These were added on 2026-10-15 after comparing Lurk with other Twitch patch bundles and mods at the
feature level. Each was written from 31.6.0's own code and moved to 31.7.0 and 31.8.0 with the rest.

### Feature checklist

Every feature from that comparison that Lurk didn't have, and what covers it now. The sources compared
were ReVanced, the community Morphe bundles (hoomans, uyu, Kizu, ryykitty, Canic), PurpleTV and
ReVive, bttv-android, TwitchMod, Xtra, Twire and Frosty.

| Feature in other bundles | Lurk |
| --- | --- |
| Stitched (SSAI) ad handling without a proxy | Avoid stitched ads (picture-by-picture stream during breaks) and Mute stitched ads (fallback) |
| Proxy ad blocking | Playlist proxy (opt-in, own URL) |
| Hide display ads, audio ads | Block display ads |
| Fix login / notifications in re-signed builds | Fix notifications. Sign-in sends nothing signature-derived; the traced cause is in [Sign-in after re-signing](#sign-in-after-re-signing). |
| Disable Bugsnag | Not in 31.6.0 through 31.8.0. Nielsen and Sprig, the remaining reporters, are now in Disable analytics. |
| Disable Google Play services | Declined |
| Anonymous chat | Anonymous chat |
| Show deleted messages, ignore chat clears | Show deleted messages, with Ignore chat clears |
| Chat timestamps | Chat timestamps |
| Highlights and blacklist | Chat keywords |
| Chat appearance | Chat appearance |
| Badge, emote and message scale and spacing (Frosty) | Chat appearance |
| Emote and badge info sheet (Frosty) | Emote and badge info |
| 7TV/BTTV/FFZ emotes | Third-party emotes (opt-in), in the emote picker and autocomplete too |
| Third-party badges and pronouns | Third-party badges, with pronouns (opt-in) |
| Recent chat history | Declined: Twitch already loads it |
| Danmaku | Chat overlay (opt-in) |
| Hide Hype Train, leaderboards, gift and sub banners, pinned cheers, watch streaks | Hide chat highlights |
| Background audio | Background audio |
| Sleep timer | Sleep timer |
| Refresh stream | Refresh stream |
| Brightness/volume gestures, seek interval | Player gestures |
| Hide Clip/Cast/Share buttons | Hide player buttons |
| Video stats / latency | Show video stats (with uptime), Latency badge |
| Disable low latency, force ExoPlayer | Normal latency, Force ExoPlayer |
| VOD chapters | VOD chapters |
| VODHunter (sub-only and deleted VODs) | Declined |
| Default startup tab | Default startup tab |
| Don't keep search history | Don't save searches |
| Hide Home sections | Hide Home sections (and Hide Clips now covers the native Home tabs) |
| Hide mature-content warning | Hide mature content warning |
| Tablet UI | Tablet layout |
| Navigation bar position | Navigation bar position |
| Auto-claim channel points | Auto-claim channel points |
| Auto-claim Drops | Auto-claim Drops (presses the drops notification's Claim) |
| Twitch debug mode | Declined |
| Twitch's newer React Native player bypassing native hooks | Use native player |

Two patches have no counterpart in those bundles. *Watch without signing in* opens Twitch's own
signed-out mode. *Fix stuck start screen* fixes a stock start-up stall. The reasons for each decline
are under [Declined](#declined).

### Watch without signing in

Twitch (31.6.0 through 31.8.0) still ships its signed-out browsing mode. It sits behind the Eppo `loggedOutExperiment`,
which is unassigned by default. Three places decide between the main UI and `LoginActivity`: the
intent router, `ViewerLandingActivity.onCreate` and the settings screen. All three call the
experiment's one boolean getter: false while signed in, otherwise whether the device was given a
variant. The getter's class is found by its variant strings (`variant1` … `variant7`, `no_nudges`).
With the switch on, a signed-out device counts as in the experiment. The signed-in check runs first,
so signed-in use doesn't change.

Signed out, requests carry only Twitch's Client-ID and device ID, chat connects as an anonymous
`justinfan` reader, and following, chatting and other account actions open Twitch's own sign-in
prompts. Verified on the emulator:
- with the switch on, launch reaches `ViewerLandingActivity`, Home plays a live stream, a channel's
  native theatre plays with its chat, and Browse works;
- with it off, launch returns to `LoginActivity`.

This mode also makes signed-out playback and chat testable on the emulator.

### Fix notifications

Every Morphe-patched APK is re-signed. Firebase Installations checks `X-Android-Package` and
`X-Android-Cert` against Twitch's API key restrictions, so the re-signed app gets
`403 Requests from this Android client application … are blocked`. Push registration then never
completes. Checked against the live endpoint:
- re-signed certificate: 403;
- original certificate with `tv.twitch.android.app`: 200;
- the clone's package name: 403 even with the original certificate.

The patch sets both header values right before the two `addRequestProperty` calls in the
Installations client. The client is found by its three header strings. It sends the original package
name and the original certificate's SHA-1 (`8C68C138…9463`, from the pinned certificate), the values
unpatched Twitch sends. The `fix_notifications` switch (Interface, on by default, after a restart) picks
the original or the app's own value through `TwitchNotifications.firebaseHeader`, using a register
proven dead at each call for the original.

Verified on the emulator: the clone's `PersistedInstallation` moved from `FisError: BAD CONFIG` to
status 3 (registered) with auth and refresh tokens, and an FCM token was stored. Delivering a
notification needs an account.

No client-side sign-in gate depends on the signature; see [Sign-in after re-signing](#sign-in-after-re-signing)
for the full trace, including the one report that carries the signature to Twitch's servers.

### Sign-in after re-signing

Other bundles ship a "Fix login" for "This app version/OS is not currently supported" after re-signing,
blaming a background Play Integrity report. Traced in 31.7.0's code, the question comes out like this.

**The Play Integrity report.** `yut` (found by its `play_integrity_setup_begin` analytics event) is started by
`obv` once the app's lifecycle reaches STARTED: `b()` waits two minutes, then runs only if the Eppo flag
`Android-Play-Integrity` (`qdg.i`, default off, assigned by Twitch's servers through the `tut` cached
experiment) is on. `a()` prepares Google's Standard Integrity API (`pvc.z`, `StandardIntegrityManager`
prepare), `d()` requests a token whose `requestHash` is a random attestation request ID (`pvc.r`), and `c()`
hands it to `s5s.v`, which POSTs `PassportPlayIntegrityAttestationRequest{request_id, token, client_id,
device_id, session_id}` to `https://passport.twitch.tv/api/v1/android/attestation` (`AccountService.attest`,
called from `x7`). The response is only reported to analytics (`passport_attest_response`), and every failure
is caught and logged (`play_integrity_*_failure`). The token is made and signed by Google Play services: it
carries the installed package's name, its signing certificate's SHA-256 and version code as Play computes them
(for a re-signed APK, the re-signer's certificate and `UNRECOGNIZED_VERSION`), so the app has no value in it to
replace. This report is the only place where a signature-derived value reaches Twitch, and it is tied to the
login only through the `device_id` the server sees on both.

**The login request.** The native login (`LoginFragment` → presenter `qko` → `AccountService.protectedLogin`,
`POST passport.twitch.tv/protected_login`) sends `ProtectedLoginRequestInfoModel`: username, password, Authy
and Twitch Guard codes, captcha proof, `undeleteUser`, `forceTwitchguard`, obscured e-mail and the constant
Client-ID. Nothing in it is derived from the signature. Its protection is Kasada: `ue1` registers
`passport.twitch.tv/protected_login` and `gql.twitch.tv/integrity` with the Kasada SDK (`x-kpsdk-v a-1.20.1`),
a Java and WebView client with no native library, whose `x-kpsdk-dv` value is an encrypted
`{SDK int, versionName}` (`tgs.f`). The `Client-Integrity` token comes from `gql.twitch.tv/integrity` behind the
same Kasada check. No code of the app or of these SDKs reads Twitch's own signing certificate: the only
readers are Firebase Installations (`X-Android-Cert`, which *Fix notifications* answers), the Amazon sign-in SDK
(Amazon's own sign-in), Chromium's `BuildInfo`, and Play Core and AndroidX checks of *other* packages (Play
Store, Play services, font providers).

**The message.** The string isn't in the app's resources or native code. Passport answers a refused
`protected_login` with an error code and text; the native enum `f7t` names the integrity ones
(`IntegrityInvalid` 5021, `IntegrityMissing` 5022, `AppOutdated` 5023, `AppUnsupported` 5024, `IntegrityFailed`
5025, `IntegrityUnexpected` 5026). The login presenter has cases for none of them, so it shows the server's
`error` text as it is. Twitch's bundled web login form (`assets/public/assets`, `AuthFormLoginError` and
`AuthFormSignupError`) maps 5021, 5022, 5025 and 5026 to "This app version/OS is not currently supported." in
the app and "Your browser is not currently supported." in a browser. The message is therefore the server's
verdict on the login's integrity check (Kasada), and possibly on the attestation the same device sent earlier;
nothing on the device produces it.

**Conclusion.** The approach of *Fix notifications* (sending the original package name and certificate
digest) has nothing to act on: no Twitch request carries a package name or certificate digest the app computes,
and the one signature-derived value is inside Google's signed token. The remaining client-side lever is the
one other bundles use, not sending the attestation at all (the report is optional for the app: it runs only
under a server flag and its failures are ignored). Whether Twitch's server refuses logins because of that
report, or because of Kasada's own verdict, can only be told with an account on a device where the flag is on,
so Lurk doesn't ship that change on speculation. If a user reports the error, the place to stop the report is
`yut.a` (the method logging `play_integrity_setup_begin`).

### Default startup tab

The bottom bar is Home, Browse, Create, Activity and Profile. Following is not a tab. A plain launch
reaches the intent router (the method writing `destinationOrdinal`, with `intent_router`) with the
`Default` destination. The patch replaces only `Default`, with `Browse`, `Following` or
`NotificationCenter` looked up by name in the same enum. Links keep their destination.

Changing the bar's own default tab is not an option: the navigation host requires Home as the start
destination (`Must use NavGraphFragment resolver for start destination`). Verified on the emulator:
Browse opens at launch.

Signed in, Home is React Native (the discovery feed, with Following, Live and Clips tabs), and Twitch routes
the Following destination into that feed on its default tab, Live
([issue #51](https://github.com/jordanwoodson/lurk-morphe-patches/issues/51)). The feed's tab is one of its
initial props (`subfeedTab`, set in `DiscoveryFeedRNInitialPropsBuilder.build`, whose class and method names
Twitch keeps), so the patch also hooks that method's start: for the first feed a plain launch builds, with
Following chosen, `TwitchInterface.feedTab` turns a missing or `live` tab into `following`; deep links, later
feeds and any other tab Twitch asked for pass through (`tests/twitch/verify_interface.py`). Verified on a
phone, signed in: the feed opens on its Following tab.

Tablets, and phones with Tablet layout on, get the native Home feed instead (`DiscoveryFeedHomeFragment`), so
that hook never runs there and Home opened on Live
([issue #66](https://github.com/jordanwoodson/lurk-morphe-patches/issues/66)). The native feed's navigation
destination (the class whose `toString` starts `DiscoveryFeedHome(location=`) is created with the page to open
on, always the Live page for a plain launch. The patch hooks its constructor: for the first one created, not
from a deep link or a notification, with Following chosen, `TwitchInterface.homePage` swaps the Live page for
`DiscoveryFeedPage.FollowingPage`. Verified on a phone, signed in, with Tablet layout on: Home opens on
Following.

### Trackers in Disable analytics

31.8.0, like 31.6.0 and 31.7.0, has no Bugsnag, Facebook SDK, SafetyNet or Amazon APS. Disable analytics now also:
- turns Nielsen's server-to-server ping into a no-op. That is the method calling
  `NielsenS2SService.firePing`, a GET to `imrworldwide.com` with the advertising ID;
- skips `UserLeap.configure(Context, String)`, so Sprig surveys and tracking never get an
  environment. Every public `Sprig` method has zero spare registers, so the facade can't be guarded
  directly.

*Keep watch time* (`disable_analytics_watch_time`, under Disable analytics, on by default) lets the player's
`minute-watched` Spade event through and nothing else, the same way the Auto-claim switches do (see *Auto-claim
channel points*). Twitch credits channel points, watch streaks and time-based Drops only from that event, so
with Disable analytics on by default and both Auto-claim switches off by default, a default build earned no
points and lost watch streaks (issue 98). It is read per event, so it needs no restart. Turned off, Disable
analytics blocks `minute-watched` too unless an Auto-claim switch is on.

The in-app web pages (portals, see [In-app web pages](#in-app-web-pages-fix-web-page-errors)) run Twitch's web
client, with trackers of their own. While Disable analytics is on, both portal WebViewClients'
`shouldInterceptRequest` starts with `TwitchPortals.trackerResponse(request)`, which answers requests to these
hosts and their subdomains with an empty 204 (CORS headers that let `fetch()` and its preflight through), so
they never leave the device:
- `sentry.io`: every portal's Sentry client (`o278969.ingest.us.sentry.io`, the Android DSN) for error reports and
  a sampled share of traces (`sentry_tracing_threshold`, 0.01 in the bundled settings);
- `sprig.com`: Sprig, which every portal loads once its first page is up, in the countries of the
  `c3p_sprig_countries` setting (US and Canada by default) while Twitch's `sprig-sdk-load` experiment is on
  (`api.sprig.com`, and `cdn.sprig.com` for its session-replay recorder);
- `scorecardresearch.com` and `imrworldwide.com`: the comScore and Nielsen pixels of the mod view's player.

What the portals don't do: their Spade events don't go to `spade.twitch.tv` but to `gql.twitch.tv/gql` as a
`sendSpadeEvents` GraphQL mutation (`graphqlSpadeEndpoint` is `graphqlEndpoint`), with the same headers as the
page's other GraphQL requests, and `shouldInterceptRequest` gets no request body to tell them apart, so they still
go. `spade_url`, `beacon_url` (`beacon.twitch.tv`) and the `amazon_ads_url*` values (`s.amazon-adsystem.com`,
`aax-eu.amazon-adsystem.com`) are in the settings bundled into `portals.html`, but no portal code sends to them
(`spade_url` only filters the page's network benchmarks). Branch's web SDK waits for an opt-in no portal gives.
Kasada (`k.twitchcdn.net`, with its `cloudflare.com/cdn-cgi/trace` lookup) protects sign-in and sign-up and is left
alone. On the emulator, signed out, with a temporary log of every request in the hook, Sign up, the login portal
and Web Content Licenses requested only `m.twitch.tv`, `assets.twitch.tv`, `gql.twitch.tv`,
`static-cdn.jtvnw.net`, `k.twitchcdn.net` and `cloudflare.com` in the 15 to 40 seconds watched. Requests from the
Sign up page to each tracker host, made over the WebView's DevTools socket, got the 204 (a JSON POST to Sentry's
envelope endpoint passed its preflight), and with Debug logging on Lurk logged `analytics: answered a web page's
request to <host> locally`; with Disable analytics off the hook wasn't consulted and the request went out.

A blanket "disable Google Play services" switch is deliberately not offered. It would break push,
Google and FIDO sign-in, Cast and billing.

### Don't save searches

Twitch keeps the last ten searches as a JSON array under `recentSearches` in its preferences, read once into
an in-memory list when search is first used; the list's class puts each new search on top and writes the
array back. The patch (same name, key and default as Kick's and Rumble's) makes the read return an empty
list and the put-on-top method return at once while `no_search_history` is on, so nothing shows under the
search box and nothing new is kept; the saved array itself is left alone and shows again once the switch is
off and Twitch restarted. The two methods are found by the `recentSearches` string: the reader returns an
`ArrayList`, the writer builds a `JSONArray` from a collection, and the put-on-top method is the one
`(String)` method of the writer's class that calls `add(int, Object)`.

Checked on the emulator, signed out: with the switch off a search ("poker") shows under RECENT and is in
`twitch_user_prefs.xml`; with it on, after a restart, RECENT is gone, a new search ("chess") isn't written,
and "poker" is still in the file.

### Block update prompts

Twitch reads a remote `forced_updates_setting` JSON into `ForcedUpdateResponseModel` (`min_app_ver`,
`specific_app_ver_to_update_arr`, `disallowed_ver_arr`; the class and its methods keep their names). In
31.8.0 the only live use is Google Play's in-app update prompt ("New Update Ready to Install"), which asks
`isVersionCodeAllowed` about the version Play offers before it starts; `shouldPromptForUpgrade` has no
caller, and the "App Update Required" dialog is only reachable from Twitch's debug menu. With
`block_update_prompts` on (same name, key and default as Kick's and Rumble's, and kept while Lurk is
paused) both return false. A re-signed install isn't Play's, so Play has no update to offer it and the
switch matters for mount installs and for whenever Twitch wires the forced screen back in.

Not seen working: there is no way to make Play offer an update on the emulator. Checked only that the patch
applies and the app starts.

### Show exact counts

Native screens shorten every count through `NumberFormatUtil`'s `(long, boolean)` method (a
`CompactDecimalFormat`; the class keeps its name, and the method is found by its hand-written German format
`%.1f Tsd.`). With `exact_counts` on (same name, key and default as Kick's and Rumble's) the method returns
`TwitchInterface.exactCount`, the count grouped the device locale's way. The signed-in Home feed is React
Native and formats its own counts, so it keeps the short form.

Checked on the emulator, signed out: the Home feed's viewer count reads "29,281" with the switch on and
"24.2K" with it off.

### Background audio and Show video stats

Twitch already has "Continue Playing Audio in the Background" (Always, Headphones/Speaker, Never),
with its own audio-only switch, `TwitchPlaybackService` foreground notification and media session.
Its default is Never. Every theatre reads the setting through one getter, and the patch rewrites that
getter's `"never"` fallback. A saved choice still wins. Verified on the emulator: leaving a live
stream with Home keeps the media session `PLAYING`, with an active media `AudioTrack` and Twitch's
transport notification.

The native player's stats panel (latency, bitrate, buffer, dropped frames, codecs, node, cluster)
is gated by one getter: staff account plus a debug preference. The getter is found by
`showVideoDebugPanel` and a `SharedPreferences.getBoolean` call, and the switch returns true from it.
Verified on the emulator: an (i) button appears in the overlay and opens the panel. Twitch's staff
debug menu is not exposed. Faking staff status would change experiment targeting and expose
network-altering tools.

The panel also shows a live stream's *Uptime*. Twitch's master playlist carries `#EXT-X-TWITCH-INFO` with
the session's `SERVING-ID` and `STREAM-TIME`, the stream's age in seconds when usher served it. Twitch's
parser (the static `(String)` method reading `#EXT-X-TWITCH-INFO:`, `STREAM-TIME` and `SERVING-ID`) shows the
serving ID in the panel and drops the stream time. A hook at the parser's start hands the playlist to
`TwitchStats.masterPlaylist`, which keeps the start time on the `elapsedRealtime` clock per serving ID (16 at
most). The panel's rows are built in one lambda that turns each state entry into a label/value row
(`getLabel()`, then the row's `(String, String)` constructor, collected with `ArrayList.add`); right before
Twitch iterates that list into list items, `TwitchStats.statsRows` finds the row labelled "Serving ID" and
appends "Uptime" as `H:MM:SS`, made with Twitch's row constructor through a bridge stub. The panel rebuilds
its rows on every stats update, so the value counts up. VODs and clips have no stream time and get no row.
No request is added. Verified on the emulator on a live channel: the panel's Uptime read 4:23:37, five
seconds after the overlay's own counter read 4:23:32.

### Use native player

Live channels open in the React Native "Ultralight" theatre only when
`RNTheatreRouteDecisionKt.rnTheatreRouteDecision` returns `Route`. That needs the Eppo flag
`android-ultralight`. Twitch evaluates it, like its other per-account experiments, only for a signed-in
account; signed out it reads its default, off. Twitch's flag configuration (October 2026) gives it to
nearly every signed-in account on 31.5.2 or newer, so for them Home is React Native. A channel opened
there still goes through the route decision (`openChannel` → `routeChannelOpen`). Most Lurk playback, chat and
ad patches hook the native theatre. The method has no spare registers, so while the switch is on its
`isLiveChannel` parameter goes through `TwitchPlayback.routeLiveToReactNative` and reads false.
Twitch answers `RefuseNotLiveChannel`. Its two callers (`TwitchRNTheatreLauncher`,
`TwitchRNHostNavigationModule.routeChannelOpen`) treat every refusal the same way and open the native
theatre. VODs and clips are always native.

Signed out, Ultralight can be switched on for a test with Twitch's staff override: `user_type` set to
`staff` and `ultralight_enabled_override` to true in `twitch_user_prefs.xml`. Home is then React Native
but its feed asks you to log in; channels still open in the native theatre while the switch is on, though
Twitch's Ultralight splash can stay drawn over it.

The two theatres show a channel's Drops differently. React Native keeps a standing Drops card at the top of chat
and has "Drops & More" in its chat settings; the native theatre shows its "Twitch Drops" banner for one minute.
*Keep Drops banner* keeps that banner up (issue 68, see [Chat](#chat)).

The two theatres also decide differently whether a channel's follower emotes are locked
([issue #80](https://github.com/jordanwoodson/lurk-morphe-patches/issues/80): locked for a follower in the native
picker, usable with the switch off). Read from the code, not reproduced: a signed-in test on 32.1.0 showed them
unlocked in the native picker.

- React Native asks for the follow itself: `ChatChannelLockedEmotes` reads `user.self.follower.followedAt` next to
  the channel's `localEmoteSets`, and `followerEmotesLocked` locks the follower emotes only when there is no
  `follower` (and never on your own channel). An emote that the viewer's `availableEmoteSets` doesn't list is still
  shown unlocked while they follow.
- The native picker (`EmotePickerPresenter`) never asks whether the viewer follows. It lists the channel's follower
  emotes (`FollowerEmotesForChannel`: the first of the channel's `localEmoteSets` whose emotes are all of type
  `FOLLOWER`) with the heart lock, adds the emotes of the viewer's own sets that the channel owns as unlocked, and
  keeps the unlocked copy of an emote that is in both. So a follower emote is unlocked only when the viewer's sets
  contain it. Those sets are one list per theatre: `AvailableEmoteSets` for the open channel
  (`user.channel.self.availableEmoteSets`), fetched when chat attaches and again when the picker's presenter becomes
  active or the follow or subscription changes. When that answer has no `self` or no list it counts as empty, and a
  picker opened on an empty list fills it from `UserEmotes` (`currentUser.emoteSets`) instead, which is also what a
  picker without a channel uses; a per-channel request that fails ends the refreshes for that theatre, since its
  stream has no fallback for an error (the `UserEmotes` one answers an error with an empty list). Whenever the list in
  use doesn't hold the channel's follower set, the emotes show the heart and the Follow prompt, whatever the follow
  state.

No Lurk patch is in that path: the switch only chooses the theatre, and the picker hooks (*Emotes in the picker*,
*Favorite emotes*) add sections and leave Twitch's sets as they are while their switches are off. Why the list lacks
the set on the reporter's account (Twitch not listing it for them, or the per-channel request failing) can't be told
without that account. Making the native picker follow React Native's rule would need the channel's follow state inside
the presenter's section builder, which Twitch only has as requests and events (its follows manager caches game
follows, not channels), and a signed-in account to test with; it isn't done.

### Fix stuck start screen

On the emulator, stock Twitch stalled on its blank `LandingActivity` in about 1 of 4 cold starts: 2 of
8 stock runs, and the same rate with Lurk's patches. `LandingActivity` routes only when two RxJava
subjects have both emitted: Branch's app-open result and the install-referrer properties. When
Branch's session callback never fires, the activity stays up with an idle main thread until the app
is closed.

The patch makes the routing method (the one logging `parse_launcher_intent`) run once per activity.
`onCreate` schedules a 5-second fallback that calls it if the activity is still up and hasn't routed,
and a late Branch answer is then ignored. With the patch, 16 cold starts gave 0 stalls; the fallback
fired twice. The `fix_stuck_start` switch (Interface, on by default) turns both off: every route runs,
as unpatched, and no fallback is scheduled.

Implementing this exposed a patcher pitfall. A non-range `invoke-static { p0, v0 }` in a method whose
`p0` maps above v15 (here v30) is dropped from the output without an error or warning. The same
happens to every instruction with four-bit register fields (`iget`, `instance-of`, `move-object`,
`const/4`, `if-eq`): Morphe's inline smali compiler prints the rejection to stderr and leaves the line
out. Two checks guard against it:

- The Twitch patches insert smali through `twitch/shared/Smali.kt`, which compiles each snippet,
  counts the instructions that came out and fails the patch unless every instruction line compiled.
  Calls are built with `invokeStatic()` (plain form up to v15, `/range` above), and entry hooks that
  need a parameter in a four-bit form copy it into a local first (`lowParameters()`).
- `tests/twitch/expected-hooks.txt` lists every extension method the patches call from app code,
  grouped by the settings key of the patch that injects it. `bin/test-twitch` runs
  `tests/twitch/verify_hooks.py`, which keeps the groups of the patches the APK includes (read from
  its settings registry) and checks each call is in the patched dex.

### In-app web pages: Fix web page errors

Issue 102: on Twitch 32.1.0, the player's Clip button opened the Create Clip sheet, which closed a moment later
with "There was an error, please try again later". The reporter's log had `chromium: handshake failed; ...
net_error -202`: something on the phone (an HTTPS-filtering ad blocker, a VPN or a DNS block page) answered
some host with a certificate WebView doesn't trust.

Create Clip, Report, Sign up, passkeys, collaboration and several other screens are *portals*: a Capacitor
WebView on a page from `m.twitch.tv/wv/<page>` (`kau.a("clip_editor_portal", ..., "clip-creation", ...)`), run by
Twitch's web client. Its own assets are bundled in `assets/public/portals.html` for portals that may use local
assets (Sign up); Create Clip and Web Content Licenses load from the network (`m.twitch.tv` and
`assets.twitch.tv`). Two WebViewClients serve portals: Capacitor's, which `TwitchBridgeWebViewClientPlugin.load`
creates for a `PortalFragment` (`le50` in 32.1.0), and the one of Twitch's own `TwitchPortalView` (`me50`, which
logs `onReceivedSslError(view=`). Both forward *every* certificate error to the portal: `onReceivedSslError`
calls `super` (which cancels) and then `ne50.c(view, error)`, with no check that the error is the page's own, unlike
their `onReceivedError` and `onReceivedHttpError`, which only forward main-frame errors. The portal records a
`portal_hosting_app_event` named `received_ssl_error` and moves to its error state, and each screen reacts to
that: `ClipEditorPortalFragment` shows `clip_creation_sheet_error` and dismisses itself (the collaboration
sheets show "Something went wrong"); Sign up and Web Content Licenses keep showing the page. So one blocked
request from any host the page loads closes Create Clip, unpatched Twitch included.

The patch hooks the start of both clients' `onReceivedSslError` with `TwitchPortals.sslError(view, handler,
error)`. When the error's URL (`SslError.getUrl()`) is on another host than the page's (`WebView.getUrl()` or
`getOriginalUrl()`, the one still loading), it calls `handler.cancel()` (never `proceed()`: the request stays
blocked) and returns null, and the hook returns before Twitch's code. Otherwise it returns the error and Twitch
handles it as before: an error on the page's own host (the page itself), one while the page's host isn't known
yet (no URL, `about:blank`), one without a URL, and every error while the switch is off. Capacitor's client has
no local registers there, so the hook can't return a boolean: the extension hands back the error, or null once
it has handled it, and the `SslError` parameter takes the answer. The `fix_web_pages` switch (Interface, on by
default: it restores expected behavior) turns it off. A blocked request still fails in the page; when that is
something the page can't work without (its scripts on `assets.twitch.tv`, or `gql.twitch.tv`), the page stays
open and shows its own error or stays empty instead of closing.

Disable analytics now covers the portals too (see [Trackers in Disable analytics](#trackers-in-disable-analytics)).

Checked on the emulator (`emulator-5580`, Android 16, WebView 133) on 2026-11-20, signed out, with WebView told
to resolve one host to 1.1.1.1 (`/data/local/tmp/webview-command-line`, read on debuggable images: `_
--host-resolver-rules="MAP <host> 1.1.1.1"`), which fails that host's TLS with a name mismatch (`net_error
-200`, primary error 2). A temporary debug hook on the native Spade dispatcher logged the portal events. With
`k.twitchcdn.net` (Kasada's script, which each of these portals loaded) mapped and the switch off, Web Content Licenses
(network page) and Sign up and the login portal (local assets) each recorded `received_ssl_error` right after
the handshake failure; with the switch on, Lurk logged `web page: ignored a certificate error (2) from
k.twitchcdn.net`, no `received_ssl_error` followed, and the Sign up form stayed usable (read over the WebView's
DevTools socket). With `m.twitch.tv` mapped, Web Content Licenses still recorded `received_ssl_error` and
stayed blank, with no Lurk line, as unpatched. Create Clip itself needs a signed-in account, which Twitch refuses
on the emulator; its reaction to `received_ssl_error` is from the code (`et7`). `tests/twitch/test_portals.py`
pins the decisions.

### Player: sleep timer, refresh, gestures and latency

The player patches hook IVS `CorePlayerImpl` (the SDK's names are kept) and Twitch's own control
paths. Calls into obfuscated Twitch methods go through empty extension stubs whose bodies the patch
fills in.

*Sleep timer* re-arms on every `play()`, and on `start()` of Twitch's ExoPlayer 2 player
(`tv.twitch.android.shared.player.core.b`, found by its "Error unregistering stream volume receiver" log
string), which *Force ExoPlayer* plays through without ever reaching IVS
([issue #70](https://github.com/jordanwoodson/lurk-morphe-patches/issues/70); checked on the emulator with
Force ExoPlayer on: the debug log shows `sleep timer: play on …core.b`, and the stream pauses when the time is up). It pauses through the Guest Star pause-all registry (native
and portal; the registry's constructor hands its player set to the extension, since 32.1.0 player presenters
add themselves to that set inline) and through `TwitchMediaSessionModule`/`FeedPlayerRegistry` (React Native), so background
audio can be resumed from its notification. The time can also be changed without leaving the stream
([issue #52](https://github.com/jordanwoodson/lurk-morphe-patches/issues/52)): the player's settings sheet
(the gear; `stream_settings_fragment`, whose view holder looks its rows up in its constructor, found by the
`background_audio_wrapper`, `background_audio_text` and `pip_wrapper` IDs) gets a *Sleep timer* row right
after Twitch's Background audio row. `TwitchStreamSettings.sleepTimerRow` builds it from the sibling row's
layout, padding, background and text style, so it looks like Twitch's own, and shows the current choice;
a tap opens the same chooser as Lurk settings (labels and values from the registry, through
`Settings.choiceLabels`/`choiceValues`). The pick is written with `Settings.setChoice`, which accepts only a
registered choice's own values, and `SleepTimer.settingChanged` re-arms from that moment for whatever is
playing, or cancels the pending pause for Off (`tests/shared/test_sleep_timer.py`, `change`). A change on the
Lurk settings screen does the same in all three apps: `Settings` calls `settingChanged` for every change of
the choice and for Reset to defaults. (It used to reach the timer only from this row, so on the settings
screen Off to 30 minutes mid-stream never paused, and 30, Off, 60 still paused at 30.) While Lurk is paused
the row isn't added. `tests/shared/test_settings.py` (`sleeptimer`) runs those cases through the real
`Settings` and `SleepTimer`.

*Refresh stream* calls the error screen's Retry, `N1(0, true)`. For live that fetches a new token and
playlist; a VOD keeps its position. It's triggered by a long press on the settings gear of the live
(`player_control_overlay`) and VOD/clip (`player_control_overlay_widget`) overlays, or a long press on
the middle of the video. The gear's long-click listener is replaced only while the switch is on when the
overlay is built, so a player opened with it off keeps Twitch's gear as is; turning it on applies to
players opened afterwards (`UiBoundaryProbe refresh-off`).

*Player gestures*:
- change the three VOD skip constants, and swap Twitch's "10"/"30" icons for arrow-only copies made
  at patch time;
- add brightness and volume swipes through `DraggableConstraintLayout`/`ConstraintTheatreContainerView`,
  landscape only, leaving the middle fifth for drag-to-minimize.

*Force landscape* (`force_landscape`, off by default) also takes the shared player-view hook. While the switch
is on, each player view gets one attach-state watcher: once the view is attached under
`video_presenter_container` (the theatre's content, live and video alike; Home's feed and its Clips tab are
elsewhere) in a portrait activity, it asks the activity for `SCREEN_ORIENTATION_SENSOR_LANDSCAPE`, the request
Twitch's rotate button makes, and keeps the earlier request. When the view leaves the window it puts that back
if landscape is still the activity's request. In practice Twitch resets the orientation itself when the
theatre closes, so the restore only matters when it doesn't. Twitch's rotate button still turns the theatre
to portrait. Verified on the emulator: a live channel and a VOD opened in landscape (display rotation 90, log
`orientation: landscape for a player (was 2)`), back returned to portrait Home, and a clip link opened in
Home's Clips feed without rotating. Re-expanding a minimized theatre doesn't rotate again.

*Normal latency* sets `setLiveLowLatencyEnabled(false)` before native loads and overrides the React
Native and portal calls. On the emulator, latency rose from about 2 s to 6–7 s.

*Latency badge* (`latency_badge`, off by default) puts a small pill with the live latency ("2.4 s") at the
top left of the native player in the theatre. It is added through the shared player-view hook
(`TwitchPlayerViews.attached`) to the presenter's player view, a `FrameLayout`, only while the switch is on,
and polls once a second while attached to a window. The latency is the presenter's own getter: the base
presenter method returning `long` that calls the IVS wrapper's latency method (found by its `MediaPlayer`
field read and `getLiveLatency()` call), reached through a bridge stub. The pill shows only when the view sits
under `theatre_root_container`, so Home's feed previews, VODs and clips get nothing (nor, as seen signed in on
a phone in 32.1.0, does the vertical theatre of a dual-format stream: no pill is added to its player view), and
only for a positive
latency or a negative one below -1 (-1 means no player, 0 a stream still loading). After switching between
live channels, IVS can keep reporting a negative latency (-28 to -96 s on the emulator in 32.1.0, also with
only this patch applied) until the stream reloads, and Twitch's own stats panel shows that as 0 (issue 77).
A tap's Retry restored a normal 1.9 s at once. Signed in on a phone, about 30 switches between live channels
gave a negative reading four times, and each tap tried brought it back to 1.4–1.6 s.

Until the stream reloads, the pill shows Twitch's own delay behind the broadcast instead (issue 99). Twitch
tags each segment with a timed ID3 `TXXX` frame whose `ld_lat_data` command carries `transc_r`, the
transcoder's wall clock time; as the cue plays, Twitch's parser (found by `ld_lat_data`, `stream_offset` and
`transc_r`) stores now minus `transc_r` in the event the IVS wrapper makes from the cue (the wrapper method found
by `ID3`, `TXXX`, `stream_loudness` and `cmd`). Right after that event's constructor, `TwitchLatency.id3` keeps
the delay per wrapper, read through a bridge stub, and the badge reads its presenter's wrapper (the field its
latency getter reads) through another. The pill uses a tag that played in the last 6 s only while IVS reports
below -1, and reads "? s" only until the first tag arrives. On the emulator, signed out, 8 switches between live
channels: IVS read 1.1–2.4 s and the tags 0.3–0.6 s less each time, and on the switch where IVS reported
-86,569 ms the pill read 0.7 s from the tags (before the change, 4 of 10 switches showed "? s"). Twitch's native player has no seek to live (only the React Native theatre has a DVR "jump to live"
pill), so a tap calls the presenter's Retry with `(0, true)`, the same call the error screen and *Refresh
stream* make: a new access token and playlist, which start at the live edge. Verified on the emulator on a
live channel: the pill read 2.3–2.7 s with low latency, a tap logged `jump to live from 2342 ms`, the stream
reloaded on a new serving ID, and Home's previews showed no pill. A stream far behind live wasn't reproduced
(the emulator's network throttle didn't raise IVS's latency), so recovery from a large delay is the reload's
usual behavior rather than something measured here.

Verified on the emulator, signed out, in the classic theatre. The React Native, portal and vertical
theatres are checked statically only. `UiBoundaryProbe gesture-hook` calls the patched
`DraggableConstraintLayout.onInterceptTouchEvent` on ART: its injected call claims a vertical edge
swipe with the switch on and leaves it to Twitch with the switch off. `overlay-destroy-view` does the
same for `VerticalTheatreFragment.onDestroyView`, whose injected call retires the view's chat feeder
before Twitch's own teardown. Both fail on an APK without the hooks.

### Fill screen

*Fill screen* (`fill_screen`, Playback, off by default; the patch is selected by default, like Kick's and
Rumble's of the same name) makes a landscape stream or video use the whole screen of a phone taller than 16:9,
the strip beside the camera cutout included, cropping the video's top and bottom instead of showing bars at its
sides.

Where the bars come from: from Android 11, Twitch's activities call AndroidX's `enableEdgeToEdge`, so the window
already reaches into the cutout area (`layoutInDisplayCutoutMode=always` in `dumpsys window`). But one insets
listener pads Twitch's full-screen containers, `fullscreen_layout` (where the theatre lives) among them, by the
WindowInsetsCompat types system bars, keyboard and display cutout (`0x28f`). In landscape the cutout's inset is
a strip at the short edge, and the theatre then fits a 16:9 video into what's left: on the emulator (1600x720
in landscape, a 136 px cutout inset) the theatre starts at x=136 and the video is 1280 wide at x=228, so the
cutout side shows 228 px of black and the other side 92 px.

One switch does both parts, as Kick's and Rumble's Fill screen is one switch: the issue asks for the zoom past
the cutout, and the cutout strip without the zoom would only move a letterboxed 16:9 video and leave bars on
both sides.

Three hooks, all through `TwitchFillScreen`:

- The insets listener, the `onApplyWindowInsets` lambda that pads by `0x28f` or, for other views, by its
  cutout-less sibling `0x20f` (found by both literals and its `View.setPadding` call). Its types go through
  `insetTypes`, which leaves the cutout out for the container of a player that qualifies. When a player starts
  or stops qualifying the extension asks for an insets pass, and Twitch's own listener sets the padding, so
  letting go gives Twitch's exact padding back.
- The native player view delegate's video sizing: the delegate is found by its constructor's
  `playback_view_container`, `error_frame` and `cc_tv` ids, and the method is its `(II)V` method that reads the
  display type enum (`AspectRatio`, `ForceCrop`, `MatchWidth`, which keeps its constant names) and fits the
  video container. The player's presenter calls it on every layout of the player view, so rotating, showing
  the chat or entering picture-in-picture checks again. Its start hands `measure` the player and the video's
  size.
- The React Native player's surface sizing, `PlaybackSurface.measureForContent` (the class keeps its name):
  its IVS resize mode goes through `surfaceResizeMode`.

A player qualifies in landscape, outside picture-in-picture, when its video is wider than tall and the player
covers at least 90% of the window apart from the cutout: not the player next to the chat (live's side chat,
a video's chat replay), not a minimized one. A native player must also sit under `video_presenter_container`,
the theatre's content (live, videos and clips; Home's feed previews are elsewhere).

For a native player that qualifies:

- Twitch fits its video container as usual, and the video surface inside it (a `TextureView`, or a
  `SurfaceView` for protected streams) is scaled until it covers the player: 1.25 for a 16:9 video on the
  emulator, the 1600x900 picture cropped to 1600x720. The player stops clipping its children so the container
  shows the scaled surface, and the player's parent still clips it at the player's edge. Twitch's own crop to
  fill (`ForceCrop`, its pinch to zoom) isn't used: Twitch takes the automatic picture-in-picture window's shape
  from the video container's visible bounds, and with `ForceCrop` those became 1600x720, so picture-in-picture
  opened at 20:9 with the video cropped. With the scale the container keeps its fitted size and
  picture-in-picture opens at 16:9 as before.
- Every view of the theatre beside the video (the control overlay, chat over the video, the stream's details,
  captions and ad overlays, Lurk's latency badge) that reaches into the cutout strip is padded by as much, so it
  stays where Twitch put it and only the video uses the strip. Views clear of the strip, such as a centered
  banner, are left alone. When the player stops qualifying, each view gets its own padding back unless Twitch
  changed it in the meantime.
- On Android 10, Twitch leaves the window's cutout mode at its default (it only goes edge to edge from Android
  11), so the extension sets `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES` while a player qualifies and puts the
  window's own mode back after.

The React Native player (Twitch's Ultralight theatre, used only while *Use native player* is off and Twitch's
server routes a channel there) gets `ZOOM`, the IVS mode React Native's own "cover" uses, instead of `FIT`, and
its container's cutout strip in the same way. React Native keeps its own controls clear of the cutout, and its
picture-in-picture window is a fixed 16:9.

With the switch off, `measure` returns at once and the other two hooks hand back Twitch's value. Twitch's pinch
to zoom still works; with Fill screen on, pinching in doesn't bring the bars back in landscape. The patch records
`twitch.fill_screen.display_type`, `view_delegate`, `video_size`, `container_insets` and `rn_surface_measure` as
locators.

Checked: `tests/twitch/verify_fill_screen.py` (part of `bin/test-host`) runs the production helper against a
view-tree double of the landscape theatre with a cutout: the switch off, the claim (container padding, scale,
views beside the video), the player next to the chat, portrait, picture-in-picture, vertical and ultrawide
videos, the cutout on the right, the player leaving the window, a padding Twitch changed meanwhile, Android 10's
window mode and the React Native resize mode; breaking any of the claim's parts makes it fail. On the emulator,
signed out with *Watch without signing in*, with Android's "tall" display cutout emulation (`cmd overlay`):

- live, landscape, chat over the video or hidden: the theatre spans 0 to 1600, the fitted container is 1280x720
  and its surface is scaled to 1600x900; the back button stays at x=136, the stream's details likewise; with the
  cutout on the right (rotation 270) the settings button stays clear of it;
- live with the side chat and a video with chat replay: the 136 px strip and the fitted video as without the
  patch; with the chat hidden, a video fills the screen like a live stream;
- portrait, leaving the theatre (it rotates and minimizes) and picture-in-picture (398x224, the whole video):
  as without the patch, and returning from picture-in-picture fills the screen again;
- the switch off: the same view bounds as an APK without the patch.

A punch hole was checked the same way (#44, a Pixel 5): Android's "hole" emulation, a corner punch hole whose
safe inset is 199 px, on a 1080x2340 display at 440 dpi (`wm size`, `wm density`). In landscape, live, with the
chat hidden or over the video, and the hole on the left (rotation 90) or the right (rotation 270):

- the switch off: the theatre leaves the hole's 199 px strip out, and the fitted 1920x1080 video sits off center,
  309 to 311 px of black on the hole's side and 110 to 112 px on the other;
- the switch on: the theatre spans 0 to 2340, the fitted container is centered (about 210 to 2130) and its surface is
  scaled by 1.22, so the picture covers the whole screen; the chat over the video, the Follow, Bits and channel
  points buttons and "Send chat" stay where they were, clear of the hole.

The React Native theatre was reached only with a test build that forced Twitch's route decision (not part of
the bundle). On the emulator's 914 dp wide landscape window it showed the chat or extensions beside the player,
which Fill screen left alone; after React Native's own wide-player toggle the player covered the window, and
Fill screen used the strip with `ZOOM` while React Native's controls stayed clear of the cutout. Not verified:
a phone's real cutout (punch holes and notches only on the emulator's overlays), Android 10, protected
(`SurfaceView`) streams, and signed-in playback.

### Display ads, stitched ads and the playlist proxy

*Block display ads* wraps the four lazy creators of Twitch's `AdEdgeApi` Retrofit service
(`https://edge.ads.twitch.tv/`) in a proxy. The proxy returns `Result.error(IOException)`, Retrofit's
own network-failure result, which every native ad caller already treats as "no ad". That covers
stream display (squeezeback, lower third), audio, multi-format, headliner and feed ads. In React
Native:
- requests to `edge.ads.twitch.tv` fail inside `NetworkingModule`;
- the RN VAST player reports Twitch's `noAd` error;
- two equal-length Hermes edits remove RN feed ad slots (`extractAdSlots`) and FeedAd cards
  (`isEdgeVisible`).

Brand surveys, which replace unfilled feed ads, are dropped. Sponsorship and paid-promotion labels
are untouched.

*Mute stitched ads* watches each player's EXT-X-DATERANGE cues: the native player's `h(JSONObject)`
handler and the RN playback session's `handleMetadata`. The session is the one class that implements
both `PlaybackCommands` and `PlayerListenerTarget` (`PlaybackSlot` in 31.8.0, `PlaybackSession` in
31.7.0); its display is the RN player view, which in 31.8.0 is the `PlaybackEdge` the slot is
attached to, until it is detached or released. The patch adds two public static helpers to the
session, because its display and player getter are private and `handleMetadata` has one free
register; with no view attached the hooks do nothing. A break is keyed by the IVS player, so a cue
after the slot moves to another view covers that view instead. From `twitch-stitched-ad` until `twitch-stream-source`
= `live`, it mutes the IVS player through `setMuted` and covers the video in black. Twitch itself mutes
with the volume, so the user's own mute is untouched. A break also ends on a new stream, a release, or
a timer set from the ad's duration (capped at 240 s). The ad still plays for its full length.

*Avoid stitched ads* (on by default) is based on measurements taken on 2026-10-15, signed out, with
the app's Client-ID:
- A commercial reaches every full-quality session that's open when it starts, whatever the player
  type or platform (mobile_player, popout, embed, site, frontpage; android, web, ios).
- Sessions opened during a commercial get join-in ads within seconds.
- Android `picture-by-picture` and `autoplay` sessions got none, but stop at 360p.
- Only two commercials were observed in about 2.5 hours, so this rests on a small sample.

No full-quality player type avoids breaks, so the patch doesn't change the player type. Instead it
hooks IVS's Java HTTP client (`OkHttpClient.execute` for the request URL, `ByteBufferConsumer.consume`
for the body), which every Twitch player uses. When a media playlist's next segments are ads:
- it serves the playlist of an anonymous picture-by-picture session instead, renumbered by program
  date-time and marked as a discontinuity, so the player doesn't reload;
- it checks the stream's own playlist on each refresh and switches back once that is live again,
  without the old ad cues;
- a break past 4 minutes, an unreadable playlist or a backup that stops answering ends the switch;
- without a backup, Mute stitched ads applies.

When a break ends that way rather than by the stream's own playlist coming back, the stream returns on
a new session: a new `play_session_id` with the account's token while that token has more than a
minute left, otherwise a token requested with the Client-ID only, as for the backup. In the second case
the rest of the playback runs on an anonymous session, not the account's. Its effect on subscriber ad
exemption, minutes watched and Drops is untested; the description says so.

Playlist reads and backup discovery share a six-second monotonic budget, including queued work,
headers and continually progressing bodies. Compressed and expanded bodies are limited to 1 MiB.
Three I/O workers and eight pending operations bound stalled providers; cancellation releases the
caller even if a provider ignores interruption. Workers check cancellation before further reads and
chained requests. An expired discovery retains the already-read ad playlist so the existing mute
fallback still applies. Delayed responses cannot restore a retired source or regress the media
sequence; when a newer source cannot be fetched, the last accepted window is reused. If that rendition
has no accepted window yet, the consumer reports an error without delivering a retired or manufactured
empty playlist. Native IVS probes found repeated synthetic empty windows cause rapid polling.
Provider I/O runs outside the short stream state monitor; source generations prevent late workers
from overwriting a newer transition, and request hooks stay usable while old I/O remains blocked.
`tests/twitch/test_async.py` verifies these paths with local delayed/trickling HTTP and controlled
IVS providers. A permanently blocked platform provider can retain one worker until it returns;
the worker count stays bounded and saturated callers fail promptly or use the existing body.

`bin/test-twitch-ad-backup` runs the hooked consumer on ART against live Twitch playlists. A test
build with a faked break went 1080p → 360p → 1080p without a reload. No real commercial was caught
in the app.

Switching *Avoid stitched ads* off stops new breaks, not the streams it already changed. A stream on
a picture-by-picture session, or renumbered after one, keeps being served until it ends: its own
playlist has the original sequence numbers, and serving it as is would move the player's media
sequence. A break in progress therefore returns to the stream the usual way when it's over. Streams it
never changed pass unchanged from the moment the switch is off. `TwitchAsyncProbe disabled` checks
both cases.

*Playlist proxy* is opt-in and does nothing until a proxy URL is set. It sends live usher requests
to the configured proxy. The URL comes from the `proxyUrl` option or, since
[issue #87](https://github.com/jordanwoodson/lurk-morphe-patches/issues/87), from its *Proxy URL* text setting
in Lurk settings, which starts as the option's and wins when it can be used: the same placeholder rules, and
`https://`, or `http://` only to the option's host, the one host the patch opens Twitch's HTTPS-only network
config for. An unusable typed URL is ignored (and logged), never half-applied. The hooks are always installed;
the switch starts on when the option has a URL, since setting one is the opt-in, and off otherwise. The
proxy sees which channel is watched and when. A `{channel}` template such as
`https://example.org/live/{channel}` substitutes the lowercase channel login from either live usher
path (`/api/channel/hls/<channel>.m3u8` or `/api/v2/channel/hls/<channel>.m3u8`), without forwarding
Twitch's signed query or fragment. This supports proxies that obtain their own playback token
([issue #57](https://github.com/jordanwoodson/lurk-morphe-patches/issues/57)). A template may contain
its own query, but cannot combine `{channel}` and `{url}`. `{channel}` is allowed only in the proxy
path or query, keeping the scheme and host fixed. Invalid channel paths pass through unchanged.
The other modes receive the signed playback token in the request URL: in the query when the proxy
takes usher's place, inside the encoded Twitch URL with `{url}`, so its access logs can keep it.
Whatever it returns is what the player plays, including segments of its own; the
description says so and to use only a proxy you trust. *Avoid stitched ads* reads
only `usher.ttvnw.net` master playlists, so a stream loaded through the proxy is never tracked: with
both patches on, the proxy alone decides what the playlists hold, and Mute stitched ads still acts on
any ad cues they keep. `TwitchAsyncProbe proxy` checks that a proxied master, in place of usher or with
the usher URL in its query, or using a channel-only path, isn't consumed.
`tests/twitch/test_playlist_proxy.py` checks both live path forms, lowercase conversion independent
of locale, token omission, invalid paths, disabled behavior, preservation of the existing modes and the typed
URL (without and over the option, `http://` hosts, and the URLs it refuses). A system-wide HTTP proxy like other
clients offer isn't possible here: the IVS player fetches playlists itself.

`bin/test-twitch-ads` runs these hooks on ART. Signed out, no display or stitched ads were served,
so real ad delivery is verified only through the probe and the emitted bytecode. The proxy was checked
end to end with a local test proxy.

### AMOLED black

*AMOLED black* (`amoled_black`, off by default, applies after a restart) blacks out the dark theme's greys on
screens drawn with Android views. A resource patch on the dark colors (`values-night` `background_body` =
`hinted_grey_1` #0e0e10, `background_base` #18181b, `background_alt`/`background_float` #1f1f23) can't be
switched off at runtime, and turning those colors into theme-attribute color lists would make every
`Resources.getColor` call without a theme return the fallback magenta, so the patch works at runtime instead.
A call at the start of `TwitchApplication.onCreate` registers activity callbacks; the switch is read at the
first activity and kept until the app restarts. In dark mode each Twitch activity gets a black window
background and navigation bar, and after each layout (a global-layout listener on the decor view, plus each
resume) every view background that is a `ColorDrawable` or a single-color `GradientDrawable` of the palette is
repainted: #0e0e10 and #18181b black, #1f1f23 #0b0b0d so cards stay apart. Lurk's own settings screen is left
alone. Compose screens draw their own backgrounds, and dialogs and bottom sheets are separate windows, so those
stay dark grey. Verified on the emulator with screenshots: Browse's background read #0e0e10 with the switch off
and #000000 with it on, and the theatre's player area, chat and leaderboard rows read #000000.

### Clip download

*Clip download* (`clip_download`, off by default) adds "Download clip" to the menu (⋮) of a clip in the clips
feed, where clip links and Home's Clips tab open. The menu is `DiscoveryFeedOverflowMenuFragment`, whose
`onCreateView` binds the sheet's view delegate to its presenter; right after that call,
`TwitchClips.overflowMenu(presenter, viewDelegate)` reads the presenter's `FragmentArguments` (feed item →
`getClipModel()` → slug, title, broadcaster; all unobfuscated model getters) and adds a row in the sheet's style
above Cancel. A tap closes the sheet and, on a background thread, asks gql.twitch.tv with the app's Client-ID
only for `clip(slug) { videoQualities { quality sourceURL } playbackAccessToken(params: {platform: "android",
playerType: "mobile_player"}) { signature value } }`. The clip CDN answers 401 without the signed token, so the
best quality's address gets `?sig=…&token=…` and goes to Android's `DownloadManager`, which saves it as
`Downloads/Twitch/<channel>-<title>-<slug>.mp4` with its own notification. Clips opened elsewhere (the theatre's
clip player, React Native) have no row. Verified on the emulator, signed out: the row appeared in a clip's menu,
and two clips downloaded as MP4s of 21.7 MB and 37.6 MB (`ftyp` header) into Downloads/Twitch.

### Interface: chat highlights, player buttons, Home and mature labels

Native Home is not React Native: RN Home and the Ultralight theatre run only with `android-ultralight`.
That includes the signed-out Home. *Hide Clips* therefore also filters the native Home tab provider at
its three users, keeping Clips when Home opens on a clip.

*Hide Clips*' child switch *Keep Clips on channel pages* (off by default, issue 93) leaves the channel page's Clips
tab: `TwitchInterface.clipTabs`, which filters the profile pager's tab list, hands back Twitch's list unchanged
while it is on. Home's clip tab and shelves stay hidden. Checked on a phone, signed in: with it on, a channel page
showed Home, About, Clips, Videos, Schedule, Chat while Home kept only Following and Live.

In RN Home's feeds, *Hide Clips* also hides clip shelves such as "Clips for you" on the Live tab (issue 89).
Every feed shelf is one `FeedShelfContainer`, which already renders nothing for a shelf without items, after all
of its hooks (`items.length === 0`, then `x == null`). The second check becomes a long jump to a stub that makes
the same check and also returns null when the shelf's first item is a `FeedClip`. A shelf can't simply return
early: the feed list recycles cells, and a shelf that skipped hooks once would throw when it later renders another
shelf. The stub fills the shelf title code, which only built the "Clips for you" fallback title for all-clip
shelves; with the switch on, a shelf's title is its own. Patched statically for 32.1.0 (`InterfaceHermesProbe`
checks no edit jumps into replaced bytes). Signed in on a phone, the test account wasn't offered a clip shelf in
either feed even with the switch off; with it on, both feeds loaded and scrolled with no React errors.

*Hide chat highlights* covers:
- the native highlight dispatch, by type ID (Hype Train, gift banners);
- the chat-notice mapper, by event and subscription kind;
- the private-callout dispatch (watch streaks);
- the leaderboard, pinned-cheer and celebration state constructors;
- in RN, early returns from the matching services, components and `LibraryTmiClient` handlers;
- with *Hide extensions* (off by default, issue 81), the extension icons above native chat and in its header: the
  icon row's view delegate (the method that inflates `extension_entry_point_single_icon` per extension) hands its
  `BaseViewDelegate` view and extension list to `TwitchHighlights.extensionIcons`, which hides the view and
  returns no extensions, so neither the icons nor the extensions button show. React Native chat opens extensions
  from its own sheet and keeps it. None of eight large live channels showed the test account extension icons, even
  with the switch off, so the hide is checked only through its hook. The chat header (`chat_header`: the chat's
  name, the leaderboard button, the extensions, then Follow/Subscribe/Gift A Sub in a `ComposeView`, over a
  divider) is a fixed-height row that Twitch keeps showing when the extensions were all it had: a follower with no
  subscription buttons (Twitch builds no buttons when Follow, Subscribe and Gift A Sub are all left out, as with
  *Hide subscription upsells*) saw an empty band between the player and chat (issue 101). After hiding the
  header's extensions, `extensionIcons` posts a check that runs after the header's render (which makes it visible
  last) and hides the header when no part of its `header_container` row is visible; the next render shows it
  and the check runs again. Signed out, the header always has Follow, so on the emulator the collapse was shown
  with a test build that also counted the buttons and spacer as empty: on a channel with an extension button in
  its header (Nix), the header went to zero height and chat started right under the player.

*Hide player buttons* filters the clip button state and live overlay options, every AndroidX
`MediaRouteButton` (Cast), and the VOD and vertical-theatre share buttons. Its *Hide chat mode pop-up* switch
(issue 85) skips the "Changed to Column Chat" snackbar with Next Mode after a landscape chat mode change: natively
the snackbar is still built and kept, but its show call, the method's last, is skipped (the `one_chat_next_mode`
string finds the method); in RN, `useChatModeCycle`'s callback ends `ref.current = addSnackbar(...)`, whose call
becomes undefined. Checked on the emulator, signed out, in the native theatre: with the switch off a mode change
showed "Changed to No Chat / Next Mode", with it on the mode changed with no pop-up. *Hide Home sections*
clears the `ShowStoriesShelf` argument and filters the Following page's section list. On the React Native Home
(phones, signed in) it returns null from three components: `FollowingContinueWatching`,
`FollowingOfflineChannels` ("Your Offline Channels" in Following,
[issue #73](https://github.com/jordanwoodson/lurk-morphe-patches/issues/73)) and `RecapsShelf` (the "From
channels you follow" shelf of past streams on the Live tab, switch *Hide recent streams*). The last two were
checked on a phone only as far as Home still rendering with the switches on: the test account can't follow
channels (Twitch asks for a phone number first), so neither section was there to hide. Its *Hide Live tab* switch
removes the Live tab itself ([Hide Live tab](#hide-live-tab)); its *Hide Stories* switch on the React Native Home is
described in [Hide Stories](#hide-stories). *Hide mature
content warning* makes the label-acknowledgement check return true without saving anything; age,
region, guardian and account gates still apply.

*Hide content label* (its own patch, switch off by default, issue 92) hides the "Intended for certain audiences"
label at the top of the native player on streams with content labels. The label is a view delegate whose render
(found by the `ccl_disclosure_label` and `ccl_disclosure_label_error` strings) draws the label's state:
`MatureContent(...)` shows it, `NotShowing` fades it out. Before the render, a `MatureContent` state goes to
`TwitchInterface.hideContentLabel`, which with the switch on hides the delegate's `BaseViewDelegate` view and skips
the render. The delegate class also draws unrelated views for other states, which pass through. It doesn't touch the
content warning (that's *Hide mature content warning*) or the labels in the vertical feeds. Checked on a phone,
signed in, on a GTA VI stream: the label shows with the switch off and doesn't with it on.

*Hide Bits tipping* now also filters `ConfigureMessageInput(isBitsPickerVisible=)`. The classic chat
input reads its Bits button and tray from that state, not from the toolbar states.

The chat header, the row between the player and the chat (`ChatHeaderPresenter`: the channel's extensions on
the left, buttons on the right), offers Follow, Subscribe, Gift A Sub, Get Bits or Upgrade. Twitch picks
them from `ButtonsEligibilityState`, keeps the first two (three with Upgrade), and adds a Bits icon when Bits are
for sale but Get Bits didn't fit. A signed-in viewer who follows and subscribes sees "Get Bits" and "Gift A
Sub" there (#45); signed out it offers only Follow, since Bits and subscriptions need an account. The
state's constructor now filters:

- `isBitsButtonEnabled` through `bitsVisible` (*Hide Bits tipping*): no Get Bits and no Bits icon;
- `canShowUpgradeButton` through `subscriptionUpsellVisible` and `subscriptionState` through
  `subscriptionButtons` (*Hide subscription upsells*). The state is an enum whose constants keep their names
  (the patch checks for them); with the switch on it becomes `SUBSCRIBED` for a subscriber and `DISABLED`
  otherwise, the two values that offer neither Subscribe nor Gift A Sub.

The remaining buttons move into the free places. With none left, Twitch hides the row and moves the extensions
into the leaderboard row. Follow stays: it isn't a purchase. The patches record
`twitch.match.chat_header_buttons_state`, its two `twitch.ui_flag.chat_header_buttons_state.*` fields and
`twitch.hide_subscription_upsells.chat_header_subscription_state`.

`bin/test-twitch-interface` builds the real state and runs Twitch's own mapper from it to the buttons on ART,
for every combination of the two switches: a follower who subscribes (the issue's row), a viewer who neither
follows nor subscribes, a subscriber who can upgrade, and a signed-out viewer; `--stock` checks that the original
APK gives Twitch's buttons for all of them. On the emulator, signed out, a throwaway build (not part of the
bundle) forced the state to a following subscriber with Bits for sale: with both switches off the row showed
"Get Bits" and "Gift A Sub" as in the issue, with *Hide Bits tipping* only "Gift A Sub", and with both
switches on the row was gone. Not verified: a real signed-in account.

The row under the stream title in the native theatre (Follow or Unfollow, the notifications bell, Gift a Sub and
Subscribe, issue 92) is a Compose row whose buttons one builder picks (the method that constructs
`Visible(buttons=, onNotificationSettingSelected=)`). It offers Subscribe from the subscription state's
`isSubscriptionEnabled()`, Gift a Sub from `isGiftingEnabled()` and Upgrade from a flag (the move-result before the
`UpgradeSubButton` read); *Hide subscription upsells* routes all three through `subscriptionUpsellVisible`.
`isSubscribed()` is kept, so a subscriber gets Twitch's subscription details button, which Twitch shows only when there
is no Upgrade button. The test account had the switch on and still saw the issue's row (heart, bell, gift, Subscribe)
before this; afterwards the row was the heart and the bell, and with the switch off all four came back.
`bin/test-twitch-interface` runs the real builder on ART for a follower, a new viewer and a subscriber who can
upgrade, with the switch on and off (and `--stock`). The patch records
`twitch.hide_subscription_upsells.stream_info_buttons`.

Another channel's page has the same kind of button beside Follow and notifications: Subscribe, Gift a Sub for a
subscriber, or Upgrade. The page shows it only while its state's `canSubscribe` is true
(`UserProfile(model=, canSubscribe=, ...)`), which *Hide subscription upsells* filters through
`subscriptionUpsellVisible` in the state's constructor (`twitch.ui_flag.channel_page_state.can_subscribe`); Follow then
takes the row. Checked on the phone: Follow alone with the switch on, where Subscribe had shown before.

"Try Ad-Free" (or "Go Ad-Free") on your own channel page comes from Twitch's Turbo offer state, `Visible(ingressType=)`,
which one method makes (`twitch.hide_subscription_upsells.turbo_offer`). With *Hide subscription upsells* on,
`TwitchInterface.turboIngress` swaps it, right after its constructor, for the hidden state the same method hands out
when there's no offer (the one static instance of that state family it reads, read through the
`turboIngressHidden` bridge); the other states join after the swap and skip it. The probe checks the swap on ART with
the switch on and off. The test account isn't offered Turbo, so the button itself wasn't seen on the phone.

`bin/test-twitch-highlights` runs the real classes on ART with each switch on and off. Following
sections, Hype Train and the RN paths are verified only statically.

### Hide Stories

*Hide Home sections*' *Hide Stories* switch (on by default, restart) hides the Stories button and shelf at the top of
Home. Natively it clears the `ShowStoriesShelf` argument. React Native Home (phones, signed in) has no Stories switch of
its own: `DiscoveryFeedContent` reads `recaps = useRecapsShelfEnabled()` and shows Stories while it is false
(`showStoriesShelf = !recaps`). Stock Twitch with its recaps shelf on is therefore the model: no shelf, and none of the
layout and scrolling that make room for one. `patches/.../twitch/home/HermesHomeStories.kt` changes three places in
`DiscoveryFeedContent`, all under `hide_home_stories`:

- `showStoriesShelf`: the `Not` negates the hook function instead of its result, so the value is false for the top
  chrome (`FeedTopChrome`'s `showStoriesShelf`) and for `useStoriesShelf` (`shelfPresent`), and the hook still runs.
  Hiding the shelf only in the chrome, as up to v1.17.1, left `useStoriesShelf` with a shelf, and a pull at the top of
  the feed revealed the empty shelf instead of refreshing
  ([issue #75](https://github.com/jordanwoodson/lurk-morphe-patches/issues/75)).
- The shelf offset, `recaps ? 0 : shelfHeight + TABS_BAR_MARGIN_TOP`. `FeedTopChrome` is translated by
  `shelfProgress` from `-offset` (shelf collapsed) to 0 (open), and the Following and Live pages from 0 to `offset`.
  `TABS_BAR_MARGIN_TOP` (28 dp) is the gap the chrome puts above its tabs only while `showStoriesShelf` is on.
  `useStoriesShelf` starts with the shelf open and the feed pinned, so the feed's first drag up collapses the shelf
  even when there is none (`shelfHeight` 0). With the offset still 28, that moved the tabs 28 dp up under the status
  bar, and without a shelf to reveal nothing moved them back until Home was rebuilt
  ([issue #95](https://github.com/jordanwoodson/lurk-morphe-patches/issues/95)). The branch's `JmpTrue end, recaps`
  is now `JmpFalse end, showStoriesShelf`: the same test with the switch off, offset 0 with it on.
- `FollowingTab`'s `feedPinOffsetRef`, `recaps ? undefined : feedPinOffsetRef`, changes the same way. With the ref,
  Following's scroll handler holds its list at the pin until a drag has collapsed the shelf, which is now invisible.

The other reads of `recaps` keep Twitch's value: the recap cards and `RecapsShelfHeader` belong to the recaps shelf
(*Hide recent streams*), and `useStoriesCreationAccess` still gets the account's ID. The patch checks that nothing
writes `showStoriesShelf`'s register between the `Not` and the two branches.

`bin/test-twitch-interface-hermes` runs `tests/twitch/HomeStoriesProbe.kt`, which runs the edited bytecode of the
three places in the stock bundle for both switch positions and both values of the recaps flag: with the switch off
every value is Twitch's, with it on `showStoriesShelf` is false, the offset 0 and Following has no pin, whatever the
flag says.

Checked on 2026-11-20 on the emulator with the issue reporter's Lurk switches, in a throwaway build (not part of the
bundle) that shows React Native Home signed out. In 32.1.0 a phone gets it only with an account, so the build
returned true from the Ultralight availability check (the method with the `isEnabled()Z` string), hid the second
splash, which waits for a signed-in feed, and read `useAuth().isLoggedIn` as true in `DiscoveryFeedContent`. The feed
and its gestures then render, though its requests fail and the pages show their error states. Before the fix, one drag
up on Following moved the tabs under the status bar, cut in half as in the issue's screenshot, and they stayed there
after scrolling back up and on the Live tab; the pages also started 28 dp lower. With the fix the tabs didn't move.
With *Hide Stories* off, before and after the fix, the tabs sat under the (empty) Stories shelf, rose to just below
the status bar when it collapsed and came back down when a pull revealed it. Not checked: a signed-in feed with items,
and pull to refresh, which the error states don't offer.

### Hide Live tab

*Hide Home sections*' *Hide Live tab* switch (off by default, restart; the rest of
[issue #73](https://github.com/jordanwoodson/lurk-morphe-patches/issues/73)) removes the Live tab from the signed-in
phone Home, which is React Native, so Home is Following and Clips, or Following only with *Hide Clips* on, and opens
on Following. Native Home (tablets, Tablet layout, signed out) keeps its tabs.

RN Home's tabs are positions, Following 0, Live 1 and Clips 2, and everything about them is index-based: the tab row
(`useFeedTabs`), the pager's pages (`DiscoveryFeedContent`'s children array, given to `HomeTabsPager`),
`FEED_TAB_INDEX = {following: 0, live: 1, clips: 2}` and `TABS`, and the feed's comparisons with a tab's index.
*Hide Clips* drops the last position; dropping the middle one moves Clips to 1. Two ways were weighed:

- Edits that apply only for a combination of switches (`hide_clips` and not `hide_home_live`, and so on), which may
  overlap when they exclude each other. That needs a new manifest condition, overlap rules in `HermesBundle`, a
  combination-aware `TwitchBundle` and every verifier that reads edit keys to change, and the Hide Clips edits
  rewritten per combination.
- Edits that compose: each of Hide Live tab's structural edits removes entry 1 from whatever Hide Clips left, on bytes
  Hide Clips doesn't touch. This is what ships. Each edit still has one key, the manifest, the runtime loader and the
  verifiers are unchanged, and `requireSafeEdit`'s pairwise checks cover the two switches like any others.

Hiding Live without renumbering (keeping three pages and only hiding the label) was not possible: the pager is
index-based and swipeable, so a swipe or a programmatic jump would land on the unlabeled Live page.

What changes with the switch on (`patches/.../twitch/home/HermesHomeTabs.kt`):

- `FEED_TAB_INDEX`: the object literal's shape operand becomes the bundle's existing `{following, clips}` shape,
  which reads the first two values: `{following: 0, clips: 1}`, and `TABS` (its keys) `[following, clips]`. Hide Clips'
  edit after it then deletes `clips`. `HermesBundle` reads the object shape table and literal buffers to find and check
  the shapes and values.
- The tab row: the Live tab's block (its label and memo entries) becomes a jump past it, and the array's first two
  definitions jump to a stub in its bytes: following at 0, clips at 1, then `length -= 1` (3 to 2, or Hide Clips' 2 to
  1), and on past the third definition, which Hide Clips owns. Hide Clips' 16-byte edit of that array is now two (the
  length and the third definition), with the same bytes.
- The pager: the Live page's code becomes a stub that sets the two values the Clips page reads from it (`r103`, `r105`),
  shortens the children array by one and jumps to the Clips page, whose first instruction is Hide Clips' jump to the
  pager's props (that edit is now those 5 bytes instead of 9, with the same effect). The Clips page is defined at 1.
- Index comparisons: Clips' index 2 becomes 1 in the page's active and mounted flags, the pager's mount callback, the
  feed list's scroll, snap and scroll-end handlers, `useStoriesShelf` and `useFeedData` (which picks the Clips feed);
  Live's comparisons (its active flag and free scroll) become false.
- Initial tab: `TABS.findIndex(initialTab ?? "live")` finds no Live, and `Math.max(0, -1)` opens Following. A plain
  launch passes `initialTab: "live"`; the loading placeholder (`FeedCoverPlaceholder`) marks Following. A requested
  `live` tab (`TABS.indexOf`) is ignored.
- Following's empty states lose their buttons to the Live tab ("Explore Live", and "Let's Go!" for an account that
  follows no one), and the callback behind them (`onNavigateToLive`, `setActiveIndex(1)`) selects Following.

The added code reads and writes `length` by value (`GetByVal`, `PutByValLoose`). A first build used `GetByIdShort` and
`PutByIdLoose` with cache index 255, taken to mean "no caching", and crashed the JS thread (SIGSEGV in
`libhermesvm.so`) on the phone with Live hidden and Clips shown. In Hermes' `CodeBlock.cpp`, 255 is the shared overflow
entry of functions whose cache has 256 entries, and the interpreter reads the entry at any index before checking for a
hit, so in a small function it reads past the cache. Hide Clips' native clip callback (`openClip`, a function with two
read cache entries) still reads with index 255.

`bin/test-twitch-interface-hermes` runs `tests/twitch/HomeLiveTabProbe.kt`, which interprets the edited code of the
stock bundle for all four combinations of Hide Clips and Hide Live tab: `FEED_TAB_INDEX` and `TABS`, the tab row (twice,
the second from its memo cache), the pager's children, the initial tab for `following`, `live`, `clips` and none, the
active, free-scroll, mount and scroll-handler comparisons, `useFeedData`'s feed, `useHeldSubfeeds`' chips (preloaded
ones too), the Live realign effect, Following's two Live buttons and `onNavigateToLive`, and the placeholder's tab, and
checks that tab row, pages and indexes name the same tabs. Registers the Live page's code used to set start unset, so
a value the stub doesn't provide fails the run, and the replacements may not use a property cache. The probe finds
every site through the patch's finders (the 32.2.0 notes under [Objective and current state](#objective-and-current-state) say what it runs from a function's entry), and
fails if leaving out any one edit goes unnoticed. `verify_interface_hermes_structure.py` decodes the edited
functions with the switch alone and with all on.

Checked on 2026-11-19 on the development phone, signed in with the test account (which follows no one), in a build
with every Twitch patch, for each combination:

- Both off: Following, Live and Clips; Home opens on Live; "Let's Go!" in Following opens Live.
- Hide Clips only (the defaults): Following and Live, as before.
- Hide Live tab only: Following and Clips; Home opens on Following, without "Let's Go!". Tapping and swiping move
  between the two (a swipe past Clips stays there), the Clips feed loads, plays a clip and scrolls to the next, pull
  to refresh reloads it, and a stream opened from it returns to Clips.
- Both on: Home is Following only and opens on it; swipes stay on Following, pull to refresh works, and a stream
  opened by link returns to it. Twitch has no audio player running there, so the Live feed doesn't play hidden.

In each, Back from a stream returned to the same Home tab, and the log had no React errors or crashes (with Live
and Clips both shown, Twitch logged its own `Failed to report feed interactions` warnings). Not checked: the "Explore
Live" button, which only an account whose followed channels are all offline sees.

### Chat

*Anonymous chat* (off by default, restart) logs the native IRC socket in as a `justinfan` guest with
`PASS listen`, while the rest of the app stays signed in. The credential fields are found through the
`UserCredentials(nickname=, oauthToken=)` toString. React Native's `chatAuthOptions` returns its guest
login. The input shows Twitch's log-in restriction relabelled "read only", and the `SendChatMessage`
mutation returns Twitch's own failure result, so nothing posts under the account.

*Show deleted messages* keeps the text of deleted or timed-out messages, struck through. It covers
native lines already shown and messages that arrive deleted. React Native retention is limited to
verified received, ordinary chat bodies, including lines still waiting in the original chat-delay queue.
It preserves deleted flags and timing, suppresses content actions on newly retained rows, and leaves
hidden, unpublished, masked, AutoMod and low-trust content protected. Missing or invalid runtime helpers
use the original delayed-drop predicate. The setting requires restart. *Ignore chat clears* treats a `CLEARCHAT`
without a target user as a no-op, in native and React Native chat; timeouts and bans still apply.

*Chat timestamps* turns on Twitch's own history timestamp for live channel chat, not whispers, with a
24/12-hour choice. The choice replaces the `H:mm` pattern of the one formatter that also draws chat
history's timestamps, so it is read only while the switch is on; with it off, history keeps Twitch's
clock (`ChatArtProbe` checks both).

*Auto-claim channel points* (off by default, needs an account) calls the bonus chest's own claim action
once per claim ID, from the points button presenter's subscriber to the points store. The action takes
`(claim ID, ChatModeMetadata)`; the chest's two tap handlers read the chat mode from the chat UI's
state, which the presenter can't reach, so the patch passes null. That is safe in 31.7.0, checked
statically: the three implementations of the action null-check only the claim ID (R8's `getClass`
form of Kotlin's parameter check) and hand the chat mode to the claim's success callback, which reads it
behind `chatModeMetadata != null` for the `chatroom_type` field of the
`channel_points_client_bonus_points_claim` analytics event (blocked by Disable analytics). The patch
fails on a version where any implementation dereferences the chat mode before overwriting its register
(`neverDereferenced`, every path). Without an account, the claim was exercised on ART only with a
stand-in for the action, so the request itself is unverified.

Twitch offers points and the chest only for watch time it is told about: the player's `minute-watched`
Spade event, which *Disable analytics* (on by default) blocked with every other event until *Keep watch time*. Signed in on a phone
with Twitch 32.1.0, 18 minutes with Disable analytics on brought neither the +10 watch points nor a chest;
with it off, +10 came after about 5 minutes and the chest was claimed by itself (`chat: claiming a channel
points bonus`, 320 to 380 points). So while this switch is on, Disable analytics lets `minute-watched`
through (issue 69): `TwitchPrivacy.keepSpadeEvent` lets the dispatcher continue for that one event name,
and `keepSpadeBatch` strips every other event out of the batch upload that `minute-watched` flushes at once
(`clips_minute_watched` and everything else stay blocked). With that build, signed in on the phone with Disable
analytics on, one `minute-watched` went out each minute, the balance went from 0 to 10 after about 9 minutes, and
the chest was claimed by itself about 15 minutes in.

`bin/test-twitch-chat <apk>` runs the real classes with each switch on and off. Signed-in IRC login
and bonus claims are verified only through bytecode and the probe.

*Auto-claim Drops* (`drops_auto_claim`, off by default, needs an account) has the same shape: it presses the
Claim button of Twitch's drops notification for you. The notification presenter of a channel (found by its
`translateChannelAvailableDropsResponse`/`translateAvailableDrops` lambda names) shows the first drop
presentation (`DropPresentation(change=…)`) of its list in one case of a merged Function1: it makes the view
state from the presentation and pushes it with `RxPresenter`'s state call. Right after that push,
`TwitchDrops.presented(presenter, presentation)` runs. When the presentation's drop is a `Claimable(…)` whose
instance ID it hasn't claimed in this process, it makes the presenter's own view-event handler (the
`(presenter, case)` lambda its view binding subscribes to the view's `EventDispatcher` with; since 32.1.0 R8
merges the presenter with others, so it is the one of those lambdas that tests for the Claim event) and hands it the
Claim button's event, `Claim(claimingState=<the drop>, secondsPassedUntilClaim=0)`, through bridge stubs. That
is the handler a tap reaches: it marks the drop as claiming, sends Twitch's `ClaimDropRewardsMutation` with the
drop instance ID through the account's GraphQL client, and reports its "claim" analytics event (blocked by
Disable analytics). Drops earned while no notification is up (another channel, another device) stay in the
inventory; a failed claim isn't retried until the next start. Time-based Drops progress from the same
`minute-watched` event as channel points, which *Disable analytics* blocks, so while this switch is on that one
event goes out too (see *Auto-claim channel points*).

`bin/test-twitch-drops <apk>` (`DropsArtProbe`) runs the injection point with real `Claimable` and
`DropPresentation` objects and the real presenter, repository and claim service, with the GraphQL client left
out: off claims nothing; on, Twitch's handler runs and stops at the client's request method (`yuj.k` in
31.7.0), so the claim got as far as the request; the same drop isn't claimed twice, another one is, and a
presentation without a claimable drop isn't. The request, its account and integrity headers and the server's
answer were not exercised: Twitch's Apollo client can't be pointed at a loopback server on ART without
rebuilding the app's dependency graph, and no account exists to run it for real.

*Keep Drops banner* (`drops_banner_keep`, on by default since it restores what the React Native player shows, issue
68) keeps Twitch's Drops banner above native chat for the whole visit. In the native theatre a channel's Drops are a
community highlight: when chat connects, the drops banner presenter asks `ViewerDropsCampaignsQuery` (the channel's
`viewerDropCampaigns`, viewer-specific: signed out it is empty) for the campaigns there, picks the first active one
with time-based drops and shows it as a "Twitch Drops" card above chat ("Earn rewards by purchasing or gifting subs
to …", Twitch's text from the campaign's first drop) with a one-minute countdown bar. When the countdown runs out the
presenter dismisses the banner, and nothing in the native player shows the channel's Drops again until the channel
is reopened. Anyone who looks at chat a minute late, or sees a pinned message or poll first, sees no Drops at all,
which is what the issue reported. React Native's theatre asks its own `ChannelDropsCampaigns` query instead and
pushes a *standing* "Drops are on!" event (`DropsEventService`, `pushEvent(…, {standing: true})`), so its card stays,
and its chat settings have "Drops & More". ("Drops are on!" in the native strings belongs to the vertical theatre's
events bar, which has its own two-minute highlight that this patch doesn't change.)

The banner's state lambda (the `invoke` that reads the campaign's image URL and makes a `BannerCountdown`) makes one
countdown per layout, Compact and Visible. Right after each is constructed, `TwitchDrops.bannerCountdown` replaces it
with null while the switch is on; the highlight view takes null as "no countdown" (as for highlights that have none),
so no bar runs and nothing dismisses the banner. The viewer can still expand it for Twitch's campaign text, end
date, View Details (Twitch's native campaign page, `DropCampaign(campaignId=…)`: each reward and how to earn it) and
Dismiss This Message; "Don't show again" sends Twitch's own `SetDropsCommunityHighlightToHidden`. Other highlights
still arrive: Twitch's highlight pager holds them as pages beside the banner, with page dots, as it does whenever
two highlights are up. The patch fails if the lambda doesn't make exactly two countdowns.

Checked on the phone on 2026-11-19, signed in, on stableronaldo (live in GTA VI, campaign "GTAVI Launch
Celebration"): without the patch, and with the switch off, the banner showed with its bar and was dismissed exactly
60 s later, and the channel's pinned message took its place; with the switch on it was still there after 80 s with
no bar, the pinned message was the pager's other page, and View Details opened the campaign page (GTA DVD Chest, the
sub chests and Golden Iguana, with "Watch for 1 hour" or "Purchase N subscriptions" for each). A channel without
campaigns (leekbeats) showed only its pinned message. In one of six runs with the switch on, the first after another
session had used the phone, the banner was gone (and the pager had one page) 70 s in; no log was kept from that run,
and it didn't happen again, also not on a first start after reinstalling. With Debug logging on, each banner kept
logs `drops: keeping the Drops banner up`. Not checked: the Compact layout (landscape) and a campaign whose drops
are event-based only. `DropsArtProbe` checks the hook with the real countdown class, switch on and off.

*Chat keywords* highlights native and React Native chat lines that mention you (your signed-in login) or contain one
of your highlight words, with a tinted row and an optional vibration. It hides lines with blocked
words or from blocked users. The word and user lists are Lurk's first text settings: a `TextSetting`
in the registry JSON, edited in a dialog on the settings screen. Words match as whole words in any
case. Blocked live messages are dropped at the chat list feeder, before the Chat overlay sees them.
History and VOD replay lines are marked by the shared line builder (`ChatMessageSpanGroup`) and
collapsed by the row binders.

*Highlight users* (`chat_highlight_users`, a text setting under Chat keywords, empty by default;
[discussion #67](https://github.com/jordanwoodson/lurk-morphe-patches/discussions/67)) tints every message of the
listed users, whatever they write: `name`, or `name=#RRGGBB` for a color of the user's own (drawn at the default
highlight's 30% opacity so text stays readable; `#AARRGGBB` is used as written; anything else falls back to the
default tint). An entry with `@` is also a role, matched against the sender's badges: Twitch's badge set IDs, with
`mod` for `moderator`, `sub` for `subscriber` and `founder`, `streamer` for `broadcaster` and `verified` for
`partner` (so `@vip`, `@staff`, `@broadcaster` and any other set ID work as written). A user's own color wins over a
role's; among roles, the first in the list with a color. Blocked users and words still hide first, and *Vibrate on
highlights* applies to these lines too. The parsing is in the shared `ChatFilter` (Kick and Rumble don't register
the key, so it reads empty there). The line builder's badge list (its parameter 2, Twitch's
`MessageBadgeViewModel(name=, badgeUrl=)`, the same list for live chat, history and VOD replay) now goes to
`TwitchChatKeywords.beginLine` with the sender and click configuration; the colour rides on the line's mark and the
row binders paint it. Live messages pass `LiveChatMessage`'s `senderBadges` (found through its toString) to
`onLiveMessage` for the vibration. React Native chat asks the native side for a verdict by sender and text only, so
there names match in the default tint, and roles and colors don't. `bin/test-twitch-chat-style`
(`ChatStyleArtProbe`, "highlighted users and roles") runs the real line builder with real badge view models: names
in any case, VOD replay, own colors, roles with and without colors, precedence, whispers, blocked words and the
switch off.

*Compact chat* adds two switches, both off by default. *Hide badges* (`chat_hide_badges`) empties the badge
span right before the line builder puts a line's spans together (`ChatMessageSpanGroup`), after Twitch's and
the third-party badges went into it. *Emotes as text* (`chat_text_emotes`) makes the emote span builder (the
one the third-party emote click hook also uses) return the emote's code as a plain `SpannableString`, the same
code field Twitch writes into its own span, so no image span and no image load happen. *Highlight first-time
chatters* (`chat_first_chatters`, a patch of its own, off by default) uses the `first-msg=1` tag Twitch's chat
server puts on a chatter's first message in a channel. Native chat splits every IRC line into
`IrcEventComponents(messageTags=…)`; a hook at the start of its constructor keeps the `id` of such messages (512
at most). The line builder notes each line's message ID at its start and, at its end, marks the sender span
of a remembered one; the row binders (the same hook Chat keywords uses) tint that row green unless Twitch
shows it selected. All three cover native live chat; the first two also chat history and VOD replay, which
carry no `first-msg` tag. React Native chat is unchanged. Verified on the emulator, signed out, on a busy live
channel: no badges on any line, `LUL` and channel emotes shown as text, and a row tinted green right after
the log said `chat: first message <id>`.

*Chat appearance* sets:
- chat text size (`chat_text_size`, 70% to 200% of Twitch's; 85, 115 and 130, the first choices, stay valid);
- emote size and badge size (`chat_emote_size`, `chat_badge_size`, 50% to 300%);
- message spacing (`chat_message_spacing`, 25% to 300% of Twitch's space around a message);
- alternating row shading, numbered by arrival and skipping hidden lines;
- plain /me messages;
- the landscape chat column's width (the theatre guideline) and background opacity.

Every choice starts at "Twitch's default" (`0`). Text size and spacing are applied by the row binders' hook
(`TwitchChatStyle.bindRow`), after Twitch binds a row: the text view's size and minimum height (24 dp in
Twitch's style, which otherwise keeps small text from making rows shorter) are scaled, and so are the vertical
padding and margins of the row and its text view (live chat's container padding, 3 or 4 dp, and VOD replay's
text padding and top margin, 4 dp each). Twitch sets live chat's padding and size on every bind and VOD replay's
only when the row is made, so the values Lurk gave last are remembered to tell its own from Twitch's.

Emote and badge sizes are set where Twitch sizes every chat image span: the chat image loader's class has one
method that turns a placeholder's size class (Twitch's enum: `Emote` 24 dp, `GigantifiedEmote` 72 dp, `Badge`
18 dp, `Gif`, notice icons...) into a square box in pixels, used for the line's layout before the image loads and
to fit the loaded image. At each of its returns, `TwitchChatStyle.imageSize` scales the box of `Emote` and
`GigantifiedEmote` by the emote size and of `Badge` by the badge size; everything else keeps Twitch's size.
Third-party emotes are Twitch emote objects and third-party badges and pronouns are Twitch badge view models, so
they scale alike, and the wide-emote hook (`TwitchEmotes.sizeEmote`) widens the scaled box. The size class names
are checked in the enum's static initializer at patch time. While emotes are larger than Twitch's size, the
emote URL builder's scale (2 in chat) is raised to Twitch's largest image (3) at its start
(`TwitchChatStyle.emoteScale`), so large emotes stay sharp. Static third-party emotes follow it; animated
ones stay at 2x, as before, to keep their GIFs small. The image box is shared by every surface that draws
chat-style images (whispers, notices), so they follow the emote and badge sizes too.

React Native chat takes the finer text sizes through the same `scale` value (any whole percent from 50 to 200);
emote and badge size and spacing are native only, since RN's emote and badge components size themselves from
module constants.

React Native wrappers use the actual row, body, timestamp, text-metrics, selector and landscape-column
exports. History filtering preserves the original store and stable snapshots. Live keyword vibration
subscribes only while its store is mounted; history, deleted lines and rerenders do not notify.
All-off restores the original exports. `bin/test-twitch-chat-style` checks native styling on ART,
including mentions with a fixture account, the real image box at each size class with the sizes on and off,
and text size and spacing on real views bound twice (live) and once (replay) and then switched off;
`bin/test-twitch-rn` checks native RN bridge ownership. Verified on the emulator, signed out, on xQc's live chat
and a VOD's chat replay at 115% text, 175% emotes, 150% badges and 50% spacing.

The original floating one-chat overlay projects away the message type and omits store/channel props.
Its original host now publishes its genuine store and exact numeric destination/login through
tree-local React context after commit. Projected rows must match the canonical original line's
id/body/user/userId/source-room/deleted/hidden/unpublished fields before using provider or received
deletion privileges. Immutable authority rejects a changed destination before effects run; cleanup
retires only its own publisher. The original store hook runs once and returns unchanged, and the
host component type/key stays stable so drag/collapse/scroll state survives. There is no extra
network request, timer or global render provenance.

The column width/opacity settings target `landscape-column-chat`, reached through the original
video double-tap cycle; floating one-chat retains its stock opacity. Nondefault column opacity
uses the existing empty background as black and existing foreground as theme color with alpha,
then clears only the two measured covering fills in ClassicChatColumn/ChatArea. Header/composer,
text/emote colors, player, gutters and actions keep their original styles. A stable React Provider
carries primitive opacity or neutral null without adding a native View or remounting chat when
opacity changes. While wrappers are installed, neutral paths preserve original native styles and
child objects, rather than literal outer React object identity; full configure-off restores the
original exports. Unknown shapes keep stock handling. The visible opacity controls and real provider
images were checked on a phone on 2026-10-18, after the earlier style-only readback with cached
badge/pronoun metadata.

The original RN live store is keyed by channel login. Keyword notification ownership preserves that
bounded login exactly; provider row acquisition independently uses the numeric channel/source-room ID.

The compiled chat reads Lurk's chat settings through one synchronous native call and keeps them until
the native side invalidates them, which it does whenever an activity resumes (Lurk settings is an
activity of its own), or until `configure` runs. Rows, message bodies, timestamps and the history
selector share that read instead of asking per render, and keyword verdicts are cached by line
content per config revision. `TwitchRNChat.config()` builds its JSON only when a value or the keyword
lists changed. `tests/twitch/test_chat.js` counts the native calls.

The pinned live RN owners are discovered by unique exports in Hermes98, with an additional compiled
bundle installed before consumers render. Both embedded and prepared main bundles retain
`assets://index.android.bundle`; ReactInstance and native-module teardown retire their own state.
The source/deleted-predicate bundles use the pinned official compiler. The original122-byte delayed
callback cannot hold the guarded fallback, so a verified241-byte compiled body is appended with its
full37-byte header and exception metadata. Off restores the original header, length and checksum.

VOD navigation is positively native: `TwitchRNHostNavigationModule.openVodInternal` constructs a
`PartialVodModel` and invokes the native theatre router. Native replay token/binder hooks apply there;
no separate RN replay renderer was established. Signed-out RN smoke uses an isolated final rollout
routing override, preserving earlier route/auth gates, followed by exact production restoration.
Actual guest Fabric rows and actual-store local moderation fixtures establish consumer integration;
these fixtures do not establish authenticated server moderation, sending, or physical-phone rendering.

### Third-party emotes and badges

Both are opt-in: every switch starts off, and its summary names the hosts it contacts. Emotes hook
Twitch's own whole-word matcher (`clientParsedEmotes`). They add 7TV, BetterTTV and FrankerFaceZ
emotes as Twitch emote objects with synthetic `lurk…` IDs, and the central emote URL builder maps
those IDs to each provider's CDN. Animated emotes use GIF; static ones, or all of them when Twitch's
animated-emotes setting is off, use PNG.

**Lurk's own requests have no cookie jar.** The lists, badge images and lookups Lurk fetches itself, and its
requests to Twitch (the backup stream's token and playlists, clip and chapter lookups), go through `LurkHttp`,
a small HTTP/1.1 client over a socket of its own. They used to go through `HttpURLConnection`, which sends and
stores cookies through the process-wide `CookieHandler`, and Twitch sets one (the Capacitor cookie plugin
points it at the WebView's cookie jar, the React Native video view at a `CookieManager`). Once either had run,
a request to gql.twitch.tv could carry the WebView's `.twitch.tv` cookies, and a `Set-Cookie` from 7TV,
BetterTTV, FrankerFaceZ, Chatterino or the pronouns service was kept and sent back. `LurkHttp` never writes a
`Cookie` header and never reads `Set-Cookie`, whatever the app installs, and Twitch's own handler is left
alone. It uses the platform's TLS (the app's network security configuration, the host name checked), refuses
plain `http://` where the app's configuration does, goes through the system's proxy, follows redirects only
for the third-party lists and never from https to http, and keeps a few connections open for half a minute.
Third parties get `User-Agent: Lurk (+https://github.com/jordanwoodson/lurk-morphe-patches)`; Twitch's hosts
get the platform's default user agent, as before, and never the word Lurk. `tests/twitch/test_http.py` installs
a recording `CookieHandler` as the default and runs the emote list, image, Twitch query, playlist and own-badge
requests twice against a local server: no read, no write and no `Cookie` header, while `HttpURLConnection` does
all three; it also fails if extension code names `HttpURLConnection` or `openConnection` again.
`bin/test-twitch-providers` repeats the cookie check on ART.

Native live chat builds every message's line model in one place (the mapper that turns chat events into
`LiveChatMessage`s calls the matcher for chat, notices, replies and shared chat), whether an account is signed
in or not; signing in changes the IRC login, not that path (checked in the bytecode; not run signed in).
Signed in, the set the matcher reads starts with the account's own emotes (Twitch's `UserEmotesQuery`) and
Lurk's follow, so Twitch's emote wins a code both have. Twitch's per-account experiments make Home React Native
for signed-in accounts (see [Use native player](#use-native-player)); the only one the matcher itself consults
(`mcl-gifs-parsing-killswitch`) switches how GIF tokens render. A channel's chat delay holds the same message back without changing its path. A
service turned on while a channel is open loads its lists with the next message, without rejoining (checked on
the emulator: xQc's 7TV list arrived about a second after the switch, and the next lines had 7TV emotes). A
channel with no set on a service still gets the service's global emotes; a 404 for the channel is an empty list,
not a failure (checked on a channel none of the three services knows: three empty channel lists, then the
global ones). The landscape one-chat overlay of the native theatre is native too and gets the same emotes.

**Loading and failures** ([issue #100](https://github.com/jordanwoodson/lurk-morphe-patches/issues/100): a
channel's emotes stayed text and the picker had only the global ones). A channel's lists load when chat connects to
it and again whenever a chat line, the picker or autocomplete finds them expired. Up to v1.20.0 every list, the
badge lists, pronoun badges and *Emote and badge info*'s images shared three background threads; a list that failed
stayed empty for a minute, while the global lists kept what they had, so a failure on joining a channel left
exactly the global emotes; and a request that got no answer held its thread for the 15 s read timeout. On
2026-11-19, when FrankerFaceZ's API answered Cloudflare 522s, its channel list, global list and badge list each did
that once a minute (the badges every two), so the three threads could all be waiting on it while 7TV's and
BetterTTV's lists for the channel being opened queued behind them. No log came with the report, so which of these
the reporter hit isn't known. FrankerFaceZ's API is still slow at times: on 2026-11-20 its badge list took 32 s to
answer this host, and the emulator's channel and global requests once got no answer within 8 s.

Now each service's lists load on a lane of their own (`TwitchEmotes.LANES`, two threads and a queue of 32 each), so
a service that hangs only delays its own lists. A list that fails keeps what it had and is tried again after 5, 15
and 30 s, then every minute; when chat joins the channel again, a failed list is tried at once (unless it failed in
the last 5 s). Every failure is logged as a warning (tag `lurk`, without the channel's ID) with the reason and when
the next try is. A request given up because its React Native rows went away stores nothing, so the next caller asks
straight away. `tests/twitch/test_providers.py` runs the loader on the JVM with controlled HTTPS answers and clock
(`TwitchEmoteLoadingProbe`): FrankerFaceZ hanging with the shared pool busy while 7TV's and BetterTTV's channel and
global lists of two channels load; the retry times, a failing list keeping its emotes and a channel join retrying;
and a cancelled load storing nothing. On the emulator (signed out, 7TV, BetterTTV and FrankerFaceZ emotes and
badges on, Debug logging), with an `iptables` rule resetting connections to `7tv.io` while lirik's channel opened
and removed six seconds later: both 7TV lists failed at once and again 6 s later, and arrived (998 channel emotes) on
the next try 16 s after that. With `api.frankerfacez.com` blocked instead, BetterTTV's and 7TV's lists arrived 1 to
5 s after chat connected while FrankerFaceZ's requests were still waiting.

**FrankerFaceZ's fallback** ([issue #97](https://github.com/jordanwoodson/lurk-morphe-patches/issues/97):
FrankerFaceZ emotes were text while its API answered 522s). FrankerFaceZ's emote lists fall back to BetterTTV's copy
of them, the one BetterTTV's own extension uses: `api.betterttv.net/3/cached/frankerfacez/users/twitch/<id>` and
`/emotes/global`. When `api.frankerfacez.com` gives no answer within 8 s (it normally answers within a second or
two), answers with an error other than 404 (a 404 is a channel it doesn't know), or sends a body that doesn't parse,
the same list comes from the copy, and for the next 10 minutes the copy is asked first, so other channels don't wait
8 s each. Checked on 2026-11-20 against six channels and the global list: the copy has FrankerFaceZ's emote IDs,
codes, animated flags and modifiers in BetterTTV's list format (`[{id, code, animated, modifier, user:
{displayName}, images}]`), and its global list is FrankerFaceZ's default sets. Emotes from the copy get IDs
`lurkz…` instead of `lurkf…`, and their images come from BetterTTV's copy of FrankerFaceZ's CDN,
`cdn.betterttv.net/frankerfacez_emote/<id>/<1|2|4>` and `/animated/<1|2|4>.gif` (the same files), so they keep
working when `cdn.frankerfacez.com` fails too; Lurk's image cache keeps them like any `cdn.betterttv.net` image, and
*Emote and badge info* names them FrankerFaceZ emotes. The copy has no sizes, so a wide emote is drawn in a square
box unless FrankerFaceZ's own list gave its width earlier in the session. The *FrankerFaceZ emotes* summary names
`api.betterttv.net` and `cdn.betterttv.net`, since the fallback sends them the channel's ID. FrankerFaceZ's badges
have no such copy (BetterTTV doesn't mirror FrankerFaceZ's badge list), so they stay away while FrankerFaceZ is
down. A request that can't even complete its TLS handshake is tried on each of the host's addresses by Android's
HTTP stack, each with its own timeout, so then the first fallback takes longer (24 s on the emulator below, three
addresses).

`TwitchEmoteLoadingProbe` (in `test_providers.py`) also runs FrankerFaceZ answering 522: lists from the copy,
`lurkz` IDs, their CDN URLs, the info sheet's naming, the copy asked first for the next channel and FrankerFaceZ
again ten minutes later with its own IDs and widths, a 404 kept as an empty list, and both failing counted as one
failure. `bin/test-twitch-providers` parses the copy's format with Android's `JsonReader` and runs the fallback over
controlled HTTPS on ART; `bin/test-twitch-chat-style` checks the info sheet's larger copy for the copy's image URLs.
On the emulator, with `api.frankerfacez.com` blocked by an `iptables` rule matching its TLS server name: on lirik's
channel FrankerFaceZ's channel and global lists came from the copy (18 and 11 emotes) 24 s after chat connected,
once all three addresses had timed out, with the warning above; switching to pokelawls then took the copy straight
away (62 emotes, 0.1 s), and FrankerFaceZ-only emotes drawn in its chat (`monkaW`) were in Lurk's image cache under
their `cdn.betterttv.net/frankerfacez_emote` URLs. Before the rule, the emulator's requests to FrankerFaceZ had timed
out on their own and fell back the same way (`PepeLa`, `monkaOMEGA` drawn from the copy). With the rule removed and
the app restarted, the lists and the badge list came from FrankerFaceZ again.

VOD replay splits its named message tokens. React Native chat gets `emotes=` ranges added to incoming
IRC frames, and its `ImageSource` maps the same URLs. Compiled RN row wrappers additionally enrich
history with cached emote/badge/pronoun snapshots. Offsets use Unicode code points, matching Twitch's
segmenter, and native emotes retain precedence. Provider effects explicitly acquire/release demand;
reading a catalog or IRC frame never schedules requests. One runtime timer polls a small native
revision token every two seconds while committed provider rows exist; unchanged tokens do not refresh
rows or fetch catalogs. Cache publication, badge/pronoun image availability and switch changes invalidate
mounted rows. Last release, all-off and module disposal stop polling. Lists are fetched in background workers;
failed/missing data leaves codes as text. Queues, per-room caches and snapshots are bounded. Queued
work rechecks switches and surviving owners before each new request, preserving shared native demand.

*Emotes in the picker* (`emotes_picker`, off by default) puts the same emotes in the native emote picker and
the chat input's autocomplete. The picker's presenter (`EmotePickerPresenter`, found by its
`createEmotePickerState` reducer name) combines the user's emote sets with the channel's in one Function3 case
that R8 merged into a shared lambda class; the case is found by its argument casts (presenter, `Tuid`, `List`,
two `Optional`s). Right after the `List` cast, `TwitchEmotes.pickerSets` appends one `OwnerEmoteSet` per
service, owned by an `EmoteOwner` with a negative ID no account has and the service's name as login and
display name. Twitch then groups it like any channel's set and builds the section itself: a header with the
service's name (no avatar), the emote items made with its own `D2`, and its own tap handling, which inserts the
code. The emote objects are the `WithOwner` ones chat's matcher uses, so their images go through the same URL
hook. Autocomplete's filter asks its current source (chatters, emotes or commands) for matches through one
interface call; that call goes through `TwitchEmotes.autocomplete`, which makes the same call and, for the emote
source only, merges in the services' emotes of the channel whose chat connected last: codes starting with the
typed text after Twitch's own, then codes containing it, without codes Twitch already has. Both read the cached
lists chat loads; no other request is made. The constructors, the source's interface methods and the emote's
code getter are reached through bridge stubs filled at patch time.

Signed out, Twitch shows "Login to Chat" in place of the chat input, so neither the picker nor autocomplete can
be opened on the emulator. `bin/test-twitch-emotes <apk>` (`EmotePickerArtProbe`) runs the real presenter case
with Lurk's cache filled as if the services had answered: with the switch on it builds a "7TV" and a
"BetterTTV" section holding the channel's and global emotes, with it off (or no service on) none. It runs the
real autocomplete filter over Twitch's emote source for `:pe` and checks the order and the duplicate rule, and
that a chatter source keeps its own answer. Drawing the sections and inserting a tapped emote are Twitch's
unchanged code but were not seen in the app.

*Autocomplete without ':'* (`emotes_autocomplete_bare`, off by default;
[issue #65](https://github.com/jordanwoodson/lurk-morphe-patches/issues/65)) suggests emotes for a plain word.
Twitch's chat input (a `MultiAutoCompleteTextView`) decides in its text watcher's `onTextChanged` which source the
drop-down gets from the word before the cursor (split on spaces): `@` the chatters, `:` the emote source, a
command's argument the chatters again, anything else no drop-down (height 0). Its tokenizer's `findTokenStart` starts
a token only at those markers and answers 0 otherwise. Two hooks: right after the watcher's `:` check (the boolean
call on a detector object just before the branch that reads the emote-source field, which is how the patch finds
it), `TwitchEmotes.bareTrigger` also says yes for a plain word; at the tokenizer's single return,
`TwitchEmotes.bareTokenStart` starts the token at that word when Twitch's answer is 0. A plain word is the last
word before the cursor, at least three characters (the *Autocomplete after* choice makes it two or four),
starting with a letter or digit, in a message that isn't a command (`/...`, so `/me` lines get none). The emote
source's answer for it is cut to codes that start with the word (Twitch's own matcher also lists codes that merely
contain it, which for ordinary words would be noise) unless *Autocomplete matches* is *Anywhere in the name*: then
the word matches as after `:`, codes that start with it first. The services' emotes are merged in while *Emotes in
the picker* is on. A word nothing starts with gives no results, and
Twitch's filter then shows no drop-down; picking a suggestion is Twitch's replace of the token with the code and a
space. Off, both hooks return Twitch's answer. `bin/test-twitch-emotes` checks the trigger rule, the real patched
tokenizer (plain words, `:`, `@`, commands, two letters, the switch off), the filter's prefix-only answer with the
switch on and off, and both choices (anywhere matches, two and four characters). The text watcher itself and the drop-down were not run: the chat input needs a signed-in account,
which the emulator can't have, so the suggestions appearing while typing are unverified in the app.

*Favorite emotes* (`emotes_favorites`, off by default;
[issue #61](https://github.com/jordanwoodson/lurk-morphe-patches/issues/61)) adds a Favorites section to the emote
picker. Twitch's picker has three fixed tabs (Frequently used, Channel, All: the `gwf` enum the presenter's state
starts from), so a new tab would mean a new enum constant; the favorites are a section of the list instead, like the
services'. What Twitch does on a long press: the item binder (`EmoteUiModel` items, found by that toString) gives the
emote's view a long-press listener that sends `LongClick(emoteView=, clickedEmote=)`; the picker's view delegate
shows a popup of the emote's modifier variants when the clicked emote is `Unlocked(…)` with a non-empty
`modifiedEmotes`, and does nothing otherwise. The binder's `setOnLongClickListener` call goes through
`TwitchEmoteFavorites.longClick` with the item model: with the switch on, a long press on an unlocked emote without
variants adds it to the favorites or, if it is one, removes it (a toast says which), and everything else reaches
Twitch's listener, so emotes with variants keep Twitch's popup and can't be favorited by long press. The emote's ID,
code, asset type and type come from the emote's base-class getters (matched at patch time to the fields the
`WithOwner(…)` constructor stores), through bridges. The list (up to 100) is kept in a preferences file of Lurk's
own, `lurk_emote_favorites`, not in the settings, so settings export doesn't carry it. In the sets hook the favorites
are made again as `WithOwner` emote objects owned by the open channel and go in as one owner set with a stand-in
owner named "Favorites" (ID -4). The presenter (the sets case of its Function3) puts the channel's own set first and
sorts the other owner sets by set ID with a plain String comparison (Twitch's emote set IDs are numeric, the
services' start with `lurk`), so the favorites' set ID is `!lurkfav`, which sorts before both. Third-party favorites keep their `lurk…`
IDs, whose image URLs the URL hook makes from the ID alone, so they show in any channel; inserting one puts its code
in the message, which shows as an emote where that channel's lists have it. To show a change at once, the presenter's
load (`(Tuid, surface)`, which Twitch calls each time the picker opens) is noted at its start
(`TwitchEmoteFavorites.opened`) and called again on the main thread after a change, as reopening the picker would.
`bin/test-twitch-emotes` builds picker items with the presenter's own item builder and runs the long-press handling and
the real sets case: switch off (Twitch's), adding a Twitch and a 7TV emote, an emote with variants left to Twitch, the
section first before the 7TV and BetterTTV ones, the stored lines read back after a restart, removing, and no section
when off or empty. The listener on a real view, the toast, the picker showing the change right away (the reload) and
inserting a favorite were not seen in the app: the picker needs a signed-in account.

**Image cache** ([issue #71](https://github.com/jordanwoodson/lurk-morphe-patches/issues/71): 7TV emotes loaded
slowly in the picker, vanished when scrolled back to and kept reloading in chat). Twitch loads every image with
Glide (`TwitchGlideModule`, kept by name, gives Glide a 64 MB disk cache in `cache/image_manager_disk_cache` and
the default memory cache), so third-party images share 64 MB with every avatar, thumbnail and Twitch emote. That
was fine for Twitch's own emotes (a few kB each) but not for 7TV's: xQc's set on 2026-11-15 had 970 emotes, 667
animated, whose 2x GIFs alone are 175 MB (268 kB on average; the 3x files chat uses for static emotes above 100%
size add more). Scrolling the picker through one such set pushes the start of it, and chat's earlier emotes, out
of the cache, so each comes back from the network; memory holds only a screen or two. Glide's cache journal on the
emulator showed it working as designed (each key written once and read back), which left the size as the cause.

The fix is a cache of Lurk's own under Glide, in `TwitchImageCache` (a dependency of *Third-party emotes*, so it
also serves the badges). Glide's OkHttp fetcher (`OkHttpStreamFetcher`, found by its `onResponse` that makes
Glide's `HttpException`, a class kept by name) gets two hooks: at the start of its load method,
`TwitchImageCache.cached(url)` returns a stored image, which is handed to Glide's data callback and the request is
never made; in `onResponse`, the body stream goes through `TwitchImageCache.store(url, stream)`, which copies what
Glide reads and stores it once the body has reached its end. Only https URLs on `cdn.7tv.app`, `cdn.betterttv.net`
and `cdn.frankerfacez.com`, and the exact image URLs the badge lists name, are kept; every other image takes
Twitch's unchanged path after a string comparison. A body that fails, is cancelled, skips bytes, is over 6 MB or
doesn't start like a GIF, PNG, JPEG, WebP or AVIF file is not stored. Files are in `cache/lurk-images/`, named by
the SHA-256 of the URL (nothing readable about the emote or channel on disk), at most 256 MB, least recently used
out first, deleted when unused for 14 days or older than 30; images up to 192 kB are also kept in 8 MB of memory.
Expired files are swept once per start, when the first chat connects, even with the switches off. Android may
clear the directory itself when storage runs low, like any cache. *Emote and badge info*'s larger images use the
same cache. Glide still copies a served image into its own disk cache (it treats it as a network load), which is
what it did with the downloaded one before. React Native chat loads images through its own image pipeline, which
the cache doesn't cover.

`tests/twitch/test_image_cache.py` (in `bin/test-host`) runs the real class over a temporary directory and a test
clock: pass-through of other hosts, store and serve (also after a restart), partial and non-image bodies, the disk
and memory bounds and expiry. On the emulator (signed out, xQc's VOD chat replay with 7TV, BetterTTV and
FrankerFaceZ on): 26 images were stored in the first minute; after a force stop with Glide's disk cache deleted (as
an overflow would), the same replay was served 5 images from `lurk-images` within seconds and drew them. The
picker scroll from the report was not reproduced: the picker needs a signed-in account.

Badges download FrankerFaceZ's and Chatterino's public lists of badge holders and match them on the
device, so no chatter is looked up. Badge images come from the https addresses in those lists:
FrankerFaceZ's are on cdn.frankerfacez.com; Chatterino's are on fourtf.com today, but the host is
whatever Chatterino's list names, which the descriptions say. Holder and chatter IDs are 64-bit.

*7TV badges* (`badges_7tv`, off by default; [issue #48](https://github.com/jordanwoodson/lurk-morphe-patches/issues/48))
have no list to download: 7TV's REST API only answers per user, and looking every chatter up there would hand
7TV the chat's roster. Instead `TwitchSevenTvBadges` does what 7TV's own browser extension does: while a
channel's chat is open it keeps one WebSocket to 7TV's event service (`wss://events.7tv.io/v3`), subscribed to
`cosmetic.*` and `entitlement.*` for that channel (`{platform: TWITCH, ctx: channel, id: <channel ID>}`). 7TV
then pushes each badge's definition (`cosmetic.create`, kind `BADGE`: tooltip and `cdn.7tv.app` files) and, as it
sees chatters of that channel, which badge each has chosen (`entitlement.create`/`delete` with the user's Twitch
connection ID). So 7TV learns the channel, exactly as it does from the 7TV emotes switch, and nothing about the
viewer or which chatters are on screen. The channel comes from the third-party emotes' chat-connect hook (the
badges patch now depends on that patch) and from React Native rows' room; the connection moves with the channel
(unsubscribe, subscribe) and closes after ten minutes without a chat line, when the switch goes off, or when 7TV
asks for a reconnect, reopening on the next line (a minute later after a failure). Twitch's OkHttp is renamed by
R8, so the client is a small RFC 6455 implementation over `SSLSocket` with hostname verification: masked text
frames out, text, continuation, ping and close in, frames capped at 1 MB. Chat reports a new channel on the UI
thread, where Android refuses network I/O, so the move is only noted there and written by a sender thread; a
move that can't be written closes the connection, and the next chat line opens one for the channel that is
wanted. (The write used to happen on the UI thread, where it failed, and the connection stayed on the previous
channel: badges stopped after a channel switch.) The connect and the handshakes are bounded (10 s and 15 s). 7TV
sends a heartbeat every interval its hello names; after two missed ones the connection counts as dead and is
opened again, which is how a network change or a dropped NAT entry is noticed. A read that times out between
frames only triggers these checks; one that times out inside a frame ends the connection. Holders are kept for up to 20,000
chatters (oldest out) and badge definitions for the session; the largest file up to 3x is used, its still copy for
an animated badge. Badges appear after Twitch's own on native lines through the same badge model, and in React
Native rows through the same snapshot, with *Emote and badge info* naming them "7TV badge". Checked on the JVM
(`tests/twitch/test_seventv_badges.py`: the event shapes above as 7TV sent them on 2026-11-04, and the client
against a local server, including a channel change from a thread that refuses socket writes, a server that
goes silent, a handshake that never answers and a frame cut off) and on the emulator, signed out, in a 10,000-viewer chat: the connection opens for the
channel's ID and badge definitions and holders arrive within seconds (Debug logging shows the counts). 7TV only
pushes entitlements for chatters its own users have seen, so a quiet channel shows none.

That is also why your own badge never showed
([issue #60](https://github.com/jordanwoodson/lurk-morphe-patches/issues/60)): 7TV reports a chatter once their own
7TV client announces them in a channel, which Lurk never does. *My 7TV badge* (`badges_7tv_self`, under 7TV badges,
off by default) looks it up instead, once per account and app start, on the first chat line drawn: the signed-in
account's Twitch user ID from Twitch's own store (`userIdString` in `twitch_user_prefs`, or the older `user` file),
then `GET https://7tv.io/v3/users/twitch/<id>` for `user.style.badge_id`, then 7TV's GraphQL `cosmetics(list: [id])`
for that badge's tooltip and files (the same shape as `cosmetic.create`). Your lines then get it like anyone else's.
It sends 7TV your Twitch user ID, and nothing announces you, so other viewers still need 7TV to learn your badge
another way. A failed lookup is retried after a minute. `tests/twitch/test_seventv_badges.py` (`self`) checks the
two requests, the badge on native and React Native lines, one lookup per account, an account without a badge and
signed out. On a phone, signed in, the lookup found the account in Twitch's store on the first chat line and 7TV
answered that it has no badge (the test account has no 7TV profile), so a badge itself was only shown on the JVM.

The exception is *pronouns* (`badges_pronouns`, off by default):
pronouns.alejo.io has no bulk list, so the username of each chatter whose message you see is looked
up there.
- Answers, including "none", are cached for an hour, for up to 2000 users.
- Duplicate lookups are merged, at most 4 requests a second.
- A chatter's first line can appear before the pronoun is known.
- Pronouns are drawn as a small text badge.

*Chat overlay* (off by default) scrolls live chat right to left across the top of the video, like
danmaku. Its hook in the vertical theatre's stream observer carries a label of its own and goes in through
`addInstructionsWithLabels`: the patcher's plain `addInstructions` keeps such a label's address relative to the
snippet, which is only right at index 0, and ART's verifier then rejected the whole observer class, so every
dual-format stream crashed the app, Pause Lurk or not
([issue #49](https://github.com/jordanwoodson/lurk-morphe-patches/issues/49); `tests/verify_branch_targets.py`,
run by `bin/verify-hooks`, now checks every branch of every hooked method of a patched APK). It's fed from the native chat list feeder, found through the `LiveChatMessage(messageId=`
toString. The overlay is a plain view on `android.R.id.content` that ignores all touches. It attaches
only in landscape outside picture-in-picture while a video surface covers at least half the width,
and detaches in portrait, in picture-in-picture, when the video goes away, or after 15 s without
chat. A line shows the sender's display name, read through the `displayName=` label of the sender model's
`toString`; when the display name is spelled like the login both fields print after that label, so the field
is then used for that line only and not remembered (remembering it showed everyone by login until the app
restarted; `UiBoundaryProbe overlay-name`). The exact viewer feeder owns posted messages. Its stream-model observer retires the former
destination without waiting for another message, and onDestroyView retires that feeder without removing
a newer viewer's overlay. A recreated view can reuse the feeder with fresh state. This takes effect at
the measured model emission or teardown, not before a navigation intent reaches either boundary.
React Native chat, VODs and chat replay don't pass through that feeder. With the switch off, a message
costs one settings read: the main thread gets a task only to remove an overlay still on screen, once
(`UiBoundaryProbe overlay-off-idle`).

Twitch already loads recent chat history on join (native
`ChatHistory`, RN preload) and replays VOD chat, so a third-party history service isn't used.

### Emote and badge info

*Emote and badge info* (`chat_emote_info`, a patch of its own, selected by default, switch off) shows a small
sheet when an emote or a badge is tapped in native live chat, chat history or VOD chat replay: the image larger,
its name (the emote's code, or the badge's title), where it comes from ("7TV channel emote", "Twitch global
badge", "FrankerFaceZ badge", "Pronouns from pronouns.alejo.io"...), who made or added it when the service's list
says (7TV's `data.owner`, BetterTTV's shared emotes' `user`, FrankerFaceZ's `owner`), and a *Copy name* button.
The sheet is a plain framework `Dialog` with views made in code, at the bottom of the screen, in the colors of
Twitch's dark or light theme (the activity's night mode, which Twitch's theme setting sets).

What Twitch does on a tap:
- an emote carries a click span that opens Twitch's emote card, but Twitch opens the card only for a signed-in
  account (`isLoggedIn` before the card's fragment); signed out, the tap does nothing;
- a username opens the viewer card (signed out, nothing showed on the emulator, with or without the patch);
- a badge has no tap action;
- a long press anywhere on a line opens Twitch's message menu (Reply, Copy). The chat text view's movement
  method sees the long press first and swallows its release, so spans never get it.

The hook sits where the line builder puts a line's spans together (`ChatMessageSpanGroup`, the same point Compact
chat uses): the badge span and the message span go through `TwitchChatInfo.badges`/`message`, which put a tap
span (`ClickableSpan`) over every image span without a tap of its own: all badges, and emotes whose image URL is
Twitch's or a service's (cheermotes and GIFs keep Twitch's handling). Twitch emotes keep Twitch's emote card span
while an account is signed in (Twitch's user preferences hold its login); signed out, Lurk's span goes over it with
the highest span priority, so the chat's `LinkMovementMethod` picks it and the tap shows Lurk's sheet instead of
nothing. Turning the switch on applies to lines built from then on; with it off, a tap span left on an older line
does nothing.

The URL and size class of an image span come from Twitch's placeholder drawable (the class the chat image box
takes, with a single `String` field) through two bridge stubs, `isPlaceholder` and `placeholderUrl`, filled at
patch time. Badge titles come from Twitch's badge registry: the method that looks a badge key (set ID and version)
up in the channel's badges, then the global ones, gets a hook right after each lookup's cast
(`twitchChannelBadge`, `twitchGlobalBadge`), which keeps the last 512 URLs with their set, version and scope. The
key's `BadgeKey(setId=…, version=…)` toString is checked at patch time and parsed at run time. The title follows
Twitch's own where it's known ("1-Year Subscriber", "Tier 3 6-Month Subscriber", "cheer 1000", "50 Gift Subs",
"Prime Gaming", "Verified"), else the set ID in words. Third-party emotes are found in Lurk's cached lists by the ID
in their CDN URL, preferring the channel whose chat is open, then any channel, then the global list; third-party
badges and pronouns by their image URL. For a third-party image, opening the sheet loads one larger copy (7TV 4x,
BetterTTV 3x, FrankerFaceZ 4, falling back to the chat's URL) from the service's CDN or the address its badge list
named, at most 4 MB, decoded with `ImageDecoder` so animated emotes move; nothing else is sent. Twitch's own
emotes and badges are not fetched: the sheet shows a still copy of the image as the chat line drew it, enlarged
(so less sharp than a 3.0 image, and not animated). Lurk used to fetch them from `static-cdn.jtvnw.net` with its
own user agent, which told Twitch's CDN on every tap that the app is patched; a badge on any other host was
fetched the same way. `TwitchChatInfo.fetchable` now allows only what the image cache keeps (the three emote
CDNs and the exact addresses the badge lists named) and images made on the device.

React Native chat is unchanged: its emotes have their own `onPressEmote` callbacks and no native spans.
`bin/test-twitch-chat-style` (`ChatStyleArtProbe`) runs the real line builder with a Twitch badge view model and
checks the tap span with the switch on and off, the tap spans over Twitch, 7TV, cheermote and GIF images signed
in and out (including the span order), the badge registry hook's titles and the larger-image URLs;
`test_providers.py` checks which list a third-party emote came from, and `bin/test-twitch-providers` the owner and
title fields of each service's list. Verified on the emulator, signed out, light and dark: a 7TV channel emote
("NAHH", "by itsCerv"), a Twitch emote ("LUL"), a channel subscriber badge ("2-Month Subscriber", "Twitch channel
badge"), a global badge ("Twitch Recap 2025"), FrankerFaceZ's supporter badge, a pronoun badge and a 7TV emote in
VOD chat replay; *Copy name* put the name on the clipboard; a long press on an emote opened Twitch's Reply/Copy
menu, not the sheet. Twitch's emote card and viewer card for a signed-in account were not checked: no account.

### VOD chapters

*VOD chapters* (on by default) adds a Chapters button next to the rotate button in the native VOD
player's overlay. It reads the video's `moments(momentRequestType: VIDEO_CHAPTER_MARKERS)` (position,
duration, game) from gql.twitch.tv with the app's Client-ID only, since chapters are public. That
is one anonymous request per video the native VOD player loads, feed previews included, which the
description and switch summary say. This shares one background request per video between prefetches
and open overlays. Two chapter jobs run
at once with eight queued; successful results and failure backoff each retain at most 32 videos.
Failures retry after 15 seconds. Each load keeps at most eight weak owners, and at most 32 pending
buttons can wait for a dialog. Requests use the same six-second monotonic budget and 1 MiB body
limit as playlist I/O. Tapping a row seeks through Twitch's own VOD seek.

Feed previews also load VOD presenters, so the button finds its video through its own overlay: the
presenter whose visible player view lies under it (captured in the base presenter's view binding),
mapped to the video it loaded. That binding has one hook, `TwitchPlayerViews.attached`, which Refresh
stream and VOD chapters share: whichever patch runs first inserts it, and it passes the view on to
each included patch. `VodModel.getId()` carries a `v` prefix that GQL rejects, so the
prefix is stripped. Pending dialogs check the original presenter, video, overlay attachment and
current setting before appearing. Player-view detach callbacks retire both prefetch and open demand on the main thread; an old
attachment cannot retire its replacement. Navigation and disabling chapters retire queued/provider work;
results remain shared when another owner still needs that video. `tests/twitch/test_vod_requests.py`
covers sharing, retry, eviction, queue/waiter bounds and stale delivery using platform HTTPS, JSON
and UI doubles; it does not verify Twitch's live GraphQL schema or actual Android rendering.
Verified on the emulator: the dialog listed a VOD's three chapters, and tapping
the second seeked to 26:29.

### Tablet layout, navigation bar position and Force ExoPlayer

*Tablet layout* makes Twitch read its tablet resources as true. `isTablet` switches the form factor
to Tablet, so Home and the player rotate and the player shows chat beside the video in landscape.
Since 31.9.0 Twitch also reads `isTablet` when it decides whether the React Native (Ultralight) player may
run, and keeps tablets on the native one; with the switch on, the phone gets the native player too, as a
real tablet does. 32.1.0 also inlines that check in the main screen's second splash (an Ultralight launch
screen only phones get), and Tablet layout hooks that read the same way. `is_tablet` only affects the cast dialogs. `following_drawer_use_sidebar` gives the navigation rail,
in landscape only unless "Navigation rail in portrait" is on: signed in, Twitch opens its 320 dp
Following sidebar next to the rail, which would leave almost no room in portrait.

*Navigation bar position* inflates a copy of the main layout with the bar anchored at the top and
hands the gesture-bar inset to the screen, or hides the bar's labels. Its *Hide Create button*, *Hide Browse
button* and *Hide Activity button* switches (off by default, issue 78) hide those menu items in every bar of the
group and the rail beside it, the way Twitch itself hides the Create slot (`findItem(...).setVisible(false)`), and
the round `custom_create_bottom_nav_button` over that slot. Twitch shows the button and slot again when its own
state changes, so the same pass runs after every layout pass of the group's window: one listener per group, which
holds the group weakly, leaves the window when the group does and returns with it, does nothing while no switch
is on, and looks the resource IDs and each view class's `getMenu` up once (`tests/twitch/test_layout.py`; the
listener used to stay on the window for good, keep a rebuilt main screen alive and repeat the lookups on every
pass). Home and Profile can't be hidden: Profile
leads to Lurk settings. Verified on the emulator, signed out: with all three on, the bar showed Home and Log In
only, also after opening a channel and coming back.

*Force ExoPlayer* sets `PlayerConfiguration.forceExoPlayer` for HLS content. Live channels and
videos then play on Twitch's dormant ExoPlayer 2 backend, which still sends `player_backend=Exo2` to
usher; Twitch itself only uses it for MP4 feed and story items. Clips and encrypted streams stay on
IVS. Lurk's IVS hooks (Normal latency, Mute stitched ads, video stats, quality names) don't apply to
ExoPlayer. `androidx.media3` in the APK is the React Native transparent-video view, not playback.

All three were verified on the emulator signed out. The Following sidebar is checked only
statically.

### Chat mode button

The native live player's landscape controls have a chat mode button between mute and rotate (issue 109). Twitch's
"Chat switching shortcut" checkboxes (the player's gear › Options: Chat Overlay, Column Chat, No Chat) don't
govern it, and aren't meant to: their text says they pick the modes "to switch through when double-tapping the
video", and the button's tooltip says "Tap this icon to switch through all 3 chat modes". In the code the
double-tap asks the theatre preferences for the checked modes (`nextChatMode(oneChatAvailable, checkedModes)`),
while the controls' presenter gives its view state `mode.nextChatMode(oneChatAvailable, values().toList())`, every
mode in the enum's order (No Chat, Column Chat, Chat Overlay), shows that mode's icon on the button and switches to
it on a tap. The button itself shows whenever the player is in landscape with video and chat. So with Chat Overlay
unchecked, the button in Column Chat still shows the Chat Overlay icon and goes there; that is stock behavior.

*Hide player buttons* has two switches for it, both off by default:

- *Hide chat mode button* (`hide_chat_mode_button`) filters `isChatVisibilityToggleVisible` and `isTooltipVisible`
  in that view state's constructor (the state whose `toString` prints `nextLandscapeChatMode=`) through
  `TwitchChatMode.buttonVisible`, so the button and the tooltip that points at it are gone and mute moves next to
  rotate. Double-tapping still changes the mode.
- *Chat mode button: selected modes only* (`chat_mode_button_selected`) passes the list of all modes through
  `TwitchChatMode.buttonModes` before that `nextChatMode` call. It drops the modes whose checkbox is off, read from
  Twitch's `twitch_app_prefs` by the three `pref_chat_switching_shortcut_chat_overlay_*` keys (a fingerprint on
  the preferences class makes sure Twitch still declares them), and returns Twitch's list when fewer than two
  would be left. The button then shows and switches to the next checked mode, as the double-tap does.

Both act on the view state only: the presenter's own state, the saved chat mode and the double-tap are
untouched. The video (VOD) player's show/hide chat button is another view and stays. The React Native theatre
(Use native player off) has its own button (`useChatModeCycle`'s `canCycleChatMode`), which isn't patched.

Checked on the emulator, signed out, on a live channel in landscape. Both switches off, Chat Overlay unchecked in
Twitch's options: the button and its tooltip show, and from Chat Overlay four taps went No Chat, Column Chat, Chat
Overlay, No Chat (Twitch's saved `pref_landscape_chat_mode` after each tap). *Selected modes only* on: five taps
alternated Column Chat and No Chat, and in Column Chat the button showed the No Chat icon. *Hide chat mode button*
on: no button and no tooltip, and a double-tap still changed the mode. Not checked: a signed-in account (the
controls are the same view) and the switches taking effect while a stream stays open (the checks restarted Twitch).

### Compact stream info

In landscape the native player shows a bar under the video whenever its controls are up (issue 114): the avatar,
the channel name, the title and the category, and below them a row of buttons (Follow or the heart, the
notifications bell, Gift A Sub, Subscribe). It is `player_metadata_view_extended`, one layout for both
orientations: a `ConstraintLayout` with the text block (`metadata_info`) at the top, the buttons' `ComposeView`
(`metadata_buttons_container`) under it across the whole width, and an empty `FrameLayout`
(`collapsed_follow_sub_button_container`) pinned to the top right, which the text block already ends at. On the
emulator's 1464×720 landscape screen the bar is 220 px high with Follow alone and 233 px with four buttons, a third
of the screen.

*Compact stream info* (`compact_stream_info`, off by default) moves the button row into that empty container
while the phone is in landscape, so the buttons sit beside the text and the bar is as high as the text. The view
delegate's constructor (found by the three view IDs it looks up) hands the inflated bar to
`TwitchStreamInfo.attach`, which watches the window's layout passes while the bar is attached. With the switch on
and the configuration in landscape it takes the `ComposeView` out of the `ConstraintLayout` and puts it into the
container inside a `HorizontalScrollView`: Twitch's row fills the width it is offered and puts its buttons at the
end, and a scroll view offers its child no limit, so the row becomes as wide as its buttons (and would scroll if
they ever didn't fit). The container is shifted down to the middle of the text. In portrait, or once the switch is
off, the row goes back to its place with the layout parameters it had. Twitch's video player moves the same row
into its own controls in some landscape states and back; the extension only moves the row when it is where it
last left it. The child switch *Hide category* (`compact_stream_info_category`) sets the category line's height to
0 while the bar is compact, leaving its text and visibility to Twitch. Nothing else in the bar changes, and the
React Native theatre has its own bar, which isn't touched.

Checked on the emulator, signed out, on a live channel in landscape with Column Chat (a 1025 px wide bar). Switch
off: the bar is laid out as in the stock app (220 px, buttons at 14,149–1011,206, the container empty). Switch on:
149 px, Follow beside the title, and the video 71 px taller. A throwaway build (not part of the bundle) that made
the signed-out viewer a follower who can subscribe showed the row of the issue (heart, bell, Gift A Sub,
Subscribe): 233 px stock, 179 px compact with the title wrapped to two lines beside the 457 px row, 143 px with
*Hide category* too; a tap on Gift A Sub in the moved row opened its sheet; turning to portrait put the row back
(log line, and the views at their stock positions) and landscape moved it again. A past broadcast in landscape got
the same compact bar. Not checked: a real signed-in account, tablets, and the switch changing while a stream stays
open (it is applied at the next layout pass; the checks restarted Twitch).

### Hide chat header and input

Native live chat is one layout, `chat_view_delegate`, in both orientations: a header container
(`chat_header_container`), the leaderboard row, the messages, and under them the input container
(`chat_message_input_view_container`: the "Login to Chat" or restriction line, the message box and the emote,
Bits and channel points buttons). In portrait the header holds Follow and Subscribe; in the landscape chat column
it is an 86 px bar with the title "Chat", the leaderboard button and the extensions, and the input takes another
163 px signed out, so on the emulator's 720 px high screen 249 px of the column aren't messages (issue 111).

The patch hooks the chat view delegate's constructor (found by the three container IDs it looks up) with
`TwitchChatBars.attach`, which follows the window's layout passes while the chat is attached and, per pass,
decides for the two containers:

- *Hide landscape chat header* (`chat_hide_landscape_header`, off by default): the header, only while the
  configuration is landscape. The leaderboard and extension buttons in it go with it; in portrait it stays.
- *Hide chat input* (`chat_hide_input`: Off, In landscape, Always; Off by default): the input container.

A hidden container gets layout height 0 and the height it had when the setting or the orientation no longer asks
for it. Its visibility and what Twitch puts in it are never touched, so Twitch's own showing and hiding (no header
buttons, a banned chat, the keyboard) works as before underneath. With the header and input off no layout
parameter is written. VOD chat replay and React Native chat are other views and unchanged.

Checked on the emulator, signed out, on a live channel. Both on (input In landscape): in the landscape chat column
the header is 0 high and the input 0 high, and the messages fill the column from top to bottom (1161,0–1600,720);
turned to portrait, the header (86 px, with Follow) and the input (163 px) are back. Input Always: no input in
portrait either, the header stays. All off: the column is laid out as in the stock app (header 0–86, messages
86–557, input 557–720). `tests/twitch/test_chat_bars.py` pins the same decisions and the height bookkeeping on the
JVM. Not checked: a signed-in account (the same containers, with the message box enabled), tablets, and a setting
changing while a stream stays open (applied at the next layout pass; the checks restarted Twitch).

### Favorites from the emote sheet

*Favorite emotes* takes a long press in the emote picker. Issue 112 asked for the same from the sheet that
*Emote and badge info* shows for an emote tapped in chat. With both switches on, the sheet of a 7TV, BetterTTV or
FrankerFaceZ emote gets a second row under *Copy name*: *Add to favorites* with a star outline, or *Remove from
favorites* with a filled star when it is one. No patch or hook changed: the sheet is Lurk's own dialog
(`TwitchChatInfo.show`).

The sheet only has the chat image's URL and the emote's code, while a favorite is stored as the picker's copy of
the emote: Lurk's ID for it (`lurk7a_<id>`, the letter after the service's tag saying whether it is animated), the
code, the asset type and the emote type. `TwitchEmotes.idOf` finds the ID by the service's emote ID in the CDN URL
in the lists Lurk has loaded, as `describe` finds the emote's owner; the list has to be asked because a still
image's URL (Twitch's animated-emotes setting off) doesn't say that the emote is animated. `TwitchEmoteFavorites
.toggleUrl` then stores the line a long press in the picker stores (`ANIMATED` or `STATIC` from the ID, type
`OTHER`), shows the same toast and reloads an open picker. The row isn't offered for Twitch's own emotes (signed in
they open Twitch's emote card instead of the sheet, and signed out there is no picker), for badges, for an emote no
loaded list holds, or while *Favorite emotes* is off.

Checked on the emulator, signed out, on a live channel with 7TV emotes: the sheet of "LO" showed *Add to
favorites*; a tap stored `lurk7s_01JN9NY7XCR7CRPR1NEXC7GCC5<tab>LO<tab>STATIC<tab>OTHER` in
`lurk_emote_favorites.xml`; the sheet then showed *Remove from favorites* with the filled star, a tap emptied the
list, and adding it again stored the same line. With *Favorite emotes* off the sheet of a 7TV emote had *Copy name*
alone, as did a Twitch emote's. `tests/twitch/test_favorite_sheet.py` pins the URL-to-ID lookup for each service
and that the stored line is the picker's. The Favorites section showing an emote added this way wasn't seen in the
app: the picker needs a signed-in account (`bin/test-twitch-emotes` builds the section from stored lines of this
form on ART).

### Hold to delete in emote picker

The emote picker's bottom bar ends in a backspace button (`delete_emote_button`). A tap sends the picker's delete
event, which chat's message input and whispers answer by giving their text field one `KEYCODE_DEL` key press: one
character (the cheer message box and the media picker take the same event in handlers of their own). An emote
picked by mistake is its whole code, so it takes a tap per letter, and holding the button does nothing more
(issue 108).

*Hold to delete in emote picker* (`emotes_picker_hold_delete`, off by default) hooks the picker view delegate's
constructor (found by the bar's view IDs) right after it looks the button up: `TwitchEmoteBackspace.attach` gives
the button a touch listener that never consumes a touch. With the switch on, a press that lasts the system's
long-press time (400 ms by default) starts clicking the button again every 60 ms, through Twitch's own click
listener, so each repeat deletes exactly what a tap deletes, wherever the picker is used. From the first repeat on
the button is no longer pressed, so letting go doesn't add a click. The repeats stop when the finger lifts, leaves
the button or the touch is cancelled, when the button is detached, hidden or disabled, and after 500 repeats. A
short tap is Twitch's single click as before, and with the switch off the listener only watches.

Deleting a whole emote per tap, the request's other idea, would need the text field, which the picker doesn't
have; it wasn't done.

The picker can't be opened on the emulator: signed out, the emote button opens Twitch's "Join the conversation"
sheet. `bin/test-twitch-backspace <apk>` (`BackspaceArtProbe`) instead makes Twitch's real, patched view delegate on
ART for a picker made of framework views with the layout's IDs, wraps the click listener Twitch's constructor set
to count clicks (and still runs it, which sends the delete event), and presses the button with real
`MotionEvent`s: held for 1.3 s with the switch on it clicked 15 times and the release added none; a 150 ms press
was one click on release; with the switch off a 1.3 s hold was one click on release, as in the stock app. It runs
with the press shown after the tap timeout (the picker's `ConstraintLayout` delays it, like any scrolling
container) and at once. Not checked: the picker itself with an account, so the text actually shrinking in chat's
message box was not seen; the delete event's way to the text field is Twitch's own and unchanged.

### Declined

These features appear in other Twitch bundles and mods but are deliberately not built:

- **Twitch debug mode** (ReVanced): the debug menu (`debug_app_actions`, RN `canReachDevTools`)
  is staff-gated, and release builds fold the debug-build check to false. Reaching it means passing
  the app off as a staff account, or bypassing the staff gate on a menu whose tools change experiment
  assignments, GQL and Spade endpoints, latency and ad behaviour on Twitch's service. *Show video
  stats* covers the debug view viewers use, the player stats panel.
- **Disable Google Play services** (PurpleTV): Play services carries push (see *Fix notifications*),
  Google and FIDO sign-in, Cast, Play Integrity attestation and billing. A blanket switch would break
  them; the analytics SDKs that use it are blocked individually instead.
- **VOD unlock / VODHunter** (PurpleTV: sub-only and deleted VODs): not implemented. The sub-only
  part was not built. Recovering deleted
  VODs doesn't work in any case: for broadcasts whose VODs are gone, every VOD CDN host answered 403
  for the computed playlist path, so the segments are removed.
- **Third-party recent chat history** (PurpleTV, Xtra: recent-messages.robotty.de): Twitch already
  loads its own recent messages on join (native `ChatHistory`, the RN preload), and VODs replay their
  chat. A third-party source would duplicate lines and send each joined channel to another service.

## Implementation evidence

### Privacy and client ads

Native Spade dispatch completes the nullable success callback exactly once rather
than leaving callers waiting. The native batch transport is also guarded. The one exception is
`minute-watched` while *Keep watch time*, *Auto-claim channel points* or *Auto-claim Drops* is on (see those patches): it passes the dispatcher, and
the batch transport sends only `minute-watched` events. `tests/twitch/test_privacy_consent.py` checks both
decisions. RN's
`createSpadeReporter` retains its object/API while enqueue and flush return their
normal synchronous `undefined`. Local SDK consent lookup returns the actual Denied
enum without writing the account's consent model. ComScore's local permission is false.

Branch retains its SDK request/callback state machine with tracking-disabled mode
forced on and explicit event reporting suppressed. That mode permits some link
requests; the patch does not claim zero Branch traffic. Sentry's three startup
providers and explicit initialization are guarded. Crashlytics' automatic collection
arbiter and both collection setters are disabled, along with explicit report-send,
log, exception and user-ID methods. The `setCustomKey` overloads have no spare register,
so the internal method they all call is guarded instead. Its fatal handler may still retain local crash
files. Firebase's initialization provider and messaging remain intact. No
Firebase Analytics implementation was found in this APK.

The cookie patch changes only `ConsentOptions.shouldShowNotification`. Manual
settings, vendor values, age restrictions and DMA fields retain their original
values. Pair this with Disable analytics when local SDK restrictions are desired.
The ad patch targets one branch of a merged RxJava callback and returns the same
`Optional<Boolean.FALSE>` as Twitch's own `decline_all_ads` path. Other synthetic
branches remain unchanged. Authenticated streaming is needed to measure its actual
ad coverage; this is not a SureStream/server-side ad remover.

### Playback and sharing

Feed previews change the missing `autoplay_enabled` fallback to Never in both the
initial getter and observer. Existing Always, WiFi-only and Never values remain
authoritative. The next-video control is separate: it hides/cancels the native
recommendation countdown after binding the manual Play card, gates only the automatic
dispatch event, and disables the RN feed's automatic clip-advance hook. Manual
selection and swiping are preserved. This version has no implemented native getter
for the RN clip-advance preference, so Lurk's next-video switch controls that path.

Quality defaults affect missing native live/VOD/clip preferences, the last-used
video fallback after audio-only playback, and an absent RN `preferred-video-quality`
storage row. They never replace saved values.

The native player (live, VOD, vertical video) selects a rendition by its exact IVS
name, and Twitch names the source rendition like `1080p60 (source)`. Lurk's Source
choice is stored as `chunked`, the source's HLS group ID, which is never a name. While
a default is chosen, a hook at the start of the player's select-by-name resolves
`chunked`, or a named choice that is the source (`1080p60` for `1080p60 (source)`), to
the full name; exact names and Auto pass through. Requests made before the qualities
load are retried by Twitch through the same method. Native clips use `ClipQuality`
strings without frame rates (`source`, `1080`, `720`, `480`, `360`; 160p maps to the
smallest clip quality, `240`), and Twitch picks the closest one a clip has.

*On mobile data* (`video_quality_metered`, under Default video quality, "Same as on Wi-Fi" by default) is a
second choice that replaces the default wherever the default is used, while `Network.isMetered` says the
active network is metered (mobile data, or Wi-Fi marked as metered) and only when it is lower than the
default; Twitch's own default (Auto) counts as the highest. The network is asked each time a default is
looked up: at the native player's select-by-name and preference fallbacks, and for the RN storage row and
the last-used fallback at startup. A saved player choice still wins on any network. `PlaybackLinksProbe`
(`verify_playback_links.py`) covers the ranking, the network double and every lookup. Verified on the
emulator with Source as the default and 480p on mobile data: on Wi-Fi the stats panel showed `chunked` at
1920x1080; after `svc wifi disable` (the cellular network is metered) and a restart it showed 852x480 at about
1 Mbps, and the log said `quality: metered network, 480p instead of chunked`.

RN shares one exact rendition name across content types (after mapping `p30` to `p`);
if that name is unavailable, its existing effect resets to Auto and saves that. Source
has no fixed name, so it leaves the RN row absent and RN players start on Auto. Named
resolutions require an exact match, including frame rate, apart from the source suffix
on native players. This is not a nearest-resolution selector and does not force a
bandwidth minimum.

Sharing hooks cover six native/RN intent-producing methods and three clipboard
boundaries. They clean only `EXTRA_TEXT` among intent string extras and preserve
unchanged clipboard objects. Known UTM/click parameters and `tt_*` campaign fields,
including the `tt_click_id` UUID generated by this build, are removed. Timestamp
parameters, clip identifiers, unknown parameters and raw URL encoding are preserved.

### Interface and entitlement

RN Home filtering removes Clips from the tab labels, index model and pager children
together. Explicit clip requests, including initial requests with an empty Following
feed, use Twitch's existing native clip player. The initial effect retains its
deduplication so rerenders do not open the same clip repeatedly. Native channel tabs
filter the app's own `EnumEntries` through a read-only proxy, preserving the expected
interface and order. Explicit clip IDs, clip content and Clips profile scopes retain
their native tab. Native and RN Bits
flags are disabled, while dedicated purchase/tray/one-tap components return null.
Ordinary received chat messages are not filtered.

Subscription suppression distinguishes Subscribe/Gift states from existing
subscription state. RN Subscribe rendering retains the subscribed indicator through
normal, icon and cached-render paths. Dedicated Gift, Turbo and Theatre ad-upgrade
components are hidden. Native Turbo signup/startup offers and the account promotion
row are skipped; existing Turbo members retain their management row, and Subscriptions
and Drops remain. Intentional paywalls, direct purchase flows and other WebView
promotions are outside the tested hooks.

`UserModel.getHasTurbo` feeds stored profile/observer state and multiple consumers,
including portal state, promotion UI, player analytics and Drops. RN also queries
`hasTurbo`/`turboStatus` separately. Changing this bit cannot establish signed playback
or account entitlement, so no `Unlock Turbo` patch is advertised.

### Runtime settings and Hermes

Only included patches register controls in Lurk's non-exported settings activity.
Settings initialize before affected SDK providers and at Application startup, once
per process.

The screen has three ways in. The settings patch adds a **Lurk** row to Twitch's own Settings
screen, after Privacy Notice. That screen comes in two versions, and `SettingsActivity` picks one
when it opens: signed in, the Compose `MainSettingsFragmentV2`; signed out with the logged-out
experiment (which Watch without signing in turns on), the list `MainSettingsFragment`. Signed out
without the experiment, Settings isn't reachable at all: the activity sends you to the landing
screen. The gear on the signed-out Log In tab opens the list version.

- Compose version: the section composable that draws System through Privacy Notice (found by those
  five string resources) calls one row composable, `row(title, description, onClick, icon, ?,
  composer, $changed, $default)`, for each. A method added to the section's class draws the Lurk
  row the same way, with Twitch's `ghost` icon and an onClick from `Settings.openAction(Class)`:
  R8 renamed Kotlin's `Function0` in Twitch, so the extension implements the type the row takes
  as a proxy. The call goes right after the Privacy Notice row.
- List version: the presenter's list builder (no parameters, the same five strings) adds a menu
  row model per destination. After Privacy Notice, `TwitchSettingsRow.addMenuRow` adds one titled
  Lurk with no destination, made by a bridged constructor call. Twitch's row tap handler (the one
  `invoke-interface` taking the destination enum) ignores a row without a destination, so its
  first instruction now asks `TwitchSettingsRow.menuRowClicked`, which opens Lurk settings for the
  Lurk row (by identity) and lets every other row through.

The launcher shortcut (`lurk_settings`) is pushed to the top of the app's dynamic shortcuts at
every start on Android 11 and newer: Twitch publishes a conversation shortcut for each whisper
notification with `pushDynamicShortcut`, which puts the newest first and moves the rest down, and
launchers show only the first few. Before Android 11 it is added once and updated when the app or
Lurk version changes. And an exported `activity-alias` of the settings activity answers
`android.intent.action.APPLICATION_PREFERENCES`, which Android's App info page turns into
"Additional settings in the app". The activity itself stays non-exported and reads nothing from
the intent that starts it, so another app can only open the screen.

Checked on the emulator, signed out: the list row opens Lurk settings and Back returns to
Twitch's Settings; App info › Additional settings in the app opens it; a direct start of the
settings activity from the shell is refused while the alias opens it; five conversation shortcuts
pushed as the system user put the Lurk shortcut at rank 5, and the next start of Twitch puts it
back at rank 0. The Compose version was checked signed out in a test build that swapped the
fragment (not part of the bundle): the row draws with the ghost icon after Privacy Notice and
opens Lurk settings. Reaching it the normal way, signed in, needs an account and wasn't checked.

The original Hermes v98 bundle SHA-256 is
`c846adc35d6068ca3527cbcd75bf014ea87e32f23ed1f73ba934514a13265cb1` (32.2.0).
Patch-time parsing pins that hash/version, verifies function boundaries and unique
instruction patterns, and permits only equal-length non-overlapping edits. The parser and the edits
are `patches/shared/hermes/HermesBundle.kt`, the class Kick's bundle goes through too;
`twitch/shared/Hermes.kt` names Twitch's bytecode version (`HermesFormat.V98`) and bundle and holds
the one append, the compiled delayed-moderation predicate. So Kick's matching is there for Twitch's
patches as well: `instructions`, `sequence`, `reads`, `creates`, `functionUsing` and `closureUsing`,
with a decoded instruction's `op` named by `HermesOp` whatever the version. Every edit also passes
`HermesBundle.requireSafeEdit`, which decodes the function with the v98 instruction lengths
(generated from hermes-dec's hbc98 definitions) and reads its jumps, its `UIntSwitchImm` and
`StringSwitchImm` jump tables and its catch table. An edit must start and end on instructions and its
replacement must decode to whole instructions. Nothing outside the edit may jump into its interior,
since the helpers pad with `Unreachable` (0x00), which aborts the app. The exceptions are a landing
instruction from which the replacement keeps the original bytes (Hide subscription upsells' cache-hit
path still reaches the same `Ret`) and one up to which it keeps them, where the changed code begins.
Edits in one function are also checked pairwise, together when they share a setting and in
any combination when they don't. `bin/test-twitch-interface-hermes` runs `HermesEditSafetyProbe.kt`:
every function of the stock bundle must decode with every jump, switch case and try range on an
instruction, and padding over a real jump target must be refused. The
runtime loader snapshots switches. When every switch is at its patch-time default it
loads the embedded asset as is and deletes any earlier private copy; otherwise it
validates the embedded hash and edit manifest, applies original/replacement bytes,
recomputes the Hermes footer and writes a private copy. All switches off must
reproduce the independently hashed stock bundle. Changes require a restart.
Next to the copy, `lurk-twitch.json` records what it was made from (the manifest's SHA-256, the
embedded bundle's SHA-256 and the switch snapshot) and the copy's length and modification time. A
later cold start with the same selection loads the copy without reading or hashing the 28 MB asset;
any difference, a missing sidecar or a copy changed since it was written means a rebuild, and the
sidecar is deleted before a rebuild starts. Android clears the code cache on app updates.
`bin/test-twitch` checks reuse, rebuilds on a changed switch, a modified copy and a missing sidecar,
and that the defaults remove both files.

The shipped release `RNSourceModePolicy` disables Metro and selects the embedded
asset through `RNReactHostFactory` and `DefaultReactHost`; the file path argument is
null. The native asset loader is the hook. Although HotUpdater SDK classes are
present, no app call selecting a HotUpdater bundle URL was found, so no speculative
update bypass is added.

## Verification and limits

The test device is the disposable Android 16 x86_64 `emulator-5580`. Original
Twitch and the patched clone install together. Resource checks cover the label,
all icon layers, exact permission delta, every provider authority (ten in 31.8.0) and their
protection attributes, component class identities, the non-exported settings activity and its one
exported alias, which answers only APPLICATION_PREFERENCES (`tests/twitch/verify_resources.py
--settings`).
The patched APK passes signature and 16 KiB alignment verification; Android's
package compilation in verify mode succeeds.

The real settings activity displays included controls, publishes a launcher
shortcut, persists analytics off/on changes, and restarts into a new process from
its Restart Twitch action. Both states reach the same sign-in screen as stock
without fatal exceptions, missing-method errors or verification errors in the
captured startup logs. The native-only ad/consent selection has exactly two controls,
leaves the RN loader untouched and retains the original Hermes asset without a
manifest. The independent interface/playback selection also patches successfully.

Moving to 32.1.0 was checked on 2026-11-18 with APKMirror's universal bundle, on the emulator (x86_64): with every
patch selected, all 57 patches apply (`bin/bump`), and the default selection applies its 45. `bin/verify-hooks`
finds all 152 expected hooks (Playlist proxy's in a build with a proxy URL set) and that every branch of the
1,310 hooked methods lands on an instruction. `bin/test-host`, `bin/test-twitch-interface-hermes`,
`bin/test-twitch-chat-hermes`, `tests/twitch/test_privacy_hermes.py` (74 edits in 65 functions, all-off restoring
the stock bundle), every `bin/test-twitch*` ART probe, the stock negative controls of `bin/test-twitch-interface`
and `bin/test-twitch-playback`, and the apktool-output checks (`verify_resources.py`, `verify_settings.py`,
`verify_privacy.py`, `verify_interface_emitted.py`, `verify_playback_bytecode.py`, `verify_playback_js.py` with
its stock negative control, `verify_quality_js.py`) pass. `bin/test-twitch-ad-backup`'s live stage failed once
with the backup playlist not fetched (the emulator's network was timing out on 7TV and FrankerFaceZ at the
time) and passed when run again. In the app, signed out, a build with every patch but Clone app starts on Home
with the Clips tab gone, opens Lurk settings ("Twitch 32.1.0"), and plays a live channel in the native theatre
with the latency badge, exact viewer count, chat timestamps, deleted messages kept and 7TV badges; a stitched
pre-roll was muted, moved to picture-by-picture and back to the channel after 35 s (debug log). Twitch still
refuses to sign in on the emulator, so the signed-in features (emote picker, favorites, autocomplete, Auto-claim
channel points and Drops) were checked through their ART probes only, not in the app.

Moving to 31.9.0 was checked on 2026-11-04: with every patch selected, all 54 patches apply (`bin/bump`), and
the default selection applies its 42. `bin/verify-hooks` finds every expected hook (Playlist proxy's in a build with
a proxy URL set) and that every branch of the 1,193 hooked methods lands on an instruction; `bin/test-twitch`
counts 142 extension methods called from app code. `bin/test-host`, `bin/test-twitch-interface-hermes`,
`bin/test-twitch-chat-hermes` and `tests/twitch/test_privacy_hermes.py` (72 edits in 63 functions, all-off
restoring the stock bundle) pass, and so does every `bin/test-twitch*` ART probe with its stock negative controls.
The ART probes ran on the emulator with the arm64 Play build (they only load dex); the phone's ART refuses
`sun.misc.Unsafe`, which they use to build Twitch objects without running constructors. On the development phone
(Android 16), signed in with a test account, the default build starts on Following with that choice, plays a
dual-format stream in the vertical view, and shows the Sleep timer row in the player's settings sheet.

Moving to 31.8.0 was checked on 2026-10-29: with every patch selected and without `-f`, all 54
patches apply to both stored bundles (the phone bundle with a Playlist proxy URL set, so that its
hooks are emitted too), and `bin/verify-hooks` finds all 140 expected hooks; the default selection
applies its 42. `bin/test-host`, every `bin/test-twitch*` probe and the Python output checks listed
below pass on the patched emulator bundle, and their stock negative controls see Twitch's own behavior. The
default build, signed out, starts on Home, plays a live channel in the native theatre with chat, and
opens Lurk settings from the Lurk row in Twitch's Settings.

Android probes execute the injected loader and actual app classes, not stand-ins
for the target methods:

- `bash bin/test-twitch <patched.apk>`: every injected extension call of the included patches
  (`expected-hooks.txt`), then embedded defaults, process snapshot, independent switches and exact
  all-off reconstruction of the original bundle.
- `bash bin/test-twitch-privacy <patched.apk>`: real Spade callback once/null/off
  paths, completed client-ad emitter, Crashlytics upload permission and four
  dispatch guards. Disabled controls reach the deliberately empty original
  dependencies, proving they resume original execution.
- `bash bin/test-twitch-interface <patched.apk>`: real enum ABI, ordering,
  immutability and original-list identity, plus native Bits state constructors and the chat header's buttons
  through Twitch's own mapper. `--stock <base.apk> <patched.apk>` runs the original enum/chat/chat header negative
  controls on the stock app's code, with the names from the patched APK's locators.
- `bash bin/test-twitch-playback <patched.apk>`: real recommendation binding with
  next-video suppression off must reach the original progress-bar operation.
  `--stock <base.apk> <patched.apk>` runs the original control path.
- `bin/test-twitch-interface-hermes <stock.bundle> [patched.bundle]`: production transforms and
  actual caller instructions for the two-tab model/pager, initial selection, swipe
  bounds, explicit native clip callbacks and empty-feed initial-effect deduplication, and Hide Live tab with
  Hide Clips in all four combinations (`HomeLiveTabProbe.kt`, see [Hide Live tab](#hide-live-tab)), and Hide Stories
  with Twitch's recaps flag off and on (`HomeStoriesProbe.kt`, see [Hide Stories](#hide-stories)).
- `bash bin/test-twitch-emotes <patched.apk>`: the emote picker presenter's section building and the
  autocomplete filter with *Emotes in the picker* on and off (`EmotePickerArtProbe`).
- `bash bin/test-twitch-backspace <patched.apk>`: *Hold to delete in emote picker* with Twitch's real emote
  picker view delegate: repeated clicks while the backspace button is held, none added by the release, and
  the stock single click with the switch off (`BackspaceArtProbe`).
- `bash bin/test-twitch-drops <patched.apk>`: *Auto-claim Drops* through the drops notification's own Claim
  handler, once per drop, only for claimable drops, and *Keep Drops banner*'s countdown hook with the real
  countdown class (`DropsArtProbe`).

The Python verifiers under `tests/twitch/` inspect emitted DEX and use the original
JavaScript/Hermes as behavioral inputs. They check callback completion, untouched
synthetic cases, saved/default quality and autoplay choices, automatic versus
manual playback, consent immutability, interface state and outgoing link boundaries.
An independent Hermes decoder checks all 28 edits across 21 functions, including
instruction boundaries and branches, with all five controls on, all off and each
on alone. `verify_interface_hermes_structure.py` also checks the 18 interface
functions and switch targets using the production interface probe's manifest.
`verify_playback_links.py`,
`verify_interface.py` and `test_privacy_consent.py` compile production Java helpers
with boundary fixtures. The existing Rumble and Kick Android probes also pass on
APKs made with the expanded patch bundle.

### Locators

The probes and verifiers exercise R8-renamed classes, which change with every Twitch build. The patches
record what they matched with `Locators.record`, and the settings patch writes the records into the
patched APK as `assets/lurk/locators.json`:

- every `twitchMatch` records its method as `twitch.match.<name>`, from the fingerprint object's name
  (`ChatRestrictionFingerprint` gives `twitch.match.chat_restriction`, value `Lyn6;->b(...)`), or for a
  fingerprint built in place, from its description;
- every native UI flag a patch filters records its field as `twitch.ui_flag.<state>.<flag>`;
- members found without a fingerprint are recorded by their patch: `twitch.auto_claim.action`,
  `twitch.chat_timestamps.line_config`/`message_source`, `twitch.ignore_chat_clears.ignored_result`,
  `twitch.show_deleted.name_span`, `twitch.mute_stitched_ads.native_player`/`root_view`/`rn_session`/`rn_display`,
  `twitch.block_client_ads.request`, `twitch.disable_analytics.crashlytics_permission`,
  `twitch.block_cookie_notice.options_constructor`, `twitch.hide_chat_highlights.dispatch`/`highlight_*`,
  `twitch.hide_clips.home_tabs`,
  `twitch.hide_subscription_upsells.subscribe_renderer`/`turbo_dialog_route`/`chat_header_subscription_state` and
  `twitch.emote_picker.section`/`autocomplete_map`/`autocomplete_order`/`autocomplete_order_type` and
  `twitch.latency_badge.latency` and `twitch.auto_claim_drops.handler`/`handler_case` and
  `twitch.emote_badge_info.placeholder` and `twitch.portals.bridge_client`/`view_client` (the two portal
  WebViewClients).

Every on-device probe (`ChatArtProbe`, `ChatStyleArtProbe`, `AdsProbe`, `PrivacyAdsProbe`, `HighlightsArtProbe`,
`InterfaceArtProbe`, `PlaybackArtProbe`, `DropsArtProbe`, `EmotePickerArtProbe`, `UiBoundaryProbe`) reads the file
through `ProbeLocators.java`, and `verify_privacy.py` and `verify_interface_emitted.py` through `locators.py`. Neither
takes a fallback name: an APK without the file, a missing key and a lookup that finds no class or several all end
the run with a message that says which. The probes run through `ProbeRunner`, which prints a probe's stack trace
(under `app_process` an uncaught exception only reaches logcat and the shell says "Killed").

What no patch matches is found by structure, among the APK's renamed classes (`ProbeLocators.obfuscated()` loads
them without initialising, in well under a second):

- from a located class by reflection: constructor and parameter types, the one method of a signature, the one field
  of a type, the enum that has a given constant;
- Twitch's stateless objects by their type and what they print (the two `NoDiscount`s, the `Action` and
  `ChatMessage` message styles, the ad overlay's hidden state), data classes by constructor and text (the badge view
  model, the text token), the profile tab enum by its constants, the Following sections as the located one's
  sibling classes;
- the case of an R8-merged lambda (a class made from a case number) as the one that takes the located model:
  Twitch's chat header mapper, the stream info row's builder, the client-ad eligibility source and the private
  callout dispatch;
- the dependencies of an R8-merged class with untyped fields (the IRC parser, the chat line builder) by running its
  code on an empty instance and filling in, one failure at a time, the class ART's null message names
  (`ProbeLocators.fillDependencies`).

Three names the probes pinned are recorded by their patches now: `twitch.disable_analytics.spade_success`,
`twitch.hide_chat_highlights.callout_dispatch` and `twitch.emote_badge_info.badge_key`. `bin/test-twitch-privacy`
generates the probe's subclass of Twitch's abstract Spade callback from two locators. `PlaybackArtProbe` and
`InterfaceArtProbe` take `--stock <stock.apk>` for their negative control, with the names from the patched APK.

No R8 name is pinned any more. What the probes still assume is Twitch's own, unobfuscated naming: the text of its
`toString`s (`ButtonsEligibilityState(`, `MessageBadgeViewModel(name=`, `NoDiscount`), the names of enum constants
and of kept classes (`com.twitchrn.player.PlaybackEdge`, whose members `bin/test-twitch-ads` stubs), and the wording
of ART's null-pointer messages. `verify_interface_emitted.py` compares every renamed class of the stock and patched
output: a class whose code changed must be named by a locator or call into Lurk. On 32.2.0 that is 126 classes,
every one named by a locator. The call sites a patch finds by scanning are recorded too, numbered in the order of
their names where nothing else tells them apart: Block display ads' four `wrapAdEdge` sites
(`twitch.block_display_ads.ad_edge_creator_<n>`), the native Home tabs' three (`twitch.hide_clips.home_tabs_presenter`,
`_pager_adapter`, `_turbo_rebuild`), Tablet layout's reads (`twitch.tablet_layout.form_factor_read_<n>`,
`cast_dialog_read_<n>`, `sidebar_read_<n>`), Player gestures' seek icon users (`twitch.player_gestures.seek_icon_<n>`)
and Crashlytics' key storage (`twitch.disable_analytics.crashlytics_key_storage`).
`verify_playback_bytecode.py` finds its methods by content and pins no names. `DelayedHermesProbe` finds each Metro
module of the chat contract twice (from the registration to the exports, as the patch does, and from the function
that writes the exports to its registration) and compares.

Guest native VOD, replay, chapters and PiP, and the RN consumer, provider and reload paths, were
checked on the emulator and on a phone on 2026-10-18. The following account limits remain:
**signed-in playback and chat, sending messages, actual server ad delivery, purchases,
subscription/member screens and Amazon sign-in remain unverified.** Stock Twitch
requires Log In or Sign Up, including for a direct channel URL, and no test account
was available. Since "Watch without signing in" opens Twitch's own signed-out mode,
signed-out live playback, the native theatre and read-only chat can be checked on
the emulator. Bytecode and callback probes establish
specific local behavior, not complete authenticated end-to-end coverage. The
app also contains WebView code outside the covered native/RN presentation hooks.

Decoded APKs (`bin/decompile twitch`), build logs and probe output go to `$MORPHE_WORK`
(`twitch/<version>/`, `twitch-chat/`, `twitch-interface/` and so on); none of it is in the repository.

## Implementation and release requirements

Use original, app-specific fingerprints based on strings, signatures and instruction
patterns. Do not copy third-party Twitch patches. Reuse the repository's shared Lurk
settings screen and extension infrastructure; register only settings for included
patches. Restore original execution when runtime switches are disabled. Features
read only during initialization must clearly require a restart.

Before each behavior change, establish a meaningful failing check against stock or
an isolated production helper. Verify emitted bytecode, register safety, return
contracts and callbacks as well as user-visible behavior. Test the full patch set
and independent combinations where dependencies could hide a failure. Use only the
disposable `emulator-5580` for runtime checks.

The release gate requires successful patching of the verified original package,
APK signature/alignment checks, startup and representative playback/chat checks,
settings toggling, and Rumble/Kick regression checks if shared code changes. Record
unavailable authenticated coverage explicitly. No unsupported feature should be
listed as implemented merely to match another app's patch count.

Work on `dev`. After local verification and review, push a semantic feature commit,
validate the workflow-built prerelease, merge `dev` into `main` without squashing,
and validate the published stable bundle and generated Morphe source metadata.
Do not edit generated release files or publish a release by hand.

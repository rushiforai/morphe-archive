# Kick

Static analysis of the supplied APKMirror bundle on 2026-10-14, compared with the 14
Rumble patches in this repository. **None of the existing patches applies to Kick
unchanged.** All declare Rumble compatibility; most also fingerprint Rumble Kotlin
classes or Compose UI. Kick uses React Native/Expo, Hermes bytecode and native
player modules. Several features are good candidates for independent Kick patches.

The assessment below, up to "Workspace result", was the starting point and is kept as
it was written. Twelve Kick patches were implemented from it, and a second batch,
inspired by Xtra and by Lurk's own Twitch patches, added more. The notes from
"Implemented patch set" on describe them and separate tested behavior from the
remaining limitations. The analysis below was done on Kick 40.32.1. The patches are now
checked against Kick 40.35.4, which replaced the Amazon IVS player with Kick's own player on Media3
ExoPlayer: every player patch was re-derived for it (see [Kick 40.35: the new player](#kick-4035-the-new-player)),
and the JavaScript edits found their code again where 40.35's build moved it. Notes in the assessment below
that name IVS classes describe 40.32 to 40.34.

## Input and analysis

- Package/version: `com.kick.mobile`, `40.32.1`, version code `60006965`.
- Supplied bundle: `com.kick.mobile_40.32.1-60006965_1arch_2dpi_22lang_fd6d4ac6871fe5704e9fdc59b19d8d86_apkmirror.com.apkm`.
- Architecture: arm64-v8a; includes density and language splits.
- `bin/apk-add --copy` verified the base APK signature and pinned its certificate in
  `kick/shared/Constants.kt`: `b12320227268c9c37e190b493120a7f6ce83c0e9a761f9213df677b58d095b73`.
  This is a first-import pin, not a comparison against a previously trusted Kick certificate.
- Base APK SHA-256: `d4e58dc6fac60d983608fda6338c489ed8756f55761cb189489dabd22d9544d2`.
- Hermes bundle SHA-256: `a9d911b3f8b640d8e56b7527929a093c2356d97992409c453d167fdf39538d9a`.
- 11 DEX files; `assets/index.android.bundle` is Hermes v99, approximately 12.5 MiB.
  Its SHA-1 footer matches its contents.

`bin/decompile kick 40.32.1` produced Java, smali, resources, Hermes disassembly and
decompiled JavaScript under `~/build/lurk-morphe-patches/kick/40.32.1/`. `bin/scan kick 40.32.1`
provided an initial SDK inventory. Code inspection expanded that inventory; SDK
presence alone does not establish that it transmits data in a particular session.

JADX reported decompilation errors. hermes-dec 0.1.7 warns that v99 is not formally
supported and emitted 4,922 warnings, including unknown environment registers.
Its output contains 46,821 function entries, 570 with zero bytecode length. Do not
treat reconstructed JavaScript as executable source or a zero-length entry as proof
that a feature is absent. The targets below are supported by manifest/resource
inspection, named bytecode instructions and native code where available; exact edits
still need validation against smali/Hermes instructions and runtime behavior.

## Patch-by-patch assessment

| Rumble patch | Kick assessment | Evidence and required change |
| --- | --- | --- |
| **Change app name** | Straightforward | Kick uses `@string/app_name`, defined as `Kick` only in the base `res/values/strings.xml`. Reuse the resource-editing approach with Kick compatibility and defaults. |
| **Lurk icon** | Straightforward | Kick has launcher and round icons, but adaptive XML lives in `mipmap-anydpi-v26`, with foreground/background WebP resources. Rumble's exact file list would fail. Supply Kick artwork and handle split-resource precedence. |
| **Remove tracking permissions** | Straightforward | Four of Rumble's eight permissions are present. Remove those four; replace the Rumble-specific validation and referrer-query assumptions. This reduces tracking access but does not disable all telemetry. |
| **Clone app** | Feasible; broader verification | Rename Kick's package, declared permissions and 13 provider authorities. Rumble's required `com.rumble.provider` bytecode target is absent. Review deep links, token sharing and sign-in under the new package/signature. |
| **Disable analytics** | Strong candidate; new implementation | Firebase event logging, Insider, Datadog, Mux/Datazoom and first-party player telemetry have separate paths. Rumble's single event-repository patch cannot cover them. Preserve callback/Promise completion and distinguish telemetry from playback/session requests. |
| **Disable autoplay** | Strong candidate for feed previews | `preferencesSettingsSlice` defaults `showStreamPreviews` to true and has a toggle. Change that default while respecting stored preferences. Rumble's separate next-video behavior was not established in Kick. |
| **Default video quality** | Strong candidate; new implementation | The player store starts with `selectedQualityGroupPreset: 'auto'`; it supports `higherQuality`, `dataSaver`, `advanced` and user-selected quality. Native IVS exposes quality selection and an adaptive-quality ceiling. Decide whether the patch promises a preferred resolution or only a ceiling. |
| **Hide tipping and Rants** | Good equivalent: hide KICKs/gifting entry points | `KicksShopButton`, `GetKicksButton`, purchase/send screens and gift-subscription buttons are identifiable. Hide entry points without changing balances, purchase authorization or received messages. Rants and Rumble Wallet themselves have no direct equivalent. |
| **Hide Premium upsells** | Good equivalent: hide subscription/gift prompts | Kick exposes `ChannelSubButton`, `ChannelGiftSubButton` and subscription sheets. Target these UI components; keep genuine subscriber-only content indicators. There is no matching Rumble Premium promotion system. |
| **Hide Shorts** | Feasible equivalent: Hide Clips | `BrowseClipsScreen`, `ChannelClipsScreen`, Clips routes and clip-list queries exist. This would hide Kick clips, which are a different content category from Rumble Shorts. Route/tab and browse/category entry points need their own coverage. |
| **Clean share links** | Feasible, currently low benefit | Traced channel/live/VOD/clip share hooks construct clean path URLs. No tracking query was found in these paths. A host-scoped sanitizer could be added to Kick's share boundary if needed; do not blindly remove functional queries from every shared URL. |
| **Block ads** | Research candidate; full removal unproven | Kick has PAL, Amazon MediaTailor sessions, manifest/tracking URL selection and player ad events. Rumble's empty-ad-repository result cannot be reused. Blocking measurement or hiding an ad overlay does not establish that media segments are ad-free. |
| **Block cookie notice** | No matching target established | Rumble's two Ketch entry-point strings are absent from Kick's DEX strings, and no equivalent Ketch notice flow was found. Kick has a personalised-ads preference and SDK consent APIs; those are different targets. |
| **Unlock Premium** | No useful direct equivalent established | Rumble overrides `UserProfile.isPremium`. That DTO is absent. Kick's `useSubscribeToChannel` reads channel info, payment configuration and the signed-in user's channel relationship. Faking a local subscribed value would not establish paid access or subscription benefits. |

## Concrete targets

Paths in this section are relative to `~/build/lurk-morphe-patches/kick/40.32.1/`. Function IDs
identify this exact bundle for investigation; they are not version-stable fingerprints.

### Resources and cloning

`apktool/AndroidManifest.xml` and `apktool/res/values/strings.xml` establish the
label, icons, permissions, providers and update configuration.

The four tracking permissions shared with Rumble are:

```text
com.google.android.gms.permission.AD_ID
android.permission.ACCESS_ADSERVICES_AD_ID
android.permission.ACCESS_ADSERVICES_ATTRIBUTION
com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE
```

Kick does not declare Rumble's `AD_SERVICES_CONFIG`, `READ_PHONE_STATE`, Samsung
store-referrer permission or Huawei store-referrer permission. The existing patch
requires all eight, so merely changing `compatibleWith` would still fail.

Kick declares `com.kick.mobile.SHARE_TOKEN` and
`com.kick.mobile.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. Its exported
`com.kick.mobile.tokenprovider` is protected by the former signature permission;
`expo/modules/kickauthtokenprovider/KickAuthTokenProvider.java` also checks allowed
calling packages. A clone must preserve these restrictions while renaming its own
authority/permission. Sharing authentication with the official broadcaster app
cannot be assumed to work after re-signing. Deep-link schemes include `kick`,
`com.kick.mobile` and `exp+kick-mobile`; verify intent routing with both apps installed.

### Playback preferences

In `hermes/disassembly.hasm` and `hermes/decompiled.js`:

- `preferencesSettingsSlice` initializes `showStreamPreviews: true` and
  `muteStreamPreviews: true`. `toggleShowStreamPreviews` is function **35368**.
  This is a concrete default-setting target that can retain Kick's own toggle.
- `usePlayerStoreIVSModuleSlice` is function **16410**. Its initial object includes
  `selectedQualityGroupPreset: 'auto'`, `autoQualityMode: true` and
  `userSelectedQuality: undefined`.
- `setUserSelectedQuality` (**34162**) updates `autoMaxQuality` from the chosen
  height while keeping adaptive quality enabled. `setSelectedQualityGroupPreset`
  (**34163**) handles `auto`, `higherQuality`, `dataSaver` and `advanced`.
- `jadx/sources/com/kick/mobile/kickivsplayerv2/KickIvsPlayerV2View.java` exposes
  `setQuality(String)`, `setAutoMaxQuality(Integer)` and `setAutoQualityMode(boolean)`.
  A literal resolution and an adaptive upper limit have different behavior.

Changing the global player `autoplay` field is not a verified replacement for
Rumble's next-video default. It could affect intentionally opened streams. Target
the preview preference first and trace any next-video policy separately.

### UI and sharing

Hermes contains these useful component/hook anchors:

| Target | Function ID | Intended use |
| --- | --- | --- |
| `KicksShopButton` | 26415 | Hide chat gift-shop entry point. |
| `GetKicksButton` | 26693 | Hide KICKs purchase entry point. |
| `ChannelSubButton` | 26323 | Hide channel subscription CTA. |
| `ChannelGiftSubButton` | 26307 | Hide gift-subscription CTA. |
| `ChannelSubscribeBottomSheet` | 22554 | Trace subscription sheet entry points. |
| `BrowseClipsScreen` | 26980 | Trace browse Clips UI. |
| `ChannelClipsScreen` | 27776 | Trace channel Clips UI. |
| `useShareStreamLink` | 24095 | Builds live, VOD and clip share payloads. |
| `useShareChannelLink` | 27837 | Builds channel share payloads. |
| `useSubscribeToChannel` | 26320 | Shows why channel subscription state differs from Rumble Premium. |

The traced share payloads use `BASE_URL/channel`, `BASE_URL/channel/videos/id` and
`BASE_URL/channel/clips/id`, passed to the React Native sharing library. This does
not prove every share surface is clean, but makes link cleaning a lower priority.

For UI patches, trace parents as well as components so hiding a button does not leave
an empty row or sheet. Keep navigation routes valid if deep links should still work.

### Analytics and ads

Kick's app-level Hermes `logEvent` wrapper (**14492**) appends current/previous
navigation paths and `app_platform: android_mobile`, then calls Firebase Analytics.
Native integration is through
`io/invertase/firebase/analytics/NativeRNFBTurboAnalytics.java`. Manifest collection
defaults are `firebase_analytics_collection_enabled=true` and
`firebase_analytics_collection_deactivated=false`. Crashlytics' manifest collection
default is already false; runtime changes were not tested.

Other concrete surfaces include:

- `com/useinsider/react/RNInsiderModule.java`: initialization and `tagEvent`.
- Datadog native modules/provider and Hermes tracking configuration.
- `com/kick/mobile/kickivsplayerv2/KickIvsPlayerV2View.java`:
  `initializeMuxAnalyticsListener`, `setMuxAnalyticsConfig`,
  `setDatazoomAnalyticsConfig` and `sendDatazoomAnalyticsEvent`.
- Hermes `postPlayerTelemetry` (**16565**): authenticated POST to
  `/api/v1/stream/{id}/playback` on the mobile subdomain. Despite its name this is
  **playback acquisition**: its response supplies stream URLs and configuration.
  The analytics patch deliberately preserves this call.

FingerprintJS integration also exists, including `RNFingerprintjsProModule` and
`useFingerprintId`. Removing `AD_ID` does not disable this code. (Disable analytics now
covers it with its own opt-in switch; see [Disable analytics](#disable-analytics).)
Likewise, do not remove Pusher/Centrifugo indiscriminately; the package contains chat
transport integration, not just analytics libraries.

`DatazoomAnalyticsManager.java` creates Amazon MediaTailor sessions with optional
tracking URLs and attaches ad-event listeners. PAL handles nonce requests and playback
signals. Hermes `usePlayerStoreAdsSlice` (**16391**) supplies `onAdEvent` (**34139**),
and playback loaders inspect `manifestUrl` and `trackingUrl`.

These establish ad-related integration, but not a tested way to obtain ad-free
media. The next ad investigation should compare actual live/VOD playback responses
and manifests and test both playback and ad delivery. Do not classify disabling PAL,
Datazoom or ad overlays alone as a complete ad blocker. Datazoom's analytics and ad
session handling are coupled, which also matters for the analytics patch.

Live ads, checked on 40.32.3 signed out on an emulator, on one network: the playback response
gave the player a plain IVS channel URL (`*.playback.live-video.net/api/video/v1/...channel.<id>.m3u8`)
and no MediaTailor tracking URL, with PAL nonces both on and off (Disable analytics off and on).
Without a tracking URL no MediaTailor session reports `AD_START`/`AD_END`, so `onAdEvent` and the
player's "Ad" label (`player.controls.ad.label`) can't appear. The IVS SDK's own ad marker,
`AdCue` (start, duration, pod position and count, PRE/MID/POST roll type, tracking URLs), arrives
through `Player.Listener.onCue`, which Kick's listener ignores; on the most-watched English live
stream no cue of any kind arrived in eight minutes. A patch that mutes and covers the player during
a stitched ad break could key on either signal, but neither could be observed. Ads stitched into the
media itself can't be skipped by a client patch, only muted and covered. (Mute stitched live ads, added later and
experimental, keyed on both and on IVS's own ad break events until 40.34; since 40.35, without the IVS player, it keys on
SCTE-35 splices in the stream and MediaTailor's ads; see [Mute stitched live ads](#mute-stitched-live-ads).)

## Shared infrastructure and implementation order

**Account for Expo updates before shipping Hermes edits.** The manifest enables
`expo.modules.updates.ENABLED`, sets checks on launch to `ALWAYS`, and configures a
production Expo update URL/channel. Downloaded JavaScript could supersede patched
embedded code. The native `expo/modules/updates/UpdatesController.java` has an
explicit disabled-controller path. A Kick-specific dependency should ensure the
patched embedded bundle is used, including when an existing install has cached
updates; verify fresh installs and upgrades. Disabling updates also gives up those
over-the-air fixes until the app is repatched.

The local Morphe `hermesPatch` helper checks the Hermes magic, performs byte-pattern
replacements and recalculates the SHA-1 footer. It is not a JavaScript compiler or
semantic fingerprint engine. Its replacement helper edits the first match and pads
shorter replacements. Add explicit version/match-count checks and preserve bytecode
layout; do not globally replace shared strings such as `auto` or `true`.

Rumble's runtime-settings dependency also needs a Kick adapter. The shared Java
settings activity/registry and launcher shortcut can be reused, initialized from
`com.kick.mobile.MainApplication.onCreate`. The Rumble Compose settings-row hook
cannot transfer to React Native. Hermes switches need a native bridge or another
explicit way to read settings; including the shared extension alone does not provide
that connection. (The runtime bundle loader under "Implementation contracts" now
provides it.)

Do not advertise cookie-notice blocking or premium unlocking for Kick on the evidence
available here. Recheck all targets when changing the supported version.

## Workspace result

The original upload was left in place; the verified copy is in `apks/kick/40.32.1/`.
About 1.7 GiB of extracted/decompiled analysis material remains in
`~/build/lurk-morphe-patches/kick/40.32.1/` for implementation follow-up. Temporary resource-split
audit extracts were removed. The resource-split audit found no `app_name` or launcher
icon overrides in the supplied language/density splits.

The original assessment checked the 18 documented Hermes function IDs against
nonempty disassembly entries and covered all 14 Rumble patches. Implementation
details and validation follow.

## Implemented patch set

| Patch | Selected by default | Lurk settings | Behavior |
| --- | --- | --- | --- |
| Change app name | No | None (patch time) | Configurable launcher label; default `Kick Lurk`. |
| Lurk icon | Yes | App icon, Lurk | Adaptive Lurk icon in Kick green, including themed icon. Kick's own icon stays, and the App icon choice switches the launcher to it through two aliases of `MainActivity` ([how it works](rumble.md#app-icon)). |
| Remove tracking permissions | Yes | None (patch time) | Removes the four verified advertising/referrer permissions. |
| Clone app | No | None (patch time) | Separate package, permissions and 13 provider authorities; defaults to `com.kick.mobile.lurk`. |
| Disable analytics | Yes | On; Block device fingerprinting, off | Firebase collection/event bridge, Insider initialization/events/queued jobs, Datadog initialization, Mux/Datazoom and PAL nonce suppression; optionally FingerprintJS Pro. Promise completion is preserved. |
| Disable autoplay | Yes | On | Changes the initial feed-preview preference; saved preferences and Kick's own toggle take precedence. |
| Default video quality | No | On; quality on mobile data, Same as on Wi-Fi | Configurable adaptive default/Auto ceiling (1080p to 160p): the tallest rendition at or below the chosen height, or the lowest one when every rendition is taller. Explicit player selections retain Kick's normal rules. A lower starting ceiling can be set for mobile data. |
| Hide KICKs tipping | Yes | Off | Gift-shop, purchase and leaderboard tipping entry points; received gifts remain. |
| Hide subscription upsells | Yes | Off | Subscribe/gift-subscription prompts, preserving the subscribed badge. |
| Hide Clips | Yes | Off | Browse/channel/category tabs and channel clip rail. Direct playback routes remain. |
| Clean share links | Yes | On | Known campaign/click parameters on Kick URLs only; functional parameters, other hosts and attachments remain. |
| Bypass VOD ad sessions | No | Off (Playback) | Experimental original-VOD-URL fallback. No live-ad removal claim. |
| Mute stitched live ads | Yes | Off (Playback) | Experimental: mutes and covers a live ad break the player reports, until it ends; the ad still plays. Not observed with a real ad. |
| Block update prompts | Yes | On | Kick's forced-update screen and update sheet, and the Play Store version lookup behind them. |
| Hide rating prompt | Yes | On | Kick's automatic "rate the app" prompts. |
| Show deleted messages | Yes | On; Ignore chat clears, on | Moderator-style struck-through deleted, timed-out and banned messages in chat, set inside the chat page so Kick's server sees no change; a moderator's clear keeps the messages. |
| Hide chat highlights | Yes | Ten switches, all off | Pinned messages, polls and predictions, goals, sub and gift messages, host messages, reward redemptions, event and drops banners, pinned KICKs, celebration prompts, the gift leaderboard line. |
| Stay on channel when it hosts | Yes | Off | The host dialog waits for Watch now instead of switching when its countdown ends. |
| Background audio | Yes | On; a second switch for picture-in-picture, off | Audio keeps playing through Kick's own audio service when you leave the app. |
| Normal latency | Yes | Off | Turns off low-latency mode for live streams. |
| Fill screen | Yes | Off | In landscape, 16:9 streams fill a taller phone's screen, cropped top and bottom, instead of showing side bars. |
| Show video stats | Yes | Off | A panel over the player with latency, bitrate, buffer, dropped frames, quality and codecs, refreshed every second. |
| Player gestures | Yes | Off | In landscape, vertical swipes on the left of the video set the brightness, on the right the volume. |
| Refresh stream | Yes | On | Long-press the video to load its stream again; a video picks up where it was. |
| Sleep timer | Yes | Off (choice) | Pauses playback a chosen time after it last started. |
| Default startup tab | Yes | Home (choice) | Opens Kick on Browse or Following instead. |
| Hide Home sections | Yes | Three switches, all off | Featured, recommended streams and categories rows on Home. |
| Show exact counts | Yes | Off | Viewer and follower counts in full (306,112 instead of 306.1K). |
| Hide mature-content warning | Yes | Off | Mature streams open without the 18+ warning when signed out. |
| Seek interval | Yes | Kick's 10 seconds (choice) | 5, 15, 20 or 30-second skips in videos and rewound live streams. |
| Don't save searches | Yes | On | New searches aren't added to the search history. |
| AMOLED black | Yes | Off (choice) | Pure black background, optionally near-black cards and sheets. |
| Third-party emotes | Yes | 7TV emotes, off | The channel's and 7TV's global emotes in live chat. |
| Third-party badges | Yes | 7TV badges, off | The 7TV badge each chatter chose, next to their name in live chat. |
| Chat timestamps | Yes | Off; clock 24-hour | The time next to each chat message, signed out too, as 13:05 or 1:05. |
| Chat text size | Yes | Kick's size; Compact chat, off | Chat text from 12 to 24 px; less space between messages. |
| Chat search | Yes | Off | A search button in chat that shows only the messages from or containing what you type. |
| Chat keywords | Yes | Off; mentions on, vibration off, lists empty | Tints messages that mention you or contain highlight words, optionally vibrating; hides blocked words and users. |
| Anonymous chat | Yes | Off | The chat page opens without the sign-in token and the account, as when signed out; sending chat messages is refused. |
| Lurk in account menu | Yes | On, kept while paused (Advanced) | A Lurk row in the account menu (signed in) that opens Lurk settings. |

The second batch follows one switch policy, the same in all three apps: every patch whose
effect can be decided at run time has a Lurk setting that turns it fully off, and a new
patch with a switch is selected by default while its switch starts off, so a freshly
patched app behaves like stock until you turn something on. The exceptions start on:
lockout protection (Block update prompts, and Lurk in account menu, a way back into the Lurk
screen), nags (Hide rating prompt), local privacy (Don't save searches), and features that match
what the same patch does by default on Twitch (Show deleted messages, Background audio).

There is no cookie-notice or Premium-unlock patch: no corresponding Kick feature
was established. Kick 40.34.0 shows no cookie or consent notice: its only consent code,
`AdsConsentInitializer`, asks OneTrust's mobile API (`mobile-data.onetrust.io/cfw/cmp/v1/banner`) at start
whether a banner applies and, when OneTrust answers that none does (`showBanner` false with Kick's reason code)
and nothing is stored, records the default consent there (`/save-log-consent`, `BANNER_CLOSE`) without drawing
anything. Nothing in the bundle renders a banner, so *Block cookie notice* (Twitch, Rumble) has nothing to hide on
Kick. The VOD patch does not promise removal of ads already stitched
into the source stream. Its generator still completes with an object, allowing
both the VOD and live-rewind consumers to use their existing original-URL fallback.
Live playback authorization and media URLs remain unchanged.

The Lurk settings screen opens from Kick's account menu (tap your profile picture while signed
in) › **Lurk**, from the launcher icon (long-press › **Lurk settings**) and from Android's App info
page for Kick (› **Additional settings in the app**). Signed out, Kick has no account menu: it
sends `/account` to the login screen, so the other two are the ways in. Settings show only the
patches included in that APK. Hermes and SDK-startup switches require a restart;
the screen offers a restart action. The quality height is a patch-time option;
its runtime switch restores Kick's default when disabled.

The settings activity isn't exported. The settings patch adds an exported `activity-alias` of it
that answers only `android.intent.action.APPLICATION_PREFERENCES`, which App info links to, and the
activity reads nothing from the intent that starts it. The launcher shortcut is pushed back to the
top of Kick's shortcuts at every start on Android 11 and newer; some launchers (often on older
Android versions) show no app shortcuts at all, which is what the other two ways in are for.

Hermes patches disable Expo OTA updates, including the controller path that reads
the update database. Native-only combinations leave Expo enabled. Repatch with a
supported new app version to receive JavaScript updates. Every patch that edits Kick's
JavaScript ends its Manager description with the same sentence saying so
(`OTA_UPDATES_OFF` in `kick/shared/KickHermesPatch.kt`), so turning all of their switches off
is not the same as an unpatched Kick: the updates stay off.

## Kick 40.35: the new player

Kick 40.35.4 (versionCode 60006993, Android 12 and later) dropped the Amazon IVS player
(`com.kick.mobile.kickivsplayerv2`, `com.amazonaws.ivs.player`). Its player is now `kick-player-v3`
(`com.kick.mobile.playerv3`), a fork of expo-video on Media3 ExoPlayer playing HLS: a `VideoPlayer` shared object (the
ExoPlayer and its state, run on the main thread) shown by a `VideoView` (an Expo view holding a Media3 `PlayerView`), a
`VideoManager` and a picture-in-picture manager that pause players when Kick goes to the background, and
`KickVideoPlaybackService`, a Media3 media-session service with the now-playing notification. Analytics moved with it:
Mux runs through `MuxStatsSdkMedia3` in a `MuxDataMonitor` the view owns, and Datazoom, MediaTailor sessions and PAL
signals through a `DatazoomMonitor` (`com.kick.mobile.playerv3.datazoom`); PAL nonces come from
`pal.PalNonceGenerator`. Kick's own classes and Media3's keep their names in Kick (R8 doesn't rename them), so the
patches match them by class, method name and signature and record the matches with `Locators.record`.

What each player patch hooks now, with the details in its section:

| Patch | 40.34 (IVS) | 40.35 (kick-player-v3) |
| --- | --- | --- |
| Disable analytics | `initializeMuxAnalyticsListener`, `DatazoomAnalyticsManager.apply`, `PalSDKModuleBridge.generateNonce` | `MuxDataMonitor.setOptions`, `VideoView.setDatazoom`, `PalNonceGenerator.loadNonce` |
| Background audio | `MainActivity.onUserLeaveHint`, `shouldRunAudioService`, `updatePipParams` | `VideoPlayer.getStaysActiveInBackground`, `VideoView.setAutoEnterPiP`, `applyPiPParams` |
| Normal latency | IVS `setLiveLowLatencyEnabled` | `buildKickPlayerV3MediaSource`: the source's live configuration |
| Fill screen | `updateSurfaceViewTransform` (IVS `ResizeMode`) | Media3 `AspectRatioFrameLayout.onMeasure` (resize mode) |
| Show video stats | `handlePlayerStatistics(Player)` | `VideoPlayer.emitTimeUpdate()`, reading the ExoPlayer |
| Player gestures, Refresh stream | `KickIvsPlayerV2View`, `setStreamUrl`, `seekTo` | `VideoView`; the player's `prepare()` with its committed source, ExoPlayer seek |
| Sleep timer | IVS `play`/`pause`/`release`, the view's executor | `onPlayWhenReadyChanged` added to the player's listener, `close()`, ExoPlayer `pause()` |
| Default video quality (mobile data) | `setAutoMaxQuality(Integer)` | `VideoPlayer.setMaxResolution(VideoSize)` |
| Mute stitched live ads | IVS `AdCue`, ad break events, MediaTailor via Datazoom | Media3 timed metadata (SCTE-35), MediaTailor via Datazoom |

The JavaScript also changed: the player store picks a starting `maxResolution` from the stream's tracks instead of
quality presets (Default video quality now edits that reducer), the skip scale holds numbers instead of arrays (Seek
interval), React's compiler memo caches are gone from the host dialog and the subscribe button (Stay on channel, Hide
subscription upsells), the category header's tab list became a separate producer (Hide Clips), and several components
now load their props before their environment (Hide KICKs tipping, Hide chat highlights). The Hermes bytecode is still
v99.

Kick 40.35 also asks a signed-out viewer to sign in for a quality above its 720p default: the picker marks 1080p "Login
required", and picking it opens the sign-in screen. Those two reads of the default stay Kick's. The default/Auto ceiling
Default video quality sets (by the reducer's read) applies signed out too, so a signed-out Auto may play up to the
chosen height, which stock Kick only gives a signed-in account. The patch isn't selected by default.

Checked on 2026-11-18 on the emulator (`emulator-5582`, Android 16, the x86_64 split of APKMirror's four-architecture
bundle), signed out unless said, and signed in with the test account for the account menu, the subscribe buttons and
the KICKs button: the per-patch notes below say what was seen.

### 40.35.7

The target since 2026-11-28 (versionCode 60007005). Every patch applies (`bin/bump kick 40.35.7 --pin`, 40 of 40;
Hermes bytecode 99, same compiler), `bin/verify-hooks`, `bin/test-kick` and the emulator start pass, and
`bin/manager-link kick 40.35.7` reaches APKMirror's release page. Signed-in screens were not looked at on 40.35.7
(no test account on this emulator). What moved from 40.35.4:

- Mux: the monitor and its options are in `playerv3/mux/` now and `MuxDataMonitor.setOptions` takes the options
  alone (the monitor gets its ExoPlayer in the constructor). `sync` still starts Mux only with options that have an
  environment key, so returning from `setOptions` keeps it off as before.
- Block device fingerprinting: Kick moved to Fingerprint's 4.x SDK (`com.fingerprint.android`, React Native module
  `RNFingerprint`). `RNFingerprintModule.getVisitorData(tag, linkedId, timeout, promise)` is its one request; the
  switch rejects the promise with `network_error` / "Network error", the code the module itself uses for the
  SDK's `NetworkError`. `getVisitorIdWithTimeout` is gone.
- Sleep timer: Kick's player listener overrides `onPlayWhenReadyChanged` itself now (it tracks a resume at the
  live edge), so the hand-over to `KickPlayer.onPlayWhenReady` goes at the start of that method instead of into a
  method the patch adds; a version without the override still gets the added method.
- Mute live ads: `MediaTailorAdEventPayload.getDuration()` is the VAST duration text now and the seconds are
  `getDurationInSeconds()`. The bridge used to call `getDuration()D`, which no longer exists and would have failed
  when an ad event arrived; the patch picks the getter that returns a double and fails at patch time without one.
  `PlayerProbe` found this.

### The space above a VOD (issue #106, not patched)

[Issue #106](https://github.com/jordanwoodson/lurk-morphe-patches/issues/106) shows a VOD on 40.35.4 whose video
starts one status-bar height lower than a live stream's on the same phone. It didn't reproduce on 40.35.7 on the
emulator (Android 16, a 136 px cutout inset, signed out), so nothing was patched. What the screens do:

- The stream, VOD and clip routes have the same stack options, and `PlayerStreamScreen` and `VODScreen` both draw
  inside `PlayerScreenManager`. Its animated style (`PlayerScreenManagerTsx1`, readable in the bundle as a worklet's
  source) is the only space above the video: `paddingTop: screenMeasures.top`. `PlayerVideoManager` below it is
  16:9 in portrait. The stream screen has one more child between the two, `StreamEventHeader`; the VOD screen has
  none.
- `screenMeasures` is react-native-safe-area-context's insets and frame (`InsetsUpdater`), turned to match the
  orientation Kick's own store believes in (`InsetsSharedValueUpdater`: when the two disagree it shifts the edges).
- On the emulator the video started at y=136 on a live stream and on a VOD alike: opened from a channel's Videos
  tab, after landscape and back, and with Fill screen, Show video stats and Player gestures on.
- Once, after Lurk's Restart Kick with a link opened while Kick was still starting, the stream screen drew in
  portrait with the landscape insets (no space above the video, 136 px to its left) and stayed that way: the
  transposed insets can go stale. That a stale inset is also what the issue shows is a guess; a fix would need the
  reporter's phone model, Android version and whether it still happens on 40.35.7.

## Second batch

Each entry says what Kick does, what the patch changes and how it was checked. Hermes
switches take effect after **Restart Kick** on the Lurk settings screen; native ones apply
at once. Function names are Kick's own JavaScript names; anonymous functions are found by
the properties they read and the strings they load.

### Disable analytics

What the switch stops, each at its native boundary, with any React Native or Expo promise
settled so the JavaScript awaiting it carries on:

- Firebase Analytics: collection off from the first start (manifest default, then
  `setAnalyticsCollectionEnabled(false)` in `MainApplication.onCreate`), and the event bridge
  (`NativeRNFBTurboAnalytics.logEvent`) resolves without dispatching.
- Insider: `RNInsiderModule.init`, the `InsiderEvent` builder, and the two job services that
  upload queued sessions and events, which report synchronous completion.
- Datadog: both initialization paths (`DdSdkImplementation.initialize`, which resolves its
  promise, and `DdSdkNativeInitialization`). Without the SDK, the view, action, log and trace
  calls Kick's JavaScript keeps making reach Datadog's own no-op objects
  (`GlobalRumMonitor.get` returns `NoOpAdvancedRumMonitor`, `Logger.Builder` on the no-op core
  builds a logger with no Datadog handler), so nothing is queued or sent.
- Mux: the player's `MuxDataMonitor.setOptions` returns at once, so the monitor keeps no options; its `sync`, the only
  place `MuxStatsSdkMedia3` is started, then only releases. (Until 40.34: the IVS view's
  `initializeMuxAnalyticsListener`.)
- Datazoom: the player view's `setDatazoom` returns at once, so the view makes no `DatazoomMonitor`, the only caller of
  `Datazoom.init` and of MediaTailor's sessions and PAL setup; ad clicks and skips then find no monitor. Without a
  MediaTailor session Kick plays the source it already has, as when a session fails. (Until 40.34:
  `DatazoomAnalyticsManager.apply`.)
- Google PAL: the player's `PalNonceGenerator.loadNonce` (`generatePalNonceAsync`) resolves with no nonce; Kick's
  JavaScript reads that as an empty nonce and requests playback without it, without the "PAL failed to load" flag a
  rejection would set. (Until 40.34: `PalSDKModuleBridge.generateNonce`, resolved with Kick's "SDK unavailable".)

Kick's own API requests are not touched, including `postPlayerTelemetry`, the playback request
that returns the stream URLs (and tells Kick what you watch, as any streaming site's playback
request does).

"Block device fingerprinting" (`block_fingerprinting`, off by default) covers FingerprintJS Pro.
Kick configures it with its own proxy endpoint on kick.com. The fingerprint is requested when a
signed-in session starts (`FpjsUserSessionHandler`, tagged with the session type, user ID and
username, cached for a day), when you sign up (its request ID goes with `api/v1/signup/complete`)
and for age assurance (`useCheckAgeAssurance` reports `missing_fpjs_request_id` without one).
The switch makes `getVisitorDataWithTimeout` and `getVisitorIdWithTimeout`, which every call goes
through, reject the way the SDK reports a network error, before the SDK is reached. It starts
off because sign-up and age checks can then fail. It is read on each request (no restart) and
checks that it is registered, so an unreadable settings registry can't turn it on.

Checked: `bin/test-kick` runs the real `logEvent`, Datadog `initialize`, PAL `loadNonce` and
both FingerprintJS methods on ART and checks the promise calls, and Kick's real `MuxDataMonitor.setOptions` and
`VideoView.setDatazoom` with the switch on (nothing kept or made) and off (Kick's code runs); `verify_privacy.py` covers
the switch logic. On the emulator (40.35.4), signed out, on a live channel: with the switch off Kick's player logged its
Mux data (`KickPlayerV3Mux`), with it on nothing from Mux appeared. On the emulator, signed out, Kick started and loaded Home with fingerprinting blocked,
and made no FingerprintJS request at start either way; the signed-in, sign-up and age-check paths
need an account and were checked statically only.

### Block update prompts

Kick's root layout renders `AppUpdateHandler`. On start it compares the remote minimum
version (`mobileAndroidForcedUpdateVersion`) and the suggested-update flags with the
installed version, asks Google Play for the store version, and stores the result. A child
then opens the forced-update screen, which can't be dismissed, after five seconds, or
shows an "update available" sheet. A patched app can't take a Play update, so the patch
returns null from `AppUpdateHandler`: neither prompt shows and the Play lookup doesn't
run. It is a leaf of the root layout with no children, and nothing else calls the check.
Expo's own over-the-air updates are already off whenever Kick's JavaScript is patched.
If Kick's server ever rejects an old version, you won't see Kick's warning: patch a newer
version. Checked: Kick starts and renders Home with the switch on; the forced path can't
be triggered from outside.

### Hide rating prompt

`useAppRating` opens Kick's rating sheet after a won prediction, a number of follows or a
redeemed reward, through `showAppRatingDialog`. That asks the rating store's
`shouldShowAppRating` first (never shown, or more than 120 days ago), and the patch makes
it return false. The developer-settings button that forces the sheet is untouched. The
follow trigger fires on a follow once you have followed ten channels and the app has been open
for an hour in total (`app-session-time`); below that it only counts the follow. Checked on the
emulator with a test account: after ten follows and an hour in the app, the next follow with the
switch on (the default) showed no sheet and left the count at ten, so the trigger fired and was
suppressed; with the switch off and Kick restarted, the next follow opened the "Rate us" sheet.
One more path needs no account: a trigger that fires in landscape persists
`shouldShowAppRatingOnNextPortrait`, and `AppRatingOrientationHandler` opens the sheet on the
next portrait screen through the same check; with that flag set in Kick's AsyncStorage
(`app-rating`), the switch off showed the sheet at start and the switch on didn't.

### Show deleted messages

The app doesn't draw chat messages itself. On the stream screen and on a channel's Chat tab,
`HTMLChatWrapper` opens Kick's chat web page, `https://chat.mobile.kick.com`, in a WebView
and passes it a JSON `config` URL parameter: the chatroom and channel IDs, the viewer's
`userCanModerate`, text size, locale and session headers. The page keeps its own realtime
connection and draws every chat line, including deletions, bans, subs, gifts, hosts and
reward redemptions. The app's own chat store has handlers for the same events
(`handleDeleteChatMessageEvent`, `handleClearChatEvent`, `handleSubscriptionEvent` and
others), but in 40.32.1 and 40.32.3 nothing calls most of them, and the entries it keeps are only drawn
by VOD chat replay. Chat lines are changed through that config, and through a script Lurk runs in the
page (see [Chat page script](#chat-page-script)).

The page shows a removed message according to `userCanModerate`. When it's false, a deleted
message's text becomes "Deleted by a moderator" and a ban or timeout removes the user's
messages. When it's true, the text is struck through with "(Deleted)", "(Timed out)" or
"(Banned)", with Kick's "AI Mod" label and the rules it flagged when its AI moderation
acted, and lines such as "X timed out Y for 10 minutes", "X banned Y" and "X unbanned Y"
appear.

The config is part of the page's address, which Kick's server receives with every chat open,
so the patch doesn't change it. The page reads its config when it loads from
react-native-webview's `window.ReactNativeWebView.injectedObjectJson()` when that function
exists, and from the address only otherwise; Kick's chat WebView sets no injected object, so
stock Kick uses the address. The patch hooks the end of `RNCWebView`'s constructor: with the
switch on, `KickChat` registers `assets/lurk-chat-moderator.js`
(`patches/src/main/resources/kick/chat/moderator-view.js`) on the new view as an androidx.webkit
document-start script (`WebViewCompat.addDocumentStartJavaScript`) limited to
`https://chat.mobile.kick.com`, so it runs in the chat page before any of the page's own
scripts. It reads the address's `config`, sets `userCanModerate` to true and defines
`injectedObjectJson` to return that copy. The address, and so the request Kick's server sees,
keeps the app's value. Gift previews (`preview=true`), a malformed config, a missing bridge
object and an injected object the app provides itself are left alone. The androidx.webkit calls
are bridged at patch time, and the patch fails if Kick's copy of androidx.webkit no longer has
them; an Android System WebView without `DOCUMENT_START_SCRIPT` support (none current) logs a
warning and shows chat as stock. The switch is read when a chat WebView is created, so it applies
to chats opened afterwards, with no restart. No JavaScript in Kick's bundle is edited, so this
patch doesn't turn off Expo's over-the-air updates. (Up to Lurk 1.12, the patch made the config
builder store `true` in the address instead, which Kick's server could see.)

The app's own `userCanModerate`, which its moderation menus read, doesn't change. The page uses
the value for one control too: large (mid and high tier) KICKs gifts in chat get the moderators'
menu with Delete. The page only hands that tap to the app (a `delete-kicks` click message), and
the app's handler calls `deletePinnedItem` only when its chatroom store's own `userCanModerate`
is true, so for anyone else the tap does nothing and no request reaches Kick.

Messages removed before you opened the chat don't come back: history arrives without them.
The page only marks messages it has already drawn. Kick's AI moderation often removes a
message within milliseconds, while it's still waiting in the page's queue, and such a message
then shows as an ordinary one, as in stock Kick.

"Ignore chat clears", the second switch, is on by default as on Twitch. When a moderator
clears the chat, the page empties its message list (`app.innerHTML = ""`, from its
`ChatroomClearEvent` handler); the chat page script makes that one assignment on the list do
nothing, so the messages stay and new ones keep arriving.

Checked on the emulator (Android 16, signed out) on large live channels. Real events: with the
switch on, 43 timeouts in about 20 minutes, a moderator's delete and a permanent ban left the
messages in place, marked "(Timed out)", "(Deleted)" or "(Banned)", with "moderator timed out X"
lines; with it off and Kick restarted, a timeout removed the user's message and added no line,
as in stock. No moderator cleared a chat in 15 minutes across 14 large live channels. So for
clears, and for both states of every event, a test build with WebView debugging on handed
realtime frames in the page's own format (a delete, a permanent ban, a clear, a mid-tier KICKs
gift) to the page's socket, which runs them through Kick's own handlers. With the switches on: the
deleted and the banned user's messages stayed struck through with "(Deleted)" and "(Banned)"
plus "X banned Y", the clear left all messages, and the KICKs gift showed the moderators' menu.
With them off: "Deleted by a moderator", the banned user's messages removed with no line, the
chat emptied (40 lines to none) and no menu, as in stock. The menu's Delete wasn't tapped on
the device; the app's handler (above) ignores it from a non-moderator.

The document-start version was checked the same way on the emulator (Android 16, signed out) on
a live channel with about 30,000 viewers, through the WebView debugger that Kick's release build
leaves on: the loaded address had `"userCanModerate":false`, `injectedObjectJson()` returned the
same config with `true`, and a timeout frame in the page's own Centrifugo format, handed to its
open socket, left the user's two messages struck through with "(Timed out)" and added
"moderator timed out target for 10 minutes". With the switch off and the chat reopened, the page
had no `injectedObjectJson` and the same frame removed the user's message with no line, as in
stock. `tests/kick/test_chat_page.py` runs the script at document start in headless Chrome on a
page that reads its config the way Kick's does, and checks that the request for the page keeps
the app's value.

### Hide chat highlights

| Switch | What it changes | Hidden |
| --- | --- | --- |
| Hide pinned messages | `PinnedMessage` returns null | The message pinned above chat |
| Hide polls and predictions | `PollFloating`, `PredictionBannerView` return null | Poll and prediction cards; a hidden poll can't be voted in |
| Hide goals | `FloatingGoalCard` returns null | The channel goal card |
| Hide sub and gift messages | The sub and gift card callbacks return; the page hides its sub and gift lines | "Just subscribed" and gifted-sub lines in chat, and their cards above it |
| Hide host messages | The host card callback returns; the page hides its host lines | "X is hosting with N viewers", in chat and as a card above it |
| Hide reward redemptions | The page hides its reward lines | "X has redeemed ..." lines in chat |
| Hide event and drops banners | `DropsBanner`, `StreamEventBanner` return null | Drops campaign and "Only on Kick" event banners |
| Hide pinned KICKs | `PinnedKicks` returns null | KICKs gifts pinned above chat |
| Hide celebration prompts | `ConsumingCelebration` returns null | The celebration button in the chat footer |
| Hide leaderboard | `LeaderboardRow` returns null | The line of top gifters between the video and the chat |

The components' parents are ordinary lists and footers, so the space closes up. A new
subscriber, a gift and a host each queue a timed card (`EventBanner`) in the floating stack
above chat, where pinned messages, polls and goals also live. Three anonymous callbacks, which
Kick's realtime listeners call, queue them; they now return at once. The lines for the same
events inside the chat, and reward redemptions, which only appear there, come from Kick's chat
web page (see Show deleted messages); the app's own sub, gift, host and reward handlers are
never called. The chat page script hides those lines by the page's own classes for them
(`subscription-container`, `subgift-container`, `host-container`, `reward-redeem-container`),
so they take no space; the page still receives them. Kick can rename those classes in its page at
any time, and the switches would then silently stop hiding the lines, so the description says so
and the page contract (see [Chat page script](#chat-page-script)) pins them. Pinned KICKs sits here rather than under
Hide KICKs tipping because it shows a gift someone already sent. Checked on the emulator: the
pinned KICKs and prediction cards disappear, and with the sub callbacks returning no sub card
appeared above chat. On a channel with channel-point rewards, all 85 real redemptions in nine
minutes were drawn by the page and hidden. Subs, gifts and hosts were rare during the tests, so
those were handed to the page's socket as realtime frames in a test build (see Show deleted
messages): with the switches on Kick drew each line and it stayed hidden; with them off each
showed, as in stock.

*Hide leaderboard* ([issue #107](https://github.com/jordanwoodson/lurk-morphe-patches/issues/107), off by default) is
about the line of the channel's top KICKs gifters ("1 Kashm15 160, 2 avalolaxxx2 1") that scrolls between the video and
the chat on the stream screen (`PlayerChatContent`) and under the tabs on a channel's Chat tab
(`ChannelChatFloatings`). Both render `LeaderboardRow` first in the list that also holds `PinnedKicks` and the floating
stack. `LeaderboardRow` reads Kick's own preference (`usePreferencesStore(state => state.showLeaderboard)`, on by
default), the channel (`useQuery(ChannelQueries.info(slug)).isLoading`) and `useHasChannelGiftsEnabled`, and returns
null unless gifts are on, the preference is on and the channel has loaded. Kick's switch for that preference, Show
leaderboard, is in the chat settings behind the gear under the chat, and signed out the gear opens the sign-in screen,
so a signed-out viewer can't turn the line off. The patch returns null at the component's entry, the result Kick's own
preference gives, without running its three hooks; the preference itself isn't touched, so with the Lurk switch off
Kick's setting decides as before. Tapping the line is the only way to the leaderboard sheet (`/(bs)/leaderboards`), so
the sheet goes with it.

`verify_interface.py` runs `LeaderboardRow` with its store, queries and `jsx` as doubles (the selector it passes is
Kick's own closure, run on a state object): off, a channel with gifts gets the row, and Kick's preference off, gifts off
or a loading channel get none, as in stock; on, it returns null in each case and calls no hook. Checked on the emulator
(40.35.7, signed out, a live channel with gifts): with the switch off the line showed on the stream screen and on the
channel's Chat tab; with it on and Kick restarted both were gone and the chat started right under the video and the
tabs, with the pinned message and poll cards still floating over it; off again and restarted, the line was back.

### Chat search

*Chat search* ([issue #83](https://github.com/jordanwoodson/lurk-morphe-patches/issues/83), off by default) adds a
search button at the top right of Kick's chat page, from the chat page script (`search` option). It opens a box;
while the box holds text, only the chat lines (`.message-container`) whose sender (`data-sender-username`, or the
`.username` text) or text (`data-original-content`, or `.message-content`) contain it, in any case, stay shown, and
a MutationObserver filters new lines as they arrive. Clearing or closing the box shows every line again. It finds
only the lines the page still holds, not older chat. `tests/kick/test_chat_page.py` checks the button, word and
username matches, new lines, the empty box and closing it. Checked on the emulator, signed out, on a channel's Chat
tab: the button showed above chat, and "pineapple" left only the line containing it.

### Stay on channel when it hosts

When the channel you watch hosts another one, Kick's realtime connection sends
`ChatMoveToSupportedChannelEvent` and `JoinHostDialogContent` shows "X is taking you to watch
another stream" with a countdown (`useCountdown({duration, startOnMount: true, onEnd})`). The
component is mounted with the stream screen; the countdown restarts when an event arrives,
and at zero `onEnd` switches to the hosted channel if you're on a stream, clip or VOD screen.
Watch now doesn't switch by itself: it sets the dialog's `pressed` state, which hides it, and
shows a "taking you to X in N seconds" toast, and the countdown's end does the switching.
Cancel and close clear the event.

The patch sets `startOnMount` to that `pressed` state instead of `true`, so the countdown only
runs after Watch now (`useCountdown` starts it from an effect that depends on `startOnMount`). Until then the dialog
waits, showing the full duration, for Watch now, Cancel or close. The literal's `startOnMount` is a constant, and since
40.35 the component has no memo cache whose bytes the store could take: the options object is made with the short
`NewObjectWithBuffer` form instead of the 10-byte long one, which leaves 4 bytes for a `PutOwnBySlotIdx` of the state
into the `startOnMount` slot right after it. The short form's 16-bit value offset only reaches the first 64 KiB of the
literal buffer, which holds no copy of the object's values (`null, true, null`), so it points at three nulls; the
dialog stores all three slots (duration, startOnMount, onEnd) before it hands the object to `useCountdown`, and nothing
reads it in between. (Until 40.34 the store took the place of the memo cache write after `onEnd`. The first version
returned from `onEnd` instead, which also stopped Watch now from switching.)

`verify_hosting.py` runs the real `JoinHostDialogContent` and `useCountdown` of 40.35.4 with
the emitted edit (waiting, Watch now, Cancel and close, off, consecutive hosts, the route guard, three mutations). The
device check below is from 40.32; a host event couldn't be brought about on 40.35.4. Checked on the emulator with a
test build that hands the app's own realtime module a host event, so the real dialog appears: with the switch off, the countdown ran and switched
channels; with it on, the dialog waited at "Redirect in 10s" for over half a minute, and Watch
now switched once Kick's countdown had run.

### Background audio

Since 40.35 Kick's player (kick-player-v3, see [Kick 40.35: the new player](#kick-4035-the-new-player)) keeps playing
in the background by itself: Kick's main player setup sets the player's `staysActiveInBackground` and
`showNowPlayingNotification`, which start Kick's media-session service (`KickVideoPlaybackService`, a media-playback
foreground service with the now-playing notification). Two places pause players when Kick goes to the background,
`VideoManager.onAppBackgrounded` and the picture-in-picture manager: they leave a player alone when it stays active in
the background, or when its view enters picture-in-picture automatically (React Native's
`startsPictureInPictureAutomatically`, which Kick sets). The system enters picture-in-picture on its own when you
leave (`setAutoEnterEnabled` in the activity's picture-in-picture parameters; Kick 40.35 needs Android 12).

Both places read `staysActiveInBackground` through the player's getter, and the patch hooks it: with Background
audio on (the default), Kick's own value stands, so the behavior is Kick's; with it off, or Lurk paused, the player
pauses when you leave, unless it goes into picture-in-picture, which is what a switched-off Background audio did
before 40.35. "No automatic picture-in-picture" turns the auto-enter off in both places Kick has it: the view's own
flag (`VideoView.setAutoEnterPiP`, read when the view is made, so it applies to players opened afterwards), which
Kick's pause logic reads, and the activity's parameters (`PictureInPictureUtilsKt.applyPiPParams`). Kick's own
picture-in-picture button enters it directly and keeps working; closing the window pauses, as in stock.

Checked on the emulator (Android 16), signed out, on a live channel, from the media session state, the audio
playback state and the services: with the defaults, Home opened picture-in-picture and kept playing with
`KickVideoPlaybackService` in the foreground, as in stock; with automatic picture-in-picture off, Home left no window
and the stream kept playing, still playing a minute later, with the service in the foreground; with Background audio
off as well, Home paused the player (media session PAUSED, audio track paused). `verify_player.py` covers both
decisions. (Before the second hook, Kick's pause logic still saw the view's auto-enter flag and kept a player playing
with Background audio off: that is why the switch goes in at the view too.)

### Normal latency

Kick's low-latency mode is the live configuration its JavaScript gives a live stream's source while its remote flag
`lowLatencyLivestream` is on (the default: `{enabled: true, targetOffsetFromLive: 2}`): a 2-second target offset from
the live edge for Media3 (`MediaItem.LiveConfiguration`) and, through `LowLatencyHlsPlaylistParserFactory`, a rewrite
of the HLS playlist that plays its prefetch segments. The source's Media3 item and HLS source are built in
`DataSourceUtilsKt.buildKickPlayerV3MediaSource(Context, VideoSource)`; the patch hooks its start and, with
`normal_latency` on, clears the source's `liveConfiguration` (a public field of Kick's `VideoSource` record, through a
bridge). Media3 then keeps the distance the playlist asks for, as Kick does when its flag is off. It applies to
streams loaded afterwards (Refresh stream reloads one).

Checked on the emulator, signed out, on a large live channel, with Show video stats: off, the latency line read 3.4 to
3.8 s; on, after a long press reloaded the stream (the log said `normal latency: low-latency mode off`), it read 18.8 s
with 12.8 s of buffer. So the switch adds about 15 seconds there, more than the "few seconds" the IVS player's mode
did; the patch description says so. `verify_player.py` checks the decision.

### Fill screen

Kick's player view (`VideoView`) holds a Media3 `PlayerView`, whose video frame (`AspectRatioFrameLayout`) sizes the
video by its resize mode while measuring. Kick never sets a content fit, so the mode stays FIT. The patch hooks
`AspectRatioFrameLayout.onMeasure` where it reads the mode, after it has compared the video's width / height with its
own: `KickPlayer.resizeMode` gets the mode and both ratios. While `fill_screen` is on, in landscape, outside
picture-in-picture, it hands back ZOOM when FIT would leave bars at the sides of a video wider than tall: the video
fills the width and its top and bottom are cropped (a 16:9 stream on a 20:9 screen loses a fifth of its height). A
player next to the chat, which FIT letterboxes, and vertical videos keep FIT. Media3 inflates the PlayerView with the
application context, so the activity (for the picture-in-picture check) is found through the first ancestor made with
one, Kick's own view. The frame measures again on every layout, so the switch applies the next time the player is laid
out (rotating, showing or hiding the chat) with no restart, and portrait goes back to FIT. Media3's names are kept in
Kick, and Kick has no other `AspectRatioFrameLayout`.

Checked: `verify_player.py` (run by `bin/test-host`) covers the decision table, and `bin/test-kick` measures Media3's
real frame with the hook on ART (`BundleProbe`): in a 2000x900 frame a 16:9 video is 1600x900 with the switch off and
2000x1125 on; portrait, a vertical video (506x900) and an 800x720 frame next to the chat (800x450) keep FIT. On the
emulator (1600x720 in landscape), signed out, on a live channel in fullscreen with the chat hidden, the stream filled the
whole 1464x720 player, cropped top and bottom, with the switch on.

### Show video stats

Kick's player sends React Native a time update from its interval clock (`IntervalUpdateClock`, a main-thread handler)
at the interval Kick's player setup sets, once a second, whether it plays or not. The patch hooks the start of
`VideoPlayer.emitTimeUpdate()`: with `video_stats` on, `KickStats` reads what the Media3 ExoPlayer keeps, through the
public names Kick's copy of Media3 keeps (bridges hand it the player view and the ExoPlayer): the live offset
(`getCurrentLiveOffset`, live streams only), the video format's average bitrate (else its bitrate) and the network
estimate of Media3's shared bandwidth meter (`DefaultBandwidthMeter.getSingletonInstance`, which Kick's ExoPlayer uses as
it is built without one of its own), the buffered duration, the video decoder's dropped, rendered and skipped frames,
the format's frame rate and size and the video and audio codecs. It draws them as before: white monospace lines on a
translucent box in the player view's `ViewOverlay`, over the video and under Kick's React Native controls, so it never
takes a touch. The switch is read at every update, so the panel appears within a second of turning it on and goes at
the next update after turning it off; while it is off the hook returns before reading anything. Recorded videos show no
latency line.

Checked on the emulator, signed out, on a live channel with about 33,000 viewers: the panel showed a latency of 3.3 to
3.8 s, 1.43 Mbps (network 5 to 150 Mbps), 4.0 s of buffer, 7 of 698 frames dropped at 30 fps, 480p at 852x480 and
`avc1.4D401F, mp4a.40.2`; on a VOD it showed no latency line. `bin/test-kick` runs Kick's real `emitTimeUpdate` on ART
(`PlayerProbe`) with a stand-in ExoPlayer and Media3's own `Format` and `DecoderCounters`: the six expected lines with
the switch on, drawn in the top left corner only, Kick's own code still running after the hook, nothing read from the
player while off, a player that throws tolerated, and the panel removed once the switch is off.

### Player gestures

The same gestures as on Rumble, under the same key (`player_gestures`, off by default): in landscape, a vertical
swipe on the left third of the video sets the window's brightness, on the right third the media volume, with a
"Brightness 80%" or "Volume 47%" label in the middle of the screen. Kick's player controls are React Native views
laid over its native player view (`VideoView`; `KickIvsPlayerV2View` until 40.34), and they take the touches, so no view of the player can
see a swipe first. The touch is taken where it enters the app instead: `MainActivity` has no `dispatchTouchEvent`
of its own, and the patch adds one that asks `KickTouch.dispatch` first and otherwise calls its superclass's, as
Rumble's does. The patch hands `KickTouch` the player view's class (found as the class of its
`setVideoPlayer(VideoPlayer)`), and a touch counts only when it starts on a shown
instance of it that is at least half the window wide, between its top 15% (the minimize, cast and settings
buttons) and bottom 20% (the seek bar), outside picture-in-picture and TalkBack. The touch down always reaches
Kick; it becomes a swipe only once it moves past the touch slop and more than twice as far vertically as
sideways, and then Kick gets a cancel and Lurk the rest of the touch. Taps, a second finger (pinch to zoom),
sideways drags and the middle third of the video stay Kick's, which keeps Kick's own vertical swipe there (in
fullscreen it leaves fullscreen). The brightness is the window's own, so it doesn't change the system setting,
and it goes back to the system's at the first touch after leaving landscape, or, where the app stays in
landscape (a tablet, a foldable, a phone locked to it), at the first touch with no player at least half the
window wide on screen; before, the override stayed on the app's window there for as long as it ran. A swipe
starts from the system's brightness as a share of the setting's range on the device
(`config_screenBrightnessSettingMaximum`, 255 on stock Android), so on builds with a larger range it no longer
jumps to 100% (`ScreenBrightness`, shared with Rumble and Twitch). The patch fails if `MainActivity`
ever gets a `dispatchTouchEvent` of its own.

Checked: `tests/kick/test_touch.py` (in `bin/test-host`) runs the production `KickTouch` on the JVM with a window
double: which touches it takes and which it leaves to Kick (off, unregistered, the middle, the edges, the chat
column, portrait, picture-in-picture, TalkBack, a small or hidden player, a sideways drag, two fingers), the
single cancel, the volume and brightness it sets, the brightness handed back in portrait and, in landscape,
once the player is gone or shrunk, and a swipe from half of a 4095 brightness range. On the emulator
(Android 16, 1600x720 in landscape), signed out, on a live channel in fullscreen with the chat beside the player:
with the switch on, a swipe up on the right of the video raised the media volume from 7 to 14 of 15 and a swipe
down lowered it to 7, a swipe up on the left set the window's brightness override to 0.82, a swipe in the middle
left both alone and let Kick leave fullscreen, and the first tap back in portrait cleared the override; with the
switch off (no restart), the same swipes changed neither and Kick's own swipe left fullscreen. On 40.35.4, in
fullscreen with the chat hidden, a swipe up on the right raised the media volume from 7 to 15, a swipe down lowered it
to 6, and a swipe on the left set the window's brightness override (0.86).

### Refresh stream

The same switch as on Twitch and Rumble (`refresh_stream`, on by default). Kick's player keeps the source React Native
last loaded (its committed source) and loads a source through `prepare()`, with it set as the player's uncommitted one:
`prepare()` builds the Media3 source with Kick's own data source, headers and live configuration and hands it to the
ExoPlayer. A long press on the video (the area Player gestures uses, in either orientation, outside picture-in-picture
and TalkBack: the touch held within the touch slop for Android's long-press timeout) loads the committed source again
that way. The getter is private, so the patch adds a method to Kick's player (`lurkReload`) that does it; the bridges
reach the player through the view's `getVideoPlayer()`. Kick's live addresses carry a playback token that expires after
about ten minutes, but its channels don't require it (checked on 2026-11-15), so the reload works however long the
stream has been open. A stream that isn't live (Media3's `isCurrentMediaItemLive()` false, with a known duration) then
seeks back to the second it was at; a live stream loads at the live edge. Kick's own touch gets a cancel; a haptic tick
and a "Refreshing stream" label say it happened. The touch comes in through the same `MainActivity.dispatchTouchEvent`
as Player gestures.

Checked: `tests/kick/test_touch.py` runs `KickTouch` with the four bridges swapped for recorders, and `bin/test-kick`
runs the real bridges on ART (`PlayerProbe`): a video's duration and position from the ExoPlayer, none for a live
stream or a view without a player, and the seek. On the emulator (Android 16), signed out, with Show video stats on: on a
live channel a long press logged `refresh stream: reloaded (duration null)` (the duration and position are
in a Debug logging line since; the always-on line is only `refresh stream: reloaded`), the dropped-frame counter restarted (14 of
4455 to 0 of 92) and the stream kept playing; on a VOD it logged `reloaded at 82 s` and playback went on from there
(the media session's position read 77.7 s before and 85.7 s a few seconds after). A stream that was really stuck wasn't
seen.

### Mute stitched live ads

Experimental, off by default, and not seen working on a real ad: none reached a signed-out session (see the live ads
notes under [Analytics and ads](#analytics-and-ads)). Kick 40.35 dropped the IVS player, and with it the two signals the
patch had from IVS (its `AdCue` and its ad break events). Kick's new player can learn of a stitched ad break two ways,
and the patch listens to both:

- Timed metadata in the stream. Media3 hands the ID3, EMSG and SCTE-35 entries it finds in the segments to the player's
  listeners (`Player.Listener.onMetadata`); Kick's listener keeps the empty default, and the patch adds one that hands
  the player's view and the metadata to `KickAds`. An SCTE-35 splice insert out of the network (Media3's
  `SpliceInsertCommand`) starts a break for its break duration, its return ends it, and a cancelled one is ignored.
  Other entries are logged once per kind with Debug logging on: Kick's live streams (Amazon IVS) carry ID3 frames in
  every segment (`TRCK`, `TDEN`, `TDTG`, `TOFN`, `TSSE` and a `TXXX` "segmentmetadata" with `"cmd":"ld_lat_data"`
  latency data), none of them about ads.
- The ads of a MediaTailor session. The player view's Datazoom monitor keeps one when the playback response carries a
  MediaTailor tracking URL and a PAL nonce, and hands its ad events (`adStart`, `adProgress`, `adEnd`) to the view's
  callback, the lambda `setDatazoom$lambda$1(VideoView, MediaTailorAdEventPayload)`: `adStart` starts a break for the
  ad's duration, `adEnd` ends it 1.5 s later unless the next ad of the pod starts. With Disable analytics on (its
  default), which stops Datazoom, this signal never comes.

A break mutes the player through its own `setMuted` (React Native's mute, so the controls follow) and sets the view's
foreground to opaque black with "Ad break" in the middle. `setMuted` itself is hooked: `KickAds` remembers the mute
React Native last asked for, keeps the player muted when Kick asks for sound during a break, and restores that request at
the end. A break ends when its time is up, when the splice returns or the last MediaTailor ad ends, or when the player
loads another stream (`prepare`) or is released (`close`), or the view gets another player. Its time: the splice's
break duration, a MediaTailor ad's, else 30 s; at most 4 minutes, plus 2 s. With the switch off nothing starts, and a
break already running still ends. The ad keeps playing for its full length; this only silences and hides it.

Checked with synthetic signals only. `PlayerProbe` (run by `bin/test-kick`) makes Media3 `SpliceInsertCommand` and
`EventMessage` entries and Kick's own `MediaTailorAdEventPayload` and feeds them to Kick's real player listener (the
added `onMetadata`) and the view's MediaTailor callback on ART, with the player's real `setMuted`: off, a splice changes
nothing; on, other metadata and a cancelled splice change nothing; a splice mutes and covers at once, Kick's own unmute
during the break doesn't reach the player, and both come back when its time is up and not before; a splice's return and
another stream end a break at once; MediaTailor's `adStart` and `adEnd` do what they should; a player Kick had muted
stays muted afterwards; turning the switch off during a break still ends it. On the emulator, signed out, with the
switch and Debug logging on, the listener received the IVS ID3 frames above on a large live channel and no ad signal of
any kind.

### Sleep timer

Every start or resume of a player, from React Native, the media notification or a headset, sets its ExoPlayer's
`playWhenReady`, and a pause clears it; Media3 tells the player's listeners (`onPlayWhenReadyChanged`). Kick's listener
keeps the empty default; the patch adds one that hands the player to `KickPlayer.onPlayWhenReady`, which arms the
shared sleep timer on a start and stops tracking the player on a pause, and calls `KickPlayer.onStop` first thing in
the player's `close()`. Buffering doesn't change `playWhenReady`, so a stream that stalls doesn't restart the timer.
When the timer fires it pauses each started player the way Kick's own pause does (its ExoPlayer's `pause()`, on the main
thread, where Kick's player runs), so the controls show Play and the media notification follows; a notice says the
timer paused playback. The IVS player's command queue, and the expiry guard Lurk put on it, are gone with it.

Checked: `tests/shared/test_sleep_timer.py` runs the real `SleepTimer` and `KickPlayer` on a virtual clock (expiry,
a stopped player, a resume arming it again, a change of the chosen time), and `tests/kick/verify_sleep_timer.py`
(run by `bin/test-kick-hermes`) checks the emitted listener method, the `close()` hook and the pause bridge. On the
emulator, signed out, with the timer set to one minute through the settings file (the screen offers 15 minutes and
more): a live stream started at 11:51:48 was paused at 11:52:48 (`sleep timer: paused 1 player`, the media session
PAUSED and Kick's controls showing Play).

### Default video quality

Kick's player store starts every stream, and goes back to it on Auto, through `setDefaultMaxResolution`: it reduces
the player's `availableVideoTracks` to the tallest one no taller than `PlayerConfig.settings.defaultMaxAutoQualityHeight`
(720) and makes that track's size the player's `maxResolution`, which the native player turns into Media3's
`setMaxVideoSize`. The patch rewrites the reducer, the closure `setDefaultMaxResolution` creates: the chain that reads
the default (the closure's environment, `PlayerConfig`, `settings`, the read) becomes, in the same 25 bytes, the chosen
height and two more comparisons, so the reducer keeps the tallest track no taller than the height and, when every track
is taller, the lowest one. Its jumps land on Kick's own comparisons and on the new size; nothing else in the function
moves. Every live stream and VOD checked had 1080, 720, 480, 360 and 160 renditions (clips have one), so 240p starts
at 160p.

Stock Kick sets no ceiling at all when every track is taller than its default: the reduce keeps its `{width: 0, height:
0}` start, `setDefaultMaxResolution` returns without a size, and the stream plays uncapped. Before the fallback a chosen
height below every track did the same. Kick 40.34 and earlier passed the height to IVS's `setAutoMaxQuality`, which
applied only a rendition of exactly that height (`findQualityByHeight`), so there 240p, which Kick doesn't have, played
uncapped (issue #91).

Checked on 2026-11-19 on the emulator (`emulator-5580`, the four-architecture bundle), signed out, with the video stats
panel: at 240p and at 160p a live stream (tracks 1080, 720, 480, 360, 160) started at 160p (284x160), picking 480p
played 480p and Auto went back to 160p; a single-rendition 1080p clip now gets its only track as the ceiling. At 1080p
the starting ceiling is 1920x1080 (on mobile data with "Quality on mobile data" at 360p it logged `starting ceiling
1080 -> 360` and played 360p). On Wi-Fi the emulator's adaptive choice stayed at 480p, as it did after picking 720p
in a VOD, so 1080p playback itself wasn't seen there.

### Quality on mobile data

Part of Default video quality. Kick's player store sets the player's `maxResolution` (a video size) for every ceiling:
the starting one and Auto (`setDefaultMaxResolution`: the tallest video track no taller than the default ceiling) and a
picked quality (`setUserSelectedMaxResolution`). The patch hooks the start of `VideoPlayer.setMaxResolution(VideoSize)`.
On a metered network the choice caps a starting ceiling: none, the tallest track up to Kick's 720, or the track the
patched reducer picks for the patch's own height (the tallest up to it, or the lowest when every track is taller),
worked out from Kick's own track list (`getAvailableVideoTracks`; Media3's own tracks can't be read there, as React
Native sets the ceiling on its own thread). The capped size keeps the ceiling's shape. Any other size is a pick and
passes through, and Kick's stored values aren't changed. Picking exactly the starting track on mobile data can't be
told apart from a start and is capped too. It applies when the ceiling is next set (a stream load), not on a network
change mid-stream.

Checked: `verify_player.py` covers the decision table with Kick-shaped track lists. On the emulator with Wi-Fi off (on
its metered cellular network), "Quality on mobile data" at 360p and Default video quality at 1080p, a live stream
logged `quality on mobile data: starting ceiling 1080 -> 360` and played at 360p (640x360).

### Default startup tab

Kick is an Expo Router app: links go through `Linking.getInitialURL()`, which reads the
activity's intent when its action is VIEW. Its link mapper already turns
`https://kick.com/browse` into Browse and `https://kick.com/following` into Following. On a
fresh start from the launcher (no saved state, no link), the patch makes the launch intent
such a link before `MainActivity.onCreate` reads it. Links, notifications and restored
activities keep their own intent, and since the activity is `singleTask`, returning to a
running Kick keeps the current screen.

### Show exact counts

Kick's JavaScript writes every viewer and follower count through its own Expo module,
`requireNativeModule('KickIntlFormatter').formatNumber(number, locale, compact)` (for example in
`useFollowersCount`). Kick leaves `compact` unset, and the native
`KickIntlFormatterModule.formatNumber` treats anything but `false` as compact: a
`CompactDecimalFormat` with one decimal ("306.1K"). The patch hooks the start of that method: with
the switch on, `compact` becomes `false`, so the module's own plain formatter writes the number in
full with the locale's grouping ("306,112"). The module caches a formatter per locale and mode,
so the switch applies to the next count drawn, with no restart, and no JavaScript is edited.
Checked: `bin/test-kick` runs Kick's real formatter on ART (306112 gives "306.1K" off and "306,112"
on, also when Kick asks for compact explicitly); on the emulator, Browse's category viewer counts
went from "299.6K" to "297,116".

### Hide mature-content warning

A mature stream shows "18+ Mature Content Warning" over the player (the `MatureContent`
component), with Cancel and "I am 18+", also signed out. "I am 18+" calls the preferences
store's `setIsOver18(true)`. Whether the warning shows depends on `useIsOver18()`, which returns
the signed-in account's own `is_over_18`, or else that preference, read through the selector
`state => state.isOver18`. The patch makes only that selector return true (`returnAtEntry`,
found as the one function reading `isOver18`, and checked to be exactly LoadParam, GetById,
Ret): signed out, mature streams open as if you had answered "I am 18+"; signed in, the
account's age decides as before, and Kick's age-assurance checks (`useAgeProtectedContent`) are
not touched. The stored preference doesn't change. Restart-gated, like every Hermes switch.

Checked on the emulator, signed out, with Kick's data cleared: on a mature live channel the
warning showed with the switch off and "I am 18+" then played the stream; with the switch on and
Kick restarted, the same stream played with no warning. `verify_interface.py` runs the edited
selector (true when on, the stored value when off).

The same channel showed Subscribe and gift buttons signed out, which also checked Hide
subscription upsells on the device: with its switch on both disappear and Follow fills the row.

### Hide Home sections

`HomePageIndex` renders `FeaturedStreamsRow`, `RecommendedStreamsRow` and `CategoriesRow`,
then the sections Kick's server configures. Each row loads its own data and shows its own
loading placeholder, so returning null removes it and its placeholder; the server
sections move up. The recommended row only shows when signed in.

### Seek interval

Kick's player config holds `controls.skip.scale = {livestream: 60, vod: 10, 'live-vod': 10, clip: 10}`, one object
literal whose four integers are one run in the literal buffer (until 40.34 the values were arrays). The `vod` and
`live-vod` integers sit next to each other and nothing else reads their bytes, so a choice edit rewrites the two
values. The live-edge value shares its bytes with an unrelated literal, and the clip value stays. Checked on the
emulator: with 30 seconds chosen, a VOD's skip buttons read 30 and one tap forward moved the position from 39.2 s to
71.6 s.

### Don't save searches

The search-history store's `addHistoryEntry` prepends each query. It returns at its
opening guard instead, so nothing is added; removing a saved search still works. The store
is saved together with the sign-in tokens, so the patch doesn't clear it natively, and
searches saved before stay until you remove them.

### AMOLED black

Kick is dark only. Its `Colors.surface.default` object holds `highest` `#1C1E20`, `base`
`#141517` and `lowest` `#090A0B`. Hermes stores strings overlapping each other (`'#141517'`
shares bytes with `'1'`, `'17'` and others), so the colours aren't edited in place: the
object's string IDs in the literal buffer are swapped for existing strings. "Black
background" makes `lowest` `#000000`; "Black background and surfaces" also makes `base`
`#0B0B0C`, one step above black, so cards and sheets still stand out. `highest` (raised
elements and borders) stays. `MainActivity.onCreate` also sets the window background,
seen during transitions, to black. The splash screen, drawn before any app code runs,
stays Kick's `#090A0B`, and colours hardcoded in components stay as they are.

### Lurk in account menu

Kick's account menu (`AccountScreen`, the screen your profile picture opens) is React Native, so a
new row can't be added the way Rumble's is: Hermes edits keep their length, and nothing can be
inserted. The menu already ends with a row nobody but Kick staff sees: `AccountMenuItem` with
`href: '/dev-settings'`, icon `terminal`, label `t('account.items.settings.message')` ("Developer
settings") and `testID: 'Account-Menu-Dev-Settings'`, drawn only when the account's roles include a
staff role. The patch turns that row into the Lurk row:

- the role check's `JmpFalse` becomes a `Mov` of the tested register onto itself, so the row is
  drawn for every signed-in account;
- `LoadConstString key; Call2 t(key)` for the label becomes `LoadConstStringLongIndex` of the row's
  testID string and a `Mov` of that register onto itself, so the label skips the translation;
- the href's string ID in the literal buffer becomes the ID of a string that reads `lurk://settings`.

Hermes has no spare string, and strings can't be added, so two are rewritten in the string table
(`HermesBundle.rewriteString`: the first bytes in the string storage and the length byte of the
string's table entry). The row's own testID becomes "Lurk", which the label now loads too, and "Enter
valid JSON." becomes `lurk://settings`; that message belongs to the value check of the developer
feature-flag screen, which only the replaced row opened. A string can only be rewritten when it is no
identifier (property name), function name, object key or string-switch case, shares no storage byte
with another string (Hermes packs strings into each other: `'/dev-settings'` is the end of a route
file's name, so the href's own string can't be changed), and is loaded and read exactly where the
patch expects.

Tapping the row runs expo-router's `Link`: `lurk://settings` has a URL scheme, so expo-router hands it
to `Linking.openURL` instead of navigating. The patch hooks the start of React Native's
`IntentModule.openURL`: `Settings.openLink` opens Lurk settings for exactly that link and the promise
resolves with true; any other link goes on to Android as before. No activity declares the `lurk`
scheme, so other apps can't use it and nothing else in Kick opens it.

The patch is separate from the hidden settings patch because of what Hermes edits cost: like every
JavaScript patch it turns off Kick's over-the-air JavaScript updates, and putting it in the settings
patch would turn them off for native-only selections too. It is selected by default (the default
selection already edits Kick's JavaScript) and its switch starts on and stays on while Lurk is
paused, as it is a way back into the screen; turning it off takes a restart, after which the row is
Kick's staff-only row again.

Checked: `bin/test-kick-hermes` runs the edited `AccountScreen` code from the role check for an
account without staff roles (`verify_interface.py`): on, it draws an `AccountMenuItem` labelled Lurk
with href `lurk://settings`, which expo-router's external-link test accepts; off, nothing, as in stock.
`verify_literals.py` decodes every string with the switch on and off: exactly the two strings change.
`bin/test-kick` runs Kick's real, patched `IntentModule.openURL` on ART (`SettingsLinkProbe`): Lurk's
link starts the settings activity and resolves the promise; another link reaches React Native's own
code. On the emulator the patched Kick starts and runs, and the switch shows under Advanced. On 40.35.4, signed in
with the test account, the account menu ended with the Lurk row (after Legal policies, before the Kick logo and Log
out), and tapping it opened Lurk settings.

### Chat page script

The switches that change chat lines (Ignore chat clears, Hide sub and gift messages, Hide host
messages, Hide reward redemptions, Chat keywords, Chat timestamps, Chat text size and 7TV emotes) work inside
Kick's chat page, since
that is where the lines are drawn. Any patch with one of them adds a hook to react-native-webview's
`RNCWebViewClient.onPageStarted` and `onPageFinished`, after their super calls. For a page on
`chat.mobile.kick.com`, other than the single-gift KICKs preview (`preview=true`),
`KickChat` evaluates the script (`patches/src/main/resources/kick/chat/chat-page.js`, copied
into the APK as `assets/lurk-chat.js`) with the switches that are on, and logs what it did.
With none on, nothing is evaluated. At page start the WebView can still be showing the
previous document, so the script runs at both, checks the page's host and applies itself once
per page. It only adds a style rule, replaces the list's `innerHTML` setter and observes the
list for new messages; everything else on the page is Kick's. With Show deleted messages on, it
also reports, once the page has loaded, whether the moderator view script ran ("moderator view"
or "no moderator view" in the `lurk` log).

What the scripts rely on in Kick's page is pinned in `tests/kick/chat-page-contract.json`: the
class names the live page uses (from its stylesheet and the classes its script adds, tests or
writes), the script's name and hash at capture, and a yes/no for each behavior a patch needs (the
list, a clear through `innerHTML`, the config read through `injectedObjectJson` first, the
moderator view, the timestamp and text size functions). It holds names only, none of Kick's code.
`python3 -I tests/kick/refresh_chat_page_contract.py --check` compares the live page with it and
fails when something Lurk needs is gone; without `--check` it rewrites the file (and still fails
on a missing item), so a refresh shows in the diff what Kick changed. `test_chat_page.py` checks
offline, in `bin/test-host`, that every class selector in `chat-page.js`, the moderator view
script and `KickChat` is one the captured page uses. The capture of 2026-10-22
(`/assets/index-C_aD-CUl.js`) has 72 classes and every required item. The page is served by Kick and
can change at any time: the script then does nothing for what it no longer finds, and Lurk
can't check it at patch time. `tests/kick/test_chat_page.py` runs it in headless Chrome on a
copy of the page's structure.

### Chat timestamps and Chat text size

Kick's chat page styles its lines from custom properties on `<body>` that its own code sets inline
from the app's chat settings: `--timestamps-display` (each line already has a `.timestamp`, shown
through it), `--chatroom-font-size` (text, emotes and badges scale with it) and `--message-gap`
(between lines). Kick's own chat settings menu has "Show timestamps" and "Text size", but tapping
it signed out opened the sign-in screen on the emulator. With Chat timestamps on, the chat page
script adds a stylesheet rule holding `--timestamps-display: inline !important`; Chat text size
holds `--chatroom-font-size` at the chosen 12 to 24 px, and Compact chat sets `--message-gap` to 0,
the line height to 1.3 and each line's vertical padding to 1 px. An author `!important` rule beats
the page's inline values, so the result doesn't depend on when the page applies its settings, and
while set, Lurk's choice wins over Kick's own. They apply to chats opened afterwards. The page
contract pins the three properties in the live page's stylesheet.

Checked on the emulator, signed out, on a live channel: with the switches on and 20 px chosen, the
page's own `--timestamps-display` was `none` while the timestamps showed, the message text measured
20 px, the list's row gap 0 and the line padding 1 px; off, the page's values applied.
`test_chat_page.py` checks the same on a page with Kick's rules, including the page setting its own
values afterwards, and `bin/test-kick-chat` checks the options KickChat passes on ART.

"Chat timestamps clock" (`chat_timestamp_format`, Twitch's key, values and default: `0` for 24-hour, 13:05, `1` for
12-hour, 1:05) applies while Chat timestamps is on, as on Twitch. Kick's page writes each line's time with
`toLocaleTimeString(locale, {hour: '2-digit', minute: '2-digit'})` in its config's locale: "01:05 PM" in English,
"13:05" in German, "01:05 م" in Arabic. The chat page script reads the hour and minute back from that text
through a table of every minute of a day written the same way, in the same locale (`window.locale`, else the config's,
else the page's default `en`), and writes them as Twitch does: `H:mm` or `h:mm`, without a period marker, as Twitch's
native chat (`SimpleDateFormat` with its `H:mm`, or Lurk's `h:mm`) and its React Native chat show them. Lines already
on the page are rewritten when the script runs and new ones as they arrive. Text the table doesn't know, or that two
minutes of the day share, stays as Kick wrote it. The page contract pins the page's call (`code:timestamp-format`).
`KickChat` passes the choice as the `clock` option only while Chat timestamps is on; it applies to chats opened
afterwards. `test_chat_page.py` checks the rewrite in headless Chrome (English 12-hour text to 24-hour and 12-hour,
later lines, a German page, and nothing without Chat timestamps), and `bin/test-kick-chat` the option on ART. On the
emulator, signed out, on a live channel with Chat timestamps on: the 12-hour clock showed 5:51 and, with the chat
reopened, the 24-hour clock 17:51 for the history and 17:53 for new lines.

### Chat keywords

The same lists and matching as on Twitch and Rumble (`ChatFilter`, keys `chat_keywords`,
`chat_highlight_mentions`, `chat_highlight_words`, `chat_highlight_vibrate`, `chat_blocked_words`,
`chat_blocked_users`): blocked users and words hide a message, a mention of you or a highlight word
tints it, whole words in any case, blocks first. Kick's chat page draws every line, and each line
element carries its sender (`data-sender-username`, `data-sender-slug`), its text as sent
(`data-original-content`) and its ID. With the switch on, the chat page script sends the lines
already shown and each new one (batched every 50 ms, at most 200 a batch) to the app through
react-native-webview's bridge, the way the 7TV catalog goes. `KickChat` takes only messages from
the chat page's origin with the page's generation token, matches each line with `ChatFilter`, and
answers through `evaluateJavascript` with the lines to tint (Kick green, a 16% background and a
left bar) or hide (`display: none`). Blocked users match the name shown or the kick.com handle.
Mentions use the signed-in account from the page's config (`selfUser`); your own messages never
count. "Vibrate on highlights" vibrates once per highlighted line, at most every three seconds,
through `ChatFilter.vibrate` (Kick declares `VIBRATE`). Nothing leaves the phone. The answer comes
after the page has drawn the line, so a hidden line can show for a moment. The bridge hooks
(`RNCWebView.onMessage`, `destroy`) live in the chat page patch and are shared with 7TV.

Checked on the emulator, signed out, on a live channel with about 40,000 viewers: with "o" blocked
and "e, kkk" highlighted, lines containing the word "o" had `display: none`, lines with "e" or "kkk"
and no "o" had the tint, others were unchanged, and the system recorded a 120 ms vibration from Kick.
Mentions need an account and were checked on ART only: `bin/test-kick-chat` runs the real `KickChat`
and `ChatFilter` with a batch from a page whose config names a signed-in user (blocked by name and
by handle, blocked word, mention, own message, highlight words and phrases, a malformed ID, a stale
generation and a foreign origin), and `test_chat_page.py` checks the page side in headless Chrome.

### Chat parity with Twitch

`tests/kick/test_chat_parity.py` (run by `bin/test-kick-hermes`; it needs no APK or device, only a JDK and Node.js)
checks that Chat keywords and Chat timestamps give the same result on Kick as on Twitch for the same input. On the
JVM it compiles the production `ChatFilter`, `KickChat`, `TwitchChatKeywords`, `TwitchChat` and `TwitchContext`
against small Android doubles, opens a Kick chat page through `KickChat.onPage` and hands it Chat keywords batches the
way the page script sends them, and asks `TwitchChatKeywords.classify`, which Twitch's native and React Native chats
both use, about the same messages with the same lists. 24 messages, with mentions on and off, cover mentions of the
account (by login or name and by display name or kick.com handle; your own messages never count), highlight words and
phrases, blocked words and users (`@` and case ignored), case folding beyond ASCII, whole-word matching and blocks
winning over highlights; all 48 verdicts are the expected ones on both apps. Twitch's login and display name stand for
Kick's name shown in chat and kick.com handle. For timestamps it formats six moments with Twitch's native pattern
(`TwitchChat.timestampPattern` applied to Twitch's own `H:mm`) and Twitch's React Native 12-hour clock (`chat.js`), and
runs Lurk's real chat page script in Node over pages whose times Kick wrote in English, British English, German,
French, Japanese and Arabic: each clock gives the same text everywhere. One difference is by design and not checked as
parity: Kick also hides a blocked user by kick.com handle, which Twitch, matching the login only, has no counterpart
for.

### Anonymous chat

The chat page's config (see [Show deleted messages](#show-deleted-messages)) is built by an anonymous function in
`HTMLChatWrapper`, found as the one that reads `getRequestBaseHeaders` and `searchParams` and loads
`https://chat.mobile.kick.com`. Besides the chatroom and the chat settings it carries three things from the app:
`headers`, from `getRequestBaseHeaders()`, which are the app's fixed request headers (`Cache-Control`, Kick's
`User-Agent`, `x-app-platform`, `x-app-version`, `x-kick-app` and a constant `x-req-trace`) and nothing about the
account; `token`, the secure store's sign-in token; and `selfUser`, `{id, slug, username}`, built only when there is
an account. The page keeps the token (`setToken`) and sends it as a Bearer token on its `authenticated` requests: the
realtime connection and channel tokens (`/api/v1/realtime/auth/connection` and `/channel`) and Pusher's
`/broadcasting/auth`, so its connection to Kick's chat is the account's. The config is in the page's address, so the
token and the account also reach `chat.mobile.kick.com` with every chat open.

With `chat_anonymous` on, two instructions of the config builder load undefined instead: the token's store into the
literal (its slot keeps the literal's `null`) and the account's load before the `selfUser` branch (the branch then
leaves `selfUser` undefined, which `JSON.stringify` drops). That is the config a signed-out app builds; `headers` and
everything else stay. The edit is one 8-byte window, found by its instructions (the token slot's store on the
literal, the environment load the `JmpFalse` tests, and the `selfUser` store it jumps to), not by register numbers.
It is a Hermes switch, so it applies after a restart.

Sending is disabled with it, as on Twitch: the app sends chat itself, signed in, through its own API, which would put
your name in the chat you read as a guest. `KickHttp`, the OkHttp interceptor that every React Native client gets from
`OkHttpClientProvider.createClientBuilder()` (shared with 7TV emotes), refuses `POST` requests to Kick's
`/api/v2/messages/send/{chatroom}` (messages, replies and quick emotes) and
`/api/v2/chatrooms/{id}/celebrations/{id}/action` (which can post a celebration message) with an `IOException`, before
they reach the network. React Native's fetch then rejects as on a lost connection and Kick's send handler gets
an error. Its `errorHandler` (`useSendChatMessageHandlers`) has a message for each of Kick's API errors
(`ErrorWithCode`, made from an error response's `status.message`) and, for anything else, shows "We encountered an
issue sending your message. Please retry." and puts the text back in the input; a rejected fetch is one of those. That
message doesn't say why ([issue #110](https://github.com/jordanwoodson/lurk-morphe-patches/issues/110) shows it; which
switches that reporter had on isn't known), so `KickHttp` also shows a toast, "Anonymous chat is on: sending is
disabled", the words Rumble's Anonymous chat uses, at most once in two seconds. Read from the bundle and run on the
JVM (`tests/kick/test_http.py`); not seen in the app, since sending needs an account. The interceptor is added when
Kick builds its clients at start, so this also applies after a restart, together with the config edit. Mentions of you
aren't highlighted while it's on, by Kick's page or by Chat keywords, since both take your name from `selfUser`.

What it doesn't change: the app's own realtime connection, which subscribes to the channel's chatroom events for the
stream screen (hosting, subs and gifts) and authenticates with the account, and the player's playback request
(`postPlayerTelemetry`, which returns the stream URLs), both still identify you to Kick. Whether Kick's chatter list
comes from the chat page's connection, and so leaves you off it, couldn't be checked: there is no Kick account to
look at the list with, so the signed-in effect is known from the code only, and the description says so.

Checked: `verify_chat_config.py` (run by `bin/test-kick-hermes`) executes the config builder from its object literal
to `JSON.stringify` with the APK's edit off and on: off, the config carries the token, `selfUser` and the headers; on,
the token is `null`, `selfUser` absent, the headers and every other value unchanged, and the JSON holds neither the
token nor the account, as the stock code builds it signed out. `bin/test-kick-chat` runs the real `KickHttp` on ART:
with the switch on it refuses message, reply and celebration posts on `kick.com` and its subdomains without calling
the network, and passes a `GET` of the same path, other `POST`s, other hosts and the playback request; off, no
interceptor is added. On the emulator, signed out, on a live channel with about 130,000 viewers: with the switch on and
Kick restarted (37 Hermes edits selected), chat loaded and drew new messages, and the page's config, read through the
WebView debugger, was the same as with the switch off (`token` null, no `selfUser`), as a signed-out app's is.

### Third-party emotes

"7TV emotes" (`emotes_7tv`) starts off and requires restart. Enabling it adds channel
and global emotes to messages, the existing native picker and native `:query`
autocomplete. A channel alias wins over a global alias; native Kick names win in the
picker so name-only native callbacks remain unambiguous. Selecting 7TV inserts the raw
word in the existing draft at its UTF-16 selection, preserving replies and stock send
handling. It requires the authenticated session and the current native composer's
committed `editable` permission/rules prop. It never sends a message itself.

The page independently fetches globals and the channel owner's set from 7tv.io. Each
request has a 10-second header/body deadline, a 2 MiB response limit and at most three
transient attempts; 429 honors a capped Retry-After. Successful globals render while
owner lookup stalls. Failed or malformed refreshes retain the last valid catalog. Authoritative no-set responses
and omitted empty emote vectors clear the removed entries and reconcile set subscriptions. The owner's Kick
user ID comes from the same Kick response the app already received for the channel (`KickHttp`), so the page
never asks Kick itself; a channel whose owner the app hasn't seen gets globals only. Kick 40.34.0's stream screen
asks only for the channel info (`/api/v2/channels/{slug}/info`), which has no `user_id`; its owner's
`profile_pic` lives at `https://files.kick.com/images/user/{user ID}/profile_image/...`, so `KickChat` reads the
ID from that address when the response has no `user_id` (four channels checked against their full responses).
Before, a chat opened from the stream screen got globals only; on the emulator, a live channel opened from its
channel page now loads its 270 channel emotes next to the 45 globals (the page's `sevenTvCount`). Native channel lookup maps
hold at most 256 entries.

Active-set and emote-data zero-width flags layer over the adjacent emote, including a
native Kick image; layers never cross text, links, newlines or messages. A standalone
overlay renders normally. Live refresh restores only Lurk-owned nodes and preserves
existing native/link handlers. Catalog changes update existing messages and native
suggestions without replacing draft/reply state.

The feature subscribes to current set IDs at **wss://events.7tv.io/v3**, debounces
validated set updates into refetches, watches heartbeats, and reconnects with capped
backoff (at most eight attempts per burst). Visible pages revalidate every five minutes
to find changed channel sets. Hidden pages abort requests and close sockets; page
teardown cancels observers, timers, sockets and fetches. Provider GETs omit cookies and
referrers; images use no-referrer. 7TV receives the channel owner's Kick ID, set IDs and
normal request IP metadata; it receives no Kick credentials or chat draft. Because the
lookup repeats every five minutes and the socket stays open while a chat is visible, 7TV can
tell from your IP address which channels you watch and for how long; the patch description and
the switch say so. Images load from **cdn.7tv.app**. With the patch excluded or the switch off, Lurk makes no provider
requests. 7TV paints are not included; 7TV badges are their own switch (Third-party badges).

The WebView sends only bounded catalog snapshots for its current native document token
and channel. Native validation strips unknown fields, rejects foreign origins/stale
documents and allows only 7TV CDN emote URLs. Input-ref reset/remount retires the native
catalog generation; a fresh page association is required before augmentation resumes.
Pagehide and native WebView destruction invalidate only that page’s authority. The stock WebView bridge continues to
handle ordinary messages. A separately compiled HBC99 bootstrap extends chatRoomStore,
ImageCacheV2.getImage and the existing picker/autocomplete actions. Module IDs come
from unique export/Metro registration signatures in the hash-locked stock bundle.
Native images use Kick's cache. Exact `files.kick.com` and `files.cdn.kick.com` image
requests are mapped to 7TV. Static requests use `2x_static.webp` for animated sources;
naturally static sources retain `2x.webp`. The native section supplies Kick's supported
globe tab icon and an accessible 7TV label.

Builds compile committed `patches/src/main/runtime/{kick,twitch}/*.js` through
`bin/lib/compile-hermes.py`, using official mise-managed `hermes-compiler` packages
`260318099.0.4` (HBC99) and `250829098.0.19` (HBC98). The packages have no executable shim;
the script resolves their package location with Node and verifies package provenance,
compiler version and emitted header. Generated resource metadata records source,
compiler-binary and bytecode SHA-256. Gradle regenerates resources and removes obsolete
outputs; CI installs the same pins before host checks and build. No generated HBC is
checked in. The reusable Java loader validates metadata and queues the compiled bundle
after either main-loader branch, retaining only weak runtime references cleared on
destroy.

`tests/kick/test_chat_page.py` executes the real page script in offline Chrome;
`test_composer.js` is a boundary fixture, not proof of the native UI.
`test_page_lifecycle.js` drives the production page function with controlled provider
responses and timers to verify authoritative removals, sequence-gap refetch, heartbeat
expiry, retry exhaustion, set-ID resubscription and disposal. `bin/test-kick-modules <stock index.android.bundle>` checks the pinned HBC export/registration discovery, and `bin/test-kick-catalog` exercises
the APK's Java data validator on ART. Actual runtime loader ordering, image rendering,
composer insertion and sourceURL preservation are checked separately in the target app.
The emulator smoke rendered the native 7TV picker and suggestions, inserted raw words
into a middle-of-draft selection and proved its native caret by subsequent typing. It
uses the documented ARM translation workaround, so it is not physical-phone UI proof.
Insertion uses the pinned AndroidTextInput Commands.setTextAndSelection with the current
host event counter, followed by stock draft/selection setters. Text and caret change
atomically, so the later native span replacement preserves the caret's distance from
the new end. There is no delayed correction to overwrite later user movement. Authenticated
send correctness requires a separately authorized send test.

**Sending** (looked at for [issue #110](https://github.com/jordanwoodson/lurk-morphe-patches/issues/110)). Kick's
send (`useSendChatMessage`) passes the draft through `parseChatMessageToAPI(text, allowedEmotes)`, which turns every
`:name:` whose name is an allowed emote's into `[emote:<id>:<name>]` and leaves any other `:name:` as typed; its KICKs
gift message does the same. `allowedEmotes` is also what the `:query` autocomplete lists, so it holds the 7TV entries,
whose IDs are Lurk's (`lurk7tv_<7TV id>`). Picking a 7TV emote types the plain word, but a `:name:` typed by hand that
names one would have left as `[emote:lurk7tv_…:name]`, an emote Kick doesn't have. The compiled bootstrap therefore
wraps `fetch`, which Kick's `APIRequest.send` reads from the global object at each call: a text body holding such a
token is sent with the token replaced by the plain word, and every other request passes through with its own
arguments. Kick's emotes and emojis (`:emojiAngry:` in the issue's screenshot) aren't touched, with 7TV on or off: the
merge keeps every native entry of `emotes` and `allowedEmotes` and only appends. Kick shows its own copy of a sent
message until the server's arrives; in that copy a hand-typed 7TV `:name:` is still Kick's token, so it can show a
missing image for that moment. `test_composer.js` runs Kick's parser rule on the merged list and checks what the
wrapped `fetch` passes on; what Kick's server answered to the old token isn't known (no account to send with).

### Third-party badges

"7TV badges" (`badges_7tv`, Twitch's key, off by default, applies after a restart) shows the 7TV badge each chatter
chose after Kick's own badges, before the name. Of the badge sources Twitch has, only 7TV knows Kick accounts:
FrankerFaceZ and Chatterino list Twitch user IDs and pronouns.alejo.io looks up Twitch logins, so Kick has no
switches for them. 7TV publishes no list of badge holders. Its event service (`wss://events.7tv.io/v3`) pushes, for
a channel, the badge each chatter there chose (an `entitlement` whose user lists their linked accounts, the Kick one
as `platform: "KICK"` with the Kick user ID) and each badge's images (a `cosmetic`), which is how 7TV's browser
extension learns them; for Kick the channel is named by its owner's Kick user ID. Subscribing to `cosmetic.*` and
`entitlement.*` with `{platform: "KICK", ctx: "channel", id: <owner>}` for 40 s delivered six badges and their
holders on a large channel (xQc) and two on a 5,000-viewer one (2026-11-15).

The chat page script does it all (`sevenTvBadges` in `chat-page.js`): one socket, the same heartbeat watchdog and
capped reconnects as the 7TV emotes socket, closed while the page is hidden and at teardown. A badge's image is
the largest file up to 3x from its `//cdn.7tv.app/badge/<id>` host, the still copy when it's animated, as on
Twitch; any other host or file name is refused. Each chat line carries its sender's Kick user ID
(`data-sender-id`, pinned in the page contract), and its `.user-wrapper` holds the timestamp, Kick's badges and
the `.username`; the badge goes in as one more `<img class="badge">` before the name, on lines already shown, on
new ones and when a holder's badge arrives, changes or is removed later. At most 20,000 holders and 2,000 badges
are kept per page. `KickChat` passes `sevenTvBadges` and the owner (`sevenTvUser`, from `KickHttp` as for 7TV
emotes; see there for the channel info response) to the script; KickHttp, which learns the owner, is added to
Kick's HTTP clients while either 7TV switch is on, when they are built at start, hence the restart. Without a
known owner nothing connects. 7TV learns the channel's owner and the viewer's IP address while the chat is open,
nothing about the account or the chatters on screen, and no chatter is looked up; images load from
`cdn.7tv.app` with no referrer.

Checked: `tests/kick/test_chat_page.py` (headless Chrome, in `bin/test-host`) runs the script with a stand-in event
socket: the two subscriptions, no HTTP lookups, a holder whose badge isn't defined yet, the badge's place and file,
new lines, a changed and a removed badge, refused hosts and file names, teardown without reconnects and nothing
without an owner. `bin/test-kick-chat` checks on ART that `KickChat` passes the switch and the owner without turning
on 7TV emotes. On the emulator, signed out, with only 7TV badges on and Kick restarted, on a live channel with about
5,000 viewers: the page reported `7tv badges 1820952` (the owner, read from the channel info response), and through
the WebView debugger its socket had received one badge (a Christmas 2024 gifter badge) and its holder within a
minute. That holder didn't chat while it was watched (about six minutes), so a copy of one of the page's own chat
lines with the holder's Kick ID as sender was added to the list: it got the badge between the timestamp and the
name, at Kick's badge size, with its image loaded from cdn.7tv.app (54 px wide, `3x_static.webp`). With the switch
off and Kick restarted, the page reported no badges and opened no badge socket. A real chat line from a badge holder
on the device was not seen.

## Implementation contracts and verification

The Hermes helper accepts only the pinned v99 bundle SHA-256, parses its function
and string tables, requires unique targets and rejects overlapping or unequal-length
edits. The official Morphe `hermesPatch` performs the actual replacements and footer
update. A generated manifest (`assets/lurk-hermes.json`, format 2) records each edit's
original bytes and, for a switch, its replacement and default, or, for a choice, the
bytes each choice value writes and the value the APK ships with. The native
bundle loader takes a settings snapshot. When every setting is at its patch-time
default it loads the embedded asset as is and deletes any earlier private copy and its
sidecar; otherwise it verifies the embedded hash, chooses ranges from the snapshot, refreshes
SHA-1 and atomically writes an app-private bundle (`code_cache/lurk-kick.hbc`), then a
sidecar (`lurk-kick.json`) with the embedded bundle's SHA-256, the snapshot, and the private
copy's length and SHA-256. A later start with the same embedded bundle and the same snapshot
reuses the private copy once its length and SHA-256 still match, instead of reading, editing
and writing 12 MB again (on the emulator: about 110 ms to build, 30 to 60 ms to reuse); any
difference builds it again. Turning every switch off and every choice to 0 reconstructs the
original bundle byte for byte; reloading in the same process keeps the original snapshot. On
a manifest/file error it logs and uses embedded defaults. `bin/test-kick` checks the reuse,
the rebuild for a changed setting, a changed copy and another embedded bundle, and the
cleanup at defaults on ART.

The edit helpers, all equal-length and fail-closed. They are `patches/shared/hermes/HermesBundle.kt`,
the class Twitch's bundle goes through too; `kick/shared/Hermes.kt` only names Kick's bytecode
version (v99, `HermesFormat.V99`) and bundle, under the names the Kick patches import. So the byte
patterns Twitch's patches use (`findWild`, `functionsWith`, `requireConstantKept`) are there for
Kick's as well.

- Every bytecode edit, whatever made it, passes `requireSafeEdit`. It must start and end on
  instruction boundaries, its replacement must decode to whole instructions whose own jumps land
  on instructions, and nothing outside it may lead into its changed bytes: no jump, no switch
  case or default, and no try range or handler of the function's exception table. That would run
  the replacement from its middle or from the Unreachable (`0x00`) padding that aborts the
  process, so it is refused at patch time. A landing point inside the edited window is fine when
  the bytes from it to the window's end are the original's, or the bytes from the window's start
  up to it are: in both cases what runs from there is what the edit means to run. Edits in one
  function are also checked against each other, together when they share a setting and in any
  combination when they don't. Switch cases come from the jump tables, which v99 writes right
  after a function's declared bytecode, at the next 4-byte boundary: `UIntSwitchImm` has one
  32-bit offset per value from its min to its max, `StringSwitchImm` a (string ID, offset) pair
  per case, both counted from the switch. The exception table follows the function's large
  header (36 bytes in v99): a start, end and handler offset per try range.
- `returnNull` / `returnAtEntry`: return null, undefined or false as a function's first
  instruction. `returnAtEntry` takes any prologue of environment, global, parameter and
  property loads, decoded with the v99 instruction lengths; both refuse a function that
  branches into the replaced bytes.
- `skipGuard`: a handler's opening `if (!event) return;` jump becomes a `Mov` of the
  tested register onto itself, so the handler always returns before doing anything.
- `dataChoice`: values in the literal buffer that array and object literals read, as a
  choice. Hermes shares value bytes between literals, so each edit
  names the literals allowed to read its bytes and fails if any other literal does. Their
  replacement window is grown until its original bytes are unique in the bundle.
- `dataSwitch`: a literal-buffer edit like `dataChoice`, as a switch; the same reader check.
- `rewriteString`: makes a string read a shorter ASCII text while a switch is on (its storage bytes
  and the length in its table entry). Refused unless the string is no identifier, function name,
  object key or string-switch case, shares no storage byte with another string, and is loaded and
  read only where the patch says. `verify_literals.py` decodes every string with each switch on and
  requires exactly the expected ones to change. See Lurk in account menu.
- `functionUsing`: selects an anonymous function by the properties it reads and the
  strings it loads, rather than by bytes that embed build-local string IDs.
- Edits only one patch needs live in that patch: Disable autoplay rewrites
  `preferencesSettingsSlice` with `replaceBody` (its body size and offsets are pinned, so any
  change fails the patch), and Hide subscription upsells finds `ChannelSubButton`'s unsubscribed
  path from the `subscription` read and the forward `JmpTrue` (or `JmpTrueLong`) on its register: the
  instructions after the jump become `return null`. Default video quality rewrites the environment chain to the
  track reducer's default read with `replaceInstructions`, after checking the comparisons around it by register flow;
  its new jumps land only on Kick's instructions after the chain. Opcodes are named in `HermesOp`.
- `closures` / `closureUsing`: the functions a named function creates with `CreateClosure`, for anonymous producers
  and callbacks (Hide Clips' category list, Default video quality's track reducer).
- `shortLiteralOffset` / `shortNullsOffset`: a value-buffer offset below 64 KiB for the short `NewObjectWithBuffer`
  form, a copy of given values or a single-byte run of nulls (Stay on channel).
- `objectKeys`: an object literal's property names, read from the bundle's shape table in
  slot order, so an edit can find the slot a named property is stored in.
- `literals` / `slotArrays`: every array and object literal instruction with the value
  bytes it reads, and the array literals stored into an object's slots right after it is
  made. Literal edits find their values through these, not through buffer offsets.
- `sequence`, `reads`, `creates`, `getById`: one run of instructions matched by opcode,
  property, object keys and register flow, and a `GetById` pattern built with this bundle's
  string ID. Shape numbers, literal offsets and string IDs change in every Kick release;
  these keep the registers and code shape exact without pinning those numbers.

Verification tools retained in this repository. The ones that need no device run together:

```sh
bin/decompile kick                       # once per Kick version: the stock bundle and decode
bin/test-kick-hermes "$MORPHE_WORK/out/kick-<version>-patched.apk"
ANDROID_SERIAL=emulator-5580 bin/test-kick "$MORPHE_WORK/out/kick-<version>-patched.apk"
ANDROID_SERIAL=emulator-5580 bin/test-kick-chat "$MORPHE_WORK/out/kick-<version>-patched.apk"
```

Probes that call Kick's own methods take their names from the patched APK where they can: `kickMatch`
records the method each fingerprint matched as `kick.match.<fingerprint>` (`kick.match.insider_event`),
the patches record what else they need with `Locators.record` (`patches/shared/Locators.kt`), and the
settings patch writes the records into `assets/lurk/locators.json`. Kick also records the Disable
analytics hooks (`kick.disable_analytics.firebase_log_event`, `datadog_initialize`,
`pal_generate_nonce`, `insider_session_upload_job`, `insider_amplification_job`,
`fingerprintjs_visitor_data`, `fingerprintjs_visitor_id`, each a full method reference) and Fill
screen's video frame measure (`kick.fill_screen.video_frame_measure`) and the player's Mux and Datazoom options
(`kick.disable_analytics.mux_options`, `datazoom_options`), which `BundleProbe` runs on ART, the player hooks
`PlayerProbe` runs (`kick.video_stats.time_update`, `kick.mute_live_ads.player_listener`, `media_tailor_event`), and the
Metro module IDs the 7TV composer found
(`kick.third_party_emotes.module_store`, `module_images`, `module_session`, `module_host`,
`module_input`), which `bin/test-kick-modules <stock bundle> <patched.apk>` compares with a fresh
discovery. While an APK has no locator file, both fall back to the names and IDs written in the
probe, and say so. Kick's own classes keep their names (R8 doesn't rename them), so today this
mostly protects against library renames and Metro renumbering.

`bin/test-kick-hermes` runs `verify_sources.py`, `test_hermes.py`, `verify_literals.py`,
`verify_interface.py`, `verify_hosting.py`, `verify_chat_config.py`, `verify_quality.py`, `HermesProbe.kt`,
`verify_player.py`, `verify_privacy.py`, `test_chat_parity.py`,
`verify_sleep_timer.py` and `verify_analytics_jobs.py`, and skips (saying so) the ones for patches
the APK doesn't have; patch with `-e "Default video quality"` to include the quality check. The
stock bundle's hash and the Kick version come from the patch sources (`tests/kick/pins.py`), so a
version bump edits them in `Hermes.kt` and `Constants.kt` only.

- `tests/kick/verify_resources.py`: actual decoded resource/manifest assertions,
  including signature-protected token sharing, intact internet permission and
  (`--analytics`) Firebase Analytics starting disabled.
- `tests/kick/HermesProbe.kt`: actual-bundle parsing, negative controls for every
  helper, uniqueness, overlap rejection, preview literals, unique literal windows and
  exact restoration. It decodes every function of the bundle and requires every jump and
  switch case (19 `UIntSwitchImm` and 117 `StringSwitchImm` in 40.34.0 and 40.35.4, 20 and 116 in
  40.35.7) to land on an instruction boundary and every try range of the exception tables (6079 in
  40.35.7) to start and end on one with a `Catch` as its handler, and checks that an edit whose
  changed bytes span a jump's, a switch case's or an exception handler's landing point is refused
  while the same window changed only after it is accepted. It runs on the JVM, compiled with
  `patches/shared/hermes/` and `kick/shared/Hermes.kt`.
- `tests/kick/test_hermes.py`: independent instruction/branch decoding of emitted
  edits; all-on, all-off, each switch alone and each choice value (plus 0 and an
  unknown value); SHA checks.
- `tests/kick/verify_literals.py`: for literal-buffer edits, decodes every function and
  requires that only the intended array/object literals read the edited bytes, and that
  every choice value keeps each literal's tags, count and length. For string-table edits it
  decodes every string with each switch on and requires exactly the expected strings to change,
  none of them an identifier. `test_hermes.py` runs it.
- `bin/test-kick`: first checks with `tests/verify_extension_calls.py` that Kick's code
  calls every extension method in `tests/kick/expected-hooks.txt` (the default selection's
  hooks), so an injected call Morphe dropped fails the run; then executes the injected Java
  loader on Android, checking defaults, process snapshots, independent switches, the exact
  bytes of each choice value, exact stock restoration and the reuse of the private copy;
  invokes the two Insider job guards and checks synchronous completion without SDK dispatch. A second probe,
  `PlayerProbe`, runs the player hooks in a fresh process with Kick's real player classes and Media3's, and a
  stand-in ExoPlayer (Show video stats, Mute stitched live ads, Refresh stream's bridges). A third, `SettingsLinkProbe`, calls React Native's
  patched `IntentModule.openURL` with Lurk's link and another one (Lurk in account menu).
  Hand-written invokes in the Kick patches either use `/range`, copy a parameter into low
  locals first (Datadog's `initialize`, whose promise is `v11` today) or call
  `requireLowRegisters`, so a later Kick version with more locals fails at patch time instead
  of losing the call.
- `tests/kick/verify_privacy.py`: production share/PAL helpers with boundary doubles,
  including host spoofing, functional parameters, switch isolation and the opt-in
  fingerprinting block.
- `tests/kick/verify_interface.py`: executes the emitted Interface edits, off and on, in a
  small interpreter with boundary doubles: the Browse and channel tab lists lose Clips with no
  hole and Chat moves up, the category header keeps Live only, the PopularClipsRow element
  becomes null, ChannelSubButton returns null only on its unsubscribed path, the tipping, gift,
  leaderboard, Home row and update components return null at entry, and the AMOLED surface
  object holds each choice's colours with its other values unchanged. For Hide leaderboard it runs
  `LeaderboardRow` itself: Kick's row and Kick's own reasons for drawing none when off, null and no
  hook call when on. It also shows that the
  registers Hide Clips overwrites with undefined hold undefined there in stock code; the patch
  checks the same at patch time (every instruction naming the register first must load
  undefined or return it).
- `tests/kick/verify_quality.py`: finds every read of the default ceiling, checks the patch edits only the chain to
  the one in `setDefaultMaxResolution`'s track reducer (the quality picker's two sign-in gates keep 720), and runs that
  reducer: 720 stock (none when every track is taller), and patched the chosen height in every track order, the next
  one down without it, the lowest track when every one is taller.
- `tests/kick/verify_analytics_jobs.py`: compares actual decoded job methods with
  stock, including unchanged instructions, branches and exception handlers when off.
- `tests/kick/test_chat_page.py`: the chat page script in headless Chrome, offline, on a copy
  of the page's structure: host guard, one application per page, hidden lines, ignored
  clears (with a control), 7TV words in old and new messages, global emotes only without a known
  owner (and no request to Kick), and no referrer or cookies on its requests (with a control).
- `tests/kick/verify_player.py`: production `KickPlayer` with boundary doubles: the
  mobile-data ceiling's decision table (without a Default video quality height, at 1080, and
  at 160 on a stream whose every track is taller), normal latency and the background audio decisions.

The combined APK was built and patched with all twelve patches. Its resource,
signature and alignment checks passed. Native-only and Clips-only combinations
passed and registered exactly their selected settings. Rumble still patched with
the shared extension, and its profile/entity integration probe passed.

Runtime tests use the existing Android emulator. Both stock Kick and the patched
clone initially fail in SoLoader because the x86 emulator's direct-APK loader searches
for x86 libraries while this upload supplies ARM libraries. Extracting the original
ARM libraries into each test install's native-library directory allows startup through
the emulator's existing translation layer. This workaround changes only the emulator;
it is not shipped in a patch or APK. The apps coexist, the patched bundle executes,
Home/Browse/channel screens open, and the Lurk screen/shortcut is registered. Browse
and channel tabs show the intended Clips removal, and Videos navigation works.
Public live playback and incoming chat were exercised with analytics and interface
patches enabled. The final combined asset has 25 edits across 20 functions and six
independent Hermes switches; the native sharing/analytics switches are separate.
The visible Hide Clips switch and Restart Kick action were exercised: the process
restarted, its private bundle matched the selected bytes exactly, and Browse's Clips
tab returned. The launcher shortcut points to the non-exported settings activity; App info reaches
it through the alias, which answers only APPLICATION_PREFERENCES.

These tests do not establish zero telemetry from the first process instruction.
Firebase's content provider initializes before the application collection hook, so
Disable analytics also sets the manifest's `firebase_analytics_collection_enabled`
default to false; Firebase prefers the value the startup hook persists, so the switch
still turns collection back on.
The native composer, provider and loader paths were checked again on the emulator and on a phone on
2026-10-18, after the historical observations above.
Authenticated feature flows, broadcaster token sharing and every server ad configuration
need device/account coverage. Do not interpret SDK suppression or static VOD fallback
validation as verified removal of every video ad.

Retained patch-integration regressions: `tests/kick/verify_hosting.py` executes the emitted
`stay_on_host` manifest edit, actual JSX handlers and the countdown with React's state, callbacks and effects kept across
renders.
It covers waiting, Watch now, Cancel/close, stock/off behavior, route guards and consecutive events,
with three failing bytecode mutations. `bin/test-kick-chat <patched.apk>` captures production
KickHttp/KickChat JavaScript on ART and runs it in offline Chrome, covering response preservation,
full/info channel IDs, malformed and missing config, globals, previews and independent switches.
Malformed config now falls back to global emotes while retaining hide/ignore-clear options.
See `tests/README.md` for prerequisites and the exact boundary limitations.

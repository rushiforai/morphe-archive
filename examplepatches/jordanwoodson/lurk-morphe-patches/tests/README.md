# Tests

Lurk has three kinds of checks:

- **Host checks** run anywhere, without an APK, the Android SDK, a device or the network:
  `bin/test-host`. Pull request builds and the release workflow require them to pass.
- **Output checks** (`tests/<app>/verify_*.py` and the `test_*.py` scripts that take a file) inspect
  a patched APK, its apktool output or a Hermes bundle.
- **Probes** (`tests/<app>/*Probe.java`, `*Probe.kt`) run real methods of a patched APK on Android's
  runtime, through the `bin/test-<app>*` scripts and an emulator or device.

[docs/development.md](../docs/development.md#testing) describes the workflow around them, and each
app's page under [docs/](../docs/README.md) says which checks pin which patch and what couldn't be
verified (signed-in flows, for example).

## Host checks

```sh
python3 -m pip install -r tests/requirements-host.txt
bin/test-host
```

They need Python 3, Git, a JDK (21 recommended), Chrome or Chromium, Node.js and the two pinned
Hermes compilers (`mise install`). `JAVA_HOME` selects the JDK, `CHROME` the browser and
`MORPHE_WORK` where fixtures and generated files go (default `~/build/lurk-morphe-patches`); fixtures
are removed afterwards on Linux and kept on macOS for a look. `bin/test-host` runs every registered
check even after one fails, then exits nonzero if any did. A missing dependency fails the checks that
need it rather than skipping them. A check that had nothing to check exits 77: the gate names it in its
last line as having checked nothing instead of counting it as passed (only the fingerprint-string rule
can, on a machine with neither an APK nor a committed list).

| Check | What it covers |
|---|---|
| `tests/twitch/verify_interface.py` | Twitch's interface extension: startup destinations, Home and profile tabs, Clips routing, the chat header's Bits and subscription offers, settings switched off. |
| `tests/twitch/verify_playback_links.py` | Twitch's playback and share-link helpers. |
| `tests/twitch/verify_fill_screen.py` | Twitch's *Fill screen* on a view-tree double of the landscape theatre with a display cutout: the container's cutout padding, the scaled video, the views kept clear of the cutout, and everything given back next to the chat, in portrait, in picture-in-picture, for vertical videos and when the player leaves; Android 10's window cutout mode and the React Native player's resize mode. |
| `tests/twitch/test_async.py` | The backup stream behind *Avoid stitched ads* against a slow local HTTP server: deadlines, cancellation, ad fallback, oversized and trickling responses, stale results. |
| `tests/twitch/test_playlist_proxy.py` | Playlist proxy channel-only URLs and token omission, malformed paths, existing bare/encoded-URL modes, and off/empty settings. |
| `tests/twitch/test_vod_requests.py` | *VOD chapters* requests: shared loads, retries, bounded queues and waiters, player and owner changes, switching off. |
| `tests/twitch/test_privacy_consent.py` | Twitch's privacy and consent helper. |
| `tests/twitch/test_portals.py` | Twitch's in-app web pages: *Fix web page errors* (a certificate error on another host than the page's cancelled and kept from Twitch, never proceeded; the page's own host, an unknown page and the switch off go to Twitch) and *Disable analytics*' tracker hosts answered with an empty 204 that passes CORS and preflights, other hosts untouched. |
| `tests/twitch/test_layout.py` | Twitch's navigation button hider (`nav_hide_*`): what it hides in the bar and the rail, and its window layout listener: one per group, gone with the group and back with it, no work while the switches are off, no repeated resource lookups, and a dropped main screen isn't kept alive. |
| `tests/twitch/test_http.py` | `LurkHttp`, the client Lurk's own requests use: with a recording `CookieHandler` as the process default, Twitch's emote list, image, query, playlist and own-badge requests neither read nor write it and send no `Cookie` header (and `HttpURLConnection` does); lengths, chunks, gzip, kept and dropped connections, redirects, timeouts, the cleartext rule and an HTTP proxy against a local server. Fails when extension code uses `HttpURLConnection` or `openConnection`. |
| `tests/twitch/test_chat_mode.py` | The landscape player's chat mode button: *Hide chat mode button* turns the button's and its tooltip's flag off; *Chat mode button: selected modes only* drops the modes unchecked in Twitch's Chat switching shortcut preferences in Twitch's order, and keeps Twitch's list with the switch off, with fewer than two modes left, for unknown modes, a wrongly typed checkbox and before the app has a context. |
| `tests/twitch/test_chat_bars.py` | *Hide chat header and input*: the header loses its height only in landscape and the input in landscape or always, by its choice; a hidden container gets Twitch's height back (or keeps newer layout parameters Twitch set meanwhile), its visibility is never touched, nothing is written while everything is off, and the chat stops following the window's layout passes once detached. |
| `tests/twitch/test_favorite_sheet.py` | Favorites from *Emote and badge info*'s sheet: a chat image's URL gives the emote picker's ID for a 7TV, BetterTTV or FrankerFaceZ emote a loaded list holds (also from a still image of an animated emote and from BetterTTV's copy of FrankerFaceZ's images) and none for Twitch's emotes or unknown ones; the sheet's toggle stores and removes the line a long press in the picker stores, stops at the list's limit and does nothing while *Favorite emotes* is off. |
| `tests/twitch/test_providers.py` | Third-party emote, badge and pronoun providers: scheduling, ownership, both response orders; emote lists loading on a lane per service, retries after a failure, and FrankerFaceZ's fallback to BetterTTV's copy of its lists (issues 97 and 100). |
| `tests/twitch/test_seventv_badges.py` | *7TV badges*: cosmetic and entitlement events into the badge pipeline (native models, React Native snapshots, Emote and badge info, deletes, the holder bound, the switch off), and the WebSocket client against a local server: handshake, masking, 2- and 8-byte lengths, ping, fragmentation, resubscribing to another channel (also from a thread that refuses socket writes, and while the connection is still opening), a silent server given up after two missed heartbeats, a handshake that never answers, a frame cut off, the idle close under heartbeats, close, and no connection while off or without a channel. |
| `tests/twitch/test_image_cache.py` | The third-party image cache under Glide's network fetcher (issue 71): only third-party image URLs kept, a complete body stored and served again (also after a restart), partial, failed, non-image and oversized bodies not stored, the disk and memory limits (least recently used out first) and expiry. |
| `tests/twitch/test_rn_chat.py` | The compiled React Native chat helpers, the chat overlay's context and the landscape chat column's opacity. |
| `tests/shared/test_settings.py` | The real `Settings`, `Registry` and settings screen helpers against each app's registered settings (`tests/shared/registry/`): JSON round trip, parent ordering, defaults, restart flags, stored and wrongly typed values, the unreadable-registry fallback; Lurk icon's App icon choice against a PackageManager double (the chosen launcher alias enabled before the other is disabled, both or neither repaired at a start, a refused enable, a mount install without the aliases, a build without Lurk icon). |
| `tests/shared/test_sleep_timer.py` | *Sleep timer* in Kick and Twitch on a virtual clock: expiry, resuming, stop and release, races at dispatch. |
| `tests/rumble/test_state_transitions.py` | Rumble's chat keywords across sign-in changes, *Anonymous chat*'s cookie and send decisions, *Remember playback speed* switched on, off and on, and *Sleep timer* with a stream that buffers: stalls don't start the time over, a time that runs out during a stall still pauses, a pause stops it and the resume starts it again. |
| `tests/rumble/test_video_stats.py` | Rumble's *Show video stats* text from Media3-shaped format logs and decoder counters: live and VOD renditions, missing values, and keys the panel skips not running into the ones it shows; where the panel starts in a frame Fill screen zoomed past its player view. |
| `tests/kick/verify_player.py` | Kick's player decisions: mobile-data quality ceiling, normal latency, background audio and automatic picture-in-picture, Fill screen. |
| `tests/kick/verify_privacy.py` | Kick's privacy helper. |
| `tests/kick/verify_sources.py` | The Kick patch sources: every patch that edits Kick's JavaScript says in its description that it turns off Kick's over-the-air updates, and none spells the app version. |
| `tests/kick/test_touch.py` | Kick's player touches on a window double: which touches *Player gestures* takes (landscape, the video's left and right, past the touch slop) and which stay Kick's, the volume and brightness they set, the brightness handed back in portrait and in landscape once the player left the screen, and a swipe starting from a 4095-step brightness range; *Refresh stream*'s long press, with the patch-time bridges swapped for recorders (one reload and one cancel, a video seeking back, and what stays Kick's). |
| `tests/kick/test_http.py` | Kick's OkHttp interceptor on OkHttp doubles: *Anonymous chat* refusing message, reply and celebration posts with one toast that says why (issue 110), everything else passing without one, and 7TV's read of channel responses. |
| `tests/kick/test_chat_page.py` | Lurk's Kick chat page script in headless Chrome, with every request answered by the test. |
| `tests/kick/test_chat_parity.py` | Kick's *Chat keywords* and *Chat timestamps* against Twitch's for the same inputs: the production keyword filters on the JVM, the chat page scripts in Node. |
| `tests/kick/test_compiled_bundle.py` | Kick's runtime code compiled with both pinned Hermes compilers, and the chat composer and page lifecycle scripts (the composer one also checks that no 7TV emote leaves in a request as a Kick emote). |
| `tests/test_release.py` | The release script on local Git fixtures, without GitHub or a build: recovering unpublished releases (also when the other branch's release commit is newer), the stable backmerge, a squashed or rebased dev merge refused and repaired, version bumps and reverts as releases, subjects that are no conventional commits, generated files, release notes and the host gate itself (failed and skipped checks). |
| `tests/test_patch.py` | `bin/patch` staging and cleanup with a stand-in for Morphe, the work directory a git worktree gets, `bin/bump`'s sorting of failures and its search for names the probes pin, the expected-hooks lists and their two-way check, the fingerprint-string rule with and without an APK, the version-literal scanner and the smali-import scanner. |
| `tests/verify_log_privacy.py` | Every log call of the extension that writes with Debug logging off (`Logger.i`, `w`, `blocked`, direct `android.util.Log`) is on the reviewed list `tests/always-on-logs.txt`, and none names a channel, video, position, account, token or URL outside a string literal. A new or changed call fails until it has been read against that rule and the list updated (`--update`). |
| `tests/verify_version_literals.py` | No app version in a string literal under `patches/src` outside `shared/Constants.kt`. |
| `tests/verify_smali_imports.py` | No patch imports Morphe's own `addInstruction(s)`, `addInstructionsWithLabels`, `replaceInstruction` or smali compiler: they drop a line they reject without an error, and `patches/shared/Smali.kt` has the checked versions. |
| `tests/verify_fingerprint_strings.py` | Every literal in a fingerprint's `strings = listOf(...)` is a whole dex string of each target version, since Morphe Patcher 2.0 compares them exactly. With the APK in `apks/` it reads the dex; without it (CI) it requires every string to be in `tests/<app>/fingerprint-strings.json`, the strings verified when someone with the APK last ran it with `--update`. An app with neither is reported as not checked. |

The JVM checks compile the production extension classes unchanged and replace only the Android
boundary (context, preferences, HTTP, UI) with small doubles, so they test the code that ships.

**Adding a host check.** A host check is a standalone Python script that exits nonzero when it fails
and needs no APK, Android SDK, device or network. Compile the extension code it tests rather than
copying it, write generated files under `$MORPHE_WORK`, bound every wait, and add the script to the
`checks` list in `bin/test-host`. `tests/test_release.py` verifies that every registered check can
fail the gate.

**Fingerprint strings.** After adding or changing a string in a fingerprint's `strings = listOf(...)`,
run `python3 tests/verify_fingerprint_strings.py --update` with the app's target APK stored and commit
`tests/<app>/fingerprint-strings.json` with the change. The file is what CI checks the sources against,
since it has no APK; the gate fails on a string the file lacks, on either kind of machine. Removing a
fingerprint needs no update. Rumble has no file yet: its target version's APK wasn't at hand when the
files were introduced, so its strings are checked only where that APK is stored.

Before building a release, `release.py` runs the `bin/test-host` of the exact commit it releases,
including an older commit it rebuilds to recover a release that didn't publish. A missing or failing
gate stops the publication.

## Output checks and tools

These need a patched APK, decoded output or a Hermes bundle. Each script's docstring gives its usage;
they honor `MORPHE_WORK` and `JAVA_HOME`. Decode a patched APK for them with
`java -jar tools/apktool_*.jar d -f -p "$MORPHE_WORK/apktool-framework" -o <dir> <patched.apk>`.

- `bin/verify-hooks <app> <patched.apk>` checks the APK against `tests/<app>/expected-hooks.txt` in both
  directions, through `tests/verify_extension_calls.py --expected`: app code calls every listed hook whose
  patch the APK has (the hook's setting key is in the APK's settings registry; Twitch and Kick group the
  hooks under `# always` and `# if <key> ...` lines, Rumble writes the keys before each hook), and app code
  calls no extension method the list doesn't have, so a hook can't be added without being listed. Then, through
  `tests/verify_branch_targets.py`, that every branch of every hooked method lands on an instruction.
  Run it after adding a hook or patching a new app version: Morphe can drop an injected call without an
  error, and a snippet with a label of its own added through plain `addInstructions` at an index other
  than 0 gets a branch into the middle of an instruction, which only ART's verifier reports, by
  rejecting the class (issue 49).
- `tests/verify_launcher_entries.py <patched apktool dir> <stock apktool dir>` checks Lurk icon's launcher
  entries in any app (a Clone app build too): the launcher activity keeps its name and link filters and is no
  launcher entry any more; exactly two aliases of it are, Lurk's enabled and the original disabled, each with
  the stock launcher filter and a fully qualified target; the original alias shows the stock icon (the same
  files, or `lurk_original_` copies of them and of the layers they reference). Decode with `-s` (resources only).
- `bin/bump <app> <version>` patches a new app version with every patch and sorts what fails by cause,
  runs `bin/verify-hooks` and the fingerprint-string rule on the result, and looks through the probes
  here for names pinned to R8's output (see below).

## Probes

`bin/test-<app>` and the other `bin/test-<app>-*` scripts compile a probe from `tests/<app>/` with the
Android SDK, push it with the patched APK and run it with `app_process`, so it calls the patched app's
real methods on ART. They use `emulator-5580` unless `ANDROID_SERIAL` names another device, so a
connected phone is never used by accident; several accept `--compile-only`.

A probe that needs an obfuscated class or method looks it up in `assets/lurk/locators.json` in the patched APK,
where the patches record what they matched, instead of pinning R8's names. The lookups take no fallback name:
a missing file or key ends the probe with a message. A class no patch matches is found by structure (a supertype,
a constructor, field types, what a data class prints), never by name; Twitch's `ProbeLocators.java` has the helpers
and [docs/twitch.md](../docs/twitch.md#coverage) lists what its probes find that way. When a patch already
matched the thing and recorded nothing, add the `Locators.record(...)` to the patch.

`bin/bump` reads the probes for names that are still pinned: a class named directly (`Class.forName("r69")`,
`allocate("x")`, a smali descriptor, a stub in a `bin/test-*` script) or as the fallback of a locator lookup
whose key the patched APK doesn't record. It fails on one the new version doesn't define, and lists the ones
that are still defined (R8 may have given the name to another class) and the locator keys a probe asks for that
the APK doesn't have. It can only see a name passed through a probe's own helper (`state("kr70", ...)`) by
comparing with the stored APK of the version the patches target.

## Kick

Kick patch integration regressions use the actual emitted APK and its Hermes manifest:

```sh
bin/test-kick-hermes patched/kick.apk [stock/index.android.bundle]
ANDROID_SERIAL=emulator-5580 bin/test-kick patched/kick.apk
ANDROID_SERIAL=emulator-5580 bin/test-kick-chat patched/kick.apk
ANDROID_SERIAL=emulator-5580 bin/test-rumble patched/rumble.apk RefreshProbe
python tests/rumble/verify_refresh.py patched/rumble-apktool
```

`bin/test-kick-hermes` needs no device. It runs, against a patched APK and the stock bundle (by default the
one `bin/decompile kick` wrote): `verify_sources.py` (every JavaScript-editing patch says it turns off Kick's
updates; no version literal outside `Constants.kt`), `test_hermes.py`, `verify_literals.py`, `verify_hosting.py`
and `verify_quality.py` with hermes-dec (the latter two only when the APK has Stay on channel and Default video
quality), `HermesProbe.kt` on the JVM, `verify_player.py`, `verify_privacy.py`, and on an apktool decode of the
APK `verify_sleep_timer.py` and `verify_analytics_jobs.py`. It skips, and says so, the checks of patches the APK
doesn't have. The stock bundle's hash and the Kick version are read from the patch sources (`tests/kick/pins.py`).
`bin/test-kick` first checks that Kick's code calls every hook in `tests/kick/expected-hooks.txt`, then runs the
bundle loader, its reuse of the prepared bundle, the analytics promise stubs and player monitors, Fill screen on
Media3's video frame, the player hooks (`PlayerProbe`) and the Lurk link (`SettingsLinkProbe`, which needs the patched
APK installed on the device) on ART.
`python3 -I tests/kick/refresh_chat_page_contract.py --check` compares Kick's live chat page with
`tests/kick/chat-page-contract.json`; it needs the network and is not part of any gate.

`verify_hosting.py` first verifies the stock hash, embedded bundle and manifest, then applies the
actual `stay_on_host` edit. It executes the host content, JSX callbacks, countdown hook and timer
callbacks, with React's state, callbacks and effects kept across renders; the parent mounts the dialog while
there is a host event and unmounts it after. The random duration is fixed at 3 seconds. Stock/off and three bytecode
mutations (stock bytes with the switch on, the state stored outside `startOnMount`, `onEnd` returning at entry) check
waiting and manual routing.
It rejects unsupported executed instructions. Pusher delivery, React Native rendering and real routing
remain device integration work.

`test-kick-chat` needs SDK 36, a JDK, adb, an ART device and the host browser prerequisites above.
It runs production KickHttp/KickChat from the APK with real OkHttp responses and Android JSON/URI,
captures the WebView JavaScript boundary, then executes those exact scripts in offline Chrome.
Full/info responses, numeric/string IDs, malformed JSON/config, unknown channels, previews, independent
switches and unchanged response bodies are covered. It writes capture logs under `$MORPHE_WORK/tests/kick-chat`.
The APK-free page scenarios remain registered in `bin/test-host`; native captures require this separate command.

## Rumble

`bin/test-rumble <patched.apk>` compiles every `tests/rumble/*Probe.java`, pushes them with the APK and runs
them with `app_process`, so each probe calls the app's real, patched methods on ART. Name probes to run a
subset. The probes read the obfuscated names they need from the APK's `assets/lurk/locators.json`:

- `AdsProbe`: Block ads, with the real ad repository, the server video lists (Boosted cards dropped) and
  the Home section parser (`ad_block` sections hidden).
- `PrivacyProbe`: Disable analytics with and without Keep watch progress (only watch-progress events
  pass), Block cookie notice (the start loop starts only Airship, with essential services) and Don't save
  searches.
- `HideProbe`: Hide Shorts (My Feed's pills too), Hide Premium upsells, Hide tipping and Rants, Hide comments and related videos
  and Hide premium-only videos: the DTO getters, parsers and emptied composables, with the switches off as
  controls.
- `PlaybackProbe`: Fill screen on Media3's real `AspectRatioFrameLayout`, Seek interval, Sleep timer's direct
  player pause, Default playback speed and Background audio by default.
- `ChatProbe`, `KeywordsProbe`, `CountProbe`, `InterfaceProbe`, `PlayerProbe`, `PremiumProbe`, `QualityProbe`,
  `SearchProbe`, `UpdateProbe`: the chat hooks, keyword filter, exact counts, home sections and bottom bar,
  player settings, Unlock Premium's getter, Default video quality, search history and Block update prompts.
- `RefreshProbe`: the *Refresh stream* hooks: video-load registration, the error panel's tap handler, the
  reload bridge and the stock player's reload, with ExoPlayer, Compose state, the Composer and the player's
  logger supplied as doubles found by type. Reloads keep the source and position; null sources, the switch
  off and a missing player are controls, and the stock catch and escaping failures reach the caller as such.

After the probes, `bin/test-rumble` runs `tests/rumble/verify_compose.py` (every Compose trace label the
patches match must exist in the APK, and App Info must have exactly three rows, which the hidden settings
patch relies on), `tests/rumble/verify_switch_reads.py` (code must read every registered setting key) and
the hook check against `tests/rumble/expected-hooks.txt`. `tests/rumble/verify_refresh.py <apktool-dir>`
checks the emitted fatal-state branch, and `tests/rumble/verify_settings.py` the registered defaults.
Playback while signed in is untested.

## Twitch: React Native and providers

```sh
bin/test-twitch-interface-hermes [stock/index.android.bundle [patched/index.android.bundle]]
bin/test-twitch-chat-hermes stock/index.android.bundle
ANDROID_SERIAL=emulator-5580 bin/test-twitch-rn patched/twitch.apk
ANDROID_SERIAL=emulator-5580 bin/test-twitch-providers patched/twitch.apk
ANDROID_SERIAL=emulator-5580 bin/test-twitch-ui patched/twitch.apk
```

- `bin/test-twitch-interface-hermes` needs no device. It applies the production Hermes edits of Hide Clips, Hide
  Live tab, Hide Bits tipping and Hide subscription upsells to the stock bundle (by default the one
  `bin/decompile twitch` wrote) and runs the edited bytecode in `tests/twitch/HermesMachine.kt`, a small Hermes v98
  interpreter with JavaScript values reduced to what React Native Home's tab code needs: functions from their entry
  with React doubled and imports resolved by name, or slices of `DiscoveryFeedContent` at sites the patches' own
  finders return. `HomeLiveTabProbe` checks the Home tabs for Hide Clips and Hide Live tab in all four combinations
  and that no single edit can be left out unnoticed, `InterfaceClipNavigationProbe` the clip requests down to the
  native module call, `InterfaceHermesProbe` SubscribeButton's three result guards, `HomeStoriesProbe` Hide Stories
  and `HermesEditSafetyProbe` the edit checks. With a patched APK's bundle as the second argument it repeats the
  caller probe on that. It runs bytecode, not Hermes or React: the signed-in Home on a device is still to be seen.
- `bin/test-twitch-chat-hermes` runs the production Hermes scanner and transplant on the pinned stock
  bundle, checks branch, exception, register and header bounds and rejects donor leftovers, then
  rebuilds the stock bytes independently for the switch-off case.
- `bin/test-twitch-rn` runs the native side of the React Native chat bridge on ART with isolated
  preferences and no vibration service: which messages qualify and who owns a notification, without
  vibrating the device.
- `bin/test-twitch-providers` repeats the provider checks of `test_providers.py` on ART with Android's
  own `JsonReader`, `Canvas` and PNG decoding, controlled HTTP responses and isolated preferences: no
  traffic to the providers and no app data. That covers reused React Native rows across channel, room
  and user changes, retired effects, pronoun completion in both response orders, and FrankerFaceZ's lists
  coming from BetterTTV's copy when FrankerFaceZ answers 522.
- `bin/test-twitch-backspace` makes Twitch's patched emote picker view delegate for a picker of framework
  views and presses its backspace button with real `MotionEvent`s: *Hold to delete in emote picker* repeats
  Twitch's click while the button is held and adds none on release; a short press, and any press with the
  switch off, is the stock single click. The picker itself needs an account and isn't opened.
- `bin/test-twitch-ui` drives real `MotionEvent`s, view trees and `Handler` queues: the chat overlay's
  feed and recreation, stale owners and the switch off, blocked text, Unicode truncation, queue bounds,
  gestures, edge exclusions and the brightness clamp and restore. It doesn't use a visible activity,
  the physical volume keys, an account or real server events.

`test_async.py` and `test_vod_requests.py` replace JSON, HTTPS and UI with doubles; the on-device
`AdBackupProbe` (`bin/test-twitch-ad-backup`) and a look at a real VOD are still needed for the
platform side. The guest checks of the React Native chat consumers, defaults and reloads, and real
store moderation, need a prepared installed app and putting it back as it was afterwards. Provider
images, local deletion and the landscape chat column's opacity were also checked on a phone on
2026-10-18.

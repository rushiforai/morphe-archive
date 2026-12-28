# UDisc Pebble support: plan

Target: UDisc `com.regasoftware.udisc` 24.3.10 (also declared: 24.3.4). Distributed as a split bundle:
the base APK declares `requiredSplitTypes="base__abi,base__density"`, so it can't be installed without
its ABI and density splits. Patch the full bundle (APKM/XAPK), not the base APK alone.

## Status

| # | Step | Status |
|---|---|---|
| 1 | Scaffold repo, build a test patch, check what breaks when the APK is re-signed | Done |
| 1a | `GmsCore support` patch (fixes maps after re-signing) | Done; push notifications unverified |
| 2 | Extension: `PebbleBridge` (PebbleKit Android 2, message encoding) | Done |
| 3 | Bytecode hooks into UDisc's watch sync | Done |
| 4 | Manifest patch (PebbleKit 2 listener service) | Done |
| 5 | Pebble watchapp (C) | Done; on the Pebble app store |
| 6 | End-to-end test on Pebble Time and Time Round | Done on emulators and a real phone with Pebble Time; a full round on the course pending |
| 7 | Hide the Wear OS prompt, prompt to install the watchapp | Done |
| 8 | Releases: signed patches on GitHub, watchapp built and published by `watchapp.yml` | Done; v1.0.0 patches, watchapp 1.0.1 |

On a real phone, GmsCore support needs Morphe MicroG's location permission ("Allow all the time") and its
Wi-Fi/cell/online location turned on; without them UDisc gets no location and the map opens on UDisc's
default position (Minnesota).

## Components the user installs

1. Morphe Manager (or Morphe Desktop) with this patch source, to build the patched UDisc.
2. Patched UDisc. The Play Store copy must be uninstalled first because the signatures differ.
3. Core "Pebble" app (1.0.7.7 or later) or microPebble. The old Pebble/Rebble app doesn't support PebbleKit 2.
4. The UDisc watchapp (`.pbw`), sideloaded or published to the Rebble/Core app store.
5. GmsCore (Morphe MicroG 8.0.0 or later, `app.morphe.android.gms`), needed for maps. MicroG 7 and older
   (`app.revanced.android.gms`) only works with patches v1.0.x. See "Re-signing" below.

## Re-signing (step 1 results, emulator, 24.3.10)

Patching re-signs UDisc with the Morphe key (cert SHA-256 `72c94903…dad4`, SHA-1 `3A:22:30:A7:…:B0:EB`).
UDisc's original certificate: `CN=Matthew Krueger, OU=Rega Software LLC`, SHA-1 `35a8427554858bef8183bdcc2a56e2061b6a9c9a`.

| Feature | Without GmsCore support | With GmsCore support |
|---|---|---|
| Email login | Works | Works |
| UDisc Pro | Recognized | Recognized |
| Maps | Blank: Play services rejects the Maps API key ("Authorization failure") | Works: Morphe MicroG's MapLibre renderer, Esri satellite imagery |
| Firebase Installations (push) | `403 PERMISSION_DENIED` | No error; a real push notification not yet confirmed |
| Google sign-in | Expected to fail (untested) | Expected to work through GmsCore (untested) |
| Wear OS sync | Works | Broken: Wearable calls go to GmsCore |

**`GmsCore support` patch** (`patches/shared/gms/`, adapted from Morphe Patches, GPLv3):
- Rewrites `com.google.android.gms` and the GmsCore permissions, actions and authorities to `app.morphe.*`
  in code and manifest. The package name stays `com.regasoftware.udisc`.
- Adds MicroG's `SPOOFED_PACKAGE_NAME` / `SPOOFED_PACKAGE_SIGNATURE` metadata and package `<queries>`.
- Makes the Play services availability check return success.
- Sets Firebase Installations' `X-Android-Cert` header to the original fingerprint; Firebase computes it
  in-app, so GmsCore can't spoof it.

Maps in 24.3.10 use Google's Compose Maps library with map types NORMAL and SATELLITE, markers and
circles. No tile overlays, ground overlays or custom styles, which MicroG supports poorly.

## How UDisc's watch support works (24.3.4)

**24.3.10 changes:** Tizen support was removed (no `data/wearables/tizen` package). `WatchScorecardManagerImpl`
still has `V(Context, ScorecardMessageExt, WearMessageType, Set)` and the static Wear OS send method `W`.
Re-check the rest before writing hooks.

Obfuscated names below are specific to 24.3.4. Patches must find them with fingerprints, never by name.

- `com.udisc.android.data.wearables.sync.WatchScorecardManagerImpl` serves Wear OS, Tizen and Garmin.
  Platforms are the enum `WatchScorecardManager.WatchPlatform` (`WearOs`, `Tizen`, `Garmin`).
- **Phone → watch:** every scorecard change goes through
  `V(Context, ScorecardMessageExt, WearMessageType, Set<WatchPlatform>)`, which is
  `transferScorecardToCompanionApps` in the Kotlin metadata. It starts with the UDisc Pro check and then
  loops over the connected platforms.
  The parameter types are not obfuscated, so the fingerprint can match on them.
- **Watch → phone**, methods on the `WatchScorecardManager` interface:
  - `e(ScoreUpdate, WatchPlatform)`: `updateScore`
  - `r(HoleUpdate)`: `updateHole`
  - `d(RemoveLastThrowMessage)`, `k(ThrowTrackingScoreUpdate, WatchPlatform)`: full-stats mode only
- **Manager instance:** field `UDiscApplication.f17584e` of type `WatchScorecardManager`.
- **Message model** (`com.udisc.udiscwearlibrary`, not obfuscated):
  - `ScorecardMessage`: id, courseName, layoutName, holes, entries, startingHoleIndex, hideOverallScore,
    orderPlayersByTeeOrder, showDistancesInFeet, scoringType, throwTrackingOption
  - `Hole`: holeIndex, name, par, distanceInMeters, targetLatitude, targetLongitude
  - `Entry`: id, playerName, scores, isMainPlayer, startingScore
  - `ScoreUpdate`: entryId, holeIndex, score, pageUpdateOnly, showFinalReviewPage, randomUUID
- **Paywall:** scores sync to watches only for UDisc Pro accounts, or for the one free watch round
  (`freeWatchScorecardId`). Our hook goes after that check, so we keep the same rules.

## Extension design (step 2, done)

Code: `extensions/udisc/src/main/java/app/pebblepatches/extension/`.

- **`pebble/`: Java PebbleKit 2 client.** The official library is Kotlin with kotlinx.coroutines,
  DataStore and Kermit, which would clash with the copies inside UDisc (UDisc keeps some `kotlin.*`
  class names). The IPC is small, so it's reimplemented: bind to the Pebble app's
  `io.rebble.pebblekit2.SEND_DATA_TO_WATCH` service and exchange Bundles through the
  `UniversalRequestResponse` AIDL (copied unchanged, MIT). Dictionaries use PebbleKit 2's
  `"<key>_TYPE"` / `"<key>_VALUE"` Bundle format. The Pebble app used is the first one that provides
  the service; listener requests are only accepted from that app.
- **`udisc/UDiscWatchManager`: reflection, no bytecode stubs.** Finds the `WatchScorecardManager` field
  on `UDiscApplication` by type, and its methods by unique parameter types:
  `(WatchPlatform)` = start, `(ScoreUpdate, WatchPlatform)` = update score, `(HoleUpdate)` = update hole.
  Messages are built as JSON and converted with UDisc's own Gson (only `toJson(Object, Type)` and
  `fromJson(String, Class)`, which UDisc calls itself), the same way its Wear OS service does.
- **Starting sync:** UDisc only observes the active scorecard after a watch platform is started.
  The bridge calls start with `WearOs` once `UDiscApplication.onCreate` finishes, if a Pebble app is
  installed. Wear OS sends then fail quietly through GmsCore.
- **Outgoing:** the scorecard is serialized like UDisc's Wear OS JSON and encoded by `ScorecardEncoder`.
  Every message is a full snapshot including the current hole; only the latest pending one is sent,
  and unchanged snapshots are skipped. Messages are only sent while the watchapp is open (known from
  app-open events or any message from the watch).
- **Auto-open:** `startApp` once per scorecard id (stored in SharedPreferences, so restarting UDisc
  mid-round doesn't reopen it); `stopApp` when the round ends. `isAutoOpenEnabled()` will be replaced
  by the patch option.
- **Score 0:** UDisc passes `ScoreUpdate.score` straight to its repository without a special case, and
  its Wear OS JSON uses `strokes = 0` for "no score". Confirmed in the end-to-end test: 0 clears the score.

Verified on the emulator with microPebble installed (no watch): `Pebble bridge started`, all three
reflection lookups resolved.

## Hooks (step 3)

1. **Outgoing scorecard:** in `V(Context, ScorecardMessageExt, WearMessageType, Set)`
   (`transferScorecardToCompanionApps`), after the Pro check and before the platform loop, call
   `PebbleBridge.onScorecard(Object)`. Match the method by its parameter types, and find the insert
   point with a `Set.iterator()` instruction filter.
2. **Outgoing hole change:** at the start of the manager method that sends `PHONE_HOLE_UPDATE_MESSAGE`
   (`o(int)` in 24.3.10), call `PebbleBridge.onPhoneHoleChanged(int)`. The watch only has a round after
   the Pro-checked scorecard hook, so the hole hook needs no check of its own.
3. **Auto-open option:** a patch option that makes `PebbleBridge.isAutoOpenEnabled()` return its value.
4. **Wear OS prompts:** the scoring screen's `showWatchPromptIfAppropriate` offers UDisc's Wear OS app when
   `isWearOsDetected()` (`connectedWatchPlatforms.contains(WearOs)`) is true and the Wear OS app isn't
   detected. The bridge's Wear OS registration made that true, so the patch makes `isWearOsDetected()`
   return false while the bridge runs, unless `wearOsAppDetected` is set. The Pro upsell for watch
   scoring (`isWatchDetected()`) still shows, which is correct for Pebble.

## Missing-watchapp prompt

PebbleKit 2 can't list a watch's apps, so the bridge infers it (`WatchappPrompt`):
- The watchapp counts as installed once it has opened or messaged the phone (SharedPreferences flag).
- When a round starts, the bridge's `startApp` result decides: a connected watch failing to start it
  prompts at once (the Core app fails immediately for apps not in its locker); a successful start with no
  contact within 20 s also prompts. No watch connected, or the Pebble app unreachable: no prompt.
- Only with the auto-open option on, since detection relies on starting the watchapp.
- The dialog shows 1 s after a UDisc screen settles (round start replaces screens), and reappears on the
  next screen if its screen closes unanswered. Any button or cancel counts as answered at the tap.
  "Don't show again" is stored; otherwise it shows at most once per app process.
- "Open app store" opens `pebble://appstore/<id>?source=https%3A%2F%2Fappstore-api.repebble.com%2Fapi`
  in the Core app (listing with "Add To Watch"); without `source` the Core app looks in the Rebble store.
  Falls back to the web listing if nothing handles `pebble://`. The Core app doesn't claim
  `apps.repebble.com` links, so those open in the browser.
- Verified on the emulators: no Wear OS prompt; prompt shown with the watchapp removed from the locker;
  "Open app store" opened the Core app listing; no prompt once installed.

## Phone ↔ watch protocol

PebbleKit 2 messages (AppMessage dictionaries) to watchapp UUID `1ca3b862-5d92-43cb-85e2-f0b1b8c3ffc2`.
Keys are fixed numbers (`UDiscPebbleProtocol.java`); the watchapp's `package.json` must use the same.
A full scorecard is small (6 players × 27 holes is under 1 KB). It fits in one message on
basalt, chalk and emery, whose maximum inbox size is about 8 KB.

**Phone → watch** (`MSG_TYPE` 1 = scorecard, 3 = no active round)

| Key | Name | Type | Meaning |
|---|---|---|---|
| 0 | `MSG_TYPE` | uint8 | |
| 1 | `HOLE_COUNT` | uint8 | up to 54 |
| 2 | `CURRENT_HOLE` | uint8 | hole position (0-based) |
| 3 | `PARS` | bytes | one byte per hole |
| 4 | `DISTANCES` | bytes | uint16 little-endian per hole, in the user's units; 0 = unknown |
| 5 | `HOLE_LABELS` | cstring | `\n`-separated; only sent when not 1..N |
| 6 | `FLAGS` | uint8 | bit 0 feet, bit 1 hide overall score, bit 2 order players by tee order |
| 7 | `PLAYER_NAMES` | cstring | `\n`-separated, in UDisc's order, up to 24 characters each |
| 8 | `PLAYER_SCORES` | bytes | players × holes (player-major), 0 = no score |
| 9 | `PLAYER_START` | bytes | starting score (int8) per player |
| 10 | `COURSE_NAME` | cstring | up to 40 characters |
| 11 | `PLAYER_COUNT` | uint8 | up to 16 |
| 12 | `STARTING_HOLE` | uint8 | hole position the round started on (for tee order and round end) |
| 13 | `ROUND_ID` | int32 | hash of the scorecard id; since v1.2.0 |
| 24 | `PLAYER_IDS` | bytes | int32 little-endian per player, hash of the entry id; since v1.2.0 |

**Watch → phone** (`MSG_TYPE` 10 = set score, 11 = change hole, 12 = request scorecard, 13 = finish on phone)

| Key | Name | Type | Meaning |
|---|---|---|---|
| 0 | `MSG_TYPE` | uint8 | |
| 20 | `PLAYER` | uint8 | player index, for patches before v1.2.0 |
| 21 | `HOLE` | uint8 | hole position; the phone maps it to UDisc's hole index |
| 22 | `SCORE` | uint8 | strokes, 0 = clear |
| 13 | `ROUND_ID` | int32 | the phone ignores changes for another round; since watchapp 1.0.5 |
| 23 | `PLAYER_ID` | int32 | wins over `PLAYER`; since watchapp 1.0.5 |

IDs exist because a score can wait on the watch while the phone removes a player or opens another round.
Positions alone then put it on the wrong player or round. Either side can be older than the other: without IDs
both fall back to positions.

Watchapp notes: send `REQUEST_SCORECARD` on launch. When a scorecard arrives while a local change is
still waiting to be sent, keep the local value for that cell.

## Watch interface

Buttons: Back (left); Up, Select, Down (right).

**Hole screen:** status bar with the time, header `Hole 7` / `Par 3   312 ft`. Per player: name, hole
score (`–` if none), round total relative to par (hidden if UDisc hides overall scores). Order follows
UDisc. The cursor starts on the first player without a score.

Layout (watchapp 1.0.2, after a real round showed 1.0.1's text was too small):
- Rectangular: one row per player, names Gothic 28 bold, hole score Bitham 30 Black, total Gothic 24.
  144×168 shows two players and part of a third; the Time 2 three and part of a fourth.
- Round: players in a window around the selected one, which is a band reading "name  score  total"
  (score centered, name and total centered in the space either side). Time Round: 3 slots, the band
  never in the bottom slot (too narrow); Round 2: 4 slots, ending at ~86% of the height.
- No unread-notification indicator: the SDK gives apps no access to notifications. Notifications still
  pop up over the app.

| Button | Action |
|---|---|
| Up / Down | If the player has no score: Up sets par, Down one under par (at least 1), like UDisc's apps. Otherwise ±1. Going below 1 clears it to `–`. |
| Select | Next player. A player with no score stays unscored (for someone who left early). After the last player: short vibration, "Hole 7 saved" for about 1 second, then the next hole. On the last hole: "Finish the round on your phone", and the phone opens UDisc's final review page (`FINISH_ON_PHONE`); Back returns to the hole. |
| Back | Previous player. On the first player, the previous hole's last player (nothing on the starting hole). |
| Hold Back | Exit the app (the round stays on the phone). With no round loaded, a short Back also exits. |
| Hold Up / Hold Down | Previous / next hole |
| Hold Select | Menu: Go to hole…, Round summary, Finish on phone, Resend |

- A score change is sent to the phone about 1 second after the last Up/Down press, so Back or exit never loses it.
- If the phone can't be reached, the watch marks changes as unsent, retries, and vibrates once if sending fails.
- Hole changes sync both ways.
- With no active round (or no Pro access), the watch shows "Start a round in UDisc".
- **Time Round:** the current player is shown large in the center, with the previous and next players smaller.
- **Auto-open:** the watchapp opens when a round starts on the phone and closes when it ends
  (`startAppOnTheWatch` / `stopAppOnTheWatch`). Patch option, on by default.

Presses per player: par 2, bogey 3, birdie 2, skip 1.

Left out of version 1: full-stats (per-throw) scoring, and distance to the basket from phone GPS.

## Pebble app store

- Listing: https://apps.repebble.com/2deda7bc503a4cea914c7092 (store app ID `2deda7bc503a4cea914c7092`),
  "Scorecard for UDisc", category Tools & Utilities, version 1.0.0, created 2026-12-16 with the store
  icons from `watchapps/udisc/store/`. Creating an app lists it immediately even without
  `--is-published`, so it's unlisted in the dashboard until the patch is released.
- The first listing (`0e072a559a92442eb59f54b4`) was deleted: it got a store-generated icon and the wrong
  category, and `pebble publish` can't change either after creation (the dashboard can't change the
  category). Recreating it with the same UUID worked.
- The store shows the permission "Exchange messages with com.regasoftware.udisc", from `companionApp`.
- Assets and the publish command: `watchapps/udisc/store/`.

## Watchapp (step 5)

Code: `watchapps/udisc`. Store listing name "Scorecard for UDisc" (`pebble publish --name`); launcher name "UDisc" (`displayName`, about 12 characters fit next to the icon). C, Pebble SDK 4.44, `pebble` tool 5.4.

- **Targets: all Pebbles.** aplite (Pebble/Steel, B&W, 24 KB app memory), basalt (Time), chalk (Time Round),
  diorite (Pebble 2), emery (Time 2), flint (Pebble 2 Duo), gabbro (Round 2, 260×260). aplite uses
  10.5 KB of RAM with 14 KB heap left. Round screens use a centered layout; emery and gabbro use larger
  fonts.
- **Files:** `round.c` (data, parsing, tee order, totals), `comm.c` (outbox queue with retries, 1 s
  score debounce, local edits kept over older snapshots for 5 s after the phone acknowledges them),
  `hole_window.c` (scoring screen, buttons, auto-advance), `menus.c` (menu, hole picker, summary).
- No PebbleKit JS. `package.json` declares `companionApp.android.apps = [{ "package": "com.regasoftware.udisc" }]`
  and fixed `messageKeys` numbers.
- **Tee order** (when UDisc's setting is on): replayed from the starting hole; after each hole the
  lowest score tees first, ties keep their order, unscored players go last.
- **Emulator testing:** a fake phone script talks to the SDK emulator through `libpebble2` (bundled with
  the `pebble` tool), answering scorecard requests and applying score updates like the bridge.
  Verified: scorecard load, par-first scoring, clearing, auto-advance with `CHANGE_HOLE`, menu, summary,
  hole picker, tee order, no-round screen, and layouts on all 7 platforms.

## End-to-end test

### Emulator result (2026-12-14)

Patched UDisc 24.3.10 (without GmsCore support, see Risks) on the Android emulator, Core "Pebble" app
2.1.1.3 (arm64 build), watchapp on the SDK basalt emulator. All passed:

- Watchapp opens when a round starts (`AppRunStateStart`) and closes when it ends (`AppRunStateStop`).
- Scorecards reach the watch (38 updates, no failed sends).
- Scoring on the watch updates UDisc; setting 0 clears a score.
- Hole changes sync both ways.
- Finishing the last hole on the watch opens UDisc's final review page.

### Running it again

The Core app connects to a Pebble emulator over TCP instead of Bluetooth
([guide](https://developer.repebble.com/guides/tools-and-resources/testing-with-the-mobile-app/)).
The guide says to build PebbleOS from source because the SDK emulator's single protocol port is held by
the SDK's own phone simulator (pypkjs); stopping pypkjs frees it instead.

1. Android emulator: install the patched UDisc and the Core app. Use an **arm64** build of the Core app:
   the Android 16 image has no 32-bit ABI. microPebble can't be installed alongside it (both declare
   the `com.getpebble.android.provider.basalt` provider). Grant the Core app all permissions; its
   connection service doesn't start until nearby-devices permission is granted.
2. Watch emulator: `pebble install --emulator basalt` (from `watchapps/udisc`).
3. Read the ports from `/tmp/pb-emulator.json`: `basalt.4.44.qemu.port` and `basalt.4.44.pypkjs.pid`.
   Stop pypkjs (`kill <pid>`).
4. Connect the Core app:
   ```sh
   adb reverse tcp:<qemu port> tcp:<qemu port>
   adb shell am broadcast -a coredevices.coreapp.ADD_QEMU_WATCH \
     -n coredevices.coreapp/coredevices.coreapp.debug.QemuSetupReceiver \
     --es host 127.0.0.1 --ei port <qemu port>
   ```
   The watch appears as "QEMU 1, Unknown Watch!" in the Devices tab.
5. Sideload the watchapp through the Core app so its locker knows the companion app:
   `adb push watchapps/udisc/build/udisc.pbw /sdcard/Download/`, then open it from Files with Pebble.
   An app installed only with `pebble install` isn't in the locker.
6. Start a round in UDisc. Logs: `adb logcat -s PebbleBridge PebbleKitClient`.

While the Core app is connected, `pebble screenshot` and `emu-button` can't reach the watch emulator.

## Risks

1. **Re-signing:** handled by the `GmsCore support` patch (see "Re-signing" above). Still open: confirm
   a real push notification arrives, and Google sign-in for users with Google-linked accounts.
   - Fixed: UDisc binds `GoogleLocationManagerService.START`, which Morphe's list lacked; location
     crashed with `LocationServices.API is not available` until it was added.
   - Fixed in Morphe MicroG 8.0.0: opening a course could crash in `libmapbox-gl.so`
     (MorpheApp/MicroG-RE#440), and solid map lines were missing (MorpheApp/MicroG-RE#452).
   - MicroG's map renderer stores its MicroG package in UDisc's preferences and never checks it again.
     `GmsCoreConnection` clears an outdated one at app start; otherwise maps don't show the user's position.
   - MicroG answers UDisc's balanced-accuracy location requests with network (Wi-Fi/cell) location,
     so "Nearby" courses never resolve on the emulator. Check on a real phone.
2. **Companion routing:** the Core app delivers watch → phone messages only to the first installed
   companion app listed in the watchapp (coredevices/mobileapp#255). We list only UDisc, so this only
   matters if the patched app's package name is ever changed.
3. **Permission prompt:** the Core app may ask the user once to allow UDisc. Check in step 6.
4. **App updates:** obfuscated names change with every UDisc version. Fingerprints must rely only on
   names that aren't obfuscated, parameter types and strings.

## Future: PDGA Live

When PDGA Live is added, move the PebbleKit 2 connection and message helpers out of `extensions/udisc`
into a shared extension module that both apps' extensions use.

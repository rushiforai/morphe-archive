## [0.30.82](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.82) (2026-12-24)

- **Waze: lower the music by the alert's own type (PR #71 by Raitofod).** Fixes #69. The option read a sound's type from a JNI call current Waze voices never make, so every prompt counted as Directions and lowered the music with Speed cameras. Each sound now takes its type from the alert or road segment Waze presents just before asking for its voice, else from its sound queue item; each audible sound gets its own audio-focus request or releases focus when its type is switched off, and muted sounds make none. With the option off, sound behaves as before.
- **Waze: camera beeps under the limit and camera alert volume (PR #72 by Raitofod).** Fixes #68. New rows under Driving assistant > Speed cameras: "Always sound near cameras" (off by default: three double beeps 500 m before a camera, also below its limit; a camera first seen within 500 m gets the series instead of the single beep) and "Camera alert volume" (100, 75, 50 or 25 %, camera and section beeps only, with preview). Hidden when Camera beeps is off; options off at 100 % leave the beeps unchanged; strings translated in the 34 panel languages. PR #71 and #72 both edit Sound.java and merge cleanly.
- **Waze: compact Android Auto average-speed card, one distance on the alert (PR #73 by Raitofod).** Refs #62. On car screens the average-speed bar is now a two-row card (average, limit, distance left, progress) placed with Android Auto's reported stable area and shifted off the speedometer, scaled by the car map zoom (104-128 dp wide instead of 180-340 dp). The alert card's own distance is left out when Waze's card already states one within 100 m.
- **Waze: average speed stays right after another app was in front (PR #76 by Raitofod).** Fixes #75. Without guidance Waze stops its GPS in the background, repeats the last distance and then catches up in one jump on return; the mod took that jump for a reference change and left distance out while time kept counting. While the distance stalls, and for 5 s after it moves again, the bar keeps the average measured before; a jump is compared with how far the car may have gone since the distance was last right, not since the last update; a measure to another end (route started, stopped or recalculated) counts neither distance nor time; late or early steps no longer distort time; a stop still lowers the average while Waze's speedometer reads below 5 km/h.

## [0.30.81](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.81) (2026-12-24)

- **Waze: patch progress lines show as normal info lines again.** Patch messages now go through the patcher logger instead of raw stdout, so Morphe Manager shows them as white `[INFO]` lines instead of yellow `[WARN] [STDIO]` warnings.

## [0.30.80](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.80) (2026-12-23)

- **Waze stable 0.30.80 for Waze 5.30.0.0 only.** Promotes the 0.30.80-dev series (including PR #65 and PR #67's device-verified fixes) to stable. Waze 5.30.0.0 is now the single unflagged target and Waze 5.29.5.0 is no longer supported.
- **Waze: Average speed zone bar fixes (PR #67 by Raitofod).** Average speed is measured from distance and time in the zone, survives route changes, and refreshes on Android Auto even without the phone screen open; car bar keeps Waze's margin and follows panel language and gives way to section control cards.
- **Waze: switches restore server values and respect your alerts (PR #67).** Turning a row off restores Waze's prior value instead of its built-in default; Speed cameras everywhere writes 2 keys instead of 12 and no longer re-enables disabled camera alerts or changes speedometer design; Speed cameras can stop the feed; Google Maps traffic keeps stock traffic available offline.
- **Waze: stop-sign downloads and translations fixed (PR #67).** Fixed the SQLite PRAGMA crash before download, replaced unresponsive Overpass mirrors, faster failure fallback, localized place hints and 19 panel texts in 34 languages.
- **Waze: No Google Assistant, No AI reporting, Average speed zone bar and Speed cameras everywhere.** New rows with switches in Forsigh Patches (Privacy, Driving and Alerts sections).
- **Waze: fuel planner, E85, background alerts and convoy changes (PR #65 by Raitofod).** One-tap map fuel planner with E85, background camera alerts during navigation, 30-minute Keep Waze alive phone default, 60-bit PBKDF2 convoy codes with directional member arrows (incompatible with older convoy codes), and refuel-within-30-min counts as break.

## [0.30.80-dev.6](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.80-dev.6) (2026-12-22)

- **Waze: one-tap fuel planner on the map and E85.** The fuel planner opens straight over the map with one range control, a "Refuel earlier if cheaper" switch and a landscape half-panel, and E85 joins the fuel types (PR #65 by Raitofod).
- **Waze: background camera alerts and a steadier Keep Waze alive.** Camera alerts and beeps keep running in the background while navigating and time out after navigation ends; Keep Waze alive defaults to 30 minutes on the phone and holds the process more reliably (PR #65).
- **Waze: safer convoys and directional member arrows.** Convoy codes move to 60-bit PBKDF2-protected codes across several brokers, so everyone in a convoy must use a build with this update; convoy members draw as coloured directional arrows and refuelling within 30 minutes of the 2-hour mark counts as the long-trip break (PR #65).
- **Waze: No Google Assistant and No AI reporting.** Two new rows add switches under Forsigh Patches > Privacy for Google Assistant surfaces and Waze's AI reporting prompts; both start off and apply after restarting Waze (ideas cross-checked against bearinmindcat's bundle).
- **Waze: Average speed zone bar on phone and Android Auto.** New `Average speed zone bar` row adds a live zone bar to Waze's banner area and a car pill with a 6 km/h margin, with a switch under Forsigh Patches > Driving and patch options for tolerance.
- **Waze: Speed cameras everywhere.** New opt-in row under Forsigh Patches > Alerts turns on Waze's extra camera and danger-zone flags and our external Radarbot camera feed together.

## [0.30.80-dev.5](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.80-dev.5) (2026-12-22)

- **Waze: multi-stop and fuel planning move into the ETA drawer.** Stops and fuel suggestions sit inside Waze's own drawer, and long trips plan refuels on real detours with an optional earlier-and-cheaper choice (PR #63 by Raitofod).
- **Waze: Radarbot map signs load without the Radarbot app or a GPS lock.** Addresses issue #62 (PR #63).
- **Waze: 5.30 camera alerts, Picture-in-picture and alert sounds are fixed.** Includes camera card conflicts, PiP sizing, radar banner spacing and `MODE_STATIC` AudioTrack playback.

## [0.30.80-dev.4](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.80-dev.4) (2026-12-21)

- **Waze: Google Maps traffic now covers the whole map.** Free-flowing traffic shows in green again, and the overlay no longer stops after a small part of the map.
- **Waze: Google Maps traffic paints wide over the road.** Traffic lines now use Waze's wide road style, so they sit on the road instead of looking thin.

## [0.30.80-dev.3](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.80-dev.3) (2026-12-20)

- **Waze: Radarbot camera signs are back on wide city and metro maps.** The zoom limit for map signs is restored to the earlier range, so cameras no longer disappear when the map is zoomed out; stop signs keep their closer range.

## [0.30.80-dev.2](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.80-dev.2) (2026-12-19)

- **Waze: Forsigh Patches menu redesign.** Patch categories are grouped into separate cards with coloured icons, counts and clearer spacing. Audio apps stays on top and expanded, and the list follows Waze's light or AMOLED dark theme.

## [0.30.80-dev.1](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.80-dev.1) (2026-12-19)

- **Waze: Hide car info button.** New opt-in row under Android Auto hides the blue Car info button on the car map (issue #59).
- **Waze: Google Maps traffic.** New opt-in row for Waze 5.30 adds Google Maps live traffic to the map, with a switch in Forsigh Patches > Map to turn it on or off.
- **Waze: Stop signs on the map now stay visible across the wider Android Auto car map.** Signs show up to the full camera range and pick the nearest 60 for the current view; fetching a city or country streams straight into the local pack with a progress dialog, and the area check no longer skews south.
- **Waze: Radar alerts stand out more on the road.** The Radarbot card keeps its corner in landscape, flashes red and white over the limit, and beeps through navigation audio so they are heard over car Bluetooth; cameras only Waze knows now flash and beep too.
- **Waze: Police controls and a readable Picture-in-picture window.** Police checks follow Waze's own alerts on free drives and routes; Picture-in-picture floats Waze in a small window with the page kept readable (touch does not work yet), and the radar card, beeps and Driving assistant keep running.
- **Waze: Picture-in-picture, mood memory and app rename are updated for 5.30.** The Picture-in-picture window hides Waze's extra buttons while floating and brings them back in full screen.

## [0.30.79](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.79) (2026-12-19)

Promotes 0.30.79-dev.2 to the stable channel. Waze 5.29.5.0 is the stable target; Waze 5.30.0.0 stays experimental.

- **Waze: 5.30.0.0 support (experimental).** The bundle patches Waze 5.30.0.0 and 5.29.5.0. 5.30.0.0 is marked experimental in Morphe Manager; 5.29.5.0 stays stable. Waze 5.29.0.0 and 5.28.4.900 are dropped. All 42 rows apply cleanly on both.
- **Waze: Stop signs on the map.** Opt-in under Forsigh Patches > Alerts with no bundled pack; fetching a city or country and importing an offline SQLite pack both work on 5.30, and its rows, database status, fetch dialog and result messages follow the selected language.
- **Waze: Driving assistant and translations.** Driving assistant is ported to 5.30, including the fuel search hook and the map and car screens; missing translations for Hide recent destinations and dialog buttons are filled in.
- **Waze: Car alerts as notifications were removed**, since they only worked on 5.28.4.900.

## [0.30.79-dev.2](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.79-dev.2) (2026-12-18)

- **Waze: Stop signs on the map now speaks every panel language.** Its rows, database status, fetch dialog and result messages follow the selected language; all 34 non-English languages are complete.
- **Waze: missing translations for Hide recent destinations and dialog buttons are filled in.**

## [0.30.79-dev.1](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.79-dev.1) (2026-12-18)

- **Waze: 5.30.0.0 support (experimental).** The bundle now patches Waze 5.30.0.0 and 5.29.5.0. 5.30.0.0 is marked experimental in Morphe Manager; 5.29.5.0 stays stable. Waze 5.29.0.0 and 5.28.4.900 are dropped. All 42 rows apply cleanly on both.
- **Stop signs on the map:** still opt-in under Forsigh Patches > Alerts, with no bundled pack. Fetching a city or country and importing an offline SQLite pack both work on 5.30.
- **Driving assistant:** ported to 5.30, including the fuel search hook and the map and car screens.
- **Car alerts as notifications:** removed, since it only worked on 5.28.4.900.

## [0.30.78-dev.6](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.78-dev.6) (2026-12-17)

- **Waze: Stop signs on the map.** New opt-in row shows OpenStreetMap stop signs at junctions on the map. Turn it on in Forsigh Patches > Alerts. No pack is bundled: import a SQLite pack or use Fetch stop signs for a city or country. Data © OpenStreetMap contributors (ODbL). Waze 5.29.5.0 and 5.29.0.0.
- **Stop signs database import:** under the Stop signs row, the database row opens Android's file picker and accepts an offline SQLite file with a `stop_signs` table (`lat_e6`, `lon_e6`). Any country works; the panel shows the imported region. A bad file leaves the current pack untouched.
- **Fetch stop signs for a city or country:** the new panel row asks for a place name, downloads its OpenStreetMap stop signs over the internet, builds the same SQLite pack and keeps it offline. Typing a country or city name is enough; manual import still works without network.

## [0.30.78-dev.5](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.78-dev.5) (2026-12-17)

- **Waze: RadarBot's speed camera card stops inventing speed when you are stopped.** A zero speed from GPS is now believed instead of being replaced by position jitter; that was the phantom ~14 km/h on a stationary car (issue #56).

## [0.30.78-dev.4](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.78-dev.4) (2026-12-17)

- **Waze: Forsigh Patches menu now speaks 10 more European languages.** Bulgarian, Czech, Danish, Greek, Croatian, Lithuanian, Norwegian Bokmål, Romanian, Slovak and Slovenian are in the language picker, bringing the panel to 35 languages. Hungarian was already there as Magyar. Every panel string is translated, including the newer rows; Driving assistant and Stops are translated too.

## [0.30.78-dev.3](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.78-dev.3) (2026-12-16)

- **Waze: Driving assistant's camera distance is now labelled Camera card distance.** The setting previously called Alert distance only controls the assistant's camera card; Waze's own alert distances stay in the Alert distances sheet. All 24 Driving assistant translations updated; PR #53's automatic takeover is not included.

## [0.30.78-dev.2](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.78-dev.2) (2026-12-16)

- **Waze: Support Forsigh Patches row at the bottom of the Forsigh Patches menu.** It sits under the Language row and opens the same Buy Me a Coffee page linked from the README; optional, no nagging. All 25 panel languages included.
- **Waze: Report an issue now opens the GitHub issues list.** The existing issues are there to read first; the row says so before you open a new one.
- Carries every 0.30.78-dev.1 issue #51 change (five default-selected rows that start in stock state).

## [0.30.78-dev.1](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.78-dev.1) (2026-12-16)

- **Waze: five optional rows are now in the default selection but start in stock state (issue #51).** Extra map info, Hide recent destinations, Keep Waze alive, Resume drive prompt and Show FPS counter can be switched on inside Forsigh Patches without repatching; a fresh install behaves like stock Waze until you enable them.
- **Waze: Extra map info now has separate compass and toll-price switches.** Turning one on no longer forces both.
- **Waze: Keep Waze alive now has duration pickers inside the panel.** Phone background time and Android Auto reconnect time can each be set from 5 to 60 minutes, or left as patched.
- **Waze: existing fixes stay in place.** Raitofod's PR #50 changes, including the GO NOW wait fix, and the 2.9.0 patcher toolchain are unchanged. Bigger alert pins and UI Themes remain build-time opt-in.

## [0.30.77](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.77) (2026-12-16)

Promotes 0.30.77-dev.3 to the stable channel. Held back nothing: the Driving assistant preview, panel language switch, changelog links and Morphe patcher 2.9.0 are all in this build.

- **Waze: Driving assistant preview from PR #50.** Route, weather, police, speed and stop settings in a dedicated page; also fixes recent destinations breaking route-overview Go on 5.29.
- **Waze: panel language switch at the bottom of the Forsigh Patches menu.** Pick from the 25 languages the panel already carries; Follows Waze stays the default, and Driving assistant and Stops follow the choice.
- **Waze: release notes show the latest entries in Morphe Manager again (issue #49).** Every changelog heading now carries its release link.
- **Waze: built with Morphe patcher 2.9.0.** Users need Morphe Manager 2.11.0 or newer for this bundle.

## [0.30.77-dev.3](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.77-dev.3) (2026-12-16)

- **Waze: release notes show the latest entries in Morphe Manager again (issue #49).** Every changelog heading now carries its release link, the only heading form the Manager's parser reads.
- **Waze: panel language switch at the bottom of the Forsigh Patches menu.** Pick from the 25 languages the panel already carries; Follows Waze stays the default, and the choice also applies to the Driving assistant and Stops pages.
- **Waze: built with Morphe patcher 2.9.0.** Users need Morphe Manager 2.11.0 or newer for this bundle.

## [0.30.77-dev.2](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.77-dev.2) (2026-12-16)

- **Waze: Driving assistant preview (PR #50 by Raitofod).** New Driving assistant row adds a page of opt-in driving tools on top of the dev.1 base: radar alert distance by speed band, live section control with advised speed, compact radar card, speedometer calibration, limit profiles, overspeed alert, weather on the route, fuel prices with multi-stop planning, Stops page, convoy, trip stats and Android Auto notices.
- **Waze: radar, map and UI theme fixes from PR #50.** Jam speed labels and route jams use Waze's measured traffic, extra stops behave like normal stops without duplicate-stop dialogs, the phone camera card stays off while Android Auto shows one, day-mode UI theme keeps Waze's light palette readable, and high refresh rate now lifts Waze's OpenGL 120 Hz limiter.
- **Waze: driving assistant is opt-in feature by feature.** Every tool starts off until turned on in Forsigh Patches -> Driving assistant; no API key or account is needed.

## [0.30.77-dev.1](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.77-dev.1) (2026-12-13)

- **Route-following radar alerts** (contributed by Raitofod, PR #46): Waze's own route geometry is read
  through its generated protobuf classes, so a camera's distance is measured along the road being
  driven instead of by straight line - bends included. `onRouteGeometryUpdatedJNI` is hooked, the two
  clear callbacks are logged, and any read failure leaves the radars on their free-driving behaviour.
- **Diagnostic logs row** (`Dzienniki`): one sheet with a masked report, save to Downloads, share,
  close. The report carries bundle/app/Android versions, the radar state and the log tail; no
  coordinates, no route points, no account data.
- **The panel follows Waze's language** for 24 languages instead of being English-only.
- **Failures in the route hook are contained.** The injected callback now wraps its whole body, so a
  bad read mid-route cannot propagate into Waze's native stack - it logs and returns.
- **Mood memory launches again** (issue #47). `MoodManager.o(...)` is static with no locals, so `p0`
  was the same register the body overwrote with the mood holder; the verifier rejected the class on
  launch (`VerifyError ... register v0`). The manager and the mood are stashed in statics at entry and
  re-applied by a no-argument helper before the return. The prefs Context comes from MoodManager's
  own methods now (`Lcom/waze/lo;->a()` no longer exists on 5.29.5.0 and never did on 5.28).
- Verified: 13 default rows applied with 0 failures on 5.29.5.0 and 5.29.0.0, 12 on 5.28.4.900;
  `verify-dex-branches` 463,924 methods / 0 broken targets; `verify-dex-frames` equal to the stock
  APK; the patched build boots to the map, the panel opens in Polish, the Logs sheet writes a 165 KB
  report with no positions in it, AMOLED night map renders 96% pure black after restart, 0 crashes -
  and the mood restore path was exercised with a saved pick (prefs rewritten on launch) and with an
  empty one (untouched).

## [0.30.76](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.76) (2026-12-09)

- **Waze 5.29.5.0 (versionCode 1030759) is supported.** Every row that ships for the 5.29 line now
  applies to it: 40 of 41, with `Car alerts as notifications` staying on 5.28.4.900 as it always has.
- **The settings text factory moved.** `Lcom/waze/ui/x/bh;.d(String)` is gone from this build; the same
  `static (String) -> n` now lives in `Lcom/waze/ui/ab/b;.d(String)`. The tree hook tries both shapes and
  takes the one that matches, so a re-lettered factory is found instead of claimed missing.
- 5.29.5.0 joins the version list (`5.29.5.0`, `5.29.0.0`, `5.28.4.900`); the 5.29-only rows
  declare both 5.29 builds, so nothing that needs the 5.29 model is offered to 5.28.
- Verified on the new build: 13 default rows applied with 0 failures, all 28 opt-in rows applied one by
  one, `verify-dex-branches` 463,820 methods / 0 broken targets, patch installs and boots, the settings
  entry opens the panel, a Night map pick of AMOLED renders 93.7% pure black after restart, 0 crashes
  and 0 ANRs. Regressions re-run: 5.29.0.0 13 applied / 0 failed, 5.28.4.900 12 applied / 3 skipped
  for the 5.29-only rows / 0 failed.

## [0.30.75](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.75) (2026-12-09)

- **Stable promotion of `0.30.75-dev.29`.** Same code, version string apart: `Forsigh Patches` opens
  from Waze's own settings list (PR #41 by Raitofod), speed-camera icons come through the map's
  marker pipeline, `Show FPS` keeps a phone and a car rate, and the compass keys move together.
- Skin writes are atomic (temp file + rename under one lock) and the FPS hook refuses a static frame
  method, so a future Waze build fails at patch time instead of assembling an invalid instruction.

## [0.30.75-dev.29](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.75-dev.29) (2026-12-09)

- **The panel is reachable from Waze's own settings**. `Forsigh Patches` is injected into the
  settings list (PR #41 by Raitofod), so it opens like a native screen instead of only through the
  floating pill, and the panel paints opaque - no stale map frame behind it.
- **Speed cameras are drawn with Waze's own marker pipeline.** With the Radarbot feed on, camera
  icons now come through the map's icon funnel (one pin per camera, real pin art) instead of a
  separate overlay.
- **The frame counter separates phone and car.** `Show FPS` keeps one rate per surface instead of a
  single shared number, and the car figure only appears when the car renderer is drawing.
- **Compass rows force both keys together**, so the on-screen compass and the tap-to-show behaviour
  cannot contradict each other.
- **Theme writes are atomic.** The picker's palette write goes to a temp file and renames over the
  live skin, and two writers serialise - a reader can no longer open a half-written file, which was
  the blank-map failure mode. `Where these live` / `Which rows act` stay gone.
- **FPS hook refuses a static frame method** and uses the range form above v15, so a future build
  fails at patch time instead of assembling an invalid instruction.

## [0.30.75-dev.28](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.75-dev.28) (2026-12-08)

- **The theme picker now drives the map even when the build already baked a theme.** The bytecode
  hook that rewrites the map palette was installed only when the patch option was set to `In-app`;
  for every other build a pick in the panel only rewrote files, and anything that re-extracted the
  skins put them back. The hook is now installed in every build, reads the picked slots first and
  falls back to the theme chosen at patch time, so `Stock` in the panel really returns the shipped
  palette instead of leaving the baked one in place.
- Both skin sets (`default/` and `default/experiment/`) are painted, as in dev.26.

## [0.30.75-dev.27](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.75-dev.27) (2026-12-08)

- **About section trimmed.** `Where these live` and `Which rows act` are gone from the panel;
  Version and Report an issue stay.

## [0.30.75-dev.26](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.75-dev.26) (2026-12-08)

- **The map theme is written when it is picked, not at launch.** `MapThemeHook.prepare` ran from
  `Application.onCreate`, in the middle of Waze's own skin unpack; on a device whose bucket gets
  the A/B `experiment` skin set that left the map surface blank (flat canvas, no roads). The picker
  now writes the palette itself, and the launch path touches no files - the extractor hook already
  paints skins as they unpack.
- **Both skin sets are painted.** Waze ships `skins/default/` and `skins/default/experiment/`; only
  the top-level four were rewritten, so a device reading the experiment set never saw the theme.

## [0.30.75-dev.25](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.75-dev.25) (2026-12-08)

- **Selecting an audio partner no longer crashes Waze.** `CustomAudioAppPatch` (from PR #30) calls
  `AudioApps.onTransportReady(...)` from Waze's media `onConnected`, but the extension class still
  carried only the older `addIfMissing(...)` that `SdkPartner529` injects - the two halves came from
  different PR states. The class now carries `addIfMissing`, `wake(...)` and `onTransportReady(...)`,
  and the picked-app set is written with `commit()` so it survives the immediate restart.

## [0.30.75-dev.24](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.75-dev.24) (2026-12-08)

- **The restart question survives the back gesture.** `./gradlew check` failed on
  `GestureBackNavigation`: on Android 16 the back gesture never reaches `onBackPressed`, so leaving
  the panel that way skipped "Changes made / Restart Waze now to apply them?". The panel now
  registers an `OnBackInvokedCallback` on API 33+ and keeps the legacy override for older releases.

## [0.30.75-dev.23](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.75-dev.23) (2026-12-08)

- **Extension lambdas keep their own names.** From PR #38 `a887ebf`: `-dontobfuscate` stops R8
  renaming each extension's synthetic lambdas to top-level `a`, `b`, `c`; two extensions merged into
  Waze then collided and the injected code ran the wrong class. The published-entry-point `-keep`
  is back in the same file, so `io.github.forsigh.waze.extension.**` cannot be stripped either.

## [0.30.75-dev.22](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.75-dev.22) (2026-12-08)

- **Raitofod's audio picker work, ported from PR #30** (`147c627`, `a2ac9a9`): a picked app's
  sub-folders now open in Waze's own audio list, folder rows stay with their app, the list keeps
  its scroll position, the picker is translated into Waze's languages, and the player buttons wake
  a picked app whose process died.
- **The AUDIO section stays visible.** Taking the PR file dropped the `audio_apps` manifest flag,
  which gates that whole section - the same trap that made the panel look empty before. The patch
  now declares the flag itself.

## [0.30.75-dev.20](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.75-dev.20) (2026-12-08)

- **Raitofod's latest radar review, ported.** From PR #39 `d2869fe`: cameras off now means
  nothing downloads and nothing listens for location, switching them on starts the feed at once
  (car screen included); a forced refresh is forced for every country, not just the first; the
  fix age uses the boot clock so a hand-set phone clock no longer drops every fix as stale;
  stopping the location listener twice is harmless; the same camera is not announced again when
  the card briefly disappears or the data refreshes; and over a camera's limit within 500 m the
  beep repeats every 1.5 s until the driver slows down or passes it, section controls excepted.

## [0.30.75-dev.19](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.75-dev.19) (2026-12-08)

- **The panel has an entry point again on 5.29.** Waze draws its menu with Compose now and no
  longer instantiates `SettingsNavHostFragment`, so the row this build used to inject had nowhere
  to go: the hook applied, the class was present, and no call ever ran. A small "Forsigh Patches"
  pill now sits bottom-right over the map and opens the same panel; it is added from the activity
  watcher registered on `Application.onCreate`, which does run.
- **The old paths stay.** The settings row and the drawer anchor still run where Waze still has a
  view list to insert into, so older targets keep their in-list row.
- **No stray row on the map.** The structural gate now needs six children, four clickable and five
  labelled, which the map's sheets do not satisfy.

# Changelog

## [0.30.75-dev.6](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.75-dev.6) (2026-12-08)
- **The settings row no longer depends on English.** `SettingsBar` found its insertion point by the
  words "Privacy" / "About" / "Account and login"; on a Polish, German or any non-English phone those
  strings never match, the row was skipped and the failure was swallowed by `catch (Throwable)`. It now
  falls back to the settings list container found by shape - a vertical list with several clickable
  rows - so the row appears in every language.
- **The row belongs to Settings, not the drawer.** The structural fallback also matched the side
  drawer's list, so on a non-English phone the row appeared with the menu instead of inside
  Settings. A drawer ancestor now disqualifies a list, and the label stays "Forsigh Patches" in
  every language while the panel itself stays English.
- **Only the Settings screen gets the row.** Waze instantiates the settings nav host inside
  MainActivity as well, where the list beneath it is the side drawer - that is where the row kept
  landing. Insertion is now gated on the owning activity being a settings activity, which is
  language-independent; the drawer stays untouched.
- **The row needs no language at all.** The English words are now only a style hint; when they do
  not match, the list is found by structure, and if the settings screen is not a plain vertical
  list the bar is pinned to the bottom of the settings frame with the content padded clear.
  Label stays "Forsigh Patches" and the panel stays English in every locale, including ones
  Waze does not translate yet.
- **Speed cameras, in our own menu.** Port of PR #39's Radarbot feed onto the 0.30.75 panel instead of
  its Mod settings page: two rows in Alerts (*Speed cameras*, off by default, and *Camera units*:
  Waze / km/h / mph), the feed started from `MainActivity.onCreate`, and the Android Auto card hooked
  on Waze's car session and alert box. Runtime code lives in our extension as `audioapps.radars`, with
  no lambdas, because D8's default-package synthetics collide with Waze's classes. Verified on 5.29:
  the France database downloads (3,845 rows, ETag kept), the card fires 890 m out ("FIXED SPEED
  CAMERA", 46 km/h against a 90 limit), units persist, no crash.

- **Customization section, and an exit prompt.** The map rows are now part of *Customization*, with the UI
  chrome themes beside them: *Day UI theme* and *Night UI theme* report the palette the APK was built with
  (the patch writes it into the manifest, because compiled resources cannot be swapped at runtime).
  Leaving the panel with changes parked now asks "Changes made - restart Waze now?" with Yes / No; Yes
  relaunches and clears the queue, No closes and keeps it.

- **Rows can set a value, not just on/off.** ConfigGate now answers with the value picked in the panel
  when one is set, so keys that used to be frozen at patch time can be changed inside Waze: *Auto zoom
  mode* (patched value / off / on / by speed) and *Limit sign style* (patched value / US rectangle /
  world circle) are the first two. Picking "patched value" deletes the override. Verified on 5.29 by
  logcat at launch: `ForsighConfigGate: value CONFIG_VALUE_ROUTING_AUTO_ZOOM = no` and
  `CONFIG_VALUE_MAP_SPEEDOMETER_STYLE = world` come from the panel's picks, and the reset removes the
  key with no log line.

- **Runtime patches have their own screen.** The read-only rows no longer sit inline: one row at the
  bottom of the panel opens *Runtime patches*, which lists what this build carries and what it skipped.
  Verified on 5.29: the row reads "2 patches run on their own", the screen shows *Built into this APK*
  (Bigger alert pins, Unlock driver moods) and *Not in this build*, and Back returns to the panel.


- **The in-app menu is split by what a tap can do.** Switchable rows sit under *More patches*; everything
  wired in with nothing to switch sits under *Always on*; patches this APK does not carry are named once
  under *Not in this build*. The last row is *Report an issue*, opening this repository's issue page.
- **Alert distances are edited inside Waze** on 5.29: the Alerts row opens the folded sheet - level chips,
  per-alert steppers, enforcement zones, banner priority, alert refresh rate - and what it writes survives
  a restart. Verified on device: choosing `Heavier` and relaunching Waze put 1200 / 1200 / 2000 / 3000 /
  1000 / 2000 / 4000 into `com.waze.config.offline.xml`, with the base values saved first for the reset.
- **The panel opened with no lambdas.** D8's synthetic lambda classes land in the default package, where
  one collided with a Waze class and the screen died with `NoSuchMethodError`; anonymous listeners carry
  `ForsighSettingsActivity$N` names instead. Muted text contrast raised from 0.58 to 0.7 of the foreground.


**Forsigh Patches: a real row inside Waze's own settings, and a panel that looks like Waze.**

- **The native config writes now land.** Every helper that pushes values into Waze's own config store
  returned before its first write: the key check was inverted (`if-nez` where it had to be `if-eqz`),
  and on 5.29 the `ConfigManager` singleton field is declared but never assigned, so the write skipped
  even when reached. The instance now comes from Waze's DI getter when the field is unassigned. Alert
  distances, Car map zoom and the speed-camera sound option were the rows affected; confirmed on
  5.29.0.0 by reading `com.waze.config.offline.xml` back - the Heavier table is in the store
  (police 1200, crash 2000, jam 3000, cameras 1000/2000/4000) with the time-window switch off.

- **Forsigh Patches** is a row inside Waze's settings list, directly under Privacy, carrying the GitHub
  avatar; it scrolls with the list instead of floating over it, and it is inserted into the section it
  belongs to, not appended at the bottom.
- The row is cloned from Waze's own anchor row - height, icon slot, title typeface, size and colour,
  hairline and chevron - so a Waze redesign drags it along instead of leaving a foreign entry behind.
- The panel behind it paints itself in the host's colours: the background, title colour and accent are
  sampled from the Waze row that opened it, including the row drawable unwrapped out of ripples and
  layer lists. Waze's day theme gives a white panel, its night theme `#202124`, and its AMOLED themes
  pure black; nothing is hardcoded to light or dark any more.
- Every patch in the bundle is listed in the menu: 35 catalogue rows plus dedicated rows for Audio
  apps, Theme, No duplicate car alerts, Resume drive prompt and Forsigh Patches itself - all 40
  accounted for, with anything missing from the build greyed out as "Not built into this APK".
- Rows that only take effect on the next Waze start now say so and park a restart: the car-session
  keys, keep-alive, the audio-partner list and live drive sharing. Every other switch is read when it
  matters and applies immediately - no restart prompt for a change that already took effect.
- The restart bar appears only while something is parked ("N changes will apply when Waze restarts"),
  warns once that the car screen drops, and clears the count when Waze relaunches.
- The panel names the bundle it is running in, read from the manifest meta-data the settings patch
  writes; `verifyVersion` fails the build when that number and `gradle.properties` disagree.
- A row that opens one of our screens is gated on a build-time manifest flag, and every launch goes
  through a guard, so a build without that patch cannot crash Waze with a missing activity.
- The panel and the theme picker follow Waze's configuration changes and recreate themselves instead of
  showing stale colours, and switches carry a TalkBack description with their state.
- 40 patches in the bundle, 39 selectable per build; the row and the panel verified on both 5.28.4.900
  and 5.29.0.0 - row under Privacy, panel open, correct version string, crash buffer empty.
## [0.30.74.1](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.74.1) (2026-12-06)

**Hotfix: the audio-partner rows no longer break 5.29 builds, which is what made Waze's dark mode
look dead on Android Auto.**

On 5.29 those two rows wrote 5.28 partner shapes into the obfuscated `aw`/`av` model. The verifier
rejected `com.waze.sdk.aw.h(Context, boolean)` - the method `car_lib` loads for the car screen - so the
app died with `VerifyError` before the navigation screen could honour the night mode. Reported as
"dark theme in AA" (issue #35) and as a dark-mode toggle that does nothing.

- Both audio-partner rows stand down on 5.29 instead of patching: they log the stand-down and change
  nothing, so the build starts and every other row behaves.
- 5.28.4.900 builds are untouched - the guard only fires when the obfuscated 5.29 model exists.
- The real 5.29 registration lives on the dev line (0.30.75); it changes the entry class, the method
  and the register set, so it is not backportable as a small fix.
- Verified on Waze 5.29.0.0: bundle applies, app boots, crash buffer clean, dark mode Off -> 249.9 and
  On -> 38.3 mean map brightness, and `verify-dex-branches.py` reports 0 broken branch targets across
  462,990 methods.

## [0.30.74](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.74) (2026-12-06)

**5.29.0.0 is a normal target now, and the audio rows stopped being twins.**

- **Nothing is experimental any more.** 5.29.0.0 is listed first and 5.28.4.900 right after it, both
  without the flag, so nobody has to turn on *Pre-release patches* and *Experimental app versions* to
  see the newer build. Both keep 38 rows; the only single-build rows are `Car alerts as notifications`
  on 5.28 and `No duplicate car alerts` on 5.29.
- **One audio-partner row per feature again.** The `(5.29)` twins are gone: the row detects which
  partner model the APK carries and registers there - `aw.h` with the `h()` append on 5.29,
  `SdkConfiguration` on 5.28. Two rows for one feature meant people could enable both and get the
  registration twice; now there is nothing to double.
- 39 patches in the bundle, 38 selectable per build.
- Verified: the audio row and the YouTube Music row each apply `rc=0` on 5.28.4.900 and on 5.29.0.0,
  with the 5.29 runs logging `appended to h() output`.

## [0.30.73](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.73) (2026-12-06)

The audio-partner rows on 5.29 now fill the list the screen actually reads.

- **Why the list stayed empty.** Registration was not the problem: on a real phone the scopes
  preference carried `com.music.bitchord` = `0x10200000` and `com.google.android.apps.youtube.music`
  = `0x10200001`, both with the partner-tested bit. The audio screen does not read that map, it calls
  `aw.h(Context, boolean)`, which rebuilds the list and re-filters every entry - the config gate, the
  audio-extension flag, `t(scope, package)` and `av.g(context)`. Our entries passed the map and died
  in that filter.
- **The row appends after the filter.** Each partner is looked up with `aw.c(package)` - the same map
  the scopes came from - and added to the list `h()` is about to return, skipped when it is already
  there. The 5.29 twin and the plain audio row both do it.
- Verified: both rows patch `rc=0`, `1 partner(s) appended to h() output` and
  `2 partner(s) appended to h() output`; the patched 5.29 build installs and launches on the API 35
  AVD with an empty crash buffer and no `VerifyError`/`IllegalAccessError`/`NoSuchMethodError`.
  The dex carries the block inside `h(Context, boolean)`, checked with `dexdump`.
- Still open: the partner screen on a device that has BitChord and YouTube Music installed.

## [0.30.72](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.72) (2026-12-06)

Two fixes on the 5.29 audio rows, both from a real patch run that failed.

- **The 5.29 row has its gear icon back.** Splitting the row into per-build twins dropped its
  `audioApp` and `audioAppName` option declarations, so the Manager had nothing to put behind a gear
  and the body had no values to read. Both keys are declared again; `options-create` lists them on
  both audio rows.
- **A mislabelled APK can no longer kill the run.** The plain 5.28 row was applied to a 5.29 APK and
  died at `Could not find class: Lcom/waze/sdk/SdkConfiguration;`. It now registers through the 5.29
  partner model when the APK has it, and only the 5.29 twin keeps the hard refusal.
- Verified: plain row on 5.29, twin on 5.29, plain on 5.28 all `rc=0`; twin forced onto 5.28 aborts
  with the pinned-version message.

## [0.30.71](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.71) (2026-12-05)

Rows that need different bytecode now ship as different rows, in the same bundle and under the same
version number.

- **Two audio-partner rows, one per build.** `Any audio app as a Waze audio partner` and
  `YouTube Music as a Waze audio partner` keep the 5.28 `SdkConfiguration` path; the `(5.29)` twins
  require the `aw.h` partner model and throw when it is missing instead of writing 5.28 appends into
  a build that cannot take them. `Car alerts as notifications` (5.28) and `No duplicate car alerts`
  (5.29) stay single, pinned rows.
- 41 rows in the bundle, 38 selectable on each version, three exclusive per side. Each version's
  selection skips the other's rows with `incompatible with com.waze <version>`.
- Verified: full row set on each APK `rc=0`; forcing either twin onto the wrong build aborts with an
  explicit exception.

## [0.30.70](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.70) (2026-12-05)

One bundle, both Waze builds: **5.28.4.900 stays the recommended target, 5.29.0.0 is offered as
experimental beside it.** No more choosing between two bundles to get both.

- **5.28 support restored inside the same bundle.** The rows are still anchored on 5.29, but every
  one of them was probed row by row against a clean 5.28.4.900 APK and applies there: 38 rows on
  5.28, 38 on 5.29, one version-specific row skipped on each side.
- **Fixed: the 5.29 partner path hijacked 5.28.** `hasPartnerModel529()` checked only for the class
  `Lcom/waze/sdk/aw;`, and 5.28 ships a class of that name for something else, so every 5.28 patch
  run died at "no method in Lcom/waze/sdk/aw; reads the partner input list". The check now requires
  the partner input list `aw.h` to actually be read inside a method, which is what 5.29 added and
  5.28 does not have. With that, the audio rows fall through to their 5.28 `SdkConfiguration` path
  again.
- **"Car alerts as notifications" is back, pinned to 5.28.** 5.29 removed
  `CONFIG_VALUE_CAR_LIB_ALERTS_USING_NOTIFICATION`, so the row is declared for 5.28 only and is
  skipped, with a reason, on 5.29. It was dropped from the 5.29-only bundles; it was never broken on
  the build it was written for.
- Verified: 0.30.70 applies 38/38 selectable rows on both 5.28.4.900 and 5.29.0.0, `rc=0`, with the
  one expected `Skipping ... incompatible` line per version. 5.28 has the bundle from 0.30.67's row
  set; 5.29 keeps the dev.7 row set.

## [0.30.69-dev.7](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.69-dev.7) (2026-12-05)

A row that forces a config key this build does not declare now fails the patch run instead of
installing and changing nothing. No row behaviour changed for builds where the keys exist.

- **Config overrides fail loudly when a row goes dead.** `configOverridesPatch` already skipped keys
  missing from `ConfigValues` (that is what stopped the 5.25.90.900 `NoSuchFieldError`), but a row
  whose *entire* key set had been dropped still reported `Applied` and did nothing. Any row that
  reaches the override registry with zero surviving keys now throws
  `PatchException: row '<id>' forces N config key(s) and none of them exist on this build`,
  naming the row and the keys. Partial matches still apply and still log what was missing.
- **Per-row key manifest.** Every row now emits
  `configOverridesPatch: manifest <id> -> KEY1,KEY2,...` in addition to the `n/n written` line.
  That is what the dex audit compares against: an optional row that is off contributes no keys, so
  an audit that reads the sources alone reports false holes (it reported four on dev.6 that were
  options nobody had enabled).
- Verified on 5.29.0.0 dev.7: 38 rows applied, 0 failed, all 33 recorded config keys present as
  injected force-return stanzas in the getters.

## [0.30.69-dev.6](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.69-dev.6) (2026-12-04)

Launch crash fixed, reproduced and verified on an Android 15 emulator.

- **Fixed: `ClassCastException` on the first server config sync.** "New alert icons" injected
  `check-cast p0, Lcom/waze/ConfigManager;` at the tail of
  `ConfigManagerBase.onConfigSyncedFromServerJNI()`, assuming the callback receiver is a
  `ConfigManager`. On 5.29.0.0 it is not:
  `java.lang.ClassCastException: com.waze.native_managers.j cannot be cast to com.waze.ConfigManager`.
  The row now only registers its key in the shared override registry; the existing, tested native
  writer emits the call. No bespoke smali in that callback any more.
- **Fixed: `VerifyError` from the stopgap version of the same row.** Resolving the singleton instead
  of casting still appended a block with an `if-eqz` whose target landed inside an earlier
  instruction once the block shifted; ART then rejected `ConfigManagerBase` and with it
  `ConfigManager`. Emission through `configOverridesPatch` avoids appending to that method at all.
- The row now appears in the per-row accounting (`New alert icons -> 1/1 key(s) written`) instead of
  silently writing through a path nobody measured.

Verified: merged 5.29.0.0 APK (base + arm64_v8a + xxhdpi + en), 38 rows applied / 0 failed, patched
and signed, installed on API 35 `google_apis_ps16k` (arm64 translation); three cold starts, live pid
each time, empty crash buffer, 462,993 methods scanned with 0 broken branch targets. A control build
without this row also launches clean, so the crash is attributable to this row alone.

> **Dev builds withdrawn (2026-12-04, superseded by dev.7).** The 0.30.69-dev.0 to dev.5 builds
> crashed on launch and were pulled from the served channel. The crash was a `ClassCastException` in
> the new alert-icon row and is fixed from dev.6 onward. dev.7 is re-verified on an API 35 emulator
> (3 cold starts, 4-minute soak, 0 FATAL/ANR, live map) but has **not** been retested on a physical
> device. **0.30.67** remains the stable for 5.28.4.900.

## [0.30.67](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.67) (2026-11-27)

Stable build for Waze **5.28.4.900**. Both additions are off by default, so an existing setup
behaves exactly as it did on 0.30.66 until you switch them on.

### New
* **Unlock driver moods** gained an option, off by default: *Keep my mood after a restart*. Waze applies the account's mood from its profile every time Waze starts, so a mood the account does not own disappears on the next launch. With the option on, the pick is remembered in Waze's own config store and put back on every mood refresh.
* **Accept AARE as car host** (new row, off by default) turns off Waze's host validation so its car screen opens under AARE instead of only under Google's projection app. It flips one config Waze already reads in `WazeCarAppService.createHostValidator`, so no library code is touched and a normal Android Auto session still works.

## [0.30.66](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.66) (2026-11-23)

Stable build for Waze **5.28.4.900**. Result of a row-by-row audit that treated every patch as
broken until its change could be shown reaching the code that consumes it.

### Fixed
* **Cameras & hazards**: crosswalks were only switched on in the settings screen. The announcement
  keys (`NOTIFICATIONS_ON_ROUTE_PERMANENT_HAZARD_*CROSSWALK`) are now set too, so a mapped crosswalk
  warns instead of only drawing.
* **Lane guidance**: the consumer ANDs three flags; `LANE_GUIDANCE_USER_ENABLED` was never forced, so
  the row could do nothing.
* **Live drive sharing**: the map entry point also requires `SHARE_DRIVE_BUTTON_BACK_ENTRY_POINT_ENABLED`;
  forcing only the feature flag left the button hidden.
* **Remove ads**: search results carry their own gates (`SEARCH_ADS_FEATURE_ENABLED`,
  `SEARCH_ADS_IN_CAR_FEATURE_ENABLED`), now forced.
* **YouTube Music / Any audio app**: both appended their entries after the roster had already been
  measured, so the partners never entered the list. The length is now reloaded before the roster is
  sized.
* **Hide recent destinations**: the empty protobuf was written into the wrong register and callers
  received `null`; it now returns a well-formed empty array.
* **Picture-in-picture**: touches were routed to a hard-coded view id that is a different view on this
  build; the map is now resolved by name.
* **Car map zoom**: the native write hung off an unrelated Java setter, unguarded. It goes through the
  shared guarded helper now, so it lands on every config sync.
* **Allow high refresh rate**: `const-wide/high16` truncates the double (90 Hz became 88, 165 became
  160); such rates are refused instead of silently changed.
* **Instrument cluster**: the "large layout" option was actually Waze's light-commercial-vehicle
  support and was on by default. Off by default, renamed and described honestly.
* **Smoother Android Auto map**: dropped `AAP_USE_NORMAL_CAR_GPS_UPDATE_RATE`, which Waze removed in
  this version.

### Added
* Every recorded config key is mirrored into Waze's native config store, including strings, and
  `tools/check-native-coverage.py` fails a build when a forced key is missing from it.
* Choice options now reject unknown values. A label passed where a value token belongs used to apply
  cleanly and change nothing; it now aborts with the list of accepted values.

## [0.30.66-dev.6](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.66-dev.6) (2026-11-22)

Development build for Waze **5.28.4.900**. Fixes the "Alert distances does nothing" report (issue #24).

### Fixed
* **Alert distances** now writes the chosen distances into Waze's native config store, not just the Java config getter. The alert engine reads its policy natively, so the previous build could apply cleanly and change nothing - exactly what the report described. Both sync callbacks re-apply the values after a server config sync.
* The row is **off by default** and its level defaults to **Moderate**. It used to be on by default with level Standard, which writes Waze's own numbers back - a row that looked enabled and did nothing. Standard now writes nothing at all rather than a guessed set of defaults.

### Added
* **Speed cameras - all types** option (`CONFIG_VALUE_ALERTS_ALERTER_ALERT_DISTANCE`). In most countries Waze uses this single distance for every camera type, so the three enforcement-zone distances alone did not move normal camera alerts.

### Changed
* `CONFIG_VALUE_ALERTS_MAX_TRIGGER_TIME_ENABLED` is forced **off** for Moderate and Heavier. Waze's server turns it on, and with it on an alert is only announced as far ahead as the car drives in 22 seconds (30 for police, 200 m minimum) - which is why wider distances never showed. Same conclusion as bearinmindcat/morphe-patches, issue #157 there.

## [0.30.66-dev.5](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.66-dev.5) (2026-11-22)

Development build for Waze **5.28.4.900**. Adds UI chrome themes and five map palettes.

### Added
* **UI Themes** replaces the "AMOLED Dark Mode For UI" row. One row, two pickers: Light theme (Stock, Pure White, Paper, Porcelain, Linen) and Dark theme (Stock, AMOLED Pure Black, AMOLED Ink, AMOLED Slate, Dark Graphite, Dark Navy). AMOLED Pure Black reproduces the old row exactly. Dark themes repaint the night surface family and the five Compose palette literals; light themes retarget the Material 3 light colour roles (`m3_sys_color_light_*`) plus `background_default`. Body text stays at 15:1 or better and muted text at 5:1 or better on every palette.
* **AMOLED Rose, AMOLED Copper, AMOLED Lime, AMOLED Sand, AMOLED Steel** map themes for the Theme row, day and night slots. Each keeps the three-slot road ramp on a true-black canvas with street contrast at 6.5:1 or better.

### Changed
* The old row name is gone; anyone who had it ticked needs to pick **AMOLED Pure Black** in the new row's Dark theme picker to keep the same look.

## [0.30.66-dev.4](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.66-dev.4) (2026-11-21)

Development build on top of 0.30.65, for Waze **5.28.4.900**. Nothing changes for anyone on 0.30.65.

### Added
* **Remove telemetry** (Privacy & Updates, off by default) - Crashlytics disabled through its own manifest flag *and* through Waze's runtime re-enable in `com.waze.crash.g.d()`, plus Firebase Performance deactivated. Waze 5.28.4.900 ships no Firebase Analytics SDK, so no Analytics flag is written.
* **No usage stats** (Privacy & Updates, off by default) - Waze's own stats module switched off, its stats dispatcher returned at entry, the two thread-responsiveness monitors disabled, and the Android Auto screen-push latency report folded in.

### Changed
* `No Android Auto telemetry` is no longer a row of its own; its key now lives inside **No usage stats**, so the privacy category has two toggles instead of three.
* The patch-list generator now takes the newest `.mpp` in `build/libs/`; a stale artefact used to win, which silently published a list one release behind the bundle.

## [0.30.65](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.65) (2026-11-21)

Support for Waze **5.28.4.900** (versionCode 1030753), and a rule change in how bundles declare what they fit.

### Changed
* **One bundle, one Waze version.** Every row now declares exactly the build it was verified against, so the Manager shows `5.28.4.900` instead of a version list or "Any". Patch an APK from a different Waze build and every row is skipped as incompatible instead of applying half-way and crashing - which is what happened to people who ran the PiP row on 5.26.1.0.
* `0.30.64` is re-issued with the same rule and pins `5.27.90.900` (versionCode 1030751). Use 0.30.64 while your Waze is 5.27.90.900, and 0.30.65 once it is 5.28.4.900.

### Added
* Waze 5.28.4.900 support: 36/36 rows apply on the apkmirror 2arch/6dpi bundle, 466,083 methods, 0 broken branch targets, 0 out-of-frame registers.

## [0.30.64](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.64) (2026-11-19)

Promotes the experimental line since 0.30.61 to stable.

### Added
* **Any audio app as a Waze audio partner** - declare any package in `<queries>`, add it to Waze's partner roster, report it as installed, carry it past the `getPartnerAudioApps()` filter, register it without the Waze SDK callback and write it into `appConfigs`. Verified with BitChord: it appears in Waze's audio partner list and is detected as a partner.

### Fixed
* **Picture-in-picture** crashed Waze on 5.26.90.901 and later (issue #22). The injected `onResume` called `invoke-super` on a hardcoded `com.waze.bv`, which stopped being `FreeMapAppActivity`'s superclass once Waze re-obfuscated it (`bq` on 5.27.9x, `br` on 5.27.4.900), so ART rejected the class at load. The superclass is now read from the class being patched.
* The audio partner row no longer crashes the settings screen: the injected roster code reads the real register frame (`aq.e` is `.registers 6`, `aq.d` is `.registers 2`) instead of the padded frame the patcher reports.

### Changed
* Every patch pins an explicit Waze version list instead of a catch-all, so unsupported versions no longer offer a patch that cannot apply.

## [0.30.63-dev.11](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.63-dev.11) (2026-11-19)

### Fixed
* **Picture-in-picture** crashed Waze on 5.26.90.901 and later: the injected `onResume` called `invoke-super` on a hardcoded `com.waze.bv`, which stopped being the superclass once Waze re-obfuscated the activity. ART rejected the class at load. The superclass is now read from the class being patched (closes #22).

## [0.30.63-dev.10](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.63-dev.10) (2026-11-18)

### Changed
* The custom audio app is now written into the map the audio partner list is built from, and again at the top of the list call itself, so the row no longer depends on when Waze refreshes its partner roster.

## [0.30.63-dev.9](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.63-dev.9) (2026-11-18)

### Fixed
* The custom audio app never appeared in Waze's audio player list even though it no longer crashed. The roster append ran after Waze had already measured the partner arrays, so the extra entry was never copied, and the list filter rejected any package without an `ACTION_INIT` receiver. Both are handled now; the filter bypass is limited to the configured package.

## [0.30.63-dev.7](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.63-dev.7) (2026-11-18)

### Fixed
* Waze crashed as soon as the audio partner switch was turned on with 0.30.63-dev.6 installed. The new custom audio app row is withdrawn from the bundle until it is reworked; everything else is unchanged.

## [0.30.63-dev.8](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.63-dev.8) (2026-11-18)

### Fixed
* The custom audio app row crashed Waze because its injected code used registers outside the method frame; Waze rejected the class as soon as the audio partner list was touched. The frame is now read from the untouched original method, and the patch refuses to build if its code would not fit.

### Added
* The row is back, off by default: **Any audio app as a Waze audio partner** (package and label are options, default BitChord).

## [0.30.63-dev.6](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.63-dev.6) (2026-11-18)

### Added
* New row, **Any audio app as a Waze audio partner**: adds a music app of your choice to Waze's audio player even though it has no Waze SDK. It needs a media browser service, the same one Android Auto uses; default is BitChord, and any package name can be typed in the row's options. Tested to apply on 5.27.90.900 and 5.27.4.900.

### Changed
* The YouTube row is now called **YouTube Music as a Waze audio partner**, and its description names both apps it covers.

## [0.30.63-dev.5](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.63-dev.5) (2026-11-18)

### Fixed
* Launch crash in 0.30.63-dev.4. The audio partner entries were appended before Waze had loaded its partner arrays, and those arrays are null at cold start, so the app died on open. The append now happens inside `getPartners()` after Waze's own null checks, and the entries carry their Play Store link instead of an empty string.

## [0.30.63-dev.4](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.63-dev.4) (2026-11-18)

### Changed
* The audio partner row now adds its entries to Waze's own partner arrays instead of building a partner object itself, so Waze builds every entry and runs its own install check. The forced availability result is gone with it.

## [0.30.63-dev.3](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.63-dev.3) (2026-11-17)

### Fixed
* Audio partners (YouTube Music, Morphe YouTube Music) stopped connecting after the dev builds. This build is the 0.30.61 source exactly - the Android Auto heads-up distance row is out as well, since its three config keys were never confirmed on 5.27.90.900 and a wrong key can poison the wait for the audio-extension flags.

## [0.30.61](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.61) (2026-11-16)

### Fixed
* Unlock driver moods works on Waze 5.27.90.900: the catalogue refresh moved to MoodManagerBase and its native calls now return protobuf bytes, so the row reads the flag register off the call instead of assuming v1.
* Morphe YouTube Music as a Waze audio partner works on Waze 5.27.90.900: Waze replaced the partner class with a runtime object (aw) and turned au into a four-field DTO, so the row now injects the right type and pins availability where the check actually lives.

## [0.30.60](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.60) (2026-11-15)

### Changed
* Built with Morphe patcher 2.4.0 and the 2.1.1 Gradle plugin, so the bundle matches current Morphe. Same rows, same behaviour on every supported build.

## [0.30.59](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.59) (2026-11-15)

### Added
* Waze 5.27.90.900 support.

### Fixed
* Hide recent destinations follows the history read to its new home in the start screen.

### Changed
* Unlock driver moods and the audio partner row are not offered on 5.27.90.900: Waze rebuilt both areas (JNI mood callbacks, a 4-argument partner holder) and they need reworking before they work there.

## [0.30.58](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.58) (2026-11-09)

### Added
* Resume drive prompt: hides the "resume the last trip" card on the phone and in the car.

## [0.30.57](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.57) (2026-11-09)

### Changed
* Morphe YouTube Music as a Waze audio partner: the "For root users" switch is gone. Both package ids are registered every time, so stock YouTube Music works with no option to set.

## [0.30.56](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.56) (2026-11-09)

### Fixed
* Waze crashed on launch when the audio-partner row was applied: the forced config values are now emitted one short block per key, which newer patchers assemble into valid bytecode.

## [0.30.55](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.55) (2026-11-09)

### Removed
* Hide launch logo, a switch that did nothing on current Waze builds.

### Fixed
* The audio-partner row now uses the stock YouTube Music icon instead of an empty tile.

## [0.30.54](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.54) (2026-11-08)

### Fixed
* YouTube Music shows up as an audio partner on phones where Morphe's root build keeps the stock package name.

## [0.30.53](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.53) (2026-11-08)

### Added

* Support for Waze 5.27.4.900

### Fixed

* patches for Waze now name the builds they support instead of claiming every version, so an untested Waze shows nothing to patch instead of failing halfway

## [0.30.51](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.51) (2026-11-04)

### Added

* Bigger alert pins (experimental): pin size picker - Stock, 1.25x, 1.5x, 2x, 3x - applied to the three Godot alert scenes inside Waze's own map pack

### Fixed

* Cameras & hazards: the camera chime below the limit now writes into Waze's own config store after every sync, so the native alert path can see it
* Hide recent destinations is offered only on the builds where its read bridge exists

## [0.30.49](https://github.com/Forsigh/waze-patches/compare/v0.30.48...v0.30.49) (2026-11-04)

### Added

* Waze 5.27.0.1 is a supported target - all 33 rows apply and the anchors still resolve

### Changed

* Waze patches are built against Morphe patcher 2.2.0, so newer Morphe Manager builds stop flagging the bundle as built for an older patcher
* Change Waze icon reads resources through the patcher's file list instead of walking a directory

## [0.30.48](https://github.com/Forsigh/waze-patches/compare/v0.30.47...v0.30.48) (2026-11-04)

### Changed

* Waze patches are now built against Morphe patcher 2.2.0, so new Morphe Manager builds stop flagging the bundle as built for an older patcher

## [0.30.47](https://github.com/Forsigh/waze-patches/compare/v0.30.46...v0.30.47) (2026-11-02)

### Fixed

* **Speedometer & limit sign** on Waze 5.26.90.901 - the beta moved the speedometer cluster, so the row now finds it again instead of failing when a size is picked

## [0.30.46](https://github.com/Forsigh/waze-patches/compare/v0.30.45...v0.30.46) (2026-11-01)

### Fixed

* **Change Waze icon** now follows the icon Waze actually ships: the beta renamed it, so the new artwork landed in a file the launcher never reads
* **Unlock driver moods** on Waze is anchored by the calls it makes, so it binds on both the beta and the older builds again

## [0.30.45](https://github.com/Forsigh/waze-patches/releases/compare/v0.30.44...v0.30.45) (2026-11-01)

### New

* Waze **5.26.90.901** support: all 33 rows apply to the new beta

### Fixed

* Waze moved four anchors in 5.26.90.901 - **Hide recent destinations**, **Skip sign-in**, **Unlock driver moods** and **Disable Play Store updates** were re-homed and verified again

## [0.30.44](https://github.com/Forsigh/waze-patches/compare/v0.30.43...v0.30.44) (2026-10-30)

### New

* **Launch screen background colour**: pick a preset (AMOLED black, Waze blue, green, transparent) or your own colour for the screen behind the Waze logo
* **Hide recent destinations**: keeps the places you drove to out of Waze's recent lists on the phone and in the car
* **Hide launch logo**: option on **Change Waze icon** that removes the ghost from the launch screen

### Changed

* Waze patches are now grouped into **UI Customization**, **Map & Alerts**, **Driving & Voice**, **Privacy & Updates**, **Android Auto** and **Experimental**

## [0.30.43](https://github.com/Forsigh/waze-patches/compare/v0.30.42...v0.30.43) (2026-10-29)

### New

* **Change Waze icon**: use the Forsigh Reaper, the stock ghost in any colour, or your own square image (PNG/JPG/WebP, 432x432 recommended)
* **Rename app**: changes the Waze name under the icon only; the package stays `com.waze`

## [0.30.42](https://github.com/Forsigh/waze-patches/compare/v0.30.41...v0.30.42) (2026-10-27)

### Fixes

* Removed **Car screen fits its window**: the row sized the car screen from the app window instead of the map pane, so the map centred on the whole display and got cropped at the media panel. Waze's stock sizing was already right.

## [0.30.41](https://github.com/Forsigh/waze-patches/compare/v0.30.4...v0.30.41) (2026-10-25)

### Android Auto

* **No Android Auto telemetry**: stops Waze sending Android Auto screen-switch timings to its analytics

## [0.30.4](https://github.com/Forsigh/waze-patches/compare/v0.30.3...v0.30.4) (2026-10-24)

### 🐛 Bug Fixes

* created_at without a timezone, the Manager cannot parse the Z suffix ([27e9533](https://github.com/Forsigh/waze-patches/commit/27e95337f130af0d42ccc4178a44e87fa2d810e3))

## [0.30.3](https://github.com/Forsigh/waze-patches/compare/v0.23.0...v0.30.3) (2026-10-23)

### Themes

* Waze: four brighter AMOLED themes - Lilac, Mint, Ice and Peach - so roads stay readable on a black map

### Changes

* Waze: the audio partner row is Morphe YouTube Music only again, the shape that works end to end
* Waze: the Picture-in-picture row now says its two known issues in the description - no touch on the floating window, and the UI does not scale down
* Waze: alert distance options state which value is standard, next to the number


## [0.29.1](https://github.com/Forsigh/waze-patches/compare/v0.29.0...v0.29.1) (2026-10-23)

### 📝 Documentation

* Waze: the Picture-in-picture row now states its two known issues in the description - no touch on the floating window, and the UI does not scale down

## [0.29.0](https://github.com/Forsigh/waze-patches/compare/v0.28.9...v0.29.0) (2026-10-23)

### ✨ Features

* Waze: the audio-partner row is renamed "Additional players as audio partners", since it now covers BitChord and Smart AudioBook Player as well as Morphe Music

## [0.28.9](https://github.com/Forsigh/waze-patches/compare/v0.28.8...v0.28.9) (2026-10-23)

### ✨ Features

* Waze: the audio-partner row also wires BitChord and Smart AudioBook Player, each behind its own gear, and opens Waze's availability check so installed players are not rejected

## [0.28.8](https://github.com/Forsigh/waze-patches/compare/v0.28.7...v0.28.8) (2026-10-23)

### 🐛 Fixes

* Waze: the lock-screen hooks are gone again. "Screen locked" on a floating Waze window is the phone's own lock screen, not Waze, so the toggle now only floats the map and routes its touches

## [0.28.7](https://github.com/Forsigh/waze-patches/compare/v0.28.6...v0.28.7) (2026-10-22)

### 🐛 Fixes

* Waze: the navigation lock is now switched off in all three places Waze stores it, not just one - the PiP window should stop reporting "Screen is locked"

## [0.28.6](https://github.com/Forsigh/waze-patches/compare/v0.28.5...v0.28.6) (2026-10-22)

### ⚠️ Experimental

* Waze: Picture-in-picture now switches the navigation lock screen off, so the floating map answers pan and zoom instead of sitting behind the "Screen is locked" state

## [0.28.5](https://github.com/Forsigh/waze-patches/compare/v0.28.4...v0.28.5) (2026-10-22)

### 📝 Documentation

* Waze: every alert-distance field now states the distance it leaves in place, so 0 is not a mystery number

## [0.28.4](https://github.com/Forsigh/waze-patches/compare/v0.28.3...v0.28.4) (2026-10-22)

### ⚠️ Experimental

* Waze: while floating, touch events are routed straight to the map view instead of the HUD - test build, the map should answer pan and zoom in the PiP window

## [0.28.3](https://github.com/Forsigh/waze-patches/compare/v0.28.2...v0.28.3) (2026-10-22)

### ♻️ Refactors

* Waze: Picture-in-picture always floats now and carries no options - the route-gated mode never fired on the phone

## [0.28.2](https://github.com/Forsigh/waze-patches/compare/v0.28.1...v0.28.2) (2026-10-22)

### ✨ New Features

* Waze: brought back Picture-in-picture as an Experimental row, marked with the known issue that Waze's UI does not scale down inside the floating window

## [0.28.1](https://github.com/Forsigh/waze-patches/compare/v0.28.0...v0.28.1) (2026-10-22)

### 🐛 Fixes

* Waze: Speedometer & limit sign now writes its config on its own, and both size menus open on 1.0x instead of an unlisted value

## [0.28.0](https://github.com/Forsigh/waze-patches/compare/v0.24.6...v0.28.0) (2026-10-22)

### ✨ New Features

* Waze: added Live drive sharing, extra map info (compass and toll prices), crosswalk hazards and a speed-bump switch in Alert distances

### ♻️ Refactors

* Waze: merged the speed limit, speedometer, camera and cluster rows into single rows with gear switches, 35 rows down to 28

## [0.24.6](https://github.com/Forsigh/waze-patches/compare/v0.24.5...v0.24.6) (2026-10-22)

### 🗑️ Removals

* Waze: dropped the floating window (picture-in-picture) row; Waze's UI cannot be scaled inside the PiP window

## [0.24.5](https://github.com/Forsigh/waze-patches/compare/v0.24.4...v0.24.5) (2026-10-21)

### ✨ New Features

* Waze: "Scaled down UI" rescales DisplayMetrics itself and pushes the change into the view tree, which Compose honours

## [0.24.4](https://github.com/Forsigh/waze-patches/compare/v0.24.3...v0.24.4) (2026-10-21)

### 🐛 Bug Fixes

* Waze: removed the density scaling that crashed Waze on startup (AppCompat declares attachBaseContext final)

## [0.24.3](https://github.com/Forsigh/waze-patches/compare/v0.24.2...v0.24.3) (2026-10-21)

### 🐛 Bug Fixes

* Waze: "Scaled down UI" now rebuilds the screen with a smaller density context, which actually reaches Compose

## [0.24.2](https://github.com/Forsigh/waze-patches/compare/v0.24.1...v0.24.2) (2026-10-21)

### ✨ New Features

* Waze: "Scaled down UI" halves the display density while floating, so Waze's panels fit the small window

## [0.24.1](https://github.com/Forsigh/waze-patches/compare/v0.24.0...v0.24.1) (2026-10-21)

### ✨ New Features

* Waze: "Just the map" now covers the panels with a black layer under the map instead of hiding views

## [0.24.0](https://github.com/Forsigh/waze-patches/compare/v0.23.9...v0.24.0) (2026-10-21)

### 🧹 Chores

* Waze: floating window is portrait only again, the wide option is gone

## [0.23.9](https://github.com/Forsigh/waze-patches/compare/v0.23.8...v0.23.9) (2026-10-21)

### ✨ New Features

* Waze: "Just the map" option hides everything around the map view while the window is floating

## [0.23.8](https://github.com/Forsigh/waze-patches/compare/v0.23.7...v0.23.8) (2026-10-21)

### 🐛 Bug Fixes

* Waze: removed the location read that broke GPS when entering the floating window

## [0.23.7](https://github.com/Forsigh/waze-patches/compare/v0.23.6...v0.23.7) (2026-10-21)

### ✨ New Features

* Waze: floating window shape - Wide uses Waze's landscape driving layout, which is mostly map

## [0.23.6](https://github.com/Forsigh/waze-patches/compare/v0.23.5...v0.23.6) (2026-10-21)

### 🐛 Bug Fixes

* Waze: "only while driving" now also floats when the phone is moving, so a route no longer needs Waze's native flag to read true

## [0.23.5](https://github.com/Forsigh/waze-patches/compare/v0.23.4...v0.23.5) (2026-10-21)

### 🐛 Bug Fixes

* Waze: floating window no longer blanks the app. The UI-hiding experiment is out until it can be done safely

## [0.23.4](https://github.com/Forsigh/waze-patches/compare/v0.23.3...v0.23.4) (2026-10-21)

### ✨ New Features

* Waze: custom alert distances are their own row, so the numbers only appear when you pick it

### 🐛 Bug Fixes

* Waze: picture-in-picture primes from three activities, covering phones where the map screen differs

## [0.23.3](https://github.com/Forsigh/waze-patches/compare/v0.23.2...v0.23.3) (2026-10-21)

### 🐛 Bug Fixes

* Waze: picture-in-picture now primes from the map activity, so it floats while navigating

## [0.23.2](https://github.com/Forsigh/waze-patches/compare/v0.23.1...v0.23.2) (2026-10-21)

### 🐛 Bug Fixes

* Waze: car screen row no longer produces a broken method on the car display
* Waze: new alert icons resolves its config id at runtime instead of a baked number

## [0.23.1](https://github.com/Forsigh/waze-patches/compare/v0.23.0...v0.23.1) (2026-10-21)

### ✨ New Features

* Waze: picture-in-picture while navigating, portrait window, route or always
* Waze: every camera type, including phone and lane cameras
* Waze: car trip text and large cluster view
* Waze: car screen fits its window, car map zoom, new alert icons

## [0.23.0](https://github.com/Forsigh/waze-patches/compare/v0.22.9...v0.23.0) (2026-10-20)

### ✨ New Features

* one Keep Waze alive row, Waze 5.26.0.0 support ([0d2c121](https://github.com/Forsigh/waze-patches/commit/0d2c121d2f8ea2b6036a73a1463c223dbda8005b))

## [0.23.0](https://github.com/Forsigh/waze-patches/compare/v0.22.9...v0.23.0) (2026-10-20)

### ✨ New Features

* one **Keep Waze alive** row, Waze 5.26.0.0 support

## [0.22.9](https://github.com/Forsigh/waze-patches/compare/v0.22.8...v0.22.9) (2026-10-20)

### 🐛 Bug Fixes

* speed-limit sign always, speedometer first-session gate, add size row ([1d35276](https://github.com/Forsigh/waze-patches/commit/1d352762253b34c8e474f0e93bf04b0af8d9ac6a))

## [0.22.8](https://github.com/Forsigh/waze-patches/compare/v0.22.7...v0.22.8) (2026-10-16)

### 🚀 Updated App Support

* Android Auto tuning rows - smoother car map, FPS counter, car theme ([3d00b69](https://github.com/Forsigh/waze-patches/commit/3d00b69c4de40289145a25ce593d17706a91952a))
* borrowed rows - speed-limit sign, no-AI, no-Assistant, report speed limit, stay awake, AA heads-up; ads/enforcement/alert-distance upgrades (bearinmindcat ports, our way) ([e188201](https://github.com/Forsigh/waze-patches/commit/e18820145c93941fa7943637328d66805f847417))
* car feature rows - instrument cluster, traffic meter, car alerts, keep-alive ([34e1760](https://github.com/Forsigh/waze-patches/commit/34e17609ba014f7bdddf538f10711417567bbdf7))
* group the Android Auto rows under their own Morphe category ([efac7ec](https://github.com/Forsigh/waze-patches/commit/efac7ec23dbf41e77c07d6872f811cc4134cb66e))
* move the experimental rows (FPS counter, stay awake, keep alive, instrument cluster, AA heads-up) into their own Morphe 'Experimental' category ([a259705](https://github.com/Forsigh/waze-patches/commit/a259705b1e4aa940126fda7c3a0db967f6e39a70))
* remove the Car screen follows the phone theme and Android Auto heads-up distances rows (28 patches) ([c100978](https://github.com/Forsigh/waze-patches/commit/c1009785fde5ddf01632db5bb22d06b2bfc35670))
* remove the No AI reporting and No Google Assistant rows (30 patches) ([a9c6a23](https://github.com/Forsigh/waze-patches/commit/a9c6a23c3553923867d73c1098ab4e08c4ab1d1c))
* rename 'UI AMOLED dark mode' to 'AMOLED Dark Mode For UI' ([81ef420](https://github.com/Forsigh/waze-patches/commit/81ef4204cb6ac2c2ad97756da5936ae105f2f78e))
* support Waze 5.25.90.900 beta - multi-version anchors (welcome g/v, privacy g/p, consents bi/b + ba/a, age factory b/l, mood gates t()/r()/p(), theme extractor g.h, config delegate o/aq) ([cb0c95a](https://github.com/Forsigh/waze-patches/commit/cb0c95a44026db1e92562b1a40e269b94c69f489))

## [0.22.7](https://github.com/Forsigh/waze-patches/compare/v0.22.6...v0.22.7) (2026-10-15)

### ♻️ Changed

* **UI AMOLED dark mode** now really blacks out Waze's built-in panels, and the "Where to?" search bar goes pure black with white icons and text

## [0.22.6](https://github.com/Forsigh/waze-patches/compare/v0.22.5...v0.22.6) (2026-10-14)

### ✨ New patches

* **Skip sign-in** boots Waze straight into the map as a guest
* **UI AMOLED dark mode** turns Waze's dark-mode backgrounds true black - bottom sheets, menus and dialogs; light mode stays as it is
* **Theme** picks the look of the Waze map for day and for night from one menu - the AMOLED family (AMOLED Pop has brighter roads), the Dark family and the light themes; map text follows the theme so it stays readable
* **Extended police & hazard alert distances** warns earlier in Waze, with a level picker: Stock (default), Moderate or Maximum

## [0.22.5](https://github.com/Forsigh/waze-patches/compare/v0.22.4...v0.22.5) (2026-10-13)

### 🗑️ Removed

* **AMOLED dark mode** is removed. On-device testing once more showed the app failing at startup
  with the row ticked - a loading screen, then an error, then exit - so the skin-value rewrite is
  retired for good: the night skins ship exactly as Waze builds them, and nothing overrides them at
  patch time

## [0.22.4](https://github.com/Forsigh/waze-patches/compare/v0.22.2...v0.22.4) (2026-10-13)

### 🗑️ Removed

* **Map theme** and **OLED dark mode** are removed. Both rewrote Waze's map skin inside the APK; on-device
  testing showed the app breaking with them - the OLED black swallowed the map contents and the theme
  selector broke the map - so the full skin-rewrite approach is retired with them. The skin files ship
  stock again, and the versionCode refresh now waits for the mood artwork *and* the AMOLED row below -
  a minimal, night-only rebuild of the same idea, informed by the first attempt's post-mortem

### ✨ New patch

* **Morphe YouTube Music as a Waze audio partner** replaces "Add your own media apps as Waze audio
  partners": a direct port of Loupric/morphe-waze-music-patch (GPLv3, release v1.0.2, credited in the
  README and the source). The package is declared in Waze's manifest `<queries>` - without it Android's
  package visibility hides it from Waze entirely - and inserted into `SdkConfiguration.appConfigs` when
  `updateAppList` rebuilds the roster: upstream's `containsKey`-guarded block right after the scope save,
  built with the five-argument `au` constructor and feature bits `0x200001`
* the custom machinery is retired rather than kept alongside: the `partners` / `alsoAllowPackage` /
  `mediaBrowserAction` / `allowAllPackages` options, the `au.g` availability override and the audio-SDK
  config forcing are all gone. On-device testing under the previous build did not produce a working
  partner, and upstream's exact pair is what its own users run
* the row is on by default, exactly as upstream lists it
* **AMOLED dark mode** (opt-in, off by default) - the second, informed attempt at the AMOLED night map:
  night skin files only, the canvas becomes true black (`#000000`) and the nine road families are lifted
  15% toward white (the first attempt used 10%) so they keep their contrast against it. Day mode, labels,
  traffic and route colours stay stock, and the day files are asserted byte-identical. Two measured facts
  from the first attempt's post-mortem shape it: `map_background` is also the render tree's "eraser"
  colour (referenced ~20 times as feature strokes), so the black cascades by design to match the canvas,
  and the higher lift compensates the dark-on-dark night palette. Applied at patch time; nothing injected
* **Disable Play Store updates** (opt-in, off by default) - a port of Morphe's universal patch of the same
  name (`MorpheApp/morphe-patches`, GPLv3, credited): the manifest version code is locked above Play's
  2,100,000,000 ceiling, so the store always sees the installed copy as newer and never offers or applies
  an update. Two deliberate Waze adaptations: the locked value is `2,100,000,000 + minutes since 2026`
  rather than a frozen maximum, because Waze re-extracts its skins only when the versionCode *changes* -
  frozen, it would silently freeze every future skin edit; and instead of upstream's rewrite-everything
  preserve, only Waze's own package-version accessor (`com.waze.utils.n.a`, the push module's source) is
  made to report the pre-lock code, while the two extraction gates keep seeing the change. The manifest
  write runs in the resource half's `finalize`, so the lock is the last word on the number regardless of
  selection order
* the descriptions Morphe and the README show for every patch got a plain-language pass, and the credits
  section now lists only sources whose work actually ships in the bundle

## [0.27.0](https://github.com/Forsigh/waze-patches/compare/v0.26.0...v0.27.0) (2026-10-13)

### ✨ New Features

* support Waze 5.25.4.900 alongside 5.25.0.1 ([05d3b68](https://github.com/Forsigh/waze-patches/commit/05d3b68ab5fb7423aa98426b43e52029d8a8e257))

## [0.26.0](https://github.com/Forsigh/waze-patches/compare/v0.25.0...v0.26.0) (2026-10-13)

### ✨ New patch

* **OLED dark mode** (opt-in): the night map's background becomes true black (#000000) for OLED screens and
  the road palette is lifted one Waze lighten step (+10% toward white per channel, matching the
  `color.lighten(0.1, ...)` calls Waze itself uses inside the same file), so the roads stay readable
  against it. Day mode, labels, traffic and route colours are untouched
* measured on 5.25.0.1: the night map is described by `assets/res/skins/default/skin_values.night.lua` (with
  `editor.` and `experiment/` siblings). The canvas colour is `Palette.map_background`, and each road type
  is a `Palette` entry the renderer reads back through `color.lighten`/`color.darken`
* applied at patch time with no injected code and no runtime switch. `SkinRefreshPatch` (the versionCode
  refresh) is pulled in as a dependency, because an already-run Waze would otherwise keep drawing its
  extracted skins
* if **Map theme** is also selected, this patch steps aside for it: the theme rewrites the same entries, so
  the OLED patch detects the theme's marker and leaves those files alone
* verified by applying the patch alone to the stock base and reading the skin Lua back: all four night files
  carry `map_background = rgb(0x000000)` and the nine road entries are lifted (e.g. `street`
  `0x3F5871 -> 0x52697F`); every day file stays byte-for-byte stock. The versionCode rises 1030736 -> 1030756

## [0.25.0](https://github.com/Forsigh/waze-patches/compare/v0.24.0...v0.25.0) (2026-10-12)

### ✨ Media partners without the Waze SDK

* **Add your own media apps as Waze audio partners** now opens Waze's availability check, which was the
  gate keeping ordinary players out. Measured on 5.25.0.1: `com/waze/sdk/au;->g(Context)` accepts two kinds
  of partner - Spotify (an install check) and everyone else (a broadcast receiver for
  `com.waze.sdk.audio.ACTION_INIT` must resolve). An ordinary player like Smart Audiobook Player has no such
  receiver, so it was listed but never available. One instruction now sends every partner down the
  install-check path; the branch itself is untouched, and an uninstalled package still reads as unavailable
* Waze already ships the door such apps need: `com/waze/sdk/a/j` resolves a package's
  `android.media.browse.MediaBrowserService` and builds `com/waze/sdk/a/i`, the generic media-browser client
  (`MediaMetadataCompat`, playback state, queue, session tokens) that the Spotify client `a/k` itself
  extends. Nothing else had to be invented
* verified by applying the media row alone to the stock base and reading `au.g` back from the emitted
  smali: the Spotify comparison is followed by `const/4 v1, 0x1` instead of `move-result v1`, the `if-eqz`
  branch and the instruction count are unchanged
* runtime is unverified until a patched build runs on a device: this patch removes Waze's refusal, it cannot
  make a player answer the media-browser handshake

## [0.24.0](https://github.com/Forsigh/waze-patches/compare/v0.23.0...v0.24.0) (2026-10-11)

### ✨ New patch

* **Unlock driver moods** opens the three gates Waze puts in front of its mood picker, all measured on
  5.25.0.1 in `com/waze/MoodManager`: `canSetMood(Context, String)` - which accepts a single mood name and
  reads `CONFIG_VALUE_MOODS_BETA_ENABLED` *inside itself* - now returns true, `isBaby()` returns false so the
  mood screen stops hiding moods from new-driver accounts, and both native catalogue calls in
  `refreshMoodsList()` now ask for the unfiltered list (`v1 = 1`), matching upstream's reading that the first
  flag includes special/hidden entries and the second controls sorting
* it unlocks what is already in the app and nothing more: no editor permissions, no campaign downloads, and no
  invented artwork - a mood whose images Waze has never fetched renders blank. Depends on the versionCode
  refresh (`SkinRefreshPatch`), because mood images ship with the skin assets and an already-run Waze would
  otherwise keep drawing its extracted copies
* ported from aaayd/waze-custom-patches (GPLv3, `DriverIconsPatch.kt`), re-anchored: their finder keyed on
  three mood-name strings that this build does not carry in that method
* verified by applying it alone to the stock base and reading the emitted smali: `canSetMood` begins
  `const/4 v0, 0x1 / return v0`, `isBaby` begins `const/4 p0, 0x0 / return p0`, and both `…MoodListNTV(ZZ)`
  calls are preceded by `const/4 v1, 0x1`

## [0.23.0](https://github.com/Forsigh/waze-patches/compare/v0.22.2...v0.23.0) (2026-10-11)

### ✨ New patch

* **Map theme** (off by default) recolours Waze's own map skin with palettes sampled from Google Maps, or an
  OLED-black palette applied to both modes. It rewrites the compiled skin descriptions shipped in the APK and
  raises the app's versionCode, because Waze draws skins it has already extracted and only re-extracts them
  when versionCode increases - without that bump the theme is invisible on any device that has run Waze.
  Applied at patch time: no injected code, nothing rendered at runtime, and changing the theme is a re-patch
* reverse-engineered from `aaayd/waze-custom-patches` (GPLv3, credited in the README and in the source): a
  theme is a substitution over the skin's `Palette` table plus explicit `Colors.<Group>.<key>` overrides read
  by the renderer afterwards. Their versionCode refresh is kept as-is - fixed target `1030752`, advanced in
  steps of 20, never lowering the build's own number - so re-patching *without* the patch also lands above the
  previous build and Waze restores the stock skin
* verified on the stock 5.25.0.1 base: all 8 skin descriptions rewritten (day, night, both editor schemas and
  each `experiment/` copy), palette entries replaced (`map_background` `rgb(0xFAFCFA)` to `rgb(0x1C2A40)`,
  `sea` `rgb(0x9EE4FF)` to `rgb(0x00102E)`), 194 renderer overrides appended, versionCode `1030736` to
  `1030756`, bundle still dex + assets with no extension module
* unknown entries in a future Waze skin are reported and skipped rather than silently half-themed; the four
  palette entries a map cannot do without (`map_background`, `labels`, `sea`, `parks`) and the versionCode
  itself fail the patch run instead

## [0.22.2](https://github.com/Forsigh/waze-patches/compare/v0.22.1...v0.22.2) (2026-10-11)

### ♻️ Changed

* the media feature is **one patch** instead of three. *Make Waze see all media apps* and *Config overrides* no longer appear in the list: they have no name, are pulled in as dependencies of *Add your own media apps as Waze audio partners*, and its three manifest options moved onto that row, keys unchanged. A patch cannot do both a manifest edit and bytecode injection - the patcher's `bytecodePatch`, `resourcePatch` and `rawResourcePatch` builders each carry one context - so they stay separate patches behind one visible row
* the config writer keeps working for every patch that records a key: verified that all thirteen recorders declare it as a dependency, and a single ticked feature patch still forces its keys

## [0.22.1](https://github.com/Forsigh/waze-patches/compare/v0.22.0...v0.22.1) (2026-10-11)

### 🐛 Bug Fixes

* **Add your own media apps as Waze audio partners** now injects into `SdkConfiguration.updateAppList`, immediately *before* the scope save, instead of at `getPartnerAudioApps`. `updateAppList` replaces `appConfigs` wholesale from the native-supplied roster, so an entry added anywhere else was wiped on the next refresh, and a package absent from the map when the scope is persisted had no scope for the SDK service to accept
* verified against the stock 5.25.0.1 smali rather than assumed: `updateAppList` rebuilds the map from `PackageNames`/`AppNames`/`Scopes`/`InstallationUrls`, and `savePackageScopesToSharedPref` writes `au.c` per package into `com.waze.sdk.scopes`, which `getCachedPackageScope` reads back
* the patch now fails the run if `updateAppList` no longer carries the scope-save call, instead of injecting into nothing

### 🙏 Credits

* technique informed by [Loupric/morphe-waze-music-patch](https://github.com/Loupric/morphe-waze-music-patch) (GPLv3). See `upstream-port/CREDITS.txt`

## [0.22.0](https://github.com/Forsigh/waze-patches/compare/v0.21.0...v0.22.0) (2026-10-11)

### 🐛 Bug Fixes

* **Config overrides** is now a dependency of every patch that records a config key, so a ticked patch can no longer collect a key that nothing writes. Unticking the writer used to make all of them silently do nothing
* **Add your own media apps as Waze audio partners** depends on the manifest fix and the writer, so selecting it alone produces a build where its entries are reachable
* **Allow high refresh rate** now fails the patch run when it cannot find its target, instead of logging zero sites and reporting success

### ✨ New Features

* audio-partner patch: add your own media apps as Waze audio partners (opt-in)
* manifest fix: make Waze see all media apps (opt-in)

## [0.21.0](https://github.com/Forsigh/waze-patches/compare/v0.20.2...v0.21.0) (2026-10-10)

### ✨ New Features

* replace Waze's YouTube Music entry at the source, add high refresh rate ([f5c4bda](https://github.com/Forsigh/waze-patches/commit/f5c4bda47fad5e9cdd24c0c50bb70b2f7b45be9a))

## [0.20.2](https://github.com/Forsigh/waze-patches/compare/v0.20.1...v0.20.2) (2026-10-09)

### 🐛 Bug Fixes

* call the audio partner Morphe YouTube Music, not "patched" ([f53d457](https://github.com/Forsigh/waze-patches/commit/f53d457b0de36e61e065cae8a923da335c56a270))

## [0.20.1](https://github.com/Forsigh/waze-patches/compare/v0.20.0...v0.20.1) (2026-10-09)

### 🐛 Bug Fixes

* pin the remote-source file to the 0.20.0 asset ([2af1447](https://github.com/Forsigh/waze-patches/commit/2af144717c330ac0651a3ff3d2bb757711b66562))

## [1.7.0](https://github.com/Forsigh/waze-patches/compare/v1.6.0...v1.7.0) (2026-10-09)

### ✨ New Features

* wire a patched YouTube Music into Waze's audio player ([126cc2e](https://github.com/Forsigh/waze-patches/commit/126cc2e0b82171bed7770c880ad45910df5ab3ee))

## [1.6.0](https://github.com/Forsigh/waze-patches/compare/v1.5.0...v1.6.0) (2026-10-08)

### ✨ New Features

* support Waze 5.25.0.1 alongside 5.24.90.901 ([fbb41a2](https://github.com/Forsigh/waze-patches/commit/fbb41a28e1005ec7d1ddd569981c828157060688))

## [1.5.0](https://github.com/Forsigh/waze-patches/compare/v1.4.0...v1.5.0) (2026-10-08)

### 🐛 Bug Fixes

* apply config overrides as one block per getter ([40a39f5](https://github.com/Forsigh/waze-patches/commit/40a39f536c6c0b63d3f60e4660643c1331623e64))

### ✨ New Features

* add the Forsigh Settings row to Waze's settings list ([2250284](https://github.com/Forsigh/waze-patches/commit/2250284f9403c1c14a731d33adc0e63ddfbada7d))
* restart-to-apply prompt in the extension ([d32019e](https://github.com/Forsigh/waze-patches/commit/d32019ead450149f711c468dbb030ca937fa8eee))

## [1.4.0](https://github.com/Forsigh/waze-patches/compare/v1.3.0...v1.4.0) (2026-10-07)

### ✨ New Features

* Forsigh Settings extension groundwork ([1614651](https://github.com/Forsigh/waze-patches/commit/16146515a8a2e3465ee0269413acfaa67595cd92))

## [1.3.0](https://github.com/Forsigh/waze-patches/compare/v1.2.2...v1.3.0) (2026-10-07)

### ✨ New Features

* auto zoom - pin CONFIG_VALUE_ROUTING_AUTO_ZOOM to no/yes/speed ([ca0cef6](https://github.com/Forsigh/waze-patches/commit/ca0cef62bf16198d398690f0427caa8ea7acbda1))

## [1.2.2](https://github.com/Forsigh/waze-patches/compare/v1.2.1...v1.2.2) (2026-10-07)

### 🐛 Bug Fixes

* declare the production target (5.24.90.901), not the beta MOD's versionName ([9784954](https://github.com/Forsigh/waze-patches/commit/9784954c2d3e261eb36b95314395be8c1efc9114))

## [1.2.1](https://github.com/Forsigh/waze-patches/compare/v1.2.0...v1.2.1) (2026-10-05)

### 🐛 Bug Fixes

* drop spoof install source patch (inert for Waze; AA visibility is install-time) ([a85a81e](https://github.com/Forsigh/waze-patches/commit/a85a81e03d90db9499d6a77e59ea6bfc04e9f71c))

## [1.2.0](https://github.com/Forsigh/waze-patches/compare/v1.1.1...v1.2.0) (2026-10-05)

### ✨ New Features

* add universal spoof install source patch ([c184c9e](https://github.com/Forsigh/waze-patches/commit/c184c9e13889ce4a01a322a3a4abca10b633abaa))

## [1.2.0](https://github.com/Forsigh/waze-patches/compare/v1.1.1...v1.2.0) (2026-10-05)

### ✨ New Features

* add universal spoof install source patch ([c184c9e](https://github.com/Forsigh/waze-patches/commit/c184c9e13889ce4a01a322a3a4abca10b633abaa))

## [1.1.1](https://github.com/Forsigh/waze-patches/compare/v1.1.0...v1.1.1) (2026-10-05)

### 🐛 Bug Fixes

* grant issues and pull-requests write so the semantic-release success step stops failing ([0cf3977](https://github.com/Forsigh/waze-patches/commit/0cf39777d2117a8e91478db94fa904054afe9ecf))

## [1.1.0](https://github.com/Forsigh/waze-patches/compare/v1.0.0...v1.1.0) (2026-10-05)

### ✨ New Features

* add 8 Waze config patches; fix Boolean vs Long getter typing ([6013230](https://github.com/Forsigh/waze-patches/commit/6013230bbfe1b12d509d8ca9263a84ecefaa4609))

## 1.0.0 (2026-10-05)

### 🐛 Bug Fixes

* mark gradlew executable so the Linux CI runner can invoke it ([bc0b9fe](https://github.com/Forsigh/waze-patches/commit/bc0b9fe51f49eff89f1f4fc6339af039b6fd4060))

### ✨ New Features

* initial Waze patches (remove ads, extended police/hazard alert distances) ([5027682](https://github.com/Forsigh/waze-patches/commit/5027682d2d750b1375625f41a18e6d3ddad2c9f7))

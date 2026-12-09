# Which patches to cut: decision sheet

Bundle 0.30.75, 40 rows. Written 2026-12-08 for a morning review. Evidence: Waze 5.29.0.0's own Settings
screens, dumped screen by screen in the AVD, plus a static scan of the 5.29 dex for the config keys that
classes under `com/waze/settings/` write.

How to use it: the table at the bottom carries a verdict per row. Change the verdict, not the notes.

## The six rows that need a decision

1. **Brief voice guidance — CUT.** Waze already offers the same choice: Voice and sound > Spoken
   directions > Less chatty. Our patch forces `CONFIG_VALUE_BRIEF_VOICE_GUIDANCE_MODE_ENABLED` and
   `_FEATURE_ENABLED` true, so the driver ends up with two controls for one behaviour. Dropping it
   costs nothing except a build where the account sync turns Less chatty back off.
2. **Auto zoom — REWRITE.** Map display > Auto zoom already cycles no / yes / speed. Ours pins
   `CONFIG_VALUE_ROUTING_AUTO_ZOOM` through the getter. The only thing worth keeping is that the
   choice survives Waze's server re-sync; the panel switch is a second control and should go, or the
   row should read "keeps your choice" instead of pretending to be the setting.
3. **Speedometer & limit sign — REWRITE.** The on/off of the cluster is Waze's own row (Map display >
   Speedometer, `CONFIG_VALUE_MAP_SHOW_SPEEDOMETER` written from `com/waze/settings/df`). The scaling
   is ours. Keep the scaling, drop any claim of turning the speedometer on.
4. **Cameras & hazards — REWRITE.** It pins eight keys that `com/waze/settings/gf` also writes:
   MAP_SHOW_SPEED_CAMS, MAP_SHOW_SPEED_AND_RED_LIGHT_CAMERAS, MAP_SHOW_MOBILE_PHONE_CAMERAS,
   MAP_SHOW_BUS_LANE_CAMERAS, MAP_SHOW_CARPOOL_LANE_CAMERAS, MAP_SHOW_HOV_LANE_CAMERAS,
   MAP_SHOW_NOISE_CAMERAS, NOTIFICATIONS_ON_ROUTE_SPEED_CAMERAS. The worth of the patch is unhiding
   camera types Waze hides by country; the duplicated toggles should be dropped so Waze's Reports
   overlay stays the owner.
5. **Theme — REWRITE.** Overlaps Map display > Dark mode for day/night. The skins go further than
   Waze's two, so keep them; make the day/night choice follow Waze's dark mode where it can.
6. **Alert distances — EXTEND, not duplicate.** Waze owns a single global distance (Alerts and
   reports > Alert distance); ours is per alert type. Keep it, but read Waze's value as the default so
   a change in Waze's row does not silently conflict.

Watch list, no action decided:

- **Unlock driver moods** — Waze has a mood picker with its own set; ours unlocks the rest. Not a
  second toggle, but it may be redundant if the stock moods are enough.
- **Speed limits** vs **Speedometer & limit sign** — two rows over the same widget. Consider merging
  into one screen, not cutting.
- **Cameras & hazards** vs **New alert icons** vs **Extra map info** — three rows changing what the
  map draws, with no shared explanation.

## Full table (40 rows)

| # | Patch | Verdict | Why |
|---|---|---|---|
| 1 | Accept AARE as car host | KEEP | No Waze equivalent in 5.29's settings |
| 2 | Alert distances | EXTEND | Waze: Alerts and reports > Alert distance (global only) |
| 3 | Allow high refresh rate | KEEP | No Waze equivalent in 5.29's settings |
| 4 | Any audio app as a Waze audio partner | KEEP | No Waze equivalent in 5.29's settings |
| 5 | Auto zoom | REWRITE | Waze: Map display > Auto zoom (no/yes/speed) |
| 6 | Bigger alert pins | KEEP | No Waze equivalent in 5.29's settings |
| 7 | Brief voice guidance | CUT | Waze: Voice and sound > Spoken directions > Less chatty |
| 8 | Cameras & hazards | REWRITE | Waze: Map display > Reports + alert categories |
| 9 | Car alerts as notifications | KEEP | No Waze equivalent in 5.29's settings |
| 10 | Car map zoom | KEEP | No Waze equivalent in 5.29's settings |
| 11 | Car trip screen text | KEEP | No Waze equivalent in 5.29's settings |
| 12 | Change Waze icon | KEEP | No Waze equivalent in 5.29's settings |
| 13 | Disable Play Store updates | KEEP | No Waze equivalent in 5.29's settings |
| 14 | Enable police & enforcement alerts | KEEP | No Waze equivalent in 5.29's settings |
| 15 | Extra map info | REVIEW | Overlaps Cameras & hazards and New alert icons |
| 16 | Forsigh Waze Settings | KEEP | No Waze equivalent in 5.29's settings |
| 17 | Hide recent destinations | KEEP | No Waze equivalent in 5.29's settings |
| 18 | Instrument cluster support | KEEP | No Waze equivalent in 5.29's settings |
| 19 | Keep Waze alive | KEEP | No Waze equivalent in 5.29's settings |
| 20 | Lane guidance | KEEP | No Waze equivalent in 5.29's settings |
| 21 | Launch screen background colour | KEEP | No Waze equivalent in 5.29's settings |
| 22 | Live drive sharing | KEEP | No Waze equivalent in 5.29's settings |
| 23 | New alert icons | REVIEW | Overlaps Cameras & hazards and Extra map info |
| 24 | No duplicate car alerts | KEEP | No Waze equivalent in 5.29's settings |
| 25 | No usage stats | KEEP | No Waze equivalent in 5.29's settings |
| 26 | Picture-in-picture | KEEP | No Waze equivalent in 5.29's settings |
| 27 | Remove ads | KEEP | No Waze equivalent in 5.29's settings |
| 28 | Remove telemetry | KEEP | No Waze equivalent in 5.29's settings |
| 29 | Rename app | KEEP | No Waze equivalent in 5.29's settings |
| 30 | Resume drive prompt | KEEP | No Waze equivalent in 5.29's settings |
| 31 | Show FPS counter | KEEP | No Waze equivalent in 5.29's settings |
| 32 | Skip sign-in | KEEP | No Waze equivalent in 5.29's settings |
| 33 | Smoother Android Auto map | KEEP | No Waze equivalent in 5.29's settings |
| 34 | Speed limits | REVIEW | Overlaps Speedometer & limit sign, same widget |
| 35 | Speedometer & limit sign | REWRITE | Waze: Map display > Speedometer |
| 36 | Theme | REWRITE | Waze: Map display > Dark mode (partial) |
| 37 | Traffic meter | KEEP | No Waze equivalent in 5.29's settings |
| 38 | UI Themes | KEEP | No Waze equivalent in 5.29's settings |
| 39 | Unlock driver moods | REVIEW | Waze has a mood picker; ours unlocks the rest |
| 40 | YouTube Music as a Waze audio partner | KEEP | No Waze equivalent in 5.29's settings |

Verdicts: CUT = remove the patch. REWRITE = keep the capability, drop the duplicated control.
EXTEND = keep, align with Waze's global setting. REVIEW = decide later. KEEP = no Waze equivalent.

## Evidence

Waze's own controls, from the 5.29.0.0 settings screens:

- General: Language, Distance units, Prevent auto-lock, Keep Waze on top, Lock screen navigation.
- Map display: Dark mode, Map view (3D / Auto / 2D), Keep map north up, Auto zoom, Map type,
  Car icon, Reports (overlay), Speedometer.
- Voice and sound: Voice, Spoken directions (Normal / Less chatty / Only alerts / Off), Voice
  commands, Voice reporting, Voice typing.
- Navigation: Avoid toll roads, Avoid ferries, Avoid freeways, Unpaved roads, Avoid difficult
  intersections.
- Alerts and reports: Alert distance (All).
- Audio player: Show on map, Show next song, Available apps.

Static key overlap, 5.29 dex: of the bundle's config keys, the ones also referenced by a class under
`com/waze/settings/` are the eight camera keys above, `MAP_SHOW_SPEEDOMETER`, and
`AUDIO_EXTENSION_SDK_ON` (a prerequisite, not a control).

Not proven: that Waze's "Less chatty" writes the same config key our brief-voice patch pins. Tapping
it on the emulator changed nothing in Waze's prefs files, so the duplication there is at the level of
user-facing behaviour, not a proven shared key.

## Reproduce

The AVD pass: open Settings, dump each category with `uiautomator dump`, record the rows. The static
pass: `dexdump -d` every dex of the merged 5.29 APK, keep the class descriptor while scanning for
`CONFIG_VALUE_*` and `ConfigValues;->` references, then intersect with the keys each patch records.
The narrative version of this audit, with the same screens and key lists, is
`2026-12-08-redundant-patches.md` next to this file.

# Which switches need a restart, and which do not

Date: 2026-12-07
Branch: `feat/in-app-audio-apps`

## The problem

Every config switch parked a restart. The bar said "1 change will apply when Waze restarts" even for a
key that Waze reads from the injected getter on the very next alert. Asking for a restart that is not
needed is noise, and noise is how a prompt stops being read.

The opposite failure matters more: a switch that only lands at the next start must never look applied.

## The split

`ConfigOps.RESTART_ROWS` names the ids whose change only lands on the next Waze start, and `rowsJson()`
now carries `"restart":true|false` per row, so the panel works from what the build declares rather than
a second list that can drift.

Restart-bound:

- `accept-aare-as-car-host` - the host check runs while the head unit connects;
- `instrument-cluster-support`, `car-map-zoom`, `car-trip-screen-text`, `smoother-android-auto-map` -
  car-session configuration read at connect;
- `keep-waze-alive` - starts a service at launch;
- `youtube-music-as-a-waze-audio-partner` - the partner list is built once;
- `live-drive-sharing` - session state.

Everything else is read at the moment it matters and applies immediately: ads, alert distances, auto
zoom, brief voice, cameras, extra map info, police alerts, FPS, lane guidance, no usage stats, speed
limits, speedometer, traffic meter, new alert icons, car alerts as notifications.

`Resume drive prompt` is a dedicated row and is restart-bound (the callback fires at start). `No
duplicate car alerts` stays live: it is read on every `showAlert`.

Each row also says which it is in its subtitle - "Applies immediately." or "Applies after a restart." -
so the promise is visible before the switch is touched.

## Verified on device, both targets

5.29.0.0 and 5.28.4.900, same build of the bundle:

- toggle **Alert distances** (live): state flips to "off" and no restart bar appears;
- toggle **Keep Waze alive** (restart): the bar appears with "1 change will apply when Waze restarts";
- press **Restart now**: Waze relaunches, `pending` entries in `forsigh_settings.xml` are gone, and the
  panel opens clean.

## Version, so the panel cannot lie

`PatchesVersion.VALUE` is written into the manifest as `io.github.forsigh.bundle_version` by the
settings patch and read back by the panel. `./gradlew verifyVersion` fails the build when it disagrees
with `gradle.properties`, and the release workflow runs it before packaging. The About row now reads
`0.30.75 · Waze 5.29.0.0` instead of a hardcoded string.

## The dedicated rows, on the same build

- **Audio apps** opened from the panel, VLC selected, Done: the picker's own note says "Waze restarts
  to apply changes.", the panel comes back with the bar and the parked key is `audio_apps`.
- **Resume drive prompt**, toggled on: description reads "Resume drive prompt, on" and the bar goes from
  "2 changes" to "3 changes" - the row parks, as classified.
- **Restart now**: Waze relaunches and the `pending` set is empty again (`grep -c "<string>"` returns 0),
  so the parked count is cleared exactly once.

The parked keys at that moment were `audio_apps`, `cfg_keep-waze-alive` and `resume_drive_prompt` -
three changes, three names, no double counting.

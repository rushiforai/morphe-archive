# YouTube Music patch (Morphe)

The patch **TurboReady engine status** adds the engine state from TurboReady to the artist line of the
song. Android Auto and the media notification show it, and the player itself stays as it is:

```
Song title
🟢 85 °C PUSH · Artist
🔵 TURBO 45 s · 93 °C · Artist      (turbo cooldown)
```

The engine text comes first: the line is cut with "…" at the end, so a long artist list is cut instead
of the engine state. Option **Engine text after the artist** brings back `Artist · 🟢 85 °C PUSH`.

### Engine panel instead of the song picture

While the engine warms up (EASY / ALMOST) and during the turbo cooldown, the song picture becomes an
engine panel: a ring in the state colour (warm-up progress, or the countdown draining), the big oil
temperature or countdown seconds, the state word, and a row with oil · coolant · boost (peak boost during
the cooldown). Engine warm (PUSH) → the song picture is back.

A **button in the media controls** (gauge icon ↔ note icon) switches picture ↔ panel by hand. The choice
holds until the situation changes (engine warm, cooldown starts, engine off), then it is automatic again.
In Android Auto it is next to the playback buttons (or in the "…" overflow if YouTube Music already uses
the slots). Option **Engine panel automatically** off → the panel only shows by the button.

Boost = intake manifold pressure (PID 0B) − outside pressure (PID 33). If the car does not answer PID 0B,
the boost column shows "—".

**In YouTube Music's own player** the panel covers the song picture too, and a small **Song | Engine**
switch sits at the top of the picture (like the app's Song / Video switch). It is the same choice as in
the car: switch on the phone, the car follows, and the other way round. In video mode it is hidden with
the picture. It finds the picture by its resource name `player_thumbnail` (tested target: YouTube Music
9.35.54, the version Morphe suggests).

The artist-line text shows in the notification shade, on the lock screen and in Android Auto / ZLink.

- It does no OBD/Bluetooth work: it only reads TurboReady's local broadcast/provider ([DATA_CONTRACT.md](DATA_CONTRACT.md)).
- No fresh data (TurboReady off, car off, data older than 10 s) → the metadata stays original.
- It hooks the framework calls `MediaSession.setMetadata`, `setPlaybackState` and `setCallback`, which
  YouTube Music cannot obfuscate, so it does not depend on the YouTube Music version. The original calls
  stay, so Morphe's own patches still work.
- Option **Test mode**: always adds `TurboReady TEST ✓` and a sample panel (68 °C, ALMOST), without
  TurboReady. For the first check in the car.

Code: [`morphe/`](../morphe) (patch in `patches/`, runtime code in `extensions/`).

## Install

1. Install **Morphe Manager** (github.com/MorpheApp/morphe-manager, releases). Uninstall the old patched
   YouTube Music first: a different manager signs with a different key. Downloads and RVX settings are lost.
2. Install **TurboReady** first. Its permission is only granted to apps installed after it.
3. Morphe Manager → **Sources** → **Add** → `https://github.com/wckdg/CarOBDplay`.
   Keep the **Morphe Patches** source enabled too.
4. Patch **YouTube Music** with the version Morphe suggests. Keep Morphe's defaults (MicroG support,
   Android Auto, …) and turn on **TurboReady engine status** from the TurboReady source.
   First time: open its settings and turn on **Test mode**.
5. Install, sign in through MicroG as before.
6. Check:
   - Test mode: play a song. The notification shows `TurboReady TEST ✓ · Artist`, and so does Android Auto.
   - Normal mode: TurboReady **Running** + **Demo mode** → `🟢 85 °C PUSH · Artist` within a few seconds.

## After a YouTube Music update

Morphe Manager → YouTube Music → **Patch** again (sources update by themselves). Nothing to do in this repo,
unless Morphe's own patches stop supporting the new version.

## Release (maintainer)

Every push to `main` that changes `morphe/` runs `.github/workflows/patches.yml`:
build → GitHub release `patches-v1.0.N` with `patches-1.0.N.mpp` → `patches-bundle.json` updated on `main`.
Morphe Manager reads that file and offers the update. Manual run: Actions → Patches → Run workflow.

Local build: `cd morphe && ./gradlew :patches:buildAndroid` → `morphe/patches/build/libs/patches-*.mpp`
(apply it with Morphe Desktop/CLI for testing).

## Troubleshooting

| Problem | Fix |
|---|---|
| Nothing added, test mode works | TurboReady not running, or installed **after** YouTube Music → reinstall the patched YouTube Music. `adb logcat -s TurboStatus` says `no permission`. |
| Test mode text missing too | The patch was not selected, or Android Auto shows a cached card: disconnect/reconnect the phone. `adb logcat -s TurboStatus` must show `listening for TurboReady`. |
| Text stays after the car is off | It disappears 11 s after TurboReady stops sending. |
| No panel button | It only shows while TurboReady has fresh data. On the phone (Android 13+) the notification has room for 2 extra buttons; in Android Auto look in the "…" overflow. |
| No Song \| Engine switch in the app | Only with fresh TurboReady data (or test mode). `adb logcat -s TurboStatus` says `player_thumbnail not found` on a YouTube Music version with another layout. |
| Boost shows "—" | The car does not answer PID 0B. Old TurboReady (before 2.3) does not send boost. |
| Patching fails in the manager | Use the YouTube Music version Morphe suggests. Send the patch log. |

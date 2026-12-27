# TurboReady → other apps: data contract (v2)

TurboReady shares the live engine state with other apps on the same phone. Main consumer: the
**YT Music patch** that adds the state to the song subtitle on the Android Auto media card.
Everything is local: no network, no tracking.

Source of truth: [`shared/contract/com/turboready/core/TurboStateContract.kt`](../shared/contract/com/turboready/core/TurboStateContract.kt)
(self-contained, copy it verbatim into a consumer).

## Access

| What | Value |
|---|---|
| Permission (normal) | `com.turboready.permission.READ_STATE` |
| ContentProvider | `content://com.turboready.state/current`: one row, or empty when nothing was published |
| Change notification | `ContentObserver` on the same URI |
| Broadcast | action `com.turboready.action.STATE`, extras = the same keys, sent with the permission above |
| Rate | on every change (max ~4/s) + heartbeat every 3 s |

A consumer needs in its manifest:
```xml
<uses-permission android:name="com.turboready.permission.READ_STATE" />
<queries><provider android:authorities="com.turboready.state" /></queries>
```
and must register the broadcast receiver **at runtime** (manifest receivers don't get implicit broadcasts).

**Install order matters:** a *normal* permission is only granted if the app defining it (TurboReady)
is already installed when the consumer is installed. Install TurboReady first. If TurboReady is
reinstalled from scratch, reinstall the consumer too. Updates are fine.

## Keys

| Key | Type | Meaning |
|---|---|---|
| `v` | int | contract version (2; v1 had no keys below `conn`) |
| `state` | string | `UNKNOWN`, `COLD`, `WARM`, `READY`, `COOLDOWN`, `DONE` |
| `color` | int | ARGB of the state colour (default red / orange / green / blue) |
| `temp` | int? | °C, absent = no data |
| `src` | string? | `OIL` or `COOL` (coolant used because oil isn't available) |
| `label` | string | localised word: EASY / ALMOST / PUSH / SAFE TO SWITCH OFF (or Slovak JEMNE / SKORO / ŠLIAP / MÔŽEŠ VYPNÚŤ) |
| `cd` | int? | turbo cooldown seconds left |
| `cdTotal` | int? | cooldown length |
| `ts` | long | wall-clock ms when produced |
| `conn` | int | 1 = live data (car or demo) |
| `oil` | int? | oil °C (v2) |
| `cool` | int? | coolant °C (v2) |
| `boost` | int? | boost now, centibar = bar × 100, 0.1 bar steps (v2) |
| `boostMax` | int? | highest boost since engine start, centibar (v2) |
| `readyAt` | int? | °C at which `temp` counts as warm, for a warm-up gauge (v2) |

## Rules for consumers
- Use data only if `TurboPayload.usable(now)`: connected, state not `UNKNOWN`, `ts` at most **10 s** old.
- Otherwise **change nothing**. Music must behave exactly as without TurboReady.
- Text format: `TurboSubtitle.withArtist(artist, payload, now)`:
  - `🟢 85 °C PUSH · Artist`
  - `🔵 TURBO 45 s · 92 °C · Artist`
  - `🔵 SAFE TO SWITCH OFF · Artist`
  - `🟠 H2O 75 °C ALMOST · Artist` (coolant)
  - Engine text first: the line is cut with "…" at the end, so long artist lists are cut, not the engine state.

## Testing without the patch
Install **TurboReady Probe** (`probe/`). It reads the data exactly like the patch and shows the subtitle preview.
`adb logcat -s TurboProbe` prints every update.

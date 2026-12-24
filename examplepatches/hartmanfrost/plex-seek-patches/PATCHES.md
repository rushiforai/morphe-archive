# Patches

> Generated from `patches-list.json` — **v1.0.0** (`main`) · **5 patches** across **1 app** · back to [README](README.md)

---

## Plex (com.plexapp.android)

**Supported versions:** `2026.24.1` `2026.23.1`

| Patch | Details |
|---|---|
| **Disable telemetry** | Keeps analytics, crash reports and attribution from leaving the device. Each channel can be turned back on in the patch options.<br><sub>Options: Block Plex analytics, Block Sentry, Block Statsig event logging, +8 more</sub> |
| **Faster exact seeking** | Seeking stays frame exact, but the frames between the previous keyframe and the seek position are decoded faster: the decoder is told to run above the film's frame rate, and frames no other frame depends on are not decoded at all.<br><sub>Options: Video decoder operating rate (frames per second), Skip non-reference frames before the seek position</sub> |
| **Faster seek buffering** | Starts playback sooner after a seek, and sizes the player's buffers and its read-ahead cache from the memory that is free, in both directions, so more seeks need no network.<br><sub>Options: Buffer before playback starts (ms), Buffer after a stall (ms), Read-ahead cache prefill after a seek (MiB), +8 more</sub> |
| **Keep playing after confirming a seek** | Fixes the new player staying paused after a seek on the seek bar is confirmed with the select key: Plex 2026.23.1 confirms the seek when the key goes down, and when it comes up the same press is handled once more as a click on play/pause. |
| **Use the new player by default** | Makes the Next Player setting use the new player when it is left on Automatic, instead of waiting for Plex to roll it out to your account. Choosing Off still gives the previous player. |

---

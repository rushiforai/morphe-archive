# Video buffer preload and stall recovery

Both patches hook the app's media3 LoadControl.

## Preload (LoadControl.shouldContinueLoading)

`Video buffer preload` hooks the end of the app's LoadControl.shouldContinueLoading (`anxl.e(dmw)` in 21.35.448, `alkg.f(cus)` in 21.16.256; fingerprint string `scl.`), just before `this.p = decision; return decision` (`this.o` in 21.16.256). `Preload.shouldContinueLoading` gets the app's decision, allocator bytes, the byte limit, bufferedDurationUs and speed; it turns "stop" into "continue" while buffered < `preload_s` and allocator < `preload_mib`. It never turns "continue" into "stop" (`docs/adr/0004-preload-only-extends-the-apps-decision.md`).

- The app is byte-limited, not time-limited: limit `l = (389+38) × 50 KiB ≈ 20.8 MiB` (server-overridable); the 60 s / 120 s time limits never apply.
- Official Morphe "Playback buffer size" (`PlaybackBufferPatch`, same method) divides buffered duration by 1/2/4/8 and multiplies the byte limit, capped at max(limit, 128 MiB). Our hook runs after it and logs the scaled limit, so `limit=` in the log shows the user's setting.
- Defaults 900 s / 250 MiB: `docs/adr/0003-preload-defaults-900s-250mib.md`. Measurements: `docs/measurements.md`.

## Stall recovery (LoadControl.shouldStartPlayback)

`Stall recovery` hooks LoadControl.shouldStartPlayback (`anxl.f(dmw)` in 21.35.448, `alkg.g(cus)` in 21.16.256; fingerprint string `ssp.`). In 21.16.256 the app started the first playback at 1.6 s buffered and resumed after a stall at 5 s (server defaults `ahpq.o()`/`q()`, 1600/5000 ms); playback speed is not used. 21.35.448 has the same mechanism (constructor defaults 2.5 s/5 s, replaced in `anxl.b()` by `ajzx.p()`/`r()` from the player config, as `alkg` did with `ahpq.o()`/`q()`); the values were not measured on 21.35.448. The option lowers only the resume threshold; the first start is left unchanged (`docs/adr/0007-first-start-threshold-unchanged.md`).

The parameter register is reused as a local inside the method (reading p1 at the returns failed verification), so the parameters are read at the method start into a ThreadLocal and the returns only pass the decision.

## Same point in 21.35.448

Decompiled 21.35.448 against the 21.16.256 build with our hooks (`.local/yt-src-21.35.448/`, `.local/yt-src-21.16.256-tr/`): `anxl` is the only class with the `scl.` and `ssp.` strings and implements media3 LoadControl (`dmx`). `e(dmw)` and `f(dmw)` have the same bodies as `alkg.f(cus)` and `alkg.g(cus)` apart from names, including the early returns. `dmw` is LoadControl.Parameters with the same layout as `cus`: `e` bufferedDurationUs (the first long the methods read from it), `f` playbackSpeed (its only float), `g` isRebuffering (its only boolean). The allocator getter is `o()` (`public final synchronized`, so `invoke-virtual`), and the byte limit is the int field `l`.

## Official Morphe Patches 2.6.0 on the same methods

- `PlaybackBufferPatch` ("Playback buffer", now on the video playback screen) is unchanged: it scales every read of bufferedDurationUs in shouldContinueLoading and the byte limit where tracks are selected. Preload must get the raw buffered duration, as in 21.16.256. Checked in the 0.4.0 APK (official 2.6.0 + ours, decompiled): the official call scales only the local copy (`PlaybackBufferPatch.scaleBufferedDurationUs(dmwVar.e)`), and ours is `Preload.shouldContinueLoading(z2, o().f(), this.l, dmwVar.e, dmwVar.f)` before `this.p = ...; return`, with `this.l` already scaled by `scaleByteLimit` where it is set. Stall recovery is `StallRecovery.enter(dmwVar.e, dmwVar.g)` at the start of `anxl.f` and `StallRecovery.shouldStartPlayback(...)` at its three returns, as in 21.16.256.
- `e1eaba5` lowers the readahead target the server gives SABR clients. With a SABR client preload still turns "stop" into "continue" at the LoadControl, but the server-side target caps what arrives; no conflict, preload only helps the non-SABR clients it was built for.
- 2.2.0 `369f555` copies the app's buffering fields (minDurationForPlaybackStart/Restart, readahead) into the player config of Android VR clients, so those clients get the app's thresholds rather than their own (2.5 s first start). Our hooks only see the resulting decision; stall recovery keeps lowering the resume threshold.

# Multi-connection video download

Spoofed non-SABR clients (visionOS, Android VR Downgraded) make the app download `/videoplayback` byte ranges, one request per ~10 s segment. googlevideo limits each request, while concurrent requests for different parts of a range add up. The patch therefore splits a range into chunks, downloads them concurrently and delivers them strictly in order (`docs/adr/0002-split-ranges-over-the-apps-cronet.md`).

## Hook (YouTube 21.35.448)

The UMP media data source (`anmz` in 21.35.448, `alai` in 21.16.256; found by strings `/videoplayback`, `ump`, `range`) wraps media3 `CronetDataSource`. Its open/read/close get a call into `ThreadRipper`; `-2` means "not handled, run the app's code". When handled, the hook still calls BaseDataSource transferInitializing/transferStarted/bytesTransferred so the app's bandwidth meter and ABR see the real transfer. Chunk requests use the app's own `CronetEngine` (HTTP/3), GET with `&range=`; the app's own requests are POST without body.

Ranges below `min_split_kib`, unknown length, SABR (`sabr=1`, request bodies), live (`sq`, `live=1`) and non-googlevideo hosts stay native. Only chunk zero can accept the range. Its response must be 2xx and any Content-Length must match the requested bytes. If it fails before that point (e.g. 403), the app gets the whole range back for its own error handling, even if a later chunk already succeeded.

Why `anmz` is the same point as `alai` (decompiled 21.35.448 against the 21.16.256 build with our hooks, `.local/yt-src-21.35.448/`, `.local/yt-src-21.16.256-tr/`): it is the only class with all three strings; it `extends der implements dfv` (BaseDataSource, HttpDataSource) and wraps a `dfv` (`this.c = dfv instanceof dhh`, the Cronet data source); `b(dff)` is open (`J`, one parameter, adds `ump=1` and `range=` to `/videoplayback`), `a([BII)I` is read, `f()` is close (the only no-argument void method that writes the opened flag `e`). The method bodies match `alai` line for line apart from names. In `der`, `i(dff)` is transferInitializing, `j(dff)` transferStarted (the one that stores the DataSpec) and `g(int)` bytesTransferred, which is what the patch's structural lookups pick.

## Official Morphe Patches 2.1–2.6 changes on the same path

Checked against Morphe Patches 2.6.0. None of them touches `anmz`; they hook the inner Cronet data source and every Cronet request builder, so they also see our chunk requests.

- `6a8b5a9` (slow in-app downloads), `e85a558` (only shorten ranges of priority data sources) hook every Cronet `UrlRequest.Builder.build()`. `isPlainStreamRequest` turns a plain-stream request of a spoofed client into GET without body. Ours already use GET. `limitPlainStreamRange` cuts ranges above 10 MiB, but only on a thread where a priority data source (saved videos) has just opened. Playback is unaffected. Our chunks are 1 MiB by default. A shortened response with a mismatched Content-Length on chunk zero hands the range back to the app.
- `256dc71`, `29f57c4` (freeze on a SABR error instead of a range): a UMP response whose first part is a SABR error fails with HTTP 503, and the retry is sent without `ump=1`. Our chunk URLs never carry `ump=1`, so this only acts on native ranges. A retried range comes through our open hook again. If it builds its first chunk on the thread that saw the error, the official retry flag is used up on our request; our request already has no UMP, so the result is the same as the official intent. No conflict.
- `a34f78b` (21.46+ native media requests): not on 21.35.448. From 21.46 a server config can make the app start media requests natively, past both the official hooks and ours; the official fix gives the native factory nothing, so the app falls back to its own data sources. Not supported here (only 21.35.448 is a verified target).
- `e1eaba5` (SABR readahead cap): SABR only, which this patch leaves alone. Preload combines with it as with any client (`docs/preload.md`).
- 2.2.0 `369f555` (Android VR player config takes the app's buffering fields): changes the thresholds the app's LoadControl uses, not the hooks (`docs/preload.md`).

Run `scripts/test-local.sh` to replay the first response, native fallback, out-of-order data, early retry, seek replacement and interruption with synthetic requests. The tests need no live video.

For explicitly requested device diagnosis (`debug.tr.log=true`, logcat tag `ThreadRipper`): `Open itag` lines for spoofed ranges (the hook handles them), `Native` lines with `c=` showing the client, few `First response` lines (a non-2xx first response, such as a 503, hands the range back to the app), `Retry chunk` only rarely.

## Request priority

With equal-priority chunks a slow first segment delayed startup (`docs/measurements.md`, Startup), so `Session` lowers the Cronet priority of each chunk with its distance from the read position. The current chunk starts at highest priority. The available parallelism stays the same at all playback speeds and buffer levels, within the range the player requested.

Each open owns one registration on its data source, including while waiting for the first headers. A close, a loader interrupt or a replacement open on that source stops the old requests and watchdog and wakes the waiting loader. Cancellation interrupts the old operation without starting a native download. Late callbacks and old cleanup cannot take over the new registration. Other sources, including audio and other players, stay independent.

## Local stalls

While open or read is waiting, the current chunk can retry early once if both the wait and the lack of progress reach `debug.tr.early_retry_ms`. A later chunk must have completed during the pause or still be receiving bytes. Headers alone do not count. The initial default of 1500 ms has **not been measured on the phone**. Positive overrides are clamped to 250–5000 ms. Set 0 to disable. The watchdog checks every 250 ms in multi-connection mode with early retries enabled.

The old attempt is cancelled before its replacement starts at highest priority, on the same URL from the first missing byte. This uses one of the four attempts per chunk. The usual six-second timeout remains for general stalls. The loader still waits at most ten seconds for chunk zero's first valid response. There is no early retry for single-connection mode, idle preload or a network with no later progress.

## Reading the download summary

With `debug.tr.log=true`, each `Closed` line gives the outcome (complete, cancelled, native fallback or failed), configured threads and peak concurrent requests. Only bytes passed to the player count as `delivered`. A range closed without a read reports `no delivery (0 B)` and contributes no speed sample. Buffer growth by itself cannot establish that the extension supplied those bytes.

`early` counts early retries, included in the total retries. `earlyWaitMs` sums the blocked time before those retries. `resumed` counts early attempts that returned new bytes, and `resumeMs` sums the time to those bytes. These are network and reader timings. Only an explicitly requested screen recording can supply the visible-stall measurement in ADR 0005.

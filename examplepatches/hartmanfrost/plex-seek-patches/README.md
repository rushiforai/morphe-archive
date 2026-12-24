# Plex Seek Patches

Patches for Plex on Android / Android TV (`com.plexapp.android`), for use with
[Morphe](https://morphe.software). Not affiliated with Plex or with the Morphe project.

[![Add to Morphe](.github/assets/add-to-morphe.svg)](https://morphe.software/add-source?github=hartmanfrost/plex-seek-patches&name=Plex%20Seek%20Patches&app=com.plexapp.android)

Developed against Plex **2026.23.1** (versionCode 971050610) and updated for **2026.24.1**
(versionCode 971050679), the React Native build with the `tv.plex.video` (legacy) and
`tv.plex.video.next` players. Other versions are offered as experimental: every patch fails with
a message instead of guessing when the code it looks for has changed.

## How Plex buffers

```
network -> DataSource -> [8 KiB transfer buffer] -> native CacheSource ring -> FFmpeg demuxer
        -> ExoPlayer sample queues (LoadControl) -> decoders
```

- **CacheSource** (`libPlexVideoNext.so`, thread `Plex.Cache`) is a ring of container bytes.
  Its worker reads from the network as fast as it can until the ring is full, so read-ahead is
  limited only by the ring size. Sizes come from a table of three tiers; Java picks the tier
  from the memory class of the device.
- **LoadControl** limits the sample queues by bytes: 120 s of media, at most 20 % of the memory
  class and 140 MiB. It keeps no back buffer.

## Patch: Faster seek buffering

| What | Plex 2026.23.1 | Patched default | Option |
|------|----------------|-----------------|--------|
| Media buffered before playback starts after a seek | 2500 ms | 500 ms | `startBufferMs` |
| Media buffered to resume after a stall | 5000 ms | 3000 ms | `rebufferMs` |
| Cache prefill the first read waits for after a seek (up to 2 s) | 15 / 8 / 4 MiB | 1 MiB | `seekPrefillMb` |
| Read-ahead cache size (large / medium / small tier) | 50 / 32 / 20 MiB | 192 / 96 / 50 MiB | `demuxCacheMb` |
| Part of the cache kept behind the position | 30 % | 40 % | `demuxCacheBackPercent` |
| Cache tier chosen from | memory class | free memory | `ramReserveMb`, `ramSharePercent` |
| Sample queue budget | 120 s, <= 140 MiB, <= 20 % of memory class | 180 s, <= 384 MiB, <= half the free heap, <= free memory budget | `targetSeconds`, `maxSampleBufferMb` |
| Back buffer of the sample queues | none | up to 60 s, at most a third of the budget | `backBufferSeconds` |
| Network to demuxer transfer size | 8 KiB | 256 KiB | `ioChunkKb` |

### Memory budget

Both buffers share one budget, read when playback starts:

```
budget = (MemAvailable from /proc/meminfo - ramReserveMb) * ramSharePercent
```

- The cache tier is the largest whose ring fits 1.5 times into the budget. With the defaults
  that is 192 MiB above ~980 MiB free, 96 MiB above ~690 MiB, else 50 MiB.
- The sample queues get what is left after the ring, within their own limits.
- Plex's reaction to memory pressure is unchanged: `onTrimMemory` still shrinks the ring to a
  smaller tier while playing.

The decisions are logged: `adb logcat -s System.out | grep PlexSeek`.

### What only the new player gets

The cache table exists only in `libPlexVideoNext.so`. The legacy library has fixed sizes built
into its code (50 MiB ring, 15 MiB prefill) and is not changed, so with the legacy player only
the load control and transfer size changes apply. Which player runs is decided by a feature
gate in the JavaScript bundle (`usePlayerNextGates`).

The native table is patched only when the APK carries the library, so patch the full split
set (APKM / XAPK / APKS), not the base APK alone. The patch logs a warning otherwise.

### Not changed

Live TV thresholds, the non-PMS engine (`NonPmsBufferPolicy`), the 2 second prefill timeout,
and the seek scheduling in the JavaScript bundle.

## Patch: Disable telemetry

Enabled by default. Each channel is a patch option, so it is chosen when the app is patched
(Morphe Manager shows the options before patching), not at run time.

| Option | Default | Blocks |
|--------|---------|--------|
| `blockPlexAnalytics` | on | `analytics.plex.tv`: usage events and impressions |
| `blockSentry` | on | `sentry.io`: crash reports, traces, replays |
| `blockStatsigEvents` | on | `features.plex.tv/v1/rgstr` (Plex's Statsig proxy, where the requests really go), `prodregistryv2.org`, `statsigapi.net`, `beyondwickedmapping.org`: exposure logging; `cloudflare-dns.com`: the lookup of fallback hosts |
| `blockStatsigConfig` | on | `features.plex.tv/v1/initialize`, `featureassets.org`, `assetsconfigcdn.org`, `statsig.com`, `statsigcdn.com`: the flag request, which carries the account id, a device id and device details |
| `blockKochava` | on | `kochava.com`, `smart.link` and the tracker's alternative hosts |
| `blockVizbee` | on | `metrics.claspws.tv`, `events.claspws.tv`, `mixpanel.com` |
| `blockGiphy` | on | `pingback.giphy.com` |
| `blockAdMeasurement` | on | `adsmeasurement.com` |
| `blockAds` | on | Google ad servers; ad supported content may stop playing |
| `blockFirebase` | on | `firebaseinstallations.googleapis.com` and the other Firebase hosts, plus the push token registration through Google Play services; push notifications stop working |
| `removeAdvertisingId` | on | removes the `AD_ID` permission from the manifest |

Requests are stopped at the app's network entry points, by host:

- React Native `NetworkingModule.sendRequest` and nitrofetch (`NitroRequest`,
  `HybridNitroCronet.newUrlRequestBuilder`): everything JavaScript sends. A blocked URL is
  replaced with `http://127.0.0.1:1/`, which fails without opening a connection.
- Every `URL.openConnection()` call in the app (31 call sites): throws `IOException`.
- Every `InetAddress.getByName` / `getAllByName` call in the app (25 call sites), which is how
  OkHttp resolves hosts: throws `UnknownHostException`.

The SDKs still run and collect; their uploads fail. Blocked hosts are logged once each:
`adb logcat -s System.out | grep PlexSeek`.

Firebase is special: its installation request carries the SHA-1 of the APK signing certificate
(`X-Android-Cert`), and the push token registration goes to Google Play services over IPC, not
HTTP. `blockFirebase` blocks the hosts and makes `GmsRpc.startRpc` fail the way it does when
Google Play services are missing.

Not covered: traffic to your own Plex Media Server and to plex.tv, and anything that resolves
hosts in native code outside nitrofetch.

## Patch: Faster exact seeking

Seeking in Plex is frame exact: the demuxer jumps to the keyframe before the position, and the
decoder runs through every frame up to it without showing them. Measured on a Google TV
Streamer, that run is what a seek waits for (0.3-0.6 s inside the buffer).

| Option | Default | What it does |
|--------|---------|--------------|
| `decoderOperatingRate` | 240 | Operating rate given to the video decoder. media3 passes the stream's frame rate (the decoder logged `operating rate 23.976`), which gives a hardware decoder no reason to hurry. 0 keeps that. |
| `skipNonReferenceFrames` | on | Marks H.264 frames with `nal_ref_idc == 0` in every slice as not depended on, so media3 1.11 leaves them out of the decoder before the seek position (`shouldDiscardDecoderInputBuffer`). Plex's FFmpeg extractor never sets that flag itself. Other codecs are untouched. |

Both are logged once: `PlexSeek: decoder operating rate ...`, `PlexSeek: skipped N non-reference frames ...`.

## Patch: Keep playing after confirming a seek

A bug of the new player in Plex 2026.23.1, not of these patches: it also happens with every
player patch turned off. After a seek is chosen on the seek bar (long press left or right, then
select), the film stays paused at the new position.

A press of the select key reaches two listeners: the player's own JavaScript, and, because
the player never claims this key, React Native's focus system, which treats the key coming up
as a click on the focused control. "Down" confirms the seek. If the key comes up after the seek
has started, about 100 ms later, the click lands on play/pause. A real remote press is always
that long; a key injected with `adb shell input keyevent` is not, so it does not show the bug.

The patch notes a seek command from JavaScript that arrives while the select key is down
(`PlatformPlayerAdapter.seek`, `PlayerNextModule.seek`), and keeps that press's "up" from
React Native (`KeyHandlerController.onInterceptedKeyDispatched`). It also tells the player's
JavaScript "up" together with "down" for the confirming keys (`KeyHandler.emitOnKeyEvent`).

Measured on a Google TV Streamer with the confirm key held for 150 ms: 3 of 4 seeks stayed
paused without the patch, 0 of 6 with it. Logged as `PlexSeek: select came up after it
confirmed a seek ...`.

## Patch: Use the new player by default

Plex picks the player in JavaScript (`resolvePlayerNext`):

1. Amazon Vega OS: always the new player.
2. Statsig gate `player_next_kill`: always the previous player.
3. Since 2026.24.1, Web TV (`Platform.isWebtv`): always the new player.
4. Setting **Next Player** = On: new. = Off: previous.
5. Automatic (the default): new only for development builds, Plex employees and testers
   (2026.24.1 adds the `external_tester` role), or accounts with the Statsig gate `player_next`.

The patch changes step 5 to "new". It replaces six bytes of Hermes bytecode in
`assets/index.android.bundle` at every copy of that step (the development-build and employee
checks become `true`) and recomputes the SHA-1 at the end of the file. Choosing Off still gives
the previous player, and the kill gate still wins.

Plex 2026.23.1 (Hermes bytecode version 96) has one copy, the function itself. Plex 2026.24.1
(bytecode version 99, which renumbers the opcodes) also inlines the function into `isPlayerNext`
and the hook `useIsPlayerNext`, so it has three copies, and all three are patched.

This matters for the other two patches: the larger read-ahead cache only exists in the new
player, and with Statsig blocked the gate would never turn it on.

Each copy is found by its instruction bytes, from the kill-gate check to the return, with string
ids and registers left open. The patch reads the bytecode version and expects an exact number of
copies for it; it fails with a message on another bytecode version, a changed function, or a
bundle that is already patched.

## Build

Needs JDK 21. The Android SDK is not needed: the extension uses only `java.*` and is turned into
dex with D8 by the `dexExtension` task.

```bash
./gradlew buildAndroid
# -> patches/build/libs/patches-<version>.mpp
```

Without a JDK, in a container:

```bash
docker run --rm -v "$PWD":/work -w /work eclipse-temurin:21-jdk ./gradlew --no-daemon buildAndroid
```

## Use

Morphe Manager: open the "Add to Morphe" link above on the device, or add
`github.com/hartmanfrost/plex-seek-patches` as a patch source, then patch the Plex split set
(APKM / XAPK / APKS). A `.mpp` file from the releases can also be loaded as a local source.

Command line, with [morphe-desktop](https://github.com/MorpheApp/morphe-desktop):

```bash
java -jar morphe-desktop-all.jar patch -p patches-<version>.mpp \
  -e "Faster seek buffering" -OstartBufferMs=500 -OdemuxCacheMb=192 \
  -o plex-patched.apk plex.apkm
```

A patched APK is signed with a different key, so the stock Plex has to be uninstalled first
(sign-in and settings are lost) and Google Play will no longer update it. Later updates install
over it as long as they are signed with the same key: keep the keystore.

## How the targets are found

No obfuscated names are used.

- Load controls: by the log line `[LoadControl] Target buffer size reached with less than
  500ms of buffered media.`; the other methods and the fields by shape in that class.
- Cache tier: the `int` field store before the log line `[DemuxCache] Tier `.
- Transfer size: the literal 8192 in the JNI binding classes (their names are kept for native
  registration) and in the method that calls `requiredSize()`.
- Native table: by its content (twelve `size_t` values), so no offset is tied to a build or ABI.

The patch fails with a clear message instead of guessing when a shape no longer matches.

## Layout

- `patches/` - the patch (Kotlin).
- `extension/` - Java code added to the app: the memory budget and the telemetry blocker.

## License

GPLv3, see [LICENSE](LICENSE) and [NOTICE](NOTICE). Built from the
[Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).

# Stremio Cast patch for Morphe

Goal: a Morphe patch for Stremio Android mobile (`com.stremio.one`, 2.7.0) that restores Chromecast casting, which existed in 1.x and was never rebuilt in the 2.x rewrite.

## Inputs

- New app: Stremio 2.7.0, arm64-v8a, APKMirror bundle (`.apkm`, versionCode 20700000, minSdk 29). It is a split bundle with `requiredSplitTypes`: base.apk + split_config.arm64_v8a.apk + language and dpi splits.
- Old reference app: Stremio 1.6.13, arm64-v8a, single APK (versionCode 4208840). Last version before the 2.x rewrite; still had casting.
- Both are signed by Stremio. Cert SHA-256: `7e6a979c968f771e3fbcf2c2e8718ce61e708d87caf91fc13e2d4c19a8022c6b` (CN=Ivo Georgiev, O=Stremio, Sofia, BG). Re-check after any re-download.

Decompile locally (the earlier decompiled output does not carry over):

```
unzip app.apkm -d new
jadx --no-res -d new/src new/base.apk
jadx --no-res -d old/src stremio-1.6.13.apk
apktool d stremio-1.6.13.apk -o old/res     # for mediarouter/cast resources
```

## Findings: old app (1.6.13)

React Native app (`assets/index.android.bundle`). Cast code is in `com.stremio.chromecast` (about 750 lines; RN bridge classes, so a reference only, not portable as is).

- `CastOptionsProvider`: receiver app ID **`C0CAF481`**. `setResumeSavedSession(true)`, `setEnableReconnectionService(true)`. Notification actions: stop casting, toggle playback, rewind, forward; skip step 120000 ms. Target and expanded-controller activity = MainActivity.
- `ChromecastUtils.getCastContext()` returns null when `isTvUiMode()` or Play Services unavailable.
- `ChromecastVideoView.loadMedia(url, startTime, autoplay, imageUrl, title)`:
  - `url.replaceFirst("127.0.0.1", <phone Wi-Fi IP>)`; IP from `WifiManager.getConnectionInfo().getIpAddress()` formatted with `Formatter.formatIpAddress`.
  - If the current `MediaInfo.contentId` equals the new URL, just `play()`.
  - Otherwise `RemoteMediaClient.load(MediaInfo.Builder(url).setStreamType(1 /*BUFFERED*/).setContentType("video/mp43").setMetadata(MOVIE metadata with title + poster WebImage).build(), MediaLoadOptions(autoplay, playPosition=startTime))`.
  - Note: `"video/mp43"` is a typo in Stremio's code; use `video/mp4`, or detect the type.
- `loadSubtitles(subUrl, delay, size)`: builds `MediaTrack(id=1, TYPE_TEXT).setSubtype(SUBTITLES).setContentType("text/vtt").setContentId(...)` with customData `{requestId: 2}`, adds `offset` (delay) and `style.fontSize = "<size>px"` to the JSON, then `castSession.sendMessage("urn:x-cast:com.google.cast.media", json)`.
  - Subtitle URL goes through the phone's server: `http://<phone-ip>:11470/subtitles.vtt?from=<urlencoded subUrl>&offset=<ms>`.
- Seek: `seek(t)` then `play()`. Pause/play map directly to `RemoteMediaClient`.

## Findings: new app (2.7.0)

- Native Kotlin with Jetpack Compose and `libstremio_core_kotlin.so`, sharing a core with the Android TV app. Heavily obfuscated (`defpackage/`).
- **No Cast code**: no `com.google.android.gms.cast`, no `androidx.mediarouter`. It does have gms common/dynamite/auth/measurement/ads and Firebase Crashlytics.
- Streaming server: `libnode.so` + `assets/server.js`, run by `com.stremio.android.ServerService` (foreground, notification id 11470). `server.listen(11470)` has **no host argument, so it binds all interfaces and is reachable on the LAN** (same as 1.6.13). Routes `/subtitles.vtt` and `/casting/` still exist.
- **Hook point**: the external-player `ActivityResultContract` in `defpackage/e7.java`, `createIntent` switch **case 2**. Input `i12 { Uri a; long b /*position*/ }`. Logic: if the host is `youtube.com`, return a VIEW intent; otherwise `Intent(ACTION_VIEW)` with extras `return_result=true`, `startfrom=(int)pos`, `position=(int)pos`, `setDataAndType(uri, "video/*")`.
  - Fingerprint on strings: `"return_result"`, `"startfrom"`, `"position"`, `"video/*"`, `"youtube.com"`. Obfuscated names (`e7`, `i12`) will change between versions; the strings should not.
  - The metadata available at this point is only the URI and position. Title and poster would need another hook (optional).
- `server.js` (4.23.0) has desktop Stremio's whole casting module (SSDP/DLNA, mDNS/Chromecast with receiver
  `74B9F456`, `/casting/` API), but mounts it only when `"android" !== process.platform`, so on the phone
  `/casting/` is "Cannot GET" (checked on the device, 2026-12-15). Re-enabling it would not help: its DLNA
  client always plays through `/casting/transcode.mp4` (ffmpeg), and the phone has no ffmpeg. DLNA has to be
  done by the extension, sending the direct stream URL. The `.apkm` is the asset of the `stremio-input`
  release of this repo (download by asset id with `gh api -H "Accept: application/octet-stream"`).
- No anti-tamper or Play Integrity checks found. `zl.v(MainApplication)` reads `signingInfo`, but it is tied to Firebase startup code, not an enforcement check.
- Google sign-in code is present. Re-signing breaks "Sign in with Google"; email login should be fine. The official app must be uninstalled first.
- **Player** (checked in the real APK): three engines behind one interface, chosen by enum `r85`
  (`EXO_PLAYER`, `LIBVLC`, `MPV`, `EXTERNAL`). Media3 is Stremio's own build (`1.11.1-stremio01`), libVLC is
  `org.videolan.libvlc`, mpv is `dev.jdtech.mpv.MPVLib` (instance methods). The interface is `n65`; `zz1` (Exo),
  `as7`/`f30` (VLC), `jj4` (mpv) and `mx7` (YouTube) implement it. Methods: `Y(Uri, long)` load at a position,
  `b()` position, `f()` play, `pause()`, `O(long)` seek, `z(long)` subtitle delay, `m(long)` audio delay,
  `D(float)` subtitle size, `T(ArrayList)` add addon subtitle tracks, `K(track)` select a track (null: subtitles
  off), `stop()`, `release()`. Track class `p87` prints `Track(type=, id=, uri=, label=, language=, embedded=, …)`;
  type enum `d97` is `AUDIO`, `TEXT`, `VIDEO`, `UNKNOWN`. Addon subtitles have a `uri`; embedded ones do not.
- **Player control bar**: one Row (`g93.g`) of icon buttons drawn by `jn.c(modifier, @DrawableRes icon,
  description, tint, enabled, onClick: ji2 /*Function0*/, composer, changed, defaults)`: subtitles, audio, speed,
  scale (each shown when it applies), then always `R.drawable.external_player`. No cast button or icon exists in
  2.x. Stremio's icons are plain drawables (`subtitles`, `audio_tracks`, `speed`, `scale`, `external_player`,
  `tv`, ...).
- Player look, for the cast screen (`CastRemoteView`): background near black, accent purple `#7B5BF5`, fonts
  `plusjakartasans_bold`/`_medium`/`_regular`, drawables `play`, `pause`, `skip_back`, `skip_forward` (plain
  rewind/forward triangles; Stremio writes the step next to them, as "10s"), `chevron_back`. Skip step is
  `settings.getSeekTimeDuration()`, 10 s by default.
- With "Play in external player" on and Stremio's "Run in the background" server setting off, Stremio shows
  "To play content in an external player without interruption, the server must run in the background" and opens
  its settings. That is Stremio's own dialog, not the patch's.

## Findings: Stremio receiver (`C0CAF481`), checked 2026-12-13

- Still registered: Google's app registry (`clients3.google.com/cast/chromecast/device/app?a=C0CAF481`) returns "Stremio-android", trusted, URL `https://stremio.github.io/stremio-cast-receiver/src/` (served, HTTP 200). The GitHub repo itself is not public.
- Built on the **legacy v2 receiver SDK** (`cast_receiver.js` 2.0.0, Google's "sample player" with Stremio changes). It handles standard media-namespace LOAD:
  - `contentType` starting with `video/` (or a `.mp4` URL) plays in a plain `<video>` element. So any `video/*` type works, and `video/mp4` is fine for MP4/MKV-in-browser streams.
  - `.m3u8` or an HLS content type goes through hls.js (needs CORS on the stream server). `.mpd` and `.ism` use the old Media Player Library.
  - Start position: `currentTime` from the LOAD request.
- Subtitles: `media.tracks` of the LOAD request is read only on the HLS path (`loadMedia`), not for plain
  video. What works for every stream is a custom message on the media namespace after the load:
  `{type:"TEXT", subtype:"SUBTITLES", trackContentId, offset (ms), style}`, the same as 1.6.13. The subtitle is
  fetched with `fetch` (CORS) and parsed as SRT-like text; Stremio's server serves any subtitle that way at
  `/subtitles.vtt?from=<url>&offset=<ms>` and sends CORS headers. (A `?subtitlesUrl=…` query in the title also
  works.)
- Confirmed on a device (2026-12-13, `receiver-test/`): current Chromecast firmware still runs it, and a plain MP4 LOAD plays. Keep `C0CAF481`.

## Patch design

1. **Bytecode patch**: at the start of `e7` case 2 (or on its returned intent), call the extension: `CastHook.onCreateIntent(Context)` at the start, and `CastHook.wrap(Intent): Intent` on the returned intent, which reads the uri and position from it. When casting is enabled, it returns an explicit intent to the extension's `CastActivity` carrying them; otherwise the original intent. The user turns on "play in external player" in Stremio settings to use it.
2. **Extension (Kotlin)**:
   - `CastOptionsProvider` (receiver ID is a patch option, `C0CAF481` by default, with an automatic fallback to
     `CC1AD845` at runtime; see `ReceiverChoice`).
   - `CastActivity`: device picker, then start the session, rewrite `127.0.0.1` to the LAN IP (use `ConnectivityManager`/`LinkProperties`; the `WifiManager` IP API is deprecated), `RemoteMediaClient.load(...)` with the position, then finish or show minimal controls.
   - Bundle `com.google.android.gms:play-services-cast-framework` and `androidx.mediarouter:mediarouter`.
3. **Resource/manifest patch**: declare `CastActivity`, add `<meta-data android:name="com.google.android.gms.cast.framework.OPTIONS_PROVIDER_CLASS_NAME" android:value="...CastOptionsProvider"/>`, and inject the mediarouter/cast resources the libraries need. Morphe extensions merge code, not AAR resources. Minimize this by using a custom device picker (`MediaRouter` route list in a plain dialog) instead of `MediaRouteButton`/`MediaRouteChooserDialog`. Use `ResourcePatchContext.get(path, copy)` (arsclib layout differs from apktool).
4. Set `compatiblePackages` to `com.stremio.one` 2.7.0.

## Order of work

1. **Receiver test first (decides the design)**, app in `receiver-test/`: a throwaway sender app that casts a public MP4 to `C0CAF481`. If it loads, keep Stremio's receiver. If not, use `CC1AD845` and send subtitles as a standard `MediaTrack` in `MediaInfo.setMediaTracks` plus `setActiveMediaTrackIds`.
2. Check whether Morphe Manager accepts the `.apkm`. If not, merge the splits with APKEditor (`APKEditor m -i app.apkm`) and patch the merged APK.
3. Set up the repo from `morphe-patches-template`. Done: the template is at the repo root. No GitHub token is needed now: the Gradle plugin is on the Gradle Plugin Portal, the patcher on Maven Central, and its smali/ARSCLib forks on jitpack.io. Needs a JDK (17+) and `ANDROID_HOME`; build with `./gradlew buildAndroid`.
4. Fingerprint plus a no-op hook: confirm with logcat that it fires when "external player" playback starts.
5. Extension `CastActivity` with a debrid (HTTPS) stream first, then a torrent stream (127.0.0.1 rewrite), then subtitles.
6. Resource patch for the library resources; test on a clean install.

## Status (2026-12-13)

On a phone and Chromecast with the real Stremio 2.7.0 (patched with Morphe Manager): casting through "Play in
external player" works, so the `e7` fingerprint, CastActivity, the device picker and the resources work. The
cast button did not appear: its hooks were on libVLC natives, but the stream played in Stremio's ExoPlayer.
Now the stream, position and subtitle come from Stremio's player interface `n65` (`StremioPlayerHooks.kt`,
found by the `Track(type=` string and signatures), which covers all engines. The libVLC/mpv native hooks
were removed (2026-12-14): in 2.7.0 `n65` is always found, so they never ran.

The first button was a floating overlay at the top right of the player, which covered and blocked Stremio's own
buttons there (user report). It was removed. The button is now drawn by Stremio itself, in its control bar after
the external player button (`ControlBarButtonHook.kt`): the patch inserts `CastButton.compose(composer)` after
that `jn.c` call (found by the `external_player` drawable id and the function's shape), which calls `jn.c` again
by reflection with the patch's `drawable/streamiocast_cast` icon and `CastClick` as onClick (`CastClick`'s
placeholder interface is replaced with the app's `ji2` at patch time). The user wants the button like Stremio
1.x had it: an icon among the player's own controls, nothing covered. Patch log on the real APK: "added to
Stremio's control bar after the external player button (Ljn;->c, onClick Lji2;)".

User report (2026-12-13): the button works. The user disliked the old cast screen (rows of plain buttons,
"-30 s / +30 s"); it is now `CastRemoteView`, styled like Stremio's player, with a 10 s step and a dark theme.
The device picker is `CastDevicesView` in a plain `Dialog`, styled like the standard Cast "Cast to" list
(TV icon `drawable/streamiocast_tv` added by CastResourcesPatch, name, status line, the connected device
highlighted, "Stop casting" while casting). The three views share their colors, font and building blocks in `CastUi`. Screenshots in `docs/screenshots/` were rendered with Paparazzi
(layoutlib) in a scratch project, with Stremio's drawables and fonts copied in; not committed.
The cast screen has the TV's volume (slider and mute, `CastSession.setVolume`/`setMute`, updated by a
`Cast.Listener`), and the phone's volume buttons change it while the screen is open (`dispatchKeyEvent`, 5 %
steps; the Cast media session is off, so nothing else does). Icons `streamiocast_volume`/`_volume_off`.
Subtitle timing and size (`CastSubtitlesView`, opened by Stremio's `subtitles` icon in the cast screen's top
bar, shown when a subtitle is cast): 0.25 s steps and 50–200 % in 25 % steps; Reset goes back to the player's
delay and 100 %; the size is kept (SharedPreferences `subtitle_size`). Stremio's receiver gets the whole message
again (`trackContentId`, `offset`, `style.fontSize` = 3em × size): it does not refetch the same link, and a
message without a link and with the current offset would clear the subtitles. Google's receiver: size only, by
`setTextTrackStyle` (font scale); its timing is fixed in the subtitle link when the stream loads.
Not yet tried on the device: the volume controls, the subtitle controls, subtitles.

Done and checked without a device, against `testing/stremio-stand-in` (see docs/DEVELOPMENT.md):
- Patch "Cast to Chromecast" (`patches/.../cast/`), extension (`extensions/extension/`), resources.
- `./gradlew :patches:patchApk` applies it to the stand-in, as an APK or an `.apkm` bundle (merged by the
  patcher's own `ApkMerger`, so APKEditor is likely not needed), and the SDK DEX verifier and class hierarchy
  check pass. Manifest, added resources and the hooked bytecode were inspected in the output.
- Unit tests for the URL helpers pass.

Not yet checked (needs a phone, a Chromecast and the real APK):
- Runtime: the R field remap, CastContext and MediaRouter with the remapped resources, the device picker,
  `127.0.0.1` streams over Wi-Fi, and what Stremio does with the result (`position` and `duration` extras,
  RESULT_OK).
- Classes the extension shares with Stremio. Handled in two steps. (1) The extension build renames the bundled
  library classes (`X` becomes `X$$sc` in the same package; see `extensions/extension/build.gradle.kts` and
  `build/morphe/relocation.txt`). Kept: own, Cast, R and platform classes (a dex copy of `android.*` loses to the
  real class), classes named in library manifests, strings passed to class lookups, native-method classes,
  `android.support` Parcelables, and the supertypes and member types of those. `META-INF/services` files are
  renamed too and added by `CastResourcesPatch`. (2) `SharedClasses` adds missing members to the app's copy of a
  kept class only when it is the extension's copy minus members (same class flags, member flags and opcodes),
  gives app R classes their missing fields (set by LibraryResources), and logs anything still missing. On the
  stand-in, nothing is left. Read the log for the real APK. Not tested at runtime: whether the renamed GMS
  basement classes (DynamiteModule, GoogleApiAvailability) work next to Stremio's own copies.
- When `n65` or the control bar is not found (as on the stand-in), there is no cast button; casting still
  works through the external player.

Findings while building it:
- Morphe merges an extension's classes; an app class of the same name wins (`ClassMerger`), whole: none of
  the extension's members are added to it (checked: `IconCompat` has 71 members in the extension, 14 in the
  stand-in and 14 in the output). Library R classes
  come with the extension, and library code reads them with `sget` (no inlined ids), so remapping the fields at
  runtime works. R fields in the extension are not final.
- `resourceId()` only knows the input APK's resources, not ones a patch adds, so ids cannot be fixed at patch time.
- The resource encoder takes the type of a values file from its name: write `res/values/strings.xml`,
  `bools.xml` and so on, not one mixed file ("Undefined entry name").
- On the stand-in, R8 inlined `createIntent` into its caller until a keep rule stopped it. If a future Stremio
  build inlines it the same way, the fingerprint will not match.
- Subtitles go with the cast button only: CastButton passes the subtitle selected in Stremio's player (from
  `K`/`T`, delay from `z`) to CastActivity, which sends it through `MediaUrls.subtitleUrl` (the phone's
  `/subtitles.vtt`) as the custom message (Stremio's receiver) or as a text `MediaTrack` (Default Media
  Receiver). The external-player path gets no subtitle: Stremio passes only the uri and position.
- The external-player hook (`e7`) is applied only when the cast button cannot be added (no `n65` or no
  control bar): with the button, "Play in external player" opens the real external player (user request,
  2026-12-15). On the stand-in there is no button, so the hook is applied there.
- DLNA (branch `feature/dlna`, 2026-12-15): `Dlna`/`DlnaXml` in the extension, the TVs listed in the
  same picker (ids `dlna:<UDN>`), the same CastRemoteView. Direct stream URL (Wi-Fi IP rewrite), no
  subtitles, no transcoding. Builds, unit tests and the real APK's DEX verification pass; not yet tried on a
  TV (the user has a Hisense).
- The receiver falls back to `CC1AD845` by itself: once per cast after a session start, load or playback
  failure (reset when the next cast starts), and for good (SharedPreferences `app.streamiocast.cast`) only when
  the device reports APPLICATION_NOT_FOUND. CastActivity then shows "Use Stremio's receiver again".
- Audio conversion (2026-12-16, branch `feat/audio-converter`; replaces the `/hlsv2` attempt of PR #10-#13):
  Chromecasts cannot decode AC3/E-AC3/DTS/TrueHD. The patch adds an LGPL ffmpeg/ffprobe build
  (`scripts/build-ffmpeg-android.sh`) as `lib/arm64-v8a/libstreamiocast_*.so` (Android 10+ runs programs
  only from `nativeLibraryDir`; Stremio has `extractNativeLibs=true`). Morphe Manager patches the base APK
  of a bundle on its own (no `lib/`): the binaries go into the base then, and are left out only when `lib/`
  has other ABIs and no arm64-v8a.
  - Why not Stremio's `/hlsv2`: its `requiresTranscoding` re-encodes the video with libx264 whenever ffprobe
    finds no keyframe index (common for a torrent read from the start; the error is swallowed). The LGPL
    build has no libx264, so the device got "video track: HTTP 500". Stremio's receiver also plays HLS from
    0 and retries hls.js errors forever.
  - Now as desktop Stremio's `Casting.transcode`: `ConvertServer` (no Android classes, unit tested) on port
    11471, all interfaces, a random key (`files/streamiocast_convert.key`) in every request. `GET /convert?k&t&u`
    runs `ffmpeg -ss t -i u -map 0:v:0 -map 0:a:0 -c:v copy -c:a aac -ac 2 … -f matroska pipe:1` per request
    (no index needed). It runs in `CastService` (below), so it listens only while casting. Log in
    `cache/streamiocast_convert.log` (hosts only: debrid links hold tokens).
  - CastActivity: `/hlsv2/probe` of Stremio's server for the codecs and duration (converts only when the
    first audio is not aac/mp3/opus), then reads 256 KB of `/convert` over Wi-Fi (EBML header) before
    casting. The cast goes to Stremio's receiver (plain `<video>`, `video/x-matroska`), `currentTime` 0,
    metadata `seekTime` (s) and `duration` (ms), which the receiver uses for its time bar. Seeking reloads
    from the new position (debounced 800 ms).
  - ffmpeg starts a copied video at the keyframe before `t` (its seek also subtracts 0.13 s when there are
    B-frames): `GET /start` with the same `t` runs the same seek with `-copyts -frames:v 1 -debug_ts -f null`
    and answers that keyframe's time, which is the stream's time 0. It runs next to the load; until it
    answers, `t` stands in. Position = that + the receiver's time.
  - Subtitles: Stremio's receiver shows the cue at `currentTime - offset` and keeps cues in time order for
    a binary search, and Stremio's `/subtitles.vtt?offset=` breaks the order with negative shifts. So
    `GET /subtitles?k&shift&u` (only from `http://127.0.0.1:11470/`) moves the cues earlier itself and drops
    those before 0; the receiver's `offset` stays the user's delay.
  - ffmpeg reconnects to the source (`-reconnect*`), so a dropped debrid connection does not end the
    stream; a converted stream that still ends over a minute early is loaded again (3 times at most).
    ffmpeg's messages are logged with every link cut to its host.
  - Checked on a PC (2026-12-16) with the Linux build, a 25 min H.264 + E-AC3 5.1 MKV behind a slow server
    (3 s per request, 2 MB/s): `/start` at 1016 s said 1014 s (as ffmpeg's output), Chromium played the
    stream with audio decoding, and the receiver's own `parsesubs.js`/`subsync.js` showed the cue for
    movie second 1016 at stream time 2.3 s. Not yet on a phone and Chromecast. DLNA still gets the raw URL.
- Casting with Stremio closed (2026-12-17, branch `fix/background-and-subtitles`; user report on dev.10:
  casting stopped when Stremio left the screen). Android freezes an app's processes without a foreground
  service. `CastService` (main process, `foregroundServiceType="mediaPlayback"`; Stremio 2.7.0 already has
  the permissions) runs from the first load of a Cast session ("Casting to <TV>" notification with "Stop
  casting") and stops 20 s after the session ends (3 min if none ever connected). It holds the converter
  and ticks the subtitle feed, with a partial wake lock and a Wi-Fi lock (as ExoPlayer for network streams);
  a suspended or resuming session counts as connected. If Android refuses the service, the converter starts
  in the activity's process. Torrents also need Stremio's own server, which stops in the background
  unless Stremio's "Run in the background" setting is on; the patch cannot change that.
- Subtitles through the Cast connection (same branch; user report: no subtitles on dev.10). The receiver
  fetched them from the phone over plain http from an https page; current Chrome blocks that (mixed
  content and local network access, checked with Chromium 158), and what the Chromecast's browser allows
  could not be checked here. Now `SubtitleFeed` fetches the WebVTT from Stremio's server on the phone,
  parses it (`Vtt`), and sends Stremio's receiver its usual message with a `data:text/vtt;base64,…` link
  holding the cues around the position (at most 36 KB of text, about 48 KB of message, under Cast's 64 KB;
  about 10 minutes of a typical subtitle), and the next part 3 minutes before the end of the one it has or
  after a seek out of it. The receiver's `loadSubs` (`fetch` + `parseSubs`) reads a `data:` link like any
  other (checked in Chromium with the receiver's own scripts). Delay and size still go in the same message.
  Google's receiver keeps the subtitle link in the load (converted streams through the converter's
  `/subtitles`, which now answers CORS preflights). Not yet tried on a device.
- The template's release workflow fails on every push until `main` and `dev` branches exist on GitHub.

## References

- Morphe patches template: https://github.com/MorpheApp/morphe-patches-template
- Morphe patcher docs: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/README.md
- Fingerprinting / instruction filters: https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md
- ReVanced to Morphe API changes: https://github.com/MorpheApp/morphe-patcher/issues/22
- Stremio missing-cast issue: https://github.com/Stremio/stremio-bugs/issues/1329

---
trigger: model_decision
description: Quick IPTV Player v2.4 (com.pappuraj.quickiptvplayer) patch architecture, file paths, and obfuscated DEX mappings
---

# Quick IPTV Player v2.4 (`com.pappuraj.quickiptvplayer`)

- **Target:** `com.pappuraj.quickiptvplayer`, version `2.4`, `versionCode=8`, `ApkFileType.XAPK` (`COMPATIBILITY_QUICK_IPTV` in `patches/src/main/kotlin/app/template/patches/shared/Constants.kt`).
- **Splits:** Base APK (`com.pappuraj.quickiptvplayer.apk`, single `classes.dex`) is patched; install alongside the unmodified split APKs (e.g., `config.arm64_v8a.apk` or `armeabi-v7a` on 32-bit Android TV, plus density/locale splits).
- **Logcat Tag:** `QuickIptvMorphe`

## Selectable Patches & File Paths
- **Patches (`patches/src/main/kotlin/app/template/patches/quickiptv/`):**
  1. `QuickIptvSearchHealthPatch.kt` (`Search & Favorites Stream Health Checker`)
  2. `QuickIptvDisableStartupScanPatch.kt` (`Disable Startup Scan & Clear Stale Health Cache`)
  3. `QuickIptvBypassPlayStorePatch.kt` (`Bypass Play Store Startup Prompt`)
  4. `QuickIptvTvRemoteFixPatch.kt` (`Fix Android TV Long-Press Channel Menu`)
  5. `QuickIptvPlaybackResiliencePatch.kt` (`Improve Live Stream Stability & Auto-Reconnect`)
  - Shared fingerprints: `Fingerprints.kt`
- **Extensions (`extensions/extension/src/main/java/app/template/extension/`):**
  - `QuickIptvSearchChecker.java` — IME-close Search trigger, immediate Favorites trigger, sequential 1-worker HTTP `GET` probe (`4.5s/5s` timeouts, manual cross-protocol `301/302/303/307/308` redirects, `1` retry after `350ms` with `7s/7s` timeouts on `403/429/502/503/EOF/socket` errors), generation cancellation (`GENERATION`), and cache clearing (`clearCacheOnNewPass`).
  - `QuickIptvTvRemoteFix.java` — Suppresses trailing D-pad Select/OK `KeyDown` repeats and `KeyUp` for `2000ms` after long-press opens the channel context menu.
  - `QuickIptvStreamProxy.java` — Localhost (`127.0.0.1`) MPEG-TS (`188`-byte `0x47` sync-aligned) stitching proxy for `.ts` / `extension=ts` / `live.php` streams; uses `Connection: close` and a `5000ms` read timeout on upstream requests and backs off (`1.5s/3s/5s`, allowing up to 3 pre-header retries) on `407`/`429`/`503` rate-limit/slot-lock errors; keeps ExoPlayer's local socket open across upstream EOF disconnects or read timeouts (resetting `consecutiveFailures` whenever `>= 64KB` was forwarded on the attempt, even if it ended in a read timeout), fast-skips already-played ring-buffer overlap on reconnect (within a `60s` window behind `maxRawAudioPts90k` on the pinned `audioPid`, capped at `262144` packets, falling back on clock resets), calibrates on the first audio PES PTS across stitches using the dynamically measured `lastAudioStep90k` (defaulting to `32ms` / `2880` ticks, clamped `20ms–500ms`, buffering up to `4096` pre-audio packets with `findAnyPesPts` fallback) and rewrites 33-bit PCR/PTS/DTS timestamps continuously to prevent `Unexpected audio track timestamp discontinuity`, and applies `#EXTVLCOPT` `User-Agent`/`Cookie` headers and manual cross-protocol redirects.
  - `QuickIptvPlaybackResilience.java` — Tunes `Lpo0;` HTTP read timeout to `15000ms` (keeping `10000ms` connect timeout and `allowCrossProtocolRedirects = true`), parses `#EXTVLCOPT:http-user-agent` / `#EXTVLCOPT:http-cookie` in `Lfh1;.j` and applies them per-stream in `Lso0;.w` (and `QuickIptvStreamProxy`), routes `.ts` streams through `QuickIptvStreamProxy` in `Lc33;.b`, monitors playback position (`getCurrentPosition()`) every `2000ms` in both `STATE_BUFFERING (2)` and `STATE_READY (3)` while not user-paused, cancels any pending reconnect timer when `onIsPlayingChanged(true)` fires, performs a full stream reload (`Lc33;.a()`, reset `i`/`j` to `0`, `Lc33;.b(url, C.TIME_UNSET)`) after `4000ms` (`2` ticks) of stalled position in `STATE_READY` or `10000ms` (`5` ticks) without position or `getBufferedPosition()` advancing in `STATE_BUFFERING` (exponential backoff `1s..8s`, capped at `4` retries, reset after `10s` stable playback) or immediately (`0ms`) on first `unexpected STATE_ENDED`, hooks `Ln43;.e(Lvu1;)` and `Lq41;.P(Z)V` / player `Proxy` so manual Play while frozen/stopped immediately reloads, and recovers on unexpected `STATE_IDLE` and terminal/blocked `onPlayerError` decisions (`Lfe3;` / `Lce3;`).

## Verified Obfuscated DEX Mappings (`classes.dex`)
- **Channel model (`Lvu1;`):** `Lvu1;->c:Ljava/lang/String;` holds the stream URL; `b` is channel name, `e` is group/category.
- **Health status enum (`Ld30;`):** `a` = `CHECKING` (`"Checking…"`), `b` = `READY` (`"Stream ready"`), `c` = `FAILED` (`"Check failed"`), `null` = `"Not checked yet"`.
- **Health manager (`Lx30;`):**
  - `Lx30;->d:Lrj1;` (persistent disk store), `e:Ljava/util/concurrent/ConcurrentHashMap;` (results), `f:Ljava/util/concurrent/ConcurrentHashMap$KeySetView;` (active checking set), `h:Lw14;` (UI refresh counter).
  - `Lx30;->a()V` increments `h` to trigger Compose UI recomposition.
  - `Lx30;->e(Ljava/lang/String;Z)V` stores `READY`/`FAILED` in `e` and calls `a()`.
  - `Lx30;->f(Lwc3;Lu14;Lu14;Lu14;Lu30;Lbh0;)V` is the full-playlist background scanner; `QuickIptvDisableStartupScanPatch` returns early (`return-void`) after `logBackgroundScanBlocked()`.
  - `Lx30;->d(Landroid/content/Context;Ljava/lang/String;ZLbh0;)Ljava/lang/Object;` is ExoPlayer's internal probe (`User-Agent: QuickIPTVPlayer/1.0`, `10000ms` timeouts, `allowCrossProtocolRedirects=true`).
- **Persistent store (`Lrj1;`):** `Lrj1;->a:Ljava/io/File;`; `Lrj1;->d()Ljava/util/HashMap;` loads cached statuses on startup. `QuickIptvDisableStartupScanPatch` hooks `d()` -> `clearPersistentStore(p0)` to delete `a` / `.tmp` and return an empty `HashMap`.
- **Search & Favorites filter (`Ld63;` / `Lf63;`):**
  - `Lf63;->e:Lx30;`; `Ld63;->v:Ljava/lang/Object;` holds `Lf63;`.
  - `Ld63;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;` reads `Lo71;` (`c:String` query -> `v4`, `d:Z` `favoritesOnly` -> `v5`), builds filtered `ArrayList<Lvu1;>` (`v9`), and constructs `Ly30;`.
  - `QuickIptvSearchHealthPatch` hooks right before `return-object v3` (`Ly30;<init>` match index `+ 2`), calling `onSearchOrFavoritesFiltered(v0, v4, v5, v9)`.
  - `QuickIptvSearchChecker` attaches `ViewTreeObserver.OnGlobalLayoutListener` on the active Activity's `decorView` (`WindowInsets.Type.ime()` on API 30+, display frame fallback on API < 30) so Search checks wait until the keyboard closes, while Favorites checks start immediately (`0ms`).
- **Play Store / PairIP block:**
  - `Lcom/pairip/application/Application;->attachBaseContext(Landroid/content/Context;)V` calls `Lcom/pairip/licensecheck/LicenseClient;->checkLicense(Landroid/content/Context;)V`.
  - `QuickIptvBypassPlayStorePatch` hooks `checkLicense` -> `logPlayStoreBypass()` + `return-void`.
- **Android TV long-press menu bug:**
  - `Lyw;->invoke(Ljava/lang/Object;)Ljava/lang/Object;` handles D-pad OK `KeyDown` (`getRepeatCount() > 0`) and invokes `onLongClick` (`Lde1;->invoke()`), opening the channel context menu (`Le20;`).
  - `Le20;` immediately focuses `"Play"` (`Llt4;->a`) via `FocusRequester` + `LaunchedEffect`; held `KeyDown` repeats + `KeyUp` then hit Compose `AbstractClickableNode.onKeyEvent` (`Lw;->A(Landroid/view/KeyEvent;)Z`), closing the menu and playing the channel.
  - `QuickIptvTvRemoteFixPatch` hooks `Lyw;->invoke` before `onLongClick.invoke()` (`onLongPressMenuOpened()`) and `Lw;->A` at index `0` (`shouldSwallowKeyEvent(KeyEvent)`).
- **Video Player & Playback Resilience (`Lc33;` / `Lb33;` / `Lq41;`):**
  - `Lc33;` is the ExoPlayer/Media3 controller: `c:Lq41;` (ExoPlayer), `h:Ljava/lang/String;` (current stream URL), `l:Z` (paused in background via `sn2.f` `ON_STOP`/`ON_START`: `true` when stopped, `false` in foreground), `n:Z` (released), `a()V` (cancel pending retry), `b(Ljava/lang/String;J)V` (load/prepare URL), `c()V` (reconnect current URL).
  - `Lc33;-><init>(Landroid/app/Application;Lbs0;Lrq2;Lhx;)V` configures `Lpo0;` (`DefaultHttpDataSource.Factory`: `b` = `"QuickIPTVPlayer/1.0"`, `c` = `10000ms` connect, `d` = `10000ms` read, `e` = `true` cross-protocol redirects), `Ljp0;` (`DefaultLoadControl` via `Lbs0;` + `Lhx;`), and `Lp24;` (`DefaultLoadErrorHandlingPolicy`, `j(I)I` returns `8`).
  - `Lq41;` (ExoPlayer): `r()I` = `getPlaybackState()`, `q()Z` = `getPlayWhenReady()`, `k()J` = `getCurrentPosition()`, `e()J` = `getBufferedPosition()`, `x()Z` = `isCurrentMediaItemDynamic()`, `y()Z` = `isCurrentMediaItemLive()`, `F()V` = `prepare()`, `P(Z)V` = `setPlayWhenReady(boolean)`.
  - `Lb33;` (`Player.Listener`): `k(I)V` = `onPlaybackStateChanged`, `G(Z)V` = `onIsPlayingChanged` (resets `c33.i`/`j` after `20s`), `v(Lz31;)V` = `onPlayerError` (`Lqu2;.m(errorCode, i, rq2.e)` returns `Lde3;` seek-live-edge, `Lee3;` retry up to `6` times, `Lfe3;` blocked/no-retry, or `Lce3;` fatal failure).
  - `QuickIptvPlaybackResiliencePatch` hooks `Lc33.<init>`, `Lc33.b`, `Lb33.k`, `Lb33.G`, `Lb33.v` (before `Lfe3;.a` check), `Lq41;.P(Z)V` (concrete `setPlayWhenReady`), `Ln43;.e(Lvu1;)` (channel open), `Lfh1;.j` (`#EXTVLCOPT` M3U parser), and `Lso0;.w` (per-stream `HttpURLConnection` header injection).

# Thread Ripper patches (YouTube Android, Morphe)

Reference device: the maintainer's phone (vivo V2417A, China ROM OriginOS, Android 16) running YouTube 21.35.448 patched by Morphe Manager with official Morphe Patches v2.6.0, "Spoof video streams" = visionOS (until 0.3.2: YouTube 21.16.256, official v1.45.0). In 2.6.0 the client setting (`morphe_spoof_video_streams_client_type`) defaults to `TV_SABR`, a SABR client the download patch leaves alone; the selectable non-SABR clients include "visionOS 1.02" (`VISIONOS_1_02`), "visionOS 1.06" (`VISIONOS_1_06`) and "Android VR Downgraded" (`ANDROID_VR_DASH`). The patch swaps visionOS 1.02/1.06 internally for `VISIONOS_1_03`/`VISIONOS_1_06_AV1` when needed, and a stored `VISIONOS_1_03` or `VISIONOS_1_06_AV1` is reset to the default at start. 1.45.0 defaulted to `VISIONOS_1_02`, so a phone that never changed the option plays SABR (`TV_SABR`) after the update to 2.6.0 until visionOS is chosen again; the extension log then has no `Open itag` lines. The stutter only happens on the phone; desktop web YouTube is fine (`docs/adr/0001-android-patch-instead-of-web-userscript.md`).

- Git strategy: branch, fast-forward into `main` when done, no PRs.

## Agent skills

### Issue tracker

GitHub Issues on this repo, via the `gh` CLI. See `docs/agents/issue-tracker.md`.

### Triage labels

The five default roles (`needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`). See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: `GLOSSARY.md` and `docs/adr/` at the root. See `docs/agents/domain.md`.

## Docs

- `docs/download.md`: the download hook, what is left native, request priority. Read before changing `ThreadRipper`, `Session` or `MediaRequest`.
- `docs/preload.md`: the LoadControl hooks for preload and stall recovery. Read before changing `Preload` or `StallRecovery`.
- `docs/settings.md`: the settings screen and setting precedence. Read before adding a setting.
- `docs/warp.md`: the VPN service, WireGuard client, device registration and lifecycle hook.
- `docs/measurements.md`: dated buffer, memory and startup measurements. Check before measuring again or quoting a number.
- `CODING_STANDARDS.md`: how fingerprints match. Read before writing or changing a fingerprint.

## 開發設定

- quick-test: `timeout 240 scripts/test-local.sh --tests '*{target}*'`
- merge-gate: `timeout 600 scripts/test-local.sh --merge`
- high-risk: `extensions/youtube/src/main/`, `patches/src/main/`, `scripts/device/`

Use [local tests](README.md#local-tests) for development, debugging, regression and release checks. Turn new reports into synthetic inputs to the actual hooks. For a bug, reproduce it on the affected revision and rerun the case after the fix. Keep private recordings and URLs outside Git.

## Build

- Build: `JAVA_HOME=<JDK 21> ./gradlew buildAndroid` → `patches/build/libs/patches-<version>.mpp` (Gradle 9.9.4, plugin `software.morphe.patches` 2.3.1 from the Gradle Plugin Portal, `io.github.morpheapp:morphe-patcher` 2.9.0; no GitHub Packages token). PATH's `java` is 11 on the work PC; JDK 21 is `C:/Program Files (x86)/Android/openjdk/jdk-21.0.8`. Behind the corporate proxy add `JAVA_TOOL_OPTIONS=-Djavax.net.ssl.trustStoreType=Windows-ROOT` (the proxy CA is only in the Windows certificate store; TLS verification stays on).

## Explicitly requested installation or device diagnosis only

Keep these actions out of routine tests and merge or release checks. Use the following procedures only for the specific operation requested.

- `scripts/device/install.sh [LOCAL_DIR]`: build, patch the original APK with official `patches-2.6.0.mpp` plus ours (morphe-desktop 2.8.0 on JDK 21), sign with the user's exported `Morphe.keystore` (Morphe Manager default credentials), `adb install -r`. Inputs live in ignored `.local/` (original APK, keystore, official bundle, morphe-desktop CLI, jadx 1.5.7, decompiled sources: `.local/yt-src-21.35.448/` and the 21.16.256 build with our hooks in `.local/yt-src-21.16.256-tr/`, past results). A worktree has no `.local/`: pass the main checkout's. Never commit anything from `.local/`.
- Rebuilding `.local/` on a new machine: `Morphe.keystore` comes from the phone's `/sdcard/Download` (`adb pull`); `patches-2.6.0.mpp` and `tools/morphe-desktop-2.8.0-all.jar` come from `gh release download` (`MorpheApp/morphe-patches` v2.6.0, `MorpheApp/morphe-desktop` v2.8.0), jadx from `skylot/jadx` releases; the original APK is the YouTube 21.35.448 universal nodpi APK (not a bundle), checked with `apksigner` (Google certificate), downloaded on the phone, not over the corporate network. A patched APK signed with the keystore has certificate SHA-256 `d3cd0981…` and installs over the phone's app.
- The vivo phone's adb serial is `10AE9S0X9R000HE`. Connect it by USB cable, never over wireless debugging, and do not ask the maintainer to turn wireless debugging on. If `adb devices` does not list it, run `lsusb -v -d 2d95:`: the phone listed without an ADB interface (class 255, subclass 66) means USB 偵錯 is off on the phone, so ask the maintainer to turn that on.
- The vivo phone shows an install confirmation screen for adb installs: tell the user before installing.
- The phone runs with `log.tag=I`; debug logs are dropped, so the extension logs at info level when `log=true`.
- Runtime switch without repatching: system properties `debug.tr.<name>` (names and defaults in `Config`; for example `adb shell setprop debug.tr.threads 1`), read on every media request. `threads=1, chunk_kib=65536` reproduces the app's one-request-per-segment behaviour for A/B; classify results by the logged actual `threads`, not by intended mode.
- Stall ground truth: `scripts/device/freeze-ab.sh` (cold start per period at a fresh position, screen recording) + `freeze-report.sh` (`docs/adr/0005-stalls-measured-from-screen-recordings.md`). Keep start positions inside the video length.
- Opening speed (home feed, video, list) with and without WARP: `scripts/device/open-ab.sh`, then `open-report.py`. It turns on `debug.tr.warp_mobile`, as WARP otherwise stays off on mobile data; check `tunnel=` in its output before calling a round "on". Do not open a video by link from the home feed: the feed's inline preview takes the player back and leaves the watch page grey.
- How often YouTube refuses WARP connections, without touching the app: `scripts/device/warp-survey/run.sh`.
- Network diagnosis: `scripts/device/net-monitor.sh OUTDIR CACHE_NODE_IP` samples Wi-Fi, gateway/1.1.1.1/cache-node ping, thermal state and per-range throughput every ~2 s while the phone is used normally.
- For stall A/B tests, use the strongest existing setting as the control group (official Playback buffer = Maximum), not the default.
- For explicitly requested network measurements, use uncached videos (a replayed video plays from disk cache and makes no requests). Network capacity varies minute to minute, so one run settles an effect bigger than that swing (seconds of startup, a stall gone); for a smaller one, say what evidence is missing.

### Device measurement caveats

- Do not launch the app with `adb shell monkey -p <pkg> ... 1`: the one injected event can be a rotation event and it turned the phone's portrait lock off. Use `adb shell am start -n app.morphe.android.youtube/.morphe_black_1` (resolve with `cmd package resolve-activity --brief`).
- Stopping a background task in this Windows/Git Bash setup does not kill child scripts; an orphaned A/B loop kept writing settings and mislabeled rounds. Check `ps -ef` and kill leftovers before a new run.
- The emulator's network latency drifted from ~20 ms to 150–500 ms while the host stayed at 16 ms, and throttling (`emu network speed`) has no effect: use the host replay for LoadControl decisions. Report download speed and visible startup as unmeasured by the replay.
- On the phone logcat's monotonic clock and /proc/uptime differ (sleep); align them with the TRSYNC line.
- The Bilibili Thread Ripper patch on the same phone also reads `debug.tr.*` (`warp`, `log`, ...): a property set for one app changes the other (setting `debug.tr.warp` made Bilibili ask for VPN permission). Clear what you set when done.
- During app start the ROM's per-process log rate limit (`W/ratelimit ... Single process limit`) can drop every line of the app, ours included: log a summary a few seconds later instead of per-event lines, and judge launches from screenshots.

## Release

Published as a Morphe patch source: Morphe Manager reads `patches-bundle.json` from `main`, which points at the `.mpp` attached to a GitHub release.

The repo is public but for the maintainer's own use: do not list it (awesome-morphe and similar), open issues/PRs upstream, or announce it anywhere unless the maintainer asks.

1. Bump `version` in `gradle.properties`, then run the merge gate above to test and build the patch.
2. Update `patches-bundle.json` (`version`, `created_at` in UTC without a zone suffix (Manager reads it as UTC; local time shows the release as hours in the future), `description`, `download_url` = `https://github.com/bennytsai1234/youtube-thread-ripper/releases/download/v<version>/patches-<version>.mpp`).
3. Commit, tag `v<version>`, push, then `gh release create v<version> patches/build/libs/patches-<version>.mpp`.

Not done yet: CI release automation and checks on YouTube versions other than 21.35.448 (21.46+ can make media requests native, past the hooks: `docs/download.md`).

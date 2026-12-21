# Detox Patches — Agent Guide

Instructions for AI coding agents working in `tshrwbl/morphe-detox-patches`.

## Project Overview & Philosophy

- **Name:** Detox Patches — anti-QoL, intentional-friction patches **compatible with Morphe**.
- **Naming rule (`NOTICE` §7c):** Never use "Morphe" as part of the product/project name or imply Morphe authorship. Use **"Detox Patches"** (with descriptive text like "compatible with Morphe" / "for Morphe").
- **Design philosophy:** Invert James Clear's *Atomic Habits* 4 Laws to break autopilot scrolling without making apps unusable (otherwise users uninstall and go back to stock):
  - **Make it Invisible:** hide Reels/Shorts/Explore tabs, notification dots, algorithmic feeds.
  - **Make it Unattractive:** mute colors/grayscale, remove autoplay & flashy animations.
  - **Make it Difficult:** subtle launch pause/cooldown, deliberate loading delays before short videos.
  - **Make it Unsatisfying:** hide counters, add awareness cues (e.g., daily open count), make closing the app 1 tap easier than staying.
- **Target UX:** Calm, subtle, respectful friction — never punishing crashes or nag loops.

## Repository Layout

- `patches/src/main/kotlin/app/detox/patches/` — Kotlin patch definitions (`group = "app.detox"`).
  - Universal patches omit `compatibleWith(...)` (`compatiblePackages: null` in `patches-list.json`) and use `default = false`.
  - App-specific patches declare `Compatibility(...)` with verified app versions/APK file types (`APK`/`APKM`/`XAPK`).
- `extensions/extension/src/main/java/app/detox/extension/` — Android extension compiled into `extensions/extension.mpe` (`namespace = "app.detox.extension"`).
- `patches/build/libs/patches-*.mpp` — compiled Morphe patch bundle artifact.
- `morphe-signing.pub` — committed public key for release signature verification (`morphe-signing.key` is gitignored and stored as GitHub secret `MORPHE_SIGNING_KEY`).

## Build & Verify Commands

### Windows / Java 25 TLS note
If Gradle drops TLS handshakes against `plugins.gradle.org` or Maven Central on JDK 25, set:

```powershell
$env:JAVA_TOOL_OPTIONS = '-Djdk.tls.namedGroups=x25519,secp256r1,secp384r1'
```

### Build `.mpp` and run Android API 26 check
```powershell
.\gradlew.bat :patches:buildAndroid --no-daemon --max-workers=1
```

### Preview generated patch metadata
```powershell
.\gradlew.bat :patches:generatePatchesList --no-daemon --max-workers=1
# Always restore after inspecting — release.yml owns this file:
git checkout -- patches-list.json
```

### Patch & test an APK locally
Use `morphe-desktop-*-all.jar` (from `MorpheApp/morphe-desktop` releases) with `--validate`:

```powershell
java -jar morphe-desktop-2.7.0-all.jar patch `
  --patches="patches\build\libs\patches-1.0.0.mpp" `
  -e "Launch delay" `
  --validate `
  --out="out.apk" `
  "input.apk"
```

Install and inspect logs over ADB:

```powershell
adb install -r "out.apk"
adb logcat -s DetoxLaunchDelay AndroidRuntime:E
```

- On Xiaomi/POCO (MIUI) devices, `INSTALL_FAILED_USER_RESTRICTED` usually means the on-device "Install via USB" prompt timed out.
- For manual UI verification, **ask the user instead of taking unsolicited screenshots**.
- Never uninstall an existing app (which wipes login/data) without asking the user first.

## Morphe Patcher 2.9.0 & Extension Conventions

- **Use the unified `patch(...)` DSL** (not deprecated `bytecodePatch` / `resourcePatch`).
- **Use `mutableClassDefBy(...)` / `mutableClassDefByOrNull(...)`** (not `proxy(classDef).mutableClass`).
- **Extension merge timing:** `BytecodePatchContext.mergeExtension` runs immediately before `Patch.execute {}`, so option injection into extension config classes (e.g., `LaunchDelayConfig`) works directly inside `execute {}`.
- **Keep `extensions/` dependency-free:** Pure Android SDK Java (min API 26, no AndroidX, no Kotlin stdlib bloat) so `extension.mpe` stays tiny and avoids conflicts with any host app. `extensions/proguard-rules.pro` uses `-dontoptimize` and keeps non-Kotlin classes so config methods keep exact 2-instruction bodies (`const*`/`ldc` + `return*`).
- **Keep injected hooks minimal & register-safe:** Prefer a single-register call in `Application.onCreate()`:
  `invoke-static {p0}, Lapp/detox/extension/LaunchDelay;->install(Landroid/app/Application;)V`
  Only modify `AndroidManifest.xml` as a fallback when `<application>` has no `android:name`.
- **Defensive runtime coding:**
  - Wrap host-app hooks in `try/catch (Throwable)` — never crash the host app.
  - Check `activity.isFinishing()` / `activity.isDestroyed()` before touching windows or views.
  - `AudioFocusRequest.Builder` throws `IllegalStateException` if `.setWillPauseWhenDucked(true)` or delayed focus is used without `.setOnAudioFocusChangeListener(...)`. Isolate audio focus and `STREAM_MUSIC` mute in separate `try/catch` blocks.
  - Always idempotently restore mutated global state (`AudioManager` mute/focus, `ProxySelector`, hidden sibling view visibility) on countdown completion, `onActivityStopped`, and `onActivityDestroyed`.
- **Known platform limit:** In-process `ProxySelector` blocks standard Java/OkHttp/HttpURLConnection requests during the pause, but apps using custom native C++ networking (e.g., Meta MNS/Fizz, Google Cronet) can bypass it. Do not claim 100% network cutoff for those without a per-app hook or VPN.

## Git, Branches & Release Workflow

- **Make all changes on `dev`.**
- **Semantic commits only:**
  - `feat: ...` — new feature/patch (triggers signed pre-release on `dev`)
  - `fix: ...` — bug fix (triggers signed pre-release on `dev`)
  - `chore: ...` — internal/docs/config change (verifies compilation only, no release)
- **Stable releases:** Merge `dev` → `main` (**never squash**). `.github/workflows/release.yml` handles building, signing, attesting, publishing, and back-merging `main` → `dev`.
- **Do NOT manually edit or commit generated files:** `patches-list.json`, `patches-bundle.json`, `PATCHES.md`, `CHANGELOG.md`, or the generated patches section of `README.md`.
- **Never commit:** `morphe-signing.key`, `*.apk`, or temporary scratch artifacts.
- **Never force-push** semantic-release commits.
- **Do not replace `.github/workflows/release.yml` or `.releaserc`** — modify them only if explicitly requested.

## Current Patches

- **Launch delay** (`app.detox.patches.universal.launchdelay.launchDelayPatch`) — universal, `default = false`, category `Detox`.
  - Options: `delaySeconds` (`1–30`, default `5`), `cooldownSeconds` (`0–600`, step `10`, default `60`), `promptText` (default `"Take a breath before scrolling"`), `showOpenCount` (`true`), `silenceAudio` (`true`), `blockNetwork` (`true`).
  - Logcat tag: `DetoxLaunchDelay`.

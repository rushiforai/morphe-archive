# Akira patches menu

- **Patch name:** `Akira patches menu`
- **Category:** `Interface`
- **Default:** `true` (enabled)
- **Options:**
  - `startEnabled` (`Boolean`, default `true`) — Initial state of the master switch on first launch. Set to `false` to ship patches installed-but-disabled until toggled on inside Settings.
  - `menuTitle` (`String`, default `"Akira patches"`) — Label used for the Settings row and modal header.
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Sources:**
  - [`AkiraPatchesSettingsPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/settings/AkiraPatchesSettingsPatch.kt)
  - [`AkiraRuntime.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/shared/AkiraRuntime.kt)
  - [`JsChunkEngine.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/shared/JsChunkEngine.kt)

## What It Does

Adds an **"Akira patches"** settings option card inside **Profile → Settings** (right below **Billing**), opening W3Schools' native `FullPageModal` with matching pixel-art toggle switches (`--toggle-track-*`, `--toggle-thumb-*`, `--profile-settings-option-border`), category section headers (`Learning`, `Interface`, `Privacy`, `System`), light/dark theme variables, and haptic tap feedback.

Inside **Akira patches**, users can:

- Toggle a **Master switch (`Enable Akira patches`)** with a live **active count badge** (e.g. `12/24 active`) to see how many installed runtime patches are currently enabled and temporarily disable/re-enable all runtime JS patches at once (dimming individual rows when off).
- Filter installed patches with an instant **search bar** (case-insensitive substring matching across patch title, description, category, and sub-option labels), **horizontal category filter chips** (`All`, `Active`, plus each present category), a **live match counter** (`Showing X of Y` with `aria-live="polite"`), and a one-tap **Clear filters** empty-state action when no patch matches.
- See explicit **`LIVE` vs `RELOAD` pills** next to each patch title so it is immediately clear which switches apply instantaneously (e.g. `AMOLED dark theme`, `Code syntax theme`, `Custom font`, `Clean top bar`, `Reduce motion`, `Custom text size`, `Pinch-to-zoom`) and which hooks require reloading cached screens (`Unlimited energy`, `Focus navigation`, `Mute Code Duel music`, `Fast startup`, `Default start tab`, etc.).
- Toggle each installed JS patch individually (with comfortable `h-10` pill selectors for nested sub-options) without rebuilding or reinstalling the APK:
  - **Learning:** Unlimited energy (`unlimitedEnergy`), Unlock curriculum map (`unlockCurriculum`), Remember lesson position (`rememberLessonPosition`), Copy code button (`copyCodeButton`), Quiz study helper (`quizStudyHelper`), Skip completion screens (`skipCompletionScreens`)
  - **Interface:** AMOLED dark theme (`amoledDarkTheme` + 5-preset live `Theme preset` selector), Code syntax theme (`codeTheme` + 5-preset live `Syntax palette` & `12px`–`16px` `Code font size` selectors), Custom font (`customFont` + live UI/code font selectors), Default start tab (`defaultStartTab` + start route selector), Clean top bar (`cleanTopBar` + 3 per-pill live sub-switches for XP, Streak, and Energy), Pinch-to-zoom (`enablePinchZoom` + `3x`/`5x`/`8x`/`10x` max scale sub-option), Custom text size (`customTextSize` + `85%`/`100%`/`115%`/`130%`/`System` sub-option), Reduce motion (`reduceMotion` + `Instant Lynx map snap` sub-option), Instant dialogue (`instantDialogue`), Focus navigation (`focusNavigation` + per-tab sub-switches for Code Clash & Quests, Leaderboard / League, and Certificates), Mute Code Duel music (`muteDuelMusic`), Hide upgrade prompts (`hideUpgradePrompts`), Skip onboarding tours (`skipOnboardingTours` + `Skip League join screen` sub-option), Unlock Lynx Advent calendar (`unlockAdventCalendar`)
  - **Privacy:** Disable push & reminders (`disablePushPrompts`)
  - **System:** Bypass forced updates (`bypassForcedUpdates`), Developer tools (`enableDevTools` + `Phaser map debug overlay` sub-option), Fast startup (`fastStartup`)
- Receive **smart reload feedback**: toggling only `LIVE` settings shows a subtle `"Applied live."` notice, while changing any `RELOAD`-tagged toggle or importing a backup surfaces the `"Changes saved. Tap Apply & reload so cached screens update."` prompt. Closing the modal clears transient status banners and confirmation strips.
- Tap **Reset defaults** using a **two-step confirmation** (the first tap reveals an inline confirmation strip with `Cancel` and `Confirm reset` so an accidental tap never wipes saved overrides), tap **Apply & reload** (`window.location.reload()`) when needed, or use **Export**, **Import** (schema-validated inline JSON editor that rejects unknown keys, prototype properties, wrong types, and out-of-range choice strings), and **Debug info** to back up settings across APK reinstalls and copy diagnostics for bug reports.

## Runtime Store (`AkiraRuntime` v2) & Logout Persistence

All runtime toggle flags are stored in `window.localStorage["w3s-akira-patches"]` as JSON, e.g.:

```json
{
  "__enabled": true,
  "unlimitedEnergy": true,
  "unlockCurriculum": true
}
```

At build time, `jsChunkWorkspacePatch` injects a single cached observable runtime (`globalThis.__w3sAkira`) at the head of the Turbopack bootstrap chunk (`turbopack-*.js`):

- **`__w3sAkira.g(key, default)`** — O(1) in-memory boolean lookup (parses `localStorage` once on cold boot instead of on every React render).
- **`__w3sAkira.v(key, default)`** — O(1) in-memory string lookup for runtime sub-options (e.g. `enablePinchZoom.maxScale`).
- **`__w3sAkira.sub(fn)` / `__w3sAkira.snap()`** — React `useSyncExternalStore`-compliant subscription and referentially stable snapshot used by the Settings modal.
- **`__w3sAkira.s(next)` / `__w3sAkira.r()`** — Updates memory cache, writes JSON to `localStorage`, and notifies subscribers.

`JsChunkWorkspace` also appends `"w3s-akira-patches"` (plus any additional keys registered via `registerPreservedStorageKey`, such as `"w3s-duel-music-muted"`) to both `performLogout` (`LOGOUT_PRESERVE_ARRAY_REGEX`) and sign-in logout cleanup (`SIGNIN_LOGOUT_FILTER_REGEX`) automatically whenever runtime toggles or preserved keys are registered, so user preferences persist across sign-out and account switching even if `Akira patches menu` itself is unchecked at build time.

## How It Works

1. `JsChunkWorkspace` maintains a synchronized process-wide session across Morphe's isolated patcher JVM process (safe across coroutine dispatcher thread hops between `execute {}` and `finalize {}`). Each JS patch registers owner-tagged `ChunkRule`s (`registerRules(ownerPatch, ...)`), `AkiraToggleSpec` (with optional `AkiraSubOptionSpec`s), pre-React bootstrap snippets (`registerBootstrapSnippet`), and preserved storage keys (`registerPreservedStorageKey`) during `execute {}`.
2. In `jsChunkWorkspacePatch.finalize {}` (which Morphe executes last, in reverse execution order), `JsChunkEngine` reads all `assets/public/_next/static/chunks/*.js` files in a **single pass**, prepends `AkiraRuntime.bootstrapScript(startEnabled, snippets)` to `turbopack-*.js`, runs all registered rules with strict hit-count assertions and `Patch '<ownerPatch>'` diagnostics, and invokes the owner-tagged Settings modal post-processor with the exact registered `AkiraToggleSpec` list.
3. The post-processor locates the Profile Settings chunk (`1b17b77b40879706.js` on `1.0.11`, `984f4c4ffdf78e37.js` on `1.0.8`), binds the Settings component to `globalThis.__w3sAkira` via `useSyncExternalStore`, injects the `"Akira patches"` row below **Billing**, and renders the categorized `FullPageModal`.

## Build-Time-Only Patches

Patches that modify Dalvik bytecode or `AndroidManifest.xml` (`Disable tracking and analytics`, `Allow screen rotation`, `Keep screen awake`, `High refresh rate`, `Disable Play Store auto-updates`, `MicroG-RE support`, and the internal `pairipLicenseBypassPatch`) are applied at APK build time and cannot be toggled from WebView `localStorage`.

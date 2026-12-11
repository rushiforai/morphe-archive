# W3Schools Patches Documentation

Technical reference for [`RyuuseiAkira/w3s-patches`](https://github.com/RyuuseiAkira/w3s-patches) (`app.w3s.patches`), built for **W3Schools** (`com.w3schools.app.prod`) on [Morphe Patcher](https://github.com/MorpheApp/morphe-patcher).

## Target & Architecture

W3Schools Android ships as a split APK bundle (`ApkFileType.APKS`) combining:

1. **Capacitor WebView + Next.js static export** — UI, curriculum progression checks, update lockouts, and client energy state live in bundled webpack chunks under `assets/public/_next/static/chunks/*.js`.
2. **Android / Dalvik runtime** — `@capgo/capacitor-social-login` handles Google/Facebook Sign-In, Pairip (`com.pairip.licensecheck.LicenseClient`) validates Play Store licensing at startup, and Meta/RevenueCat SDKs emit background analytics/telemetry.

All compatibility metadata lives in [`Constants.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/shared/Constants.kt):

| Property | Value |
|---|---|
| Package name | `com.w3schools.app.prod` |
| Bundle format | Split APK (`APKS`) |
| Supported version | `1.0.11` (also verified on `1.0.8`) |
| Original cert SHA-256 | `bc4474ff6fc461207f02a711092d7eb0d3f92adfb08775394b4fb615b0263ad4` |
| Original cert SHA-1 | `30e99cb56f09534acd558f3427bbd15e57dc0db1` |

## Patch Matrix

| Patch | Category | Default | Runtime toggle | Availability | Dependencies | Details |
|---|---|---|---|---|---|---|
| **Akira patches menu** | Interface | On (`true`) | In-app Settings UI *(options: `startEnabled`, `menuTitle`)* | Enabled | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [akira-patches-menu.md](akira-patches-menu.md) |
| **Unlimited energy** | Learning | On (`true`) | Settings → Akira patches | Enabled | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [unlimited-energy.md](unlimited-energy.md) |
| **Unlock curriculum map** | Learning | On (`true`) | Settings → Akira patches | Enabled | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [unlock-curriculum-map.md](unlock-curriculum-map.md) |
| **Remember lesson position** | Learning | On (`true`) | Settings → Akira patches | Enabled | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [remember-lesson-position.md](remember-lesson-position.md) |
| **Copy code button** | Learning | On (`true`) | Settings → Akira patches | Enabled | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [copy-code-button.md](copy-code-button.md) |
| **Quiz study helper** | Learning | Off (`false`) | Settings → Akira patches | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [quiz-study-helper.md](quiz-study-helper.md) |
| **Skip completion screens** | Learning | Off (`false`) | Settings → Akira patches | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [skip-completion-screens.md](skip-completion-screens.md) |
| **Bypass forced updates** | System | On (`true`) | Settings → Akira patches | Enabled | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [bypass-forced-updates.md](bypass-forced-updates.md) |
| **Disable tracking and analytics** | Privacy | On (`true`) | Build-time only *(options: `disableMetaSdk`, `disableRevenueCatTelemetry`, `disableGoogleTagManager`)* | Enabled | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [disable-telemetry.md](disable-telemetry.md) |
| **Hide upgrade prompts** | Interface | On (`true`) | Settings → Akira patches | Enabled | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [hide-upgrade-prompts.md](hide-upgrade-prompts.md) |
| **AMOLED dark theme** | Interface | Off (`false`) | Settings → Akira patches *(live, option: `defaultPalette`)* | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [amoled-dark-theme.md](amoled-dark-theme.md) |
| **Code syntax theme** | Interface | Off (`false`) | Settings → Akira patches *(live, options: `defaultPalette`, `defaultFontSize`)* | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [code-theme.md](code-theme.md) |
| **Custom font** | Interface | Off (`false`) | Settings → Akira patches *(live, options: `uiFont`, `codeFont`)* | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [custom-font.md](custom-font.md) |
| **Default start tab** | Interface | Off (`false`) | Settings → Akira patches *(option: `startTab`)* | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [default-start-tab.md](default-start-tab.md) |
| **Clean top bar** | Interface | Off (`false`) | Settings → Akira patches *(live, options: `hideXp`, `hideStreak`, `hideEnergy`)* | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [clean-top-bar.md](clean-top-bar.md) |
| **Enable pinch-to-zoom** | Interface | Off (`false`) | Settings → Akira patches *(live, option: `maxZoomScale`)* | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [enable-pinch-to-zoom.md](enable-pinch-to-zoom.md) |
| **Custom text size** | Interface | Off (`false`) | Settings → Akira patches *(live, option: `textScale`)* | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [custom-text-size.md](custom-text-size.md) |
| **Reduce motion** | Interface | Off (`false`) | Settings → Akira patches *(live, option: `instantMapSnap`)* | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [reduce-motion.md](reduce-motion.md) |
| **Allow screen rotation** | Interface | Off (`false`) | Build-time only *(option: `rotationMode`)* | Disabled by default | `pairipLicenseBypassPatch` | [allow-screen-rotation.md](allow-screen-rotation.md) |
| **Instant dialogue** | Interface | Off (`false`) | Settings → Akira patches | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [instant-dialogue.md](instant-dialogue.md) |
| **Customize navigation bar** | Interface | Off (`false`) | Settings → Akira patches *(options: `hideClashAndQuests`, `hideLeaderboard`, `hideCertificates`)* | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [customize-navigation-bar.md](customize-navigation-bar.md) |
| **Mute Code Duel music** | Interface | Off (`false`) | Settings → Akira patches | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [mute-duel-music.md](mute-duel-music.md) |
| **Skip onboarding tours** | Interface | Off (`false`) | Settings → Akira patches *(option: `skipLeagueWelcome`)* | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [skip-onboarding-tours.md](skip-onboarding-tours.md) |
| **Unlock Lynx Advent calendar** | Interface | Off (`false`) | Settings → Akira patches *(1.0.11+)* | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [unlock-advent-calendar.md](unlock-advent-calendar.md) |
| **Enable developer tools** | System | Off (`false`) | Settings → Akira patches *(screens, option: `mapDebugOverlay`)* | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [enable-developer-tools.md](enable-developer-tools.md) |
| **Fast startup** | System | Off (`false`) | Settings → Akira patches | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [fast-startup.md](fast-startup.md) |
| **Keep screen awake** | System | Off (`false`) | Build-time only | Disabled by default | `pairipLicenseBypassPatch` | [keep-screen-awake.md](keep-screen-awake.md) |
| **High refresh rate** | System | Off (`false`) | Build-time only *(option: `refreshMode`)* | Disabled by default | `pairipLicenseBypassPatch` | [high-refresh-rate.md](high-refresh-rate.md) |
| **Disable Play Store auto-updates** | System | Off (`false`) | Build-time only | Disabled by default | `pairipLicenseBypassPatch` | [disable-play-store-updates.md](disable-play-store-updates.md) |
| **Disable push notification prompts** | Privacy | Off (`false`) | Settings → Akira patches | Disabled by default | `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch` | [disable-push-prompts.md](disable-push-prompts.md) |
| **MicroG-RE support** | Integrations | Off (`false`) | Build-time only *(option: `gmsCoreVendorGroupId`)* | `DISABLED` (Standard / Shizuku), `UNAVAILABLE` (Mount) | `pairipLicenseBypassPatch` | [microg-re-support.md](microg-re-support.md) |
| *Pairip license bypass* (internal) | — | Automatic | Build-time only | Shared dependency | — | [pairip-and-limitations.md](pairip-and-limitations.md) |
| *JS chunk workspace* (internal) | — | Automatic | Single-pass JS chunk engine & `AkiraRuntime` v2 bootstrap | Shared dependency | — | [akira-patches-menu.md](akira-patches-menu.md) |

## Guides

- **[Akira patches menu](akira-patches-menu.md)** — Native-styled **Profile → Settings → Akira patches** modal with master and per-patch switches, search & category chips, active count badge, `LIVE`/`RELOAD` pills, and two-step Reset defaults confirmation.
- **[Unlimited energy](unlimited-energy.md)** — `user-energy` JS stubs plus unlimited infinity UI across `/energy`, top bar, curriculum header, and profile.
- **[Unlock curriculum map](unlock-curriculum-map.md)** — `resolveCurriculumAvailability` unlock for lessons, chapter exercises, checkpoints, and milestones, plus removal of `/course-overview` unlock upsells.
- **[Remember lesson position](remember-lesson-position.md)** — Unlocks `LAST_VISITED_LESSON_PREFIX` save & `snapLynxToLesson` auto-resume on the curriculum map for free accounts.
- **[Copy code button](copy-code-button.md)** — One-tap `COPY` / `COPIED` button in lesson and quiz code block headers.
- **[Quiz study helper](quiz-study-helper.md)** — Pre-submit **Fill answer** + **Learn why** controls and post-submit **Show answer** across all 5 quiz question types (`default = false`).
- **[Skip completion screens](skip-completion-screens.md)** — Auto-collects XP on `/curriculum/completed` and skips both haptic count-up loops (`default = false`).
- **[Bypass forced updates](bypass-forced-updates.md)** — Neutralizes remote `minimumClientBuild` blocking in `W3SAppUpdateProvider` and Play in-app review prompts.
- **[Disable tracking and analytics](disable-telemetry.md)** — Disables Meta AppEvents, AdServices attribution, AAID/InstallReferrer collection, RevenueCat diagnostic/event uploads, and WebView Google Tag Manager.
- **[Hide upgrade prompts](hide-upgrade-prompts.md)** — Removes free-user upsell banners on `/streak`, `/duel`, `/daily-quests`, and the Settings Billing row.
- **[AMOLED dark theme](amoled-dark-theme.md)** — 5 live dark palettes (`AMOLED Black`, `Midnight Navy`, `Nord`, `Catppuccin Mocha`, `Gruvbox Dark`) + instant live Capacitor `StatusBar` sync (`default = false`).
- **[Code syntax theme](code-theme.md)** — 5 live developer syntax palettes (`Dracula`, `Tokyo Night`, `One Dark`, `Monokai`, `GitHub Dark`) + `12px`–`16px` code font-size selector (`default = false`).
- **[Custom font](custom-font.md)** — Live UI and code font overrides replacing `OverPixel` and/or `JetBrains Mono` via CSS custom properties (`default = false`).
- **[Default start tab](default-start-tab.md)** — Chooses which tab authenticated cold launches open on (`/home`, `/duel`, `/daily-quests`, `/league`, `/profile`, or `/advent`) (`default = false`).
- **[Clean top bar](clean-top-bar.md)** — Independently hides the XP, Streak, and/or Energy top-bar pills while composing cleanly with `Unlimited energy` (`default = false`).
- **[Enable pinch-to-zoom](enable-pinch-to-zoom.md)** — Capacitor WebView `zoomEnabled` + dynamic `<meta name="viewport">` unlock (`default = false`).
- **[Custom text size](custom-text-size.md)** — Native Android `@capacitor/text-zoom` scaling (`85%`–`130%` / `System`) with live pill switcher (`default = false`).
- **[Reduce motion](reduce-motion.md)** — CSS `0.001ms` animation/transition override, `matchMedia` reduced-motion proxy, and instant Phaser Lynx map snapping (`default = false`).
- **[Allow screen rotation](allow-screen-rotation.md)** — Removes `MainActivity` portrait orientation lock in `AndroidManifest.xml` (`default = false`).
- **[Instant dialogue](instant-dialogue.md)** — Skips character-by-character typing delay in Lynx and lesson speech bubbles (`default = false`).
- **[Customize navigation bar](customize-navigation-bar.md)** — Hides selected competitive/promotional tabs across `AppTabBar` and `SideNav` (`default = false`).
- **[Mute Code Duel music](mute-duel-music.md)** — Defaults Code Duel background music to muted while preserving explicit in-game toggles across sign-out (`default = false`).
- **[Skip onboarding tours](skip-onboarding-tours.md)** — Suppresses Home/Advent spotlight tours, map chest popups, Code Duel intro modal, and post-lesson `/curriculum/league-welcome` redirects (`default = false`).
- **[Unlock Lynx Advent calendar](unlock-advent-calendar.md)** — Unlocks the 24-door `/advent` tab year-round, unfreezes missed past doors, unlocks future doors, and enables `w3s-advent-dev-date` on `1.0.11+` (`default = false`).
- **[Enable developer tools](enable-developer-tools.md)** — Exposes built-in `/billing-debug` and `/devconsole` tools in Settings, adds an opt-in Phaser map debug overlay, and enables Android WebView remote debugging (`chrome://inspect`).
- **[Fast startup](fast-startup.md)** — Boots immediately from cached `w3s-mobile-app-config` and refreshes in the background (`default = false`).
- **[Keep screen awake](keep-screen-awake.md)** — Adds `FLAG_KEEP_SCREEN_ON` in `BridgeActivity.onResume` so lessons don't dim the display (`default = false`).
- **[High refresh rate](high-refresh-rate.md)** — Selects the highest matching physical-resolution `Display.Mode` (up to `max`, `120` Hz, or `90` Hz) on `BridgeActivity.onResume` (`default = false`).
- **[Disable Play Store auto-updates](disable-play-store-updates.md)** — Sets manifest `android:versionCode` to `2147483647` (`Int.MAX_VALUE`) and spoofs `PackageInfo` reads back to the genuine version code so Play Store stops offering overwrites (`default = false`).
- **[Disable push notification prompts](disable-push-prompts.md)** — Suppresses startup push notification prompts, token uploads, and local reminder nags (`default = false`).
- **[MicroG-RE support](microg-re-support.md)** — Dalvik bytecode stubs, string/authority rewrites, Android 14+ Credential Manager routing, and manifest spoofing for `app.revanced.android.gms`.
- **[Pairip bypass & client/server boundaries](pairip-and-limitations.md)** — Internal Pairip startup license bypass and which W3Schools features remain server-enforced.

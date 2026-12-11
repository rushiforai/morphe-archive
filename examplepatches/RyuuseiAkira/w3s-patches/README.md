# ⚠️ THIS REPOSITORY IS ARCHIVED & HANDED OVER ⚠️

> [!CAUTION]
> # 📦 PROJECT MOVED TO [`toidicakhia/morphe-app-patches`](https://github.com/toidicakhia/morphe-app-patches)
>
> ### **This repository is archived and will no longer receive updates here.**
>
> **All W3Schools patches from this project are being merged into [`toidicakhia/morphe-app-patches`](https://github.com/toidicakhia/morphe-app-patches), which is now taking over maintenance and future releases.**
>
> ### 👉 Switch your Morphe patch source to:
> ```
> https://github.com/toidicakhia/morphe-app-patches
> ```
> ### 🔗 New home & updates: **https://github.com/toidicakhia/morphe-app-patches**

---

# 🧩 W3Schools Patches

Morphe patches for **W3Schools** (`com.w3schools.app.prod`).

## ➕ Add to Morphe

**One tap** (open on the phone that runs Morphe Manager):
[**Add to Morphe**](https://morphe.software/add-source?github=RyuuseiAkira/w3s-patches)

**Manually:** Morphe Manager → patch sources **+** → **Remote** → paste
`https://github.com/RyuuseiAkira/w3s-patches`
Enable **Use pre-releases** on the source if you want `dev` builds ahead of `main`.

Uninstall the Play Store version of W3Schools first. The patched build is signed with a different key.
For Google Sign-In, install [**MicroG-RE**](https://github.com/MorpheApp/MicroG-RE/releases)
(`app.revanced.android.gms`, or configure `gmsCoreVendorGroupId` for `com.mgoogle` / `org.microg`) and add your Google account there before signing in.

> GPLv3 · Not affiliated with W3Schools. Targets the W3Schools versions in the patch list below.
> *Akira patches menu* adds an in-app **Settings → Akira patches** screen (categorized, backed by a cached `AkiraRuntime` v2 store that persists across sign-out) to toggle installed runtime patches on/off without reinstalling (APK-level patches like *Disable tracking and analytics* and *MicroG-RE support* are build-time only).
> **Off by default:** *AMOLED dark theme*, *Enable pinch-to-zoom*, *Custom text size*, *Reduce motion*, *Allow screen rotation*, *Instant dialogue*, *Customize navigation bar*, *Mute Code Duel music*, *Quiz study helper*, *Skip completion screens*, *Skip onboarding tours*, *Unlock Lynx Advent calendar* (`1.0.11+`), *Enable developer tools* (`/billing-debug`, `/devconsole`, `chrome://inspect`), *Fast startup*, *Keep screen awake*, *Disable push notification prompts* (including local reminder nags), and *MicroG-RE support*.
> Chapter lessons, exercises, and copyable code blocks are enabled via *Unlock curriculum map*, *Unlimited energy*, and *Copy code button*, and all patches include an internal Pairip license check bypass so sideloaded builds start cleanly.
> Server-enforced features (Code Duel daily cap, Full Access, certification exams, unclaimed avatar asset claims, backend League XP boost, and the static Daily Quests placeholder UI) remain controlled by W3Schools' servers.

## 🩹 Patches

<!-- PATCHES_START EXPANDED -->
> **[v1.4.0](https://github.com/RyuuseiAkira/w3s-patches/releases/tag/v1.4.0)**&nbsp;&nbsp;•&nbsp;&nbsp;31 patches total
<details open>
<summary>📦 W3Schools&nbsp;&nbsp;•&nbsp;&nbsp;31 patches</summary>
<br>

**🎯 Supported versions:**

| 1.0.11 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description |
|----------|----------------|
| **AMOLED dark theme** | Replaces dark-mode charcoal surfaces with true #000000 AMOLED black or curated dark palettes (Midnight Navy, Nord, Catppuccin Mocha, Gruvbox Dark) and live-syncs the native status bar color with zero reload.<br><sub>Options: Default dark palette</sub> |
| **Akira patches menu** | Adds an "Akira patches" menu in Profile -&gt; Settings, matching the app UI, to turn installed runtime patches and sub-options on/off grouped by category, plus Export/Import backup and Debug info.<br><sub>Options: Start with patches enabled, Menu title</sub> |
| **Allow screen rotation** | Removes the portrait orientation lock on MainActivity in AndroidManifest.xml so W3Schools can rotate to landscape and display its responsive side navigation. Applied at APK build time (not runtime-toggleable).<br><sub>Options: Rotation mode</sub> |
| **Bypass forced updates** | Prevents remote minimumClientBuild version lockouts and disables Play in-app review prompts on sideloaded builds. Can be toggled on/off in Settings -&gt; Akira patches. |
| **Clean top bar** | Hides selected stat pills (XP, Streak, and/or Energy) from the top bar and tablet sidebar while keeping remaining pills clickable. Initial defaults can be toggled live in Settings -&gt; Akira patches.<br><sub>Options: Hide XP, Hide Streak, Hide Energy</sub> |
| **Code syntax theme** | Overrides lesson, quiz, exam, and duel code-block highlight.js token colors with 5 developer syntax palettes (Dracula, Tokyo Night, One Dark, Monokai, GitHub Dark) and a live 12px-16px code font-size selector in Settings -&gt; Akira patches.<br><sub>Options: Default syntax palette, Default code font size</sub> |
| **Copy code button** | Adds a one-tap Copy button to lesson and quiz code blocks so snippets copy cleanly on mobile. Can be toggled on/off in Settings -&gt; Akira patches. |
| **Custom font** | Overrides W3Schools' --font-pixel and --font-mono CSS variables so headings, buttons, and code blocks can use Clean Sans, JetBrains Mono, System Monospace, or stock OverPixel. Can be switched live in Settings -&gt; Akira patches.<br><sub>Options: UI &amp; heading font, Code &amp; body font</sub> |
| **Custom text size** | Enables Android's native Capacitor TextZoom plugin (85%, 100%, 115%, 130%, or System font size) with live switching in Settings -&gt; Akira patches. Note: fixed-height pixel buttons may clip at 130%.<br><sub>Options: Text scale</sub> |
| **Customize navigation bar** | Hides selected competitive and promotional navigation items (Code Clash, Weekly Quests, Leaderboard / League, and Certificates) across the bottom tab bar and tablet side navigation. Initial choices can be toggled live in Settings -&gt; Akira patches.<br><sub>Options: Hide Code Clash &amp; Quests, Hide Leaderboard / League, Hide Certificates (tablet/landscape)</sub> |
| **Default start tab** | Redirects authenticated cold app launches to a chosen start tab (Home, Code Duel, Daily Quests, League, Profile, or Advent) instead of always landing on Home. Unauthenticated welcome/login flow is untouched. Can be changed in Settings -&gt; Akira patches.<br><sub>Options: Start tab</sub> |
| **Disable Play Store auto-updates** | Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched W3Schools, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable). |
| **Disable push notification prompts** | Prevents startup push notification permission prompts, device-token registration, and local streak/energy reminder nags on sideloaded builds. Trade-off: push and local reminders will not be received. Can be toggled on/off in Settings -&gt; Akira patches. |
| **Disable tracking and analytics** | Disables Meta AppEvents, AdServices attribution, AAID/InstallReferrer harvesting, RevenueCat diagnostic telemetry, and WebView Google Tag Manager while preserving login and billing. Applied at APK build time (not runtime-toggleable).<br><sub>Options: Disable Meta AppEvents &amp; AdServices, Disable RevenueCat diagnostics &amp; events, Disable Google Tag Manager</sub> |
| **Enable developer tools** | Unlocks the hidden Billing Debug and Developer Console screens in Settings, adds an opt-in Phaser map debug overlay, and enables Android WebView remote debugging (chrome://inspect) without switching away from production APIs. Settings screens can be toggled on/off in Settings -&gt; Akira patches.<br><sub>Options: Phaser map debug overlay</sub> |
| **Enable pinch-to-zoom** | Enables native WebView zoom support in Capacitor and unlocks the HTML viewport meta tag so lessons, code blocks, and quizzes support two-finger pinch-to-zoom. Can be toggled and scaled live in Settings -&gt; Akira patches.<br><sub>Options: Max zoom scale</sub> |
| **Fast startup** | Boots immediately from cached app config and refreshes in the background instead of blocking cold startup on network. Trade-off: remote config changes apply on the next launch. Can be toggled on/off in Settings -&gt; Akira patches. |
| **Hide upgrade prompts** | Hides the Explore plans upsell card on Streak, Go unlimited in Code Duel, Unlock quests in Daily Quests, and the Billing row in Settings. Can be toggled on/off in Settings -&gt; Akira patches. |
| **High refresh rate** | Requests the highest supported Display.Mode matching the current resolution in BridgeActivity.onResume so W3Schools runs at 90Hz/120Hz+ instead of OEM 60Hz throttling. Applied at APK build time (not runtime-toggleable).<br><sub>Options: Refresh rate mode</sub> |
| **Instant dialogue** | Renders Lynx speech bubbles and lesson intros immediately instead of revealing text character-by-character. Can be toggled on/off in Settings -&gt; Akira patches. |
| **Keep screen awake** | Adds WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON in BridgeActivity.onResume so the screen stays awake while reading lessons and code examples. Applied at APK build time (not runtime-toggleable). |
| **MicroG-RE support** | Redirects Google Play Services and Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds. Applied at APK build time (not runtime-toggleable).<br><sub>Options: GmsCore vendor group ID</sub> |
| **Mute Code Duel music** | Defaults Code Duel background music to muted when no explicit preference has been saved, while still respecting the in-game audio toggle and preserving your choice across sign-out. Can be toggled on/off in Settings -&gt; Akira patches. |
| **Quiz study helper** | Adds Fill answer and Learn why controls before submitting and unlocks Show answer across all quiz question types when you get stuck. Can be toggled on/off in Settings -&gt; Akira patches. |
| **Reduce motion** | Eliminates CSS transitions and UI animations (while keeping loading spinners), reports prefers-reduced-motion: reduce, and optionally snaps Lynx instantly on the Phaser map instead of slow-walking. Can be toggled live in Settings -&gt; Akira patches.<br><sub>Options: Instant Lynx map snap</sub> |
| **Remember lesson position** | Unlocks W3Schools' built-in last-visited lesson memory for free accounts so Lynx snaps back to where you left off on the map instead of resetting to Lesson 1. Can be toggled on/off in Settings -&gt; Akira patches. |
| **Skip completion screens** | Automatically invokes Collect XP on the lesson completion screen and skips both haptic count-up animations so XP, lesson unlocks, and map auto-walk apply immediately. Can be toggled on/off in Settings -&gt; Akira patches. |
| **Skip onboarding tours** | Suppresses spotlight tours on Home and Advent, map chest intro popups, the Code Duel battle intro modal, and the post-lesson League join interstitial. Can be toggled on/off in Settings -&gt; Akira patches.<br><sub>Options: Skip League join screen</sub> |
| **Unlimited energy** | Bypasses client-side energy consumption, reports full charges, and shows the unlimited energy UI. Can be toggled on/off in Settings -&gt; Akira patches. |
| **Unlock Lynx Advent calendar** | Unlocks the 24-door Lynx Advent Calendar tab year-round, unfreezes missed past doors, unlocks future doors so all 24 activities are playable, and enables w3s-advent-dev-date outside dev builds. Can be toggled on/off in Settings -&gt; Akira patches. |
| **Unlock curriculum map** | Unlocks sequential lessons, checkpoints, and milestones on the curriculum map and removes overview unlock upsell banners. Can be toggled on/off in Settings -&gt; Akira patches. |

</details>
<!-- PATCHES_END -->

## 📚 Documentation

Technical notes, bytecode hooks, regex targets, and client/server scope live in [`docs/`](docs/README.md):

- [Akira patches menu](docs/akira-patches-menu.md)
- [Unlimited energy](docs/unlimited-energy.md)
- [Unlock curriculum map](docs/unlock-curriculum-map.md)
- [Remember lesson position](docs/remember-lesson-position.md)
- [Copy code button](docs/copy-code-button.md)
- [Quiz study helper](docs/quiz-study-helper.md)
- [Skip completion screens](docs/skip-completion-screens.md)
- [Bypass forced updates](docs/bypass-forced-updates.md)
- [Disable tracking and analytics](docs/disable-telemetry.md)
- [Hide upgrade prompts](docs/hide-upgrade-prompts.md)
- [AMOLED dark theme](docs/amoled-dark-theme.md)
- [Enable pinch-to-zoom](docs/enable-pinch-to-zoom.md)
- [Custom text size](docs/custom-text-size.md)
- [Reduce motion](docs/reduce-motion.md)
- [Allow screen rotation](docs/allow-screen-rotation.md)
- [Instant dialogue](docs/instant-dialogue.md)
- [Customize navigation bar](docs/customize-navigation-bar.md)
- [Mute Code Duel music](docs/mute-duel-music.md)
- [Skip onboarding tours](docs/skip-onboarding-tours.md)
- [Unlock Lynx Advent calendar](docs/unlock-advent-calendar.md)
- [Enable developer tools](docs/enable-developer-tools.md)
- [Fast startup](docs/fast-startup.md)
- [Keep screen awake](docs/keep-screen-awake.md)
- [Disable push notification prompts](docs/disable-push-prompts.md)
- [MicroG-RE support](docs/microg-re-support.md)
- [Pairip bypass & client/server boundaries](docs/pairip-and-limitations.md)

## 🛠️ Building locally

- `python scripts/verify_apk.py <base.apk|bundle.apks>` → verify all JS regexes, Node `vm.Script` syntax, `__w3sAkira` v2 runtime semantics, 25 DEX fingerprints, and release tags locally
- `./gradlew :patches:check :patches:buildAndroid` → runs JUnit 5 tests, D8 + AnimalSniffer (Android API 26), and builds `patches/build/libs/patches-*.mpp`
- Patch that file with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) like any other bundle.

## 📜 License

[GNU General Public License v3.0](LICENSE).

## 🙏 Credits

- Built with [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template) and [MorpheApp/morphe-patcher](https://github.com/MorpheApp/morphe-patcher) (GPLv3).
- **MicroG-RE support**: adapted from [MorpheApp/morphe-patches](https://github.com/MorpheApp/morphe-patches) GmsCore support (GPLv3) for [MorpheApp/MicroG-RE](https://github.com/MorpheApp/MicroG-RE).

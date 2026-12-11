# Patches

> Generated from `patches-list.json` — **v1.4.0** (`main`) · **31 patches** · back to [README](README.md)

---

## W3Schools (com.w3schools.app.prod)

**Supported versions:**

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

---

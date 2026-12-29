# Morphe settings entry points

Inventory of every app with a Morphe settings entry point in this bundle and where the
floating "M" FAB is allowed to appear. The shared `MorpheMenuController` rule is simple:

- a host main/home/root activity never gets a FAB;
- a native host settings activity (class name contains `Settings` or `Preferences`) may get
  the FAB;
- a route-gated settings surface (for example Sider's Profile/settings tab) may get the FAB
  only while that route is visible;
- native in-app settings rows and the launcher long-press `Morphe settings` shortcut stay in
  place for every host that already has them.

Leaving a settings surface removes the FAB view from the tree; no hidden placeholder is left
behind, and the shared controller no longer runs a periodic view-tree scan.

| Host | Entry point(s) | Main/home surface | Settings surface | FAB on main before | FAB on main after |
|---|---|---|---|---|---|
| Apneo | Launcher long-press shortcut | `com.vmi.apneo.android.MainActivity` (Capacitor WebView) | None native (web UI) | Yes (always-visible fallback allowlist) | No — shortcut only |
| Stamina | Launcher long-press shortcut | `com.shuowang.stamina.MainActivity` (React Native/Expo) | None native (JS UI) | Yes (always-visible fallback allowlist) | No — shortcut only |
| Sona | Not patched in this bundle/worktree | — | — | — | Not applicable |
| Jooble | Launcher long-press shortcut | `jooble.org.MainActivity` (Flutter) | None native (Flutter routes) | Yes (Flutter always-visible rule) | No — shortcut only |
| We Love Deals | Launcher long-press shortcut | `com.thina.welovedeals.MainActivity` (Flutter; Settings tab label also matched old text scan) | None native (Flutter routes) | Yes (Flutter rule + `Settings` marker) | No — shortcut only |
| Glassdoor | Launcher long-press shortcut | `com.glassdoor.app.presentation.ui.MainActivity` | None native (in-app route) | Risk from old marker/custom-drawn fallback | No — shortcut only |
| Hutch | Launcher long-press shortcut | `com.omobio.etisalatone.MainActivity` (React Native) | None native (in-app route) | Risk from old marker scan | No — shortcut only |
| Material Capsule | Launcher long-press shortcut | `MainAppActivity` alias (single Compose activity) | In-app Compose route (not a native settings Activity) | Yes (old custom-drawn fallback) | No — shortcut only |
| Nike Run Club | Launcher long-press shortcut; FAB on native preferences screens | `AppEntryActivity`/`SplashActivity` → `MemberHomeActivity` (Compose) | `PreferencesActivity`, `RunPreferencesActivity`, `AudioFeedbackPreferencesActivity`, `RunCountdownPreferencesActivity`, other native settings activities | Yes (old custom-drawn fallback on Compose home) | No — FAB only on native Preferences/Settings activities |
| Bing / Copilot | Launcher long-press shortcut; FAB on native settings activities where reachable | `SapphireMainActivity` / `MainSapphireActivity` (Compose) | Host-native settings activities such as `MarketSettingsActivity`, `DebugSettingsActivity`; main settings hub is in-app | Risk from old marker/custom-drawn fallback | No — shortcut only on main; native settings activities only |
| Pluralsight | Launcher long-press shortcut; FAB on native settings activities when present | Host main activity (not a settings class) | Native settings Activity if the host declares one | Risk from old marker/custom-drawn fallback | No — shortcut only on main |
| Grok Build | Launcher long-press shortcut; FAB on native settings activities when present | Host main activity | Native settings Activity if the host declares one | Risk from old marker/custom-drawn fallback | No — shortcut only on main |
| Shima+ Dynamic Island | Launcher long-press shortcut | `com.piyush.island.MainActivity` | In-app Settings screen (not a native settings Activity) | Old marker scan showed FAB on Settings screen | No FAB on main or in-app Settings; shortcut only |
| Skillshare | Launcher long-press shortcut; FAB on native settings Activity | Splash → `...client.main.view.MainActivity` | `...settings.settings.SettingsActivity` (native) | Risk from old marker/custom-drawn fallback | No — FAB only on `SettingsActivity` |
| Ninja VPN | Native `Morphe settings` row at top of `SheetSettings`; launcher long-press shortcut | `app.ninjavpn.android.app.Dashboard` | Native settings bottom sheet inside `Dashboard` | Old provider installed the shared controller; Dashboard/gear text could trigger FAB | No — provider publishes shortcut only; row remains |
| Strava | Native `Morphe Settings` row at top of `SettingsFragment` (wrapped view) | Launcher `SplashActivity` → main navigation | `com.strava.settings.view.SettingsActivity` + `SettingsFragment` | No | No — native row only |
| Pdb | Native `Morphe settings` row at top of Settings screen; launcher long-press shortcut | `pdb.app.HomeActivity` (login → home) | Pdb settings fragment (`FragmentAppSettingBinding` literal; obfuscated class) | No | No — native row + shortcut only |
| MyDialog | In-app FAB on settings page; launcher long-press shortcut | `net.omobio.dialogsc.MainActivity` (React Native) | RN settings page (`Username` card / `Device ID` footer markers) | Old marker list included generic `Settings`, matching main/menu screens | No — FAB only when settings-page-only marker is visible |
| Runna | In-app FAB on Profile page (page-scoped); launcher long-press shortcut | `com.runbuddyapp.MainActivity` (React Native) | Profile route (`EDIT PROFILE` marker) | No (marker only present on Profile page) | No — profile-page FAB preserved |
| DeepSeek | In-app FAB only while DeepSeek settings page is composed; launcher shortcut | `com.deepseek.chat.MainActivity` (Compose single activity) | Compose settings page | No (page-scoped hooks) | No — settings-page FAB preserved |
| Kimi | In-app FAB only on settings hub (row indices 0..9); launcher shortcut | `com.moonshot.kimichat.MainActivity` (Compose single activity) | Compose settings hub | Risk: init provider also installed shared controller | No — removed from shared controller map; hub-only FAB preserved |
| MiniMax | In-app FAB on `SettingActivity`; launcher shortcut | `MainSplashActivity` → `HomeActivity` | `com.xproducer.yingshi.business.setting.impl.ui.SettingActivity` | Risk: init provider also installed shared controller | No — removed from shared controller map; `SettingActivity` FAB preserved |
| Grok | Launcher long-press shortcut (no route hook) | `ai.x.grok` single MainActivity (Compose) | In-app settings route | Yes (old custom-drawn fallback) | No — shortcut only |
| Sider | Route-gated FAB on Profile/settings tab (routes `a8d` / `h5d`); launcher shortcut | `ai.sider.MainActivity` Home tab (Compose) | Profile/settings tab route | Route-gated, but old polling plus text fallback | No — explicit route callback attaches/removes immediately |
| Liner | Launcher long-press shortcut | `com.getliner.liner` single MainActivity (React Native) | In-app settings route (not a native settings Activity) | Risk from old marker scan | No — shortcut only |
| Pixel Studio | Launcher long-press shortcut | `...merlin.tiktok.app.MainActivity` (Compose) | In-app settings route | Yes (old custom-drawn fallback) | No — shortcut only |
| Microsoft Copilot | Launcher long-press shortcut; FAB on native host settings activities where reached | `com.microsoft.office.officehubrow` main React Native activity | Host `FluidDeveloperSettingsActivity` when enabled; Morphe `CopilotSettingsActivity` itself has no FAB | Risk from old marker/custom-drawn fallback | No — shortcut only on main |
| VPN by Google | Launcher alias `SettingsLauncher` → `MainSettingsComposeActivity`; launcher shortcut; FAB on that native settings screen | `MainSettingsComposeActivity` is the app's only launcher/settings screen | `MainSettingsComposeActivity` (native settings Activity) | Yes (native settings rule) | Yes — FAB remains on the settings surface only |

## Notes

- `MorpheMenuController` never adds a FAB to `app.template.extension.*` activities (the
  Morphe settings screens themselves).
- Route state is opt-in: only hooks such as `SiderHooks.onTab` call
  `MorpheMenuController.setSettingsRouteVisible(...)`. Passing `false` detaches the FAB view
  immediately.
- Hosts with their own page-scoped entry machinery (Pdb, Strava, MyDialog, Runna, DeepSeek,
  Kimi, MiniMax) keep those hooks; their entries are only shown on the settings/profile
  surface named above.

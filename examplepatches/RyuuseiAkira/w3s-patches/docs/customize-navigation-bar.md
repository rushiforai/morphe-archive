# Customize navigation bar

- **Patch name:** `Customize navigation bar`
- **Category:** `Interface`
- **Default:** `false` (off by default)
- **Options (seed initial defaults — also toggleable live in Settings → Akira patches):**
  - `hideClashAndQuests` (`Boolean`, default `true`) — Initial default for hiding **Code Clash** and **Weekly Quests** (`focusNav.clash`).
  - `hideLeaderboard` (`Boolean`, default `true`) — Initial default for hiding **Leaderboard / League** (`focusNav.league`), dynamically preserving **Weekly Quests** on the bottom tab bar whenever `focusNav.clash` is off.
  - `hideCertificates` (`Boolean`, default `true`) — Initial default for hiding the external **Certificates** link in the tablet/landscape side navigation (`focusNav.certs`).
- **Runtime toggle:** Settings → Akira patches (`focusNavigation` + 3 live sub-switches)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`CustomizeNavigationBarPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/ui/CustomizeNavigationBarPatch.kt)

## What It Does

Declutters W3Schools into a distraction-free learning layout (keeping **Home / Learning path** and **Profile**, plus **Advent** if active) by hiding selected competitive and promotional navigation items across both the mobile bottom tab bar (`AppTabBar`) and the tablet/landscape rail (`SideNav`).

## How It Works

1. **Mobile bottom tab bar (`CustomizeNavigationBar.bottomTabBar`):**
   - Targets `AppTabBar` in `5fd20c524085bd6d.js` (`1.0.11`) / `0fcff5840ab5df0b.js` (`1.0.8`), handling both 4-tab (`1.0.8`) and 5-tab Advent (`1.0.11`) layouts.
   - Conditionally suppresses the **Code Clash / Weekly quests** slot and **Leaderboard** slot based on `focusNavigation` and the selected build options. When `hideLeaderboard = true` and `hideClashAndQuests = false`, replaces the **Leaderboard** tab with **Weekly quests** whenever **Code Clash** occupies slot 2 so Weekly Quests remain reachable.
2. **Tablet / landscape side rail (`CustomizeNavigationBar.sideNav`):**
   - Targets `SideNav` in `d3d59dff26455314.js` (`1.0.11`) / `0fcff5840ab5df0b.js` (`1.0.8`), gating **Code Clash**, **League**, **Weekly Quests**, and **Certificates** (`getPathfinderExamsUrl()`) behind `focusNavigation`.

# Engineering Checkpoint — Floating X0R Pill Default OFF & Exclusive Native Settings Entry (2026-12-13)

## Summary
Enacted a permanent repository-wide UX invariant in `AGENTS.md` and implemented it across all 8 applications (`Zalo`, `Locket`, `Netflix`, `Google Photos`, `Google Maps`, `Spotify`, `Messenger`, `Instagram`):

1. **Permanent Rule (`AGENTS.md`):**
   - Every floating `X0R` quick-access pill defaults strictly to **`false` (OFF)** on fresh install, with a live opt-in switch inside each app's Aurora X0R Settings Hub.
   - Every app embeds a compact, exclusive **Native In-App Settings Entry** inside its own Settings screen (Zalo-style), backed by a dynamic launcher shortcut (`ShortcutManager`).

2. **Shared Exclusive UI Component (`shared-ui/src/main/java/app/zaxor/aurora/AuroraExclusiveSettingsEntry.java`):**
   - Compact ~58dp 1-row luxury capsule with app-accented `X0R` squircle emblem, micro-badge (`STUDIO` / `APEX` / `CINEMA`), adaptive Light/Dark/AMOLED WCAG 2.2 AA theme, live active-feature subtitle, live status dot, and spring press micro-interaction.
   - Zero-obfuscation non-overlapping injector (`attachToSettingsActivity`) supporting both `ScrollView`/`LinearLayout` and `RecyclerView`/Compose Settings layouts, plus `ensureLauncherShortcut`.

3. **Per-App Enforcement:**
   - **Zalo:** Gold-standard native row in `SettingV2View`, zero floating pill.
   - **Locket:** Native Compose Settings row + `defaultFloatingHubPillVisible(true) == false` + launcher shortcut.
   - **Netflix:** `PLAYER_AB_LOOP` defaults `false`; upgraded `NetflixRuntime.attachSettingsBanner` to `AuroraExclusiveSettingsEntry.buildCard`.
   - **Google Photos:** Flipped `FLOATING_SETTINGS_PILL` default `true -> false`; replaced floating pill in stock Settings with `AuroraExclusiveSettingsEntry`.
   - **Google Maps:** Flipped `KEY_FLOATING_PILL` default `true -> false`; added `AuroraExclusiveSettingsEntry` + dynamic launcher shortcut (`zaxor-maps://settings`).
   - **Spotify:** Flipped `X0R_SETTINGS_HUB` (`sp_floating_pill`) default `true -> false`; added `AuroraExclusiveSettingsEntry` in Spotify Settings + kept live toggle & launcher shortcut.
   - **Messenger:** Flipped `KEY_QUICK_PILL` default `true -> false`; upgraded `MessengerRuntime.attachSettingsBanner` to `AuroraExclusiveSettingsEntry` in `MessengerMePreferenceActivity`.
   - **Instagram:** Added `KEY_FLOATING_PILL` (`ig_floating_pill`, default `false`) + live toggle in `InstagramSettingsDialog` + `AuroraExclusiveSettingsEntry` + `zaxor-instagram://settings` deep-link & launcher shortcut.

4. **Automated Regression Guard:**
   - Added `patches/src/test/kotlin/app/zaxor/patches/FloatingPillAndSettingsEntryRuleTest.kt`.

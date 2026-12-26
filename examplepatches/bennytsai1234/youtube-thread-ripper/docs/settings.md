# Settings screen

An internal patch (`settings/SettingsResourcePatch.kt`, dependency of every patch) declares a "Thread Ripper" PreferenceScreen in `morphe_addon_prefs.xml`, the file in which official Morphe Patches 2.x lets add-on patch bundles declare preferences (`ADD_ON_PREFERENCES_FILE_PATH` in its shared `SettingsPatch.kt`). It is written in execute; the official settings patch merges it in finalize into `res/xml/morphe_prefs.xml`, `morphe_prefs_icons.xml` and `morphe_prefs_icons_bold.xml` and deletes it. Every execute runs before any finalize, so the order of the bundles does not matter.

- Up to 0.3.2 (Patcher 1.x, official 1.45.0) the patch appended the screen to those files itself in finalize. In Patcher 2.x finalize runs in reverse execution order and the official patch edits the compiled files with `resourceXml`, so an append of ours could come before the official screens are built; the add-on file is the official way in.
- Official 2.x groups the root screen (`morphe_settings_root_screen`) into titled groups: content, playback, integrations, app, miscellaneous. The screen is declared with `key="morphe_settings_group_playback"`, so it is the last entry of the Playback group, after Video, Player, Gestures and Captions (the group has no sort suffix and keeps the order entries are added in). If that key ever disappears, the official merge puts it at the end of the root screen, below About.
- The add-on file does not support icons (the same nodes go into every file variant), so with Morphe's "Show menu icons" the entry has no icon, unlike the official entries. 0.3.2 had a Material "speed" icon there.
- The official fragment skips keys without a Morphe Setting, and Android stores the values in `morphe_prefs` (`tr_*` keys), which `Config` reads via `ActivityThread.currentApplication()`. Titles are literal strings, which the official `PreferenceTranslations` leaves as they are (it only translates `@string` references).
- Texts are Traditional Chinese, hard-coded (the maintainer's own use).
- Precedence: `debug.tr.*` system property, then the settings screen, then the default.

## Checking settings locally

Run `scripts/test-local.sh --tests '*PlaybackReplayTest'`. The test changes an in-memory copy of
`morphe_prefs`, opens a new range and counts concurrent requests. It exercises overrides, invalid
values and the stall recovery switch. It cannot confirm the third-party screen layout or persistence
on a particular ROM.

## Only for explicitly requested device diagnosis

1. YouTube settings → Morphe → Playback group → last entry "Thread Ripper" (no icon) opens, with the four categories (預載緩衝, 多線下載, 卡住後恢復, Cloudflare WARP).
2. Change 每個片段的連線數 to another number, leave and reopen the screen: the new value is shown.
3. The extension logs `Config: ... threads=N ...` whenever the effective config changes (info level, logged even without `debug.tr.log`), and with `debug.tr.log=true` the `Closed` line of each range shows `threads N`.
4. Set it back.

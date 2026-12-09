# Forsigh Waze Settings screen - dev build 0.30.75

Date: 2026-12-06 (overnight)
Channel: dev only - not pushed, not published.

## What shipped in the branch

- New patch row **Forsigh Waze Settings** (default on) that
  - declares `io.github.forsigh.waze.extension.audioapps.settings.ForsighSettingsActivity`
    (exported while this is a dev build),
  - hooks `com.waze.settings.SettingsNavHostFragment.onViewCreated(View, Bundle)` to attach a row to
    the bottom of Waze's settings screen (`SettingsBar.attachFromView`), and removes it when the
    settings view detaches,
  - initialises the settings store from `WazeMobileApplication.onCreate`.
- `ForsighSettings`: prefs (`forsigh_settings.xml`), live gate `noCarAlertCardEnabled()`, pending
  restart set, `store_version` marker proving the init ran.
- `ForsighSettingsActivity`: sections Audio / Alerts / About, switches and links, restart bar that
  only exists while changes are parked, one warning line about Android Auto, `Restart now` via
  `Intent.makeRestartActivityTask` + `System.exit(0)`.
- `No duplicate car alerts` now reads the switch on every `showAlert` call - verified in the patched
  dex: `invoke-static noCarAlertCardEnabled` -> `if-eqz` -> `return-void`.
- The audio picker gained `from_settings`: opened from our screen it returns RESULT_OK instead of
  restarting Waze; opened from its tile it still restarts on Done.
- `CustomAudioAppPatch` no longer merges the extension itself; the settings row owns the merge and
  the audio row depends on it.

## Verified on API 35 emulator (Waze 5.29.0.0, guest login)

- Row present at the bottom of Settings (uiautomator found the text; screenshot kept).
- Tap -> our activity frontmost; sections render; switch toggles; prefs file written.
- Dark mode: readable, bar shows the parked change.
- Picker from our screen: VLC + stock music player listed, toggle -> Done -> back in the panel with
  "1 change will apply when Waze restarts" and "Restart now".
- Restart now: Waze relaunches to the map (new pid), parked count cleared to 0, crash buffer empty.
- Leaving Settings: row disappears; map has no stray bar.
- After a fresh launch with the prefs file removed, `store_version=1` appears - the store really got
  its Context, so the static gate reads real preferences (no reflection fallback).
- 5.28.4.900: the row applies (rc=0, 10 patches) - `SettingsNavHostFragment` exists there too; the
  screen itself was not exercised on 5.28.

## Second live switch (same night)

- **Resume drive prompt** is now a row too. `ResumeDriveNativeManagerBase.handleResumeDriveCallbackResultJNI`
  used to return unconditionally; it now calls `ForsighSettings.resumeDrivePromptHidden()` first, so the
  prompt can be let back in from the panel without re-patching (default stays hidden, as the row always
  was). Gate confirmed in the patched dex on both builds.
- The panel is version-aware: the `No duplicate car alerts` switch only appears on 5.29 (5.28 has no car
  alert card, and that patch is 5.29-only). A line under About says a switch only acts on a patch that was
  enabled in the build.
- 5.28.4.900 re-verified end to end on the emulator: row at the bottom of Settings, panel opens, AUDIO +
  DRIVING + ABOUT, alert switch absent, picker lists four media apps, no crash.

## Rows only exist where they can act

- Each gating patch now declares a manifest `<meta-data android:name="io.github.forsigh.feature.X">`
  (`FeatureFlags.kt`), and the panel reads it through `PackageManager`. That is decided when the APK is
  built, so a switch cannot appear in a build that lacks its patch and cannot linger from an earlier
  install - which a preference marker did.
- Verified side by side on 5.29: build with only the settings row shows AUDIO + ABOUT; build with the
  alert, resume and theme rows shows ALERTS + MAP + DRIVING. No crash either side.
- The theme hook's `prepare()` checks the same flag before touching skins, so the skin rewrite only runs
  in builds that carry the runtime theme.

## Config rows as switches

Twenty-two rows only force a `CONFIG_VALUE_*` key, so they did not need their own hook: the block
`configOverridesPatch` emits into each typed getter now asks `ConfigGate` before returning, and the
native write helpers check the same switch. `ConfigManager.uaRows()` carries the list of rows and the
values they force, so the panel and the gate read the build instead of a copy that can drift.
A switch parks the change and the restart bar applies it.

## Known limits (stated, not hidden)

- Only one switch is wired so far; the panel is built to grow.
- The row is a pinned view, not a list item: it sits above the list's last pixels instead of
  scrolling with it.
- Restart is not blocked while Android Auto is connected - the bar carries a warning line instead.
- `android:exported="true"` is dev-only convenience (adb can open the screen); flip to false before
  anything ships.

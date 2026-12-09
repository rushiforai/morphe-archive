# 0.30.75: what the menu audit found

Date: 2026-12-07 (overnight)
Channel: dev branch `feat/in-app-audio-apps`. Not pushed, not published.

Five defects, all of them in code that had already been called done. The first one is the reason the
panel looked finished and still could not switch anything.

## 1. No config row was ever a switch

`rowsJson()` emits one entry per patch that forces config keys, and it used the recorder's internal
short id - `"dst"`, `"azm"`, `"ka"`. The panel looks rows up by catalogue id - `alert-distances`,
`auto-zoom`, `keep-waze-alive`. Nothing matched, so every one of those 22 rows fell through to the
plain "Built into this APK" line: the gate in the bytecode was real, the switch to reach it did not
exist. `ROW_IDS` now translates one to the other, and `uaRows` carries the catalogue id.

Proven on 5.29 with the Alert distances row: it draws a toggle, `Off restores Waze's own value`, and
unticking it writes `cfg_CONFIG_VALUE_ALERTS_ENFORCEMENT_ALERTS_DISTANCE_*` = false into
`forsigh_settings.xml`.

## 2. Stock could never come back

`MapThemeHook.rewrite()` restores from a "pristine" copy of the skin it made the first time it ran.
On a phone that had ever run a build with the old build-time theme, that copy already carried the theme
palette, so `Stock` re-wrote AMOLED over AMOLED - and the panel said `Stock` while the map stayed black.
The copy is now normalised back to the shipped palette on read (`toStock`), for all four skin files and
every theme colour.

Proven on 5.29: Stock -> night `map_background = rgb(0x272E3A)`, day `rgb(0xFAFCFA)`; pick AMOLED ->
`rgb(0x000000)` and the panel reads `AMOLED`; pick Stock again -> back to `0x272E3A`.

## 3. The restart bar sat on top of the last rows

The bar is a `FrameLayout` pinned to the bottom of the activity, drawn over the scrolling list. With a
pending change, `About` and the version line were underneath it. The scroll view now gains the bar's
height as bottom padding (and `clipToPadding=false`) while the bar is up, so the content scrolls clear.

## 4. White panel, white system icons

Day mode gave a white panel under the default light-on-dark status bar: clock and battery disappeared
into the background. The window now requests `LIGHT_STATUS_BAR` (and `LIGHT_NAVIGATION_BAR` on API 26+)
when the panel is not night, and clears them in night mode.

## 5. The row covered Waze's own last settings item

`SettingsBar` attaches at `Gravity.BOTTOM` over the settings root, so the item behind it - `Version
5.29.0.0` - sat under our row. The settings view now gets 57dp of bottom padding while the row is
attached, restored when the fragment detaches, so `invite a friend`/`Version` scroll clear of it.

## Smaller ones in the same pass

- `ConfigGate.boolOrNull` still carried a debug `Log.i` on the `SHOW_FPS_ENABLED` hot path, with a
  comment saying to drop it before shipping. Dropped.
- The Alerts section was gated on `versionName.startsWith("5.29")` *and* the build flag; a 5.30 build
  would have hidden a row whose patch was present. The build flag is the only truth now.
- A config row's toggle read its state from the first key only; all keys of the row now have to agree.
- Custom switches were invisible to TalkBack. The row carries `title, on/off` as a content description
  and updates it on every toggle; the switch view itself is no longer an accessibility target.
- `feature()` called `getApplicationInfo` twice per row; the `Bundle` is cached.
- The panel recomputes on `onConfigurationChanged`, so Waze's own day/night switch does not leave it
  in the wrong palette until it is reopened.
- Dead `hairline()` removed.

## Checked and found correct

- All 40 rows in `patches-list.json` are marked present by exactly one patch; the 35 catalogue entries
  plus the five dedicated rows cover them with no gaps and no ghosts.
- Greyed rows are not clickable, so nothing can be switched into a patch the APK does not carry.
- `android:exported` is already `false` on the settings activity (the record's "dev-only" note is stale).

## Still open, deliberately

- The settings row is a pinned view, not a list item; padding fixes the overlap, not the pinning.
- Restart is allowed while Android Auto is connected, with a warning line rather than a block.
- Whether Android Auto's own map honours the night skin is untested - that is the head-unit rig job.

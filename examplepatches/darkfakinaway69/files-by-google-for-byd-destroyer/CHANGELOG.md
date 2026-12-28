# Changelog

## 1.1.5

- **MicroG-RE support: now for Morphe MicroG `8.0` or newer.** MicroG 8.0 has a new name (`app.morphe.android.gms`), so
  Files has to be patched again for it. **Before you update Files:** install MicroG 8.0 next to the one you have and open
  it once; it copies your accounts and settings from MicroG 7. Then patch and install Files. It no longer works with
  MicroG 7 or older. Keep MicroG 7 as long as other apps need it. Not tried in a car yet.

## 1.1.4

- **USB drives**: a drive that was just plugged in gets a few seconds to become readable, and Files always uses the same
  folder for it.
- **Install apps**: the storage screen no longer stays locked (no long-press, no menus) after installing an app.
- **USB drives**: files copied or moved to a drive are written out to it at once, and their size is checked, so
  unplugging it afterwards doesn't leave empty (0 KB) files.
- "Error unknown" after a copy or move: the real reason is written to the Patch log.

## 1.1.3

- **USB drives**: no more "Access denied" where the head unit lets apps read the drive: Files opens it directly, without
  asking for folder access. If it has to ask, it uses the car's own folder picker.
- **Patch log**: misses much less when Android cuts the log reader off.

## 1.1.2

- New patch: **Install apps**. Fixes installing APKs from Files, which stopped with "Canceling…" right after Install
  was pressed.
- The download link for Files by Google now opens the arm64-v8a APK (it opened the 32-bit one).

## 1.1.1

- The patch settings in Files are now called **BYD Settings** (Settings → BYD Settings, just above About), as in the
  Google Maps Automotive patches.

## 1.1.0

- New patch: **Two panes**. Files' wide-screen layout, the home screen beside a folder, on Android 12 and older.
  Folders on the right or the left, or Off: Settings › Morphe BYD Settings › Two panes.
- New patch: **Disable Quick Share** (optional). Removes the Receive button and the Quick Share menu entries.
- Two panes with **Disable Recents**: the folder pane rests empty, with a hint, instead of showing Recents.
- Morphe BYD Settings dialogs open in their rounded look straight away.

## 1.0.0

A fresh start under the new name, **Files by Google for BYD Destroyer**. Earlier versions (1.0.0 and 1.0.1, from
before the rename) are in this repository's history.

- New: **Morphe BYD Settings** in Files' Settings (in Other, above About), named as in the Google Maps Automotive
  patches. It lists the settings of this bundle's patches.
- New patch: **Display size**. Makes Files' text and buttons larger or smaller (75% to 150% of the system's size), for
  Files only: Settings › Morphe BYD Settings › Display size. Files restarts to use it.
- Settings dialogs use Files' own Material 3 Expressive look.
- Shorter README; the download link is the nodpi build of Files by Google 1.13458.

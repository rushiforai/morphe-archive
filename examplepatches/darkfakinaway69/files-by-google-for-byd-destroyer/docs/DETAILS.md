# Details

Why each patch is needed, how it works, and its limits. For installing and using the patches, see the
[README](../README.md).

## MicroG-RE support

Files by Google stops at start-up without Google Play services. This patch points it at Morphe MicroG 8.0
(`app.morphe.android.gms`) instead; MicroG 7 and older (`app.revanced.android.gms`) don't work with it. The app keeps its own name, so the patched app replaces the original.

## USB drives

Files by Google only lists USB drives on Android 12 and newer, and on older Android also leaves them out of the SD
card entry. This patch removes that Android 12 check; when Files still finds no USB drive, it falls back to the
system's mounts.

On Android 10 Files opens the drive through the system's folder access (`content://` links). Files gives such a link
a real path (the storage's root folder plus the part after `2C93-D70E:`) only for internal storage and the SD card, so
files on the USB drive had none: installing an APK from the drive failed (the installer got a blank file name) and
APK icons didn't load. The USB drive's documents now get the drive's root folder too, as SD card documents get theirs:
reading, opening and installing go by path (Files has legacy storage access on Android 10), writing still goes
through the folder access.

Files also shows its "USB storage" entry only when Android's USB device list has a mass storage device with a product
name. On head units the drive is often behind the car's USB hub or listed without a name, so Files hid a drive it had
found. Now, while a USB drive is mounted, that check returns the drive's name (its label) and the entry shows. The
[Patch log](../README.md#patch-log) shows what the USB device list holds (`FilesUsb: USB devices`) and the entry
(`FilesUsb: USB storage entry`).

On Android 10 Files needs folder access to the drive, given in Android's folder picker, and says "Access denied"
without it (uninstalling Files also removes it). When there is no such access but the drive's folder can be read, Files
now opens the drive by its path, as it does on Android 12 and newer. Changing files on the drive may then not work:
Android 10 usually lets apps only read it. Otherwise the request goes to the system's own picker, not to another app's.

Files leaves writing out what it copied to Android, which may still hold it in memory when the drive is unplugged: an
empty file is left. Each file written to a drive is now written out (fsync) and its size checked before Files goes on
(and, for a move, before it deletes the original).

**Limits.** No eject button (only system apps can unmount a drive): eject it from the car's settings, or unplug it.
Checked against Files by Google 1.13458.

## Install apps

Files copies an APK to an installer session, opens the system's "Do you want to install this app?" screen, and cancels
the session ("Canceling…") when that screen's result isn't OK. Android 10's own installer never returns OK there: on
Install it tells the session "accepted" and closes, which reads as "cancelled". So Files cancelled the install the user
had just accepted.

The patch sends that one cancel through the extension (`FilesInstall`), which leaves the session alone: Files still
gets the real outcome (installed, refused, failed) from the session itself. If the screen closed without any answer
(for example, installs from Files not allowed), the session is cancelled after 10 seconds. Files' own Cancel button
works as before.

While an app installs, Files locks the storage screen (no long-press, no menus). It unlocks it when the screen hears
that the install ended, but the progress bar hears it too and can reset the state first: the screen then stayed locked
until it was opened again. The patch also watches the install session and unlocks the screen once it is gone. Checked
against Files by Google 1.13458.

## Disable Recents

Browse adds its Recents row as a fragment ("QUICK_ACCESS_FRAGMENT") when it isn't there yet. The patch jumps past
that, so neither of Recents' designs is added. With Two panes, the folder pane then rests empty (with a hint)
instead of showing Recents. Off by default. Checked against Files by Google 1.13458.

## Disable Quick Share

Files asks one check (is this a Samsung phone, which has its own Quick Share?) before it shows any of Quick Share:
the Receive button on the home screen and the "Quick Share" entries of the storage screen's menus. The patch makes
that check always say no, as on a Samsung phone. Off by default. Checked against Files by Google 1.13458.

## Disable Safe folder

- **Browse**: Collections builds its list (Favorites, Safe folder) when Browse opens and again each time Files has
  loaded which collections are shown. The patch finds the Safe folder card's getter where the list is first built and
  drops every add of that card, in both places, keeping the rest of that code as it is.
- **Settings**: the "Safe folder" row in the Browse section is no longer added.
- **Menus**: every menu inflate and every `MenuItem.setVisible` in Files goes through the extension (`FilesHide`),
  which keeps "Move to Safe folder", "Move out of Safe folder" and "Show/Hide Safe folder" hidden. Files' own menu
  classes (AndroidX's, inside the app) check too: its menu inflater hides those entries in every menu it inflates
  (toolbars, popup menus, action modes), and its menu items' `setVisible` never shows them.

Files already in Safe folder are not touched or deleted, but there is no way to open Safe folder any more: move them
out first. Off by default. Checked against Files by Google 1.13458.

## Display size

Ported from the Maps patch of the same name (based on fangkampanat's UI density). Files gets its own display density,
for Files only: other apps and the system keep theirs. **Settings › BYD Settings › Display size**: from 75% to
150% of the system's size (Files restarts). With nothing chosen, Files keeps the system's size.

- **Density**: Files' Application and the activities' shared base class (AppCompatActivity, so every screen) pass
  their context through the extension (`display/DisplaySize`, `display/ActivityContext`) as they start, which applies
  the chosen density.
- **BYD Settings**: one row in Files' Settings (Other, above About) for this bundle's patches with settings,
  named as in the Google Maps Automotive patches. Files builds its Settings rows with AndroidX Preference, whose names
  are minified, so the patch builds the row with the same calls Files makes for its About row, found in Files' code.
  Its dialogs are framework dialogs in Files' Material 3 Expressive look: Files' Expressive dialog theme, its colors
  for the radio buttons, and the rounded surface and title painted from Files' theme (that dialog theme styles only
  the buttons).

Only Files' own screens change: Android's folder picker (the screen where you press "Use this folder" for a USB drive)
is a system app and keeps the system's size. Checked against Files by Google 1.13458.

## Two panes

From Android 12L on, Files shows its home screen and a folder side by side on wide screens (at least 1200dp), with
Android's activity embedding. Android 12 and older (the BYD head units' Android 10) don't have it, so Files shows one
screen at a time. This patch builds the same layout inside the home screen itself, on Android 12 and older only:

- On a screen at least 840dp wide, the home screen gets a second pane with Files' own folder screen in it (Recents at
  first). Each half is laid out for half the width (`display/ActivityContext`).
- A category (Downloads, Images, Documents, ...) and Internal storage or Other storage open in the pane instead of a
  screen of their own, with their subfolders and breadcrumbs. Back, or the pane's back arrow, goes up one folder,
  then brings Recents back (with Disable Recents: an empty pane with a hint); Back again leaves Files as usual. The pane is a rounded card, as in Files' own split.
- **Settings › BYD Settings › Two panes**: folders on the right (default) or on the left (the same two panes,
  mirrored), or Off (Files restarts). The row is listed on Android 12 and older only.
- The patch writes the extension's `twopane/TwoPane` helpers with the calls Files' folder and storage screens make
  to show their fragments, found in Files' code. The storage screen's fragment asks its activity (by events up the
  views) to open a subfolder, go to a breadcrumb or go up: the pane takes those events. It also hooks the home
  screen's onCreate, startActivity, onOptionsItemSelected (the pane's toolbar is the home screen's action bar) and
  AndroidX's Back fallback.

Limits: on a narrower window (portrait), the home screen shows one pane, as Files does. For
testing on a newer Android: `adb shell setprop debug.mapsvoice.two_panes 1` makes it use the two panes too (with a
window under 1200dp, so Files' own split stays off). Checked against Files by Google 1.13458.

## Patch log

While on, it records everything the app writes to Android's log (including the patches' own messages and crashes)
into the app's storage, up to about 4 MB (the oldest part is dropped). Nothing is recorded while it is off.

## Releasing (developer)

Raise `version` in `gradle.properties` and push: GitHub builds and publishes the release, and Morphe Manager offers
the update.


## Code layout (developer)

Patches: `patches/src/main/kotlin/app/mapsvoice/patches/`: `files/` (MicroG-RE support, USB drives, Install apps, Disable Recents,
Disable Quick Share, Disable Safe folder, Display size, Two panes; `FilesActivityContext.kt`: the activities' context, shared by
Display size and Two panes; `GmsCoreNames.kt`: Play services' names for MicroG-RE support), `settings/` (the
BYD Settings row) and `patchlog/` (Patch log). The code they add to Files:
`extensions/extension/src/main/java/app/mapsvoice/extension/`: `FilesHide` (Disable Safe folder's menus), `FilesUsb`
(USB drives), `FilesInstall` (Install apps), `display/` (Display size, and the activities' context), `twopane/` (Two panes), `settings/` (BYD Settings) and `patchlog/` (Patch log).

These patches came from [google-maps-automotive-for-byd-destroyer](https://github.com/darkfakinaway69/google-maps-automotive-for-byd-destroyer) (up to its
1.16.34), which keeps the Maps, YouTube Music and Spotify patches.

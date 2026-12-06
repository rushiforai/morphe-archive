# YouTube Music TV remote navigation (Morphe patch)

A [Morphe](https://github.com/MorpheApp) patch that makes the phone version of YouTube Music usable on Android TV / Google TV boxes with nothing but a D-pad remote.

Sideloaded onto a TV box, YouTube Music is a touch app: half the screen can't be reached with a remote, and nothing shows what's selected. This patch fixes that without touching the app's layouts.

## What it does

- Makes everything tappable reachable with the D-pad. Parts inside a card, specks smaller than 24dp, screen-sized sheets and plain labels are skipped, so you move card to card instead of through every icon.
- Draws a clear white outline around the selected item.
- Starts the selection on the first feed card instead of the mini-player.
- **Back** in the feed selects the now-playing bar, then **OK** opens the full player. Back again does what the app normally does.
- **Full player:** play/pause is selected when it opens, and Left/Right reach previous, next, shuffle and repeat. When the controls have faded out, the first press only brings them back.
- **Back in the player** closes it.
- Menus and sheets (the ... menu on an artist, album or mix) work the same way: every button can be selected, with the outline.

It only turns on for Android TV devices, or devices without a touchscreen, so a patched phone build behaves exactly like stock.

### Disable Continue watching pause

The bundle has a second patch for the "Video paused. Continue watching?" prompt. YouTube Music remembers when you last pressed a button or touched the screen, and pauses playback when that gets too old. This patch tells the app "the user is here" every 5 minutes, which is exactly what a button press does, so the pause never comes.

It's separate from the remote patch and works on phones too. It's on by default; turn it off in Manager if you'd rather keep the prompt. (An earlier version of this README said the official patches already stopped the pause. That was luck, and it does pause without this patch.)

## Tested on

| Device | Android | YouTube Music |
|---|---|---|
| Onn 4K Pro (Google TV) | 14 | 9.35.54 |

Other versions and boxes probably work, since the patch hooks `onCreate` and doesn't depend on obfuscated method names, but they haven't been tried. Reports are welcome.

## Install

There's no ready-made APK here. YouTube Music is Google's app, so this repo only ships the patch, the same way Morphe and ReVanced do. You patch your own copy, and you don't need a PC for it.

### On Android, with Morphe Manager (no PC)

1. Install [Morphe Manager](https://github.com/MorpheApp) on a phone, or straight on the TV box.
2. On that device, open this link. Morphe Manager picks it up and offers to add the source:

   **[Add to Morphe Manager](https://morphe.software/add-source?github=deernet/Patched_APKs_by_Claude&name=TV%20remote%20patches)**

   Or add a source in Manager yourself and paste this URL. Copy and paste it rather than typing it, because one wrong character (like a dash instead of an underscore) gives "patch bundle could not be downloaded":

   ```
   https://github.com/deernet/Patched_APKs_by_Claude
   ```

3. Patch YouTube Music as usual. **TV remote navigation** and **Disable Continue watching pause** are listed and on by default. Keep the official Morphe patches enabled too if you want them, including GmsCore support so you can sign in.
4. Install the result on the TV box. If you patched on a phone, send the APK over with an app like Send Files to TV, or with `adb install`.

### On a computer, with Morphe Desktop (Windows, macOS or Linux)

Morphe Desktop is a Java app, so this works anywhere Java 17+ runs.

1. Download `patches-<version>.mpp` from [Releases](../../releases), or build it (below).
2. Patch YouTube Music, together with the official Morphe patches if you want them:

   ```sh
   java -jar morphe-desktop-<version>-all.jar patch \
     -p https://github.com/MorpheApp/morphe-patches \
     -p patches-0.1.4.mpp \
     -o ytm-tv.apk com.google.android.apps.youtube.music.apk
   ```

3. Install the patched APK on the TV box (`adb install ytm-tv.apk`). Without root you'll also need GmsCore (microG) to sign in, the same as any other patched YouTube Music. On a rooted box, `--mount -i <serial>` mounts it over the stock app instead.

## Build

You need JDK 17 or newer, the Morphe Desktop jar (the patch compiles against the patcher inside it) and `r8.jar` from Google's [R8](https://r8.googlesource.com/r8) for the D8 dexer.

```powershell
.\build.ps1 -MorpheJar C:\path\to\morphe-desktop-2.6.3-all.jar -R8Jar C:\path\to\r8.jar
```

That writes `tv-remote-patches.mpp` next to the script.

To release a new version, bump `Version:` in `build.ps1`, then update `version` and `download_url` in [patches-bundle.json](patches-bundle.json) and `version` in [patches-list.json](patches-list.json). Morphe Manager reads those two files to find updates. Then attach the bundle to a GitHub release as `patches-<version>.mpp`.

## How it works

- `patch/src/tvremote/TvRemotePatch.java` is the Morphe patch. It adds a call to `TvRemote.onActivityCreated(Activity)` at the start of `MusicActivity.onCreate` (or the first superclass that has one).
- `extension/src/.../TvRemote.java` does the actual work at runtime. It's compiled against small compile-only Android stubs in `extension/stubs` (no Android SDK needed) and dexed with D8 into the bundle's `.mpe` extension. The stub constants have to match the real Android values, because javac inlines them.

Things that weren't obvious:

- YouTube Music handles Back with `OnBackInvokedDispatcher`, which takes the key before any view or window callback sees it. The patch registers a `PRIORITY_OVERLAY` callback only while Back should do something else.
- Other keys are caught by wrapping the window's `Window.Callback` in a `java.lang.reflect.Proxy`.
- The player contains two sets of controls with the same view ids, and one of them always sits at alpha 0. The patch finds the visible set and stops faded-out groups from taking focus.
- Opening the player with `adb shell input tap` puts the window in touch mode, where `requestFocus()` fails. Test with key events only, the way a remote works.

## Known gaps

- After the player closes, focus sometimes returns to a different card than the one you left.
- Only tested with D-pad key events sent over adb, not a physical remote yet.
- Set `DEBUG = true` in `TvRemote.java` to log focus changes and keys under the logcat tag `MorpheTvRemote`.

## License

GPL-3.0, the same as Morphe and its patches. See [LICENSE](LICENSE).

This project isn't affiliated with Google or YouTube. It doesn't include any YouTube Music code; you patch your own copy of the app.

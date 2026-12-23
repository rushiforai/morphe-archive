# tdortman Patches

[Morphe](https://morphe.software) patches for the apps I use. So far that is one app: Twitter.

## Use the patches

Tap the button, or add `https://github.com/tdortman/morphe-patches` as a patch source in Morphe Manager.

<a href="https://morphe.software/add-source?github=tdortman/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Then patch the APKM file of Twitter from APKMirror. The patches support Twitter 12.48.1-prod.01 on Android 10 or later.

The patches apply together with the [piko](https://github.com/crimera/piko) patches. I patched Twitter 12.48.1-prod.01 with piko 3.12.0 and these patches in one run.

## Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/tdortman/morphe-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**7 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Twitter**](PATCHES.md#twitter-comtwitterandroid) | 7 | `12.48.1-prod.01` | [`com.twitter.android`](https://play.google.com/store/apps/details?id=com.twitter.android) |
<!-- PATCHES_END -->

## What the Twitter patches change

### Pause videos when leaving the app

Twitter silences a video when Android stops the app. Android stops an app when the app is no longer visible, which is later than the moment you press the power button or swipe home. Until then, the sound of the video plays on.

The patch pauses every playing video when Android pauses the app, which happens first. If you return before Twitter releases the player, for example after you close a share sheet, the video resumes.

- A video in picture-in-picture keeps playing. If Twitter enters picture-in-picture by itself when you leave the app, the video can pause for a moment first.
- The patch also pauses videos that Twitter would keep playing in the background.
- The patch does not change embedded YouTube players.

### Close video viewer with one back gesture

The video viewer of Twitter uses the first back gesture to rotate a landscape video back to portrait, or to show the overlay again when you hid the overlay with a tap. Only the next back gesture closes the viewer.

With the patch, one back gesture closes the viewer in both cases. A back gesture still closes an open replies sheet, author panel, or menu first.

### Mute timeline videos

Twitter keeps one sound state for all videos that play inline, such as in the timeline, in search results, and on profiles. The speaker button of an inline video and the volume up key turn the sound on for all of these videos until you leave the app.

The patch keeps that sound state muted and hides the speaker button of inline videos. The video viewer has its own sound state, so a video that you open with a tap plays with sound unless you muted the viewer.

### Disable swipe to profile in video viewer

The video viewer attaches a horizontal swipe gesture across the upper part of the screen to open the author's profile. The gesture has no right-edge exclusion zone, so right-edge back gestures shift the video sideways before snapping back.

The patch disables that horizontal swipe gesture. You can still open the author's profile by tapping their name or avatar.

### Keep previous screen composed

Twitter disposes the previous screen as soon as you open a new one, except for a few shared-element transitions. Going back then has to compose and lay out the previous screen from scratch, which drops frames when leaving the video viewer or a post.

The patch enables Twitter's built-in kept-screen stack host for all root navigation pushes. The previous screen stays composed in the background without drawing on top of the current screen, so going back returns to it without rebuilding the tree.

### Disable predictive back gesture

Twitter's navigation stack runs an interactive two-screen preview while you drag a back gesture. Because the drag continuously animates both screens, it can stutter on heavy screens like the video viewer.

The patch ignores the drag progress callbacks for in-app navigation. Releasing the back gesture pops the screen as usual without the drag preview.

### Cache Piko drawer item lookups

When you patch Twitter together with piko and hide items in the navigation drawer, piko's `DrawerItemFilter` calls `Resources.getIdentifier()` for every hidden item on every drawer row whenever the drawer recomposes. During navigation or drawer swipes, that causes freezes of over 100 ms.

The patch caches those resource ID and string lookups per locale. If you do not apply piko in the same patching run, the patch does nothing.

## Develop

The flake provides the JDK, the Android SDK, an Android emulator, the Morphe command-line tool, `jadx`, and `apktool`. The emulator needs x86_64 Linux with KVM.

1. Enter the development shell.

   ```sh
   nix develop
   ```

2. Build the patches. Gradle writes the file `patches/build/libs/patches-<version>.mpp`.

   ```sh
   ./gradlew buildAndroid
   ```

3. Start the emulator. The first run creates the virtual device `morphe`.

   ```sh
   morphe-emulator
   ```

4. Build the patches, patch an APK or APKM file, and install the patched app on the device that `adb` sees. `morphe-patch` passes extra arguments to `morphe-cli patch`.

   ```sh
   morphe-patch path/to/x.apkm
   ```

5. Format the Nix, Kotlin, and Java files before you commit.

   ```sh
   nix fmt
   ```

Patches are in `patches/src/main/kotlin`. Java code that a patch adds to the app is in `extensions`. The [Morphe patcher documentation](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/README.md) explains fingerprints and patches.

## Release

The [Release workflow](.github/workflows/release.yml) publishes a release for each `feat:` or `fix:` commit on `main`, and a pre-release for each one on `dev`. The workflow also writes `CHANGELOG.md`, `PATCHES.md`, `patches-list.json`, and `patches-bundle.json`. Do not edit these files by hand.

## License

tdortman Patches are licensed under the [GNU General Public License v3.0](LICENSE).

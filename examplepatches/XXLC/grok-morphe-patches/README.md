# XXLC Grok Patches

Patches by XXLC for Grok Android, compatible with Morphe Manager.

## Supported app

Supports only `ai.x.grok` **1.2.66-release.00**, versionCode **11266200**,
APKMirror **`.apkm`** input, on Android 10 (API 29) or higher.

## Install with Morphe Manager

In Morphe Manager, add `https://github.com/XXLC/grok-morphe-patches` as a patch
source for stable releases, or use [Add to Morphe Manager](https://morphe.software/add-source?github=XXLC/grok-morphe-patches).
For prereleases, add `https://github.com/XXLC/grok-morphe-patches/tree/dev` instead.
Select the supported app file and apply the patches.

## Patches

| Patch | Behavior | Selected by default |
| --- | --- | --- |
| Bypass license check | Skip the Pairip license check. | Enabled |
| Download all (post) | Add a separate menu item, with an image-collection icon instead of the save icon, to download all media in the current Imagine post. | Enabled |
| Download all (library) | Add a separate button, with an image-collection icon instead of the save icon, to download all media in the selected Imagine posts. | Enabled |
| Download best video quality | Select the best video URL already supplied by the server, preserving caption/music overlays and falling back to the original URL when needed. Images are unchanged. Not tested on a device. | Enabled |
| Download file names | Use `Grok_yyyyMMdd_HHmmss_SSS_sequence` names for downloaded images/videos, preserving extensions and existing deduplication. Not tested on a device. | Enabled |
| Download folders | Save every download, from inside a post and from the library, to `Download/Grok/Pictures` (images), `Download/Grok/Videos` (videos) or `Download/Grok` (other files), using the MediaStore Downloads collection (or the public Download directory before Android 10). Without this patch, library downloads land in the root `Download` folder. Includes the media viewer, GrokBot image saves and DownloadManager saves. Not tested on a device. | Enabled |
| Copy prompt | Add a post menu item with the app's copy icon that copies the current media prompt; it is shown only for finished, non-moderated media (not while generation is loading, failed or moderated, so Retry stays visible) and hidden when the prompt is empty. No seed field was found in the 1.2.66 model. Not tested on a device. | Enabled |
| Move post like and share to overflow menu | Move enabled Like (Heart) and Share buttons out of the primary Imagine post action bar and into the top section of the 3-dots overflow menu (leaving disabled slots in place). Checked on a phone with 1.2.66. | Enabled |
| Video playback speed | Add a frosted-glass playback speed button (cycling `1x`, `1.25x`, `1.5x`, `2x`, `0.5x`, `0.75x`) to the left of the video progress bar in the Imagine media viewer, shrinking the progress bar horizontally so both sit on one row, preserve the selected speed across video-to-video swipes, and reset the shared video player back to `1x` when the last active video seekbar disposes. Checked on a phone with 1.2.66. | Enabled |
| Persistent media zoom | Keep pinch-to-zoom scale (up to `5x`) on images and videos in the Imagine media viewer after releasing fingers instead of snapping back, support smooth one-finger and two-finger panning clamped to viewport bounds while locking horizontal/vertical page swipes, and smoothly reset zoom to `1x` on double-tap or Back. Checked on a phone with 1.2.66. | Enabled |
| Compact Imagine prompt controls | Shrink the Imagine prompt bar Agent button to a compact 36dp circular icon button and always show the Image/Video mode switch across the Imagine feed (including unfocused states) and the expanded media viewer prompt editor (including video posts, uploaded/library photos, and active Agent mode), while keeping the passive media viewer prompt pill collapsed so generated media keeps its full height. Exposes separate patch-time options for the icon-only Agent button and the always-visible Image/Video switch. Checked on a phone with 1.2.66. | Enabled |
| Unlock all image modes for single media | Always show all five multi-media frame and reference modes (`First frame`, `Intermediate frame`, `Last frame`, `Loop`, `Reference`) in the 3-dots menu of an attached or viewed image in video creation, even when only one image is present, unlock aspect-ratio chips for single-image `Reference` across the Imagine feed and media viewer, and route single-image `Last frame`, `Loop`, `Intermediate frame`, `Reference`, and uploaded-photo submissions through Grok's multi-frame/R2V submission pipelines. Checked on a phone with 1.2.66. | Enabled |
| Retry moderated generations | Show the app's own Retry button next to Copy prompt and Dismiss on moderated Imagine image-edit and generation error screens, re-sending the stored request through Grok's built-in retry flow. Server-side moderation is unchanged, so a retried request can be moderated again. Not tested on a device. | Enabled |
| Auto retry busy generations | When Imagine fails with "too many media generations in progress" (`ConcurrencyLimitException`), queue the failed request and retry it through the app's own Retry action, one at a time with growing delays (5 s, 10 s, 20 s, 40 s, then 60 s, up to 6 tries per generation, forgotten after 10 minutes without a failure). A toast shows the delay. After the last try the Retry button stays for manual use. Works only while the app keeps failed generations on screen (Grok's `android_imagine_failed_placeholder_hold` flag) and the post screen has been opened since launch. Checked on a phone with 1.2.66. | Enabled |
| Move usage quota chip | Show the Imagine usage chip (percent left, with Grok's own usage popup) in the library header, left of the Select button, and hide it in the media viewer's prompt bar. The Imagine feed keeps its chip. The library chip reuses the usage state of the last feed or media screen that was shown, so it appears only after one of them was shown since launch and does not refresh until one is shown again. Checked on a phone with 1.2.65: the chip appears in the library header as soon as the library opens and is gone from the media viewer's prompt bar. | Enabled |
| Ignore Team/Org Imagine lock | Make the app treat Imagine as allowed when a Team/Org setting disables it. App UI only: the server may still refuse Imagine requests, and the setting overridden was chosen by an organization admin. Use only on accounts you control. Not tested on a device. | Disabled |
| Show Imagine tab | Always show the Imagine tab on the home screen, even when the remote home-layout flag hides it for new accounts or accounts that have not used Imagine recently. Team/Org admin locks are not overridden. Not tested on a device. | Enabled |
| Keep screen on | Prevent automatic screen timeout while Grok's main Activity is resumed, including chat. Uses more battery. Not tested on a device. | Disabled |
| Disable telemetry | Stop internal analytics events, Mixpanel tracking and Hightouch payload submission; force Crashlytics collection off. Not tested on a device. | Enabled |
| Hide upgrade prompts | Hide the Imagine limit banner and Settings upsell card, preserving usage data and subscription management. Not tested on a device. | Disabled |
| Skip delete confirmation | Immediately confirm deletion of a single Imagine image/video and of several library items selected together, without showing the confirmation dialog. Deleting an entire Imagine conversation still asks. Deletion is permanent on the server, with no Undo. Not tested on a device. | Disabled |

Patch names and descriptions are written in English; Morphe Manager can translate them into its app language. The original Download actions remain available. Download all and Copy prompt use
shared internal infrastructure. Selecting a patch applies it:
all `enabled` options default to true, including patches not selected by default.
Set `enabled` to false to skip a patch's edits while keeping it selected. Shared
dependencies may still run. These are patch-time choices; there is no additional
settings screen in the app. Library Download all shows the number of requests
prepared for download, not completed downloads.

## Verification

- For `1.2.66-release.00` (versionCode `11266200`), all 16 existing patches were
  re-mapped from 1.2.65 and 4 new Imagine UI patches (`Move post like and share
  to overflow menu`, `Video playback speed`, `Compact Imagine prompt controls`,
  and `Unlock all image modes for single media`) were added and verified offline
  with a `dexlib2`/`smali` `DexPool` round-trip, reference, and sequential
  Morphe fingerprint harness (including both forward and reverse multi-patch
  application orders on shared methods). Prerelease `v1.5.0-dev.4` built in
  GitHub Actions, was applied to the `1.2.66-release.00` `.apkm` with Morphe
  Manager 2.12.0 (Patcher 2.9.1) on a phone, and the maintainer confirmed all
  features working on device, including the four new Imagine patches and `Auto
  retry busy generations` (which is now enabled by default). Prerelease
  `v1.6.0-dev.1` added `Persistent media zoom` (verified offline with `MediaZoomHelper`
  unit tests and `dexlib2`/`smali` `DexPool` round-trip against `1.2.66-release.00`)
  and was confirmed working on a phone by the maintainer.
- For `1.2.65-release.00` (versionCode `11265200`), the targets were re-mapped
  from 1.2.62 by static review of decoded smali and resources. The maintainer
  then built the patches (commit `ac85616`), applied them to the 1.2.65 `.apkm`
  with Morphe and reported that manual testing on a phone passed. Per-patch
  device coverage was not recorded, so the per-patch "Not tested on a device."
  notes in the table above remain unchanged. "Move usage quota chip" was then
  tested on a phone (v1.4.0-dev.7): it first crashed when the library opened
  because its no-op callback returned null from `equals`; after that fix the
  library no longer crashed and the chip showed in the library header. "Auto
  retry busy generations" was added after the first test, is built in CI and
  reaches its hook, but its retry has not been seen working on a device (the
  maintainer was out of quota), so it is disabled by default.
  The history below describes earlier versions.
- For `1.2.62-release.00` (versionCode `11262200`), prerelease `v1.3.0-dev.1`
  built successfully in GitHub Actions. Morphe Desktop CLI v2.6.3
  (`--validate`) applied all 13/13 patches (including all 4 disabled-by-default
  patches) to the `1.2.62-release.00` `.apkm` input, and rebuilt and signed the
  APK with no patch failures. The maintainer also confirmed patching
  `v1.3.0-dev.1` on a phone and reported it working. That run reported that
  `AppTarget` was missing `minSdk` while the APK requires `minSdkVersion` 29.
  `v1.3.0-dev.2` declares `minSdk = 29`; the same CLI run applied all 13
  patches with no warnings or errors, and the maintainer also tested
  `v1.3.0-dev.2` on a phone and reported it working. Per-patch device coverage
  was not recorded, so the per-patch "Not tested on a device." notes in the
  table above remain unchanged. A smali comparison of the `v1.3.0-dev.1` patched
  APK with the original shows only the 30 intended methods changed, with
  unchanged register counts, plus the two added action flag fields. Branch
  targets in the patched output were not inspected separately.
- Previous `1.2.59-release.00` history (`v1.2.0`–`v1.2.3`): the maintainer
  installed the `v1.2.0` bundle on Grok `1.2.59-release.00` and reported it
  working. Which individual patches were exercised was not recorded, so
  per-patch device coverage is unknown. The `v1.2.0-dev.2` bundle built in CI
  and Morphe Desktop CLI v1.20.0 (`--validate`, full bytecode mode) applied all
  13 patches to the 1.2.59 APK; the patched APK decoded, and a smali comparison
  with the original showed only the 30 intended methods changed with unchanged
  register counts. Android's bytecode verifier behavior was not inspected
  separately.
- The earlier stable release `v1.1.0` supports Grok 1.2.57-release.01.

## Known limitations

- For `1.2.62-release.00` (previous target), the overall `v1.3.0-dev.1` and `v1.3.0-dev.2` bundles
  were tested on a phone and reported working, but per-patch device coverage was
  not recorded. The same applies to the previous 1.2.59 releases, where only the
  overall `v1.2.0` bundle was reported working.
- Library Download all passes its mode to the selection handler through one process-wide flag (`DownloadAllState.all`). Two library download actions that overlap in time can read each other's mode; carrying the mode per operation would mean threading state through obfuscated callbacks.
- Selecting Copy prompt or Download all (post) runs the unnamed
  `PostActionFlagsPatch.kt` dependency. It changes equality comparisons for the
  app's Download actions to include the two injected action flags, even when
  a selected public patch's `enabled` option is false.
- The download queue toast may not appear on some Android versions. Notify uses
  the library handler's Context first; if it is null, it tries two reflective
  application lookups that Android may restrict. Notification failures are
  silently ignored and do not stop download processing.
- X sign-in was reported working by the maintainer on a device with the
  1.1.0-dev.1 build (re-signed APK). Sign-in depends on server-side checks by
  X/xAI and the sign-in method, so it is not guaranteed on other devices or
  versions. These patches do not spoof application signatures or attestation and
  do not include an X sign-in bypass.
- Disable telemetry targets the identified event paths and the app's Crashlytics
  collection setter. It is not a network firewall: SDK initialization, previously
  queued events and other tracking paths have not been ruled out. Crashlytics may
  initialize before the app calls its setter.
- Hide upgrade prompts changes Compose rendering and does not unlock paid
  features or alter server limits. Other upgrade surfaces remain available. In
  1.2.66, a second `AnimatedContent` surface in the Imagine view reads
  `Ld8/c5;->I:Ld8/pb;`, a usage-limit card that mixes reset-time notices with
  upgrade actions; it is left untouched so quota information stays visible.
- Ignore Team/Org Imagine lock only overrides the synchronous check
  (`Loa0/c;->l()Z`). The reactive `Flow<Boolean>` stored on `Loa0/c;`
  computes the same Team/Org flags without going through `l()Z`, so reactive UI
  observers on a Team/Org account may still hide Imagine entry points when state
  updates.
- Video playback speed stores the selected speed in the active Imagine media
  viewer composition (staying active across video-to-video swipes in the viewer)
  and resets Grok's Activity-wide `ExoPlayer` singleton to `1x` when the viewer's
  video seekbar disposes.
- Persistent media zoom applies to the Imagine media viewer (`Ljc/e;->x`), which
  renders both images and videos through the shared `Ljc/q0;` graphics layer.
  While zoomed (`> 1.01x`), viewer chrome stays hidden, horizontal and vertical
  pagers are locked so dragging pans the media instead of switching pages, and
  double-tapping the media, pinching back down to `~1x`, or pressing Back
  animates back to `1x`. Checked on a phone with 1.2.66 (`v1.6.0-dev.1`).
- Selecting `Compact Imagine prompt controls` or `Unlock all image modes for
  single media` runs the unnamed `AllowImagePostVideoModePatch.kt` dependency.
  It lets finished, non-moderated image posts (including uploaded/library
  `AssetView` photos) build the combined Image/Video prompt facet in the
  expanded media viewer editor without changing the passive one-tap `Video`
  button check, even when a selected public patch's `enabled` option is false.
- Compact Imagine prompt controls leaves the passive media viewer prompt pill
  collapsed (showing only the inline compact Agent icon and Submit button) and
  shows the Image/Video switch inside the expanded media viewer editor (`[X]`)
  and across the Imagine feed. Tapping `Image` on a video post switches the
  container to its parent or sibling image item; standalone video containers
  with no image item remain on `Video`.
- Unlock all image modes for single media routes single-image `Last frame`,
  `Loop`, `Intermediate frame`, `Reference`, and uploaded-photo submissions
  through Grok's multi-frame/R2V submission pipelines; actual generation
  behavior remains subject to xAI's server-side validation.
- Skip delete confirmation schedules the existing confirm and dismiss callbacks
  as a Compose side effect after the dialog group is composed. The first
  1.1.0-dev.1 build invoked them during composition and did not work on a device;
  this version has not been tested yet. It covers single-item deletion and
  library bulk deletion only. Leave it disabled unless permanent deletion
  without confirmation is intended.
- Download folders changes where files are saved, not their names. Nested
  `Download/Grok/...` folders rely on MediaStore Downloads accepting the relative
  path (Android 10+) and on `mkdirs` (before Android 10); both are untested.
- Best video quality selects only among server-provided URLs; it cannot create
  a higher-quality source. Images expose a single URL, so this patch offers no
  higher-quality image variant and performs no image processing.
- Copy prompt reads the current media prompt; copying seeds is unavailable in
  this model. Select all has not been implemented for the Imagine action bar.
- Filename sequence numbers are unique within a running process. Existing image
  deduplication remains, but uniqueness across app restarts is not guaranteed for
  the video saver on Android versions before 10.

## Disclaimer

- Not affiliated with, endorsed by, or sponsored by xAI or the Morphe project.
  "Grok" is a trademark of its owner.
- Provided "as is", without warranty of any kind. Use at your own risk.
- This repository contains only patch source code. It does not contain or distribute
  APKs or any xAI or Google assets.
- The Pairip license check bypass is intended only for personal compatibility with a
  lawfully obtained copy of the app. Modifying the app may violate its terms of
  service; you are responsible for how you use these patches.

## Development

See [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) for maintenance and release instructions.

## License

Licensed under [GPLv3](LICENSE), subject to the retained [NOTICE](NOTICE).

# Vaporgram and Prism settings

These eleven patches target Vaporgram 9.0.7-major (200).

| Patch | Default | Scope |
|---|---|---|
| Hide AD-marked effects and frames | On | Collapse marked thumbnails and restore free items when the view is reused. |
| Prism settings | On | Add a local menu at the top of Vaporgram Settings. |
| Remove automatic rating popup | On | Stops the delayed rating sheet after export without marking the app as rated. |
| Hide share reminder | Off | Removes the yellow hashtag message above the preview and keeps the Share button. |
| Choose startup tab | Off | Select Photo, Video or GIF for a fresh launch. The option defaults to Video. |
| Solid home background | Off | Replace the randomized GIF with Twilight, Midnight, Teal or Plum. The option defaults to Twilight. |
| Skip app-open ads | Off | Stops the dedicated preload request for startup and foreground ads. Enable it explicitly in the patch selection. |
| Skip photo and video export interstitials | On | Takes the existing no-ad branch after saving a photo or video. |
| Skip GIF and artwork export interstitials | Off | Continues to the share page after saving a GIF or artwork. |
| Skip creation tool completion interstitials | Off | Follows the no-ad completion paths for frame creation, sticker effects and background removal. |
| Disable publisher first-party ID | Off | Requests the Google Mobile Ads publisher ID opt-out after SDK initialization. |

**What happens to AD items?** Starting in 1.1.0, the filter hides the entire marked item by default. Deselect **Hide AD-marked effects and frames** to show those choices again. It does not unlock that item, change its selection callback or alter purchases. To suppress all verified non-rewarded placements, enable all four Skip patches as well as the filter.

The privacy option does not remove Android advertising permissions, disable network access or guarantee that all telemetry stops. See [testing](#testing) for the CLI command to enable all eleven.

## Customize the interface

Open **Settings → Prism settings**. Pick a startup tab and choose Animated or one of four solid backgrounds. The two switches independently hide the automatic rating request and yellow sharing reminder.

- **Save** stores the choices on this device. The background updates when you return home. The startup tab applies on a fresh launch, and the switches affect the next export.
- **Cancel** discards pending edits. **Restore patch defaults** previews the build defaults. Tap Save to keep them.
- The four UI patches supply initial defaults. The menu still offers all four controls when only Prism settings is selected. Without the menu, standalone UI patches use fixed defaults and ignore saved menu choices.
- The menu uses English labels. It does not alter ad or privacy settings. Clearing application data or uninstalling removes its preferences.

| Target | Version | Tested input | Status |
|---|---|---|---|
| [Vaporgram Photo & Video Editor](https://play.google.com/store/apps/details?id=maa.vaporwave_editor_glitch_vhs_trippy) | 9.0.7-major (200) | Play base + arm64-v8a, en, fr, xxhdpi splits, API 32 minimum | Desktop patch and SDK verification passed. See [runtime status](#device-results-from-the-standalone-prism-050-build). |

Only this version is targeted. Use a locally built or verified release MPP with the original APK set. Never distribute the app, signing credentials or extracted application files.


## Testing

Build the bundle using the [repository instructions](../README.md#building-locally). In a private directory, package the matching original APKs at the root of vapor.apks. Set $desktop to the Morphe Desktop 2.8.0 JAR and $bundle to the generated MPP.


```powershell
java -jar $desktop patch -p $bundle -e "Skip app-open ads" -e "Skip GIF and artwork export interstitials" -e "Skip creation tool completion interstitials" -e "Disable publisher first-party ID" -e "Choose startup tab" -OstartupTab=Video -e "Solid home background" -OhomeColor=Twilight -e "Hide share reminder" --validate --verify-with-sdk="$env:ANDROID_HOME" -o verified.apk vapor.apks
```

Keep the Desktop signing keystore private. Installing over the Play build with a different key fails. Use a separate test phone when possible. Obtain explicit permission before uninstalling or replacing any app. Uninstalling can erase projects and settings.

## Device matrix

Use a controlled image and short video. Test cold launch, background and resume, import, effect preview, undo, apply, save, reopen and share sheet cancellation. Repeat after ten seconds with a network connection. Check for a stuck loading overlay, duplicate continuation, ANR, crash, interstitial or damaged media. For app-open testing, cold-start the app, then use Home and relaunch after short and longer delays. Check the focused activity, process logs and APK identity. Observe protected features without changing their state.

Check the current process with `adb -s SERIAL shell pidof maa.vaporwave_editor_glitch_vhs_trippy` and capture scoped errors with `adb -s SERIAL logcat -d --pid=PID AndroidRuntime:E '*:S'`. Avoid sharing raw logs. Verify outputs by decoding and checking dimensions, duration and visible effects.

## Device results from the standalone Prism 0.5.0 build

- The build produced the settings extension and main MPP. Desktop 2.8.0 applied all ten patches together and each separately. The default-only offline run applied Prism settings, rating suppression and photo/video export suppression. Six DEX files and the signed APK passed SDK verification without new hierarchy errors.
- On the API 37 ARM64 phone, open Settings → Prism settings. Change all choices and cancel, then reopen to confirm no change. Save GIF and Midnight, return home and cold-start. The saved choices persisted across the testing break. All three tabs and all five wallpaper selections were exercised. Restore patch defaults followed by Save and a cold start returned the test build to Video, Twilight and both hide switches enabled.
- With the same installed APK, test both switches off, each one on separately, then both on. After each GIF export wait for the preview animation and delayed rating request. The dialog and reminder matched all four combinations. The four 480×480 GIFs decoded in FFmpeg. No ratings or shares were submitted. The SDK reported publisher ID opt-out acceptance. No app crash or ANR appeared in the inspected logs.
- The installed APK hash matched the signed test output. This was a single-device UI test. Photo, video and artwork exports were last exercised in 0.4.0. Non-English UI and foldables remain unverified.

## GitHub source verification

Morphe Manager 2.12.0 loaded the Gautam source at 1.0.0-dev.3 with 13 patches across three apps. It recommended Vaporgram 9.0.7-major (200) and applied all ten Vaporgram patches to the original split archive without patch warnings. No universal patches were selected. Android confirmed a fresh Manager installation. The app launched and opened the photo editor. The six DEX files matched the standalone test build by SHA-256. The full export matrix was not repeated on the Manager installation.

Back up your projects before switching between Desktop and Manager. Different signing keys can require a fresh installation and erase local data.

## Filter test on the 1.1.0 candidate

With Manager 2.12.0 and 1.1.0-local.1, all eleven Vaporgram patches were selected. The six installed DEX files matched the Desktop build. In the photo editor, Illusion previously had an AD badge between Noise and Line. With the filter, Line directly followed Noise. The list remained contiguous when scrolling away and back. Line opened a strength preview. The frame strip scrolled without visible badges or gaps. Previews were cancelled without saving. Video and GIF editors were not retested on this build. Dynamically served ads or future catalog entries may differ.

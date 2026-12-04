# UK TV Patches

## Get the right Android TV APK first

The Android TV patch requires **BBC iPlayer for Android TV 1.0.1 (build 101)**. This build is hard to find through ordinary APK searches. The phone app shares the same package name, and search results can also lead to older TV builds.

Use [Morphe Helper](https://github.com/rushiranpise/helper-for-morphe) 7.2.0 or newer. When Morphe Manager asks for the original APK, choose **Use a helper app**, and Morphe Helper fetches the Android TV build from Google Play.

If that doesn't work, use **Aurora Store in Anonymous mode** with our **Google TV Streamer (kirkwood)** profile. The walkthrough shows how to open the correct listing, check the build number, and save the APK for Morphe. [Watch the Aurora Store walkthrough](https://github.com/pholcroft/morphe-androidtv-patches/blob/feat/bbc-iplayer-1.0.1-preview/docs/bbc-iplayer/walkthroughs/README.md)

## Model code option

**Make iPlayer work on more TVs** has a **modelCode** option. iPlayer decides from this code whether the TV is supported. The default `X3` (Google TV Streamer) works on a Thomson Streaming Box Plus 270. If BBC stops accepting it, try `P1` (Chromecast with Google TV 4K) or `X2` (Chromecast with Google TV HD).

## Experimental NVIDIA SHIELD patch

Select **Make iPlayer SHIELD 1.8.0 work on more TVs** with the NVIDIA SHIELD APK (`com.nvidia.bbciplayer`, build 137). The patch changes the startup check to accept Android TV devices. The APK requires Android 10 or later and 32-bit ARM app support. Playback on other devices is unverified.

## Add the source to Morphe

[Add UK TV Patches to Morphe](https://morphe.software/add-source?github=pholcroft/uk-tv-morphe-patches&name=UK%20TV%20Patches)

Open the link on your Android phone with Morphe Manager installed, then tap **Open in Morphe → Add**.

This independent compatibility source is for use in the UK. Normal sign-in, geographic checks and DRM still apply.

This repository distributes the [Android TV patch source](src/StreamerCompatibilityPatch.kt) ([fingerprints](src/Fingerprints.kt), [compatibility](src/Constants.kt)), [SHIELD patch source](src/ShieldCompatibilityPatch.kt) and compiled Morphe bundle. Obtain the original app separately. The [Android TV fork](https://github.com/pholcroft/morphe-androidtv-patches/tree/acc875bc9ec0371f4eb1fd42bf8eed597f805781) includes the original build configuration.

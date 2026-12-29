# AGC Clean

Patches that make [AGC](https://www.celsoazevedo.com/files/android/google-camera/dev-BigKaka/) 9.6 look like the stock Pixel Camera again, and keep it fast in long photo series. For use with Morphe.

AGC is BigKaka's modification of Google's Pixel Camera. This project is not affiliated with AGC, Google or Morphe, and contains none of their apps.

> [!WARNING]
> Use this at your own risk. It only works with **AGC 9.6.19 V5.0** (`com.agc.gcam96`), and it was developed for a **Pixel 9**. The patches marked with ⚡ replace parts of the camera's processing. They are on by default and fall back to the app's own code when they can, but nobody has tried them on other phones. If photos look wrong or the app closes, turn those off first.

## Camera patches

| Patch | What it does |
|---|---|
| Stock look | Removes AGC's buttons, its roughly 1,100 extra settings, filters, watermarks and the first-start advert. |
| No contact with AGC's server | AGC sends device details to its own server at launch, and crash reports. This stops both, and the debug log. |
| Load a config at launch | Imports `Download/AGC.9.6/configs/Natural.agc` whenever that file changes. |
| No frozen camera after a restart | After an update or a restart of the phone, the camera could open frozen and ignore the shutter. This handles the error that caused it. |
| Silent when the phone is silent | Plays camera sounds only when the ringer is on. |
| Remember an early shutter press | Takes a photo pressed too early as soon as the camera can, instead of ignoring the press. |
| No lost photos in quick series | Starts a photo only when there is room for its frames. Without this, a photo in a quick series can end up without frames and fail. |
| Fix crash in long series | Skips one photo when memory runs out, instead of closing the app and losing the queue. |
| Faster series ⚡ | Merges 5 frames instead of up to 11 for photos taken within 3 seconds of the last one. Adds slight grain in dark areas. |
| Finish photos on the GPU ⚡ | Moves the slowest processing steps from the CPU to the graphics chip, reuses image memory between photos, and starts on the next photo while the previous one is being finished. Works best with 1-2 GB of free memory, see below. |
| Save photos as HEIC ⚡ | Saves smaller files faster with the phone's video encoder. Portraits stay JPEG. |
| Preview of an unfinished photo | Lets the gallery show a photo that is still being processed, see below. |
| Open photos from the lock screen | Opens photos you just took while the phone is locked. Google Photos keeps older ones hidden until you unlock. |
| Quick access controls | Shows brightness and shadow sliders after a tap on the viewfinder. Google built this into 9.6 but kept it hidden. |
| Install next to AGC | Installs as its own app named Camera (Clean). |

### Long series

From the fourth quick photo on, photos may wait to be finished until you stop shooting, so that the camera can keep taking new ones. After a long series, the last ones can take around 25 seconds to be saved. You can turn the screen off meanwhile, but don't swipe the camera away from the recent apps, because photos that are still waiting may be lost.

### Free memory

In a series, the camera needs about 2 GB for itself. "Finish photos on the GPU" also keeps the memory of finished images for about a second, so the next photo can use it again. That only helps if the phone has memory to spare. With little left, Android closes other apps, and a long series can slow down or lose a photo.

On our Pixel 9, Google's on-device AI (the app "Android AICore", `com.google.android.aicore`) was using about 2 GB, and we tested the camera's speed with it turned off. You can do the same in Settings > Apps > Android AICore > Disable. Features that run Gemini Nano on the phone, such as summaries in Recorder, then stop working until you turn it on again.

## Google Photos patches

For Google Photos 8.2.1.1030128190, on by default.

| Patch | What it does |
|---|---|
| Fast HEIC opening | Decodes HEIC photos once, with the phone's video decoder, and makes every size Photos asks for from that picture. |
| Preview of unfinished AGC Clean photos | Shows a photo while the camera is still processing it, instead of a black screen. Needs AGC Clean with "Install next to AGC" on. |
| Skip trash confirmation | Moves photos to the trash without asking first. They can still be restored. |
| MicroG support | Lets the patched app sign in without root, and installs it next to the original. Needs [MicroG](https://github.com/ReVanced/GmsCore) older than 8.0 (`app.revanced.android.gms`). |
| Fix selected account persistence | Keeps the chosen account after a restart. |
| Spoof features | Presents the phone to Google Photos as a Pixel XL, whose backups get unlimited storage. |

Android has a confirmation of its own, "Allow Photos to move this photo to trash?". To stop it, turn on Photos in Settings > Apps > Special app access > Media management apps.

## Use

1. Add `https://github.com/tyanochkuby/agc-clean` to Morphe Manager as a patch source.
2. Patch the original AGC 9.6.19 V5.0 APK, package `com.agc.gcam96`.
3. Choose the look: save any AGC 9.6 config as `Download/AGC.9.6/configs/Natural.agc` and allow the app "All files access". No config is included, because they belong to their authors. "Stock look" removes the menu for changing AGC's settings, so the config is the only way to change them.

## Build

Needs JDK 21 and the Android SDK. The Morphe build plugin downloads the rest.

```sh
./gradlew :patches:buildAndroid   # patches/build/libs/patches-*.mpp
```

The two native libraries are included in `patches/src/main/resources/native`. To rebuild them, install Android NDK 29 and Rust with the `aarch64-linux-android` target, then run `native/build.sh`.

## Layout

- `patches`: the changes to the app.
- `extensions/camera`: Java code that the patches add. `stub` holds the app's own classes to compile against.
- `extensions/photos`: Java code added to Google Photos.
- `extensions/microg`: Java code for signing in through MicroG, from De-Vanced.
- `native/series-frames`: merges fewer frames in a fast series.
- `native/gpu-steps`: the finishing steps in OpenCL, and the hooks that put them in place of the app's own. Each hook checks the code it replaces and does nothing if it differs.

## Credits

"MicroG support", "Fix selected account persistence" and "Spoof features" come from [De-Vanced](https://github.com/RookieEnough/De-Vanced), which builds on the work of [ReVanced](https://gitlab.com/ReVanced/revanced-patches) and Morphe.

## License

[GPLv3](LICENSE), with the additional terms in [NOTICE](NOTICE).

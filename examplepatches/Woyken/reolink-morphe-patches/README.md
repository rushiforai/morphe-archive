# Reolink Morphe patches

Personal [Morphe](https://morphe.software) patches for the Reolink Android app
(`com.mcu.reolink`), built against **4.65.4.20261130** (versionCode 801).

<a href="https://morphe.software/add-source?github=Woyken/reolink-morphe-patches">
  <img src="https://raw.githubusercontent.com/MorpheApp/morphe-patches-template/main/.github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

| Patch | What it does |
| --- | --- |
| **Hide Cloud Events** | Removes the Cloud Events shortcut and its red dot from the live view bottom bar. Cloud recording itself is untouched. |
| **Hide Tap to Talk** | Removes the large Tap to Talk microphone and label from the live view. |
| **Keep awake in PiP** | Sets `keepScreenOn` on the PiP activity layout, so the screen does not time out while the floating window exists. |
| **Fix PiP after lock** | Stops the PiP activity from tearing down its stream on `ACTION_SCREEN_OFF`, and keeps `mIsNeedToGoPreview` true in `onStop()`, so expanding after an unlock reopens the live player instead of dismissing it. |

## Build

Requirements: JDK 17+ (21 works) and the Gradle wrapper included here.

```bash
./gradlew buildAndroid
```

The bundle is written to `patches/build/libs/patches-*.mpp`. Use it with Morphe
Desktop/Manager, or patch the APKM bundle directly:

```bash
java -jar morphe-desktop-*-all.jar patch \
  -p patches/build/libs/patches-1.0.0.mpp \
  reolink-4.65.4.20261130.apkm
```

## Notes

- The patches target the exact version above. The player classes
  (`com.android.bc.*`) are not obfuscated, but other code is, so a new Reolink
  release needs a fresh check.
- Patching changes the APK signature, so Android requires uninstalling the
  official app before installing the patched build. That removes the app's
  local login state; sign in again afterwards.
- The PiP fixes are lifecycle changes; they were compiled and verified in the
  patched dex, but not exercised on a physical phone here.
- Personal use. Not affiliated with or endorsed by Reolink or Morphe.

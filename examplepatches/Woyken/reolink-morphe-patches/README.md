# Woyken Patches

Personal [Morphe](https://morphe.software) patches for Android apps.

<a href="https://morphe.software/add-source?github=Woyken/woyken-morphe-patches">
  <img src="https://raw.githubusercontent.com/MorpheApp/morphe-patches-template/main/.github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Patches

<!-- PATCHES_START -->
> **[v1.3.0](https://github.com/Woyken/woyken-morphe-patches/releases/tag/v1.3.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**8 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

<details>
<summary><b>Phone by Google</b> (<code>com.google.android.dialer</code>) &mdash; 3 patches</summary>

**Supported versions:** `Any version (experimental)`

| Patch | Details |
|---|---|
| **Enable call recording** | Bypasses Phone by Google's country and location gates so the built-in call recorder is offered and usable in any location. This does not upload recordings anywhere; they stay on the device. Recording calls is regulated in many places, so check what is allowed where you live before using it. |
| **Fix cloned DroidGuard crash** | Stops Google Phone clones from crashing with a DroidGuard package-verification SecurityException after starting a call. Use this when patching a renamed/cloned Phone package on a non-rooted device. |
| **Remove call recording announcements** | Replaces the spoken start and stop call-recording announcements with silence. Recording availability and the Record button are unchanged. Recording calls is regulated in many places, so check what is allowed where you live before using it. |

</details>

<details>
<summary><b>Reolink</b> (<code>com.mcu.reolink</code>) &mdash; 5 patches</summary>

**Supported versions:** `4.65.4.20261130`

| Patch | Details |
|---|---|
| **Fix PiP after lock** | Keeps the PiP stream alive when the screen is locked and makes the expand button reopen the live player after unlocking, instead of dismissing the window. |
| **Hide Cloud Events** | Removes the Cloud Events button and its notification dot from the live view bottom bar. Cloud recording itself is untouched; this only removes the shortcut. |
| **Hide Tap to Talk** | Removes the large Tap to Talk microphone and label from the live view. Two-way audio is not otherwise changed. |
| **Hide alarm bell** | Removes the manual-alarm bell button from the PlayerV2 live view top bar. |
| **Keep awake in PiP** | Prevents the screen from timing out while the picture-in-picture window exists. |

</details>

<!-- PATCHES_END -->

## Notes

- **Reolink** patches target the exact version listed above. The player classes
  (`com.android.bc.*`) are not obfuscated, but other code is, so a new Reolink
  release needs a fresh check.
- Patching changes the APK signature, so Android requires uninstalling the
  official app before installing the patched build. That removes the app's
  local login state; sign in again afterwards.
- **Phone by Google**: **Enable call recording** bypasses the country/location
  checks so the built-in recorder is offered, and **Remove call recording
  announcements** silences the start/stop prompts. Recording calls is regulated
  in many places, so check what is allowed where you and the other party are.
  Adapted from [Taknok/revanced-patches](https://github.com/Taknok/revanced-patches)
  and [arandomhooman/hoomans-morphe-patches](https://github.com/arandomhooman/hoomans-morphe-patches)
  (GPL-3.0); see [NOTICE](NOTICE).
- On phones where Google Phone is a system app, patching requires root or
  Morphe's mount option. If you install a cloned package instead, set it as the
  default Phone app in Android settings after installing, disable the stock
  Phone app (otherwise Android may launch its in-call screen too), and include
  **Fix cloned DroidGuard crash**. The clone fix stops DroidGuard's package
  verification from killing the process with `FATAL EXCEPTION: DG` after a call
  starts.

## Build

Requirements: JDK 17+ (21 works) and the Gradle wrapper included here.

```bash
./gradlew buildAndroid
```

The bundle is written to `patches/build/libs/patches-*.mpp`. Use it with Morphe
Desktop/Manager, or patch an APK/APKM bundle directly:

```bash
java -jar morphe-desktop-*-all.jar patch \
  -p patches/build/libs/patches-1.1.0.mpp \
  reolink-4.65.4.20261130.apkm
```

Personal use. Not affiliated with or endorsed by Reolink, Google, or Morphe.

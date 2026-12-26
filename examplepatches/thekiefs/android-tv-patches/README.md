# Android TV Patches

Patch bundle for Android TV apps, built for use with Morphe Manager or Morphe Desktop. Android TV
versions of apps are often ignored by developers and left behind their phone and tablet
counterparts; these patches aim to bring them back to parity with their mobile counterparts. This
project is independent and is not affiliated with Zoom, WhatsApp/Meta, or the Morphe project.

Repository: <https://github.com/thekiefs/android-tv-patches>

<a href="https://morphe.software/add-source?github=thekiefs/android-tv-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Apps and patches

| App | Patches | Target | What it fixes |
|---|---|---|---|
| **Zoom for Home TV** (`us.zoom.tv`) | Unlock on all devices (crash fix)<br>Hide UN-certified label | `6.7.0.9021` (versionCode `269`), `.apks` (`armeabi-v7a`) | Runs on uncertified Android TV devices and stops the silent startup crash after re-signing; hides the "UN-certified" status label on the home screen and in meetings. |
| **WhatsApp** (`com.whatsapp`) | Enable USB camera in video calls<br>Show WhatsApp banner on Android TV<br>Show button focus on contact actions<br>Use landscape in calls | `2.27.1.71` (versionCode `270107149`), `.apk` (`arm64-v8a` on the test SHIELD) | Uses an external USB camera in video calls through Camera2, adds a WhatsApp logo banner plus an Android TV launcher entry so the app appears on the Android TV home screen with its banner, adds a D-pad focus highlight to the contact screen action tiles, and keeps the call screen in landscape so calls fill the TV width. Target is marked experimental until the TV launcher/banner is verified on-device. |

### Notes

- **Zoom for Home TV:** no camera-specific patch is needed. Once Android's camera service exposes a
  USB camera, Zoom opens it through the standard Camera2 path.
- **WhatsApp:** requires the normal `CAMERA` permission (and `RECORD_AUDIO` for calls). The USB
  camera patch is verified on a SHIELD; the TV banner patch is pending an on-device visual check.
- **USB cameras:** if a UVC camera is not detected, check `adb shell dumpsys media.camera` first.
  Unplugging and replugging the camera, or rebooting the TV, can restore a camera that Android is no
  longer exposing. A patch cannot rebind kernel drivers without root.

## Building

Requires JDK 21.

```sh
./gradlew buildAndroid
```

Output: `patches/build/libs/patches-*.mpp`

`buildAndroid` also runs `checkAndroidApi`, which verifies the bundle only uses Android APIs.

Apply the `.mpp` with Morphe Desktop, or load it like any other local patch bundle. Each patch only
supports the exact app builds listed above.

## Verification

Validated with Morphe Patcher 2.9.0 (`validate = true`) against the supported app versions and
tested on an NVIDIA SHIELD:

- **Zoom for Home TV 6.7.0.9021:** launches on an uncertified SHIELD without the startup kill, the
  `UN-certified` label is hidden, and the Logitech BRIO camera preview works.
- **WhatsApp 2.27.1.71:** the USB camera patch is verified on-device (video calls open the Logitech
  BRIO with live preview), and the contact-screen focus highlight and landscape call patches are
  verified on-device. The TV banner patch adds a 320x180 WhatsApp logo drawable and sets
  `android:banner` on the application; its on-device visual check is pending.

## License

Licensed under the [GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE) for the upstream
project name restriction.

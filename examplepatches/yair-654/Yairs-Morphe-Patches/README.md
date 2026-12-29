# Yair's Morphe Patches

My [Morphe](https://morphe.software) patches for the apps I use. Add this source to Morphe Manager once, and patches for
more apps show up in it when I add them.

<a href="https://morphe.software/add-source?github=yair-654/yairs-morphe-patches">
  <img src="assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Or add it by hand in Morphe Manager: Sources, +, and enter `https://github.com/yair-654/yairs-morphe-patches`

## Apps

| App | Version | What the patches do |
|---|---|---|
| [RunCam](#runcam) | 1.0.9 | No Google, no location, no internet |

## RunCam

For the RunCam app (`com.runcam.runcam`), version 1.0.9. Tested with the **Helmetcam2**. The Scope Cam 2S should work too,
but I haven't tested it yet.

| Patch | What it does |
|---|---|
| **Remove Google** | Removes the Play Store license check, which runs every time the original app opens, and the built-in Google code. Required: a patched app doesn't open without it. |
| **Connect without location** | Removes the location permission. The camera is recognized by its address instead of the Wi-Fi name. |
| **Remove unused permissions** | Removes access to the phone's camera and to system settings, which the app never uses. |
| **Block online content** | RunCam doesn't connect to the internet. Facebook, Instagram, YouTube, Play Store and email links open in other apps, only after you confirm. "Like us on Facebook" in Profile becomes "Privacy patches", which lists the changes. |

### Installing

1. Get RunCam 1.0.9 as a bundle (`.apkm`, `.apks` or `.xapk`).
2. Uninstall the original app. A patched app is signed with your own key, so it can't replace it.
3. Patch it in Morphe Manager with all four patches, and install.
4. Allow **Nearby devices**. Helmetcam2 needs Android 12 or newer.

**Keep the Network permission on** (GrapheneOS has a switch for it). RunCam doesn't connect to the internet, but Android
requires it for any connection, even to your camera over Wi-Fi.

### Connecting a Helmetcam2

1. Turn on Wi-Fi and Bluetooth on your phone, then turn on the camera and connect in the app.
2. The camera turns its Wi-Fi on, and Android asks to connect to it. Tap the camera.
3. If Android doesn't find it, search again, or join the camera in Wi-Fi settings. The app shows the name and password,
   and continues by itself once the phone is on the camera's Wi-Fi.

**With a VPN:** exclude RunCam in your VPN app, or Android won't let it reach the camera. If RunCam is already excluded
and is still blocked, remove it from the list and add it again. That can also be needed after you reinstall it.

**Still not connecting?** Profile > More services > Privacy patches has a connection log at the bottom. It's never sent
anywhere. You can copy it into a [bug report](https://github.com/yair-654/yairs-morphe-patches/issues), but it lists the
names of Bluetooth devices around you, so remove any you don't want to share.

### Known limits

- With a Scope Cam 2S, a home router that uses 192.168.1.1 can look like the camera while the camera is off.
- The demo video in the app doesn't play.

## Building

```
./gradlew buildAndroid
```

You need JDK 21 and the Android SDK. The patches end up in `patches/build/libs/`.

Each app has its own folder in `patches/src/main/kotlin/app/yair/patches/`, and in `extensions/` for the code that is
added to the app. Publishing a release on GitHub with a tag like `v1.5.0` builds the patches and attaches them to it.

## Credits

Built on [Morphe](https://github.com/MorpheApp)'s patcher and patches template. This project isn't made by Morphe or
RunCam.

## License

[GPL-3.0](LICENSE), with Morphe's [notice](NOTICE).

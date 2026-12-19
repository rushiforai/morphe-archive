# Senator Patches

Morphe patches by Senator.

## ❓ About

Patches that let Google Clock sync alarms between a phone and a Wear OS watch that is not a Pixel Watch.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/senatorhaa/morphe-patches

<a href="https://morphe.software/add-source?github=senatorhaa/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Clock alarm sync

Google Clock only syncs alarms between a phone and a Pixel Watch. These patches make a copy of the phone Clock and of the Wear OS Clock, both with the package name `dev.senatorhaa.clocksync`. The two copies sync alarms with each other, also with a watch that is not a Pixel Watch.

The approach is based on [liongalahad/pixel-watch-alarm-sync](https://github.com/liongalahad/pixel-watch-alarm-sync) (no code was copied; the patches are written against the Morphe API).

| Patch | App | What it does |
|---|---|---|
| Change package name | Phone and watch | Changes the package name to `dev.senatorhaa.clocksync`, so on the phone the app installs next to the stock Clock. |
| Allow non-Pixel watches | Watch | Lets the app install and start on any Wear OS watch, and turns on alarm sync there. |

Known issue: in the patched phone app, city search in the world clock shows "Go online for more cities".

### Tested with

- Phone: Pixel 10 Pro XL, Clock `9.3 (1033234942)` (version code 76133281), the APKM bundle from APKMirror.
- Watch: OnePlus Watch 4 (Wear OS 6), Clock for Wear OS `6.12.195.877790408` (version code 60326770, armeabi-v7a APK).

The phone app requires Pixel phone features, so the patched phone app only installs on Pixel phones.

### Sign both apps with the same key

The phone and the watch app only see each other when both have the same package name and the same signing certificate. Morphe signs every patched app with a keystore, so patch both apps with the same one:

- Patch both apps in the same Morphe Manager, or both in the same Morphe Desktop install. Each keeps one keystore and reuses it.
- To use Morphe Manager for one app and Morphe Desktop for the other, move the keystore. Morphe Manager imports and exports it under Settings > Advanced. Morphe Desktop exports it under Settings > Signing > Export.
- Without `--keystore`, the CLI signs with the keystore configured in Morphe Desktop (export it from Settings > Signing). To be sure both runs use the same key, pass the same keystore file to both. The file must already exist. If it needs a password or an alias other than the default, add `--keystore-password`, `--keystore-entry-alias` and `--keystore-entry-password`.

  ```
  java -jar morphe-desktop-*-all.jar patch -p patches-*.mpp --keystore clock-sync.keystore -o clock-phone-patched.apk clock-phone.apkm
  java -jar morphe-desktop-*-all.jar patch -p patches-*.mpp --keystore clock-sync.keystore -o clock-watch-patched.apk clock-watch.apk
  ```

To check, run `apksigner verify --print-certs` on both patched APKs. The `SHA-256 digest` lines must be the same.

### Install

1. If an older patched copy of Clock with another package name is installed, uninstall it on both devices. Its alarms are not moved to the new app.
2. Phone: `adb -s PHONE_SERIAL install clock-phone-patched.apk`.
3. Watch: under Developer options, turn on ADB debugging and Wireless debugging. Pair with `adb pair WATCH_IP:PAIR_PORT`, connect with `adb connect WATCH_IP:CONNECT_PORT`, then run `adb -s WATCH_SERIAL install clock-watch-patched.apk`.
4. Open the patched Clock on both devices and allow notifications. If the watch app never asks, run `adb -s WATCH_SERIAL shell pm grant dev.senatorhaa.clocksync android.permission.POST_NOTIFICATIONS`.
5. In the patched phone Clock, open Settings > Alarms > Alarm sync, select the watch and confirm.

On the phone the stock Clock stays installed and keeps its own alarms. To stop them, delete them in the stock app or disable it with `adb -s PHONE_SERIAL shell pm disable-user --user 0 com.google.android.deskclock` (undo with `pm enable`).

### Build the Wear OS app from a script

`scripts/build-wear-apk.sh STOCK_WATCH_APK OUTPUT_DIR` patches a Clock for Wear OS APK you already have and signs it with your keystore. It first checks that the file is exactly the tested build (6.12.195.877790408) and refuses anything else. It never downloads an APK.

```
MORPHE_CLI_JAR=path/to/morphe-desktop.jar CLOCK_KEYSTORE=path/to/clock.keystore \
  scripts/build-wear-apk.sh watch-6.12.195.apk out
```

Use the same keystore that signs the phone app. `scripts/build-wear-apk.sh --check-update` reads the public release feed and tells you if a newer Wear OS build exists. The patches are only tested against 6.12.195.877790408, and Google renames internal classes between builds, so a newer build needs a check first.

No patched Google APK is distributed from this repo.

### Known limits

- The stock Clock for Wear OS does not install on a watch that is not a Pixel Watch, so there the patched app is the only Clock. On the phone, the stock and the patched Clock work side by side.
- Some names in the apps still use the stock package name. The scripts this approach is based on left them the same way:
  - On the watch, the `taskAffinity` of the launcher activities (`com.google.android.deskclock.*_LAUNCHER`).
  - On the watch, the retail mode tiles, which open activities of the stock package `com.google.android.deskclock`.
  - Intent action names and phenotype meta-data names.
  - On the phone, the intent filter host `com.google.android.deskclock` and the URI `content://com.google.android.deskclock/instances`.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/senatorhaa/morphe-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**3 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Clock**](PATCHES.md#clock-comgoogleandroiddeskclock) | 1 | `9.3 (1033234942)` | [`com.google.android.deskclock`](https://play.google.com/store/apps/details?id=com.google.android.deskclock) |
| 2 | [**Clock (Wear OS)**](PATCHES.md#clock-wear-os-comgoogleandroiddeskclock) | 2 | `6.12.195.877790408` | [`com.google.android.deskclock`](https://play.google.com/store/apps/details?id=com.google.android.deskclock) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Senator Patches are licensed under the [GNU General Public License v3.0](LICENSE)

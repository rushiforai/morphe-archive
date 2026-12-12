# Ekşi Morphe

Morphe patch source for Ekşi Sözlük.

## Patches

- **Hide ads**: removes Ekşi Sözlük ad placements, including Ekşi Şeyler recommendations, and disables ad loading.
- **Open external links in browser**: opens external web links in the default browser instead of a Chrome Custom Tab. Instagram, Facebook, X, and YouTube links still open in their apps if the apps are installed.
- **Relative entry timestamps**: shows the age of entries younger than 48 hours next to the entry date, for example `21.11.2026 11:12 · 12 sa 3 dk`.

## Supported App

- Package: `com.eksiteknoloji.eksisozluk`
- Version: `2.5.2` (patch bundle 0.1.8). Older bundles support older app versions.
- APK type: regular APK

## Morphe Manager Source

[![Add this source to Morphe](assets/add-button.png)](https://morphe.software/add-source?github=HvQ%2Feksi-morphe&name=Ek%C5%9Fi%20Morphe)

[Add this source to Morphe](https://morphe.software/add-source?github=HvQ%2Feksi-morphe&name=Ek%C5%9Fi%20Morphe)

Open the link on your Android device and tap **Open in Morphe**.

Manual source URL:

```text
https://raw.githubusercontent.com/HvQ/eksi-morphe/main/patches-bundle.json
```

Then select the original Ekşi Sözlük APK and apply either patch, or both.

## Local Build

This repo uses the published Morphe Gradle plugin and libraries. You need JDK 17 or later.

```powershell
git clone https://github.com/HvQ/eksi-morphe.git
cd eksi-morphe
.\gradlew.bat --no-parallel :patches:buildAndroid :patches:generatePatchesList
```

The generated patch bundle is written to `patches/build/libs/patches-<version>.mpp`.

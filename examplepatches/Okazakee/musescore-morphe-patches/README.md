# MuseScore patches

Morphe patch bundle for **MuseScore: sheet music** (`com.musescore.playerlite`).

| Patch | What it does | Default |
|---|---|---|
| **Unlock Pro** | Grants the Pro/PRO+ entitlement locally at launch using the app's own `devSubscription=pro` engineer launch argument | on |
| **Bypass PairIP** | Skips the PairIP app-signature and Play licensing checks so a re-signed APK can start | on |

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.0.0](https://github.com/Okazakee/musescore-morphe-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;2 patches total
<details open>
<summary>📦 MuseScore: sheet music&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 2.14.61 |
| :---: |
| Verified 2026-12-14 · vc2701843 · XAPK arm64-v8a |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass PairIP](#bypass-pairip) | Skips the PairIP app-signature and Play licensing checks so a re-signed APK can start. |  |
| [Unlock Pro](#unlock-pro) | Grants Pro/PRO+ locally at launch through the app's own devSubscription launch argument. |  |

</details>

<!-- PATCHES_END -->

## Compatibility

| App | Package | Version | Notes |
|---|---|---|---|
| MuseScore: sheet music | `com.musescore.playerlite` | 2.14.61 (vc 2701843) | Verified 2026-12-14 · arm64-v8a |

The app ships as an App Bundle (base APK + arm64-v8a split). Patch a
split-merged/universal APK (APKEditor merge of the XAPK), not the bare base.

## How it works

**Unlock Pro** — the JS bundle reads `LaunchArguments.value().devSubscription`
once at startup and, for a known plan, dispatches the same grant the hidden
Engineer menu (About screen → long-press "© 2017 Musescore BVBA") performs:
it fills `isPro`, `isHadProAccess`, `currentSubscriptionProductId` and
`currentSubscriptionProInfo`, and is re-applied after every access-rights sync.
The patch injects `devSubscription=pro` into the native launch-attribute map
(`com.reactnativelauncharguments.LaunchArgumentsModule.parseIntentExtras`),
which is the programmatic equivalent of
`adb shell am start ... --es devSubscription pro`.

Client-side only: content the server authorises per account (official scores,
downloads) is not affected.

**Bypass PairIP** — the manifest Application is `com.pairip.application.Application`.
Its `attachBaseContext` calls `SignatureCheck.verifyIntegrity` (throws on a
non-stock certificate) and `LicenseClient.checkLicense` (Play licensing). Both
are no-op'ed with an early return. The PairIP VM payload (`StartupLauncher`) is
never launched by this app and is left untouched.

## Usage

Add this repository as a patch source in Morphe Manager:

```
https://github.com/Okazakee/musescore-morphe-patches
```

Then patch a MuseScore 2.14.61 universal APK. The output is signed with your own
key, so uninstall the Play build first.

## Build

```bash
export GITHUB_ACTOR=<user> GITHUB_TOKEN=<token with read:packages>
./gradlew :patches:buildAndroid          # patches/build/libs/patches-*.mpp
./gradlew generatePatchesList            # patches-list.json
```

Requires JDK 21 and the Android SDK (`local.properties` → `sdk.dir`).

## License

GPL-3.0-only. Patches are provided as-is for personal use on your own devices.

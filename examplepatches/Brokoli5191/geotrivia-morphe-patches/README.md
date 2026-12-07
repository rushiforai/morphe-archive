# Geotrivia Morphe Patches

Morphe-compatible patches for the Android release of **Geotrivia** (`com.geotrivia`).

These patches are applied on-device to the original Play Store APK. They do **not**
contain or distribute the app itself.

## Patches

| Patch | What it does | Important limitation |
|---|---|---|
| **Disable PairIP license check** | Stops Google's PairIP license validation. Required for any re-signed/sideloaded build. | This is the only PairIP bypass. It does not unlock anything by itself. |
| **Unlock Geotrivia Pro (client-side)** | Forces the local Pro state, including guest sessions, so ads and the Pro banner/purchase prompt are gone. Also removes the **Geotrivia Pro** and **Restore purchases** rows from Settings. | The archive is **server-side**. This patch does **not** fake ad rewards, purchases or server proofs. Archived puzzles can still return HTTP 403 unless the account has a real server-side Pro entitlement. |
| **Restore archive video button** | Makes the normal rewarded-video unlock action the primary archive button when the server archive proof is unavailable. The extra undertext is removed. | Requires a real rewarded video. It does not fake an ad completion or bypass the server check. |
| **Ad privacy: auto-decline consent** | Skips the UMP consent form and reports every consent and legitimate-interest choice as off. | Ads stay enabled and are requested as non-personalized. |
| **Pro + rewarded ads** | Keeps local Pro but enables the ad stack so rewarded archive videos can load. | Gives up the ad-free part of Pro; banners/interstitials may appear. Combine with the ad privacy patch for non-personalized ads. |
| **AMOLED dark background** | Changes the dark-mode canvas background to pure black. | Only affects dark mode; cards, text and accents keep their colors. Disabled by default. |
| **Remove randomize button** | Removes the randomize button from the game action row; the archive button expands into the freed space. | Disabled by default. |
| **Hide game action buttons** | Removes the complete randomize/archive action row below every home-screen game tile. | Disabled by default. The game cards remain playable. |
| **Material You icon** | Uses the original blue ocean as the transparent background area and the green land/face as the themed foreground symbol. The launcher supplies the actual Material You background color, so nothing is hardcoded to gray. | The normal colored icon is unchanged. Only affects launchers with Material You themed icons enabled. Disabled by default. |

### Why the archive is still limited

Geotrivia validates archived daily games on `geotrivia.com`. A client-side patch
cannot change that response. The patch description in Morphe Manager says so as
well, so users are not misled.

The normal per-puzzle ad unlock and the normal purchase flow are left intact.
No ad completion, receipt or server response is forged.

## Usage

1. Install [Morphe Manager](https://morphe.software).
2. Add this repository as a patch source
   ([Brokoli5191/geotrivia-morphe-patches](https://github.com/Brokoli5191/geotrivia-morphe-patches)),
   or import a locally built `.mpp` file.
3. Select the original Geotrivia APK (or a split bundle such as `.apks`, `.apkm`
   or `.xapk`; Morphe Manager merges split bundles).
4. Apply **Disable PairIP license check** and **Unlock Geotrivia Pro**.
5. Install the patched APK.

> The patched APK is signed with a different certificate than the Play Store
> build. Android will therefore not install it over the Play Store version.
> Uninstall the Play Store version first. Local app data may be lost.

## Building

Prerequisites:

- JDK 21
- A GitHub personal access token with `read:packages` for the Morphe Gradle
  plugin registry

Set the credentials for this shell only:

```bash
export GITHUB_ACTOR="your-github-username"
export GITHUB_TOKEN="your-token"
```

Then build:

```bash
./gradlew buildAndroid
```

The patch bundle is written to:

```text
patches/build/libs/patches-*.mpp
```

Apply it locally with Morphe Desktop or import it into Morphe Manager.

## Release signing

Signed bundles let Morphe Manager detect a modified or swapped release.

```bash
./gradlew generateSigningKey
```

- Commit `morphe-signing.pub`.
- Never commit `morphe-signing.key`.
- Add the private key as the `MORPHE_SIGNING_KEY` GitHub Actions secret.

The included release workflow uses semantic-release. Do not edit generated
files such as `patches-list.json`, `patches-bundle.json` or `CHANGELOG.md` by
hand.

## Development notes

- Target version: Geotrivia `3.3.1` (versionCode `42`).
- PairIP patch point: `com.pairip.licensecheck.LicenseClient`.
- Pro patch point: `com.revenuecat.purchases.hybridcommon.mappers.EntitlementInfosMapperKt.map`.
- The Pro patch uses extension code in `extensions/extension`.
- Add new app versions to `COMPATIBILITY_GEOTRIVIA` only after testing them.

## License

GPL-3.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

This project is not affiliated with Morphe, Google, RevenueCat or Geotrivia.
Only patch APKs you are allowed to modify.

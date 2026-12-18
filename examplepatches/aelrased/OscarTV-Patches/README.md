# Oscar TV Patches

Morphe patches for **Oscar TV** (`com.drama.mp4`) — mobile and SmartTV builds.

## Patches

- **Oscar TV: TDM guard bypass + no ads** — for Oscar TV `1.1.7` (phone)
  - Bypasses the "unofficial TDM player" guard and fakes the TDM entitlement locally, so the modified TDM player can be used for playback.
  - Skips the server entitlement sync.
  - Removes all ads: banner/native, interstitial, rewarded, app-open, and house campaigns.
- **Oscar TV SmartTV: TDM guard bypass + no ads** — for Oscar TV `1.1.7-tv` (Android TV)
  - Same modifications adapted to the SmartTV build, which has no AdMob SDK (house ads only).

## How to use

Add this repository as a patch source in Morphe Manager:

```
https://github.com/USER/OscarTV-Patches
```

Replace `USER` with your GitHub username, or open:

```
https://morphe.software/add-source?github=USER/OscarTV-Patches
```

Then apply the patch matching your APK version (phone `1.1.7` or TV `1.1.7-tv`).

## Building locally

```shell
./gradlew buildAndroid
```

The built patch bundle is created at `patches/build/libs/patches-*.mpp`.
GitHub Actions also builds and publishes it automatically on every release.

## License

GPLv3 (see LICENSE).

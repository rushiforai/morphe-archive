# IPTV Morphe Patches

Custom Morphe patches for **IPTV Pro Stream Player** (`com.iptvprostreamplayer.v1`).

The patches unlock the Pro subscription locally by bypassing the Firebase `subscription_needed` flag and forcing the RevenueCat `pro` entitlement to active. They work fully offline, with no server validation. A Play Store install-check bypass is also provided as a direct APK (`patched-signed.apk`).

For supported app versions, their verification status, and the full release history, see [COMPATIBILITY.md](COMPATIBILITY.md). Morphe Manager only offers the versions declared in the bundle and refuses anything else.

## Usage

[Add these patches to Morphe](https://morphe.software/add-source?github=Okazakee/iptv-morphe-patches).

In Morphe Manager, add the source `Okazakee/iptv-morphe-patches`, select **Unlock Pro (IPTV)**, and patch your APK. For the Play Store sideload bypass, use the direct `patched-signed.apk` (25M, verified on Pixel_9_Pro Play Store).

## Patches

<!-- PATCHES_START EXPANDED -->
> **[v1.4.0](https://github.com/Okazakee/iptv-morphe-patches/releases/tag/v1.4.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;2 patches total
<details open>
<summary>📦 IPTV Pro Stream Player&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.2.7 | 2.7.17 | 2.7.21 | 2.7.24 | 2.7.27 | 2.7.28 |
| :---: | :---: | :---: | :---: | :---: | :---: |
| Older target · pre-2.7.21 | Older target · pre-2.7.21 | Verified 2026-10-19 · vc204 | Verified 2026-10-27 · vc207 | Verified 2026-11-26 · vc210 | Verified 2026-11-26 · vc211 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Pro (IPTV)](#unlock-pro-iptv) | Deactivates subscription_needed, forces the pro entitlement active, and spoofs Google Play for app-internal installer-source checks. |  |

</details>

<details open>
<summary>📦 IPTV Pro Stream Player (FR)&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 2.7.21 | 2.7.24 | 2.7.28 |
| :---: | :---: | :---: |
| Verified 2026-10-19 · vc204 | Verified 2026-10-27 · vc207 | Verified 2026-11-26 · vc211 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Pro (IPTV)](#unlock-pro-iptv) | Deactivates subscription_needed, forces the pro entitlement active, and spoofs Google Play for app-internal installer-source checks. |  |

</details>

<!-- PATCHES_END -->

## Building locally

- Run `./gradlew buildAndroid`.
- The built patches `.mpp` file is in `patches/build/libs/patches-*.mpp`.
- Patch the `.mpp` file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop) like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## License

IPTV Morphe Patches are licensed under the [GNU General Public License v3.0](LICENSE).

# 👋🧩 Morphe Patches template

Template repository for Morphe Patches.

## ❓ About

Patches for apps I like.

<!-- TODO: Update this about section with a brief introduction/summary about this repo and what it offers. -->

### How to use these patches

Click here to add these patches to Morphe: https://morphe.software/add-source?github=the-nelsonator/custom-morphe-patches

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.3.0](https://github.com/the-nelsonator/custom-morphe-patches/releases/tag/v1.3.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;4 patches total
<details open>
<summary>📦 Boost for Reddit&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.14.4 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Clone Boost for Reddit](#clone-boost-for-reddit) | Changes the package name so Boost can be installed alongside another copy. Unlike the generic "Clone app" patch, this also fixes settings links, the launcher icon picker, and Patcheddit's OAuth settings, which all hardcode the original package name. Do not use together with "Clone app". | • Package name |

</details>

<details open>
<summary>📦 X&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 12.46.1-prod.01 | 12.43.0-prod.01 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable immersive video auto-zoom](#disable-immersive-video-auto-zoom) | Shows portrait videos in the full-screen viewer fitted to the screen instead of automatically zooming in and cropping the edges. Pinch to zoom is unaffected. |  |
| [Extended download filename tokens](#extended-download-filename-tokens) | Requires piko's download patches. Adds {mediaName} (media file name) and {uploadDate} (yyyy.MM.dd UTC) tokens to the download filename template, keeps literal text such as brackets and spaces, and skips the _N suffix when {mediaName} is used. |  |

</details>

<details open>
<summary>📦 Reddit&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 2026.24.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide suspended account banner](#hide-suspended-account-banner) | Hides the red suspended/locked account banner on the Home and Inbox screens. |  |

</details>

<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

UserXYZ Patches are licensed under the [GNU General Public License v3.0](LICENSE)

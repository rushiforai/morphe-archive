# 🧩 Ray's Patches

A Morphe patch bundle for **LINE**, **YouTube**, **Lose Weight App for Men** and **Ricoh Smart
Device Connector**. It replaces UI icons with **Microsoft Fluent** icons, mutes workout sound
effects, and can suppress an unnecessary permission warning.

## Custom icons mod (LINE)

It replaces **203 LINE drawables**:

- bottom tab bar and Timeline tabs
- top bars and headers of the main tabs
- Chats and Friends headers, including the plus menu
- Settings rows
- Home services, feed controls and AI summary

The patch keeps LINE's own colour values, so light and dark themes, pressed states and the red
"new" dot keep working. Account and brand marks (Apple, Google, PayPay, LINE Premium) and composed
buttons are left unchanged.

**Supported LINE versions:** 26.14.0, 26.15.1, 26.16.0.

## Custom icons mod (YouTube)

It replaces **520 YouTube drawables**: the bottom bar, top bar, player controls, and the common
create, share, like, download, caption and volume actions. YouTube stores many of these as
PNG/WebP files in the density folders; the patch deletes those and adds a vector with the same
resource name, so the references and layouts stay unchanged. Brand, illustration and thumbnail
assets are left alone.

**Supported YouTube version:** 21.30.216.

## Remove sound effects (Lose Weight App for Men)

Mutes the workout cheer and countdown cues. The app's music, video and voice guidance are
unchanged.

**Supported version:** 2.4.37.

## Suppress permission warning (Ricoh Smart Device Connector)

Stops the "This app is currently not permitted to use all of this smart device's functions"
dialog from appearing on the MFP screen. The app's permission checks are bypassed only for that
warning; the app's own functions are unchanged.

**Supported version:** 3.17.0.

## Patches list

<!-- PATCHES_START EXPANDED -->
> **[v3.18.0](https://github.com/ray1997/morphe-patches/releases/tag/v3.18.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;6 patches total
<details open>
<summary>📦 LINE&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 26.14.0 | 26.15.1 | 26.16.0 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Custom icons mod](#custom-icons-mod) | Replaces 203 LINE drawables (tab bar, top bars, Chats and Friends headers, Settings rows and Home) with Microsoft Fluent icons. Colours follow LINE's light and dark themes. Account and brand logos stay unchanged. |  |

</details>

<details open>
<summary>📦 YouTube&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 21.30.216 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Custom icons mod (YouTube)](#custom-icons-mod-youtube) | Replaces YouTube's bottom bar, top bar, player controls and common action icons with Microsoft Fluent icons. PNG-only icons are rebuilt as vectors with the same resource name. Brand, illustration and thumbnail assets stay unchanged. |  |

</details>

<details open>
<summary>📦 Ricoh Smart Device Connector&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 3.17.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide RICOH Smart Integration](#hide-ricoh-smart-integration) | Removes the RICOH Smart Integration tile from the home menu, the MFP top-menu item lists and the sign-up suggestion in Other settings. |  |
| [Suppress permission warning](#suppress-permission-warning) | Stops the "not permitted to use all of this smart device's functions" dialog from appearing on the MFP screen. |  |
| [Use file-based Backup / Restore](#use-file-based-backup-restore) | Opens the app's own file-based Backup / Restore screen instead of the RICOH Smart Integration cloud Backup Settings and Restore Settings pages. |  |

</details>

<details open>
<summary>📦 Lose Weight App for Men&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 2.4.37 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Remove sound effects](#remove-sound-effects) | Mutes the workout cheer and countdown cues. Music, video and voice guidance are unchanged. |  |

</details>

<!-- PATCHES_END -->

## Install

Download `patches-3.14.0.mpp` from the [latest release](https://github.com/ray1997/morphe-patches/releases/latest).

**Morphe Manager:** add this repository as a patch source, or import the `.mpp` file directly.

- Add source: <https://morphe.software/add-source?github=ray1997/morphe-patches>
- Repository: <https://github.com/ray1997/morphe-patches>

**Morphe CLI:**

```bash
java -jar morphe-desktop-*-all.jar patch \
  -p patches-3.14.0.mpp \
  -e "Custom icons mod" \
  -o LINE-icons.apk \
  /path/to/LINE.apkm
```

## Build

The Morphe libraries come from GitHub Packages. Use a classic PAT with `read:packages`:

```bash
./gradlew :patches:buildAndroid -Pgpr.user=<user> -Pgpr.key=<token>
```

The bundle is written to `patches/build/libs/patches-*.mpp`.

## Verify

Apply the bundle to the pinned LINE APK before shipping a change:

```bash
java -jar morphe-desktop-*-all.jar patch \
  -p patches/build/libs/patches-*.mpp \
  --exclusive -e "Custom icons mod" \
  -o work/patched.apk \
  /path/to/LINE.apkm
```

The log must show `203 resource files` for LINE or `520 resource files` for YouTube. Decode the patched APK and check the drawables that the
change touched.

## License and credits

- Ray's Patches: [GNU General Public License v3.0](LICENSE).
- [Morphe](https://github.com/MorpheApp) supplies the patching framework.
- The icons come from [Microsoft Fluent UI System Icons](https://github.com/microsoft/fluentui-system-icons),
  Copyright (c) Microsoft Corporation, MIT License. The licence is included at
  `patches/src/main/resources/fluent-icons/LICENSE`.
- LINE is a trademark of LY Corporation. This project has no connection to LINE or LY Corporation.

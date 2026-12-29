# Google Drive patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/JoFSlash/morphe-patches/total)](https://github.com/JoFSlash/morphe-patches/releases)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for [Google Drive](https://play.google.com/store/apps/details?id=com.google.android.apps.docs), applied with
[Morphe](https://morphe.software). The patched app is installed next to the official Drive and signs in through
MicroG-RE.

Works with Google Drive <!-- VERSIONS_START -->2.26.492.0.all.alldpi<!-- VERSIONS_END --> on Android 12L or newer.
No root needed.

- **Opens on your files:** always the Files tab, or another one you choose.
- **Black theme:** a pure black background in the dark theme (off by default).
- **App lock:** asks for your fingerprint or the phone's PIN (off by default).
- **Fewer promos:** no Google One banners, Get more storage button or pop-ups; Gemini can be hidden too.
- **Tidier:** the scan button and the tabs you don't use can be hidden.

More storage and paid Google One or Gemini features are not part of these patches: Google's servers decide about
those.

## Before you install

- **Install MicroG-RE first.** Get [MicroG-RE](https://github.com/MorpheApp/MicroG-RE) 8.0 or newer (`app.morphe.android.gms`) and
  add your Google account in it. The patched Drive uses the accounts in MicroG-RE, not the phone's.
- **The official Drive stays.** It is a system app on most phones and can't be replaced, so the patched app has its
  own package name and is called Drive Clone.
- **Both apps work on the same files.** What you delete in one is gone in the other too.
- **Links open in the official app.** Android opens `drive.google.com` links in the official Drive.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software), and MicroG-RE with your account.
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone, or add
   `https://github.com/JoFSlash/morphe-patches` under sources in Morphe Manager.
3. Download a supported version as an APKM file from
   [APKMirror](https://www.apkmirror.com/apk/google-inc/drive/), pick it in Morphe Manager, then pick the patches.
4. Tap Install. Android asks you to allow Morphe Manager to install unknown apps.

## Patches

<!-- PATCHES_START -->
Version 1.19.0, 11 patches. Supported Google Drive versions: 2.26.492.0.all.alldpi.

<details>
<summary><b>App</b> (3)</summary>

Signing in, the tab Drive opens on and how it looks.

| Patch | Default | What it does |
| --- | --- | --- |
| Black theme | off | Makes the background and the file list pure black instead of dark gray in the dark theme, which saves battery on OLED screens. Buttons and menus keep their colors. |
| GmsCore support | on | Installs the patched app next to the official Drive, which can't be replaced because it is a system app on most phones, and signs in through MicroG-RE instead of Google Play services. Needs MicroG-RE installed, with your Google account added to it. The patched app doesn't work without this patch. Options: App name. |
| Start tab | on | Always opens Drive on the Files tab, instead of the tab that was open last (Home at first). Another tab can be chosen in the patch's options. Options: Tab. |

</details>

<details>
<summary><b>Layout</b> (3)</summary>

Buttons and tabs you don't use.

| Patch | Default | What it does |
| --- | --- | --- |
| Hide Get more storage | on | Hides the Get more storage button in the side menu. How much space is used stays. |
| Hide scan button | off | Hides the camera button above the + button. Scanning stays in the + menu. |
| Hide tabs | off | Hides the Home and Starred tabs in the bottom bar. Which tabs are hidden can be changed in the patch's options; Files always stays. Options: Hide Home, Hide Starred, Hide Shared. |

</details>

<details>
<summary><b>Ads and promos</b> (3)</summary>

Google One banners, pop-ups and Gemini.

| Patch | Default | What it does |
| --- | --- | --- |
| Hide Gemini | off | Hides Ask Gemini, summaries and Gemini's other features, as in accounts that don't have them. |
| Hide Google One banners | on | Hides the Google One banners about storage above the file lists. Drive's side menu still shows how much space is used. |
| Hide promos | on | Hides the pop-ups and tips about Drive's features, requests to rate the app and reminders to update it. |

</details>

<details>
<summary><b>Privacy</b> (2)</summary>

A lock for the app and fewer permissions.

| Patch | Default | What it does |
| --- | --- | --- |
| App lock | off | Asks for your fingerprint, face or the phone's PIN when Drive is opened, and hides it in the recent apps' preview on Android 13 or newer. Only locks this app: the official Drive and Android's file picker still show the files. Options: Lock again. |
| Remove unneeded permissions | off | Removes access to the phone's contacts and to Gmail's data. Sharing doesn't suggest people from the phone's contacts any more. |

</details>
<!-- PATCHES_END -->

## FAQ

**What works?**
Tried on a phone: signing in, the file list, image preview, upload, download, offline files and the bin. Scanning,
sharing, notifications and opening files in Docs, Sheets and Slides aren't tried yet.

**Something doesn't work.**
Please [open an issue](https://github.com/JoFSlash/morphe-patches/issues/new?template=bug_report.yml) with the
app's version, and leave out your name, file names and any personal details.

## License

[GPLv3](../../LICENSE). Google Drive is a trademark of Google LLC. This project isn't affiliated with Google or
Morphe.

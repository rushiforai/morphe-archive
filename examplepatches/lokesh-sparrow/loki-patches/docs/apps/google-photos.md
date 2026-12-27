<!-- HEADER_START -->
# <img src="../../assets/icons/com.google.android.apps.photos.png" width="36" height="36" align="top" alt=""> Google Photos

![version](https://img.shields.io/badge/version-8.4.0.1038368332-2563eb?style=for-the-badge&labelColor=0d1117) ![patches](https://img.shields.io/badge/patches-8-14b8a6?style=for-the-badge&labelColor=0d1117) ![file](https://img.shields.io/badge/file-APKM%20%28Android%208%2B%29-0ea5e9?style=for-the-badge&labelColor=0d1117) ![menu](https://img.shields.io/badge/menu-Account%20menu-6e7681?style=for-the-badge&labelColor=0d1117)

[← All apps](../../README.md#apps)&nbsp;&nbsp;•&nbsp;&nbsp;`com.google.android.apps.photos`&nbsp;&nbsp;•&nbsp;&nbsp;[v3.12.0](https://github.com/lokesh-sparrow/loki-patches/releases/tag/v3.12.0)

**🎯 Supported versions:** `8.2.1.1030356022` · `8.4.0.1038368332`
<!-- HEADER_END -->

## Features

| Feature | What you get |
|---|---|
| 💾 **Unlimited backup** | Photos and videos back up at original quality without counting against your Google storage. A newly backed-up photo reads "This item doesn't take up space in your account storage". |
| 📷 **Real camera folder** | Only `DCIM/Camera` counts as Camera. Screenshots and other apps' DCIM folders become ordinary folders you choose in Photos › Backup › Backup device folders. |
| 🔑 **Google sign-in** | Sign-in and notifications go through MicroG-RE; the "This device isn't Play Protect certified" screen is never shown. |
| 👯 **Next to the original** | Installs as `com.google.android.apps.photos.loki` beside the preinstalled Photos; nothing has to be uninstalled. |

**Where Loki Patches lives:** the account menu - tap your avatar in the top right.

## What to expect

- **Photos uploaded before the patch stay charged.** Google decides what an upload costs once, at upload time; existing photos are not re-evaluated.
- **The phone shows as a Pixel XL** in your Google account's device list. That is the identity every upload reports.
- **Creations Google renders on its servers** (memories, collages, animations) still use your quota.
- **Sign in inside the patched app only.** Uploads made by the stock app are charged as usual.
- **Background backup on Samsung:** set the patched Photos to *Unrestricted* battery use and keep it out of *Sleeping apps*, or backup may wait until you open the app.
- **The camera's thumbnail opens only the original Photos.** Pixel Camera sends the last shot to the app named `com.google.android.apps.photos` and nothing else; if that app is disabled it shows *Photos disabled*. Keep the original Photos enabled (its backup off) so the thumbnail works, or open the patched Photos yourself - your photos are saved either way.

## Questions

**Do I need MicroG-RE?**
Yes. Install MicroG-RE 8 or newer and sign in to the same Google account before opening the patched Photos.

**Is the photo file changed?**
No. The camera still writes your real phone model into each photo's EXIF data; only the upload handshake reports a Pixel XL.

**Can the patched Photos replace the original, so the camera opens it?**
Not without root. The preinstalled Photos is signed by Google and lives in the system partition; Android refuses a copy signed with another key over it, and a patch inside the app cannot change that. The camera's secure-mode review only trusts Google's own Photos too.

## Patches

<!-- PATCHES_START -->
| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|---|---|---|
| **Backup doctor (Google Photos)** | Lists every photo and video on the phone that is not backed up and why, with Retry and Back up now. |  |
| **Clean shares (Google Photos)** | Photos you share go out without location and camera details, like MIUI's share. Your originals are not changed. |  |
| **GmsCore support (Google Photos)** | Google sign-in and backup work through MicroG-RE instead of Google Play services. Needs MicroG-RE 8 or newer, signed in to the same account. |  |
| **Install next to the original (Google Photos)** | Installs as a separate app next to the original Photos. Needs GmsCore support to sign in; turn backup off in the original Photos. |  |
| **Only real camera photos count as Camera** | Only DCIM/Camera counts as Camera, so screenshots and other DCIM folders become normal folders you choose to back up. |  |
| **Removable storage (Google Photos)** | Photos on an SD card or USB drive show in Photos but are not backed up, unless you switch it on in Loki settings. |  |
| **Storage audit (Google Photos)** | Shows what is free or charged in your library and moves charged items you pick to free storage. |  |
| **Unlimited backup (Pixel XL)** | Backs up original-quality photos for free by reporting the phone as a Pixel XL. Creations Google makes on its servers still use your storage. |  |
<!-- PATCHES_END -->

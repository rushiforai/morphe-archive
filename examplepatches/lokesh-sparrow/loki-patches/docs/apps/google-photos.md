<!-- HEADER_START -->
# <img src="../../assets/icons/com.google.android.apps.photos.png" width="36" height="36" align="top" alt=""> Google Photos

![version](https://img.shields.io/badge/version-8.4.0.1038368332-2563eb?style=for-the-badge&labelColor=0d1117) ![patches](https://img.shields.io/badge/patches-13-14b8a6?style=for-the-badge&labelColor=0d1117) ![file](https://img.shields.io/badge/file-APKM%20%28Android%208%2B%29-0ea5e9?style=for-the-badge&labelColor=0d1117) ![menu](https://img.shields.io/badge/menu-Account%20menu-6e7681?style=for-the-badge&labelColor=0d1117)

[← All apps](../../README.md#apps)&nbsp;&nbsp;•&nbsp;&nbsp;`com.google.android.apps.photos`&nbsp;&nbsp;•&nbsp;&nbsp;[v3.14.0](https://github.com/lokesh-sparrow/loki-patches/releases/tag/v3.14.0)

**🎯 Supported versions:** `8.4.0.1038368332`
<!-- HEADER_END -->

## Features

| Feature | What you get |
|---|---|
| 💾 **Unlimited backup** | Photos and videos back up at original quality without counting against your Google storage. A newly backed-up photo reads "This item doesn't take up space in your account storage". |
| 📷 **Real camera folder** | Only `DCIM/Camera` counts as Camera. Screenshots and other apps' DCIM folders become ordinary folders you choose in Photos › Backup › Backup device folders. |
| 🔑 **Google sign-in** | Sign-in and notifications go through MicroG-RE; the "This device isn't Play Protect certified" screen is never shown. |
| 👯 **Next to the original** | Installs as `com.google.android.apps.photos.loki` beside the preinstalled Photos; nothing has to be uninstalled. |
| 📦 **Move to free storage** | Photos already using your storage are uploaded again as free copies. Favourites, archive and your own albums go with them; shared albums, descriptions and people tags do not. |
| 🧹 **Free up space** | See the largest files on the phone and exact duplicates. Removed files go to the phone's Trash for 30 days. |
| 🙈 **Hide AI and promos** | Optional patches that hide AI buttons, storage upsells and promo banners. |
| 🌑 **AMOLED black** | Optional pure black dark theme. |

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
| **AMOLED black (Google Photos)** | Pure black instead of dark grey in dark mode; cards stay a shade lighter. The light theme is not changed. |  |
| **Backup doctor (Google Photos)** | Lists every photo and video on the phone that is not backed up and why, with Retry and Back up now. |  |
| **Clean shares (Google Photos)** | Photos you share go out without location and camera details, like MIUI's share. Your originals are not changed. |  |
| **Editor tools (Google Photos)** | Magic Eraser, Unblur, Touch Up and Move in the editor. Their files (about 300 MB) download once, on Wi-Fi, or on mobile data if you allow it. |  |
| **GmsCore support (Google Photos)** | Google sign-in and backup work through MicroG-RE instead of Google Play services. Needs MicroG-RE 8 or newer, signed in to the same account. |  |
| **Hide AI (Google Photos)** | Hides Ask Photos, Gemini, Help me edit, Remix and the other generative tools. |  |
| **Hide promos (Google Photos)** | Hides Google One storage offers, backup nags, print offers and "try this" promos. |  |
| **Install next to the original (Google Photos)** | Installs as a separate app next to the original Photos. Needs GmsCore support to sign in; turn backup off in the original Photos. |  |
| **Liquid Glass (Google Photos)** | The bottom bar as glass that blurs and bends the photos behind it, shrinks on scroll, with sliders. |  |
| **Only real camera photos count as Camera** | Only DCIM/Camera counts as Camera, so screenshots and other DCIM folders become normal folders you choose to back up. |  |
| **Removable storage (Google Photos)** | Photos on an SD card or USB drive show in Photos but are not backed up, unless you switch it on in Loki settings. |  |
| **Storage audit (Google Photos)** | Shows what is free or charged in your library and moves charged items you pick to free storage. |  |
| **Unlimited backup (Pixel XL)** | Backs up original-quality photos for free by reporting the phone as a Pixel XL. Creations Google makes on its servers still use your storage. |  |
<!-- PATCHES_END -->

## Liquid Glass (off by default)

The bottom bar as glass that blurs and bends the photos behind it, with a gliding selection and a choice of what the bar does while you scroll: stay, shrink to icons, or hide for full screen. Switches, sliders and a live preview are in Loki Patches > Appearance > Liquid Glass. Blur needs Android 12, the bending edge Android 13. On wide screens Photos has a side rail instead of the bar, so there is nothing to change there.

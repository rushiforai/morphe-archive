<div align="center">

# Jellyfinsta Morphe Patches

**Liquid Glass navigation dock & essential Instagram patches for [Morphe](https://morphe.software)**

</div>

## 🕹️ Usage

Jellyfinsta Morphe targets **Instagram `458.0.0.58.163`** and is built to work cleanly both **standalone** and **alongside [Piko](https://github.com/crimera/piko)** in Morphe Expert Mode (with isolated `Jellyfinsta settings` on your profile and launcher icon shortcut).

### Morphe Manager

Tap the button below to add **Jellyfinsta** as a patch source in Morphe Manager:

<a href="https://morphe.software/add-source?github=Sayan201/jellyfinsta-morphe">
  <img src="docs/images/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Then patch Instagram:
1. Tap the **Instagram** app icon in Morphe Manager.
2. Select the original `.apkm` / `.apk` for **Instagram `458.0.0.58.163`**.
3. Pick the patches you want (optional: enable **Expert Mode** in Morphe Manager if combining with other Piko Instagram patches).
4. Wait for patching to complete and install.

### Morphe CLI

```sh
java -jar cli.jar patch --patches patches.mpp input.apkm
```

## ✨ Highlights

- **Liquid glass navigation dock**: Translucent floating capsule (or full-width edge-to-edge dock) with Android 13+ AGSL refraction, Android 12+ RenderEffect blur fallback, spring droplet indicator, interactive finger-glide tab scrubber, Reels UI lift toggle, and live sliders in **Jellyfinsta settings** (Height, Maximum width, Button spacing, Frost, Rim brightness).
- **Zero conflict with Piko**: Isolated extension namespace (`app.jellyfinsta.extension.*`), preferences (`jellyfinsta_settings`), and settings entry (`Jellyfinsta settings` on Profile + app icon long-press shortcut) so you can combine Jellyfinsta with any other Piko Instagram patches.
- **Preview chats**: Long press any chat in your messages to preview recent messages without sending Seen, with configurable sub-settings under **Jellyfinsta settings -> Messages** (Quick reply box, Mark as read button, Show timestamps, Hide system notices, and Keep chat menu above dock).
- **Essential brosssh patches updated for 458.0.0.58.163**: `Bypass signature check`, `Clone` (`com.instagram.android.jellyfinsta` / `Jellyfinsta`), `Hide Instants`, `Hide Threads profile button`, and `Hide ads`.

## ⚙️ Patch Details

<!-- PATCHES_START EXPANDED -->
> **[v3.15.1](https://github.com/Sayan201/jellyfinsta-morphe/releases/tag/v3.15.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;7 patches total
<details open>
<summary>📦 Instagram&nbsp;&nbsp;•&nbsp;&nbsp;7 patches</summary>
<br>

**🎯 Supported versions:**

| 458.0.0.58.163 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass signature check](#bypass-signature-check) |  |  |
| [Clone](#clone) | Changes the package name and the app name. This allows you to install the patched app alongside the original Instagram app.<br>Caution: Do not select the official Morphe's "Change package name" universal patch. | • Package name<br>• App name |
| [Hide Instants](#hide-instants) | Hides Instants from DMs page. |  |
| [Hide Threads profile button](#hide-threads-profile-button) | Hides the Threads button from the profile page action bar (top right of the profile page). |  |
| [Hide ads](#hide-ads) |  |  |
| [Liquid glass navigation dock](#liquid-glass-navigation-dock) | Replaces Instagram's bottom navigation bar across all tabs with translucent liquid glass and an animated selection droplet |  |
| [Preview chats](#preview-chats) | Long press a chat in your messages and tap Preview to read its newest messages without opening it or sending Seen, with configurable quick reply, mark as read, timestamps, and menu placement. |  |

</details>

<!-- PATCHES_END -->

## 🙏 Credits

- **Liquid glass navigation dock & Jellyfinsta maintenance**: [Sayan201](https://github.com/Sayan201/jellyfinsta-morphe)
- **Original Piko framework & Instagram foundation**: [crimera/piko](https://github.com/crimera/piko)
- **Bypass signature check, Clone, Hide Instants, Hide Threads profile button & Hide ads**: [brosssh/morphe-patches](https://github.com/brosssh/morphe-patches)
- **Preview chats**: [SysAdminDoc/HushGram](https://github.com/SysAdminDoc/HushGram)

## License

[![GNU GPLv3 Image](https://www.gnu.org/graphics/gplv3-127x51.png)](https://www.gnu.org/licenses/gpl-3.0.en.html)

These patches are fully FOSS redistributable and modifiable under the [GNU General Public License v3](https://www.gnu.org/licenses/gpl.html) or later.

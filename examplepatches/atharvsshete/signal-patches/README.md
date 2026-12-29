# Lumen

Unofficial third-party Android app patches built for use with [Morphe](https://github.com/MorpheApp).

> [!IMPORTANT]
> **Disclaimer:** **Lumen** is an **unofficial, independent third-party patch repository**. It is **not affiliated with, endorsed by, or sponsored by any target app developer (including Signal Messenger, LLC / Signal Technology Foundation) or the Morphe project**.
>
> - All app names and logos are trademarks of their respective owners.
> - **"Morphe"** is referenced solely for descriptive compatibility purposes in accordance with the included [NOTICE](NOTICE).
> - This repository **does not distribute app APKs or binaries**; it only contains patch source code and compiled `.mpp` patch bundles.
> - **Do not report issues with patched APKs to the original app developers.** Report patch issues in this repository's issue tracker instead.
> - Patching an APK re-signs it with a different signature. Always back up your app data before uninstalling an official build to install a patched build.

## ✨ Included Patches

Lumen provides patches for **Signal Android** (`org.thoughtcrime.securesms`).

### Pure Black dark mode

Replaces Signal Android's default dark gray (`#1B1C1F`) surfaces with a true OLED Pure Black palette across **both XML resources and Jetpack Compose (`SignalTheme`)**:

| Surface Role | Signal Default | Pure Black Default |
|---|---|---|
| Background / Surface (`signal_dark_colorBackground`, `signal_dark_colorSurface`, Compose `background`/`surface`) | `#1B1C1F` | `#000000` |
| Elevated Surface 1 (`signal_dark_colorSurface1`, Compose `surfaceContainerLow`) | `#23242A` | `#080808` |
| Elevated Container 2 (`signal_dark_colorSurface2`, Compose `colorSurface2`) | `#272A31` | `#0C0C0E` |
| Surface 3 (`signal_dark_colorSurface3`, Compose `colorSurface3`) | `#2C2F37` | `#101013` |
| Cards / Dialogs / Surface Variant (`signal_dark_colorSurface4`, `signal_dark_colorSurfaceVariant`, Compose `surfaceContainerHighest`/`surfaceVariant`) | `#2E3039` / `#303133` | `#121214` |
| Surface 5 (`signal_dark_colorSurface5`, Compose `colorSurface5`) | `#31343E` | `#161619` |

All primary surface colors are exposed as configurable patch options in Morphe Manager.

### Save view-once media

Enable **Save view-once media** in Morphe Manager before patching Signal. On
Android 10 or later, opening a received view-once photo or video automatically
saves a copy. Photos go to `Pictures/Signal`, and videos go to `Movies/Signal`.
Signal still marks the message as viewed.

### Double-tap to like

Double-tap a sent or received message to react with 👍. Set **Double-tap
emoji** in Morphe Manager before patching to use a different emoji. To edit
one of your messages, press and hold it and choose **Edit**.

### Export a chat with media

Open the conversation menu, choose **Export (Labs)**, then select **Export with
media**. Signal creates a ZIP for that conversation with a readable `chat.txt`
transcript and a `media` folder containing the attachments available on the
device. The transcript includes quoted replies, reactions, and edited-message
labels alongside the messages. Extract the ZIP to open the attached photos,
videos, voice notes, and files. The export is readable outside Signal.

## 📲 How to Use

Click the button below, or manually add this repository URL as a patch source in **Morphe Manager**:

`https://github.com/atharvsshete/lumen`

<a href="https://morphe.software/add-source?github=atharvsshete/lumen">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches List

<!-- PATCHES_START -->
> **[v1.0.6](https://github.com/atharvsshete/lumen/releases/tag/v1.0.6)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Signal**](PATCHES.md#signal-orgthoughtcrimesecuresms) | 4 | `8.39.5` | [`org.thoughtcrime.securesms`](https://play.google.com/store/apps/details?id=org.thoughtcrime.securesms) |
<!-- PATCHES_END -->

## 🛠️ Build the patch bundle locally

Install **JDK 21** and **Android SDK Platform 36**, and set `ANDROID_HOME` to
your Android SDK directory. Run the Gradle wrapper from the repository root. Set
`version` to the bundle version you want to build.

```bash
version=1.0.0
./gradlew -Pversion="$version" :patches:buildAndroid
```

The Android bundle is written to `patches/build/libs/patches-<version>.mpp`.
You can import it directly in Morphe Manager under **Sources → + → Local**.

## 📦 Publish a GitHub release

The **Update Signal patch bundle** workflow checks Signal Android's latest stable
release daily at 08:47 IST. When the target advances, it builds a new Lumen patch
release, publishes it on GitHub, and updates the Morphe Manager bundle link and
patch list. Previous bundles remain available in GitHub Releases. Use **Run
workflow** on the Actions tab to check immediately.

### Manual release

Build from the clean `main` commit you intend to tag. Set `version` to a new
release version, run the build above, and authenticate the GitHub CLI with
`gh auth login` if needed. Then tag the source and upload the matching bundle.

```bash
git tag "v$version"
git push origin "refs/tags/v$version"
gh release create "v$version" "patches/build/libs/patches-$version.mpp" \
  --verify-tag --title "v$version" --generate-notes
```

After the asset is available, update [patches-bundle.json](patches-bundle.json)
on `main` so Morphe Manager can discover the release. Set `version`,
`created_at` (the release timestamp in UTC), and `description` (the release
notes). Set `download_url` to
`https://github.com/atharvsshete/lumen/releases/download/v<version>/patches-<version>.mpp`.
Leave `signature_download_url` empty for an unsigned bundle.

Regenerate the patch list and documentation for the same version.

```bash
./gradlew -Pversion="$version" :patches:generatePatchesList
python3 .github/scripts/generate_patches_readme.py atharvsshete/lumen main
```

Commit and push the updated metadata and documentation to `main`.

## 📜 License & Attribution

- This repository is licensed under the **[GNU General Public License v3.0 (GPL-3.0)](LICENSE)**.
- Built on the official [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template) and [MorpheApp/morphe-patcher](https://github.com/MorpheApp/morphe-patcher) (GPL-3.0 with Section 7c terms). See [NOTICE](NOTICE) for full GPLv3 Section 7c attribution and naming terms.
- Signal Android ([signalapp/Signal-Android](https://github.com/signalapp/Signal-Android)) is licensed under AGPL-3.0 by Signal Messenger, LLC.

# GTA: San Andreas DocumentsProvider (Morphe Patch)

Adds a `DocumentsProvider` (`Add documents provider`) to **GTA: San Andreas** (`com.rockstargames.gtasa`) on Android (API 21+) so you can browse, create, edit, copy, rename, and delete game files in `android_data`, `android_obb`, and internal `data` through Android's system Files app (`DocumentsUI`) without root.

## Download

- **Morphe Manager (recommended):** Open **Sources → `+`** and add this repository URL:

  ```text
  https://github.com/cxlmkidzz/gtasa-documents-provider-patch
  ```

- **Manual `.mpp` download:** Open the [Releases page](https://github.com/cxlmkidzz/gtasa-documents-provider-patch/releases) and download the `.mpp` file under **Assets**.

## Compatibility

- **Package:** `com.rockstargames.gtasa` (classic GTA: San Andreas)
- **Minimum Android version:** Android 5.0 (API 21) — mainly useful on **Android 11+** where `/Android/data/` is restricted
- **Not enabled by default for:** Definitive Edition (`com.rockstargames.gtasa.de`) — if you fork this repo and rebuild your own `.mpp`, edit `DocumentsProviderPatch.kt` to change or remove `compatibleWith`

## How to Install

1. **Back up first:** Patching re-signs the APK. Replacing an unpatched Play Store install requires uninstalling it first — back up your saves (`/Android/data/com.rockstargames.gtasa/files/GTASAsf*.b`) and `/Android/obb/com.rockstargames.gtasa/` before uninstalling (on Android 11+, accessing `/Android/data/` to back up may require a PC/ADB).
2. **Clean APK only:** Patch an **unpatched** GTA: San Andreas APK inside Morphe Manager. Do not patch on top of an already-patched APK.
3. **Combining with other patches (e.g., mod-loader patches):** Turn on **Settings → Patching → Expert mode**, select your clean original APK, tick both your other patch source's patches and **Add documents provider**, and build once. If your current app was signed with the same Morphe keystore, install the new build as an **Update** to keep your saves and data. *(If Android shows a signature conflict error instead of **Update**, cancel and back up your saves before uninstalling.)*
4. Launch the game once after installing so it creates its folders.

## Tutorial Video

[![How To Access & Modify GTA: SA Android/data Folder On Android 11-15+ Without Root](https://img.youtube.com/vi/gSviixDSYgE/maxresdefault.jpg)](https://youtu.be/gSviixDSYgE)

*Click the thumbnail above to watch the full tutorial on YouTube.*

## How to Access the Folders

Open Android's stock **Files** app (`DocumentsUI`), open the sidebar (`≡`), and select **GTA: San Andreas**. You will see:

- `android_data` — `/Android/data/com.rockstargames.gtasa/` (saves, configs, mods)
- `android_obb` — `/Android/obb/com.rockstargames.gtasa/`
- `data` — private internal app data directory

*Note:* Some OEM skins (such as Xiaomi HyperOS/MIUI) hide the stock AOSP Files app. Install a launcher shortcut app (like **Files** by Marc / `com.marc.files`) to open it.

## Known Behavior

- **Replacing files with the same name:** Pasting a file that already exists does **not** overwrite it; it saves a copy named `filename (1).ext`. Force-stop GTA: San Andreas, **delete the old file first**, then copy the new one in.
- **Top-level folders:** `android_data`, `android_obb`, and `data` cannot be renamed or deleted.
- **Refreshing changes:** If a modified or replaced file still shows its old size, pull down or reopen the folder to refresh.

*This repository does not host or distribute any APKs or copyrighted game files.*

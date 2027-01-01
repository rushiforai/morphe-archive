# GTA: Vice City DocumentsProvider (Morphe Patch)

Adds a `DocumentsProvider` (`Add documents provider`) to **GTA: Vice City** (`com.rockstargames.gtavc`) on Android (API 21+) so you can browse, create, edit, copy, rename, and delete game files in `android_data`, `android_obb`, and internal `data` through Android's system Files app (`DocumentsUI`) without root.

## Download

- **Morphe Manager (recommended):** Open **Sources → `+`** and add this repository URL:

  ```text
  https://github.com/cxlmkidzz/gtavc-documents-provider-patch
  ```

- **Manual `.mpp` download:** Open the [Releases page](https://github.com/cxlmkidzz/gtavc-documents-provider-patch/releases) and download the `.mpp` file under **Assets**.

## Compatibility

- **Package:** `com.rockstargames.gtavc` (classic GTA: Vice City)
- **Minimum Android version:** Android 5.0 (API 21) — mainly useful on **Android 11+** where `/Android/data/` is restricted
- **Side-by-side installs:** Registers its own provider authority (`com.rockstargames.gtavc.documents`), so it can be installed alongside patched GTA: San Andreas without conflicting
- **CLEO (`CLEOMod`) note:** `CLEOMod` only supports GTA: Vice City **`v1.09` (32-bit `armeabi-v7a`)** AML APKs — not the Play Store `v1.12.259` build
- **Not enabled by default for:** Definitive Edition (`com.rockstargames.gtavc.de`) — if you fork this repo and rebuild your own `.mpp`, edit `DocumentsProviderPatch.kt` to change or remove `compatibleWith`

## How to Install

1. **Back up first:** Patching re-signs the APK. Replacing an unpatched Play Store install requires uninstalling it first — back up your saves inside `/Android/data/com.rockstargames.gtavc/files/` and `/Android/obb/com.rockstargames.gtavc/` before uninstalling (on Android 11+, accessing `/Android/data/` to back up may require a PC/ADB).
2. **Choose the right base APK:**
   - **For CLEO / AML mods:** Use the standard **GTA:VC `v1.09` (32-bit) + FLA 7.6** AML APK (not the `UNPROTECTED` variant if you want to keep game files under `/Android/data/com.rockstargames.gtavc/`).
   - **Important for 64-bit devices:** When patching the 32-bit `v1.09` APK in Morphe Manager, turn **off** *Optimize for device architecture* so native `armeabi-v7a` libraries are not stripped.
   - **Do not double-patch:** Patch an unmodified base APK (or an unpatched AML APK), not an APK that already has this `DocumentsProvider` patch applied.
3. **Combining with other Morphe patches:** Turn on **Settings → Patching → Expert mode**, select your base APK, tick both your other patch source's patches and **Add documents provider**, and build once. If your current app was signed with the same Morphe keystore, install the new build as an **Update** to keep your saves and data. *(If Android shows a signature conflict error instead of **Update**, cancel and back up your saves before uninstalling.)*
4. Ensure matching OBB data is placed inside `/Android/obb/com.rockstargames.gtavc/`, then launch the game once so it creates its folders.

## How to Access the Folders

Open Android's stock **Files** app (`DocumentsUI`), open the sidebar (`≡`), and select **GTA: Vice City**. You will see:

- `android_data` — `/Android/data/com.rockstargames.gtavc/` (saves, configs, `mods/`, CLEO scripts, `files/anim/`)
- `android_obb` — `/Android/obb/com.rockstargames.gtavc/`
- `data` — private internal app data directory

*Note:* Some OEM skins (such as Xiaomi HyperOS/MIUI) hide the stock AOSP Files app. Install a launcher shortcut app (like **Files** by Marc / `com.marc.files`) to open it.

## Known Behavior

- **Replacing files with the same name:** Pasting a file that already exists does **not** overwrite it; it saves a copy named `filename (1).ext`. Force-stop GTA: Vice City, **delete the old file first**, then copy the new one in.
- **Top-level folders:** `android_data`, `android_obb`, and `data` cannot be renamed or deleted.
- **Refreshing changes:** If a modified or replaced file still shows its old size, pull down or reopen the folder to refresh.

*This repository does not host or distribute any APKs or copyrighted game files.*

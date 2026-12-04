# NuvioTV Morphe Patches

> [!IMPORTANT]
> Development has moved to [NuvioTV in morphe-patches](https://github.com/liongalahad/morphe-patches/tree/dev/nuviotv). Report new issues in the [combined issue tracker](https://github.com/liongalahad/morphe-patches/issues). This repository serves existing Morphe Manager links and retains its release history.

> This source downloads the [combined 1.2.0 beta](https://github.com/liongalahad/morphe-patches/releases/tag/v1.2.0) for Stremio Android TV and NuvioTV. [Add the combined source](https://morphe.software/add-source?github=liongalahad/morphe-patches) for regular-feed updates. Keep one patch source enabled if you added more than one of these links.

Five Morphe patches for the official **NuvioTV 1.1.1** full Android TV app (`com.nuvio.tv`, version code 1081). Patch compatibility is pinned to this stable app release. Use the official universal APK or the APK for your device's ABI.

[NuvioTV 1.1.1 validation results](testing/VALIDATION_1.1.1.md)

## Install a released bundle in Morphe Manager

1. Download and install [Morphe Manager](https://morphe.software/) on your phone or TV.
2. [Add the combined source](https://morphe.software/add-source?github=liongalahad/morphe-patches) in Manager.
3. Refresh the source to get the **1.2.0 beta** for NuvioTV 1.1.1.
4. Import the official [NuvioTV 1.1.1 APK](https://github.com/NuvioMedia/NuvioTV/releases/tag/1.1.1) for the target ABI, or the official universal APK.
5. To choose optional patches in Manager 1.27.0, enable Settings > Advanced > Expert mode, then select the NuvioTV bundle and the desired patches. Basic mode applies the recommended selection only. `Side-by-side installation` is selected by default and produces package `com.nuvio.morphe` with label `Nuvio Morphe`; deselect it only when replacement-install behavior is intended.
6. Save the patched APK locally, then sideload and install it on your TV. The default side-by-side output installs beside the official app. A replacement output cannot upgrade the official app in place because the patched APK has a different signature.

Applying any public patch also disables NuvioTV's in-app updater. Automatic update checks and the manual About-page update action are bypassed, their About-page controls are removed, and the patched manifest no longer requests package-install permission. To update a patched installation, patch a newly supported official APK and install the resulting signed build instead.

## Local workflow

```powershell
.\scripts\bootstrap.ps1 -InstallMissing
.\scripts\build.ps1 -Patch sdh-marking
.\scripts\patch.ps1 -Patch sdh-marking
.\scripts\test.ps1 -Patch sdh-marking -Device tv
.\scripts\verify-all.ps1
```

Every run is isolated under `local/patches/<patch-id>/<timestamp>/`. See [Windows setup](docs/SETUP_WINDOWS.md), [architecture](docs/ARCHITECTURE.md), [testing](docs/TESTING.md), and [release rules](docs/RELEASING.md).

`testing/patches/<patch-id>/` is the source of truth for each patch's target assets, fingerprints, inspection requirements, acceptance criteria, porting notes, and focused test plan. `patches-list.json` and the table below are regenerated from the built bundle.

## Available patches

<!-- PATCHES_START EXPANDED -->
> **[v1.0.0-beta.3](https://github.com/liongalahad/liongalahad-nuviotv-morphe-patches/releases/tag/v1.0.0-beta.3)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;5 patches total
<details open>
<summary>📦 NuvioTV&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**🎯 Supported versions:**

| 1.1.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Side-by-side installation](testing/patches/side-by-side-installation/README.md) | Installs the patched app separately as Nuvio Morphe instead of replacing NuvioTV. |  |
| [Local Media](testing/patches/local-media/README.md) | Adds Library > Storage playback, folder selection, and automatic discovery of subtitle files alongside local videos. |  |
| [Local Downloads](testing/patches/local-downloads/README.md) | Downloads selected direct movie and episode sources to local storage for exact local playback. |  |
| [Mark SDH Subtitles](testing/patches/sdh-marking/README.md) | Marks explicitly labelled SDH tracks and detected English SDH subtitle files. |  |
| [Allow Importing Subs from Local Storage](testing/patches/local-storage-subtitles/README.md) | Imports device subtitle files into Nuvio's ExoPlayer subtitle menu without rebuilding active playback. |  |

</details>

<!-- PATCHES_END -->

## Branches

- `dev`: ongoing development.
- `main`: reviewed beta and stable release source. Merge `dev` without squashing. Beta publication is explicit; stable publication still requires physical-TV acceptance.

License: GPL-3.0 with the template's `NOTICE` terms.

# F-Droid & Aurora Store Enhanced (Morphe Patches)

Morphe `.mpp` patches for **F-Droid 2.0+** (`org.fdroid.fdroid`) and **Aurora Store** (`com.aurora.store`).

## Features

- **Selectable Install Backends** (with Material 3 Settings UI):
  - **Session** (native Android `PackageInstaller` with pre-approval & unattended updates)
  - **Legacy** (Intent-based installer with manual picker for system default, always ask, or any installed/system installer)
  - **Shizuku / Sui** (silent background installation + optional auto-install on discovered updates)
  - **Dhizuku (Device Owner)** (silent background installation bypassing MIUI/HyperOS prompts + optional auto-install on discovered updates)
  - **Root (`su`)** (Magisk / KernelSU / APatch background installation)
- **Dark (AMOLED) Theme**:
  - Adds **Dark (AMOLED)** / **Тёмная (AMOLED)** to F-Droid's native theme selector with pure `#000000` surfaces (supports Dynamic Colors and native English/Russian localization).
- **Droid-ify Repositories**:
  - Preloads/syncs repositories from Droid-ify (enabling default-enabled repositories such as IzzyOnDroid, while adding additional repositories disabled by default).

## Usage

1. Download `patches-1.0.0.mpp` from **Releases**.
2. Open **Morphe Manager**, select the official **F-Droid 2.0+** APK (`org.fdroid.fdroid`), apply the patches, and install.

## Building

```bash
./gradlew :patches:build
```

The compiled `.mpp` bundle is output to `patches/build/libs/patches-1.0.0.mpp`.

## License

Licensed under **GNU General Public License v3.0 (GPL-3.0)**. See `LICENSE` and `NOTICE`.

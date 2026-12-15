## **Enhanced Morphe Patches**

Morphe `.mpp` patches for **F-Droid 2.0+** (`org.fdroid.fdroid`) and **Aurora Store** (`com.aurora.store`), for now.

## Features

- **Selectable Install Backends** (with Material 3 Settings UI):
  - **Session** (native Android `PackageInstaller` with pre-approval & unattended updates) (F-Droid)
  - **Legacy** (Intent-based installer with manual picker for system default, always ask, or any installed/system installer) (F-Droid + updated Aurora Store)
  - **Shizuku / Sui** (silent background installation + optional auto-install on discovered updates) (F-Droid)
  - **Dhizuku (Device Owner)** (silent background installation bypassing MIUI/HyperOS prompts + optional auto-install on discovered updates) (F-Droid & Aurora Store)
  - **Root (`su`)** (Magisk / KernelSU / APatch background installation) (F-Droid)
- **Dark (AMOLED) Theme**:
  - Adds **Dark (AMOLED)** native theme selector with pure `#000000` surfaces (supports Dynamic Colors).
- **MicroG-RE & GmsCore Support (Aurora Store)**:
  - Enables Google account sign-in via **ReVanced GmsCore (`app.revanced.android.gms`)** and **Morphe MicroG-RE (`app.morphe.android.gms` / `app.revanced.android.gms`)** alongside vanilla microG (`com.google.android.gms`) for non-rooted devices.
- **Droid-ify Repositories (F-Droid)**:
  - Preloads/syncs repositories from Droid-ify (enabling default-enabled repositories such as IzzyOnDroid, while adding additional repositories disabled by default).

## Usage

1. Download latest `.mpp` file from **Releases**.
2. Open **Morphe Manager**, select the supported app, apply the patches, and install.

## Building

```bash
./gradlew :patches:build
```

The compiled `.mpp` bundle is output to `patches/build/libs/patches-x.x.x.mpp`.

## License

Licensed under **GNU General Public License v3.0 (GPL-3.0)**. See `LICENSE` and `NOTICE`.

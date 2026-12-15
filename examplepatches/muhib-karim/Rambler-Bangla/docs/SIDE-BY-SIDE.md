# Side-by-side installation (`com.aidev2024.ramblerbangla`)

Rambler Bangla uses its own package identifier (`com.aidev2024.ramblerbangla`) and app label (**Rambler Bangla**) so it installs **alongside** stock Gboard without replacing it or colliding on signing certificates.

## Morphe `Package Rename` (Gboard 18.5.4)

When patching with Morphe Manager or Morphe CLI (`patches-*.mpp`), the **Package Rename** patch is enabled by default with:

- App label: **Rambler Bangla**
- Package ID: **`com.aidev2024.ramblerbangla`**

Official GitHub Release APKs use this exact package ID, are 16 KiB `.so` page-aligned for Android 15+, and are signed with the persistent maintainer certificate (`679cfdec6cef6ab17a9778cde4d3bbf3b8ccfe6ae2380d3da11679aae01e2e78`) so future updates install cleanly in-place without losing your dictionary, rules, or settings.

> **Important:** If you switch between an official Release APK and a self-patched Morphe build signed with your own key, Android requires uninstalling first (or backing up via **Settings → Patches → System & Preferences → Backup & Restore → Export everything (one tap)** before reinstalling).

## Legacy `legacy/rename/` APK tool (Gboard 18.3.1 standalone track)

The standalone Python rename tool in `legacy/rename/rename_apk.py` (with `legacy/rename/axml_pool.py`) rewrites package identity across legacy 18.3.1 standalone builds:

- `AndroidManifest.xml` and binary resource XMLs (`res/*.xml`): string-pool-safe rewrites of package attributes, provider authorities, permissions, deeplink hosts, and app label (including astral UTF-16 length safety).
- `resources.arsc`: `ResTable_package` name rewrite.
- `classes.dex`: exact whole-string literal package updates.
- ZIP alignment: 4-byte aligned stored entries and 4096-byte page-aligned `.so` libraries for `extractNativeLibs="false"`.

Reproduce for a self-supplied legacy base APK:

```bash
python3 legacy/rename/rename_apk.py \
  --in-apk  /path/to/base-18.3.1.apk \
  --out-apk /path/to/rambler-bangla-unsigned.apk \
  --new-package com.aidev2024.ramblerbangla \
  --new-label "Rambler Bangla" \
  --workdir /tmp/rename-work --smali-cp "$SMALI_CP" \
  --report rename-report.json
```

See [`docs/USER_GUIDE.md`](USER_GUIDE.md) for signing and installation steps.

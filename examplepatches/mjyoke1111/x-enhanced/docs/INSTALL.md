# Installing X Enhanced

## Requirements

- Android 12L+ / API 32+ (required by stock X `12.51.0-prod.01`; supported NewX range is `12.48.1–12.51.0-prod.01`)
- [Morphe Manager](https://morphe.software) installed
- The **complete stock X APKM** (`12.48.1–12.51.0-prod.01`, including ABI and density splits — do not extract `base.apk` alone)

## Option A — Morphe Manager (Recommended)

1. Add X Enhanced as a patch source:

   <https://morphe.software/add-source?github=mjyoke1111/x-enhanced&name=X%20Enhanced>

2. Open Morphe Manager and tap the **X** app icon.
3. Select the **complete stock APKM** when prompted.
4. Enable the patches you want — **79 NewX patches** support X `12.48.1–12.51.0-prod.01` (enable **NewX: Clone** to install side-by-side as `com.twitter.android.xenhanced` / `X Enhanced`, or use root **Mount** mode on compatible setups; enable only one branding patch).
5. Tap **Patch** and install the complete output.
6. Keep updated inside the app via **X Enhanced → Advanced → App updates** when **NewX: App updates** is enabled.

> Do not strip splits or repackage `base.apk` without its native libraries and density resources.

## Option B — Morphe CLI

Download the latest `patches-*.mpp` bundle from [Releases](https://github.com/mjyoke1111/x-enhanced/releases/latest) and run:

```bash
java -jar cli.jar patch \
  --patches patches-4.2.0.mpp \
  X-12.51.0-prod.01.apkm
```

## Troubleshooting

- **Signature mismatch on install:** uninstall the existing X build signed with a different key, or patch with **NewX: Clone** (`com.twitter.android.xenhanced`) enabled.
- **Patch source not resolving:** verify `patches-bundle.json` is reachable on `main`.
- **Different X version:** NewX patches are verified against `12.48.1–12.51.0-prod.01`; newer builds may require updated fingerprints.

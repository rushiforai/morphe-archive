# Allow screen rotation

- **Patch name:** `Allow screen rotation`
- **Category:** `Interface`
- **Default:** `false` (off by default)
- **Option:**
  - `rotationMode` (`String`, default `"unspecified"`, values `Follow system Auto-Rotate (Recommended)` → `"unspecified"`, `Force 4-way sensor rotation` → `"fullSensor"`)
- **Runtime toggle:** Build-time only (`AndroidManifest.xml`)
- **Dependency:** `pairipLicenseBypassPatch`
- **Source:** [`AllowScreenRotationPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/ui/AllowScreenRotationPatch.kt)

## What It Does

Removes W3Schools' portrait orientation lock on `com.w3schools.app.MainActivity`, letting phones and tablets rotate into landscape and use W3Schools' built-in responsive `SideNav` layout.

## How It Works

Updates `android:screenOrientation` on `com.w3schools.app.MainActivity` in `AndroidManifest.xml` from `portrait` (`0x1`) to `unspecified` (respects Android's Auto-Rotate toggle) or `fullSensor` (4-way rotation). Because `MainActivity` already declares `configChanges=0x1ff4` (including `orientation` and `screenSize`), rotating does not recreate the `Activity` or reload the WebView.

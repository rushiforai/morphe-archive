# Force crisp JPEG uploads

**Patch name:** `High-quality media & JPEG uploads` *(sub-feature: Force crisp JPEG uploads)* · **Default:** `ON` · **In-App Settings:** `Restart` (under **CAMERA & MEDIA**)

Disables Android's WebP thumbnail down-conversion so Locket uploads universal JPEG (`.jpg`) images matching iOS quality.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`: `androidUploadUseWebpThumbnail`)

## How it works

1. Guards `androidUploadUseWebpThumbnail()` behind `RNFBConfigModule["android_upload_use_webp_thumbnail"]` using `HermesMutation.GuardWithRNFBConfig`.
2. When **Force crisp JPEG uploads** is active, forces `androidUploadUseWebpThumbnail()` to return `false` so Locket Android uses `ImageManipulator.SaveFormat.JPEG` across Moment image uploads, thumbnails, and profile pictures instead of lossy WebP.
3. Disabling the toggle (or enabling **Pause all patches**) and restarting restores stock Remote Config behavior.

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).

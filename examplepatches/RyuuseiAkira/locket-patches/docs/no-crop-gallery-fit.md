# No-Crop photos & videos

**Patch name:** `No-Crop photos & videos` · **Default:** `ON` (defaults **OFF** in Settings) · **In-App Settings:** `Live` (under **CAMERA & MEDIA**)

Keeps full portrait (`9:16` / `3:4`) and landscape (`16:9` / `4:3`) gallery photos uncropped inside a `1:1` square composition over a smooth Gaussian-blurred backdrop or Polaroid / Cinema Matte frame, and fits portrait/landscape uploaded videos uncropped inside a `1:1` square via Media3 `Presentation.LAYOUT_SCALE_TO_FIT` with audio preserved.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`expo-image-manipulator` / Nitro photo pipeline -> `LocketPhotoProcessor`; `VideoTransformer.cropVideo` / Media3 `Presentation` -> `LocketVideoHelper`)

## Options

| Option | Key | Default | Apply | Description |
|---|---|---|---|---|
| **No-Crop gallery photos** | `photoNoCrop` | `true` | **Live** | Fits portrait and landscape gallery photos uncropped inside a `1:1` frame instead of center-cropping |
| **Default No-Crop frame style** | `frameStyle` | `blur_fit` | **Live** | Background frame style for uncropped gallery photos (`blur_fit`, `polaroid_white`, `polaroid_black`, `polaroid_date`, `cinema_matte`) |
| **No-Crop videos** | `videoNoCropFit` | `true` | **Live** | Fits portrait and landscape uploaded videos uncropped inside a `1:1` square via Media3 instead of center-cropping |

## How it works

1. **Photo square-crop interception (`ensurePhotoPipelineHooked` -> `LocketPhotoProcessor`):**
   - Tracks camera snapshot filenames (`processCameraSnapshot`) and `ImageManipulator` source URIs (`recordManipulatorSourceUri`) so only non-square gallery Moment uploads are processed (never touching Profile Pics, Group Photos, Rollcall, or live camera captures).
   - Intercepts `expo-image-manipulator`'s `CropTransformer.transform(Bitmap)` when **No-Crop photos & videos** and **No-Crop gallery photos** are enabled, fitting the full photo inside a `1:1` canvas over the chosen backdrop style: smooth Gaussian Blur Fit (`blur_fit`), White Polaroid Frame (`polaroid_white`), Black Darkroom Frame (`polaroid_black`), Polaroid + Auto Date (`polaroid_date`), or Cinema Matte Frame (`cinema_matte`).
2. **Video Media3 No-Crop layout (`installVideoNoCropHook` -> `LocketVideoHelper`):**
   - Hooks `VideoTransformer.cropVideo` right before Media3's `Presentation.createForWidthAndHeight(w, h, layout)` call and passes the layout argument through `LocketVideoHelper.resolveVideoLayout(I)I`.
   - When **No-Crop photos & videos** and **No-Crop videos** are enabled, switches the layout to `LAYOUT_SCALE_TO_FIT (0)` so tall/wide videos fit uncropped inside a `1:1` square with full audio preserved.
3. **Live toggle:**
   - Starts **OFF** in **Akira Patches → CAMERA & MEDIA** (all sub-options are pre-configurable while OFF). Toggle photo/video No-Crop or switch frame styles live at any time without restarting Locket.

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).

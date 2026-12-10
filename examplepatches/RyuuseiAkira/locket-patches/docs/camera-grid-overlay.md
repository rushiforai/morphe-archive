# Camera grid overlay

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`classes4.dex` & `MainActivity.dispatchTouchEvent`) + `LocketGridDrawable`

## Mechanism

Guarded live behind `LocketPatchesSettings.isActive("camera_grid_overlay")`:

1. **PreviewView ViewOverlay Attachment (`HybridPreviewViewManager.createViewInstance`):** Attaches `LocketGridDrawable` directly to `PreviewView.getOverlay()` and keeps bounds synchronized via an `OnLayoutChangeListener`.
2. **Collapsible `^` Viewfinder Drawer (`MainActivity.dispatchTouchEvent`):** Renders a compact `34dp × 34dp` `^` drawer pill in the bottom-right corner (`right: 24dp, bottom: 17dp`, aligned with the Photo/Video bar and below the Zoom pill) with a gold indicator dot when Grid or Timer is active. Tapping `^` expands a frosted vertical capsule upward listing every enabled custom viewfinder icon (Grid, Timer, etc.); tapping `v` or anywhere outside collapses it without consuming viewfinder taps:
   - **Grid tap:** toggles grid lines ON/OFF live without triggering tap-to-focus or double-tap camera flip.
   - **Grid hold (`450 ms`):** cycles grid style (`3×3 → 4×4 → Golden → Crosshair`) live.
3. **Automatic Capture-Stage Hiding (`Home` `captureStage` `useEffect` → `LocketBridgeDispatcher` `locket:camera:0|1|2`):** Automatically collapses and hides the `^` arrow drawer whenever an image or video is captured, picked from the gallery, processing, previewing, sending, or actively recording (keeping composition grid lines visible during video recording and hiding both drawer and grid over any selected/captured photo or video).
4. **Safe Lifecycle Reverse (`HybridPreviewViewManager.onDropViewInstance`):** Detaches the overlay drawable, removes the layout listener, and resets capture-stage state when React Native drops the camera view.
5. **Zero Photo Contamination:** Drawing inside `ViewOverlay` survives CameraX `removeAllViews()` re-initialization and is excluded from captured photos, `getBitmap()`, and `PixelCopy`.

## Options

- **`gridStyle`** (`String`, default: `thirds`): Composition guide (`thirds`, `grid4`, `golden`, `crosshair`) — live customizable in **Akira Patches** Settings or by holding the viewfinder button.
- **`gridOpacityPct`** (`Int`, default: `40`, range `15–90`): Grid line opacity — live customizable in Settings.
- **`showQuickToggle`** (`Boolean`, default: `true`): Show or hide the bottom-right viewfinder grid button — live customizable in Settings (also controlled globally by the master **Viewfinder icons** live toggle).

## Notes

- Included by default (`default: true`), grid lines **disabled by default in Settings** while the viewfinder quick button stays ready (`Live` — takes effect immediately without restarting).

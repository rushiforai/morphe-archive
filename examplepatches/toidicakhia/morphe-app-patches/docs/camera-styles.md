# Camera Styles — implementation notes

Real-time film/digital/instant/specialty camera effects for Locket Android,
ported from the iOS 2.77.0 implementation analysis and its disassembled
Metal shaders (`cameraRefinement`, `lofiGrid`, VHS tape stages).

## What is implemented

- The film button in the preview’s bottom-start corner has a translucent
  34dp circle and a 48dp touch target. Tap it to open or close the style
  strip above the photo/video controls. **More** opens the full grouped
  sheet (Digital / Film / Instant / Special + Original). Selecting a style
  updates the preview immediately and closing the strip retains the choice.
  A one-time “Pick a camera style” toast serves as the discovery tooltip.
- **Catalog:** Original + 13 iOS presets (`digicam`, `cybershot_w80`,
  `ricoh_gr_iii`, `quicksnap`, `funsaver`, `leica_m6`, `polaroid_600`,
  `instax_mini_12`, `super_8`, `vhs`, `fisheye`, `lofi`, `laptop`) plus
  8 extra curated film recipes.
- **Capture:** the selected recipe grades the scaled bitmap in both stock
  writers (draft-media processor and storage writer main/thumbnail)
  before JPEG/WebP compression, so uploads and thumbnails carry the look.
  Original bypasses all processing.
- **Preview:** tint wash + fade lift + shader-style grain tile + radial
  vignette overlay (approximates the grade). **Fisheye additionally
  warps live frames**: on API 33+ via a RuntimeShader `RenderEffect`
  on the stock preview TextureView (same remap as the still warp;
  applies immediately on style change; based on Dino's private
  locketwidget research); on older API levels the PreviewView surface provider is
  wrapped at the controller's delegation site (`ga2.b` in 2.6.2) and
  frames are rendered through a GLES shader (lens warp + mode-12
  grade + tone curve) on an overlay TextureView while Fisheye is
  selected. Any setup failure delegates to the stock provider before
  a surface is provided, leaving the stock preview untouched (see
  Limitations).

## Rendering pipeline (capture path)

Software copy of the scaled bitmap → optional lens warp → per-pixel grade
(including the recovered tone curve when the recipe defines one) →
optional unsharp mask (sharpRadius/sharpAmount) → optional
blur/halation mix → optional Super 8 leak/dust → setPixels. The warp
runs on the already-scaled/rotated writer bitmap, is rotationally
symmetric (so stock rotation/mirroring order cannot skew it), and is
applied exactly once per writer path. Original bypasses it entirely.
Preview uses the overlay approximation above. Video *frames* are not
GPU-processed (CameraX Recorder bypasses the bitmap writers); video
posters/thumbnails flow through the same image writers and do get graded.

## Recovered vs estimated

Recovered from the disassembled shaders (implemented faithfully):

- Color function structure: luminance `Y = 0.2126R + 0.7152G + 0.0722B`,
  saturation mix, shadow/highlight/midtone masks
  (`1−smoothstep(0.10,0.55,Y)`, `smoothstep(0.45,0.90,Y)`, `4Y(1−Y)`),
  monochrome mode 3 weights (0.25/0.65/0.10), and the per-mode branch
  adjustments (modes 2, 4–8, 10–12) — see `color.frag`.
- Lens warp: `scale = 1 + barrel·r²`, fisheye branch
  `scale = (1 + k·r²)/(1 + 2k)`, `k = max(k, −0.45)`, per-channel
  sampling offset `ca · delta` — see `lens.frag`.
- Lofi kernel: 4-neighbor sharpen, contrast about 0.5, lift, 4×4 Bayer
  ordered dither, final `0.06 + 0.9·x` — see `lofi.frag`.
- Vignette ramp `smoothstep(0.20, 0.72, r)` in short-side units,
  center (0.47, 0.53) for mode 7 else (0.5, 0.5).
- Grain mode families: highlight-emphasis (modes 1–2), midtone-emphasis
  (3/5/6), brightness-fading (others).

Estimated calibration (not recovered — the iOS preset→parameter mapping
and pass order are unverified): which numeric color mode each named
preset uses, exposure-ev offsets, clip thresholds, halation/bloom
strengths, blur amounts, grain sizes/amounts,  leak/dust strengths, and all extra curated
recipe conversions. These live as per-preset fields in `LocketFilmStyle.Preset`
and can be tuned without touching the pipeline.

Fisheye uses the full recovered 2.77.1 (6142) recipe (identifier 12):
saturation 1.12, exposure 0, tones [0, 0.23, 0.50, 0.78, 1] at
tonePositions [0, 0.25, 0.50, 0.75, 1], clip 1, barrel 0, fisheye 0.35,
ca 1/240 (0.00416666688), vignette 0, centerBlur 0, cornerBlur 0,
grain 0.02 (stored as 5.1 eight-bit levels), grainSize 1, darkGrain 0,
chroma 0, halation/bloom 0, sharpRadius 1, sharpAmount 0.6, warmth 0,
postExposure 0, jpegQuality 0.85 (stored for parity; the stock writers
own compression), previewChromaticAberration true. The recipe
identifier is used as the numeric color mode (mode 12 in `color.frag`:
contrast 1.06 about mid-gray with a blue-dependent shift), verified
numerically against the shader in unit tests. The tone curve is applied
piecewise-linearly per channel after the mode grade, and sharpening as
an unsharp mask (`src + amount*(src - gaussian)`); both are host-side
passes whose exact formulas/pass order are not in the recovered Metal
kernel, so the values are recovered but the formulas are the standard
ones. The saved still samples at pixel centers with bilinear filtering
and edge clamping (no black mask at the fixed square corners).

## Limitations

- Live GPU preview interposition exists only for Fisheye. The
  RenderEffect path (API 33+) engages/disengages immediately on style
  change; the legacy GLES surface warp (API < 33) only engages when
  Fisheye is selected at surface-request time — switching styles
  mid-session re-reads the preset per frame (non-Fisheye renders an
  identity copy through the same renderer) until the next surface
  request restores the stock path. The preview warp runs in
  display-frame space; the capture warp on the final bitmap remains
  authoritative. All other styles keep the overlay approximation.
  On-device verification of framing/rotation on front and rear
  cameras is still needed.
- Recorded **video frames** are not graded (recorder writes directly);
  stills, thumbnails and posters are.
- VHS geometry and Super 8 motion are capture-only (still-frame
  leak/dust/grain); no animated preview/recorded-video artifacts.
  Recorded video frames are not graded for any style (the recorder
  bypasses both the bitmap writers and the preview surface).
- Exact iOS preset looks cannot be matched without the app's chosen
  per-preset parameters and pass order, which remain unverified.

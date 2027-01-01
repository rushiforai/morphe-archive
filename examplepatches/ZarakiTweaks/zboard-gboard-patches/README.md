# Z-Board (`zboard-gboard-patches`)

<p align="center">
  <img src="assets/screenshots/preview.png" alt="Z-Board Preview" width="600" />
</p>

**Z-Board** is a customized, frosted-glass keyboard built on Gboard (`com.zboard.gboard`) with a **hybrid Java + Rust native core** (`libzboard_core.so`, `arm64-v8a`), targeting **Android 12–16** with **16 KB ELF page alignment**.

## Highlights in v3.2.4

- **ZT Brand Spacebar Emblem**: Crisp monochrome scalable vector ZT monogram (open circular ring + angular interlocked Z & T) centered on the spacebar, replacing the visual Gemini sparkle icon without affecting Gemini, AI Writer, or voice features.
- **Floating Voice-Typing Bar Alignment**: Horizontally centered relative to actual screen/panel width with equal `16dp` margins (`CENTER_HORIZONTAL`) and clean separation above the keyboard number row.

- **Waveform Alignment & Clipping**: `36dp–40dp` pill height, `12dp` margins, `6dp` vertical padding, `2.5dp` rounded bars with `2.5dp` gap, symmetric peak centering, and clean rounded corner clipping.
- **Battery Drain Fixes**: Throttled voice waveform updates to `~30fps`, stops immediately on pause/dismiss/hide/`ACTION_SCREEN_OFF`, detaches `OnPreDrawListener` immediately in `onServiceFinishInputView()`, and throttles idle `globalLayout` refreshes.
- **Live Blur Auto-Recovery**: Fixes blur permanently locking opaque after transient failures by resetting failure count on open/resume, adding a 2s auto-recovery cooldown and one-shot retry, validating `windowToken` changes, and re-asserting drawable visibility.
- **Native Rust Core (`libzboard_core.so`, 16 KB aligned)**: Powers **StackBlur** wallpaper processing, analytical **damped spring math**, the **0.5s fade-blur window-switch transition**, **AI squircle color/contrast**, and **ARGB blending**, using zero-copy `SetIntArrayRegion` with pure-Java fallback.
- **0.5s Smooth Fade-Blur Window Transitions**: C²-continuous quintic fade, subtle frosted blur bloom, and micro-scale settle when switching keyboard windows (`ABC` ↔ `?123` ↔ Symbols ↔ Emoji ↔ Toolbox ↔ Writing Tools), skipped automatically in Power Saver / reduced motion.
- **AI Writer (Writing Tools & Proofread)**: Integrated Writing Tools panel styled with uniform rounded frosted-glass squircles. Selected/active options render with a vibrant **blue background** and crisp **pure white (`#FFFFFF`) icon & text**, plus Monet-synced primary **`Use this`** CTA button.
- **Z Rambler Voice Waveform**: Real-time voice-synced aurora waveform overlay over the suggestion strip with dBFS audio curve and callback-scoped start/stop handling.
- **Android 12–16 Compatible**: Strict 16 KB ELF `LOAD` segment alignment (`-Wl,-z,max-page-size=16384`), `zipalign -P 16 4`, and Android 16 live frosted-glass backdrop blur via bundled `HiddenApiBypass`.
- **Battery Backup Optimizations**: Zero idle `Choreographer` ticks or background timers, blur radius updates sent to SurfaceFlinger only when integer values change, reused `int[4]` JNI buffers, cached `MaterialButton` reflection handles, and `OnPreDrawListener` detached when hidden.
- **Theme Persistence, `?123`, Emoji Layering & OLED Popups**: Keeps custom skins across layout swaps and view recycling, keeps the emoji strip strictly above the blur/wallpaper root (`translationZ = 0f`), and styles dictionary/spell-check popups for pure OLED dark mode.
- **Custom Wallpaper Support**: Async off-UI-thread import with EXIF orientation correction, Rust-accelerated blur (`0–25px`), opacity (`0–100%`), and adaptive Light/Dark readability dim (`0–80%`).
- **Settings Import/Export & GitHub Updater**: JSON backup/restore of tweaks plus built-in GitHub release checker right inside Z-Board Tweaks settings.

## Download

Get the latest signed & 16 KB page-aligned APK from [**Releases**](https://github.com/ZarakiTweaks/zboard-gboard-patches/releases/latest).

> **Install Note:** Installs side-by-side as `com.zboard.gboard` (`Z-Board`). Your stock system Gboard is untouched.

## Build (Rust Core + Morphe Bundle)

```bash
# Optional: Build native Rust core (arm64-v8a, 16 KB page-aligned)
cd rust/zboard_core
cargo build --release --target aarch64-linux-android

# Build Morphe patch bundle
cd ../..
chmod +x ./gradlew
./gradlew :patches:buildAndroid generatePatchesList --no-daemon
```

## Credits & License

Licensed under **GPL-3.0** ([LICENSE](LICENSE)). Credits:
- [Morphe](https://github.com/MorpheApp)
- [lunar-os/coloros17-gboard-patches](https://github.com/lunar-os/coloros17-gboard-patches)
- [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches)
- [ItosEO/COUI-Kit](https://github.com/ItosEO/COUI-Kit)
- [syedarhamraza/one-dialer](https://github.com/syedarhamraza/one-dialer)

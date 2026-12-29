# Z-Board (`zboard-gboard-patches`)

<p align="center">
  <img src="assets/screenshots/preview.png" alt="Z-Board Preview" width="600" />
</p>

**Z-Board** is a customized, frosted-glass keyboard built on Gboard (`com.zboard.gboard`) with a **hybrid Java + Rust native core** (`libzboard_core.so`, `arm64-v8a`), targeting **Android 12–16** with **16 KB ELF page alignment**.

## Highlights in v3.0.0

- **Native Rust Core (`libzboard_core.so`)**: Pure-Rust, zero-dependency JNI library (`opt-level = 3`, LTO, stripped, `aarch64-linux-android31`) powering **StackBlur** wallpaper processing and analytical **damped spring math**, with automatic pure-Java fallback.
- **Android 12–16 Compatible**: Strict 16 KB ELF `LOAD` segment alignment (`-Wl,-z,max-page-size=16384`) and `zipalign -P 16 4` packaging.
- **Numbers & Symbols (`?123` / `=\<`) Fix**: Keeps custom skins applied across layout swaps that share dimensions and resets in-flight spring animations cleanly.
- **Skin Persistence**: Hardened `onServiceStartInputView()` lifecycle to re-bind observers and immediately re-apply the skin when Gboard recycles views across apps/fields.
- **Emoji Row Layering & Display Fix**: Enforces `translationZ = 0f` on the skin/blur root so the emoji strip always renders above the wallpaper/glass layer, skips emoji/media views in recursive styling, and retries one-time fast-access bar initialization after device unlock.
- **Dark / OLED Dictionary & Spell-Check Popup**: Pure OLED dark surface (`#0B0B0E`), high-contrast light text, and dynamic Monet accent highlights (suggestion strip left untouched).
- **Live Settings & Blur Controls**: Immediate refresh on every toggle, slider, swatch, and reset; invalidated frosted-glass layer redraws; safe preference reads (`ZBoardPrefs`) preventing resets to defaults.
- **Custom Wallpaper Support**: Pick any image with async off-UI-thread import, EXIF orientation correction, Rust-accelerated blur (`0–25px`), opacity (`0–100%`), and adaptive Light/Dark readability dim (`0–80%`).
- **Built-in GitHub App Updater**: Check for the latest Z-Board release right inside Z-Board Tweaks settings.
- **Battery Drain Fixes**: Detaches `OnPreDrawListener` when hidden, refreshes visual tier on Battery Saver changes, and recovers from transient blur failures.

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

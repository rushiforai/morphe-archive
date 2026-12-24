# Z-Board (`zboard-gboard-patches`)

**Z-Board** is a **100% offline, zero-AI Morphe patch bundle** for Gboard (`com.google.android.inputmethod.latin`, primary target `18.8.3.1022711984-release-arm64-v8a`).

## Add to Morphe Manager

https://morphe.software/add-source?github=ZarakiTweaks/zboard-gboard-patches

## Included Patches

1. **Z-Board Package Rename** *(default: ON)* — Installs side-by-side as `com.zboard.gboard` (`Z-Board`) on non-root devices. Disable for root-mounting.
2. **Z-Board UI & Glass** *(default: ON)* — Reuses all verified upstream ColorOS 17 frosted glass, contour glow, rounded top corners, seamless gesture bar, Monet Enter key, outline icons, monochrome popups, sub-panel theming, and registers **Z-Board Tweaks** inside Gboard Settings.
3. **Z-Board OnePlus Motion & Haptics** *(default: ON)* — Cancel-safe analytical damped spring animations (`OnePlus Snappy`, `ColorOS Liquid`, `Classic Flat`), AGSL spotlight isolation (API 33+), and optional O-Haptics (`EFFECT_TICK`).
4. **Z-Board Inline Calculator** *(default: ON)* — Pure-Java offline `BigDecimal` recursive-descent calculator (`ZBoardCalculatorEngine`).
5. **Z-Board Fonts & Emoji Packs** *(default: ON)* — Offline SAF `.ttf` / `.otf` importer (`ZBoardPackManager`).

> **Non-root Emoji Note:** Custom emoji packs (`CBDT`/`COLR` format recommended; Apple `sbix` may not render on all Android versions) style Z-Board's own picker, grid, recent bar, and popups. On non-root Android, sent messages are rendered by `/system/fonts/NotoColorEmoji.ttf`.

## Build

```bash
chmod +x ./gradlew
./gradlew :patches:buildAndroid generatePatchesList --no-daemon
```

## Credits & License

Licensed under **GPL-3.0** (`LICENSE`). Credits:
- [Morphe](https://github.com/MorpheApp)
- [lunar-os/coloros17-gboard-patches](https://github.com/lunar-os/coloros17-gboard-patches)
- [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches)
- [ItosEO/COUI-Kit](https://github.com/ItosEO/COUI-Kit)
- [syedarhamraza/one-dialer](https://github.com/syedarhamraza/one-dialer)

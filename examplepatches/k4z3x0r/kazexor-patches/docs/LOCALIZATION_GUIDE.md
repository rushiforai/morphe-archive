# Aurora X0R v3.0 Global Localization & RTL Engineering Guide

## Architecture Overview
Aurora X0R v3.0 provides a unified, zero-dependency, Android 7–18 (API 24–38) multilingual localization and Right-to-Left (RTL) layout engine shared across **all 14 patched applications** via `shared-ui/`:

- **Source of Truth**: `shared-ui/l10n/manifest.json` + 38 locale catalogs in `shared-ui/l10n/locales/<bcp47>.json` (`173` keys × `38` locales = `6,574` verified strings).
- **Deterministic Generator**: `scripts/gen_aurora_l10n.py` compiles all 38 JSON catalogs into pure 7-bit ASCII `shared-ui/src/main/java/app/zaxor/aurora/AuroraGlobalStrings.java` backed by lazy `AtomicReferenceArray<String[]>` caching (zero unnecessary heap allocation for unused locales, 100% deterministic builds, `--check` drift enforcement).
- **Runtime Resolver**: `AuroraI18n.java` handles:
  - System locale matching with script/region priority (`zh-Hans → zh-CN`, `zh-Hant`/`zh-HK`/`zh-MO → zh-TW`, `pt-BR`/`pt-PT`).
  - Legacy Android ISO 639-1 alias canonicalization (`in → id`, `iw → he`, `tl → fil`, `no → nb`).
  - Safe positional interpolation `AuroraI18n.sf(...)` with automatic escaping of literal `%` characters (such as `100%` or Turkish `%100`) so `String.format` never throws `UnknownFormatConversionException`.
  - Diacritic- and script-aware search folding (`foldForSearch`) covering Vietnamese (`đ/Đ`), Turkish (`İ/ı/ş/ğ/ç/ö/ü`), German (`ß`), Polish (`ł/Ł`), Nordic (`ø/æ`), and Arabic Alef/diacritic variants.
- **Searchable Native-Script Picker**: `AuroraLanguagePickerDialog.java` lists **Follow System** plus all 38 languages in their native scripts (`العربية`, `日本語`, `한국어`, `Tiếng Việt`, `Русский`, `हिन्दी`, etc.), displays explicit `RTL` badges on RTL locales, supports instant search by native name, English name, region, or BCP-47 code, and applies immediately without requiring an app restart.
- **Full RTL Mirroring (`ar`, `fa`, `he`, `ur`)**:
  - `AuroraI18n.applyLayoutDirection(root, effLang)` flips root layout direction across every Aurora modal and all 14 host app settings hubs.
  - All shared-ui components use `setMarginStart`/`setMarginEnd`, `setPaddingRelative`, and `View.TEXT_ALIGNMENT_VIEW_START`.
  - Directional vector icons (`BACK`, `CHEVRON`) mirror horizontally in RTL (`AuroraGraphics.IconMedallionView` & `AuroraComponents.makeIconButton`).
  - Custom canvas widgets (`AuroraSwitch`, `AuroraSlider`, `makeProgressMeter`) mirror thumb travel and progress fills natively in RTL.

## Updating Translations
1. Edit `shared-ui/l10n/locales/<locale>.json` (keep keys identical to `en.json`).
2. Regenerate the compiled catalog:
   ```bash
   python scripts/gen_aurora_l10n.py
   ```
3. Run the strict localization quality gate (also enforced in CI):
   ```bash
   python scripts/localization_quality_gate.py --root . --strict
   ```
4. Run unit tests verifying all 38 locales & placeholder interpolation:
   ```bash
   ./gradlew :extensions:zalo:testDebugUnitTest --tests '*AuroraDesignSystemTest*'
   ```

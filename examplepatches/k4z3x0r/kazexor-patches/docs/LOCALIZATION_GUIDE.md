# Aurora X0R Universal Global Localization & RTL Engineering Guide

## Native Translation Review Rollout

`docs/l10n/translation-review-plan.json` provides the first review queue across writing systems and regions. It is a rollout starting point, not a demand ranking. A locale counts as human-reviewed only after a native reviewer records their identity, review date, and SHA-256 of the exact locale file in `docs/l10n/translation-review-status.json`.

Validate review records with:

```bash
python scripts/translation_review_gate.py --root .
```

The regular CI check validates records without blocking development on pending reviews. Use `--require-reviewed` for a release that requires every supported locale to have human approval.

## Localization Performance Budgets

CI enforces these limits:

- Generated `AuroraGlobalStrings.java`: at most **1.5 MiB**.
- Each compressed language pack: at most **64 KiB**; all packs together: at most **8 MiB**.
- Release `.mpp` bundle: at most **80 MiB**.
- Locale search p95 below **200 ms** and language picker create/show/main-loop p95 below **1 s** in Robolectric.

These JVM timing checks are regression guards, not physical-device first-frame measurements. The `.mpp` check measures the exact artifact named by the generated patch catalog.

## Architecture Overview
Aurora X0R provides a unified, zero-dependency, Android 7–18 (API 24–38) universal localization and Right-to-Left (RTL) layout engine shared across **all 4 patched Android applications** via `shared-ui/`:

- **Global Language Discovery (`scripts/universal_language_discovery.py`)**:
  - Cross-references authoritative registries: **IANA Language Subtag Registry**, **SIL ISO 639-3**, **ISO 15924**, and **Unicode CLDR** (`availableLocales`, `likelySubtags`, `parentLocales`, English names & territories).
  - Inventories **8,278+ documented languages** and **659+ CLDR/XOR locales** with explicit disposition statuses (`VERIFIED`, `PARTIALLY_SUPPORTED`, `TRANSLATION_PENDING`, `DISCOVERED`, `BLOCKED`, `UNSUPPORTED`).
- **Translation Pipeline & Memory (`scripts/universal_translation_engine.py`)**:
  - Maintains `docs/l10n/terminology-glossary.json`, `docs/l10n/translation-memory.json`, `docs/l10n/translation-completeness.json`, `docs/l10n/translation-quality-report.json`, and SHA-256-verified data-only `.json.gz` language packs in `docs/l10n/packs/` (`docs/l10n/language-pack-manifest.json`).
- **Scalable Runtime (`shared-ui/src/main/java/app/zaxor/aurora/`)**:
  - `AuroraGlobalStrings.java`: Deterministic 7-bit ASCII compiled catalog for verified embedded locales (`222` distinct languages + `26` regional/script variants = `248` locales × `204` keys = `50,592` verified strings) with lazy `AtomicReferenceArray<String[]>` caching.
  - `AuroraLocaleRegistry.java`: Compact Base64+GZIP TSV registry (`~21 KB`) containing all **659+ CLDR/XOR locales**, parent-locale inheritance chains, script metadata, and global RTL script detection (`Arab`, `Hebr`, `Syrc`, `Thaa`, `Nkoo`, `Adlm`, `Mand`, `Samr`, `Mend`, `Rohg`, `Yezi`).
  - `AuroraLanguagePackManager.java`: Data-only, SHA-256-verified offline/external language pack loader in `files/aurora_l10n/packs/` with `.bak` rollback (zero executable code loading, non-root).
  - `AuroraI18n.java`: Android `LocaleList` (API 24+) + legacy `Locale.getDefault()` resolution, parent-locale fallback, `bidiIsolate` (Unicode FSI/PDI `\u2068...\u2069`), CLDR/ICU formatting (`formatNumber`, `formatPercent`, `formatDate`, `compareLocaleAware`, `normalizeNfc`), and diacritic-/script-aware `foldForSearch`.
  - `AuroraLanguagePickerDialog.java`: Futuristic **Language & Region Center** with windowed lazy rendering (40-item pages), filter chips (`Active`, `All`, `Regional`, `RTL`, `Favorites`, `Recent`), native-script + English + BCP-47 + region + script search, favorite star persistence, completeness badges, `Restore System Language`, and `Report Translation Issue` wired to `AuroraSupportCenterDialog`.

## Updating & Validating Translations
1. Refresh authoritative registries (optional):
   ```bash
   python scripts/universal_language_discovery.py --refresh
   ```
2. Run translation pipeline, glossary, translation memory, and `.json.gz` pack generation:
   ```bash
   python scripts/universal_translation_engine.py
   ```
3. Regenerate `AuroraGlobalStrings.java` and `AuroraLocaleRegistry.java`:
   ```bash
   python scripts/gen_aurora_l10n.py
   ```
4. Run the strict localization quality gate (also emits `docs/l10n/localization-release-validation.json`):
   ```bash
   python scripts/localization_quality_gate.py --root . --strict
   ```
5. Run unit tests verifying all verified locales, RTL scripts, Bidi isolation, formatting, and language pack overrides:
   ```bash
   ./gradlew :extensions:zalo:testDebugUnitTest --tests '*AuroraDesignSystemTest*'
   ```

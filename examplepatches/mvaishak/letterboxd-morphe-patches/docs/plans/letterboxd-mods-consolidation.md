# Letterboxd Mods consolidation

## Scope
Consolidate brighter Watched-by stars, smooth credits, rating slider haptics,
Copy lists, and Change app icon into Letterboxd Mods. Keep substantial features
optional. Rename IMDb film details and shorten all public Morphe descriptions.
Build and install Letterboxd Test on 3.6.15 over wireless ADB; do not push or merge.

## Patch selection and descriptions
- Files: `patches/src/main/kotlin/app/template/patches/letterboxd/` (core,
  bundled patches, and public descriptions).
- Dependencies: start from dev `f4c7464`; preserve optional feature selection.
- Check: `./gradlew buildAndroid generatePatchesList`; inspect generated metadata
  outside tracked generated files and patch core-only plus full selections.

## Runtime preferences and guidance
- Files: extension settings Prefs, ModSettingsView, FeatureGuide, ModWelcome;
  rating haptics hook and watched-by star hook as needed.
- Dependencies: bundled hooks must avoid dependency cycles and preserve existing
  feature preferences; new haptics default off.
- Check: build; targeted host checks; device toggle persistence and opening Mods
  by holding the settings gear on the profile.

## Candidate and device
- Files: timestamped output under `OG APKs/Letterboxd/`, existing test signer.
- Dependencies: zero failed patches; same test package/certificate.
- Check: clone package and DEX verification; `adb install -r --no-incremental`;
  installed version, launch, Mods entry point and new switches.

## Verification completed
- `./gradlew buildAndroid` passed after consolidation and after the haptics API guard.
- Generated bundle metadata contains 13 public patches; the five bundled tweaks
  no longer appear as separate choices. Generated tracked files were restored.
- Core-only application passed on 3.6.7, 3.6.9, 3.6.14, and 3.6.15 with no
  optional public patches selected. Full 3.6.15 selection passed without forcing.
- `ANDROID_SERIAL=192.168.1.126:40783 python3 extensions/extension/src/testHost/device/config_transfer.py`
  passed, including backup/restore of the new feature switches.
- Code review found an existing unguarded Android 12 vibration-service access;
  the amplitude path is now gated to Android 13+, with native haptic fallback.
- Final signed clone preserves package, label, test signing certificate, and all
  19 patched DEX files. Wireless `adb install -r --no-incremental` succeeded.
- Holding the profile settings gear opened Mods on the final APK. Both new
  switches retained their values through process restart and APK update. Restored
  the initial states (brighter stars on, slider haptics off) and left Mods open.
- The updated list-style What's New appeared on the final build; its opening
  instructions and renamed IMDb patch match the new selection.
- Evidence: `OG APKs/Letterboxd/2026-12-23_190109-mods-consolidation/`.
- No push or merge is part of this local test request.

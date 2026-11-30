# Morphe Patching Guide (Bettercord & Any Android App)

This workspace includes everything required to develop, inspect, compile, verify, and ship Morphe patches both for **Discord (Bettercord)** and for **any other Android APK/APKM**.

## Workspace Layout

- `Better-cord/` — Bettercord patch suite for **Discord 352.17 - Stable**:
  - `patches/src/main/kotlin/app/bettercord/patches/` — Bytecode & resource patches (`DiscordPatches.kt`, `MediaPatches.kt`, `PrivacyPatches.kt`, `BrandingPatches.kt`, `PasskeyPatches.kt`)
  - `extensions/` — On-device Android DEX extensions (`compat_relocate.kt` strips/relocates Kotlin helper dependencies so extensions have zero host `kotlin/` stdlib conflicts)
  - `patches/src/main/resources/bettercord/bootstrap.js` + `i18n/` — Bettercord offline React Native runtime and all 29 localized language packs
  - `scripts/build.py` — Builds extensions -> `.mpe`, compiles `HbcPrelude`, bundles all patches -> `patches/build/libs/patches-*.mpp`
  - `scripts/verify_apk.py` — Runs `morphe-cli` against a stock APKM and validates DEX/HBC98/manifest integrity with `VerifyApkKt` & `PrivacyTestKt`
  - `scripts/hbc/port_check.py` — Verifies every Metro module ID and HBC98 privacy target against a target `index.android.bundle`
  - `tests/ui/shot.cjs` — Renders every Bettercord UI screen and Discord integration scene in headless Chromium with Discord's own icons, fonts, and color tokens
- `morphe-kit/` — Universal toolkit for **any** Android app:
  - `inspect_app.py` — Extracts DEX files from `.apk` / `.apkm` and runs `DexInspectKt` (`methods`, `body`, `callers`, `strings`)
  - `new_patch_project.py` — Scaffolds a standalone Morphe `.mpp` + `morphe-cli` build/patch project for any package name

---

## Authoring Bytecode & Resource Patches Safely

1. **Always insert labeled smali blocks at index `0`**
   Morphe Patcher's `MutableMethod.addInstructions(index, smali)` has an offset resolution bug for `:label` branches whenever `index > 0`.
   - If you need labels (`if-eqz`, `:label`), pass `index = 0` and branch on an argument or field value first.
   - Only pass `index > 0` for straight-line code with **zero** labels (e.g. direct `const` + `invoke-static` calls).

2. **Watch `packed-switch-payload` alignment in R8-merged methods**
   R8 merges multiple switch cases and lambdas into single methods with `packed-switch-payload` tables that must stay 4-byte aligned. Re-run `VerifyApkKt` after any edit to confirm valid DEX branch alignment and register counts.

3. **Zero host Kotlin stdlib dependencies in Android extensions**
   Host APKs shrink/rename Kotlin stdlib (`Intrinsics` -> obfuscated short names, `Ref$*Ref` stripped). In `extensions/`:
   - Prefer `java.util.*`, `java.lang.String`, primitive arrays, and Java `Objects.equals`.
   - Never rely on `MutableMap` casts (`TypeIntrinsics.isMutableMap`), Kotlin lambdas capturing `Unit.INSTANCE`, or `Ref$*Ref` boxes.
   - `scripts/compat_relocate.kt` automatically relocates compiler-emitted `Intrinsics`/`DefaultConstructorMarker` per extension and fails the build if any forbidden `kotlin/` type remains.

4. **Porting Bettercord to a Newer Discord APKM**
   - Extract `base.apk` (`assets/index.android.bundle` + `classes*.dex`) and run `scripts/hbc/port_check.py` to auto-locate Metro IDs and HBC98 global/privacy functions.
   - Update `HbcPrelude.kt`, `HbcPrivacy.kt`, and `bootstrap.js` module tables (`tests/ui/entry.jsx` + `tests/ui/scenes.jsx` stay synced).
   - Use `DexInspectKt` (`work/tools/dex-inspect.jar`) to resolve R8-renamed Java/Kotlin classes referenced by `DiscordPatches.kt`, `MediaPatches.kt`, and reflection calls in `extensions/`.
   - Validate end-to-end with `scripts/build.py`, `scripts/verify_apk.py`, and `STRICT=1 node tests/ui/shot.cjs --all`.

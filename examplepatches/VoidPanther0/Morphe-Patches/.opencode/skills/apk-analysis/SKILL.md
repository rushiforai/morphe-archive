---
name: apk-analysis
description: Decompile Java/Kotlin/Flutter/native APKs, trace obfuscated methods, and find exact patch targets. Load before target hunting.
---

# APK Analysis

## When to Use
- Any APK reverse-engineering task requiring decompilation/smali analysis.
- Target behavior detection across ads, entitlements/paywalls, telemetry,
  UI/theme/visuals, nags/popups, privacy/hardening, re-signing/integrity, and
  native/cross-platform code.
- Detection of `libapp.so`, `libflutter.so`, `flutter_assets`, React Native
  `index.android.bundle`, Unity `libil2cpp.so` / `global-metadata.dat`, or plain
  native `.so` targets.

## Primary Workflow: `tools/auto_extract.py`
Use the shipped extractor first. It is stdlib-only and handles `.apk`, `.apkm`,
`.xapk`, `.apks`, apktool decode, architecture detection and the 8-category
scan in one process. **When `tools/auto_extract.py` is available, do not run
manual `grep`/`find`/`rg`/`apktool` loops to hunt targets.**
```bash
python tools/auto_extract.py app.apk --out workspace/<app>/targets.md
python tools/auto_extract.py app.apkm --app <app> --out workspace/<app>/targets.md
python tools/auto_extract.py --decoded workspace/<app>/smali --out workspace/<app>/targets.md
python tools/pipeline.py auto-extract app.apk --app <app>
```
It writes a compact, ranked `targets.md` grouped by category with exact class
descriptors, method descriptors, short smali context, resource IDs, manifest
evidence and native/cross-platform signals. Temp unpack trees are cleaned up
automatically.

## Required Targets
- A usable `targets.md` contains **5-20+ actionable targets** spread across the
  categories that apply to the app, not a single favorite method.
- Every target must include: category, confidence, exact class descriptor,
  method descriptor or resource ID, short evidence, suggested hook and
  patchability (`client-side` vs `server-validated / NOT client-patchable`).
- If the count is below 5 for an app that clearly has ads/entitlements/telemetry,
  treat the scan as incomplete and inspect the decoded tree or rerun with a
  higher `--max-targets` / `--per-category`.

## Follow-up Work (only when auto_extract output is thin)
1. Record recon facts in `workspace/<app>/recon.json`: package name, version,
   `minSdk`, `targetSdk`, splits and native libraries. Treat manifest package
   and Play listing ID as separate values.
2. Read the relevant lines around a target in `workspace/<app>/smali*` to confirm
   the deciding method, register usage and exact instructions.
3. Map any extra Java descriptor to smali:
   `com.example.app.ads.AdGate -> smali/com/example/app/ads/AdGate.smali`.
4. Choose update-surviving anchors: unique string constants, stable library
   calls, field types, interfaces, resource IDs, opcode neighbors (never exact
   register numbers or obfuscated names).

## Verification Rules
- Never recommend a `[SERVER-VALIDATED]` target as patchable client-side;
  classify the mechanism first (local check vs server verdict).
- Never copy real third-party app package names; use `com.example.app` only.
- Never dump whole smali/jadx trees into chat; keep evidence short.
- Never use obfuscated class or method names as fingerprint traits.
- Never write patch code or run Gradle; that belongs to `@patch-coder`.

## References (load on demand)
- `references/smali-tracing.md` - narrow smali tracing when auto_extract output
  needs confirmation.
- `references/flutter-blutter.md` - Flutter/Blutter staging, Dart snapshot and
  ARM64 byte evidence.
- `references/native-so.md` - native `.so` detection, `JNI_OnLoad`, build-time
  and runtime binary patching.
- `references/security-bypass.md` - re-sign risks, `X-Android-Cert`, Digital
  Asset Links, PairIP license/VM checks.

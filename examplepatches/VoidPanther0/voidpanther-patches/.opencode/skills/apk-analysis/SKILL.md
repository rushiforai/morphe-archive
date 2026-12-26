---
name: apk-analysis
description: Decompile Java/Kotlin/Flutter/native APKs, trace obfuscated methods, and find exact patch targets. Load before target hunting.
---

# APK Analysis

## When to Use
- Any APK reverse-engineering task requiring decompilation/smali analysis.
- Target behavior detection across ads, entitlements/paywalls, telemetry, UI/theme/visuals, nags/popups, privacy/hardening, re-signing/integrity, and native/cross-platform code.
- Detection of `libapp.so`, `libflutter.so`, `flutter_assets`, React Native `index.android.bundle`, Unity `libil2cpp.so` / `global-metadata.dat`, or plain native `.so` targets.

## Mandatory Pre-Scan Tier Gate
When the user asks to find patches ("find patches", "find all patches", "scan APK"), ask them to pick a discovery tier **before** scanning or writing patch code, unless they already named a tier in their prompt:
- **Small (5+)**: at least 5 quick, safe, high-confidence client-side patches (Ads, Telemetry, basic UI/UX tweaks, basic flags).
- **Medium (8-10+)**: at least 8-10 patches covering core feature unlocks, client-side pro/premium flags, export/download locks, and basic checks.
- **High (15+)**: at least 15 deep patches including Native `.so`, Flutter/Blutter, React Native, anti-tamper/PairIP/Play Integrity/root bypass, and mock/fake API response hooks.
- **Full / All Possible (Exhaustive)**: do not stop early; sweep entire APK across every category and list all viable patches found (even 50-100+), grouped by category, then offer batch-by-batch implementation.
- **Custom**: only search and build the exact features requested by the user.

Minimum Quota Rule: for Small/Medium/High, keep scanning across categories until the minimum is met or exceeded. If the APK genuinely has fewer total candidates, explicitly note the cap and why.

## Primary Workflow: `tools/auto_extract.py` (Mandatory First Step)
Use the shipped extractor first. `tools/` helpers are mandatory before raw `jadx`/`apktool`; they are stdlib-only and handle `.apk`, `.apkm`, `.xapk`, `.apks`, apktool decode, architecture detection and the 7-surface scan in one process. **Do not run manual `grep`/`find`/`rg`/`apktool` loops to hunt targets while `tools/auto_extract.py` or `tools/pipeline.py` exists.**
```bash
python tools/auto_extract.py app.apk --out workspace/<app>/targets.md
python tools/auto_extract.py app.apkm --app <app> --out workspace/<app>/targets.md
python tools/auto_extract.py --decoded workspace/<app>/smali --out workspace/<app>/targets.md
python tools/pipeline.py auto-extract app.apk --app <app>
```
It writes a compact, ranked `targets.md` grouped by category with exact class descriptors, method descriptors, short smali context, resource IDs, manifest evidence and native/cross-platform signals. Temp unpack trees are cleaned up automatically.

## Exhaustive Multi-Domain Sweep (7 surfaces)
Scan all 7 surfaces in structured passes (tool-first; no raw decompiled tree dumps):
1. Ads & Analytics/Telemetry
2. Billing, Subscriptions & Entitlements
3. Feature Flags & Remote Config (FirebaseRemoteConfig, SharedPreferences, MMKV, JSON/DTO models)
4. Network / API Interceptors (OkHttp, Retrofit, Ktor)
5. Security & Integrity (PairIP, Play Integrity, Root/Emulator, SSL Pinning)
6. UI, Media & Behavior Tweaks
7. Native / Cross-Platform (`lib/*.so`, `libapp.so` Flutter, `index.android.bundle` React Native)

## Required Targets
- A usable `targets.md` contains tier-appropriate actionable targets spread across applicable surfaces (Small 5+, Medium 8-10+, High 15+, Full = all viable).
- Every target must include: category, confidence, exact class descriptor, method descriptor or resource ID, short evidence, suggested hook, and feasibility tag:
  - `[CLIENT-SIDE]`: purely local check/flag; directly patchable in Smali/Kotlin or native `.so`.
  - `[FAKE-REQUEST / MOCK-RESPONSE]`: app relies on HTTP/JSON fields (`isPremium`, credits, quota, HTTP status codes); patchable via response/model rewriting or interceptor hooks.
  - `[SERVER-SIDE ONLY]`: server-enforced asset streaming or server-validated transactions where client patching cannot unlock the feature; flag clearly upfront so tokens are not wasted writing dead patches.
- If quota is not met for a normal app, inspect why (decoded tree missing, `--max-targets` cap, unsupported framework) and rerun with a higher cap or document the exception.

## Follow-up Work (only when auto_extract output is thin)
1. Record recon facts in `workspace/<app>/recon.json`: package name, version,
   `minSdk`, `targetSdk`, splits and native libraries. Treat manifest package
   and Play listing ID as separate values. Use `python tools/intake.py --package <pkg> --recon <apk>` or `python tools/pipeline.py auto-extract ...` when needed.
2. Read only the relevant line ranges around a target in `workspace/<app>/smali*`
   (`rg -n`, `sed -n`, Read `offset`/`limit`) to confirm the deciding method,
   register usage and exact instructions.
3. Map any extra Java descriptor to smali:
   `com.example.app.ads.AdGate -> smali/com/example/app/ads/AdGate.smali`.
4. Choose update-surviving anchors: unique string constants, stable library
   calls, field types, interfaces, resource IDs, opcode neighbors (never exact
   register numbers or obfuscated names).

## Verification Rules
- Never scan or write patch code before the tier gate is satisfied (unless tier already named by user).
- Never dump raw bulk stdout or whole decompiled files into context when a `tools/` script or targeted `rg`/`sed` range can filter or verify the result.
- Every candidate must carry a feasibility tag. Never recommend `[SERVER-SIDE ONLY]` as patchable; flag reason and non-client strategy.
- Classify mechanism before proposing hook: local check/flag = `[CLIENT-SIDE]`; HTTP/JSON/model/status field = `[FAKE-REQUEST / MOCK-RESPONSE]`; server-enforced verdict/asset/transaction = `[SERVER-SIDE ONLY]`.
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

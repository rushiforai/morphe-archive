# KazeXor Omega — Significant Architecture Decisions (ADRs)

- **Generated:** `2026-12-15T20:49:30Z`

## ADR-01: Post-`super.onCreate(Bundle)` Activity Interception (`SafeMethodHook`)
- **Problem:** Returning `return-void` at instruction index `0` of `Activity.onCreate(Bundle)` skips `super.onCreate(Bundle)`, causing `android.util.SuperNotCalledException` on Android, while writing `v0` without checking `availableLocalScratchRegisters()` clobbers `p0` on 0-local methods (`java.lang.VerifyError`).
- **Decision:** Scan forward to `invoke-super ...->onCreate(Landroid/os/Bundle;)V`, verify `p0` integrity and locate an untouched local scratch register in `[0, superIdx + 1)`, and inject immediately at `superIdx + 1` (with 0-scratch `invoke-static/range {p0 .. p0}` fallback).

## ADR-02: Dual Continuity / Side-by-Side `.x0r` Clone Device Verification Strategy
- **Problem:** On physical device `49d8c506`, 7 target apps share the Morphe continuity signing certificate (`9740dbe3...`) while 12 target apps are stock Play Store multi-split installs containing user state.
- **Decision:** Never uninstall stock user apps or wipe data. Pull rollback backups and perform in-place `adb install -r` upgrades on the 7 continuity apps, and build/sign `.x0r` `--clone` packages (`kazexor-local-test.jks`, `zipalign -p 4`, v1+v2+v3) for side-by-side testing and stock-vs-patched benchmarking on the 12 stock apps.

## ADR-03: Multi-Generation Structural Compatibility for Locket `2.5.0`
- **Problem:** Locket `2.5.0` migrated from React Native/Hermes/Glide to pure Kotlin/Compose/Coil 3/Media3, while 40+ unit tests validate 1.247.3/2.2.3 compatibility fixtures.
- **Decision:** Retain optional RN/Hermes branches without early `return@execute` aborts and bind structural non-obfuscated Kotlin/Coil 3/Media3/`WidgetPushService` hooks for `2.5.0`.

## ADR-04: Section 22 Security & Entitlement Boundary Enforcement
- **Problem:** Legacy WARP (`SSL_PINNING_BYPASS`, `UNLIMITED_UI_PREVIEW`) and CapCut (`GeneratorRemoveWatermarkConfig`) stubs touched TLS certificate pinning or subscription config classes.
- **Decision:** Remove those hooks completely, classify paid/entitlement/DRM/pinning bypasses as `EXCLUDED`, and replace them with TLS-verified `/cdn-cgi/trace` diagnostics and CapCut's free-tier default-ending (`setNeedEpilogue`) controls.

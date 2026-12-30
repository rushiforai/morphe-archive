# Cloud Android Emulator End-User QA

This directory drives real patched X Enhanced APKs (`com.twitter.android.xenhanced` Clone and `com.twitter.android` Standard) on GitHub Actions KVM Android emulators (`ubuntu-latest` + `reactivecircus/android-emulator-runner@v2`, API 34 `x86_64`) using `callstack/agent-device`, `mobile-dev-inc/maestro` (`maestro-smoke.yaml`), and `adb`.

## Why emulator execution requires repository secrets

`mjyoke1111/x-enhanced` ships open-source Morphe patches (never proprietary X APKs). To patch and boot a real X APK in CI, configure **either**:

1. **Direct APK/APKM URL**: `STOCK_X_APK_URL` pointing to a stock X `12.48.1–12.51.0-prod.01` complete APKM/APK bundle (including `x86_64` or `arm64-v8a` + Houdini / multi-arch splits; note hosted x86_64 CI emulators require x86_64 or arm64 translation support), **or**
2. **Cloudflare R2 private bucket** (same keys documented in `docs/r2_updater_setup.md`): `R2_ENDPOINT`, `R2_ACCESS_KEY_ID`, `R2_SECRET_ACCESS_KEY`, `R2_BUCKET` (storing `stock/x-latest.apkm`).

Optional secrets for authenticated in-feed X journeys:
- `ANTHROPIC_API_KEY` (to also run `pierridotite/mobile-agent-testers` 20-persona exploration alongside `callstack/agent-device`).
- `X_TEST_AUTH_TOKEN` / `X_TEST_CT0` (seeded session tokens for sandboxed test account journeys; X login CAPTCHAs/anti-bot gates are never bypassed).

When no stock X APK secret is configured, `.github/workflows/e2e-android-emulator.yml` explicitly outputs and uploads a **Cloud Blocker Report** (`blocker-report.json`) and fails by default (`fail_on_missing_apk: true`) rather than claiming Android E2E coverage passed.

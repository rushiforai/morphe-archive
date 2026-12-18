# Cloud Android Emulator End-User QA (`gphotos-ultimate`)

This directory drives real patched Google Photos APKs (`app.morphe.android.apps.photos` alongside MicroG-RE or root native Play Services) on GitHub Actions KVM Android emulators (`ubuntu-24.04` + `reactivecircus/android-emulator-runner@v2`, API 34 `x86_64`) using `callstack/agent-device`, `mobile-dev-inc/maestro` (`maestro-smoke.yaml`), and `adb`.

## Why emulator execution requires repository secrets

`mjyoke1111/gphotos-ultimate` ships open-source Morphe patches (never proprietary stock Google Photos APKs). To patch and boot a real Google Photos APK in CI, configure **either**:

1. **Direct APK/APKM URL**: `STOCK_GPHOTOS_APK_URL` pointing to a stock Google Photos `8.0.0.1011730683–8.4.0` APK/APKM, **or**
2. **Cloudflare R2 private bucket**: `R2_ENDPOINT`, `R2_ACCESS_KEY_ID`, `R2_SECRET_ACCESS_KEY`, `R2_BUCKET` (storing `stock/gphotos-latest.apk`).

Optional secrets:
- `OPENAI_API_KEY` / `ANTHROPIC_API_KEY` / `OPENROUTER_API_KEY` / `GEMINI_API_KEY` (vision-driven Android exploration alongside `callstack/agent-device`).

When no stock APK secret is configured, `.github/workflows/e2e-android-emulator.yml` outputs and uploads a **Cloud Blocker Report** (`blocker-report.json`) and fails by default (`fail_on_missing_apk: true`) rather than claiming Android E2E coverage passed.

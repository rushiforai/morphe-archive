# Android device compatibility and localization checks

The normal CI suite validates source and Android builds. The optional **Android Device & Localization Smoke** workflow adds real-device install/launch/crash checks and captures screenshots for English, Vietnamese, and Arabic.

## Runner setup

Register one isolated self-hosted GitHub Actions runner per Android API level and label it `self-hosted`, `android-device`, and `android-api-<API>` (the initial matrix is API 24, 29, 32, 35, and 38). Each runner needs Python 3, Android platform-tools, Android build-tools (`aapt`), and an authorized attached test device. Run the service under the same host account and shared coordinator state directory used by other device sessions; the smoke script acquires a FIFO lease and executes every device-affecting ADB command through `scripts/device_coordinator.py`. Dispatch the workflow with an HTTPS APK URL and its independently computed SHA-256. Keep test devices free of personal accounts and data.

The workflow requires the stock target app to be installed first, replaces it with `adb install -r`, launches it, checks AndroidRuntime fatal exceptions, and records device model/API. It does not uninstall the app, clear app data, or clear the shared Logcat buffer. On API 33 and later, it switches the app locale for each screenshot. Older Android versions capture their configured device locale; use separate preconfigured locale devices when validating localized behavior on those releases.

Screenshots and JSON results are uploaded as a private workflow artifact for 14 days. A captured image is evidence for review, not an automated visual approval. No compatible devices are attached to ordinary hosted CI, so device results stay pending until these runners are configured.

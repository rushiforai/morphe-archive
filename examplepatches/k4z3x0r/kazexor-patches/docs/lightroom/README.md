# Lightroom Mobile X0R (`com.adobe.lrmobile`)

- **Verified Target Versions:** `12.0.02`, `11.5.31`, `6.2.1` (real APK patched & verified on non-root Android 12L), `experimental`
- **Live Patch Count:** **10 strictly non-entitlement policy-clean patches (1 Aurora X0R v4.0 Control Hub + 9 workspace/EXIF/telemetry/display/privacy/system patches)**
- **Extension Module:** `extensions/lightroom/` -> `extensions/lightroom.mpe` (`LightroomSettingsActivity`, `zaxor-lightroom://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Verification & Real-APK Evidence:** Lightroom `6.2.1` Clone `13d2db37...` (`92.12 MB`, `5/5` DEX OK, `10/10` `--validate` PASS) — **Non-Root Android 12L PASS** (`127.0.0.1:16544`, `SU=NO_SU`, `hub_pid=11777`, `0` fatals); on Xiaomi Android 15 `49d8c506`, MIUI Play Protect rejected legacy 2021 `6.2.1` (`INSTALL_FAILED_VERIFICATION_FAILURE`); modern `12.0.02` stock APK is `APK_SOURCE_GATED`.
- **Strict Policy & Security Boundaries:** Strictly preserves Adobe Creative Cloud / Premium paid subscriptions, cloud sync entitlements, and authentication.
- **Attributions:** `hoodles/morphe-patches`, `mich111discord/MightyMichs-Patches` (audited; clean-room strictly non-entitlement implementation by K4Z3X0R/kazexor-patches).

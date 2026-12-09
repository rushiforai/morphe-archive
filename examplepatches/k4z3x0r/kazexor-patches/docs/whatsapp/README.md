# WhatsApp X0R (`com.whatsapp`)

- **Verified Target Versions:** `2.26.48.75` (`versionCode 264807549`, universal 4-ABI, dual-device verified) & `2.26.47.82` (`versionCode 264708200`, 15 DEX)
- **Live Patch Count:** **24 policy-compliant non-root patches** (1 Aurora X0R v3.5 Control Hub + 23 runtime/build features)
- **Extension Module:** `extensions/whatsapp/` -> `extensions/whatsapp.mpe` (`WhatsAppSettingsActivity`, `zaxor-whatsapp://settings`, 53 languages + 4 RTL, 5-mode Theme Studio, Support Center, Contact Notes & Quick Replies Vault)
- **Strict Policy & Privacy Boundary:** Ephemeral privacy bypasses (`ViewOnceUnlock`, `AntiViewOnce`, `AntiDetector`) and root/Xposed/hidden-API hacks are **strictly EXCLUDED** and never implemented.
- **Verification:** `:extensions:whatsapp:testDebugUnitTest`, `WhatsAppExtensionSyncTest`, `ExtensionBridgeVerificationTest`, `:patches:checkAndroidApi` (API 26+), live APK patch (`22/22` applied across 129,236 classes, `apksigner RC=0`, `dexdump 17/17 PASS`), dual-device E2E verified on physical Android 15 ARM64 (`pid=28427`) and genuine Non-Root Android 12L `x86_64` (`pid=6510`, `verr=0`, `fatals=0`).
- **GPL-3.0 Attributions:** `mich111discord/MightyMichs-Patches`, `BOPBOP-glitch/WhatsApp-share`.

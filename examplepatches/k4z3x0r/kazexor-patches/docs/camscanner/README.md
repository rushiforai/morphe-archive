# CamScanner X0R (`com.intsig.camscanner`)

- **Verified Target Versions:** `7.29.6.2611250000`, `7.27.0.2609220000`, `7.24.5.2608200000`, `experimental`
- **Live Patch Count:** **10 non-root policy-clean patches** (1 Aurora X0R v4.0 Control Hub + 9 runtime/build features)
- **Extension Module:** `extensions/camscanner/` -> `extensions/camscanner.mpe` (`CamScannerSettingsActivity`, `zaxor-camscanner://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Zero-R8 & Crash-Safe Telemetry:** Matches all 4 unobfuscated `com.intsig.advertisement.interfaces.interceptor.*` classes plus guards BOTH `LogAgent.Init()` AND `LogAgent.record()` to prevent the `heval99` #204 uncaught uninitialized-logger crash on 7.29.6, alongside Recents `FLAG_SECURE` document protection.
- **Strict Policy Exclusions & Honest Runtime Note:** Paid Premium/Yearly unlocks, PDF watermark removal, cloud sync certificate MD5 spoofing, and piracy/anti-tamper warning bypasses are strictly excluded.
- **GPL-3.0 Attributions:** `heval99/Heval-Morphe-Patches`, `rushiforai/morphe-patches`.

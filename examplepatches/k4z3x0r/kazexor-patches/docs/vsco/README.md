# VSCO X0R (`com.vsco.cam`)

- **Verified Target Versions:** `501.2` (real APK patched & dual-device verified), `489.1`, `experimental`
- **Live Patch Count:** **10 non-root policy-clean patches (1 Aurora X0R v4.0 Control Hub + 9 feed/media/privacy/UX/system patches)**
- **Extension Module:** `extensions/vsco/` -> `extensions/vsco.mpe` (`VscoSettingsActivity`, `zaxor-vsco://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Verification & Real-APK Evidence:** VSCO `501.2` Clone `f6ab96d3...` (`84.28 MB`, `10/10` DEX OK, `10/10` `--validate` PASS, `MobileAdsInitProvider` cold-start safe) — **Dual-Device FIFO PASS**: Non-Root Android 12L `127.0.0.1:16544` (`SU=NO_SU`, `hub_pid=10385`, `0` fatals) & Physical ARM64 Android 15 `49d8c506` (`hub_pid=26380`, `0` fatals).
- **Strict Policy & Security Boundaries:** Strictly preserves VSCO Membership/Pro paid presets & subscriptions; zero paid-filter unlocking.
- **Attributions:** `Rov3r/morphe-patches` (GPL-3.0).

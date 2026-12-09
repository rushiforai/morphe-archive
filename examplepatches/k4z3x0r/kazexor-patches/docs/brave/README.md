# Brave X0R (`com.brave.browser`, `com.brave.browser_beta`, `com.brave.browser_nightly`)

- **Verified Target Versions:** `1.101.62`, `1.100.59`, `1.100.58`, `1.98.63`, `1.92.140`, `experimental` (4 real stock APKs across Stable ARM64/x86_64, Beta & Nightly patched & validated)
- **Live Patch Count:** **26 non-root policy-clean patches (1 Aurora X0R v4.0 Control Hub + 25 Chromium/Brave runtime & manifest patches; 78 package assignments across 3 channels)**
- **Extension Module:** `extensions/brave/` -> `extensions/brave.mpe` (`BraveSettingsActivity`, `zaxor-brave://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, AuroraPerformanceGovernor, CRC32 `X0R1` theme share codes, Support Center)
- **Verification & Real-APK Evidence:** Stable ARM64 `62531d1d...` / Stable x86_64 `11f53f61...` / Beta `00d4430a...` / Nightly `8470002a...` — **Dual-Device FIFO PASS**: Non-Root Android 12L `127.0.0.1:16544` (`SU=NO_SU`, `hub_pid=27246`, `0` fatals) & Physical ARM64 Android 15 `49d8c506` (`hub_pid=31459`, `0` fatals).
- **Strict Policy & Security Boundaries:** Zero paid Brave Origin / paid Leo / VPN entitlement bypasses; zero R8 hardcoded names; guarded return-site hooks (`ReturnHookSafety.isParamIntact()`).
- **Attributions:** `heval99/Heval-Morphe-Patches`, `kveld9/kveld-morphe-patches`, `zimza1abim/kanye-morphe-patches`, `beepboopmachine/brave-patches`, `ineednotitle/Proteus-Patches`, `dh6k/morphe-patches`, `bufferk/morphe-patches`, `RayBourn/medium` (GPL-3.0 / Apache-2.0 / MIT).

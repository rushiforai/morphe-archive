# Snapchat X0R (`com.snapchat.android`)

- **Verified Target Versions:** `14.35.1.0` (real APK patched & dual-device verified), `14.33.1.0`, `experimental`
- **Live Patch Count:** **10 non-root policy-clean patches (1 Aurora X0R v4.0 Control Hub + 9 ad/Blizzard telemetry/My AI/Team Snapchat/tab declutter/privacy patches)**
- **Extension Module:** `extensions/snapchat/` -> `extensions/snapchat.mpe` (`SnapchatSettingsActivity`, `zaxor-snapchat://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Verification & Real-APK Evidence:** Snapchat `14.35.1.0` Clone `e7c9f16b...` (`202.62 MB`, `13/13` DEX OK, `10/10` `--validate` PASS, superclass-BFS `MushroomApplication -> BaseApplication.onCreate()`) — **Dual-Device FIFO PASS**: Non-Root Android 12L `127.0.0.1:16544` (`SU=NO_SU`, `hub_pid=11341`, `0` fatals) & Physical ARM64 Android 15 `49d8c506` (`hub_pid=26456`, `0` fatals).
- **Strict Policy & Security Boundaries:** Strictly excluded `Spoof Snapchat signature` (Argos anti-tamper bypass), Snapchat+ spoofing, and View-Once / screenshot-alert evasion.
- **Attributions:** `josselinonduty/morphe-patches` (GPL-3.0).

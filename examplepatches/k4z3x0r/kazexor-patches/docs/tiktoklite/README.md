# TikTok Lite X0R (`com.zhiliaoapp.musically.go`)

- **Verified Target Versions:** `48.1.2` (real APK patched & dual-device verified), `47.8.2`, `experimental`
- **Live Patch Count:** **14 non-root policy-clean patches (1 Aurora X0R v4.0 Control Hub + 13 feed/ad/playback/privacy/system patches)**
- **Extension Module:** `extensions/tiktoklite/` -> `extensions/tiktoklite.mpe` (`TikTokLiteSettingsActivity`, `zaxor-tiktoklite://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Verification & Real-APK Evidence:** TikTok Lite `48.1.2` Clone `96f92d39...` (`92.15 MB`, `41/41` DEX OK, `14/14` `--validate` PASS) — **Dual-Device FIFO PASS**: Non-Root Android 12L `127.0.0.1:16544` (`SU=NO_SU`, `hub_pid=6151`, `0` fatals) & Physical ARM64 Android 15 `49d8c506` (`hub_pid=21672`, `0` fatals).
- **Strict Policy & Security Boundaries:** Zero watermark-removal/attribution stripping, zero account/auth bypasses; return hooks guarded with `ReturnHookSafety.isParamIntact()`.
- **Attributions:** `SysAdminDoc/hushfeed`, `KyVexo/tiktok-lite-patches` (GPL-3.0).

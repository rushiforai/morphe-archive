# Telegram X0R (`org.telegram.messenger`, `org.telegram.messenger.web`)

- **Verified Target Versions:** `13.4.6` (real APK patched & verified), `13.4.4`, `13.3.1`, `experimental`
- **Live Patch Count:** **16 non-root policy-clean patches** (1 Aurora X0R v4.0 Control Hub + 15 runtime/build features)
- **Extension Module:** `extensions/telegram/` -> `extensions/telegram.mpe` (`TelegramSettingsActivity`, `zaxor-telegram://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Zero-R8 & Zero-Scratch Safety:** Synthetic `zaxor_bootstrap(Application)` prevents 0-local register clobbering; all hooks use unobfuscated Telegram class/method anchors.
- **Strict Policy Exclusions:** Paid Telegram Premium spoofing, anti-delete message retention, anti-screenshot / View-Once / Secret-Chat bypasses, and download-speed spoofing are strictly excluded.
- **GPL-3.0 Attributions:** `SysAdminDoc/HushTelegram`, `rahul9999xda/morphe-patches`, `rushiforai/morphe-patches`, `ineednotitle/Proteus-Patches`.

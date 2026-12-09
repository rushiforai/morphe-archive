# Patches

> Generated from `patches-list.json` — **v1.5.0-dev** (`dev`) · **15 patches** across **2 apps** · back to [README](README.md)

---

## Airtel (com.myairtelapp)

Tested on **Airtel `4.156.2`** (`arm64-v8a`, merged split APKs via AntiSplit-M). Compatibility is unrestricted in the bundle.

| Patch | Details |
|---|---|
| **Clean bottom navigation** | Removes Finance (pay/money) and Shop tabs from the Airtel bottom navigation bar. |
| **Debloat home screen** | Removes promotional cards, finance/loan widgets, OTT banners, Wynk/VMAX ad slots, and loan/FD/card search hints from the home screen while preserving core telecom cards. |
| **Debloat side menu** | Removes promotional, financial, and non-essential entries from the Airtel side navigation drawer. |
| **Disable environment checks** | Disables Java and native root, Frida, Magisk, debugger, and emulator environment checks. |
| **Disable license check** | Disables PairIP license verification and its termination runnable. |
| **Hide QR scanner** | Hides the top-right QR scanner button and floating Scan any QR pill across Airtel screens. |
| **Prevent early termination** | Neutralizes Talsec threat receivers, delayed exit runnables, and process termination calls. |
| **Spoof app signature** | Spoofs the Airtel app signing digest and Play Store installer check for re-signed APKs. |
| **Strip app permissions** | Removes unnecessary manifest permissions and disables the contextual permissions prompt. |
| **Use standard API endpoints** | Routes OTP verification and profile calls through standard v1 endpoints instead of v2 cryptogram endpoints. |

---

## MyGate (com.mygate.user)

**Supported versions:** `7.38.2` `7.39.0` `7.40.1` `7.41.0` `7.41.1` `7.42.0`

| Patch | Details |
|---|---|
| **Clean up Settings page** | Removes plan info, referral cards, cancellation links, and blank dividers from the Settings screen. |
| **GmsCore support** | Enables push notifications, gate approvals, and e-Intercom on re-signed APKs using MicroG-RE (GmsCore).<br><sub>Options: GmsCore vendor package</sub> |
| **Hide bottom navigation bar** | Hides the bottom navigation bar and expands the main view full screen. |
| **Remove ads** | Removes banner ads, sponsored cards, ad SDK loaders, and neutralizes the VIP crown icon. |
| **Remove home screen bloat** | Hides community posts from the home screen and filters unused shortcuts from Quick Actions. |

---

# CapCut X0R (`com.lemon.lvoverseas`) — Reverse Engineering & Architecture Research

## 1. Verified Stock Binary Audit
- **Package:** `com.lemon.lvoverseas`
- **Version:** `20.5.0` (`versionCode 20501600`, `minSdkVersion 23`, `targetSdkVersion 36`, `arm64-v8a`)
- **Signing Certificate SHA-256:** `6f33fd446f6e83a767d4fff9c19cecf76059814ea6a7ea71df1d0def2d75db31`
- **DEX Footprint:** 35 stock DEX files (`340,805` classes), 28,650 APK resource entries.
- **Native Engine:** `libluster.so` registers ~42 JNI native classes; `libve.so` / ByteDance VE engine handles hardware video decode/encode. **Rule:** Never hook `ACC_NATIVE` methods or tamper with codec/DRM/billing JNI bridges.

## 2. Ecosystem Discovery & Policy Filtering
- Audited both Morphe catalog CapCut providers (`kveld9/kveld-extra-morphe-patches` — 14 patches; `durgesh0505/chiggi_morphe_patches` — 22 patches) plus independent video-editor UX/ergonomics engineering patterns.
- **Strict Policy Gate:** Rejected all Pro/VIP/paid-template/paid-effect/4K-entitlement/watermark-removal/Play-Billing/signature-cracking/PGL/HiddenApiBypass patches.
- **Adopted & Hardened (10 capabilities):** Language asset pruning, unused native crash-dumper pruning, v2-boot alternate endpoints, functional host allowlisting, VPN/proxy compatibility, telemetry blocking, login-nag suppression, splash-ad hiding, forced-update suppression, and Play Store auto-update pinning.
- **Original CapCut X0R Innovations (34 capabilities):** Full Aurora X0R v3.5 Hub (53 languages + 4 RTL + 5-Mode Theme Studio + Support Center), Floating X0R pill, Keep Screen On, Export Wake-Lock & Chime, Pre-Export Low-Storage Guard, Thermal Throttling Monitor, Accidental-Exit Back Guard, 20-20-20 Edit Session Timer, Social Safe-Zone Grid Overlay, AMOLED Pure Black Canvas, Color-Grading Safe OLED Night Dimmer, 120Hz Adaptive Refresh, Outdoor Brightness Boost, Landscape Lock, Default Startup Tab, Clean Home Badges, Haptics Toggle, Headphone Disconnect Auto-Pause, Background Preview Auto-Pause, Bluetooth A2DP Latency Badge, Safe Local Draft Backup, Draft Metadata Inspector, Crash Recovery Notice, Local Project Notes & Shot-List Vault, Symlink-Safe Storage Cleaner, `.nomedia` Gallery Shield, Link Sanitizer, Recents `FLAG_SECURE`, Biometric & PBKDF2-100k PIN App Lock, Global Redacted Crash Handler, Side-by-Side Clone, and Custom Launcher Name.

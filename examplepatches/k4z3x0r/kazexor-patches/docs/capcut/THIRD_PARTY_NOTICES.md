# CapCut X0R — Third-Party Licenses & Upstream Attributions

All external CapCut patch references consulted for CapCut X0R (`com.lemon.lvoverseas`, `20.5.0`) were verified for GPL-3.0 compatibility and strict compliance with KazeXor's non-root and anti-piracy policies.

## GPL-3.0 Upstream Projects Credited

1. **kveld-extra-morphe-patches** (`https://git.kvkdns.org/kveld9/kveld-extra-morphe-patches`, mirror of `kvelden9/kveld-extra-morphe-patches`) — License: **GPL-3.0** (verified directly from repository `LICENSE` file)
   - Clean-room reference for policy-compliant non-entitlement patches: language asset pruning, unused native crash-dumper pruning, alternate v2-boot endpoints, functional host allowlisting, VPN/proxy compatibility, login-nag suppression, splash-ad hiding, forced-update suppression, and Play Store auto-update pinning.
   - **Strictly excluded:** All Pro/VIP/subscription/paid-asset/paid-export/watermark/DRM/signature-cracking patches.
2. **chiggi_morphe_patches** (`https://github.com/durgesh0505/chiggi_morphe_patches`) — License: **GPL-3.0**
   - Clean-room reference for non-entitlement splash-ad and forced-update suppression patterns.
   - **Strictly excluded:** All Pro/VIP/watermark/billing/PGL/HiddenApiBypass/CrackingInterceptor patches.

## Original KazeXor Components

- **Aurora X0R v3.5 Global Premium UI (`:extensions:shared-ui` + `:extensions:capcut`):** 53 verified global locales (including 4 RTL), 5-Mode Appearance bar with live OS Light/Dark auto-sync, Choreographer FPS telemetry, and unified Support & Diagnostics Center (Error History, API 30+ crash recovery, TXT/JSON/ZIP export, Safe Recovery Mode).
- **CapCut Editor Ergonomics, Draft Safety, Audio & Security Suite (`extensions/capcut`):** 34 original quality-of-life, workflow, storage hygiene, thermal/battery protection, audio-route safety, and PBKDF2/Biometric App Lock capabilities built cleanly from first principles with zero R8 single-letter hardcodes and full `libluster.so` native-method avoidance.

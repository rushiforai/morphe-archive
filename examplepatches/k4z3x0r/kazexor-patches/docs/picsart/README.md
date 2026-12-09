# PicsArt X0R (`com.picsart.studio`)

- **Verified Target Versions:** `30.9.5`, `30.7.8`, `experimental`
- **Live Patch Count:** **8 non-root policy-clean patches** (1 Aurora X0R v4.0 Control Hub + 7 runtime/build features)
- **Extension Module:** `extensions/picsart/` -> `extensions/picsart.mpe` (`PicsArtSettingsActivity`, `zaxor-picsart://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Zero-R8 Architecture:** Zero-R8 `ad_remover_enabled`/`ads_force_disabled` ad removal, `ResolveCorrectSubsBadgeUseCase` Try PRO badge hiding, telemetry permission hardening, OLED Night Dimmer, and 120Hz editor comfort.
- **Strict Policy Exclusions & Honest Runtime Caveat:** Paid Premium/Gold unlocks, watermark removal, and `SignatureCheckInit` anti-tamper bypasses are strictly excluded. Re-signed builds remain subject to upstream's `SignatureCheckInit` integrity check unless the original signature is preserved.
- **GPL-3.0 Attributions:** `WaggBR/Wagg13Patch_Morphe`, `rushiforai/morphe-patches`.

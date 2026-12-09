# Truecaller X0R (`com.truecaller`)

- **Verified Target Versions:** `26.47.6`, `26.46.7`, `experimental`
- **Live Patch Count:** **14 non-root policy-clean patches** (1 Aurora X0R v4.0 Control Hub + 13 runtime/build features)
- **Extension Module:** `extensions/truecaller/` -> `extensions/truecaller.mpe` (`TruecallerSettingsActivity`, `zaxor-truecaller://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Zero-R8 & Zero-Scratch Safety:** Synthetic `zaxor_bootstrap(Application)`, 6-layer ad/telemetry/upsell declutter, build-time contact upload neutralization, nag & auto-launch suppression, classic call log, AMOLED & OLED Night Dimmer, and side-by-side `.x0r` clone.
- **Strict Policy Exclusions:** Paid Truecaller Premium / Gold / Who-Viewed-My-Profile subscription bypasses are strictly excluded.
- **GPL-3.0 Attributions:** `heval99/Heval-Morphe-Patches`, `rushiforai/morphe-patches`.

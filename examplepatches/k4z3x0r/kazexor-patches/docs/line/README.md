# LINE X0R (`jp.naver.line.android`)

- **Verified Target Versions:** `26.19.2`, `26.19.0`, `26.18.2`, `experimental`
- **Live Patch Count:** **9 non-root policy-clean patches** (1 Aurora X0R v4.0 Control Hub + 8 runtime/build features)
- **Extension Module:** `extensions/line/` -> `extensions/line.mpe` (`LineSettingsActivity`, `zaxor-line://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Zero-R8 & Zero-Scratch Safety:** Synthetic `zaxor_bootstrap(Application)`, `onAttachedToWindow` ad view hider, analytics/telemetry shield, new-badge cleaner, Recents privacy curtain (non-destructive `WeakHashMap` ownership), AMOLED & OLED Night Dimmer, high refresh rate, and side-by-side `.x0r` clone.
- **Strict Policy Exclusions:** Paid LINE Premium / paid sticker unlocks and anti-delete / screenshot privacy bypasses are strictly excluded.
- **GPL-3.0 Attributions:** `uta-a/linimal`, `andrewliang25/morphe-patches`.

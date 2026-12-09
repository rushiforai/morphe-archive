# Facebook Lite X0R (`com.facebook.lite`)

- **Verified Target Versions:** `536.0.0.11.107`, `experimental`
- **Live Patch Count:** **9 non-root policy-clean patches** (1 Aurora X0R v4.0 Control Hub + 8 runtime/build features)
- **Extension Module:** `extensions/facebooklite/` -> `extensions/facebooklite.mpe` (`FacebookLiteSettingsActivity`, `zaxor-fblite://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Zero-R8 & `/range` Safety:** Synthetic `zaxor_bootstrap(Application, Context)` invoked via `invoke-static/range` for `ClientApplicationSplittedShell.attachBaseContext`'s 31-local frame; Meta coexistence permission namespacing, BrowserLite disable, canonical-path-guarded system font guard, AMOLED & OLED Night Dimmer, and high refresh rate.
- **GPL-3.0 Attribution:** `sonnytf/patches`.

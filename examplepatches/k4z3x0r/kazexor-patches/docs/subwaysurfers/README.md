# Subway Surfers X0R (`com.kiloo.subwaysurf`)

- **Verified Target Versions:** `3.72.10` (real APK patched & verified), `3.72.0`, `3.71.0`, `experimental`
- **Live Patch Count:** **10 clean-room non-root policy-clean patches** (1 Aurora X0R v4.0 Control Hub + 9 runtime/build features)
- **Extension Module:** `extensions/subwaysurfers/` -> `extensions/subwaysurfers.mpe` (`SubwaySurfersSettingsActivity`, `zaxor-subwaysurfers://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Zero-R8 & Zero-Scratch Safety:** 100% clean-room implementation (zero code derived from `NOASSERTION` repos); synthetic `zaxor_bootstrap(Application)` cleanly handles 0-local `SubwayApplication.onCreate()`.
- **Strict Policy Exclusions:** Currency/coin/key cheats, free IAP spoofing, and instant rewarded-ad cheats are strictly excluded.

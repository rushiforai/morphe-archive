# Duolingo X0R (`com.duolingo`)

- **Verified Target Versions:** `6.107.4`, `6.106.7`, `6.106.6`, `experimental`
- **Live Patch Count:** **11 non-root policy-clean patches** (1 Aurora X0R v4.0 Control Hub + 10 runtime/build features, including Study Focus Pomodoro Timer)
- **Extension Module:** `extensions/duolingo/` -> `extensions/duolingo.mpe` (`DuolingoSettingsActivity`, `zaxor-duolingo://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Zero-R8 Architecture:** Sentry/Adjust/Firebase/ad-SDK suppression preserving `FacebookContentProvider` for OAuth login, zero-R8 `<clinit>` `#131F22 -> #000000` AMOLED replacement, and dynamic icon alias removal.
- **Strict Policy Exclusions & Honest Runtime Note:** Paid Super/Max unlocks, Unlimited RampUp timer cheats, internal debug menus, and Play Integrity login bypasses are strictly excluded. Because Play Integrity is not bypassed, re-signed builds may require OAuth/web sign-in depending on device attestation.
- **GPL-3.0 Attributions (§7(b)):** `hyzor/hyzor-morphe-patches`, `hxreborn/morphe-patches` (author `hxreborn`).

# Twitter / X X0R (`com.twitter.android`)

- **Verified Target Versions:** `12.48.1-prod.01` (NewX), `12.46.1-prod.01` (NewX), `12.19.1-release.0` (Classic X), `experimental`
- **Live Patch Count:** **15 non-root policy-clean patches** (1 Aurora X0R v4.0 Control Hub + 14 runtime/build features)
- **Extension Module:** `extensions/twitter/` -> `extensions/twitter.mpe` (`TwitterSettingsActivity`, `zaxor-twitter://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Zero-R8 & Zero-Scratch Safety:** Supports both Classic X and NewX architectures via synthetic `zaxor_bootstrap(Application)`, promoted tweet/Grok/Explore declutter, link tracker removal, AMOLED bars, and side-by-side `.x0r` clone.
- **Strict Policy Exclusions:** Paid X Premium/Blue feature spoofing and paid Undo-tweet tier unlocks are strictly excluded.
- **GPL-3.0 Attribution (§7(b)):** `crimera/piko`.

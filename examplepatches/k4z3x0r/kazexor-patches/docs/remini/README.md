# Remini X0R (`com.bigwinepot.nwdn.international`)

- **Verified Target Versions:** `3.7.1481.202527932` (real APK patched & verified), `experimental`
- **Live Patch Count:** **9 strictly non-entitlement policy-clean patches (1 Aurora X0R v4.0 Control Hub + 8 ad/telemetry/display/privacy/system patches)**
- **Extension Module:** `extensions/remini/` -> `extensions/remini.mpe` (`ReminiSettingsActivity`, `zaxor-remini://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Verification & Real-APK Evidence:** Remini `3.7.1481.202527932` Clone `2900dd4b...` (`195.77 MB`, `14/14` DEX OK, `9/9` `--validate` PASS) — **Non-Root Android 12L PASS** (`127.0.0.1:16544`, `SU=NO_SU`, `hub_pid=12606`, `0` fatals); on Physical ARM64 Android 15 `49d8c506`, `art_hard_errors=0` and Aurora Hub launched (`hub_pid=3904`), while stock GMS `FlagStore` rejected cloned `.x0r` signature (`GoogleCertificatesRslt: not allowed`, intentionally never spoofed).
- **Strict Policy & Security Boundaries:** Strictly excluded `Unlock Premium (Experimental)` (`isFreeUser` bypass) and all subscription/credit/Play-Integrity bypasses.
- **Attributions:** `mich111discord/MightyMichs-Patches` (audited; clean-room strictly non-entitlement implementation by K4Z3X0R/kazexor-patches).

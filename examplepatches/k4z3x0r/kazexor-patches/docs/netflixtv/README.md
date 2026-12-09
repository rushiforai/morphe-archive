# Netflix (Android TV) X0R (`com.netflix.ninja`)

- **Verified Target Versions:** `13.2.2 build 27250`, `13.0.1 build 25028`, `experimental`
- **Live Patch Count:** **7 non-root policy-clean patches** (1 D-pad friendly Aurora X0R v4.0 Control Hub + 6 runtime/build features, including TV Sleep Timer)
- **Extension Module:** `extensions/netflixtv/` -> `extensions/netflixtv.mpe` (`NetflixTvSettingsActivity`, `zaxor-netflixtv://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Strict Policy Exclusions & Honest Runtime Caveat:** Widevine DRM, DexGuard CertCheck (`RJni_SignatureCheck.cpp`), and Netflix Household account-sharing checks are strictly untouched, and no Frida Gadget `.so` injectors are shipped. On devices enforcing signature verification, re-signed builds are subject to upstream's native CertCheck unless the original signature is preserved.
- **GPL-3.0 Attributions:** `ajstrick81/morphe-androidtv-patches`, `ineednotitle/Proteus-Patches`.

# Google Photos X0R — Third-Party Notices & License Attribution

Google Photos X0R (`extensions/photos`, `patches/src/main/kotlin/app/zaxor/patches/photos`) is distributed under **GNU General Public License v3.0 (GPL-3.0)** in compliance with the following GPL-3.0 upstream references:

1. **bearinmindcat/morphe-patches** (GPL-3.0) — Structural research references for AI/Gemini gating, DCIM folder classification/backup control, Phenotype/Firebase/GrowthKit telemetry removal, and MicroG-RE routing.
2. **RookieEnough/De-Vanced** (GPL-3.0) — Structural research reference for `AccountValidityMonitor` and `FrictionlessEligibility` selected-account persistence fix.
3. **rushiforai/doom-patches** (GPL-3.0) — AMOLED dark theme color token reference.
4. **ReVanced / MorpheApp** (GPL-3.0) — Morphe Patcher framework and GmsCore non-root compatibility patterns.

**Explicit Clean-Room / Excluded Sources:**
- `Akash-Sriram/morphe-google-photos`: No `LICENSE` file detected during audit — zero code copied.
- All Pixel model / device build spoofing (`SpoofBuildInfo`, `SpoofFeatures`, `NEXUS_PRELOAD`, `PIXEL_2016_PRELOAD`) and Google One paid-storage bypasses are strictly excluded.

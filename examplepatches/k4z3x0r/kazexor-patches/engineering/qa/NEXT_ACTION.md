# KAZEXOR TITAN — Next Actions

Updated: 2026-12-12T03:15:00Z

1. **Push Verified Review-Round Fixes (`36820b0d..114a0db7`) to `origin/dev`** and verify `.github/workflows/ci.yml`, `.github/workflows/release.yml` (`.mpp` asset SHA-256 + attestation), and `.github/workflows/open_pull_request.yml` (PR `#103`, do NOT merge `main`).
2. **Supply Authorized Stock Locket `2.2.3` APK** into `~/.kazexor/apk-corpus/` (outside Git) and run Morphe CLI `--validate` + `dexdump -c` + `apksigner verify` + `art_verify_gate.py` + live physical-device retest of `BUG-LOCKET-01..07`, `BUG-LOCKET-09`, and `BUG-LOCKET-10`.
3. **Follow Up on Community GitHub Issues** with exact published `dev` pre-release links & SHA-256 (`#77` user-confirmed working; `#102` Zalo PopoverView hold-to-scroll fix; `#84`/`#85` Maps gRPC/120Hz/deep-link/248-locale fixes; `#83` Locket 2.2.3 fixes).
4. **Complete 24–48h `dev` Validation Period** and resolve BLOCKER-01 before merging the `dev -> main` PR `#103`.

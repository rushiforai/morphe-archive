# KazeXor Patches — Cryptographic Signing & Supply-Chain Policy

> **Scope:** Separates all four cryptographic trust domains in `k4z3x0r/kazexor-patches` without leaking private keys, passphrases, or introducing Morphe-incompatible signing rules.

## 1. Trust Domain Separation

| Trust Domain | Mechanism | Key Owner / Location | Public Verification Identity |
| :--- | :--- | :--- | :--- |
| **A. Local Android Test APK Signing** | `zipalign -p 4` + Android SDK Build-Tools `36.0.0` `apksigner sign` (v1/v2/v3) + `apksigner verify --verbose --print-certs` | Dedicated project-owned keystore outside Git (`~/.kazexor/signing/kazexor-local-test.jks`, restricted ACLs, password passed strictly via `env:KX_TEST_KS_PASS`, never logged or committed) | Alias: `kazexor-local-test` · DN: `CN=KazeXor Local Test Signing, OU=QA, O=KazeXor Patches, C=VN` · Cert SHA-256: `8B:B9:93:86:FA:22:C8:8B:79:6F:90:B9:E0:D0:35:C2:AF:01:5E:A6:2D:F4:E1:E5:96:BA:20:8F:B0:1E:17:D0` |
| **B. Morphe Patch Bundle (`.mpp`) Distribution** | Official Morphe `.mpp` bundle format built by `.github/workflows/release.yml` + GitHub Artifact Attestations (`actions/attest-build-provenance@v4`) + optional `MORPHE_SIGNING_KEY` secret | GitHub Actions secret (`MORPHE_SIGNING_KEY` preserved intact; never rotated without explicit owner approval) | Verifiable via `gh attestation verify patches-<version>.mpp --repo k4z3x0r/kazexor-patches` + GitHub Release asset SHA-256 digests |
| **C. Git Commit & Tag Integrity** | Repository maintainer Git identity (`dev -> main` PR workflow, protected `main`, immutable release tags) | Maintainer local/GitHub environment (never replaced or spoofed by automation) | Verified commit SHAs & GitHub Release tags (`v1.99.0`, `v1.99.x-dev.N`) |
| **D. Release Manifests & Checksums** | SHA-256 digests recorded in GitHub Release assets, `patches-bundle.json`, and `engineering/RELEASE_STATE.json` | Automated in `.github/workflows/release.yml` and `engineering/` ledgers | Exact SHA-256 linkage from source commit -> `.mpp` -> test APKs |

## 2. Mandatory Operational Invariants

1. **Zero Secret Exposure:** Private keys, `.jks` files, `.pass` files, API tokens, and `MORPHE_SIGNING_KEY` are never printed, echoed in command output, committed to Git, or uploaded as build artifacts.
2. **Untrusted PR Isolation:** `.github/workflows/ci.yml` uses least-privilege `contents: read` / `packages: read` and never exposes `MORPHE_SIGNING_KEY` to `pull_request` events.
3. **Android Signature Integrity:** Local QA never bypasses Android signature verification, never impersonates original publisher signing certificates, and never uninstalls or overwrites production stock installations on test devices. All device installs use isolated clone package IDs (`com.google.android.apps.photos.x0r`, `com.zing.zalo.clone`).
4. **No Post-Signing Mutation:** Any APK modified after signing is rejected; only `apksigner verify` PASS artifacts proceed to ADB installation.
5. **Key Lifecycle & Incident Response:** If the local QA keystore is compromised or rotated, revoke/replace `~/.kazexor/signing/kazexor-local-test.jks` locally (zero impact on production `.mpp` bundles or `MORPHE_SIGNING_KEY`). Production key rotation requires explicit maintainer approval and documented migration notes.

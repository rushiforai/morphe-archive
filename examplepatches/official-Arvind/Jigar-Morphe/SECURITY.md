<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/readme/security-banner-dark.svg">
  <img src=".github/readme/security-banner-light.svg" alt="Jigar Morphe Security Policy" width="820">
</picture>

<br/>

[![Build Provenance](https://img.shields.io/badge/provenance-GitHub%20Attestations-10b981?style=for-the-badge&labelColor=0d1117)](https://github.com/official-Arvind/Jigar-Morphe/attestations)
[![Local Patching](https://img.shields.io/badge/patching-100%25%20On--Device-0ea5e9?style=for-the-badge&labelColor=0d1117)](README.md#install)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0%20%2B%20NOTICE-22c55e?style=for-the-badge&labelColor=0d1117)](LICENSE)

</div>

&nbsp;

## <img src=".github/readme/icons/license.svg" height="28" align="absmiddle" alt=""> Supported versions

Only the **latest release** on `main` receives security fixes and patch updates. Always update your Morphe source to the newest `.mpp` bundle before reporting an issue.

| Version | Supported |
|---|---|
| Latest release (`main`) | ✅ Supported |
| Older releases | ❌ Upgrade to latest |

&nbsp;

## <img src=".github/readme/icons/install.svg" height="28" align="absmiddle" alt=""> Verifying official releases

- **Download only from this repository** (`https://github.com/official-Arvind/Jigar-Morphe/releases`) or via Morphe Manager's official source link.
- **No pre-patched APKs:** Jigar Morphe never distributes modified APKs. Anyone sharing "Jigar Morphe APKs" on Telegram, websites, or third-party channels is unofficial — do not install them.
- **Signed Build Provenance:** Every `.mpp` bundle published by GitHub Actions carries a cryptographic [GitHub Build Provenance attestation](https://github.com/official-Arvind/Jigar-Morphe/attestations) proving it was compiled directly from this public source tree.
- **Optional downloads (Stockfish 19):** The optional *Bundle Stockfish 19 (Chess)* patch verifies the downloaded binary's **SHA-256 checksum** before bundling it.

&nbsp;

## <img src=".github/readme/icons/requests.svg" height="28" align="absmiddle" alt=""> Reporting a security issue

If you discover a security vulnerability in a patch, extension class, or release script (for example: unintended data exposure in diagnostic reports, unsafe file handling, or supply-chain tampering):

1. **Do not** open a public issue with exploit details.
2. Use GitHub's **[Private Vulnerability Reporting](https://github.com/official-Arvind/Jigar-Morphe/security/advisories/new)** tab on this repository.
3. Include the affected patch/file, steps to reproduce, and impact. Reports are reviewed promptly and in good faith.

### Out of scope
- Vulnerabilities inside the original unmodified third-party apps (report those directly to the app developer).
- Issues in Morphe Manager or Morphe Patcher itself (report those to [MorpheApp](https://github.com/MorpheApp)).

---

<p align="center">
  <a href="README.md">← Back to README</a> ·
  <a href="CONTRIBUTING.md">Contributing</a> ·
  <a href="CODE_OF_CONDUCT.md">Code of Conduct</a>
</p>

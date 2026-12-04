# Documentation

Index of documentation for **Rambler Bangla (`v35.0.0`, 60-patch Morphe 2.1 suite for Gboard 18.5.4)**. For quick installation and feature highlights, start with the [repository README](../README.md).

## Guides

| Document | What it covers |
| --- | --- |
| [USER_GUIDE.md](USER_GUIDE.md) | Daily user setup, 3-keyboard Bangla dictation, SwiftKey Mode, Auto-Learn, backup/restore, troubleshooting, and legacy 18.3.1 CLI reference |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Morphe 2.1 patch & extension architecture (`patches/`, `extensions/`), Bengali orthography pipeline, fail-closed verification, and legacy 18.3.1 standalone design |
| [SIDE-BY-SIDE.md](SIDE-BY-SIDE.md) | Side-by-side package identity (`com.aidev2024.ramblerbangla`) via Morphe `Package Rename` and legacy `rename/` tooling |
| [RELEASING.md](RELEASING.md) | Versioning, CI gates, `.mpp` bundle generation, persistent signing, `SHA256SUMS.txt`, and post-release manifest sync |
| [LICENSING-AUDIT.md](LICENSING-AUDIT.md) | Open-source license compliance table (GPL-3.0, Morphe §7c, MIT, MPL-2.0, CC-BY-4.0, BSD) and repository boundary rules |

## Project Site & Visuals

| File | What it is |
| --- | --- |
| [index.html](index.html) | GitHub Pages site (<https://muhib-karim.github.io/Rambler-Bangla/>) — zero scripts, zero trackers, WCAG AA contrast |
| [banner.svg](banner.svg), [feature-showcase.svg](feature-showcase.svg), [assets/](assets/) | Hero banner, feature poster, launcher icon, and visual showcase assets |

## Elsewhere in the repository

- [patches-bundle.json](../patches-bundle.json) and [patches-list.json](../patches-list.json): Morphe Manager source manifest and 60-patch inventory
- [CHANGELOG.md](../CHANGELOG.md), [CONTRIBUTING.md](../CONTRIBUTING.md), [SECURITY.md](../SECURITY.md), [CODE_OF_CONDUCT.md](../CODE_OF_CONDUCT.md), [ATTRIBUTION.md](../ATTRIBUTION.md), [THIRD-PARTY-NOTICES.md](../THIRD-PARTY-NOTICES.md), [NOTICE](../NOTICE)
- [data/loanspell/README.md](../data/loanspell/README.md): CMUdict-derived loanword table and generator
- [tests/v29.3/README.md](../tests/v29.3/README.md): golden corpus and scorer

# Documentation

Index of documentation for **Rambler Bangla (`v47.4.0`, voice-first Bangla typing & Live Themes for Gboard 18.5.4)**. For installation, features, and the product story, start with the [repository README](../README.md) or the [project site](index.html).

## Guides

| Document | What it covers |
| --- | --- |
| [USER_GUIDE.md](USER_GUIDE.md) | Daily user setup, 3-keyboard Bangla dictation, AI Studio 2.0 & Full-Area Studio (56 zero-alloc waveforms), Floating Voice Toolbar & Orb, Second Toolbar Row, QuickJS-NG v0.18 Snippets & Scripts, Procedural Dictation Sounds, Live Dictation Playground, Personalized Strip 2.0, Calculator 2.0, SwiftKey Mode, backup/restore, troubleshooting, and legacy 18.3.1 CLI reference |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Morphe 2.6 patch & extension architecture (`patches/`, `extensions/`), 3-mode orthography, `RBLM v5` + `RBLR v2` + True Viterbi `RBCS v2`/`RBPN v2` CRFs in `14.43 MB` flat primitive arrays, Android reliability & fail-closed verification, and legacy 18.3.1 standalone design |
| [SIDE-BY-SIDE.md](SIDE-BY-SIDE.md) | Side-by-side package identity (`com.aidev2024.ramblerbangla`) via Morphe `Package Rename` and archived `legacy/rename/` tooling |
| [RELEASING.md](RELEASING.md) | Versioning, CI gates, `.mpp` bundle generation, persistent signing, `SHA256SUMS.txt`, and post-release manifest sync |
| [LICENSING-AUDIT.md](LICENSING-AUDIT.md) | Open-source license compliance table (GPL-3.0, Morphe §7c, Apache-2.0, MIT, MPL-2.0, CC-BY-4.0, CC-BY-SA-4.0, BSD) and repository boundary rules |

## Project Site & Visuals

| File | What it is |
| --- | --- |
| [index.html](index.html) | GitHub Pages site (<https://muhib-karim.github.io/Rambler-Bangla/>) — zero scripts, zero trackers, WCAG AA contrast |
| [banner.svg](banner.svg), [live-themes-showcase.svg](live-themes-showcase.svg), [orb-toolbar-showcase.svg](orb-toolbar-showcase.svg), [bangla-modes-waveforms.svg](bangla-modes-waveforms.svg), [feature-showcase.svg](feature-showcase.svg), [assets/](assets/) | Product banner, Live Themes &amp; Effects gallery, Voice Toolbar/Orb &amp; hold-wheel storyboard, 3-mode &amp; voice visual gallery, feature overview, launcher icon, and 2× retina PNG assets |

## Elsewhere in the repository

- [patches-bundle.json](../patches-bundle.json) and [patches-list.json](../patches-list.json): Morphe Manager source manifest and 73-patch inventory
- [CHANGELOG.md](../CHANGELOG.md), [CONTRIBUTING.md](../CONTRIBUTING.md), [SECURITY.md](../SECURITY.md), [CODE_OF_CONDUCT.md](../CODE_OF_CONDUCT.md), [ATTRIBUTION.md](../ATTRIBUTION.md), [THIRD-PARTY-NOTICES.md](../THIRD-PARTY-NOTICES.md), [NOTICE](../NOTICE)
- [data/loanspell/README.md](../data/loanspell/README.md): CMUdict-derived loanword table and generator
- Archived Gboard `18.3.1` standalone tooling: `legacy/` (`legacy/standalone-patcher/`, `legacy/extension-src/`, `legacy/rename/`, `legacy/fixtures/`, `legacy/fingerprints/`, `legacy/tools-src/`)

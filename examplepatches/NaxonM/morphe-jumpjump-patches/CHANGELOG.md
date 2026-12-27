## 1.5.0 (2026-12-26)

- Added **VPN status notification** patch: silent persistent v2rayNG-style notification showing the **real exit IP**, **localized country/city location** (6 languages), winning node protocol, elapsed timer, tap-to-open, **Stop** and **Restart** actions, plus Android 13+ `POST_NOTIFICATIONS` permission & one-time prompt.
- Added routing patch options in Morphe Manager: toggle ad-domain blocking (`blockAds`), add custom direct domains (`customDirectDomains`), and add custom blocked domains (`customBlockedDomains`), plus duplicate-safe sing-box rule injection.
- Expanded Android 13+ tunnel exclusions to cover CGNAT/Tailscale (`100.64.0.0/10`), link-local (`169.254.0.0/16`), and multicast/mDNS/Cast (`224.0.0.0/4`) alongside RFC1918 LAN subnets.
- Localized Quick Settings tile status labels (`Connected` / `Disconnected` / `Connecting…`) in all 6 languages.
- Upgraded the Iran app bypass preset to safely merge newly added defaults for existing Bypass VPN users without overwriting custom edits.
- Refreshed Mod Info dialog with crisp vector GitHub & Telegram icons, installed patches list, once-per-version release notes, and `MOD ↑` / `MOD •` indicators.

# Changelog

[فارسی](CHANGELOG.fa.md) · [Installation](README.md) · [Technical history through 1.4.0](docs/release-history.md)

## [1.4.0](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.3.1...v1.4.0) (2026-12-25)

Choose two tunnel DNS servers and access your LAN on Android 13+. The Iran preset grew from 21 to 48 apps. New routing rules send Iranian domains, Iranian IPs and private addresses outside the VPN and block listed ad domains.

Mod Info moved to a centered dialog. Removing unused libraries and replacing routing data saved 32.4 MiB in the measured build. Fixed crashes during disconnect and version lookup.

## [1.3.1](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.3.0...v1.3.1) (2026-12-24)

Kept the original launcher name by default and corrected the APKM download information.

## [1.3.0](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.2.2...v1.3.0) (2026-12-24)

Added a custom icon and package name for side-by-side installation.

## [1.2.2](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.2.1...v1.2.2) (2026-12-24)

Fixed a false disconnect warning on first launch and refreshed the MOD button and info panel.

## [1.2.1](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.2.0...v1.2.1) (2026-12-23)

Restricted the MOD button to Home and removed the experimental theme picker.

## [1.2.0](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.1.3...v1.2.0) (2026-12-23)

Added a top-bar MOD button and four experimental themes.

## [1.1.3](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.1.2...v1.1.3) (2026-12-23)

Synced the update indicator and added a one-tap link to Morphe.

## [1.1.2](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.1.1...v1.1.2) (2026-12-23)

Mod Info began following the per-app language on Android 13+.

## [1.1.1](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.1.0...v1.1.1) (2026-12-23)

Added a shortcut to Morphe Manager for updates and made the MOD label interactive.

## [1.1.0](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.0.0...v1.1.0) (2026-12-23)

Added GitHub release checks and shortened the in-app notes.

## 1.0.0 (2026-12-23)

First Morphe release for JumpJump 3.6.5, with localized notes, launcher shortcuts, a Quick Settings tile, server filtering and optional account hiding.

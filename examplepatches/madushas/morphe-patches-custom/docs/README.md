# App and verification notes

[`PATCHES.md`](../PATCHES.md) is the generated catalogue of patches, supported versions, options, and client/server limitations.

[`VERIFICATION.md`](VERIFICATION.md) records the current verification matrix, including targets that are not covered. A target listed in this document is not claimed to work merely because it appears in `patches-list.json`; its compatibility declaration must also be supported by original-container verification.

See [`BUILDING.md`](BUILDING.md) for toolchain, build-order, release-metadata, and Manager requirements.

Universal patch notes:

- [`Block Play Store updates`](universal-play-store-updates.md) — opt-in manifest `versionCode`
  raise with in-app `PackageInfo` version-read preservation, and its downgrade/root-mount limits.

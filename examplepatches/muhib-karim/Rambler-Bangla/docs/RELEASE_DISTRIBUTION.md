# Rambler Bangla release and distribution

This runbook applies to `muhib-karim/Rambler-Bangla`. The source repository and the project's signed `.mpp` are distinct from the released APK built against a third-party keyboard. Availability of that APK on GitHub does not grant permission to redistribute it to another vendor.

## Release

Use the normal release and Android emulator QA process for a stable tag. Attach the matching patch bundle and release checksum list using the existing release convention. The existing [install-channel sync](../.github/workflows/store-release.yml) verifies release assets and refreshes this repo's Morphe manifest. A manual run only previews by default (exact-release check, no writes); it updates the manifest only with `live=true` on `main`. A published release event still syncs automatically.

For an existing release, run **Preview exact distribution assets** in Actions with its complete stable tag (`vMAJOR.MINOR.PATCH`). The preview uses the built-in, read-scoped GitHub token. It verifies the release metadata and selected published bytes, rejects drafts/prereleases and digest mismatches, and performs no store writes. It does not create, replace, or move a release. Check each storefront separately: a check or a submission receipt does not establish a live listing.

The preview downloads and verifies the versioned `.mpp` and its checksum manifest only. It deliberately does not download, rebuild, or send the patched APK.

## Channels and credentials

- GitHub Releases is the source for existing release assets. The [Morphe source manifest](../patches-bundle.json) is this repository's first-party patch distribution path. Keep its identity, version and source URL consistent and verify Add Source plus installation on the supported target.
- Do not send the APK to a new app store or directory unless redistribution rights for the third-party APK and any bundled content are documented and the vendor permits it. Treat an index or a direct install link as distinct from a store listing.
- The exact-release preview needs no new secret. Use the existing approved repository signing configuration for real releases. A future vendor token may be configured only in this repository after the channel is verified; do not copy a release credential from another project.

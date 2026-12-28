# GPhotos Ultimate patch release and distribution

This runbook is for `mjyoke1111/gphotos-ultimate`, a Morphe patch source rather than a standalone Android app. GitHub distributes the `.mpp` and `SHA256SUMS`; this does not grant permission to redistribute Google Photos binaries.

## Release

[Release](../.github/workflows/release.yml) runs semantic-release on `main` for stable releases and `dev` for prereleases. Run the required QA and verify the published manifest, bundle and checksum. For an existing tag, do not run a version bump or republish assets just to test them.

For an existing release, run **Preview exact distribution assets** in Actions with its complete stable tag (`vMAJOR.MINOR.PATCH`). The preview uses the built-in, read-scoped GitHub token. It verifies the release metadata and selected published bytes, rejects drafts/prereleases and digest mismatches, and performs no store writes. It does not create, replace, or move a release. Check each storefront separately: a check or a submission receipt does not establish a live listing.

The preview verifies the `.mpp` with both GitHub's asset digest and the published checksum file. It does not validate the Morphe Manager Add Source flow or attest third-party rights. Use `gh attestation verify <bundle> --repo mjyoke1111/gphotos-ultimate` separately to validate build provenance.

## Channels and credentials

- GitHub Releases is the verified first-party source. The project's [Morphe source manifest](../patches-bundle.json) must point to `mjyoke1111/gphotos-ultimate` and the matching bundle. Keep external expansion on hold until the documented Add Source path, the selected slug and actual install/update behavior pass on the supported target. A visible link or existing manifest alone is not a pass.
- External Morphe community indexes have their own review and listing states. Do not request a new listing while that QA gate is open.
- Obtainium and Komi do not install `.mpp` files. Do not attach third-party APKs or add their adapters to bypass that limitation.
- Existing repo signing secret: `MORPHE_SIGNING_KEY`. Don't rotate it just for distribution. The old directory publisher references `STORE_SYNC_TOKEN`; it is not needed for this no-write preview. Do not reuse a key or token from another repository.

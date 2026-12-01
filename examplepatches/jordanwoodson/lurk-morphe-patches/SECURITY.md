# Security

[Report a vulnerability privately](https://github.com/jordanwoodson/lurk-morphe-patches/security/advisories/new). Include the app and Lurk versions, the patches involved and steps to reproduce the issue. Expect an acknowledgement within a week. Fixes ship before advisories, with credit if you want it.

Report unexpected data sharing, unsafe handling of APKs or network responses, weakened app protections, or problems with the build and release pipeline. For ordinary patch bugs, use the [issue tracker](https://github.com/jordanwoodson/lurk-morphe-patches/issues).

## Verify a release

The release workflow publishes a GitHub provenance attestation for each bundle. Replace the filename below with your download.

```sh
gh attestation verify patches-1.23.0.mpp --repo jordanwoodson/lurk-morphe-patches \
    --signer-workflow jordanwoodson/lurk-morphe-patches/.github/workflows/release.yml
```

The attestation identifies the commit that started the build. Its child is the tagged release commit containing the generated metadata. Manager downloads the bundle from GitHub Releases. The bundle has no separate signature. Your own signing key signs the patched apps.

Security fixes target the latest Lurk release and its [supported app versions](README.md#install).

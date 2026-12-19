# Release preparation

Repository: `prat89/Widgetify-Patches`. Distribute only the approved eight patches and six extension modules; never publish the full development tree, original APK/XAPK, private screenshots, keys or diagnostics.

## Release gates

- [x] Public source scope and five JVM regression suites passed.
- [x] Signed MPP 1.0.0 compiled in GitHub Actions run 50136917178; embedded signature metadata and expected public key checked; MPP ZIP integrity and download SHA-256 verified.
- [x] Maintainer accepted the validation MPP on Android 17, 17 December 2026. Other Android versions and launcher combinations not independently verified.
- [x] GPL-3.0-only approved; root LICENSE and upstream NOTICE present.
- [x] README screenshot gallery and social preview artwork prepared. External website captures omitted from the publication gallery.
- [x] Semantic Release dry-run 50137988561 selected v1.0.0.
- [ ] Make repository public and manually dispatch release.yml with publish=true.
- [ ] Verify published MPP, checksum, generated patches-list.json, patches-bundle.json and Morphe source import; set GitHub Social Preview.

Release approval is recorded in [RELEASE-APPROVED.md](RELEASE-APPROVED.md).

## Workflow

The manual release workflow is based on the [Morphe template](https://github.com/MorpheApp/morphe-patches-template). It uses Semantic Release, the dedicated MORPHE_SIGNING_KEY secret and the committed public key. The default input is dry-run. Publishing requires a public repository, LICENSE, NOTICE and recorded acceptance. Do not dispatch another release or push to main during an active release run. Verify the generated manifest and download URLs before community promotion.

## Signing

Never commit the private signing key. Keep the encrypted backup separately. A Morphe bundle signing key is distinct from the APK installation certificate.

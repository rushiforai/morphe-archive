# Release process

The [validation workflow](../.github/workflows/validate.yml) checks changes before release. The [PR helper](../.github/workflows/open_pull_request.yml) runs manually on `dev` and opens a PR to `main`. For an authorized release, manually run [Release](../.github/workflows/release.yml) on `main` after the changes land.

1. Complete [local verification](DEVELOPMENT.md) and the intended [compatibility checks](COMPATIBILITY.md). Review the exact source, public documentation and version decision.
2. Use the rules in [`.releaserc`](../.releaserc). Check breaking commits with the locked analyzer and a `BREAKING CHANGE:` footer. Custom type rules can take precedence over the default breaking-change rule.
3. The release workflow uses semantic-release to set the release identity, regenerate metadata, verify the package and publish the MPP. The MPE is embedded. Keep the changelog, manifests and generated README patch table under the release workflow's control.
4. Verify the published tag, asset hash, provenance and anonymous Manager source metadata. Keep past release assets and signing material available for rollback.

Candidate verification checks published metadata while building a local package. Release verification requires matching generated metadata and an exact release identity.

## Stable release gate

For device testing, run `tools/workspace/verify-full.ps1 -Offline -RerunTests -RcVersion 2.1.0 -RunId m31-rc` from the workspace. This candidate-only option passes the version and release build ID to Gradle and checks the receipt and bundle. Published metadata stays unchanged. Record the frozen hash and run the Desktop matrix separately.

After device acceptance, squash the feature branch into dev with a single `feat(captions)` commit describing the shipped changes. Preserve the original branch. Merge dev into main without bringing in the original feature history. Check the resulting commit range against the last release tag.

Run Release on main with the required `expected_version` input, for example `2.1.0` without a leading v. Both preview and publication run the same verifyRelease check before prepare. A missing, malformed or different version blocks publication. If no release is calculated, semantic-release skips publication.

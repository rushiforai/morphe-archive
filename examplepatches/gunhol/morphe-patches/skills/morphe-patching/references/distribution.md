# Manager sources and private releases

Verify the released/installed Manager's implementation before relying on private
sources. Manager 1.34.0 was inspected: a GitHub repository URL normalizes to
`https://raw.githubusercontent.com/OWNER/REPO/main/patches-bundle.json`.
Prerelease mode can also consult `dev`; a main-only source does not need a dev
branch. Do not create one merely because a template lists it.

The third-party `MorpheAsset` DTO requires these manifest fields:

```json
{
  "version": "1.0.0",
  "download_url": "https://github.com/OWNER/REPO/releases/download/v1.0.0/patches-1.0.0.mpp",
  "created_at": "2026-10-07T21:37:07",
  "description": "Release notes"
}
```

`created_at` is a timezone-less ISO local datetime in the inspected schema.
`signature_download_url` and `page_url` are optional. A populated signature URL
must actually exist. A root `patches-list.json` is not required by the inspected
download/load route; it can be generated for presentation if wanted.

Reuse the official template's `.github/workflows/release.yml`, `.releaserc`, and
npm dependency files rather than inventing a publisher. Its Morphe changelog
plugin generates the manifest, the Gradle plugin builds the versioned `.mpp`, and
the Git/GitHub plugins commit metadata and attach the release asset. Do not
hand-edit generated release files. A source needs BOTH the manifest on its
configured branch and the asset at its declared URL.

A private, single-user source can reduce the template to manual dispatch and
main-only releases, omit backmerge/attestation, and use repository-scoped Actions
permissions `contents: write` and `packages: read`. Do not give a compiler or npm
publisher an account-wide token. An ordinary push need not automatically release
unfinished patches. Review dependency advisories before expanding to untrusted
contributors or inputs. npm 12 disables Git dependency fetching by default; a
per-command `--allow-git=root` permits the template's explicitly declared Morphe
changelog dependency without changing global policy.

The user's release policy is stricter than an experimental flag inside the MPP:
if ANY app target is experimental, its bundle release must be GitHub pre-release
and not Latest. Use the template's native `dev` prerelease branch/channel and keep
stable `main` free of experimental targets. Manager's optional prerelease mode can
then consult the `dev` manifest without replacing the default stable source.
After explicit successful device testing, stable publication can remove the flag.

An explicitly requested in-place replacement is exceptional: retain the requested
version, rebuild its asset, refresh the generated manifest timestamp/notes, and
keep its release tag consistent with the replacement source. Do not run the normal
semantic-release workflow if it would create an unwanted version bump. Verify
the replacement digest and metadata before declaring it ready.

Manager's private source credential is separate from its build credential. It
needs read access to the selected repository's contents/releases, not merely
`read:packages`; a fine-grained token limited to that repository is preferable
where supported. Never obtain it by asking the user to paste it into chat.
Manager's built-in token-creation link currently selects `public_repo`, which
does not read a private repository. Configure repository-readable permissions
explicitly instead of following that default for a private source.

In the inspected Manager, a missing raw GitHub file is retried with its configured
PAT. A private release download is resolved through the authenticated GitHub
release-asset API, then fetched using a signed redirect without forwarding the
PAT to the asset CDN. Leaving a repo private is compatible with this route.

Before declaring a source ready, verify visibility, root manifest, release tag,
asset filename, downloaded bundle metadata, and bundle loading. Keep installation
and premium-feature behavior verification separate. Merely committing Kotlin
source does not make it a usable Manager source.

Primary references:
- https://github.com/MorpheApp/morphe-patches-template
- https://github.com/hoo-dles/morphe-patches
- https://github.com/MorpheApp/morphe-manager
- https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-gradle-registry

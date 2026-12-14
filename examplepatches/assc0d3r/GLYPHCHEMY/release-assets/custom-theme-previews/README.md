# Custom theme preview bundle (v1)

`v1/custom-theme-previews-v1.zip` is the published preview bundle that the Gboard custom theme
settings download and that `GboardCustomThemePreviewRepository` installs. The extension unit test
`GboardCustomThemePreviewRepositoryTest#publishedV1ArchiveMatchesRuntimeInstallerContract` reads
this exact file and checks that the runtime installer accepts it.

The archive stays in the tree because the images inside it cannot be rebuilt byte-for-byte from
upstream: the theme packs hold full-size images, and this bundle holds resized JPEGs. So the
archive is the record of those bytes, and `tools/custom-theme-previews/build-bundle.sh` rebuilds
and checks it instead of regenerating it from the packs.

## What is in it

- 483 preview images (`previews/<pack>/<name>-<hash>.jpg`), 8,954,262 uncompressed bytes.
- `manifest.json` with `schemaVersion`, `bundleVersion`, the SHA-256 the installer pins, the
  preview count and the uncompressed byte total.
- The bundle is 7,957,397 bytes, under the installer's 12 MiB compressed limit.

Checksums:

| File | SHA-256 |
| --- | --- |
| `custom-theme-previews-v1.zip` | `d0424040d009fa8ba50783790e140dfb4431868e9a3bff1e34e2e5bb90f7837f` |
| `custom-theme-previews-v1-manifest.json` | recorded in the file, and the same value as above |

## Where it comes from

The images are theme previews from [GboardThemes/PackRepo](https://github.com/GboardThemes/PackRepo)
at commit `4a8187dbe6b530c012e5996089c6a6246f42c65b`, redistributed with permission. The sibling
manifest records that source and attribution. `src/main/resources/custom-theme-assets/catalog.json`
lists every pack, its download URL and the preview path each theme uses.

## How to rebuild and check it

One command rebuilds the archive from a folder of preview images and compares the result with the
published SHA-256:

```bash
tools/custom-theme-previews/build-bundle.sh --previews <folder of <pack>/<name>-<hash>.jpg files>
```

`--from-zip` takes the previews from the committed archive instead, which is the round-trip check:
it proves the builder on this machine reproduces the published bytes exactly.

```bash
tools/custom-theme-previews/build-bundle.sh --from-zip
```

Both modes build into a scratch folder under `build/` and touch nothing else. When the SHA-256
matches, `--write` replaces the archive and the manifest in `v1/`. A build that does not match
fails, so the published asset cannot be replaced by accident. A deliberate new bundle needs
`--allow-new-sha`, and then the runtime pin in `GboardCustomThemePreviewRepository.SHA256` and its
test must change in the same commit.

The `build.sh` build runs the round-trip check whenever PowerShell is on the machine, so the
committed archive is rebuilt and compared on every build.

The builder itself is `tools/custom-theme-previews/build-release.ps1`, which this wrapper calls:

```powershell
pwsh tools/custom-theme-previews/build-release.ps1 `
    -PreviewDirectory <folder of <pack>/<name>-<hash>.jpg files> `
    -CatalogPath src/main/resources/custom-theme-assets/catalog.json `
    -OutputDirectory release-assets/custom-theme-previews/v1 `
    -Version v1
```

The manifest SHA-256 changes when the images change, and the runtime installer only accepts a
bundle whose manifest matches its contents, so rebuild the manifest and the archive together.

## If the file is missing

A partial checkout, an export or a release job that strips large assets leaves this folder empty.
The archive is committed, so that is a broken checkout, not a reason to skip: restore the file from
the repository at the same commit. The unit test fails when the archive is absent, and its message
names the missing path and this README. Do not weaken the test.

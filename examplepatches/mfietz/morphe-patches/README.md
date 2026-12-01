# Sensate Patches

Morphe patches for the [Sensate](https://sensate.com/) app (`com.bioself.sensatepebble`).

## How to use these patches

Add this repository as a patch source in Morphe Manager or Morphe Desktop:

<a href="https://morphe.software/add-source?github=mfietz/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Or load the patch bundle manually:

1. Download the latest `patches-*.mpp` from the [releases](https://github.com/mfietz/morphe-patches/releases).
2. In Morphe, open **Sources → + → Local** and select the `.mpp` file.
3. Patch the Sensate XAPK with the **Sensate Patches** source.

## Patches

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/mfietz/morphe-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Sensate**](PATCHES.md#sensate-combioselfsensatepebble) | 1 | `1.9.9.3` | [`com.bioself.sensatepebble`](https://play.google.com/store/apps/details?id=com.bioself.sensatepebble) |
<!-- PATCHES_END -->

## Supported app version

- Sensate `1.9.9.3` (XAPK)

## Development

Requirements:

- JDK 21 or newer
- GitHub Packages authentication with the `read:packages` scope

```bash
gh auth refresh -s read:packages
export GITHUB_ACTOR=$(gh api user -q .login)
export GITHUB_TOKEN=$(gh auth token)
./gradlew buildAndroid
```

The patch bundle is written to `patches/build/libs/patches-1.0.0.mpp`.

To test the patch locally with Morphe Desktop/CLI:

```bash
morphe patch -p patches/build/libs/patches-1.0.0.mpp Sensate_1.9.9.3_APKPure.xapk
```

The original XAPK is not committed to this repository. Place it in the project root before patching.

## Releases

Pushing to `main` runs the release workflow. [semantic-release](https://semantic-release.gitbook.io/) creates a new release when the commit message is a `feat`, `fix`, `perf`, or `bump` commit (see [.releaserc](.releaserc)). The workflow builds and signs the `.mpp`, uploads it to the GitHub release, and updates `patches-bundle.json`, `patches-list.json`, `README.md`, and `PATCHES.md`.

The bundle is signed with the key in the `MORPHE_SIGNING_KEY` repository secret. The matching public key is `morphe-signing.pub`.

## License

This project is licensed under the GNU General Public License v3.0. See [LICENSE](LICENSE).

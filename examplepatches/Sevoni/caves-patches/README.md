# Caves (Roguelike) — Morphe patches

Patches for **Caves (Roguelike)** (`thirty.six.dev.underworld`), built for
[Morphe](https://morphe.software).

## Add to Morphe Manager

<a href="https://morphe.software/add-source?github=Sevoni/caves-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Or paste the repository URL as a patch source:

```
https://github.com/Sevoni/caves-patches
```

## Patches

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/Sevoni/caves-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**7 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Caves (Roguelike)**](PATCHES.md#caves-roguelike-thirtysixdevunderworld) | 7 | `0.95.3.93` | [`thirty.six.dev.underworld`](https://play.google.com/store/apps/details?id=thirty.six.dev.underworld) |
<!-- PATCHES_END -->

## Supported versions

| App | Package | Versions |
|---|---|---|
| Caves (Roguelike) | `thirty.six.dev.underworld` | `0.95.3.93` (52565) |

The patches are keyed on the package name, but every target is pinned to a dex-level signature.
On a build they were not written for they fail while locating their target instead of patching
something unrelated — that is deliberate. Supporting a new version means re-anchoring the
fingerprints against its `classes8.dex`.

## Building

```
./gradlew :patches:generatePatchesList :patches:buildAndroid --console=plain
```

Output: `patches/build/libs/patches-<version>.mpp`. The task order matters —
`generatePatchesList` before `buildAndroid`, otherwise the bundle comes out without its dex.

JDK 17–21 (a newer JDK breaks the release build). The checkout may live in a path with non-ASCII
characters: `android.overridePathCheck=true` is already set in `gradle.properties` for that.

## Notes

- There is no extension code. Every patch here is a pure dex edit, so the bundle carries no
  Java/Kotlin payload and the build needs no Android SDK.
- `docs/` holds the reverse-engineering notes for the supported version: which class owns what,
  which method was patched and why, and what to re-check on the next app update.
- The game has no native engine — the whole game is Java/Kotlin in `classes8.dex`, which is why
  these are all dex edits rather than `libapp.so` patches.

## Releases

Commits follow [Conventional Commits](https://www.conventionalcommits.org/): `feat:` and `fix:`
produce a release, `chore:` does not. Releases are cut by
[`.github/workflows/release.yml`](.github/workflows/release.yml) with semantic-release — the
built `.mpp` is attached to the GitHub release, and `patches-list.json` / `PATCHES.md` are
regenerated. Work on `dev` (pre-releases), merge to `main` for stable.

Releases are signed with `morphe-signing.pub`; the matching private key lives in the
`MORPHE_SIGNING_KEY` repository secret.

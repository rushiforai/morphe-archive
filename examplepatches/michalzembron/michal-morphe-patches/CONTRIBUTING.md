# Contributing

Thanks for helping! Bug reports, feature requests and pull requests are all welcome.

## Issues

Use the [issue forms](https://github.com/michalzembron/michal-morphe-patches/issues/new/choose) and check first that the
issue has not been reported yet. Exact steps to reproduce help the most.

## Pull requests

For anything larger than a small fix, please open an issue first, so we don't both work on the same thing.

1. Create your branch from `dev` and target `dev` in the pull request.
2. Build with `./gradlew buildAndroid`.
3. Check that the patches apply with `./gradlew verifyPatches -Papks="a.apk;b.apk"`, then test the patched app on a device or
   an emulator. Do not attach APKs to the pull request.
4. Describe what you tested: app version, device and Android version.

### Commit messages

Releases are created from commit messages:

- `fix:` for a bug fix, `feat:` for a new feature, `bump:` for a newly supported app version. These create a release.
- `chore:` or `docs:` for everything else. These do not.

### Generated files

`release.yml` updates these, so please do not edit them by hand: `CHANGELOG.md`, `PATCHES.md`, `patches-list.json`,
`patches-bundle.json`, the version in `gradle.properties` and the patches list in `README.md`.

## License

Contributions are licensed under the [GNU General Public License v3.0](LICENSE). If you use code from another project, check
that its license allows it and add it to [NOTICE](NOTICE).

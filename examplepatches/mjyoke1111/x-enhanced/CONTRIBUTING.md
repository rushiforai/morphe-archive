# Contributing to X Enhanced

Thanks for your interest in improving X Enhanced.

## Where to report what

- **X Enhanced packaging, X `12.48–12.51` compatibility, or patch issues:** open an issue in this repository.
- **Upstream base patch discussions:** [crimera/piko](https://github.com/crimera/piko/issues). If the issue relates to X Enhanced features or `12.48–12.51` targets, report it here in `mjyoke1111/x-enhanced`.

## Development workflow

1. Fork this repository and create a branch from `main`.
2. Make your change, keeping attribution and license headers intact.
3. Build and verify:

   ```bash
   ./gradlew :extensions:newx:testDebugUnitTest :patches:test :patches:buildAndroid generatePatchesList
   java -jar morphe-cli.jar list-versions --patches patches/build/libs/patches-*.mpp -f com.twitter.android
   ```

4. Open a pull request describing the change and the X version you tested against.

## License

By contributing, you agree that your contributions are licensed under the
GNU General Public License v3.0 (or later), consistent with the upstream Piko license.

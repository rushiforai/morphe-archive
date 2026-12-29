# Contributing

Thanks for helping improve Rambler Bangla. Please read the [Code of Conduct](CODE_OF_CONDUCT.md) and these guidelines before opening a pull request.

## Where to start

- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) explains the Morphe 2.6 patch suite, extension architecture, legacy standalone patcher, and CI suites.
- [`docs/USER_GUIDE.md`](docs/USER_GUIDE.md) covers user setup, 3-keyboard dictation, and troubleshooting.
- Bug reports and feature ideas belong in [Issues](https://github.com/muhib-karim/Rambler-Bangla/issues/new/choose).
- Security issues belong in private advisories (see [`SECURITY.md`](SECURITY.md)).

## Before you open a pull request

1. Run the fast Python unit & CI guard tests (standard library only, expect `0` warnings):

   ```bash
   python3 -W default -m unittest discover -s tests/python -v
   bash .github/scripts/ci_gate_selftest.sh && bash .github/scripts/url_allowlist_selftest.sh
   ```

2. Run the Morphe & Android extension Gradle suite when modifying `patches/` or `extensions/` (requires JDK 21, Android SDK 35/36, and `GITHUB_ACTOR` + `GITHUB_TOKEN` with `packages:read`):

   ```bash
   ./gradlew --no-daemon \
     :extensions:extension:syncExtension \
     :extensions:calculator:testDebugUnitTest \
     :extensions:calculator:lintDebug \
     :extensions:calculator:syncExtension \
     :extensions:rambler-enhancements:testDebugUnitTest \
     :extensions:rambler-enhancements:lintDebug \
     :extensions:rambler-enhancements:syncExtension \
     :patches:verifyGboardCapabilityWiring \
     :patches:test \
     :patches:buildAndroid \
     generatePatchesList
   ./gradlew --no-daemon :extensions:extension:testDebugUnitTest \
     --tests "dev.jason.gboardpatches.extension.advancedvoice.*" \
     --tests "dev.jason.gboardpatches.extension.rambler.*" \
     --tests "dev.jason.gboardpatches.extension.settings.*" \
     --tests "dev.jason.gboardpatches.extension.swiftkey.*"
   ```

3. Optional — when touching `legacy/` (`legacy/standalone-patcher/`, `legacy/extension-src/`, `legacy/rename/`, `legacy/fixtures/`, `legacy/fingerprints/`, `legacy/tools-src/`), fetch the pinned toolchain and run the legacy 18.3.1 static suite:

   ```bash
   bash scripts/bootstrap_tools.sh
   pip install androguard==4.1.4
   source tools/tool-env.sh
   bash tests/run_tests.sh      # expect "TEST SUITE: 22 passed, 0 failed"
   ```

4. Keep changes focused and fail-closed: a fingerprint, bytecode-anchor, or dataflow mismatch must abort cleanly rather than guess.
5. Conversion, normalizer, or lexicon changes require unit/regression tests and must keep `tests/dictation/bangla_eval.jsonl` unmodified (`0`-byte diff). New smali hook methods/fields must pass `RamblerDexAbiVerificationTest`. Keep the Python unit test count in `README.md` and `docs/index.html` synchronized (`test_docs_homepage.py` checks parity).
6. If you modify `data/loanspell/overrides.tsv`, regenerate the Java table with `data/loanspell/gen_java.py` (tested in CI).
7. Update [`CHANGELOG.md`](CHANGELOG.md) and relevant docs when user-visible behavior changes.

## Which CI runs on your pull request

A `changes` job in `.github/workflows/ci.yml` classifies the diff before the heavy work starts. Pull requests that only touch Markdown, `docs/`, badges or images skip the Python, static-suite and Gradle steps; the jobs still run and report, so required checks are unaffected. Anything touching code runs the full suite, and pushes to `main` always run everything.

## What not to commit

- APKs, `.mpp`/`.rve` bundles, DEX files, keystores, or signing keys (`.gitignore` blocks common build artifacts).
- Google proprietary assets or full prompt strings (store SHA-256 fingerprints and minimal identifying anchors only).
- API keys, tokens, personal email addresses, local workspace paths, or private device diagnostics.

## Licence

By contributing, you agree that your contributions are released under the GNU General Public License v3.0 (see [`LICENSE`](LICENSE)).

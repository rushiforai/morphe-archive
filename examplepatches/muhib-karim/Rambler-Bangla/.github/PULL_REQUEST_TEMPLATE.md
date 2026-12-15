## Summary

<!-- What does this change and why? Link the issue if there is one. -->

## Type of change

- [ ] Morphe bundle & Android extensions (`patches/`, `extensions/`)
- [ ] Legacy 18.3.1 patcher / runtime (`legacy/standalone-patcher/`, `legacy/extension-src/`, `legacy/fingerprints/`)
- [ ] Tests or fixture (`tests/`, `legacy/fixtures/`)
- [ ] Tooling (`scripts/`, `legacy/rename/`, `legacy/tools-src/`)
- [ ] Documentation or site (`docs/`, `README.md`)

## Testing

- [ ] `python3 -W default -m unittest discover -s tests/python -v` passes with zero warnings
- [ ] Gradle CI suite (`:patches:test`, extension unit/Robolectric tests, `lintDebug`, `:patches:buildAndroid`) passes if `patches/` or `extensions/` changed
- [ ] `bash tests/run_tests.sh` reports `0 failed` (after `scripts/bootstrap_tools.sh` and `source tools/tool-env.sh`)
- [ ] Conversion changes come with input/expected fixtures or unit tests that lock the behavior

## Checklist

- [ ] The patch stays fail-closed: a fingerprint, anchor or dataflow mismatch still aborts with no output
- [ ] No APKs, DEX files, keystores, signing keys, Google content, tokens or personal data are included
- [ ] Docs and `CHANGELOG.md` are updated if behavior changed
- [ ] I agree my contribution is released under GPL-3.0

# Release audit

Run from the repository root with Python 3.11+ and the Node version in `.nvmrc`.

```sh
python -m unittest discover -s scripts -t . -p "test_*.py"
python scripts/release_audit.py --static
python scripts/release_audit.py --static --exclude-packages com.booking,com.netflix.mediaclient
python scripts/release_audit.py --mpp PATH_TO_BUNDLE --pipeline build/omega-pipeline
```

`--static` runs the Python suite, SSOT and provenance checks, checks the target fingerprints and reads the cached upstream snapshot. Release CI uses `--static --live` after the Kotlin export with dependencies from `npm ci --ignore-scripts --include=dev`. Unreported or differing store versions and missing reference APK versions are marked `REVIEW`. Source errors, stale target fingerprints and static errors fail CI. `STATIC_ONLY` never certifies APKs. A listing can be older than the baseline or vary by country.

Full mode requires live coverage, Android SDK build tools, stock `apks/<slug>/base.apk` and splits, the exact MPP and Omega reports and outputs for each selected package. Use `--stock-root DIR` for a different checkout containing `apks/`, and `--mode clone` for clone outputs. Missing or stale evidence and upstream review items fail the command. Read `build/release-audit/report.json`, `upstream.json` and the full run’s `inventory.json`. Use a distinct `--out DIR` for concurrent runs. The command never patches, signs or publishes.

The exclusion list scopes package comparisons only. Global source licensing, documentation and regression tests still run. The Gradle export option `-PauditExcludePackages=com.booking,com.netflix.mediaclient` writes `patches/build/audit/patches-list.json` separately. It does not change the MPP or the release catalog. Filtered checks cannot write SSOT or upstream state.

## Updating coverage

On the authorized patching host, use Omega `--coverage-profile` to enable the reference selection, including opt-in patches. The pipeline checks Morphe results, probe misses and the minimum number of DEX calls per host method and extension signature. A single missing site fails even if the total count is unchanged. Review zero-hit optional probes individually. DEX calls cannot prove runtime behavior, resource changes, native hooks or inline mutations. A missing probe outside the registered sites can escape detection.

```sh
python scripts/anchor_coverage.py --apk OUTPUT.apk --report MORPHE.json --log RUN.log
python scripts/anchor_coverage.py --apk OUTPUT.apk --report MORPHE.json --log RUN.log --candidate build/candidate.json
```

A candidate is a separate file. Compare it against `docs/compatibility/anchor-coverage.json`, investigate lost sites and review new calls and patch selection before accepting it. Keep independent version profiles under `versions`. The fingerprint covers stock identity, patch names, defaults and targets. A version mismatch blocks a full audit. The initial Zalo and Booking references cover 26.12.02.r1 and 71.8.2 only. Other selections are recorded in `requiredPatches`.

`audit_apks_versions.py` prefers local REA inventory and falls back to public mirrors with current SSOT identities. `--inventory FILE` selects one input explicitly. Only verified local inventory may regenerate SSOT. Store history is updated separately by the watcher.

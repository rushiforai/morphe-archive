# Legacy Gboard 18.3.1 Standalone Patcher

This directory archives the standalone Gboard 18.3.1 smali/DEX patcher, side-by-side identity renamer, synthetic fixture pipeline, and legacy Java runtime sources.

Active Rambler Bangla production builds live in the top-level Morphe patch bundle (`patches/`) and Android extension modules (`extensions/`). The legacy 18.3.1 toolchain is preserved here intact for reproducibility and CI regression coverage. No Google binaries or signing keys are included.

## Contents

| Directory | Purpose |
| :--- | :--- |
| `standalone-patcher/` | Fail-closed, fingerprint-guarded smali/DEX patcher (`dex_patch.py`) |
| `extension-src/` | Legacy Java runtime sources (Bengali script gate, loan-spelling table, clipboard history) |
| `fingerprints/` | SHA-256 method/string fingerprint profiles (`gboard-18.3.1.json`, `clipboard-history-rc4.json`) |
| `rename/` | Side-by-side package & AXML/ARSC identity renamer (`rename_apk.py`, `axml_pool.py`) |
| `fixtures/` | Synthetic, Google-free fixture APK generator (`build_fixture.sh`, `build_fixture.py`) |
| `tools-src/` | Minimal v1/v2 APK signer/verifier (`MiniApkSigner.java`) and pinned toolchain checksums (`toolchain.sha256`) |

## Running the Legacy Test Suites

From the repository root:

### 1. Python unit tests (no toolchain or JDK required for pure-Python helpers)

```bash
python3 -W default -m unittest discover -s tests/python -v
```

### 2. Full static test suite (`tests/run_tests.sh`)

Requires JDK 17+ (`javac` on `PATH`; CI uses Temurin 21), Python 3 with `androguard==4.1.4`, and the pinned build/test jars fetched into `./tools`:

```bash
python3 -m pip install androguard==4.1.4
bash scripts/bootstrap_tools.sh
source tools/tool-env.sh
bash tests/run_tests.sh
```

`tests/run_tests.sh` compiles the legacy runtime policy tests, builds the synthetic fixture APK under `legacy/fixtures/out/`, runs `analyze`, `patch`, and fail-closed negative checks, validates APK Signature Scheme v2 + `androguard` parsing, verifies `rename_apk.py` round-trip labeling, and checks `scripts/verify_apk.sh`. A passing run ends with `TEST SUITE: 22 passed, 0 failed`.

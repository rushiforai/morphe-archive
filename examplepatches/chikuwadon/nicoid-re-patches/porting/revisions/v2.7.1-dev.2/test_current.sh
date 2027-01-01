#!/usr/bin/env bash
set -euo pipefail
here="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
bash "$here/../v2.7.1-dev.1/test_current.sh" "$@"
python3 -B "$here/../../../.github/scripts/test_helper_compile_stubs.py"

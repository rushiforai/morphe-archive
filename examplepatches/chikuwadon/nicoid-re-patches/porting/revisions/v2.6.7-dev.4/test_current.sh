#!/usr/bin/env bash
set -euo pipefail
here="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
bash "$here/../v2.6.7-dev.3/test_current.sh" "$@"
python3 -B "$here/test_successor.py"

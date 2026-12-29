#!/usr/bin/env bash
set -euo pipefail
here="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
python3 -B "$here/test_cumulative.py"
python3 -B "$here/../v2.6.7-dev.2/material/test_pins.py"
python3 -B "$here/test_trace_abi.py"

#!/usr/bin/env bash
set -euo pipefail
rev="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
python3 -B "$rev/test_contract.py"

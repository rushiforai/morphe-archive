#!/usr/bin/env bash
set -euo pipefail
bash "$(dirname "$0")/../v2.6.6-dev.2/test_current.sh" "$@"

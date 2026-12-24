#!/usr/bin/env bash
set -euo pipefail
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
if command -v termux-wake-lock >/dev/null 2>&1; then
  termux-wake-lock || true
fi
exec node "$DIR/server.mjs" "$@"

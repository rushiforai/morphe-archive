#!/usr/bin/env bash
# Runs a command with a hard memory cap, outside whatever service started this shell.
# Builds on pavios must go through this: an uncapped Android build once took t3.service down.
#   scripts/capped.sh <command> [args...]        (cap: MPU_BUILD_MEMORY, default 3G)
set -euo pipefail
export XDG_RUNTIME_DIR="${XDG_RUNTIME_DIR:-/run/user/$(id -u)}"
if command -v systemd-run >/dev/null && systemctl --user is-system-running >/dev/null 2>&1; then
  exec systemd-run --user --scope --quiet --collect \
    -p MemoryMax="${MPU_BUILD_MEMORY:-3G}" -p MemorySwapMax=0 "$@"
fi
exec "$@"

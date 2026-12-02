#!/usr/bin/env bash
set -euo pipefail
source_dir=$(realpath "$1"); out=$(realpath -m "$2"); work=$(realpath "$3")
tmp=$(mktemp -d); trap 'rm -rf -- "$tmp"' EXIT
python3 "$source_dir/tools/stage.py" "$work/smali" "$tmp/payload" "${4:?patch version required}"
mkdir -p "$(dirname "$out")"; if [[ -d "$out" ]]; then rm -rf -- "$out"; fi
mv "$tmp/payload" "$out"

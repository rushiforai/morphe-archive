#!/usr/bin/env bash
# Apply the newest built bundle to a stock APK with --validate, then guard the two
# failure modes CI cannot see: a missing fingerprint and a memory blowup from making
# far too many classes mutable.
#
# Usage: tools/apply_check.sh <stock-apk-or-bundle> [out-dir]
set -euo pipefail

cd "$(dirname "$0")/.."

if [ "$#" -lt 1 ] || [ "$#" -gt 2 ]; then
  echo "usage: tools/apply_check.sh <stock-apk-or-bundle> [out-dir]" >&2
  exit 2
fi

stock="$1"
if [ ! -f "$stock" ]; then
  echo "stock file not found: $stock" >&2
  exit 2
fi

out_dir="${2:-.tmp/_shared/apply-check}"
mkdir -p "$out_dir"

if [ -z "${MORPHE_KEYSTORE:-}" ]; then
  signing_env="${HOME}/Projects/hyzor/.signing/env"
  if [ ! -f "$signing_env" ]; then
    echo "MORPHE_KEYSTORE is unset and $signing_env does not exist" >&2
    exit 1
  fi
  # shellcheck source=/dev/null
  source "$signing_env"
fi

# shellcheck disable=SC2012 # newest by mtime, matching the signing instructions in AGENTS.md
bundle="$(ls -t patches/build/libs/patches-*.mpp 2>/dev/null | head -1 || true)"
if [ -z "$bundle" ]; then
  echo "no built bundle in patches/build/libs; run ./gradlew :patches:buildAndroid first" >&2
  exit 1
fi

echo "==> Verify fingerprints in $stock"
python3 tools/verify_fingerprints.py "$stock"

echo "==> Apply $bundle with --validate"
log="$out_dir/apply.log"
export MORPHE_DATA_DIR="$PWD/.tmp/_shared/morphe-data"
if ! morphe patch \
  --patches "$bundle" \
  --validate \
  --keystore "$MORPHE_KEYSTORE" \
  --keystore-entry-alias "$MORPHE_KEYSTORE_ALIAS" \
  --keystore-entry-password "$MORPHE_KEYSTORE_PASSWORD" \
  --keystore-password "$MORPHE_KEYSTORE_PASSWORD" \
  --result-file "$out_dir/apply.json" \
  -o "$out_dir/patched.apk" \
  "$stock" >"$log" 2>&1; then
  tail -40 "$log" >&2
  echo "morphe apply failed; full log: $log" >&2
  exit 1
fi

if grep -qE '\[ERROR\]|ERROR:' "$log"; then
  grep -nE '\[ERROR\]|ERROR:' "$log" >&2
  echo "apply log contains ERROR lines: $log" >&2
  exit 1
fi

changed_line="$(grep -oE 'Changed [0-9]+ of [0-9]+ classes to mutable' "$log" | tail -1 || true)"
if [ -z "$changed_line" ]; then
  echo "no 'Changed N of M classes to mutable' line in $log; cannot check the memory gate" >&2
  exit 1
fi
read -r changed total < <(awk '{print $2, $4}' <<<"$changed_line")
max_classes="${MAX_MUTABLE_CLASSES:-250}"
max_percent="${MAX_MUTABLE_PERCENT:-2}"
if [ "$changed" -gt "$max_classes" ] || [ $((changed * 100)) -gt $((total * max_percent)) ]; then
  echo "too many mutable classes: $changed of $total" >&2
  echo "limit: $max_classes classes and $max_percent%; check mutableClassDefBy usage" >&2
  exit 1
fi

echo "OK: $changed of $total classes made mutable; patched APK in $out_dir/patched.apk"

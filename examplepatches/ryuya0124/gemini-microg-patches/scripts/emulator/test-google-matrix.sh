#!/usr/bin/env bash
# Run the offline Google regression suite once for each tab-separated input pair.
set -euo pipefail
source "$(dirname "$0")/../lib/common.sh"
[[ $# == 2 && "$1" =~ ^emulator-[0-9]+$ ]] || fail "Usage: $0 emulator-PORT MATRIX.tsv (version, original, patched)"
serial="$1"
require_file "$2"
[[ -s "$2" ]] || fail "No test cases"
tests="$ROOT/scripts/emulator"
work=$(mktemp -d "$BUILD_DIR/google-tests.XXXXXXXX")
trap 'rm -rf "$work"' EXIT
count=0
while IFS=$'\t' read -r version original patched extra || [[ -n "$version" ]]; do
  [[ -z "$extra" && "$version" =~ ^17\.[0-9]+\.[0-9]+\.(ve|sa)\.arm64$ ]] || fail "Invalid matrix row"
  require_file "$original"
  require_file "$patched"
  profile="$ROOT/docs/versions/com.google.android.googlequicksearchbox/$version.json"
  require_file "$profile"
  hash=$(shasum -a 256 "$original" | cut -d' ' -f1)
  jq -e --arg hash "$hash" '.inputSha256 | any(. == $hash)' "$profile" >/dev/null || fail "Input mismatch for $version"
  printf '%s\t%s\t%s\n' "$version" "$original" "$patched" >> "$work/checked.tsv"
  count=$((count+1))
done < "$2"
bash "$tests/test-assistant-policy.sh" "$serial" "$work/checked.tsv" </dev/null
while IFS=$'\t' read -r version _ patched; do
  # Conversation and avatar baselines would require an older patched build.
  bash "$tests/test-conversation.sh" "$serial" "$version" - "$patched" </dev/null
  bash "$tests/test-photo.sh" "$serial" "$version" - "$patched" </dev/null
  bash "$tests/test-drive-selection.sh" "$serial" "$patched" </dev/null
  bash "$tests/test-haptics.sh" "$serial" "$patched" </dev/null
done < "$work/checked.tsv"
echo "PASS $count Google inputs"

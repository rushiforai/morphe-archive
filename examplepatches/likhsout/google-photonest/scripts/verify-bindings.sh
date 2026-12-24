#!/usr/bin/env bash
set -euo pipefail
REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MORPHE_CLI="${MORPHE_CLI:-$(command -v morphe-cli || true)}"
STOCK_APK_DIR="${STOCK_APK_DIR:-$REPO_ROOT/stock_apks}"
[[ -n "$MORPHE_CLI" && -x "$MORPHE_CLI" ]] || { echo "ERROR: morphe-cli not found/executable" >&2; exit 1; }
if [[ $# -ge 1 && "$1" == *.mpp ]]; then MPP_PATH="$1"; shift
else MPP_PATH="$(ls -t "$REPO_ROOT"/patches/build/libs/patches-*.mpp 2>/dev/null | grep -vE '(-sources|-javadoc)\.mpp$' | head -n 1 || true)"; fi
[[ -n "$MPP_PATH" && -f "$MPP_PATH" ]] || { echo "ERROR: No .mpp bundle found" >&2; exit 1; }
declare -a APKS=()
if [[ $# -ge 1 ]]; then APKS=("$@"); else while IFS= read -r f; do APKS+=("$f"); done < <(ls -1 "$STOCK_APK_DIR"/*photos*.apk 2>/dev/null | sort); fi
[[ ${#APKS[@]} -gt 0 ]] || { echo "ERROR: No stock APKs found" >&2; exit 1; }

REQUIRED_BINDINGS=(
  "Bound BentoDecorationPatch" "Bound PhotosMapHelper symbols" "Bound PhotosBackupHelper account symbols"
  "Bound GmsCoreSystemCompat" "Bound BackupNotificationManager" "Bound UploadStatusModelViewModel"
  "Bound LocalCreationDownloader status symbols" "Bound LocalCreationDownloader MFY & URI symbols"
  "Bound InCameraFolderFeature" "Guarded CreateItemButtonText" "Bound StoryFontResolver"
  "Bound Toolkit symbols dynamically" "Bound Settings menu item" "Applied: GmsCore support"
)
TMP_DIR="$(mktemp -d /tmp/morphe_verify.XXXXXX)"; trap 'rm -rf "$TMP_DIR"' EXIT
echo -e "Verifying MPP: $MPP_PATH\nTarget APKs: ${#APKS[@]}\n"
OVERALL_FAIL=0
for apk in "${APKS[@]}"; do
  base="$(basename "$apk")"; echo "=== $base ==="
  out_apk="$TMP_DIR/patched.apk"; log_file="$TMP_DIR/patch.log"; rm -f "$out_apk" "$TMP_DIR/patched.keystore" "$log_file"
  "$MORPHE_CLI" patch -p "$MPP_PATH" -o "$out_apk" "$apk" >"$log_file" 2>&1 || { echo "  [FAIL] morphe-cli exited non-zero"; tail -n 30 "$log_file"; OVERALL_FAIL=1; continue; }
  apk_fail=0
  for pattern in "${REQUIRED_BINDINGS[@]}"; do
    if grep -Fq "$pattern" "$log_file"; then
      line="$(grep -Fm 1 "$pattern" "$log_file" | sed 's/^INFO: //')"; echo "  [OK]   $line"
      [[ "$pattern" == Bound* ]] && echo "$line" | grep -Eq '(^|[^A-Za-z0-9_])null([^A-Za-z0-9_]|$)' && { echo "  [FAIL] Null binding: $line"; apk_fail=1; }
    else echo "  [MISS] $pattern"; apk_fail=1; fi
  done
  if [[ "$base" != *"_8.0."* ]]; then
    if grep -Fq "Bound PhotosBackupHelper fields" "$log_file"; then echo "  [OK]   $(grep -Fm 1 "Bound PhotosBackupHelper fields" "$log_file" | sed 's/^INFO: //')"
    else echo "  [MISS] Bound PhotosBackupHelper fields (8.1+)"; apk_fail=1; fi
  fi
  bad="$(grep -E 'WARNING:|ERROR:|Exception|SEVERE:' "$log_file" | grep -v 'Could not check for CLI update' || true)"
  [[ -n "$bad" ]] && { echo -e "  [FAIL] Warnings/errors:\n$bad"; apk_fail=1; }
  rm -f "$out_apk" "$TMP_DIR/patched.keystore"
  [[ $apk_fail -ne 0 ]] && { OVERALL_FAIL=1; echo "  ==> FAILED: $base"; } || echo "  ==> PASSED: $base"
  echo
done
[[ $OVERALL_FAIL -eq 0 ]] || { echo "RESULT: FAILED"; exit 1; }
echo "RESULT: ALL ${#APKS[@]} APK(s) PASSED with 100% patch-time bindings and 0 warnings/errors"

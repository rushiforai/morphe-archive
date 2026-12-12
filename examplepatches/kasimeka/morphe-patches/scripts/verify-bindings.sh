#!/usr/bin/env bash
# Verifies that all patch-time symbol bindings resolve cleanly with zero warnings/errors
# across one or more stock Google Photos APKs.
#
# Usage:
#   MORPHE_CLI=/path/to/morphe-cli ./scripts/verify-bindings.sh [path/to/patches.mpp] <apk1.apk> [apk2.apk ...]
#
# Defaults:
#   MPP: latest patches/build/libs/patches-*.mpp
#   CLI: $MORPHE_CLI (or `morphe-cli` in PATH)

set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MORPHE_CLI="${MORPHE_CLI:-$(command -v morphe-cli || true)}"

if [[ -z "$MORPHE_CLI" || ! -x "$MORPHE_CLI" ]]; then
    echo "ERROR: morphe-cli not found or not executable. Set MORPHE_CLI=/path/to/morphe-cli" >&2
    exit 1
fi

MPP_PATH=""
if [[ $# -ge 1 && "$1" == *.mpp ]]; then
    MPP_PATH="$1"
    shift
else
    MPP_PATH="$(ls -t "$REPO_ROOT"/patches/build/libs/patches-*.mpp 2>/dev/null | grep -vE -- '-(javadoc|sources)\.mpp$' | head -n 1 || true)"
fi

if [[ -z "$MPP_PATH" || ! -f "$MPP_PATH" ]]; then
    echo "ERROR: No .mpp bundle found. Build first with ./gradlew buildAndroid" >&2
    exit 1
fi

declare -a APKS=()
if [[ $# -ge 1 ]]; then
    APKS=("$@")
fi

if [[ ${#APKS[@]} -eq 0 ]]; then
    echo "ERROR: Pass one or more stock Google Photos APKs." >&2
    exit 1
fi

REQUIRED_BINDINGS=(
    "Bound BentoDecorationPatch"
    "Bound PhotosMapHelper symbols"
    "Bound PhotosBackupHelper account symbols"
    "Bound GmsCoreSystemCompat"
    "Bound BackupNotificationManager"
    "Bound UploadStatusModelViewModel"
    "Bound LocalCreationDownloader status symbols"
    "Bound LocalCreationDownloader MFY & URI symbols"
    "Guarded CreateItemButtonText"
    "Bound Toolkit symbols dynamically"
    "Bound Settings menu item"
    "Applied: GmsCore support"
)

TMP_DIR="$(mktemp -d /tmp/morphe_verify.XXXXXX)"
trap 'rm -rf "$TMP_DIR"' EXIT

echo "Verifying MPP: $MPP_PATH"
echo "Target APKs:   ${#APKS[@]}"
echo

OVERALL_FAIL=0

for apk in "${APKS[@]}"; do
    base="$(basename "$apk")"
    echo "=== $base ==="
    out_apk="$TMP_DIR/patched.apk"
    log_file="$TMP_DIR/patch.log"
    rm -f "$out_apk" "$TMP_DIR/patched.keystore" "$log_file"

    if ! "$MORPHE_CLI" patch -p "$MPP_PATH" -o "$out_apk" "$apk" >"$log_file" 2>&1; then
        echo "  [FAIL] morphe-cli exited non-zero"
        tail -n 30 "$log_file"
        OVERALL_FAIL=1
        continue
    fi

    apk_fail=0

    # Check required bindings
    for pattern in "${REQUIRED_BINDINGS[@]}"; do
        if grep -Fq "$pattern" "$log_file"; then
            line="$(grep -Fm 1 "$pattern" "$log_file" | sed 's/^INFO: //')"
            echo "  [OK]   $line"
            # Flag any unresolved null values inside Bound / Guarded lines
            if echo "$line" | grep -Eq '(^|[^A-Za-z0-9_])null([^A-Za-z0-9_]|$)'; then
                echo "  [FAIL] Unresolved null binding detected in: $line"
                apk_fail=1
            fi
        else
            echo "  [MISS] $pattern"
            apk_fail=1
        fi
    done

    # PhotosBackupHelper GmsBackupSettings fields apply on Photos 8.1+
    if [[ "$base" != *"_8.0."* ]]; then
        if grep -Fq "Bound PhotosBackupHelper fields" "$log_file"; then
            line="$(grep -Fm 1 "Bound PhotosBackupHelper fields" "$log_file" | sed 's/^INFO: //')"
            echo "  [OK]   $line"
            if echo "$line" | grep -Eq '(^|[^A-Za-z0-9_])null([^A-Za-z0-9_]|$)'; then
                echo "  [FAIL] Unresolved null binding detected in: $line"
                apk_fail=1
            fi
        else
            echo "  [MISS] Bound PhotosBackupHelper fields (expected on 8.1+)"
            apk_fail=1
        fi
    fi

    # Check for warnings / errors / exceptions (ignoring offline CLI update check)
    bad_lines="$(grep -E 'WARNING:|ERROR:|Exception|SEVERE:' "$log_file" | grep -vE 'Could not check for CLI update|^DEBUG: HEAD check for ' || true)"
    if [[ -n "$bad_lines" ]]; then
        echo "  [FAIL] Unexpected warnings/errors:"
        echo "$bad_lines" | sed 's/^/         /'
        apk_fail=1
    fi

    rm -f "$out_apk" "$TMP_DIR/patched.keystore"

    if [[ $apk_fail -ne 0 ]]; then
        OVERALL_FAIL=1
        echo "  ==> FAILED: $base"
    else
        echo "  ==> PASSED: $base"
    fi
    echo
done

if [[ $OVERALL_FAIL -ne 0 ]]; then
    echo "RESULT: FAILED (one or more APKs had missing bindings, nulls, or warnings/errors)"
    exit 1
fi

echo "RESULT: ALL ${#APKS[@]} APK(s) PASSED with 100% patch-time bindings and 0 warnings/errors"

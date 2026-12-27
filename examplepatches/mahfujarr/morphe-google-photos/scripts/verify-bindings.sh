#!/usr/bin/env bash
# Verifies that all patch-time symbol bindings resolve cleanly with zero warnings/errors
# across one or more stock Google Photos APKs.
#
# Usage:
#   ./scripts/verify-bindings.sh [--latest] [path/to/patches.mpp] [apk1.apk apk2.apk ...]
#
# Flags:
#   --latest  Only verify the highest-versioned stock APK matching the default glob
#
# Defaults:
#   MPP: latest patches/build/libs/patches-*.mpp
#   APKs: /home/akashsriram/Projects/Morphe/stock_apks/com.google.android.apps.photos_*.apk
#   CLI:  $MORPHE_CLI or /home/akashsriram/Projects/Morphe/scripts/morphe-cli.sh

set -euo pipefail

LATEST_ONLY=0
if [[ "${1:-}" == "--latest" ]]; then
    LATEST_ONLY=1
    shift
fi

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MORPHE_CLI="${MORPHE_CLI:-/home/akashsriram/Projects/Morphe/scripts/morphe-cli.sh}"

if [[ ! -x "$MORPHE_CLI" ]]; then
    echo "ERROR: morphe-cli.sh not found or not executable at $MORPHE_CLI" >&2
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
elif [[ $LATEST_ONLY -eq 1 ]]; then
    latest_apk="$(ls -1 /home/akashsriram/Projects/Morphe/stock_apks/com.google.android.apps.photos_8.[34].0.*.apk 2>/dev/null | sort -V | tail -n 1 || true)"
    if [[ -n "$latest_apk" ]]; then
        APKS=("$latest_apk")
    fi
else
    while IFS= read -r f; do
        APKS+=("$f")
    done < <(ls -1 /home/akashsriram/Projects/Morphe/stock_apks/com.google.android.apps.photos_8.[34].0.*.apk 2>/dev/null | sort)
fi

if [[ ${#APKS[@]} -eq 0 ]]; then
    echo "ERROR: No stock APKs found." >&2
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
    "Bound InCameraFolderFeature"
    "Guarded CreateItemButtonText"
    "Bound StoryFontResolver"
    "Bound Toolkit symbols dynamically"
    "Bound Settings menu item"
    "Bound share privacy hooks"
    "Redirected "
    "200MB DEX bypass"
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

    # Verify DEX checksums/headers/structure across all output classes*.dex
    DEXDUMP_BIN="${DEXDUMP_BIN:-/home/akashsriram/android-sdk/build-tools/35.0.0/dexdump}"
    AAPT2_BIN="${AAPT2_BIN:-/home/akashsriram/android-sdk/build-tools/35.0.0/aapt2}"
    if [[ -f "$out_apk" && -x "$DEXDUMP_BIN" ]]; then
        dex_dir="$TMP_DIR/dex"
        rm -rf "$dex_dir"
        mkdir -p "$dex_dir"
        unzip -q -o "$out_apk" "classes*.dex" -d "$dex_dir" || true
        dex_count=0
        dex_fail=0
        for dex_file in "$dex_dir"/classes*.dex; do
            [[ -f "$dex_file" ]] || continue
            dex_count=$((dex_count + 1))
            if ! "$DEXDUMP_BIN" -c "$dex_file" >/dev/null 2>&1; then
                echo "  [FAIL] dexdump -c failed on $(basename "$dex_file")"
                dex_fail=1
            fi
        done
        if [[ $dex_count -eq 0 ]]; then
            echo "  [FAIL] No classes*.dex found in patched APK"
            apk_fail=1
        elif [[ $dex_fail -eq 0 ]]; then
            echo "  [OK]   dexdump -c passed on $dex_count DEX file(s)"
        else
            apk_fail=1
        fi
        rm -rf "$dex_dir"
    fi

    # Verify manifest components & stripped telemetry permission in output APK
    if [[ -f "$out_apk" && -x "$AAPT2_BIN" ]]; then
        manifest_txt="$TMP_DIR/manifest_tree.txt"
        "$AAPT2_BIN" dump xmltree "$out_apk" --file AndroidManifest.xml > "$manifest_txt" 2>/dev/null || true
        for comp in \
            "app.morphe.extension.shared.patches.toolkit.SafeOffloadJobService" \
            "app.morphe.extension.shared.patches.privacy.CleanShareProvider" \
            "app.morphe.extension.gphotos.usbscanner.UsbScannerActivity" \
            "com.google.android.apps.photos.settings.InternalActivity"; do
            if grep -Fq "$comp" "$manifest_txt"; then
                echo "  [OK]   Manifest component present: $comp"
            else
                echo "  [MISS] Manifest component missing: $comp"
                apk_fail=1
            fi
        done
        if grep -Fq "com.google.android.gms.permission.AD_ID" "$manifest_txt"; then
            echo "  [FAIL] Stripped AD_ID permission still present in AndroidManifest.xml"
            apk_fail=1
        else
            echo "  [OK]   com.google.android.gms.permission.AD_ID stripped from AndroidManifest.xml"
        fi
        rm -f "$manifest_txt"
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

#!/usr/bin/env bash
set -euo pipefail

SCRIPTS_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PATCH_ROOT="$(cd "$SCRIPTS_DIR/.." && pwd)"
WORKSPACE_ROOT="$(cd "$PATCH_ROOT/.." && pwd)"

TOOLS_DIR="${TOOLS_DIR:-$WORKSPACE_ROOT/tools}"
PATCHER_JAR="${PATCHER_JAR:-$TOOLS_DIR/patcher.jar}"
MPP_OUT="$PATCH_ROOT/patches/GboardVoiceFirst.mpp"
INPUT_APK="${INPUT_APK:-$WORKSPACE_ROOT/stock-apk/gboard-18.8.3-merged.apk}"
OUTPUT_DIR="$WORKSPACE_ROOT/output"
OUT_APK="$OUTPUT_DIR/Gboard-Voice.apk"
RESULT_JSON="$OUTPUT_DIR/patching-result.json"

KEYSTORE_DIR="$TOOLS_DIR/keystore"
KEYSTORE_PATH="$KEYSTORE_DIR/voicefirst.keystore"
KEYSTORE_PASS_FILE="$KEYSTORE_DIR/voicefirst.password"
KEYSTORE_ALIAS="voicefirst"
SIGNER_NAME="GboardVoiceFirst"

EXTRA_ARGS=()
while [[ $# -gt 0 ]]; do
    case "$1" in
        --phase1)
            EXTRA_ARGS+=(-d "Full Transcript Suggestion Chip" -d "Auto-Collapse to Voice-First Pill" -d "Verbatim Mode")
            shift
            ;;
        --input)
            INPUT_APK="$2"
            shift 2
            ;;
        *)
            EXTRA_ARGS+=("$1")
            shift
            ;;
    esac
done

mkdir -p "$KEYSTORE_DIR" "$OUTPUT_DIR" "$TOOLS_DIR/patcher-tmp"

if [[ ! -f "$KEYSTORE_PATH" ]]; then
    echo "==> Generating persistent local signing keystore: $KEYSTORE_PATH"
    PASS="$(head -c 24 /dev/urandom | od -An -tx1 | tr -d ' \n')"
    (umask 077 && printf '%s\n' "$PASS" > "$KEYSTORE_PASS_FILE")
    (umask 077 && keytool -genkeypair \
        -keystore "$KEYSTORE_PATH" -alias "$KEYSTORE_ALIAS" \
        -keyalg RSA -keysize 2048 -validity 10000 \
        -storepass "$PASS" -keypass "$PASS" \
        -dname "CN=$SIGNER_NAME, OU=Keyboard, O=Local, L=Local, ST=Local, C=US" \
        >/dev/null 2>&1)
fi

KEYSTORE_PASS="$(head -n 1 "$KEYSTORE_PASS_FILE" | tr -d '\r\n')"

"$SCRIPTS_DIR/build-mpp.sh"

echo "==> Patching $INPUT_APK -> $OUT_APK"
rm -rf "$TOOLS_DIR/patcher-tmp"/*
java -jar "$PATCHER_JAR" patch \
    --keystore="$KEYSTORE_PATH" \
    --keystore-password="$KEYSTORE_PASS" \
    --keystore-entry-alias="$KEYSTORE_ALIAS" \
    --keystore-entry-password="$KEYSTORE_PASS" \
    -t="$TOOLS_DIR/patcher-tmp" \
    --signer="$SIGNER_NAME" \
    -p="$MPP_OUT" \
    -o="$OUT_APK" \
    -r="$RESULT_JSON" \
    "${EXTRA_ARGS[@]}" \
    "$INPUT_APK"

echo "==> Sanitizing stock binary XMLs, 16KB aligning, and signing"
python3 "$SCRIPTS_DIR/sanitize-and-sign.py" \
    "$OUT_APK" "$INPUT_APK" "$KEYSTORE_PATH" "$KEYSTORE_ALIAS" "$KEYSTORE_PASS_FILE" \
    "$TOOLS_DIR/sdk/build-tools/35.0.0"

echo "==> Result:"
cat "$RESULT_JSON"
echo ""
ls -lh "$OUT_APK"

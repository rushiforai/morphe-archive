#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TOOLS_DIR="$ROOT_DIR/.local-tools"
mkdir -p "$TOOLS_DIR"

JAVA_BIN="${JAVA_BIN:-$HOME/.gradle/jdks/jetbrains_s_r_o_-21-amd64-linux.2/bin/java}"
if ! command -v "$JAVA_BIN" >/dev/null 2>&1; then
    JAVA_BIN="$(command -v java || true)"
fi
if [[ -z "$JAVA_BIN" ]]; then
    echo "ERROR: Java runtime not found. Set JAVA_BIN." >&2
    exit 1
fi

MORPHE_JAR="$TOOLS_DIR/morphe-desktop-2.8.0-all.jar"
STOCK_APK="${STOCK_APK:-$TOOLS_DIR/Gboard-18.8.3-stock.apkm}"
KEYSTORE_PATH="${MORPHE_KEYSTORE:-}"
if [[ -z "$KEYSTORE_PATH" ]]; then
    for candidate in "$TOOLS_DIR/Morphe.p12" "$TOOLS_DIR/morphe.p12" "$TOOLS_DIR/morphe.bks" "$TOOLS_DIR/morphe.keystore" "$TOOLS_DIR/keystore.bks"; do
        if [[ -f "$candidate" ]]; then
            KEYSTORE_PATH="$candidate"
            break
        fi
    done
fi
KEYSTORE_PATH="${KEYSTORE_PATH:-$TOOLS_DIR/Morphe.p12}"
if [[ "$KEYSTORE_PATH" == *.p12 ]]; then
    KEYSTORE_ALIAS="${MORPHE_KEYSTORE_ALIAS:-morphe}"
    KEYSTORE_PASS="${MORPHE_KEYSTORE_PASS:-Morphe}"
else
    KEYSTORE_ALIAS="${MORPHE_KEYSTORE_ALIAS:-Morphe}"
    KEYSTORE_PASS="${MORPHE_KEYSTORE_PASS:-}"
fi
OUT_APK="$TOOLS_DIR/Gboard-patched-latest.apk"

FETCH_UPSTREAM=1
BUILD_LOCAL=0
INSTALL_ADB=1
RENAME_PKG=1

for arg in "$@"; do
    case "$arg" in
        --no-fetch) FETCH_UPSTREAM=0 ;;
        --build) BUILD_LOCAL=1 ;;
        --no-install) INSTALL_ADB=0 ;;
        --no-rename) RENAME_PKG=0 ;;
        -h|--help)
            cat <<'EOF'
Usage: scripts/update-gboard.sh [options]
  --build       Rebuild our local patches-*.mpp with Gradle before patching
  --no-fetch    Reuse cached Gboard-patches and Rambler .mpp bundles in .local-tools/
  --no-install  Only build .local-tools/Gboard-patched-latest.apk (skip ADB install)
  --no-rename   Disable GboardWu Package Rename (target com.google.android.inputmethod.latin)

Environment variables:
  MORPHE_KEYSTORE       Path to exported Morphe keystore (.p12/.bks/.jks). Default: .local-tools/Morphe.p12
  MORPHE_KEYSTORE_ALIAS Keystore alias (default: morphe for .p12, Morphe otherwise)
  MORPHE_KEYSTORE_PASS  Keystore password (default: Morphe for .p12, empty for BKS)
EOF
            exit 0
            ;;
        *)
            echo "Unknown argument: $arg" >&2
            exit 1
            ;;
    esac
done

if [[ ! -f "$MORPHE_JAR" ]]; then
    echo "==> Downloading morphe-desktop-2.8.0-all.jar..."
    gh release download v2.8.0 -R MorpheApp/morphe-cli -p "morphe-desktop-2.8.0-all.jar" -D "$TOOLS_DIR" --clobber
fi

if [[ ! -f "$STOCK_APK" ]]; then
    echo "==> Pulling Gboard-18.8.3-stock.apkm from connected phone..."
    adb pull /sdcard/Download/Gboard-18.8.3-stock.apkm "$STOCK_APK"
fi

if [[ "$FETCH_UPSTREAM" -eq 1 ]]; then
    echo "==> Checking latest Gboard-patches & Rambler Enhancements releases (including prereleases)..."
    rm -f "$TOOLS_DIR"/patches-*.mpp
    GWU_TAG="$(gh release list -R jasonwu1994/Gboard-patches --limit 1 --json tagName --jq '.[0].tagName')"
    gh release download "$GWU_TAG" -R jasonwu1994/Gboard-patches -p "*.mpp" -D "$TOOLS_DIR" --clobber
    RAMBLER_TAG="$(gh release list -R abotmaker/gboard-rambler-enhancements --limit 1 --json tagName --jq '.[0].tagName')"
    gh release download "$RAMBLER_TAG" -R abotmaker/gboard-rambler-enhancements -p "*.mpp" -D "$TOOLS_DIR" --clobber
fi

if [[ "$BUILD_LOCAL" -eq 1 ]]; then
    echo "==> Building local One-Tap AI Rewrite bundle..."
    (
        cd "$ROOT_DIR"
        ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}" \
        JAVA_HOME="${JAVA_HOME:-$HOME/.gradle/jdks/jetbrains_s_r_o_-21-amd64-linux.2}" \
        GITHUB_ACTOR="${GITHUB_ACTOR:-JayeshVegda}" \
        GITHUB_TOKEN="${GITHUB_TOKEN:-$(gh auth token)}" \
        ./gradlew --no-daemon :patches:buildAndroid
    )
fi

AI_REWRITE_MPP="$(ls -1t "$ROOT_DIR"/patches/build/libs/patches-*.mpp 2>/dev/null | head -n 1 || true)"
if [[ -z "$AI_REWRITE_MPP" ]]; then
    echo "ERROR: No local patches-*.mpp found in patches/build/libs/. Run with --build first." >&2
    exit 1
fi

PATCH_ARGS=()
for mpp in "$TOOLS_DIR"/patches-*.mpp; do
    [[ -f "$mpp" ]] && PATCH_ARGS+=(-p "$mpp")
done
if [[ "$RENAME_PKG" -eq 0 ]]; then
    PATCH_ARGS+=(-d "Package Rename")
fi
PATCH_ARGS+=(-p "$AI_REWRITE_MPP")

SIGN_ARGS=()
if [[ -f "$KEYSTORE_PATH" ]]; then
    echo "==> Signing with keystore: $KEYSTORE_PATH (alias=$KEYSTORE_ALIAS)"
    SIGN_ARGS+=(--keystore="$KEYSTORE_PATH" --keystore-entry-alias="$KEYSTORE_ALIAS")
    if [[ -n "$KEYSTORE_PASS" ]]; then
        SIGN_ARGS+=(--keystore-password="$KEYSTORE_PASS" --keystore-entry-password="$KEYSTORE_PASS")
    fi
else
    echo "WARNING: Keystore not found at $KEYSTORE_PATH; Morphe CLI will use/create a default keystore."
fi

echo "==> Patching Gboard with all 3 bundles..."
"$JAVA_BIN" -Xmx2048m -jar "$MORPHE_JAR" patch \
    "${PATCH_ARGS[@]}" \
    "${SIGN_ARGS[@]}" \
    -o "$OUT_APK" \
    "$STOCK_APK"

echo "==> Built: $OUT_APK ($(du -h "$OUT_APK" | cut -f1))"

if [[ "$INSTALL_ADB" -eq 1 ]]; then
    if adb get-state >/dev/null 2>&1; then
        if [[ -f "$KEYSTORE_PATH" ]]; then
            echo "==> Installing via ADB (in-place update)..."
            adb install -r -d "$OUT_APK" || {
                echo "In-place adb install failed. Pushing to /sdcard/Download/Gboard-patched-latest.apk instead..."
                adb push "$OUT_APK" /sdcard/Download/Gboard-patched-latest.apk
                exit 1
            }
            TARGET_PKG="dev.jason.com.google.android.inputmethod.latin"
            if [[ "$RENAME_PKG" -eq 0 ]]; then
                TARGET_PKG="com.google.android.inputmethod.latin"
            fi
            adb shell am force-stop "$TARGET_PKG" || true
            echo "==> Done! $TARGET_PKG updated & restarted."
        else
            echo "==> Skipping adb install -r (export your Morphe keystore to $KEYSTORE_PATH first so signature matches)."
            echo "==> Pushing patched APK to /sdcard/Download/Gboard-patched-latest.apk..."
            adb push "$OUT_APK" /sdcard/Download/Gboard-patched-latest.apk
        fi
    else
        echo "==> No ADB device connected; skipping device install."
    fi
fi

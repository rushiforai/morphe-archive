#!/usr/bin/env bash
# Shared helpers: locate the repo, fetch the toolchain, keep paths portable.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TOOLS_DIR="$ROOT/.tools"
MORPHE_JAR="$TOOLS_DIR/morphe-desktop.jar"
KOTLINC="$TOOLS_DIR/kotlinc/bin/kotlinc"
KOTLIN_VERSION="${KOTLIN_VERSION:-2.4.21}"
R8_JAR="$TOOLS_DIR/r8.jar"
R8_VERSION="${R8_VERSION:-9.5.34}"
DIST_DIR="$ROOT/dist"
BUILD_DIR="$TOOLS_DIR/build"
MANIFEST="$BUILD_DIR/MANIFEST.MF"

need() {
    command -v "$1" >/dev/null 2>&1 || {
        echo "Missing required command: $1" >&2
        exit 1
    }
}

check_prereqs() {
    need java
    need curl
    need unzip
    need jar
    need python3
    java -version 2>&1 | grep -qE 'version "(1[7-9]|[2-9][0-9])' || {
        echo "Java 17 or newer is required." >&2
        exit 1
    }
}

ensure_toolchain() {
    check_prereqs
    mkdir -p "$TOOLS_DIR" "$DIST_DIR" "$BUILD_DIR"

    if [ ! -f "$MORPHE_JAR" ]; then
        echo "Downloading Morphe patcher (first run only)..."
        local url
        url="$(curl -fsSL https://api.github.com/repos/MorpheApp/morphe-desktop/releases/latest \
            | grep -oE '"browser_download_url": *"[^"]*-all\.jar"' \
            | head -1 | cut -d'"' -f4)"
        [ -n "$url" ] || { echo "Could not resolve the Morphe release URL." >&2; exit 1; }
        curl -fL --retry 3 -o "$MORPHE_JAR.part" "$url"
        mv "$MORPHE_JAR.part" "$MORPHE_JAR"
    fi

    if [ ! -x "$KOTLINC" ]; then
        echo "Downloading Kotlin compiler $KOTLIN_VERSION (first run only)..."
        curl -fL --retry 3 -o "$TOOLS_DIR/kotlin.zip" \
            "https://github.com/JetBrains/kotlin/releases/download/v$KOTLIN_VERSION/kotlin-compiler-$KOTLIN_VERSION.zip"
        rm -rf "$TOOLS_DIR/kotlinc"
        unzip -q "$TOOLS_DIR/kotlin.zip" -d "$TOOLS_DIR"
        rm -f "$TOOLS_DIR/kotlin.zip"
    fi

    if [ ! -f "$R8_JAR" ]; then
        echo "Downloading R8/D8 $R8_VERSION (first run only)..."
        curl -fL --retry 3 -o "$R8_JAR.part" \
            "https://dl.google.com/dl/android/maven2/com/android/tools/r8/$R8_VERSION/r8-$R8_VERSION.jar"
        mv "$R8_JAR.part" "$R8_JAR"
    fi
}

# Morphe Manager 2.8+ loads patches from classes.dex, so the bundle must be
# dexed. The desktop CLI still accepts jars, but the manager rejects bundles
# without dex entries.
dex_classes() {
    local out="$1"
    shift
    rm -rf "$out"
    mkdir -p "$out"
    java -cp "$R8_JAR" com.android.tools.r8.D8 \
        --release --min-api 26 --output "$out" "$@"
}

patcher_version() {
    local version
    version="$(unzip -p "$MORPHE_JAR" app/morphe/patcher/version.properties 2>/dev/null \
        | sed -n 's/^version=//p' | tr -d '\r' | head -1)"
    if [ -z "$version" ]; then
        version="$(unzip -p "$MORPHE_JAR" META-INF/MANIFEST.MF 2>/dev/null \
            | sed -n 's/^Implementation-Version: *//p' | tr -d '\r' | head -1)"
    fi
    printf '%s' "$version"
}

repo_slug() {
    local url
    url="$(git -C "$ROOT" remote get-url origin 2>/dev/null || true)"
    printf '%s' "$url" | sed -E 's#.*github\.com[:/]([^/]+/[^/.]+)(\.git)?$#\1#'
}

github_token() {
    if [ -n "${GITHUB_TOKEN:-}" ]; then
        printf '%s' "$GITHUB_TOKEN"
        return
    fi
    printf 'protocol=https\nhost=github.com\n\n' \
        | git credential fill 2>/dev/null \
        | sed -n 's/^password=//p' | head -1
}

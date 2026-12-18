#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
mkdir -p "$ROOT/tools/base"

echo "==> Downloading Morphe Desktop CLI (v2.7.0)..."
if [ ! -f "$ROOT/tools/morphe-desktop.jar" ]; then
  curl -fL "https://github.com/MorpheApp/morphe-desktop/releases/download/v2.7.0/morphe-desktop-2.7.0-all.jar" \
    -o "$ROOT/tools/morphe-desktop.jar"
fi

echo "==> Downloading jasonwu1994/Gboard-patches (v5.1.0)..."
if [ ! -f "$ROOT/tools/gboard-patches-5.1.0.mpp" ]; then
  curl -fL "https://github.com/jasonwu1994/Gboard-patches/releases/download/v5.1.0/patches-5.1.0.mpp" \
    -o "$ROOT/tools/gboard-patches-5.1.0.mpp"
fi

echo "==> Checking base Gboard XAPK..."
if [ ! -f "$ROOT/tools/base/gboard-18.8.3.xapk" ]; then
  if adb get-state >/dev/null 2>&1; then
    echo "    Pulling gboard-18-8-3-1022711984-release-arm64-v8a.xapk from connected phone..."
    adb pull /sdcard/Download/gboard-18-8-3-1022711984-release-arm64-v8a.xapk "$ROOT/tools/base/gboard-18.8.3.xapk"
  else
    echo "    Place clean Gboard 18.8.3 XAPK at tools/base/gboard-18.8.3.xapk"
  fi
fi

echo "==> Ensuring persistent dev signing keystore..."
if [ ! -f "$ROOT/tools/dev.keystore" ]; then
  keytool -genkeypair -v \
    -keystore "$ROOT/tools/dev.keystore" \
    -storetype PKCS12 \
    -storepass coloros17dev \
    -keypass coloros17dev \
    -alias coloros17 \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=ColorOS17 Gboard Dev, O=Local, C=US" >/dev/null 2>&1
fi

echo "==> Tools ready:"
ls -lh "$ROOT/tools" "$ROOT/tools/base"

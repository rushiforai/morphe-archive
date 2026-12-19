#!/usr/bin/env bash
# Compila offline_test per Android arm64 con l'NDK (CI) e lo mette tra le risorse della patch "ISP develop".
set -euo pipefail
cd "$(dirname "$0")/../.."
NDK="${ANDROID_NDK_LATEST_HOME:-${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-}}}"
if [ -z "$NDK" ] || [ ! -d "$NDK" ]; then
  NDK=$(ls -d "${ANDROID_HOME:-/usr/local/lib/android/sdk}"/ndk/* 2>/dev/null | sort -V | tail -1 || true)
fi
if [ -z "$NDK" ] || [ ! -d "$NDK" ]; then
  echo "::warning::NDK non trovato: offline_isp non compilato (la patch ISP sarà disattivata)"
  exit 0
fi
CC="$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android34-clang"
OUT=patches/src/main/resources/pixelcamera/isp/offline_isp
# Le funzioni di sistema non presenti negli stub dell'NDK (AServiceManager_checkService, AIBinder_markVintfStability,
# ABinderProcess_*, AHardwareBuffer_getNativeHandle) si risolvono a runtime dalle librerie del telefono.
"$CC" -O2 -fPIE -pie -o "$OUT" tools/offline-native/offline_test.c \
  -lbinder_ndk -lnativewindow -lcamera2ndk -ldl -llog -Wl,--unresolved-symbols=ignore-all
"$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-strip" "$OUT" || true
ls -la "$OUT"

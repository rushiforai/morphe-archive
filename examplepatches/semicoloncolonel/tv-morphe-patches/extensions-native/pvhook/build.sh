#!/bin/bash
# Builds out/{arm64-v8a,armeabi-v7a}/libpvhook.so with the exact commands used for
# the shipped binaries. With NDK 28.2.13676358 both outputs are byte-identical to
# the shipped files. jni/CMakeLists.txt is upstream's and builds the same sources
# with the same defines, but adds the NDK toolchain's default flags.
set -euo pipefail
cd "$(dirname "$0")"
NDK="${ANDROID_NDK_HOME:-$HOME/Library/Android/sdk/ndk/28.2.13676358}"
HOST=$(ls "$NDK/toolchains/llvm/prebuilt" | head -1)
BIN="$NDK/toolchains/llvm/prebuilt/$HOST/bin"
cd jni
for pair in "arm64-v8a aarch64-linux-android23-clang++" "armeabi-v7a armv7a-linux-androideabi23-clang++"; do
  abi=${pair%% *}; cc=${pair##* }
  mkdir -p ../out/$abi
  "$BIN/$cc" -shared -std=c++17 -Os -fvisibility=hidden -ffunction-sections -fdata-sections -I. \
    -DPV_EMPTY_REGOLITH=1 -DPV_SKIP_GVA_REMOTES=1 \
    -o ../out/$abi/libpvhook.so hooks.cpp got_hook.cpp remote_strip.cpp ignite_inline_patch.cpp \
    -Wl,--gc-sections -Wl,--exclude-libs,ALL -llog
done
shasum ../out/*/libpvhook.so

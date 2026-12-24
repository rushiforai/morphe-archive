#!/bin/bash
# Builds out/armeabi-v7a/libhuluhook.so and libhulutrack.so with the configuration
# used for the shipped binaries (NDK 28.2.13676358, SDK CMake 3.22.1, Ninja,
# android-21, Release, llvm-strip --strip-unneeded).
set -euo pipefail
cd "$(dirname "$0")"
SDK="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
NDK="${ANDROID_NDK_HOME:-$SDK/ndk/28.2.13676358}"
CM="$SDK/cmake/3.22.1/bin"
HOST=$(ls "$NDK/toolchains/llvm/prebuilt" | head -1)
STRIP="$NDK/toolchains/llvm/prebuilt/$HOST/bin/llvm-strip"
[ -f vendor/tinyxml2/tinyxml2.cpp ] || ./fetch-deps.sh
"$CM/cmake" -S . -B build-arm \
  -DCMAKE_TOOLCHAIN_FILE="$NDK/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=armeabi-v7a -DANDROID_PLATFORM=android-21 -DCMAKE_BUILD_TYPE=Release \
  -G Ninja -DCMAKE_MAKE_PROGRAM="$CM/ninja"
"$CM/cmake" --build build-arm
mkdir -p out/armeabi-v7a
for l in huluhook hulutrack; do
  "$STRIP" --strip-unneeded "build-arm/lib$l.so" -o "out/armeabi-v7a/lib$l.so"
done
shasum out/armeabi-v7a/*.so

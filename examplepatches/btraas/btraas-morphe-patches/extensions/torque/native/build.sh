#!/bin/sh
# Builds the serial port library into the patches resources. Needs the Android NDK:
#   ANDROID_NDK_HOME=~/Library/Android/sdk/ndk/27.0.12077973 ./build.sh
set -eu
cd "$(dirname "$0")"
out=../../../patches/src/main/resources/torque/lib/arm64-v8a
mkdir -p "$out"
# 16 KB alignment is required by devices with 16 KB memory pages.
"$ANDROID_NDK_HOME"/toolchains/llvm/prebuilt/*/bin/aarch64-linux-android24-clang \
    -shared -fPIC -Os -Wall -Wextra -Wno-unused-parameter -s -ffile-prefix-map="$PWD"=. \
    -Wl,-soname,liba.so -Wl,-z,max-page-size=16384 -Wl,--build-id=none \
    -o "$out/liba.so" SerialPort.c -llog

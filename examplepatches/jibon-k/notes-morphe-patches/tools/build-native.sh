#!/bin/bash
# Build extensions/native/notesfonts.c into patches/src/main/resources/notes/native/<abi>/libnotesfonts.so
# (checked in, so Gradle/CI needs no NDK). Needs the Android NDK (ANDROID_NDK or the newest in $SDK/ndk).
cd "$(dirname "$0")/.." || exit 1
SDK=${ANDROID_HOME:-/opt/android-sdk}
NDK=${ANDROID_NDK:-$(ls -d $SDK/ndk/* 2>/dev/null | sort -V | tail -1)}
BIN=$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin
[ -d "$BIN" ] || { echo "NDK not found (set ANDROID_NDK)"; exit 1; }
for t in arm64-v8a:aarch64-linux-android29 armeabi-v7a:armv7a-linux-androideabi29; do
    abi=${t%%:*}; out=patches/src/main/resources/notes/native/$abi
    mkdir -p $out
    $BIN/${t#*:}-clang -shared -fPIC -O2 -Wall -Wl,-z,max-page-size=16384 -s \
        -o $out/libnotesfonts.so extensions/native/notesfonts.c -llog -ldl || exit 1
    echo "$out/libnotesfonts.so"
done

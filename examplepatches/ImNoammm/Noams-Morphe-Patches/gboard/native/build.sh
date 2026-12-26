#!/bin/bash
# build.sh <folder with the sources> [arm64-v8a|x86_64]: builds libnogoogle_jni.so (whisper.cpp + slimt), libnogoogle_llm.so (llama.cpp) and copies the
# NDK's libc++_shared.so, into out/<abi>. x86_64 is for tests on an emulator only. Needs cmake, make and ANDROID_NDK_HOME.
set -euo pipefail
ROOT=$(cd "$(dirname "$0")" && pwd); SRC=$(cd "$1" && pwd); ABI=${2:-arm64-v8a}; B=$ROOT/build/$ABI; OUT=$ROOT/out/$ABI
at() { # at <folder> <repository> <commit>: the versions named in THIRD_PARTY_NOTICES.txt
    [ -d "$SRC/$1/.git" ] || { git init -q "$SRC/$1"; git -C "$SRC/$1" remote add origin "https://github.com/$2"; }
    [ "$(git -C "$SRC/$1" rev-parse -q --verify HEAD || true)" = "$3" ] && return
    git -C "$SRC/$1" fetch -q --depth 1 origin "$3" && git -C "$SRC/$1" checkout -q -f FETCH_HEAD && git -C "$SRC/$1" submodule -q update --init --recursive --depth 1
}
at whisper.cpp ggml-org/whisper.cpp 6e4ab854f67f743900934a703d5603419384c961
at llama.cpp ggml-org/llama.cpp 552f18f912a32ea86edf82e2b76431cb7131538d
at slimt DavidVentura/slimt fdc0f98706b193bf17cb419f2fe08bf1d9913607
[ "$ABI" = none ] && exit # only the sources
LLVM=$(ls -d "$ANDROID_NDK_HOME"/toolchains/llvm/prebuilt/*)
patch=$ROOT/patches/whisper-zero-padded-kv.patch
git -C "$SRC/whisper.cpp" apply --reverse --check "$patch" 2>/dev/null || git -C "$SRC/whisper.cpp" apply "$patch"
configure() { # configure <source> <build folder> [options]
    cmake -S "$1" -B "$2" -DCMAKE_TOOLCHAIN_FILE="$ANDROID_NDK_HOME/build/cmake/android.toolchain.cmake" -DANDROID_ABI="$ABI" -DANDROID_PLATFORM=android-29 \
        -DANDROID_STL=c++_shared -DCMAKE_BUILD_TYPE=Release -DCMAKE_POLICY_VERSION_MINIMUM=3.5 -DCMAKE_FIND_ROOT_PATH_MODE_PACKAGE=BOTH "${@:3}" >/dev/null
}
make_() { cmake --build "$1" --parallel "${JOBS:-4}" "${@:2}"; }
# An emulator's processor has AVX but neither AVX2 nor FMA. For phones the CMakeLists choose ARMv8.2 with dot products and half floats.
X86="-DGGML_AVX2=OFF -DGGML_FMA=OFF -DGGML_BMI2=OFF"
configure "$ROOT" "$B/jni" -DDEPS="$SRC" $X86; make_ "$B/jni" --target nogoogle_jni
# llama.cpp (translation) in its own library, with its own private ggml.
configure "$ROOT/llm" "$B/llm" -DDEPS="$SRC" $X86; make_ "$B/llm" --target nogoogle_llm
mkdir -p "$OUT"; CXX=$LLVM/sysroot/usr/lib/$([ "$ABI" = x86_64 ] && echo x86_64 || echo aarch64)-linux-android/libc++_shared.so
for l in "$CXX" "$B/jni/libnogoogle_jni.so" "$B/llm/libnogoogle_llm.so"; do "$LLVM/bin/llvm-strip" --strip-unneeded -o "$OUT/${l##*/}" "$l"; done
for l in "$OUT"/*.so; do echo "$l $(stat -c %s "$l")"; "$LLVM/bin/llvm-readelf" -d "$l" | grep -E 'NEEDED|RUNPATH|RPATH' || true; done

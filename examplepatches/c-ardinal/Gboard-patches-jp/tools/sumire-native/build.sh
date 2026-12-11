#!/usr/bin/env bash
# Builds the arm64-v8a sumire-glide JNI library into the extension's native payload directory.
# Requires the Android NDK: ANDROID_NDK_HOME, ANDROID_NDK_LATEST_HOME (GitHub runners) or
# ANDROID_NDK_ROOT. Without the library, the extension falls back to the naive decoder.
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
ndk="${ANDROID_NDK_HOME:-${ANDROID_NDK_LATEST_HOME:-${ANDROID_NDK_ROOT:-}}}"
if [[ -z "$ndk" || ! -f "$ndk/build/cmake/android.toolchain.cmake" ]]; then
  echo "Android NDK not found (set ANDROID_NDK_HOME)" >&2
  exit 1
fi

source_dir="$root/extensions/extension/native/sumire-glide"
build_dir="$root/build/sumire-native/arm64-v8a"
output="$root/extensions/extension/native-payload/arm64-v8a/libgboardpatches_sumire_glide.so"

cmake -S "$source_dir" -B "$build_dir" \
  -DCMAKE_TOOLCHAIN_FILE="$ndk/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=arm64-v8a \
  -DANDROID_PLATFORM=android-26 \
  -DANDROID_STL=c++_static \
  -DCMAKE_BUILD_TYPE=Release
cmake --build "$build_dir" --parallel

strip_tool="$(ls "$ndk"/toolchains/llvm/prebuilt/*/bin/llvm-strip | head -n 1)"
mkdir -p "$(dirname "$output")"
"$strip_tool" --strip-unneeded -o "$output" "$build_dir/libgboardpatches_sumire_glide.so"
echo "Built $output ($(wc -c < "$output") bytes)"

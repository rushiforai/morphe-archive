#!/usr/bin/env bash
# Prepares the zenz assets bundled by the Japanese conversion patch:
#   - builds the arm64-v8a JNI library (this repository's scorer + llama.cpp, MIT) with the NDK;
#   - downloads the zenz-v3.2-xsmall GGUF model (CC BY-SA 4.0) and checks its SHA-256.
# Both land in patches/src/main/resources/zenz-assets (gitignored). Without them the patch still
# builds, and Zenz reranking reports that the engine is unavailable at runtime.
# Requires the Android NDK: ANDROID_NDK_HOME, ANDROID_NDK_LATEST_HOME (GitHub runners) or
# ANDROID_NDK_ROOT.
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
ndk="${ANDROID_NDK_HOME:-${ANDROID_NDK_LATEST_HOME:-${ANDROID_NDK_ROOT:-}}}"
if [[ -z "$ndk" || ! -f "$ndk/build/cmake/android.toolchain.cmake" ]]; then
  echo "Android NDK not found (set ANDROID_NDK_HOME)" >&2
  exit 1
fi

llama_tag="v1.1.1"
llama_commit="1579b02545274244eb159d204218d8dfab37baf0"
model_url="https://huggingface.co/Miwa-Keita/zenz-v3.2-xsmall-gguf/resolve/main/ggml-model-Q5_K_M.gguf"
model_sha256="00c64b3d318045a708d0cad5434faccab10f5481a49e6362864551fd0995fa58"

assets="$root/patches/src/main/resources/zenz-assets"
work="$root/build/zenz-native"
llama_dir="$work/llama.cpp"
mkdir -p "$assets/arm64-v8a" "$work"

if [[ ! -d "$llama_dir/.git" ]]; then
  git clone --depth 1 --branch "$llama_tag" https://github.com/ggml-org/llama.cpp "$llama_dir"
fi
actual_commit="$(git -C "$llama_dir" rev-parse HEAD)"
if [[ "$actual_commit" != "$llama_commit" ]]; then
  echo "llama.cpp $llama_tag is $actual_commit, expected $llama_commit" >&2
  exit 1
fi

build_dir="$work/arm64-v8a"
cmake -S "$root/extensions/extension/native/zenz" -B "$build_dir" \
  -DCMAKE_TOOLCHAIN_FILE="$ndk/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=arm64-v8a \
  -DANDROID_PLATFORM=android-26 \
  -DANDROID_STL=c++_static \
  -DCMAKE_BUILD_TYPE=Release \
  -DLLAMA_CPP_DIR="$llama_dir"
cmake --build "$build_dir" --parallel --target gboardpatches_zenz

strip_tool="$(ls "$ndk"/toolchains/llvm/prebuilt/*/bin/llvm-strip | head -n 1)"
library="$assets/arm64-v8a/libgboardpatches_zenz.so"
"$strip_tool" --strip-unneeded -o "$library" "$build_dir/libgboardpatches_zenz.so"
echo "Built $library ($(wc -c < "$library") bytes)"

model="$assets/zenz-v3.2-xsmall-q5_k_m.gguf"
if [[ ! -f "$model" ]] || ! echo "$model_sha256  $model" | sha256sum --check --status; then
  curl --fail --location --retry 4 --output "$model.tmp" "$model_url"
  echo "$model_sha256  $model.tmp" | sha256sum --check
  mv "$model.tmp" "$model"
fi
echo "Model $model ($(wc -c < "$model") bytes)"

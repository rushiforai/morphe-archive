#!/usr/bin/env bash
set -euo pipefail

# Builds libgboard_tinyasr.so (arm64-v8a) from dkaraush/tinyasr + gboard_tinyasr_jni.c
# Usage:
#   TINYASR_DIR=/path/to/tinyasr ANDROID_NDK_HOME=/path/to/ndk ./tools/tinyasr-jni/build-android.sh

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"
TINYASR_DIR="${TINYASR_DIR:-}"
ANDROID_NDK_HOME="${ANDROID_NDK_HOME:-${ANDROID_HOME:-/opt/android-sdk}/ndk/28.2.13676358}"
API_LEVEL="${API_LEVEL:-24}"
OUT_SO="${REPO_ROOT}/patches/src/main/resources/voice/lib/arm64-v8a/libgboard_tinyasr.so"

if [[ -z "${TINYASR_DIR}" || ! -f "${TINYASR_DIR}/Cargo.toml" ]]; then
  echo "Set TINYASR_DIR to a checkout of https://github.com/dkaraush/tinyasr" >&2
  exit 1
fi

HOST_OS="$(uname -s)"
if [[ "${HOST_OS}" == "Darwin" ]]; then
  PREBUILT_HOST="darwin-x86_64"
else
  PREBUILT_HOST="linux-x86_64"
fi
TOOLCHAIN="${ANDROID_NDK_HOME}/toolchains/llvm/prebuilt/${PREBUILT_HOST}/bin"
CC="${TOOLCHAIN}/aarch64-linux-android${API_LEVEL}-clang"
STRIP="${TOOLCHAIN}/llvm-strip"

if [[ ! -x "${CC}" ]]; then
  echo "Android NDK clang not found at ${CC}" >&2
  exit 1
fi

echo "==> Building libtinyasr.a for aarch64-linux-android..."
(
  cd "${TINYASR_DIR}"
  CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER="${CC}" \
  cargo build --release --features c-api --target aarch64-linux-android
)

STATIC_LIB="${TINYASR_DIR}/target/aarch64-linux-android/release/libtinyasr.a"
if [[ ! -f "${STATIC_LIB}" ]]; then
  echo "Expected static library not found: ${STATIC_LIB}" >&2
  exit 1
fi

echo "==> Linking ${OUT_SO}..."
mkdir -p "$(dirname "${OUT_SO}")"
"${CC}" -shared -fPIC -O3 \
  -I"${TINYASR_DIR}/include" \
  "${SCRIPT_DIR}/gboard_tinyasr_jni.c" \
  -Wl,--whole-archive "${STATIC_LIB}" -Wl,--no-whole-archive \
  -Wl,-soname,libgboard_tinyasr.so \
  -Wl,--gc-sections \
  -Wl,-z,max-page-size=16384 \
  -lm -ldl \
  -o "${OUT_SO}"

"${STRIP}" --strip-unneeded "${OUT_SO}"
ls -lh "${OUT_SO}"

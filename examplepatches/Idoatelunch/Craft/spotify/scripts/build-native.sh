#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SPOTIFY_DIR="$(dirname "$SCRIPT_DIR")"
NATIVE_DIR="$SPOTIFY_DIR/native"
OUT_DIR="$SPOTIFY_DIR/patches/src/main/resources/native/arm64-v8a"

if [[ -f "$HOME/.cargo/env" ]]; then
  # shellcheck disable=SC1091
  source "$HOME/.cargo/env"
fi

if [[ ! -d "$NATIVE_DIR/vendor-mornye/crates/extensions" ]]; then
  echo "vendor-mornye missing; running fetch-mornye.sh..."
  bash "$SCRIPT_DIR/fetch-mornye.sh"
fi

ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Library/Android/sdk}}"
ANDROID_NDK_HOME="${ANDROID_NDK_HOME:-$ANDROID_SDK_ROOT/ndk/30.0.16248370}"
if [[ ! -d "$ANDROID_NDK_HOME" ]]; then
  echo "Error: Android NDK not found at $ANDROID_NDK_HOME" >&2
  exit 1
fi

case "$(uname -s)" in
  Darwin)
    NDK_HOST="darwin-x86_64"
    export LIBCLANG_PATH="${LIBCLANG_PATH:-/Library/Developer/CommandLineTools/usr/lib}"
    ;;
  Linux)
    NDK_HOST="linux-x86_64"
    ;;
  *)
    echo "Unsupported host OS: $(uname -s)" >&2
    exit 1
    ;;
esac

NDK_BIN="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/$NDK_HOST/bin"
NDK_SYSROOT="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/$NDK_HOST/sysroot"
CC_ARM64="$NDK_BIN/aarch64-linux-android24-clang"
if [[ ! -x "$CC_ARM64" ]]; then
  echo "Error: Android API 24 clang not found at $CC_ARM64" >&2
  exit 1
fi

rustup target add aarch64-linux-android >/dev/null

export CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER="$CC_ARM64"
export CC_aarch64_linux_android="$CC_ARM64"
export AR_aarch64_linux_android="$NDK_BIN/llvm-ar"
export BINDGEN_EXTRA_CLANG_ARGS_aarch64_linux_android="--sysroot=\"$NDK_SYSROOT\" --target=aarch64-linux-android24"
export CFLAGS_aarch64_linux_android="${CFLAGS_aarch64_linux_android:-} -fvisibility=hidden -ffunction-sections -fdata-sections"

cd "$NATIVE_DIR"
cargo rustc --release -p filmcraft-mornye --lib --target aarch64-linux-android -- \
  -C link-arg=-Wl,-z,max-page-size=16384 \
  -C link-arg=-Wl,--pack-dyn-relocs=android \
  -C link-arg=-Wl,--icf=safe

mkdir -p "$OUT_DIR"
cp "$NATIVE_DIR/target/aarch64-linux-android/release/libfilmcraft_mornye.so" "$OUT_DIR/libfilmcraft_mornye.so"
"$NDK_BIN/llvm-strip" --strip-unneeded "$OUT_DIR/libfilmcraft_mornye.so"
ls -lh "$OUT_DIR/libfilmcraft_mornye.so"

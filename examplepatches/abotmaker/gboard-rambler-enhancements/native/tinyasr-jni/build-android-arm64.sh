#!/usr/bin/env bash
set -euo pipefail

# Builds libtinyasr_jni.so for arm64-v8a with 16 KB ELF LOAD segment alignment
# (required on Android 15+ 16 KB page-size devices).
#
# Usage:
#   TINYASR_SRC=/path/to/tinyasr ./native/tinyasr-jni/build-android-arm64.sh [output.so]

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"
OUT_SO="${1:-$REPO_ROOT/patches/src/main/resources/native/arm64-v8a/libtinyasr_jni.so}"
TINYASR_SRC="${TINYASR_SRC:-}"

if [[ -z "$TINYASR_SRC" || ! -f "$TINYASR_SRC/Cargo.toml" ]]; then
  echo "ERROR: Set TINYASR_SRC to a checkout of https://github.com/dkaraush/tinyasr" >&2
  exit 1
fi

NDK="${ANDROID_NDK_HOME:-}"
if [[ -z "$NDK" ]]; then
  NDK="$(find "$HOME/Library/Android/sdk/ndk" -maxdepth 1 -mindepth 1 -type d 2>/dev/null | sort -V | tail -n 1 || true)"
fi
if [[ -z "$NDK" || ! -d "$NDK" ]]; then
  echo "ERROR: Android NDK not found. Set ANDROID_NDK_HOME." >&2
  exit 1
fi

HOST_TAG=""
for candidate in darwin-arm64 darwin-x86_64 linux-x86_64; do
  if [[ -d "$NDK/toolchains/llvm/prebuilt/$candidate/bin" ]]; then
    HOST_TAG="$candidate"
    break
  fi
done
if [[ -z "$HOST_TAG" ]]; then
  echo "ERROR: Could not locate NDK LLVM prebuilt toolchain in $NDK" >&2
  exit 1
fi

TOOLCHAIN="$NDK/toolchains/llvm/prebuilt/$HOST_TAG/bin"
CC="$TOOLCHAIN/aarch64-linux-android26-clang"
AR="$TOOLCHAIN/llvm-ar"
STRIP="$TOOLCHAIN/llvm-strip"
READELF="$TOOLCHAIN/llvm-readelf"

# A panic can't leave a Rust "C" function, not even to be caught. "C-unwind" is the same otherwise.
# Always the same folder, as its path has a part in the bytes of the library.
WORK="$REPO_ROOT/build/tinyasr"
rm -rf "$REPO_ROOT/build/tinyasr"
mkdir -p "$WORK/tinyasr"
cp -R "$TINYASR_SRC/src" "$TINYASR_SRC/Cargo.toml" "$WORK/tinyasr/"
cp -R "$SCRIPT_DIR/guard" "$WORK/guard"
for file in ffi.rs lid/ffi.rs; do
  sed -i.bak -E 's/^(pub (unsafe )?extern )"C"( fn (tinyasr|tinylid)_)/\1"C-unwind"\3/' \
    "$WORK/tinyasr/src/$file"
  if grep -qE '^pub (unsafe )?extern "C" fn' "$WORK/tinyasr/src/$file" \
      || ! grep -qE '^pub unsafe extern "C-unwind" fn' "$WORK/tinyasr/src/$file"; then
    echo "ERROR: $file of TinyASR changed, so its panics would not be caught." >&2
    exit 1
  fi
done

echo "=== Building libtinyasr_guard.a (aarch64-linux-android) ==="
(
  cd "$WORK/guard"
  # Keeps the builder's home folder out of the panic messages in the published library.
  RUSTFLAGS="${RUSTFLAGS:-} --remap-path-prefix=$HOME=/build --remap-path-prefix=$WORK=/build" \
  CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER="$CC" \
  CARGO_TARGET_AARCH64_LINUX_ANDROID_AR="$AR" \
  cargo build --release --target aarch64-linux-android
)

LIB_A="$WORK/guard/target/aarch64-linux-android/release/libtinyasr_guard.a"
mkdir -p "$(dirname "$OUT_SO")"

echo "=== Linking 16KB-aligned libtinyasr_jni.so ==="
"$CC" -shared -O3 -fPIC -fvisibility=hidden \
  -I"$TINYASR_SRC/include" -I"$SCRIPT_DIR/guard" \
  "$SCRIPT_DIR/tinyasr_jni.c" \
  -Wl,--gc-sections \
  -Wl,-z,max-page-size=16384 \
  -Wl,-z,common-page-size=16384 \
  -Wl,--exclude-libs,ALL \
  "$LIB_A" \
  -lm -ldl \
  -o "$OUT_SO"

"$STRIP" --strip-unneeded "$OUT_SO"

echo "=== Verifying ELF alignment and dependencies ==="
ls -lh "$OUT_SO"
"$READELF" -l "$OUT_SO" | grep -E "LOAD|Type"
"$READELF" -d "$OUT_SO" | grep NEEDED
"$READELF" -Ws "$OUT_SO" | grep Java_dev_abotmaker_ramblerenhancements_RamblerTinyAsrNative
if grep -aqF "$HOME" "$OUT_SO"; then
  echo "ERROR: $OUT_SO contains a path from your home folder." >&2
  exit 1
fi

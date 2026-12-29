#!/bin/zsh
# Builds both native libraries into the patches' resources. Needs the Rust target aarch64-linux-android and Android NDK 29.
set -e; cd "${0:h}"
OUTPUT=$PWD/../patches/src/main/resources/native; mkdir -p $OUTPUT
TOOLCHAIN=(~/.rustup/toolchains/*/lib/rustlib/aarch64-linux-android([1])); NDK=(~/Library/Android/sdk/ndk/29*/toolchains/llvm/prebuilt/*/bin)
export PATH=${TOOLCHAIN%/lib/rustlib/*}/bin:$PATH CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER=$NDK[1]/aarch64-linux-android33-clang
export RUSTFLAGS="--remap-path-prefix=$HOME=~"
for crate library in gpu-steps gpusteps series-frames seriesframes; do
  (cd $crate; cargo build --release --target aarch64-linux-android; cp target/aarch64-linux-android/release/lib$library.so $OUTPUT/)
done

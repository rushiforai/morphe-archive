#!/bin/bash
# Builds Automix v2's two native libraries (arm64-v8a) into bundle/patches/src/main/resources/natives:
# libautomix_analysis.so and libautomix_loopmix.so, from the source in native/.
#   scripts/build-natives.sh <docker image with NDK 27.0.12077973 in /opt/android-sdk>
set -e
IMAGE=${1:?image}
ROOT=$(cd "$(dirname "$0")/.." && (pwd -W 2>/dev/null || pwd))
W="$ROOT/work/scratch/natives"; rm -rf "$W"; mkdir -p "$W/out"
cp -r "$ROOT/native" "$W/"
cat > "$W/build.sh" <<'S'
set -e
cd /n; N=native; J=native
T=/opt/android-sdk/ndk/27.0.12077973/toolchains/llvm/prebuilt/linux-x86_64/bin
F="--target=aarch64-linux-android26 -std=gnu++17 -g -DANDROID -fdata-sections -ffunction-sections -funwind-tables -fstack-protector-strong -no-canonical-prefixes -D_FORTIFY_SOURCE=2 -DNDEBUG -O3 -fvisibility=hidden -fPIC -shared -static-libstdc++ -Wl,--no-undefined -Wl,-z,max-page-size=16384"
A=$N/analyzer
$T/clang++ $F -Wl,-soname,libautomix_analysis.so -o out/libautomix_analysis.so $A/audio_analysis.cpp $A/tempo_analysis.cpp $A/resampler.cpp \
  $A/mel_spectrogram.cpp $A/vocal_spectrogram.cpp $J/jni/analysis_jni.cpp $J/jni/mel_jni.cpp $J/jni/vocal_jni.cpp -I$N -llog
$T/clang++ $F -ffast-math -Wno-unused-parameter -Wl,--gc-sections -Wl,-soname,libautomix_loopmix.so -o out/libautomix_loopmix.so \
  $N/loopmix/loop_mix_renderer.cpp $J/jni/loopmix_jni.cpp -I$N -I$N/third_party
$T/llvm-strip --strip-unneeded out/*.so
S
MSYS_NO_PATHCONV=1 docker run --rm -v "$W:/n" --entrypoint bash "$IMAGE" /n/build.sh
cp "$W/out/"*.so "$ROOT/bundle/patches/src/main/resources/natives/lib/arm64-v8a/"
rm -rf "$W"

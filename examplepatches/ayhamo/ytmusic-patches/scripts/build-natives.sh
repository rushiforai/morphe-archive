#!/bin/bash
# Builds Automix v2's two native libraries (arm64-v8a) into bundle/patches/src/main/resources/natives:
# libautomix_analysis.so and libautomix_loopmix.so, from the source in native/.
# Google's NDK r30 is downloaded (739 MB, sha1 checked) into the container.
#   scripts/build-natives.sh [docker image with wget and unzip]
set -e
IMAGE=${1:-ytm-patches-tools}
ROOT=$(cd "$(dirname "$0")/.." && (pwd -W 2>/dev/null || pwd))
W="$ROOT/work/scratch/natives"; rm -rf "$W"; mkdir -p "$W/out"
cp -r "$ROOT/native" "$W/"
cat > "$W/build.sh" <<'S'
set -e
wget -q https://dl.google.com/android/repository/android-ndk-r30-linux.zip -O /tmp/ndk.zip
echo "5107f898313790e449e87eee2183d9a20602dee9  /tmp/ndk.zip" | sha1sum -c -
unzip -q /tmp/ndk.zip -d /tmp
cd /n; N=native; J=native
T=/tmp/android-ndk-r30/toolchains/llvm/prebuilt/linux-x86_64/bin
F="--target=aarch64-linux-android26 -std=gnu++17 -g -DANDROID -fdata-sections -ffunction-sections -funwind-tables -fstack-protector-strong -no-canonical-prefixes -D_FORTIFY_SOURCE=2 -DNDEBUG -O3 -fvisibility=hidden -fPIC -shared -static-libstdc++ -Wl,--no-undefined -Wl,-z,max-page-size=16384 -Wl,--gc-sections -Wl,--exclude-libs,ALL"
A=$N/analyzer
$T/clang++ $F -Wl,-soname,libautomix_analysis.so -o out/libautomix_analysis.so $A/audio_analysis.cpp $A/tempo_analysis.cpp $A/resampler.cpp \
  $A/mel_spectrogram.cpp $J/jni/analysis_jni.cpp $J/jni/mel_jni.cpp -I$N -llog
$T/clang++ $F -ffast-math -Wno-unused-parameter -Wl,-soname,libautomix_loopmix.so -o out/libautomix_loopmix.so \
  $N/loopmix/loop_mix_renderer.cpp $J/jni/loopmix_jni.cpp -I$N -I$N/third_party
$T/llvm-strip --strip-unneeded out/*.so
# the app finds each native method by its exported name: one missing would only show on the phone
check() {
  n=$($T/llvm-readelf --dyn-syms "$1" | grep -c ' Java_' || true)
  [ "$n" = "$2" ] || { echo "$1 exports $n Java_ functions, not $2" >&2; exit 1; }
}
check out/libautomix_analysis.so 6
check out/libautomix_loopmix.so 7
S
MSYS_NO_PATHCONV=1 docker run --rm -v "$W:/n" --entrypoint bash "$IMAGE" /n/build.sh
cp "$W/out/"*.so "$ROOT/bundle/patches/src/main/resources/natives/lib/arm64-v8a/"
rm -rf "$W"

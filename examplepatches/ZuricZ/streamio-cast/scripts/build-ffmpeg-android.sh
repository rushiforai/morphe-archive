#!/usr/bin/env bash
# Builds the ffmpeg and ffprobe that the patch puts into Stremio (arm64-v8a, Android 10+), for
# Stremio's own streaming server: its HLS converter (/hlsv2/) looks for them through FFMPEG_BIN and
# FFPROBE_BIN, and the phone build of Stremio ships without them. The Chromecast then gets the video
# as it is and the audio converted to stereo AAC.
#
# LGPL build (no GPL parts, no nonfree), version 3 because of mbedTLS (Apache 2.0), for HTTPS
# (debrid) links. ffmpeg's libraries are linked in; the binaries need only Android's system
# libraries (libc, libm, libdl, libz, libandroid, libmediandk).
#
# Usage: scripts/build-ffmpeg-android.sh <work dir> <output dir>
# Needs: the Android NDK (ANDROID_NDK_HOME, or ndk/<version> under ANDROID_HOME), git, make, cmake.
#
# HOST_TEST=1 builds the same components for this Linux machine instead (no MediaCodec, no HTTPS),
# to run Stremio's server.js with it and check its HLS converter (see docs/DEVELOPMENT.md).
set -euo pipefail

FFMPEG_VERSION=n7.1
MBEDTLS_VERSION=v3.6.2
API=29
WORK=$(realpath -m "${1:?work dir}")
OUT=$(realpath -m "${2:?output dir}")
PREFIX=$WORK/prefix
mkdir -p "$WORK" "$OUT"

list() { local IFS=,; echo "$*"; }
DEMUXERS=$(list matroska mov mpegts hls avi flv ogg aac ac3 eac3 dts truehd mp3 flac wav asf ass srt webvtt \
  image2 mpegps)
MUXERS=$(list mp4 mov mpegts matroska null ass webvtt srt image2 adts hls segment)
DECODERS=$(list aac aac_latm ac3 eac3 dca truehd mlp mp1 mp2 mp3 opus vorbis flac alac \
  pcm_s16le pcm_s16be pcm_s24le pcm_s32le pcm_f32le pcm_bluray pcm_dvd \
  h264 hevc vp9 av1 mpeg4 mpeg2video mjpeg png \
  ass ssa subrip srt webvtt mov_text dvdsub pgssub)
ENCODERS=$(list aac ass ssa subrip srt webvtt mov_text mjpeg)
PARSERS=$(list aac aac_latm ac3 dca mlp mpegaudio opus vorbis flac h264 hevc vp9 av1 mpeg4video mpegvideo mjpeg)
BSFS=$(list aac_adtstoasc h264_mp4toannexb hevc_mp4toannexb extract_extradata vp9_superframe \
  dump_extradata null h264_metadata hevc_metadata remove_extradata)
FILTERS=$(list aresample aformat anull apad atrim asetpts aselect pan volume \
  null format scale setpts trim fps select)
PROTOCOLS=$(list file http tcp pipe crypto data hls)

COMMON=(
  --enable-static --disable-shared --enable-pic --enable-version3
  --disable-everything --disable-doc --disable-debug --disable-avdevice --disable-ffplay
  --disable-autodetect --enable-zlib
  --enable-avfilter --enable-swresample --enable-swscale
)

if [ ! -d "$WORK/ffmpeg" ]; then
  git clone -q --depth 1 -b "$FFMPEG_VERSION" https://github.com/FFmpeg/FFmpeg.git "$WORK/ffmpeg"
fi

if [ "${HOST_TEST:-}" = 1 ]; then
  SRC=$WORK/ffmpeg-host
  rm -rf "$SRC" && cp -r "$WORK/ffmpeg" "$SRC" && cd "$SRC"
  make -s distclean > /dev/null 2>&1 || true
  ./configure "${COMMON[@]}" \
    --enable-demuxer="$DEMUXERS" --enable-muxer="$MUXERS" \
    --enable-decoder="$DECODERS" --enable-encoder="$ENCODERS" \
    --enable-parser="$PARSERS" --enable-bsf="$BSFS" \
    --enable-filter="$FILTERS" --enable-protocol="$PROTOCOLS" > "$WORK/ffmpeg-host-configure.log"
  make -j"$(nproc)" > "$WORK/ffmpeg-host-make.log" 2>&1
  cp ffmpeg ffprobe "$OUT/"
  echo "Built (host) $(ls -la "$OUT")"
  exit 0
fi

NDK=${ANDROID_NDK_HOME:-}
if [ -z "$NDK" ]; then
  NDK=$(ls -d "${ANDROID_HOME:?set ANDROID_HOME or ANDROID_NDK_HOME}"/ndk/* | sort -V | tail -1)
fi
TOOLCHAIN=$NDK/toolchains/llvm/prebuilt/linux-x86_64

# mbedTLS, static, for the https protocol.
if [ ! -d "$WORK/mbedtls" ]; then
  git clone -q --depth 1 -b "$MBEDTLS_VERSION" https://github.com/Mbed-TLS/mbedtls.git "$WORK/mbedtls"
fi
git -C "$WORK/mbedtls" submodule update -q --init --depth 1
if [ ! -f "$PREFIX/lib/libmbedtls.a" ]; then
  cmake -S "$WORK/mbedtls" -B "$WORK/mbedtls-build" \
    -DCMAKE_TOOLCHAIN_FILE="$NDK/build/cmake/android.toolchain.cmake" \
    -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=android-$API \
    -DCMAKE_BUILD_TYPE=Release -DCMAKE_INSTALL_PREFIX="$PREFIX" \
    -DENABLE_TESTING=OFF -DENABLE_PROGRAMS=OFF -DUSE_SHARED_MBEDTLS_LIBRARY=OFF \
    -DUSE_STATIC_MBEDTLS_LIBRARY=ON -DMBEDTLS_FATAL_WARNINGS=OFF > "$WORK/mbedtls.log"
  cmake --build "$WORK/mbedtls-build" -j"$(nproc)" --target install >> "$WORK/mbedtls.log"
fi

cd "$WORK/ffmpeg"
# MediaCodec (the phone's hardware codecs), for converting x265 video later.
MEDIACODEC_DECODERS=$(list h264_mediacodec hevc_mediacodec vp9_mediacodec av1_mediacodec mpeg2_mediacodec \
  mpeg4_mediacodec)
./configure "${COMMON[@]}" \
  --prefix="$WORK/ffmpeg-out" \
  --target-os=android --arch=aarch64 --cpu=armv8-a --enable-cross-compile \
  --cc="$TOOLCHAIN/bin/aarch64-linux-android$API-clang" \
  --cxx="$TOOLCHAIN/bin/aarch64-linux-android$API-clang++" \
  --ar="$TOOLCHAIN/bin/llvm-ar" --nm="$TOOLCHAIN/bin/llvm-nm" --ranlib="$TOOLCHAIN/bin/llvm-ranlib" \
  --strip="$TOOLCHAIN/bin/llvm-strip" --sysroot="$TOOLCHAIN/sysroot" \
  --extra-cflags="-O2 -fPIE -I$PREFIX/include" --extra-ldflags="-pie -L$PREFIX/lib" \
  --pkg-config=false \
  --enable-jni --enable-mediacodec --enable-mbedtls \
  --enable-demuxer="$DEMUXERS" --enable-muxer="$MUXERS" \
  --enable-decoder="$DECODERS,$MEDIACODEC_DECODERS" \
  --enable-encoder="$ENCODERS,h264_mediacodec,hevc_mediacodec" \
  --enable-parser="$PARSERS" --enable-bsf="$BSFS" \
  --enable-filter="$FILTERS" --enable-protocol="$PROTOCOLS,https,tls" \
  > "$WORK/ffmpeg-configure.log"
make -j"$(nproc)" > "$WORK/ffmpeg-make.log" 2>&1
# Named lib*.so so that the installer extracts them to the app's native library folder, the only
# place an app may run programs from (Android 10+).
"$TOOLCHAIN/bin/llvm-strip" -o "$OUT/libstreamiocast_ffmpeg.so" ffmpeg
"$TOOLCHAIN/bin/llvm-strip" -o "$OUT/libstreamiocast_ffprobe.so" ffprobe
echo "Built $(ls -la "$OUT")"

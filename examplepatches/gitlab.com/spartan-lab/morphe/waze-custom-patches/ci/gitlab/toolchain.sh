# Source this from a CI job: installs the pinned JDK 21 and the Android SDK 36
# pieces ci/build.py needs into .cache/toolchain (kept between jobs by the CI
# cache), then exports JAVA_HOME, ANDROID_HOME and PATH. GitHub's ubuntu-latest
# image had these preinstalled; the job image here is plain python:3.11.
#
# Every download is pinned by checksum. Changing a pin changes this file, which
# changes the cache key, so the next job starts from a clean toolchain.

TOOLCHAIN="${CI_PROJECT_DIR:-$PWD}/.cache/toolchain"

JDK_URL="https://github.com/adoptium/temurin21-binaries/releases/download/jdk-21.0.13.1%2B2/OpenJDK21U-jdk_x64_linux_hotspot_21.0.13.1_2.tar.gz"
JDK_SHA256="bb8a93f9ae6e7a693b2b721e85dbeff26ae1a77447985a8d7afcdd9c7cf6222e"
# From https://dl.google.com/android/repository/repository2-3.xml (sha1 is what Google publishes).
BUILD_TOOLS_URL="https://dl.google.com/android/repository/build-tools_r36_linux.zip"
BUILD_TOOLS_SHA1="b0b6376977657e8ad9b969bacf4093601da2c6fb"
PLATFORM_URL="https://dl.google.com/android/repository/platform-36_r02.zip"
PLATFORM_SHA1="2c1a80dd4d9f7d0e6dd336ec603d9b5c55a6f576"

_fetch() { # url algorithm checksum output
  curl -fsSL --retry 3 --retry-all-errors -o "$4" "$1"
  echo "$3  $4" | "$2sum" -c --quiet -
}

_unzip_single_dir() { # zip destination: the archive holds one top-level folder
  local tmp
  tmp=$(mktemp -d)
  unzip -q "$1" -d "$tmp"
  rm -rf "$2"
  mkdir -p "$(dirname "$2")"
  mv "$tmp"/* "$2"
  rm -rf "$tmp"
}

_install_toolchain() {
  set -e
  mkdir -p "$TOOLCHAIN/downloads"
  if [ ! -x "$TOOLCHAIN/jdk/bin/javac" ]; then
    echo "Installing Temurin JDK 21"
    _fetch "$JDK_URL" sha256 "$JDK_SHA256" "$TOOLCHAIN/downloads/jdk.tar.gz"
    rm -rf "$TOOLCHAIN/jdk" && mkdir -p "$TOOLCHAIN/jdk"
    tar -xzf "$TOOLCHAIN/downloads/jdk.tar.gz" -C "$TOOLCHAIN/jdk" --strip-components=1
  fi
  if [ ! -x "$TOOLCHAIN/android-sdk/build-tools/36.0.0/aapt2" ]; then
    echo "Installing Android build-tools 36.0.0"
    _fetch "$BUILD_TOOLS_URL" sha1 "$BUILD_TOOLS_SHA1" "$TOOLCHAIN/downloads/build-tools.zip"
    _unzip_single_dir "$TOOLCHAIN/downloads/build-tools.zip" "$TOOLCHAIN/android-sdk/build-tools/36.0.0"
  fi
  if [ ! -f "$TOOLCHAIN/android-sdk/platforms/android-36/android.jar" ]; then
    echo "Installing Android platform 36"
    _fetch "$PLATFORM_URL" sha1 "$PLATFORM_SHA1" "$TOOLCHAIN/downloads/platform.zip"
    _unzip_single_dir "$TOOLCHAIN/downloads/platform.zip" "$TOOLCHAIN/android-sdk/platforms/android-36"
  fi
  rm -rf "$TOOLCHAIN/downloads"
}

_install_toolchain
export JAVA_HOME="$TOOLCHAIN/jdk"
export ANDROID_HOME="$TOOLCHAIN/android-sdk"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/build-tools/36.0.0:$PATH"
java -version 2>&1 | head -1
"$ANDROID_HOME/build-tools/36.0.0/aapt2" version

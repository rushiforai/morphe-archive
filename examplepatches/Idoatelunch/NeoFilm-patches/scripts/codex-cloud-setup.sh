#!/usr/bin/env bash
# Setup script for ChatGPT Codex Cloud (Linux container).
# Run this during the Codex Environment "Setup script" phase (when internet is enabled)
# so all subsequent offline agent tasks can compile with:
#   ./gradlew buildAndroid checkAndroidApi --offline --no-daemon
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$REPO_ROOT"

echo "=== [1/4] Checking Java 21 ==="
if ! command -v java >/dev/null 2>&1 || ! java -version 2>&1 | grep -q 'version "21'; then
  for candidate in /usr/lib/jvm/java-21-openjdk* /usr/lib/jvm/temurin-21* /opt/java/openjdk; do
    if [ -x "$candidate/bin/java" ]; then
      export JAVA_HOME="$candidate"
      export PATH="$JAVA_HOME/bin:$PATH"
      break
    fi
  done
fi
if ! command -v java >/dev/null 2>&1 || ! java -version 2>&1 | grep -q 'version "21'; then
  if command -v apt-get >/dev/null 2>&1; then
    sudo apt-get update -qq && sudo apt-get install -y -qq openjdk-21-jdk unzip curl git
    export JAVA_HOME="$(dirname "$(dirname "$(readlink -f "$(which javac)")")")"
    export PATH="$JAVA_HOME/bin:$PATH"
  else
    echo "ERROR: JDK 21 is required. Please install JDK 21 in the container image." >&2
    exit 1
  fi
fi
java -version

echo "=== [2/4] Ensuring Android SDK (API 36) ==="
SDK_DIR="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/android-sdk}}"
mkdir -p "$SDK_DIR"
export ANDROID_HOME="$SDK_DIR"
export ANDROID_SDK_ROOT="$SDK_DIR"

if [ ! -d "$SDK_DIR/platforms/android-36" ] || [ ! -d "$SDK_DIR/build-tools" ]; then
  if [ ! -x "$SDK_DIR/cmdline-tools/latest/bin/sdkmanager" ]; then
    echo "Downloading Android command-line tools..."
    CMDLINE_ZIP="/tmp/android-cmdline-tools.zip"
    curl -fsSL "https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip" -o "$CMDLINE_ZIP"
    mkdir -p "$SDK_DIR/cmdline-tools"
    rm -rf "$SDK_DIR/cmdline-tools/latest" /tmp/cmdline-tools-extract
    unzip -q "$CMDLINE_ZIP" -d /tmp/cmdline-tools-extract
    mv /tmp/cmdline-tools-extract/cmdline-tools "$SDK_DIR/cmdline-tools/latest"
    rm -rf "$CMDLINE_ZIP" /tmp/cmdline-tools-extract
  fi
  yes | "$SDK_DIR/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$SDK_DIR" --licenses >/dev/null 2>&1 || true
  "$SDK_DIR/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$SDK_DIR" \
    "platforms;android-36" \
    "build-tools;36.0.0" \
    "platform-tools"
fi

printf 'sdk.dir=%s\n' "$SDK_DIR" > "$REPO_ROOT/local.properties"
echo "Wrote local.properties -> sdk.dir=$SDK_DIR"

echo "=== [3/4] Ensuring Morphe Gradle dependencies ==="
M2_MORPHE="$HOME/.m2/repository/app/morphe"
if [ -n "${GITHUB_TOKEN:-}" ] && [ -n "${GITHUB_ACTOR:-}" ]; then
  echo "GITHUB_ACTOR and GITHUB_TOKEN detected; Gradle will resolve Morphe packages from GitHub Packages."
elif [ ! -d "$M2_MORPHE/morphe-patcher/2.5.0" ] || [ ! -d "$M2_MORPHE/morphe-patches-gradle-plugin/2.1.2" ]; then
  echo "No GITHUB_TOKEN set — bootstrapping Morphe open-source artifacts into mavenLocal (~/.m2/repository)..."
  BOOTSTRAP_DIR="/tmp/morphe-bootstrap"
  rm -rf "$BOOTSTRAP_DIR"
  mkdir -p "$BOOTSTRAP_DIR"

  git clone --depth 1 --branch v2.5.0 https://github.com/MorpheApp/morphe-patcher.git "$BOOTSTRAP_DIR/morphe-patcher"
  (cd "$BOOTSTRAP_DIR/morphe-patcher" && ./gradlew publishToMavenLocal -x test --no-daemon)

  git clone --depth 1 --branch v2.1.2 https://github.com/MorpheApp/morphe-patches-gradle-plugin.git "$BOOTSTRAP_DIR/morphe-patches-gradle-plugin"
  (cd "$BOOTSTRAP_DIR/morphe-patches-gradle-plugin" && ./gradlew publishToMavenLocal -x test --no-daemon)

  rm -rf "$BOOTSTRAP_DIR"
else
  echo "Morphe artifacts already present in $M2_MORPHE."
fi

echo "=== [4/4] Pre-warming Gradle build & Android API 26 cache ==="
chmod +x "$REPO_ROOT/gradlew"
./gradlew buildAndroid checkAndroidApi --no-daemon

echo "=== Codex Cloud setup complete! ==="
echo "Offline builds can now run via: ./gradlew buildAndroid checkAndroidApi --offline --no-daemon"

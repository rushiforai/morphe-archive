#!/usr/bin/env bash
# Sets up a local build environment without GitHub Packages access:
# builds morphe-patcher into ~/.m2, clones the Morphe Gradle plugin source and
# installs the Android SDK pieces the extension needs.
#
# Usage: tools/setup_build_env.sh [workdir]   (default: ~/morphe-build)
# Afterwards:
#   export ANDROID_HOME=<workdir>/android-sdk
#   ./gradlew -PmorphePluginSource=<workdir>/morphe-patches-gradle-plugin :patches:buildAndroid
set -euo pipefail

PATCHER_TAG="${PATCHER_TAG:-v2.7.0}"
PLUGIN_TAG="${PLUGIN_TAG:-v2.1.2}"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
WORK="${1:-$HOME/morphe-build}"
mkdir -p "$WORK"
cd "$WORK"

step() { echo; echo "==> $*"; }

# Maven Central (repo.maven.apache.org) often answers 429 to sandboxes: use Google's mirror.
step "Maven Central mirror for Gradle and Maven"
mkdir -p "$HOME/.gradle/init.d"
cp "$SCRIPT_DIR/maven-mirror.init.gradle.kts" "$HOME/.gradle/init.d/"
if [ ! -f "$HOME/.m2/settings.xml" ]; then
  mkdir -p "$HOME/.m2"
  cat > "$HOME/.m2/settings.xml" <<'EOF'
<settings>
  <mirrors>
    <mirror>
      <id>google-maven-central</id>
      <mirrorOf>central</mirrorOf>
      <url>https://maven-central.storage-download.googleapis.com/maven2/</url>
    </mirror>
  </mirrors>
</settings>
EOF
fi

step "morphe-patcher $PATCHER_TAG"
if [ ! -d morphe-patcher ]; then
  git clone --progress --depth 1 --branch "$PATCHER_TAG" https://github.com/MorpheApp/morphe-patcher.git
fi
(
  cd morphe-patcher
  ./gradlew --console=plain jar generatePomFileForMorphe-patcher-publicationPublication
  jar=$(ls build/libs/morphe-patcher-*.jar | grep -v -e sources -e javadoc | head -1)
  echo "installing $jar into ~/.m2"
  mvn -q install:install-file -Dfile="$jar" \
    -DpomFile=build/publications/morphe-patcher-publication/pom-default.xml
)

step "morphe-patches-gradle-plugin $PLUGIN_TAG"
if [ ! -d morphe-patches-gradle-plugin ]; then
  git clone --progress --depth 1 --branch "$PLUGIN_TAG" https://github.com/MorpheApp/morphe-patches-gradle-plugin.git
fi

step "Android SDK"
SDK="$WORK/android-sdk"
if [ ! -x "$SDK/cmdline-tools/latest/bin/sdkmanager" ]; then
  mkdir -p "$SDK/cmdline-tools"
  curl -# -L -o cmdline-tools.zip \
    https://dl.google.com/android/repository/commandlinetools-linux-13114758_latest.zip
  unzip -q -o cmdline-tools.zip -d "$SDK/cmdline-tools"
  rm -rf "$SDK/cmdline-tools/latest"
  mv "$SDK/cmdline-tools/cmdline-tools" "$SDK/cmdline-tools/latest"
fi
yes | "$SDK/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$SDK" --licenses >/dev/null || true
"$SDK/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$SDK" \
  "platforms;android-36" "build-tools;36.0.0" platform-tools

step "done"
echo "export ANDROID_HOME=$SDK"
echo "./gradlew -PmorphePluginSource=$WORK/morphe-patches-gradle-plugin :patches:buildAndroid"

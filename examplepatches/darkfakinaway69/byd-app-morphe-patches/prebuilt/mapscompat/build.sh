#!/bin/sh
# Builds the Android 10 compatibility extension (stand-in classes and shims) into the patches' resources.
# Not built by Gradle: the stand-ins have android.* names, which the Android Gradle plugin refuses to compile.
# Needs ANDROID_HOME (or ANDROID_SDK_ROOT) with platforms/android-37.0 (or newer) and build-tools: the newest of each
# is used, unless ANDROID_JAR and D8 name the exact ones (as CI does, pinned in .github/workflows/build.yml, and the release script).
set -e
here=$(cd "$(dirname "$0")" && pwd)
sdk=${ANDROID_HOME:-$ANDROID_SDK_ROOT}
jar=${ANDROID_JAR:-$(ls -d "$sdk"/platforms/android-*/android.jar | sort -V | tail -1)}
if [ -n "$D8" ]; then
  d8=$D8
else
  tools=$(ls -d "$sdk"/build-tools/* | sort -V | tail -1)
  d8="$tools/d8"; [ -f "$d8" ] || d8="$tools/d8.bat"
fi
echo "mapscompat: $jar, $d8"
tmp=$(mktemp -d)
(cd "$here/src" && javac -nowarn -source 8 -target 8 -encoding UTF-8 -cp "$jar" -d "$tmp/classes" $(find . -name '*.java'))
"$d8" --release --min-api 29 --lib "$jar" --output "$tmp" $(find "$tmp/classes" -name '*.class')
out="$here/../../patches/src/main/resources/extensions"
mkdir -p "$out"
cp "$tmp/classes.dex" "$out/mapscompat.mpe"
rm -rf "$tmp"
echo "Built $out/mapscompat.mpe"

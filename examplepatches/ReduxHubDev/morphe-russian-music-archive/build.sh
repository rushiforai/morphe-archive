#!/usr/bin/env bash
# Нужны: MORPHE_JAR (morphe-desktop-*-all.jar с GitHub), Android SDK, Android Studio (JDK и kotlinc).
set -euo pipefail; cd "$(dirname "$0")"
VERSION=$(sed -n 's/.*String VERSION = "\(.*\)";.*/\1/p' extension/src/xyz/russianmusicarchive/spotify/Update.java)
STUDIO="${STUDIO:-C:/Program Files/Android/Android Studio}"; SDK="${ANDROID_HOME:-$(cygpath -m "$LOCALAPPDATA")/Android/Sdk}"
J="$STUDIO/jbr/bin"; K="$STUDIO/plugins/Kotlin/kotlinc/lib"; AJ="$SDK/platforms/android-36/android.jar"; D8="$SDK/build-tools/37.0.0/lib/d8.jar"
rm -rf build; mkdir -p build/ext build/jar/META-INF
"$J/javac" -encoding UTF-8 -nowarn --release 17 -cp "$AJ" -d build/ext $(find extension/src -name '*.java')
"$J/java" -cp "$D8" com.android.tools.r8.D8 --release --min-api 24 --lib "$AJ" --output build/ext $(find build/ext -name '*.class')
cp build/ext/classes.dex build/jar/rma.mpe
"$J/java" -cp "$K/*" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -Xskip-metadata-version-check -jvm-target 11 -cp "$MORPHE_JAR" -d build/jar patch/src
"$J/java" -cp "$D8" com.android.tools.r8.D8 --release --min-api 26 --lib "$AJ" --classpath "$MORPHE_JAR" --output build $(find build/jar -name '*.class')
mv build/classes.dex build/jar/
cat > build/MANIFEST.MF <<M
Name: Russian Music Archive
Description: Songs from russianmusicarchive.xyz in Spotify
Version: $VERSION
Timestamp: $(date +%s)000
Source: https://github.com/ReduxHubDev/morphe-russian-music-archive
Author: ReduxHubDev
Website: https://russianmusicarchive.xyz
License: GPLv3
Patcher-Version: 1.14.1
M
"$J/jar" --create --file "build/patches-$VERSION.mpp" --manifest build/MANIFEST.MF -C build/jar .
ls -l "build/patches-$VERSION.mpp"

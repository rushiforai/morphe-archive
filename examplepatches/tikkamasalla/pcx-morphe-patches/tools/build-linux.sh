#!/bin/bash
# Builds the bundle on Linux: extension dex, Kotlin patches, .mpp with classes.dex. Needs JDK 17+ (javac), JDK 21, the Android SDK (platform android-35,
# build-tools 36.0.0), the Morphe CLI jar and the kotlin-compiler-embeddable, kotlin-stdlib, kotlin-script-runtime, kotlin-reflect, trove4j and
# annotations jars. Set the variables below, then run from the repository root.
set -e
SDK=${ANDROID_SDK:?set ANDROID_SDK}
MORPHE=${MORPHE_CLI:?set MORPHE_CLI to morphe-desktop-2.3.0.jar}
KOTLIN_CP=${KOTLIN_CP:?set KOTLIN_CP to the colon separated Kotlin compiler jars}
JAR=$SDK/platforms/android-35/android.jar
rm -rf build-linux && mkdir -p build-linux/cls build-linux/dex build-linux/kout build-linux/kdex
javac -encoding UTF-8 --release 8 -Xlint:-options -cp $JAR -d build-linux/cls extension/src/app/pcx/ext/*.java $(find extension/stubs -name '*.java')
javac -encoding UTF-8 --release 8 -Xlint:-options -cp $JAR:build-linux/cls -d build-linux/cls extension/src/app/pcx/rev/*.java
# unit tests of the star index matcher (desktop stubs for Log and SystemClock)
mkdir -p build-linux/scls build-linux/tcls
javac -d build-linux/scls $(find extension/tools/stubs -name '*.java')
javac -encoding UTF-8 --release 8 -Xlint:-options -cp build-linux/scls:build-linux/cls:$JAR -d build-linux/tcls extension/tools/MatchTest.java
java -cp build-linux/scls:build-linux/tcls:build-linux/cls app.pcx.rev.MatchTest patches/src/main/resources/assets/pcxrev/chick-index.bin
$SDK/build-tools/36.0.0/d8 --release --min-api 23 --lib $JAR --classpath build-linux/cls --output build-linux/dex build-linux/cls/app/pcx/rev/*.class
cp build-linux/dex/classes.dex patches/src/main/resources/extensions/pcxreviews.mpe
mkdir -p build-linux/dexd
$SDK/build-tools/36.0.0/d8 --release --min-api 23 --lib $JAR --classpath build-linux/cls --output build-linux/dexd $(ls build-linux/cls/app/pcx/ext/PcxDark*.class | grep -v PcxDarkImg)
cp build-linux/dexd/classes.dex patches/src/main/resources/extensions/pcxdark.mpe
# catalogue response cache (PcxCache and its inner classes only; the OkHttp stubs are compile-time only)
mkdir -p build-linux/dexc
$SDK/build-tools/36.0.0/d8 --release --min-api 23 --lib $JAR --classpath build-linux/cls --output build-linux/dexc build-linux/cls/app/pcx/ext/PcxCache*.class
cp build-linux/dexc/classes.dex patches/src/main/resources/extensions/pcxcache.mpe
# substitutions follow the order switch (PcxSubs only)
mkdir -p build-linux/dexs
$SDK/build-tools/36.0.0/d8 --release --min-api 23 --lib $JAR --classpath build-linux/cls --output build-linux/dexs build-linux/cls/app/pcx/ext/PcxSubs*.class
cp build-linux/dexs/classes.dex patches/src/main/resources/extensions/pcxsubs.mpe
# compile after install on rooted phones (PcxCompile only)
mkdir -p build-linux/dexp
$SDK/build-tools/36.0.0/d8 --release --min-api 23 --lib $JAR --classpath build-linux/cls --output build-linux/dexp build-linux/cls/app/pcx/ext/PcxCompile*.class
cp build-linux/dexp/classes.dex patches/src/main/resources/extensions/pcxcompile.mpe
java -cp "$KOTLIN_CP" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -module-name patches -no-stdlib -no-reflect -jvm-target 17 -language-version 2.3 -api-version 2.3 -nowarn   -cp "$MORPHE" -d build-linux/kout $(find patches/src/main/kotlin -name '*.kt')
$SDK/build-tools/36.0.0/d8 --release --min-api 26 --lib $JAR --classpath $MORPHE --output build-linux/kdex $(find build-linux/kout -name '*.class')
python3 tools/pack_mpp.py build-linux/pcx-patches.mpp
echo "built build-linux/pcx-patches.mpp"

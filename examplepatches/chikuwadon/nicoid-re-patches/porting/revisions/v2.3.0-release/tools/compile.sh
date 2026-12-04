#!/usr/bin/env bash
set -euo pipefail
SRC=${1:-candidate/patch-implementation}
OUT=${2:-build20}
mkdir -p "$OUT/classes" "$OUT/d8"
DESK="${NICOID_DESKTOP_JAR:-build/desktop/morphe-desktop-2.5.0-all.jar}"
test -f "$DESK"
G=$(find runtime25/patchListGeneratorClasspath -name 'gson-*.jar' | head -1)
A=tools/kotlin/annotations-13.0.jar
CP="$DESK:$G:$A"
java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -Xlint:-options -cp "$CP" -d "$OUT/classes" "$SRC/java/app/nicoid/patches/LegacyOkHttpPrune262.java"
java -m jdk.compiler/com.sun.tools.javac.Main -source 11 -target 11 -Xlint:-options -cp "$CP" -d "$OUT/classes" "$SRC/java/app/nicoid/patches/SwipeInterfaceMerge220.java"
KCP=$(find tools/kotlin -name '*.jar' ! -name 'kotlinx-coroutines-core-jvm-1.10.2.jar' ! -name 'json-*.jar' | sort | paste -sd:)
java -Xmx1500m -cp "$KCP" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -version
java -Xmx1500m -cp "$KCP" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -jvm-target 11 -module-name app.nicoid:patches -classpath "$CP:$OUT/classes" -d "$OUT/classes" $(find "$SRC/kotlin" -name '*.kt' | sort)
java -Xmx1500m -cp build/libs/r8.jar com.android.tools.r8.D8 --version
java -Xmx1500m -cp build/libs/r8.jar com.android.tools.r8.D8 --release --min-api 28 --lib build/libs/android.jar --classpath "$DESK" --classpath "$G" --classpath "$A" --output "$OUT/d8" $(find "$OUT/classes" -name '*.class' | sort)
sha256sum "$OUT/d8/classes.dex"

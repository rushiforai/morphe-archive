#!/usr/bin/env bash
# Offline bundle build with the user's local Morphe Desktop and Android toolkit.
set -euo pipefail
if [[ $# != 4 ]]; then
  echo "Usage: $0 <morphe-desktop-all.jar> <gradle-lib-dir> <android.jar> <d8.jar>" >&2
  exit 2
fi
DESKTOP="$(realpath "$1")"; GRADLE_LIB="$(realpath "$2")"; SDK="$(realpath "$3")"; D8="$(realpath "$4")"
cd "$(dirname "$0")"
rm -rf build/classes build/dex
mkdir -p build/classes build/dex
java -Xmx2g -cp "$GRADLE_LIB/*" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -no-stdlib -no-reflect -jvm-target 17 -Xlambdas=class -Xmetadata-version=2.2.0 \
  -language-version 2.2 -api-version 2.2 -classpath "$DESKTOP" -d build/classes \
  patches/src/main/kotlin/stressfreex/patches/StressFreeXPatch.kt
mapfile -t CLASSES < <(find build/classes -name '*.class')
java -Xmx2g -cp "$D8" com.android.tools.r8.D8 --min-api 26 --lib "$SDK" \
  --classpath "$DESKTOP" --output build/dex "${CLASSES[@]}"
python3 tools/package.py build
java -jar "$DESKTOP" list-patches --patches=build/StressFreeX-v1.0.2.mpp --with-packages --with-versions

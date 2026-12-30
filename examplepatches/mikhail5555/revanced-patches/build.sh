#!/usr/bin/env bash
# Builds build/patches-VERSION.mpp. See AGENT.md for the tools it needs.
set -euo pipefail
cd "$(dirname "$0")"
: "${MORPHE:?path to morphe-desktop-all.jar}" "${D8:?path to a jar with D8, like jadx-all.jar or r8.jar}"
KOTLINC=${KOTLINC:-kotlinc}
VERSION=$(cat VERSION)
JDK=$(dirname "$(dirname "$(readlink -f "$(command -v java)")")")

rm -rf build; mkdir -p build/{stubs,ext,extdex,classes,dex}
# The extension runs inside Marktplaats. The stubs only describe the app's own classes to the compiler.
javac -nowarn --release 11 -d build/stubs $(find stubs -name '*.java')
javac -nowarn --release 11 -cp build/stubs -d build/ext $(find extension -name '*.java')
java -cp "$D8" com.android.tools.r8.D8 --release --min-api 32 --classpath build/stubs --lib "$JDK" --output build/extdex $(find build/ext -name '*.class')
# The patches run in the patch manager.
"$KOTLINC" -jvm-target 11 -no-reflect -cp "$MORPHE" -d build/classes src
java -cp "$D8" com.android.tools.r8.D8 --release --min-api 26 --classpath "$MORPHE" --lib "$JDK" --output build/dex $(find build/classes -name '*.class') > build/d8.log 2>&1
cp build/dex/classes.dex build/classes/; cp build/extdex/classes.dex build/classes/cleanplaats.mpe
cat > build/MANIFEST.MF <<M
Manifest-Version: 1.0
Name: Marktplaats and Pepper patches
Description: Marktplaats without ads, newest first. Pepper without update prompt
Version: $VERSION
License: GNU General Public License v3.0
Patcher-Version: 2.9.0
M
OUT=build/patches-$VERSION.mpp
jar cfm "$OUT" build/MANIFEST.MF -C build/classes . 2>/dev/null
echo "$OUT"

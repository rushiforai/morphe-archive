#!/usr/bin/env bash
set -eu
here="$(cd "$(dirname "$0")" && pwd)"; rev="$(cd "$here/../.." && pwd)"
cache="${1:?existing canonical dependency cache}"; robo="${2:?offline Robolectric directory containing sdk and runtime.cp}"
abi="${3:?canonical compiler-only.jar}"; out="${4:?new independent test-output directory}"
mkdir -p "$out"/{classes,capture}
python3 "$here/prepare.py" "$rev" "$out/src"
cp="$(cat "$robo/runtime.cp"):$robo/monitor-1.7.2-classes.jar:$robo/espresso-idling-resource-3.6.1-classes.jar:$abi"
java -jar "$cache/deps/ecj.jar" -8 -nowarn -proc:none -encoding UTF-8 -cp "$cp" -d "$out/classes" "$out"/src/e/e/a/*.java
java -Xmx620m -Drobolectric.dependency.dir="$robo/sdk" -Drobolectric.offline=true -Dseries.capture="$out/capture" -Djava.awt.headless=true -cp "$out/classes:$cp" org.junit.runner.JUnitCore e.e.a.SeriesInteractionTest

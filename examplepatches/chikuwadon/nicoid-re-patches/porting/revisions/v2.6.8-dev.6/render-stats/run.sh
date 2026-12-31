#!/usr/bin/env bash
set -euo pipefail
# Intentionally local: no CI dependency, device data, registry write, or upload.
# Arguments: actual java/e/e/a source, ECJ JAR, prepared Robolectric runtime classpath file,
# SDK directory holding 14 and 15 instrumented jars, caller-owned PNG output directory.
[[ $# -eq 5 ]] || { echo 'usage: run.sh SOURCE ECJ_JAR ROBOLECTRIC_CLASSPATH_FILE OFFLINE_SDK_DIR PNG_OUTPUT_DIR' >&2; exit 2; }
here="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
w="$(mktemp -d)"; trap 'rm -rf -- "$w"' EXIT
cp="$(cat "$3")"; mkdir -p -- "$w/classes" "$5"
python3 "$here/prepare.py" "$1" "$w/src"
java -jar "$2" -8 -proc:none -nowarn -encoding UTF-8 -cp "$cp" -d "$w/classes" "$w"/src/*.java
java -Xmx560m -Dstats.output="$5" -Djava.awt.headless=true -Drobolectric.dependency.dir="$4" -Drobolectric.offline=true -cp "$w/classes:$cp" org.junit.runner.JUnitCore e.e.a.RenderTest

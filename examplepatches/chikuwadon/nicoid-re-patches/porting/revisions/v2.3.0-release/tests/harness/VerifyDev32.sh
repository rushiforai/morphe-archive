#!/usr/bin/env bash
set -euo pipefail
if [[ $# != 3 ]]; then
    echo 'usage: bash VerifyDev32.sh REBUILT-WORK ORIGINAL-APK NEW-TEST-DIRECTORY' >&2
    exit 2
fi
here=$(realpath "$(dirname "$0")")
tests=$(realpath "$here/..")
work=$(realpath "$1")
stock=$(realpath "$2")
out=$(realpath -m "$3")
mkdir "$out"
printf '17fc6b46228af184437ade7e6f5573915bc655b86996307ff3270fdf35279cce  %s\n' "$stock" | sha256sum -c -
mpp="$work/deliverables/nicoid-re-v2.2.1-dev.32.mpp"
desktop26="$work/build/desktop/morphe-desktop-2.4.0-all.jar"
desktop27="$work/build/desktop/morphe-desktop-2.5.0-all.jar"
cp25=$(find "$work/runtime25/runtimeClasspath" -name '*.jar' | sort | paste -sd:)
smali=$(find "$work/smali" -name '*.jar' | sort | paste -sd:)
failureaccess=$(find "$work/runtime25/runtimeClasspath" -name 'failureaccess-*.jar' -print -quit)
android="$work/build/libs/android.jar"
for spec in '25 STRIP_SAFE 25' '26 STRIP_FAST 26-fast' '26 STRIP_SAFE 26-safe' '27 verify 27'; do
    read -r engine mode label <<< "$spec"
    case "$engine" in
        25) cp="$cp25";;
        26) cp="$desktop26";;
        27) cp="$desktop27";;
    esac
    mkdir -p "$out/classes$engine"
    java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -cp "$cp" -d "$out/classes$engine" "$here/AuditBundle$engine.java"
    python3 "$here/timed.py" "$out/$label.time" "$out/$label.log" \
        java -XX:ActiveProcessorCount=4 -Xmx1400m -Daudit.version=2.2.1-dev.32 -cp "$out/classes$engine:$cp" \
        "AuditBundle$engine" "$mpp" "$stock" "$out/work-$label" "$out/$label.apk" "$mode"
done
cmp "$out/25.apk" "$out/27.apk"
cmp "$out/26-fast.apk" "$out/26-safe.apk"
mkdir "$out/jvm-classes"
java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -cp "$desktop27:$smali:$failureaccess:$android" \
    -d "$out/jvm-classes" "$tests/VerifyDexStructure.java" "$tests"/regression/*.java
for label in 25 26-fast 26-safe 27; do
    java -cp "$out/jvm-classes:$desktop27" VerifyDexStructure "$out/$label.apk"
done
python3 "$tests/run_previous19.py" "$out/regression" "$out/27.apk" "$work/resources/nicoid/helpers.mpe" \
    "$work/resources/nicoid/method-delta.dex" "$work" "$stock" "$out/jvm-classes"

dex_workspace="$out/cast-dex"
mkdir "$dex_workspace"
python3 - "$out/27.apk" "$dex_workspace" <<'PY'
from pathlib import Path
import re
import sys
from zipfile import ZipFile

destination = Path(sys.argv[2])
with ZipFile(sys.argv[1]) as apk:
    for name in apk.namelist():
        if re.fullmatch(r"classes\d*\.dex", name):
            (destination / name).write_bytes(apk.read(name))
PY
for dex in "$dex_workspace"/classes*.dex; do
    java -cp "$smali:$failureaccess" org.jf.baksmali.Main disassemble --jobs 4 \
        --output "${dex%.dex}" "$dex"
done
python3 "$tests/verify_cast_public_calls.py" "$dex_workspace"
python3 "$tests/verify_cast_queue.py" "$dex_workspace"

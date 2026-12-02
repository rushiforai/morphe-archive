#!/usr/bin/env bash
set -euo pipefail
if [[ $# != 5 ]]; then
    echo 'usage: apply_all.sh BASELINE_WORK STOCK_APK MPP TEST_HARNESSES NEW_WORK' >&2
    exit 2
fi
work=$(realpath "$1"); stock=$(realpath "$2"); mpp=$(realpath "$3"); harness=$(realpath "$4"); out=$(realpath -m "$5")
mkdir "$out"
for spec in '25 STRIP_SAFE 25' '26 STRIP_FAST 26-fast' '26 STRIP_SAFE 26-safe' '27 verify 27'; do
    read -r engine mode label <<< "$spec"
    case "$engine" in
        25) cp_engine=$(find "$work/runtime25/runtimeClasspath" -name '*.jar' | sort | paste -sd:);;
        26) cp_engine="$work/build/desktop/morphe-desktop-2.4.0-all.jar";;
        27) cp_engine="$work/build/desktop/morphe-desktop-2.5.0-all.jar";;
    esac
    mkdir -p "$out/classes$engine"
    java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -cp "$cp_engine" -d "$out/classes$engine" "$harness/AuditBundle$engine.java"
    python "$harness/timed.py" "$out/$label.time" "$out/$label.log" \
        java -XX:ActiveProcessorCount=4 -Xmx1700m -Daudit.version=2.3.0 -cp "$out/classes$engine:$cp_engine" \
        "AuditBundle$engine" "$mpp" "$stock" "$out/work-$label" "$out/$label.apk" "$mode"
done
cmp "$out/25.apk" "$out/27.apk"
cmp "$out/26-fast.apk" "$out/26-safe.apk"
printf '%s\n' 'PASS 25/27 APK equivalence and 26-fast/26-safe APK equivalence'

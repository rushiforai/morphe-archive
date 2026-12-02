#!/usr/bin/env bash
set -euo pipefail
root=$(realpath "$(dirname "$0")")
if [[ $# != 2 ]]; then echo 'usage: rebuild.sh WORK-BUILD-INPUTS-ZIP NEW-WORKSPACE' >&2; exit 2; fi
inputs=$(realpath "$1"); work=$(realpath -m "$2")
if [[ -f "$root/SHA256SUMS" ]]; then (cd "$root" && sha256sum -c SHA256SUMS); fi
printf '4e6163e47c923cf4df3d27a37eb345bbcdd31889c18b05e8a68def309eaabc1c  %s\n' "$inputs" | sha256sum -c -
mkdir "$work"; cd "$work"
unzip -q "$inputs" -d build
(cd build && sha256sum -c SHA256SUMS)
unzip -q build/smali/smali-tools.zip -d smali
unzip -q build/runtime25/nicoid-v220-runtime-inputs.zip -d runtime25
(cd runtime25 && sha256sum -c SHA256SUMS)
python3 "$root/tools/fetch_kotlin.py" tools/kotlin
bash "$root/tools/compile.sh" "$root/patch-implementation" compiled
python3 "$root/tools/stage.py" "$work/smali" "$work/resources"
mkdir deliverables
python3 "$root/pack.py" "$work/resources" "$work/compiled" "$work/deliverables/nicoid-re-v2.3.0.mpp" 2.3.0
if [[ -f "$root/MPP-SHA256" ]]; then printf '%s  %s\n' "$(cat "$root/MPP-SHA256")" "$work/deliverables/nicoid-re-v2.3.0.mpp" | sha256sum -c -; fi

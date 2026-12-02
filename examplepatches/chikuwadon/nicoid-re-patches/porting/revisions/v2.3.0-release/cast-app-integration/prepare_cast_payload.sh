#!/usr/bin/env bash
set -euo pipefail
if [[ $# != 7 ]]; then
    echo 'usage: prepare_cast_payload.sh BASELINE_WORK DEV32_APK SDK_PROJECT AAPT2 SDK_APK SDK_LINKED_AP_ NEW_WORK' >&2
    exit 2
fi
since=$(realpath "$(dirname "$0")")
root=$(realpath "$since/..")
baseline=$(realpath "$1")
app=$(realpath "$2")
sdk=$(realpath "$3")
aapt2=$(realpath "$4")
donor=$(realpath "$5")
linked=$(realpath "$6")
out=$(realpath -m "$7")
printf '3aed3380e33dbde73896d0b40f90cab41753eac4364521b3d38ed604807819e7  %s\n' "$app" | sha256sum -c -
mkdir "$out"
mkdir "$out/app" "$out/donor" "$out/assembled"
smali_cp=$(find "$baseline/smali" -name '*.jar' | sort | paste -sd:)
unzip -jo "$app" 'classes*.dex' -d "$out/app"
unzip -jo "$donor" 'classes*.dex' -d "$out/donor"
for file in "$out"/app/classes*.dex "$out"/donor/classes*.dex; do
    java -Xmx1000m -cp "$smali_cp" org.jf.baksmali.Main disassemble -a 28 -o "${file%.dex}" "$file"
done
python "$since/port_entrypoints.py" "$out/app" "$out/entrypoints"
python "$since/stage_dex.py" "$out/app" "$out/donor" "$out/entrypoints" "$out/combined"
java -Xmx850m -cp "$smali_cp" org.jf.smali.Main assemble -a 28 -j 1 \
    -o "$out/assembled/entrypoints.dex" "$out/entrypoints"
first=$(python -c 'import json,sys; print(json.load(open(sys.argv[1]))["sdk_first_dex"])' "$out/combined/class-plan.json")
for part in 1 2 3; do
    java -Xmx850m -cp "$smali_cp" org.jf.smali.Main assemble -a 28 -j 1 \
        -o "$out/assembled/sdk-$part.dex" "$out/combined/classes$((first + part - 1))"
done
aar=$(find "$sdk/build/cast-runtime" -name '*cast-framework-23.0.0.aar')
python "$since/check_sdk_resources.py" "$aapt2" "$baseline/build/desktop/morphe-desktop-2.5.0-all.jar" \
    "$app" "$linked" "$sdk/locks/reconciled-stable-ids.txt" "$aar" "$out/resources"
mkdir -p "$out/payload/nicoid"
unzip -p "$root/resource-input.zip" nicoid/resources.zip > "$out/payload/nicoid/resources.zip"
python "$since/stage_mpp_payload.py" "$out/payload" "$out/assembled" \
    "$out/resources/cast-resources-only.apk" "$donor" "$sdk/locks/staged-AndroidManifest.bin"
(cd "$out/payload/nicoid" && sha256sum cast-sdk.zip resources.zip)

#!/usr/bin/env bash
set -euo pipefail

usage() {
    printf 'Usage: %s [--patch "Exact name"] [--abi <ABI>] [--without-suffix] [--install <serial>] [--open <Deezer URL>]\n' "$0" >&2
    exit 2
}

project_dir=$(cd -- "$(dirname -- "$0")" && pwd)
workspace=$(dirname -- "$project_dir")
test_dir="$workspace/.local/test"
sdk_root=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}
java_bin=${JAVA_HOME:+$JAVA_HOME/bin/}java
desktop_jar=${MORPHE_DESKTOP_JAR:-"$workspace/.local/tools/morphe-desktop.jar"}
archive=${DEEZER_ARCHIVE:?Set DEEZER_ARCHIVE to the original supported split-app archive}
version=$(<"$project_dir/VERSION")
bundle="$project_dir/build/deezer-local-$version.mpp"
keystore=${MORPHE_TEST_KEYSTORE:-"$test_dir/test-keystore.p12"}
package=deezer.android.app.morphe

selected_patch=
abi=${DEEZER_TEST_ABI:-}
serial=
uri=
without_suffix=false
while [[ $# -gt 0 ]]; do
    if [[ $1 == --without-suffix ]]; then
        without_suffix=true
        package=deezer.android.app
        shift
        continue
    fi
    [[ $# -ge 2 && -n $2 ]] || usage
    case $1 in
        --patch) selected_patch=$2 ;;
        --abi) abi=$2 ;;
        --install) serial=$2 ;;
        --open) uri=$2 ;;
        *) usage ;;
    esac
    shift 2
done
[[ -z $uri || -n $serial ]] || usage

for file in "$desktop_jar" "$archive" "$bundle" "$keystore"; do
    if [[ ! -r $file ]]; then
        printf 'Required file missing or unreadable: %s\n' "$file" >&2
        exit 1
    fi
done

selection=()
if [[ -n $selected_patch ]]; then
    # Isolate the feature while retaining a separate test installation.
    selection=(-e "$selected_patch" -e "Install alongside official Deezer" --exclusive)
fi
if $without_suffix; then
    [[ -z $selected_patch ]] || usage
    selection=(-d "Install alongside official Deezer")
fi

adb="$sdk_root/platform-tools/adb"
if [[ -n $serial ]]; then
    # Keep this helper on a test emulator. Refuse any unqualified installation.
    if [[ $serial != emulator-* || $("$adb" -s "$serial" get-state) != device ]]; then
        printf 'Test emulator unavailable: %s\n' "$serial" >&2
        exit 1
    fi
fi

if [[ -z $abi && -n $serial ]]; then
    abi=$("$adb" -s "$serial" shell getprop ro.product.cpu.abi | tr -d '\r')
fi
abi=${abi:-x86_64}
case $abi in arm64-v8a|armeabi-v7a|x86|x86_64) ;; *) printf 'Unsupported test ABI: %s\n' "$abi" >&2; exit 2 ;; esac

mkdir -p "$test_dir"
output=$(mktemp -d "$test_dir/run.XXXXXXXX")
"$java_bin" -jar "$desktop_jar" patch -p "$bundle" ${selection[@]+"${selection[@]}"} \
    --keystore "$keystore" --striplibs "$abi" \
    -t "$output/work" -r "$output/result.json" -o "$output/deezer.apk" "$archive" \
    2>&1 | tee "$output/patch.log"

# Desktop may report success after rebuilding an APK even when patching failed.
# Never install that output or treat an unchanged APK as a successful test.
python3 - "$output/result.json" "$selected_patch" "$without_suffix" <<'PY'
import json
import sys

with open(sys.argv[1]) as report:
    result = json.load(report)
if (not result.get("success") or not result.get("appliedPatches")
        or result.get("failedPatches")
        or any(not step.get("success") for step in result.get("stepResults", []))):
    raise SystemExit("Patching failed; inspect result.json and patch.log. Output will not be installed.")
expected = 9 if sys.argv[3] == "true" else 10
if not sys.argv[2] and len(result["appliedPatches"]) != expected:
    raise SystemExit(f"Expected {expected} selected public patches; output will not be installed.")
if sys.argv[2]:
    selected = {sys.argv[2], "Install alongside official Deezer"}
    if set(result["appliedPatches"]) != selected:
        raise SystemExit("The requested isolated patch selection was not applied; output will not be installed.")
PY

"$sdk_root/build-tools/36.1.0/apksigner" verify "$output/deezer.apk"
rm -rf -- "$output/work"
if [[ -n $serial ]]; then
    "$adb" -s "$serial" install -r "$output/deezer.apk"
    if [[ -n $uri ]]; then
        launch=$("$adb" -s "$serial" shell am start -W -a android.intent.action.VIEW \
            -d "$uri" -p "$package")
    else
        launch=$("$adb" -s "$serial" shell am start -W \
            -n "$package/com.deezer.android.ui.activity.LauncherActivity")
    fi
    printf '%s\n' "$launch"
    [[ $launch == *'Status: ok'* ]]
fi
printf '%s\n' "$output"

#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
set -euo pipefail

# Run rif 5.6.22's own Settings Search on Redroid over the settings screens of rif patched with either edition's bundle.

here=$(cd "$(dirname "$0")" && pwd)
rif_apk=${1:?Pass rif 5.6.22 patched with either edition’s built bundle}
if [[ ! -f "$rif_apk" ]]; then
    echo "Missing patched rif APK: $rif_apk" >&2
    exit 1
fi
: "${ANDROID_SERIAL:?Set ANDROID_SERIAL to your Android test device}"
: "${ANDROID_HOME:?Set ANDROID_HOME to the Android SDK}"
platform="$ANDROID_HOME/platforms/android-36/android.jar"
d8="$ANDROID_HOME/build-tools/36.0.0/d8"
java_bin=${JAVA_HOME:+$JAVA_HOME/bin/}
scratch=$(mktemp -d)
remote=
cleanup() {
    rm -rf "$scratch"
    if [[ -n "$remote" ]]; then adb shell rm -r "$remote" >/dev/null; fi
}
trap cleanup EXIT
mkdir "$scratch/classes" "$scratch/dex"
"${java_bin}javac" --release 17 -cp "$platform" -d "$scratch/classes" "$here/RifSearchTest.java"
"$d8" --release --min-api 26 --lib "$platform" --output "$scratch/dex" \
    "$scratch/classes/app/edbfi/tests/reseam/"*.class

remote_dir=$(adb shell mktemp -d /data/local/tmp/reseam-framework.XXXXXXXX)
[[ "$remote_dir" =~ ^/data/local/tmp/reseam-framework\.[[:alnum:]]+$ ]]
remote=$remote_dir
adb push "$scratch/dex/." "$remote/" >/dev/null
adb push "$rif_apk" "$remote/rif.apk" >/dev/null
# adb can lose app_process's exit status, so the test's last line, PASSED or FAILED, decides.
status=0
output=$(adb shell "chmod 444 '$remote/classes.dex' '$remote/rif.apk' && CLASSPATH='$remote/classes.dex' app_process /system/bin app.edbfi.tests.reseam.RifSearchTest '$remote/rif.apk'") || status=$?
printf '%s\n' "$output"
last=$(printf '%s\n' "$output" | tr -d '\r' | tail -n 1)
if [[ $status -ne 0 || "$last" != PASSED:* ]]; then
    echo "rif Settings Search test failed (exit $status)" >&2
    exit 1
fi

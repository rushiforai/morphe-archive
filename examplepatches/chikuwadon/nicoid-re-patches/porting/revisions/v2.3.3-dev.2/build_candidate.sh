#!/usr/bin/env bash
set -euo pipefail
repo=$(cd "$(dirname "$0")/../../.." && pwd -P)
cd "$repo"
w=$(realpath -m "$1")
toolroot=$(realpath -m "${2:-$w}")
rev="$repo/porting/revisions/v2.3.3-dev.2"
mkdir -p "$w/audit" "$w/delivery" "$w/classes" "$w/dex" "$toolroot/build/libs"
python3 porting/tests/VerifyCanonicalHelpers.py
python3 "$rev/test_overlay.py"
python3 "$rev/test_encoding.py"
python3 "$repo/porting/revisions/v2.3.0-release/tools/prepare_ci.py" "$toolroot" --smali-only
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"; test -n "$sdk"
android="$sdk/platforms/android-37.2/android.jar"
if [[ ! -f "$android" ]]; then sdkmanager --install 'platforms;android-37.2'; fi
echo "2507cf762abe2171a8cb3c289837fc71f2e66e598f396f1cc10bb7dc10020329  $android" | sha256sum -c -
d8="$toolroot/build/libs/r8.jar"
if [[ ! -f "$d8" ]]; then
  curl --proto '=https' --proto-redir '=https' -fLsS --retry 2 --max-time 180 https://dl.google.com/dl/android/maven2/com/android/tools/r8/9.5.29/r8-9.5.29.jar -o "$d8"
fi
echo "f8c762ff84640b10083b934a47278758a7665977e618fab0c927fff00521dea3  $d8" | sha256sum -c -
javac --release 8 -g:none -cp "$android" -d "$w/classes" "$rev/Motion233.java" "$rev/Motion233Test.java"
java -cp "$w/classes:$android" e.e.a.Motion233Test | tee "$w/audit/motion-tests.log"
java -Xmx1200m -cp "$d8" com.android.tools.r8.D8 --release --min-api 28 --no-desugaring --lib "$android" --output "$w/dex" "$w/classes/e/e/a/Motion233.class"
base="$w/dev1.mpp"
# The public stable asset makes this reconstruction independent of artifact retention.
curl --proto '=https' --proto-redir '=https' -fLsS --retry 3 --max-time 180 https://github.com/chikuwadon/nicoid-re-patches/releases/download/v2.3.2/patches-2.3.2.mpp -o "$w/stable.mpp"
python3 "$repo/porting/revisions/v2.3.3-dev.1/overlay.py" "$w/stable.mpp" "$toolroot/smali" "$base" "$w/audit/dev1-reconstruction.json"
echo "d28123674b55125bd8f6a0467d5bc02db5376d00f6d0fa224862001794dc1742  $base" | sha256sum -c -
candidate="$w/delivery/nicoid-re-v2.3.3-dev.2.mpp"
python3 "$rev/overlay.py" "$base" "$w/dex/classes.dex" "$toolroot/smali" "$candidate" "$w/audit/verification.json"
python3 "$repo/.github/scripts/verify_android_mpp.py" "$candidate" 2.3.3-dev.2
(cd "$w/delivery" && sha256sum *.mpp) > "$w/audit/SHA256SUMS"
(cd "$w/delivery" && sha256sum -c "$w/audit/SHA256SUMS")
test "$(find "$w/delivery" -maxdepth 1 -type f | wc -l)" -eq 1
